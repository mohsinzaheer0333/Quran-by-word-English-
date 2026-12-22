package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.PlaybackParams
import android.os.Build
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import com.example.model.Ayah
import com.example.model.WordTranslation
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicLong

/**
 * Centralized single-stream audio controller for Quran Word-by-Word & Full Ayah recitation.
 * Supports:
 * - 12 ranked Qaris via EveryAyah MP3 streaming + Quran.com v4 exact word-level timestamp sync.
 * - Mode 0 (Ayat Once): Plays selected Ayah once and stops cleanly.
 * - Mode 1 (Ayat Repeat): Continuously replays the same Ayah from 0.00s and increments repeatCount.
 * - Mode 2 (Ayat Auto-Next): Pre-buffers the next Ayah's MediaPlayer in the background while the
 *   current Ayah plays; on completion, stops & releases old audio cleanly (zero overlap) and starts
 *   the pre-buffered next Ayah immediately from 0.00s.
 * - Speed control (1.0x -> 0.75x -> 1.25x) applied immediately to active playback.
 * - Single-word tap recitation with optional Android TextToSpeech English meaning announcement.
 */
class QuranAudioPlayer(
  context: Context,
  initialSpeed: Float = 1.0f,
  initialQari: QariInfo = QariCatalog.DEFAULT,
  private val wordTimingRepository: WordTimingRepository = WordTimingRepository()
) {
  private val appContext = context.applicationContext
  private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
  // Dedicated IO scope so stopping/releasing MediaPlayer never blocks the main UI thread
  private val releaseScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

  private val _state = MutableStateFlow(
    AudioPlaybackState(
      playbackSpeed = initialSpeed.coerceIn(0.75f, 1.5f),
      activeQari = initialQari
    )
  )
  val state: StateFlow<AudioPlaybackState> = _state.asStateFlow()

  private var mediaPlayer: MediaPlayer? = null
  private var isPrepared: Boolean = false
  private var pausedPositionMs: Long = 0L
  private var activeAyah: Ayah? = null
  @Volatile
  private var activeTimingSegments: List<WordTimingSegment> = emptyList()
  @Volatile
  private var nextAyahProvider: ((Ayah) -> Ayah?)? = null

  // Background pre-buffered next Ayah resources for zero-overlap gapless Ayat Auto-Next
  private var preloadedPlayer: MediaPlayer? = null
  private var preloadedVerseKey: String? = null
  private var preloadedQariId: String? = null
  private var isPreloadedReady: Boolean = false
  @Volatile
  private var preloadedSegments: List<WordTimingSegment> = emptyList()
  private var preloadJob: Job? = null

  private var playbackJob: Job? = null
  private var pollingJob: Job? = null
  private var timingFetchJob: Job? = null
  private var errorClearJob: Job? = null
  private val playbackGeneration = AtomicLong(0L)

  private var textToSpeech: TextToSpeech? = null
  private val isTtsInitialized = AtomicBoolean(false)
  private val isTtsInitializing = AtomicBoolean(false)

  /**
   * Registers a lookup callback returning the next Ayah in the current Surah for Mode 2 (Ayat Auto-Next).
   */
  fun setNextAyahProvider(provider: (Ayah) -> Ayah?) {
    nextAyahProvider = provider
  }

  /**
   * Switches active reciter (Qari). If a Full Ayah is currently playing, cleanly stops the
   * previous stream and restarts that exact Ayah with the newly selected Qari.
   */
  fun setQari(qari: QariInfo) {
    val previous = _state.value.activeQari
    if (previous.id == qari.id) return

    val currentState = _state.value
    val wasFullAyahPlaying = currentState.mode == AudioPlaybackMode.FULL_AYAH &&
      (currentState.isPlaying || currentState.isBuffering)
    val wasFullAyahPaused = currentState.mode == AudioPlaybackMode.FULL_AYAH &&
      currentState.isPaused
    val wasSingleWordActive = currentState.mode == AudioPlaybackMode.SINGLE_WORD &&
      (currentState.isPlaying || currentState.isBuffering || currentState.isSpeakingMeaning)
    val currentAyah = activeAyah
    val currentRepeat = currentState.repeatCount

    releasePreloadedPlayer()
    _state.update { it.copy(activeQari = qari) }

    when {
      wasFullAyahPlaying && currentAyah != null -> {
        startFullAyah(currentAyah, initialSeekFraction = 0f, repeatCount = currentRepeat)
      }
      wasFullAyahPaused -> {
        // Cancel any in-flight jobs/buffers and release old Qari's paused player cleanly
        playbackGeneration.incrementAndGet()
        playbackJob?.cancel()
        pollingJob?.cancel()
        timingFetchJob?.cancel()
        releaseMediaPlayerOnly()
      }
      wasSingleWordActive -> {
        stop()
      }
    }
  }

  /**
   * Plays a single Arabic word recitation using Quran.com WBW MP3 audio at the active speed.
   * Immediately stops any active Full Ayah playback (including Repeat / Auto-Next loops & preloads).
   */
  fun playWord(
    ayah: Ayah,
    word: WordTranslation,
    speakEnglishMeaningAfter: Boolean
  ) {
    val current = _state.value
    if (current.mode == AudioPlaybackMode.SINGLE_WORD &&
      current.activeVerseKey == ayah.verseKey &&
      current.activeWordPosition == word.position &&
      (current.isPlaying || current.isBuffering || current.isSpeakingMeaning)
    ) {
      stop()
      return
    }

    val gen = startNewSession()
    activeAyah = ayah
    activeTimingSegments = emptyList()

    if (speakEnglishMeaningAfter) {
      ensureTtsInitialized()
    }

    val speed = _state.value.playbackSpeed
    val loopMode = _state.value.loopMode
    val qari = _state.value.activeQari
    _state.value = AudioPlaybackState(
      mode = AudioPlaybackMode.SINGLE_WORD,
      activeVerseKey = ayah.verseKey,
      activeWordPosition = word.position,
      isPlaying = false,
      isBuffering = true,
      isSpeakingMeaning = false,
      progress = 0f,
      currentPositionMs = 0L,
      durationMs = 0L,
      playbackSpeed = speed,
      loopMode = loopMode,
      repeatCount = 0,
      activeQari = qari
    )

    val wordUrl = QuranAudioUrls.wordAudioUrl(ayah.surahNumber, ayah.ayahNumber, word.position)
    playbackJob = scope.launch {
      startStreamingUrl(
        generation = gen,
        primaryUrl = wordUrl,
        fallbackUrl = null,
        onPrepared = { player ->
          if (gen != playbackGeneration.get()) return@startStreamingUrl
          isPrepared = true
          player.start()
          applyPlaybackSpeed(player, _state.value.playbackSpeed)
          _state.update {
            it.copy(
              isPlaying = true,
              isBuffering = false,
              durationMs = player.duration.toLong().coerceAtLeast(0L)
            )
          }
        },
        onCompleted = {
          if (gen != playbackGeneration.get()) return@startStreamingUrl
          releaseMediaPlayerOnly()
          val cleanedMeaning = QuranAudioUrls.cleanEnglishForTts(word.english)
          if (speakEnglishMeaningAfter && cleanedMeaning.isNotEmpty()) {
            speakEnglishMeaning(gen, cleanedMeaning)
          } else {
            clearToIdle()
          }
        },
        onFailed = {
          if (gen != playbackGeneration.get()) return@startStreamingUrl
          releaseMediaPlayerOnly()
          val cleanedMeaning = QuranAudioUrls.cleanEnglishForTts(word.english)
          if (speakEnglishMeaningAfter && cleanedMeaning.isNotEmpty()) {
            speakEnglishMeaning(gen, cleanedMeaning)
          } else {
            showTransientError("Unable to stream word audio. Check internet connection.")
          }
        }
      )
    }
  }

  /**
   * Toggles Full Ayah recitation:
   * - If this Ayah is currently active (playing or buffering) -> stops cleanly and resets highlights/progress.
   * - Otherwise -> stops any other active stream and starts playing this Ayah.
   */
  fun togglePlayAyah(ayah: Ayah) {
    val current = _state.value
    if (current.isAyahActive(ayah.verseKey)) {
      stop()
      return
    }
    val initialRepeat = if (current.loopMode == AyahPlaybackLoopMode.REPEAT_ONE) 1 else 0
    startFullAyah(ayah, initialSeekFraction = 0f, repeatCount = initialRepeat)
  }

  /**
   * Handles tapping the primary `Play` / `⏸ Pause` / `▶ Resume` button on an Ayah card:
   * - If this Ayah is currently active and playing/buffering in ANY mode (ONCE, REPEAT_ONE, AUTO_NEXT)
   *   -> pauses playback at the exact current timestamp and highlighted word.
   * - If this Ayah is currently active and paused in ANY mode
   *   -> resumes playback seamlessly from that exact paused timestamp without restarting.
   * - Otherwise -> sets ONCE mode and starts playing this Ayah from 0.00s.
   */
  fun togglePlayPauseResumeAyah(ayah: Ayah) {
    val current = _state.value
    if (current.isAyahActive(ayah.verseKey)) {
      if (current.isPaused) {
        resume()
      } else {
        pause()
      }
      return
    }
    setLoopMode(AyahPlaybackLoopMode.ONCE)
    startFullAyah(ayah, initialSeekFraction = 0f, repeatCount = 0)
  }

  /**
   * Pauses active Full Ayah playback at the exact current timestamp and highlighted word
   * without resetting progress, loop mode, or word highlights.
   */
  fun pause() {
    val current = _state.value
    if (current.mode != AudioPlaybackMode.FULL_AYAH || current.isPaused) return

    pollingJob?.cancel()
    val player = mediaPlayer

    if (player != null && isPrepared) {
      // Cancel any pending inter-repeat delay so a paused repeat loop never auto-restarts
      playbackJob?.cancel()
      val duration = try {
        player.duration.toLong().coerceAtLeast(current.durationMs).coerceAtLeast(1L)
      } catch (_: Exception) {
        current.durationMs.coerceAtLeast(1L)
      }
      val exactPos = try {
        player.currentPosition.toLong().coerceIn(0L, duration)
      } catch (_: Exception) {
        current.currentPositionMs.coerceIn(0L, duration)
      }
      try {
        if (player.isPlaying) {
          player.pause()
        }
      } catch (_: Exception) {
      }
      pausedPositionMs = exactPos
      val exactProgress = (exactPos.toFloat() / duration.toFloat()).coerceIn(0f, 1f)
      val exactWord = WordTimingCalculator.findActiveWordPositionByMs(
        segments = activeTimingSegments,
        currentPositionMs = exactPos,
        actualAudioDurationMs = duration
      ) ?: current.activeWordPosition

      _state.update {
        it.copy(
          isPlaying = false,
          isBuffering = false,
          isPaused = true,
          currentPositionMs = exactPos,
          durationMs = duration,
          progress = exactProgress,
          activeWordPosition = exactWord
        )
      }
    } else {
      // Paused while still buffering: keep session alive and hold playback when onPrepared fires
      pausedPositionMs = current.currentPositionMs
      _state.update {
        it.copy(
          isPlaying = false,
          isBuffering = false,
          isPaused = true
        )
      }
    }
  }

  /**
   * Resumes a paused Full Ayah seamlessly from the exact paused timestamp without restarting.
   */
  fun resume() {
    val current = _state.value
    if (current.mode != AudioPlaybackMode.FULL_AYAH || !current.isPaused) return

    val player = mediaPlayer
    val gen = playbackGeneration.get()

    if (player != null && isPrepared) {
      try {
        player.start()
        applyPlaybackSpeed(player, current.playbackSpeed)
      } catch (_: Exception) {
        val ayah = activeAyah
        if (ayah != null) {
          startFullAyah(ayah, initialSeekFraction = current.progress, repeatCount = current.repeatCount)
        }
        return
      }
      _state.update {
        it.copy(
          isPlaying = true,
          isBuffering = false,
          isPaused = false
        )
      }
      startProgressPolling(gen)
      if (current.loopMode == AyahPlaybackLoopMode.AUTO_NEXT) {
        activeAyah?.let { preloadNextAyahIfNeeded(gen, it) }
      }
    } else if (player != null) {
      // Still preparing in background; clear paused flag so onPrepared starts immediately
      _state.update {
        it.copy(
          isPlaying = false,
          isBuffering = true,
          isPaused = false
        )
      }
    } else {
      val ayah = activeAyah
      if (ayah != null) {
        startFullAyah(ayah, initialSeekFraction = current.progress, repeatCount = current.repeatCount)
      }
    }
  }

  /**
   * Starts or toggles playback of a specific Ayah with the requested mode
   * (ONCE = Play, REPEAT_ONE = Repeat, AUTO_NEXT = Play All).
   * - If this Ayah is already active in the same mode -> stops cleanly.
   * - If this Ayah is active in a different mode -> seamlessly switches mode without restarting audio
   *   (and resumes if paused).
   * - Otherwise -> sets mode and starts playback from 0.00s.
   */
  fun togglePlayAyahWithMode(ayah: Ayah, mode: AyahPlaybackLoopMode) {
    val current = _state.value
    if (current.isAyahActive(ayah.verseKey)) {
      if (current.loopMode == mode) {
        stop()
      } else {
        setLoopMode(mode)
        if (current.isPaused) {
          resume()
        }
      }
      return
    }
    setLoopMode(mode)
    val initialRepeat = if (mode == AyahPlaybackLoopMode.REPEAT_ONE) 1 else 0
    startFullAyah(ayah, initialSeekFraction = 0f, repeatCount = initialRepeat)
  }

  /**
   * Seeks within the Ayah's audio track (0f..1f). If this Ayah isn't loaded yet,
   * starts playing this Ayah from the requested position.
   */
  fun seekAyah(ayah: Ayah, fraction: Float) {
    val clamped = fraction.coerceIn(0f, 1f)
    val current = _state.value
    val player = mediaPlayer

    if (current.isAyahActive(ayah.verseKey) && player != null && isPrepared) {
      val duration = player.duration.toLong().coerceAtLeast(current.durationMs)
      if (duration > 0L) {
        val targetMs = (duration * clamped).toLong().coerceIn(0L, duration)
        try {
          player.seekTo(targetMs.toInt())
        } catch (_: Exception) {
          return
        }
        pausedPositionMs = targetMs
        val activeWord = WordTimingCalculator.findActiveWordPositionByMs(
          segments = activeTimingSegments,
          currentPositionMs = targetMs,
          actualAudioDurationMs = duration
        )
        _state.update {
          it.copy(
            currentPositionMs = targetMs,
            durationMs = duration,
            progress = clamped,
            activeWordPosition = activeWord
          )
        }
      }
    } else {
      val initialRepeat = if (current.loopMode == AyahPlaybackLoopMode.REPEAT_ONE) 1 else 0
      startFullAyah(ayah, initialSeekFraction = clamped, repeatCount = initialRepeat)
    }
  }

  /**
   * Updates playback speed (0.75x / 1.0x / 1.25x / 1.5x / 1.75x / 2.0x) and applies it smoothly to the active audio stream.
   */
  fun setPlaybackSpeed(speed: Float) {
    val clamped = speed.coerceIn(0.75f, 2.0f)
    _state.update { it.copy(playbackSpeed = clamped) }
    val player = mediaPlayer
    if (player != null && isPrepared && _state.value.isPlaying) {
      applyPlaybackSpeed(player, clamped)
    }
  }

  /**
   * Switches between Mode 0 (Ayat Once), Mode 1 (Ayat Repeat), and Mode 2 (Ayat Auto-Next).
   * Takes effect immediately even while an Ayah is already playing (and pre-buffers next Ayah if AUTO_NEXT).
   */
  fun setLoopMode(mode: AyahPlaybackLoopMode) {
    _state.update { current ->
      val nextRepeat = when {
        mode != AyahPlaybackLoopMode.REPEAT_ONE -> 0
        current.mode == AudioPlaybackMode.FULL_AYAH && (current.isPlaying || current.isBuffering || current.isPaused) ->
          current.repeatCount.coerceAtLeast(1)
        else -> 0
      }
      current.copy(
        loopMode = mode,
        repeatCount = nextRepeat
      )
    }

    if (mode == AyahPlaybackLoopMode.AUTO_NEXT) {
      val currentAyah = activeAyah
      if (currentAyah != null && _state.value.mode == AudioPlaybackMode.FULL_AYAH) {
        preloadNextAyahIfNeeded(playbackGeneration.get(), currentAyah)
      }
    } else {
      releasePreloadedPlayer()
    }
  }

  /**
   * Immediately stops any active MediaPlayer stream, pre-buffered MediaPlayer, TextToSpeech,
   * and polling jobs, resetting all highlights, progress bars, and repeat counters cleanly.
   */
  fun stop() {
    startNewSession()
    clearToIdle()
  }

  fun release() {
    startNewSession()
    try {
      textToSpeech?.stop()
      textToSpeech?.shutdown()
    } catch (_: Exception) {
    }
    textToSpeech = null
    isTtsInitialized.set(false)
    isTtsInitializing.set(false)
    scope.cancel()
  }

  private fun startFullAyah(
    ayah: Ayah,
    initialSeekFraction: Float,
    repeatCount: Int
  ) {
    val gen = startNewSession()
    activeAyah = ayah
    val qari = _state.value.activeQari

    // Pre-populate phonetic-weighted segments immediately for zero-lag initial highlighting
    val fallbackSegments = WordTimingCalculator.buildPhoneticFallbackSegments(ayah.words)
    activeTimingSegments = fallbackSegments

    // Concurrently fetch exact Quran.com v4 word-level timestamps normalized relative to timestamp_from
    timingFetchJob = scope.launch {
      val syncedSegments = wordTimingRepository.getTimingSegmentsForAyah(ayah, qari)
      if (gen == playbackGeneration.get() && syncedSegments.isNotEmpty()) {
        activeTimingSegments = syncedSegments
      }
    }

    val initialWord = WordTimingCalculator.findActiveWordPosition(fallbackSegments, initialSeekFraction)
    val speed = _state.value.playbackSpeed
    val loopMode = _state.value.loopMode
    _state.value = AudioPlaybackState(
      mode = AudioPlaybackMode.FULL_AYAH,
      activeVerseKey = ayah.verseKey,
      activeWordPosition = initialWord,
      isPlaying = false,
      isBuffering = true,
      progress = initialSeekFraction,
      currentPositionMs = 0L,
      durationMs = 0L,
      playbackSpeed = speed,
      loopMode = loopMode,
      repeatCount = if (loopMode == AyahPlaybackLoopMode.REPEAT_ONE) repeatCount.coerceAtLeast(1) else 0,
      activeQari = qari
    )

    val primaryUrl = QuranAudioUrls.everyAyahUrl(qari, ayah.surahNumber, ayah.ayahNumber)
    val fallbackUrl = QuranAudioUrls.ayahAudioFallbackUrl(qari, ayah.surahNumber, ayah.ayahNumber)

    playbackJob = scope.launch {
      startStreamingUrl(
        generation = gen,
        primaryUrl = primaryUrl,
        fallbackUrl = fallbackUrl,
        onPrepared = { player ->
          if (gen != playbackGeneration.get()) return@startStreamingUrl
          isPrepared = true
          val duration = player.duration.toLong().coerceAtLeast(1L)
          if (initialSeekFraction > 0.01f) {
            val seekMs = (duration * initialSeekFraction).toInt().coerceIn(0, duration.toInt())
            try {
              player.seekTo(seekMs)
            } catch (_: Exception) {
            }
          }
          if (_state.value.isPaused) {
            val currentPos = player.currentPosition.toLong().coerceIn(0L, duration)
            pausedPositionMs = currentPos
            val progress = (currentPos.toFloat() / duration.toFloat()).coerceIn(0f, 1f)
            val wordPos = WordTimingCalculator.findActiveWordPositionByMs(
              segments = activeTimingSegments,
              currentPositionMs = currentPos,
              actualAudioDurationMs = duration
            )
            _state.update {
              it.copy(
                isPlaying = false,
                isBuffering = false,
                isPaused = true,
                currentPositionMs = currentPos,
                durationMs = duration,
                progress = progress,
                activeWordPosition = wordPos
              )
            }
            return@startStreamingUrl
          }
          player.start()
          applyPlaybackSpeed(player, _state.value.playbackSpeed)
          val currentPos = player.currentPosition.toLong().coerceIn(0L, duration)
          val progress = (currentPos.toFloat() / duration.toFloat()).coerceIn(0f, 1f)
          val wordPos = WordTimingCalculator.findActiveWordPositionByMs(
            segments = activeTimingSegments,
            currentPositionMs = currentPos,
            actualAudioDurationMs = duration
          )
          _state.update {
            it.copy(
              isPlaying = true,
              isBuffering = false,
              isPaused = false,
              currentPositionMs = currentPos,
              durationMs = duration,
              progress = progress,
              activeWordPosition = wordPos
            )
          }
          startProgressPolling(gen)
          if (_state.value.loopMode == AyahPlaybackLoopMode.AUTO_NEXT) {
            preloadNextAyahIfNeeded(gen, ayah)
          }
        },
        onCompleted = {
          if (gen != playbackGeneration.get()) return@startStreamingUrl
          handleFullAyahCompleted(gen, ayah)
        },
        onFailed = {
          if (gen != playbackGeneration.get()) return@startStreamingUrl
          pollingJob?.cancel()
          releaseMediaPlayerOnly()
          releasePreloadedPlayer()
          showTransientError("Unable to stream ${qari.name}. Check internet connection.")
        }
      )
    }
  }

  /**
   * Background pre-buffering for Mode 2 (Ayat Auto-Next):
   * Prepares the next Ayah's MediaPlayer & fetches its exact word timestamps while the
   * current Ayah is playing so transition on completion is instant from 0.00s.
   */
  private fun preloadNextAyahIfNeeded(generation: Long, currentAyah: Ayah) {
    if (_state.value.loopMode != AyahPlaybackLoopMode.AUTO_NEXT) return
    val nextAyah = nextAyahProvider?.invoke(currentAyah) ?: return
    val qari = _state.value.activeQari

    if (preloadedVerseKey == nextAyah.verseKey && preloadedQariId == qari.id && preloadedPlayer != null) {
      return
    }

    releasePreloadedPlayer()
    preloadedVerseKey = nextAyah.verseKey
    preloadedQariId = qari.id
    isPreloadedReady = false
    preloadedSegments = WordTimingCalculator.buildPhoneticFallbackSegments(nextAyah.words)

    preloadJob = scope.launch {
      // Pre-warm word timing segments in parallel
      launch {
        val synced = wordTimingRepository.getTimingSegmentsForAyah(nextAyah, qari)
        if (generation == playbackGeneration.get() && preloadedVerseKey == nextAyah.verseKey && synced.isNotEmpty()) {
          preloadedSegments = synced
        }
      }

      val url = QuranAudioUrls.everyAyahUrl(qari, nextAyah.surahNumber, nextAyah.ayahNumber)
      val candidate = MediaPlayer().apply {
        setAudioAttributes(
          AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_MEDIA)
            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
            .build()
        )
      }
      preloadedPlayer = candidate

      val dataSourceOk = withContext(Dispatchers.IO) {
        try {
          if (generation != playbackGeneration.get()) return@withContext false
          candidate.setDataSource(url)
          true
        } catch (_: Exception) {
          false
        }
      }

      if (generation != playbackGeneration.get() || candidate !== preloadedPlayer) {
        releasePlayerSafely(candidate)
        return@launch
      }

      if (!dataSourceOk) {
        releasePreloadedPlayer()
        return@launch
      }

      candidate.setOnPreparedListener { readyPlayer ->
        if (generation != playbackGeneration.get() || readyPlayer !== preloadedPlayer) {
          releasePlayerSafely(readyPlayer)
          return@setOnPreparedListener
        }
        isPreloadedReady = true
      }

      candidate.setOnErrorListener { failedPlayer, _, _ ->
        if (failedPlayer === preloadedPlayer) {
          releasePreloadedPlayer()
        } else {
          releasePlayerSafely(failedPlayer)
        }
        true
      }

      try {
        candidate.prepareAsync()
      } catch (_: Exception) {
        releasePreloadedPlayer()
      }
    }
  }

  /**
   * Executes the active 3-button playback mode policy when a Full Ayah finishes reciting:
   * - ONCE: stops and clears all highlights/progress cleanly.
   * - REPEAT_ONE: increments live repeat counter and replays the exact same Ayah from 0.00s.
   * - AUTO_NEXT: stops & releases old audio cleanly (zero overlap), then starts pre-buffered
   *   next Ayah immediately from 0.00s (or streams cleanly if not yet buffered).
   */
  private fun handleFullAyahCompleted(generation: Long, completedAyah: Ayah) {
    pollingJob?.cancel()
    val currentLoopMode = _state.value.loopMode

    when (currentLoopMode) {
      AyahPlaybackLoopMode.ONCE -> {
        releaseMediaPlayerOnly()
        releasePreloadedPlayer()
        clearToIdle()
      }

      AyahPlaybackLoopMode.REPEAT_ONE -> {
        val nextRepeat = _state.value.repeatCount.coerceAtLeast(1) + 1
        val existingPlayer = mediaPlayer
        val firstWordPos = WordTimingCalculator.findActiveWordPositionByMs(
          segments = activeTimingSegments,
          currentPositionMs = 0L,
          actualAudioDurationMs = _state.value.durationMs
        )

        _state.update {
          it.copy(
            progress = 0f,
            currentPositionMs = 0L,
            activeWordPosition = firstWordPos,
            repeatCount = nextRepeat,
            isPlaying = true,
            isBuffering = false
          )
        }

        playbackJob = scope.launch {
          delay(120L)
          if (generation != playbackGeneration.get()) return@launch

          if (existingPlayer != null && isPrepared && existingPlayer === mediaPlayer) {
            try {
              existingPlayer.seekTo(0)
              existingPlayer.start()
              applyPlaybackSpeed(existingPlayer, _state.value.playbackSpeed)
              startProgressPolling(generation)
              return@launch
            } catch (_: Exception) {
            }
          }
          startFullAyah(completedAyah, initialSeekFraction = 0f, repeatCount = nextRepeat)
        }
      }

      AyahPlaybackLoopMode.AUTO_NEXT -> {
        // 1. Always stop & release finished audio FIRST so voices can never overlap
        releaseMediaPlayerOnly()

        val nextAyah = nextAyahProvider?.invoke(completedAyah)
        if (nextAyah == null) {
          releasePreloadedPlayer()
          clearToIdle()
          return
        }

        val activeQari = _state.value.activeQari
        val readyPlayer = preloadedPlayer
        val canUsePreloaded = readyPlayer != null &&
          isPreloadedReady &&
          preloadedVerseKey == nextAyah.verseKey &&
          preloadedQariId == activeQari.id

        if (canUsePreloaded) {
          promotePreloadedPlayer(nextAyah, readyPlayer!!)
        } else {
          releasePreloadedPlayer()
          startFullAyah(nextAyah, initialSeekFraction = 0f, repeatCount = 0)
        }
      }
    }
  }

  /**
   * Gapless promotion of the background pre-buffered MediaPlayer:
   * Starts immediately from 0.00s on a fresh playback generation and begins pre-buffering
   * the subsequent Ayah right away.
   */
  private fun promotePreloadedPlayer(nextAyah: Ayah, readyPlayer: MediaPlayer) {
    val segmentsForNext = preloadedSegments.ifEmpty {
      WordTimingCalculator.buildPhoneticFallbackSegments(nextAyah.words)
    }

    // Detach preloaded references BEFORE advancing generation so startNewSession won't release readyPlayer
    preloadedPlayer = null
    preloadedVerseKey = null
    preloadedQariId = null
    isPreloadedReady = false
    preloadedSegments = emptyList()
    preloadJob?.cancel()
    preloadJob = null

    val gen = playbackGeneration.incrementAndGet()
    playbackJob?.cancel()
    pollingJob?.cancel()
    timingFetchJob?.cancel()
    errorClearJob?.cancel()
    releaseMediaPlayerOnly()

    activeAyah = nextAyah
    activeTimingSegments = segmentsForNext
    mediaPlayer = readyPlayer
    isPrepared = true

    val qari = _state.value.activeQari
    // Refresh exact timings if fallback was still in place
    if (segmentsForNext.firstOrNull()?.verseDurationMs == 0L && qari.hasWordSync) {
      timingFetchJob = scope.launch {
        val synced = wordTimingRepository.getTimingSegmentsForAyah(nextAyah, qari)
        if (gen == playbackGeneration.get() && synced.isNotEmpty()) {
          activeTimingSegments = synced
        }
      }
    }

    readyPlayer.setOnInfoListener { _, what, _ ->
      if (gen != playbackGeneration.get()) return@setOnInfoListener false
      when (what) {
        MediaPlayer.MEDIA_INFO_BUFFERING_START -> {
          if (!_state.value.isPaused) {
            _state.update { it.copy(isBuffering = true) }
          }
          true
        }
        MediaPlayer.MEDIA_INFO_BUFFERING_END -> {
          _state.update { it.copy(isBuffering = false) }
          true
        }
        else -> false
      }
    }
    readyPlayer.setOnCompletionListener {
      if (gen != playbackGeneration.get()) return@setOnCompletionListener
      handleFullAyahCompleted(gen, nextAyah)
    }
    readyPlayer.setOnErrorListener { _, _, _ ->
      if (gen != playbackGeneration.get()) return@setOnErrorListener true
      pollingJob?.cancel()
      releaseMediaPlayerOnly()
      startFullAyah(nextAyah, initialSeekFraction = 0f, repeatCount = 0)
      true
    }

    try {
      readyPlayer.seekTo(0)
      readyPlayer.start()
      applyPlaybackSpeed(readyPlayer, _state.value.playbackSpeed)
    } catch (_: Exception) {
      releaseMediaPlayerOnly()
      startFullAyah(nextAyah, initialSeekFraction = 0f, repeatCount = 0)
      return
    }

    val duration = readyPlayer.duration.toLong().coerceAtLeast(1L)
    val firstWordPos = WordTimingCalculator.findActiveWordPositionByMs(
      segments = activeTimingSegments,
      currentPositionMs = 0L,
      actualAudioDurationMs = duration
    )

    _state.value = AudioPlaybackState(
      mode = AudioPlaybackMode.FULL_AYAH,
      activeVerseKey = nextAyah.verseKey,
      activeWordPosition = firstWordPos,
      isPlaying = true,
      isBuffering = false,
      progress = 0f,
      currentPositionMs = 0L,
      durationMs = duration,
      playbackSpeed = _state.value.playbackSpeed,
      loopMode = _state.value.loopMode,
      repeatCount = 0,
      activeQari = qari
    )

    startProgressPolling(gen)
    preloadNextAyahIfNeeded(gen, nextAyah)
  }

  private fun startProgressPolling(generation: Long) {
    pollingJob?.cancel()
    pollingJob = scope.launch {
      while (isActive && generation == playbackGeneration.get()) {
        val player = mediaPlayer
        if (player != null && isPrepared) {
          try {
            if (player.isPlaying) {
              val duration = player.duration.toLong().coerceAtLeast(1L)
              val pos = player.currentPosition.toLong().coerceIn(0L, duration)
              val progress = (pos.toFloat() / duration.toFloat()).coerceIn(0f, 1f)
              val wordPos = WordTimingCalculator.findActiveWordPositionByMs(
                segments = activeTimingSegments,
                currentPositionMs = pos,
                actualAudioDurationMs = duration
              )
              _state.update { current ->
                if (current.currentPositionMs == pos && current.activeWordPosition == wordPos) {
                  current
                } else {
                  current.copy(
                    currentPositionMs = pos,
                    durationMs = duration,
                    progress = progress,
                    activeWordPosition = wordPos
                  )
                }
              }
            }
          } catch (_: Exception) {
          }
        }
        delay(35L) // Smooth ~28Hz exact-ms word sync & 3px progress updates
      }
    }
  }

  private suspend fun startStreamingUrl(
    generation: Long,
    primaryUrl: String,
    fallbackUrl: String?,
    onPrepared: (MediaPlayer) -> Unit,
    onCompleted: () -> Unit,
    onFailed: () -> Unit
  ) {
    val triedFallback = AtomicBoolean(false)

    suspend fun attempt(url: String) {
      if (generation != playbackGeneration.get()) return
      releaseMediaPlayerOnly()

      val player = MediaPlayer().apply {
        setAudioAttributes(
          AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_MEDIA)
            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
            .build()
        )
      }
      mediaPlayer = player

      val dataSourceSet = withContext(Dispatchers.IO) {
        try {
          if (generation != playbackGeneration.get()) return@withContext false
          player.setDataSource(url)
          true
        } catch (_: Exception) {
          false
        }
      }

      if (generation != playbackGeneration.get()) {
        releasePlayerSafely(player)
        return
      }

      if (!dataSourceSet) {
        releaseMediaPlayerOnly()
        if (fallbackUrl != null && triedFallback.compareAndSet(false, true)) {
          attempt(fallbackUrl)
        } else {
          onFailed()
        }
        return
      }

      player.setOnPreparedListener { preparedPlayer ->
        if (generation != playbackGeneration.get()) {
          releasePlayerSafely(preparedPlayer)
          return@setOnPreparedListener
        }
        onPrepared(preparedPlayer)
      }

      player.setOnInfoListener { _, what, _ ->
        if (generation != playbackGeneration.get()) return@setOnInfoListener false
        when (what) {
          MediaPlayer.MEDIA_INFO_BUFFERING_START -> {
            if (!_state.value.isPaused) {
              _state.update { it.copy(isBuffering = true) }
            }
            true
          }
          MediaPlayer.MEDIA_INFO_BUFFERING_END -> {
            _state.update { it.copy(isBuffering = false) }
            true
          }
          else -> false
        }
      }

      player.setOnCompletionListener {
        if (generation != playbackGeneration.get()) return@setOnCompletionListener
        onCompleted()
      }

      player.setOnErrorListener { _, _, _ ->
        if (generation != playbackGeneration.get()) return@setOnErrorListener true
        releaseMediaPlayerOnly()
        if (fallbackUrl != null && triedFallback.compareAndSet(false, true)) {
          scope.launch { attempt(fallbackUrl) }
        } else {
          onFailed()
        }
        true
      }

      try {
        player.prepareAsync()
      } catch (_: Exception) {
        releaseMediaPlayerOnly()
        if (fallbackUrl != null && triedFallback.compareAndSet(false, true)) {
          attempt(fallbackUrl)
        } else {
          onFailed()
        }
      }
    }

    attempt(primaryUrl)
  }

  private fun applyPlaybackSpeed(player: MediaPlayer, speed: Float) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
      val clamped = speed.coerceIn(0.75f, 2.0f)
      try {
        val params = player.playbackParams
        params.speed = clamped
        params.pitch = 1.0f
        params.audioFallbackMode = PlaybackParams.AUDIO_FALLBACK_MODE_DEFAULT
        player.playbackParams = params
      } catch (_: Exception) {
        try {
          player.playbackParams = PlaybackParams().setSpeed(clamped).setPitch(1.0f)
        } catch (_: Exception) {
        }
      }
    }
  }

  private fun ensureTtsInitialized() {
    if (isTtsInitialized.get() || !isTtsInitializing.compareAndSet(false, true)) return
    try {
      textToSpeech = TextToSpeech(appContext) { status ->
        if (status == TextToSpeech.SUCCESS) {
          try {
            textToSpeech?.language = Locale.US
          } catch (_: Exception) {
          }
          isTtsInitialized.set(true)
        } else {
          isTtsInitializing.set(false)
        }
      }
    } catch (_: Exception) {
      isTtsInitializing.set(false)
    }
  }

  private fun speakEnglishMeaning(generation: Long, englishText: String) {
    ensureTtsInitialized()
    _state.update {
      it.copy(
        isPlaying = true,
        isBuffering = false,
        isSpeakingMeaning = true
      )
    }

    scope.launch {
      var waitedMs = 0L
      while (!isTtsInitialized.get() && waitedMs < 900L && generation == playbackGeneration.get()) {
        delay(60L)
        waitedMs += 60L
      }

      if (generation != playbackGeneration.get()) return@launch
      val tts = textToSpeech
      if (tts == null || !isTtsInitialized.get()) {
        clearToIdle()
        return@launch
      }

      val utteranceId = "word_meaning_$generation"
      tts.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
        override fun onStart(id: String?) {}
        override fun onDone(id: String?) {
          if (id == utteranceId && generation == playbackGeneration.get()) {
            scope.launch {
              if (generation == playbackGeneration.get()) {
                clearToIdle()
              }
            }
          }
        }

        @Deprecated("Deprecated in Java")
        override fun onError(id: String?) {
          if (id == utteranceId && generation == playbackGeneration.get()) {
            scope.launch {
              if (generation == playbackGeneration.get()) {
                clearToIdle()
              }
            }
          }
        }

        override fun onError(id: String?, errorCode: Int) {
          if (id == utteranceId && generation == playbackGeneration.get()) {
            scope.launch {
              if (generation == playbackGeneration.get()) {
                clearToIdle()
              }
            }
          }
        }
      })

      try {
        tts.setSpeechRate(_state.value.playbackSpeed.coerceIn(0.75f, 2.0f))
        val queued = tts.speak(englishText, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
        if (queued != TextToSpeech.SUCCESS) {
          clearToIdle()
        }
      } catch (_: Exception) {
        clearToIdle()
      }
    }
  }

  private fun startNewSession(): Long {
    val nextGen = playbackGeneration.incrementAndGet()
    pausedPositionMs = 0L
    playbackJob?.cancel()
    pollingJob?.cancel()
    timingFetchJob?.cancel()
    errorClearJob?.cancel()
    releaseMediaPlayerOnly()
    releasePreloadedPlayer()
    try {
      textToSpeech?.stop()
    } catch (_: Exception) {
    }
    return nextGen
  }

  private fun releaseMediaPlayerOnly() {
    val old = mediaPlayer
    mediaPlayer = null
    isPrepared = false
    if (old != null) {
      releasePlayerSafely(old)
    }
  }

  private fun releasePreloadedPlayer() {
    preloadJob?.cancel()
    preloadJob = null
    val old = preloadedPlayer
    preloadedPlayer = null
    preloadedVerseKey = null
    preloadedQariId = null
    isPreloadedReady = false
    preloadedSegments = emptyList()
    if (old != null) {
      releasePlayerSafely(old)
    }
  }

  private fun releasePlayerSafely(player: MediaPlayer) {
    // Detach listeners synchronously so stale callbacks can never fire after cancellation
    try {
      player.setOnPreparedListener(null)
      player.setOnCompletionListener(null)
      player.setOnErrorListener(null)
      player.setOnInfoListener(null)
    } catch (_: Exception) {
    }
    // Offload blocking native MediaPlayer stop/reset/release to Dispatchers.IO for 60fps UI switching
    releaseScope.launch {
      try {
        if (player.isPlaying) {
          player.stop()
        }
      } catch (_: Exception) {
      }
      try {
        player.reset()
      } catch (_: Exception) {
      }
      try {
        player.release()
      } catch (_: Exception) {
      }
    }
  }

  private fun clearToIdle() {
    val speed = _state.value.playbackSpeed
    val loopMode = _state.value.loopMode
    val qari = _state.value.activeQari
    pausedPositionMs = 0L
    activeAyah = null
    activeTimingSegments = emptyList()
    _state.value = AudioPlaybackState(
      playbackSpeed = speed,
      loopMode = loopMode,
      repeatCount = 0,
      activeQari = qari
    )
  }

  private fun showTransientError(message: String) {
    val speed = _state.value.playbackSpeed
    val loopMode = _state.value.loopMode
    val qari = _state.value.activeQari
    activeAyah = null
    activeTimingSegments = emptyList()
    _state.value = AudioPlaybackState(
      playbackSpeed = speed,
      loopMode = loopMode,
      repeatCount = 0,
      activeQari = qari,
      errorMessage = message
    )
    errorClearJob?.cancel()
    errorClearJob = scope.launch {
      delay(3200L)
      _state.update { if (it.errorMessage == message) it.copy(errorMessage = null) else it }
    }
  }
}
