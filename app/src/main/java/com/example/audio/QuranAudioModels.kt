package com.example.audio

import androidx.compose.runtime.Immutable
import java.util.Locale

enum class AudioPlaybackMode {
  IDLE,
  SINGLE_WORD,
  FULL_AYAH
}

/**
 * 3-mode playback behavior selected in the sticky AYAH AUDIO command box.
 */
enum class AyahPlaybackLoopMode(
  val label: String,
  val description: String
) {
  ONCE(
    label = "Once",
    description = "• Plays 1 ayah"
  ),
  REPEAT_ONE(
    label = "Repeat",
    description = "• Repeats same ayah"
  ),
  AUTO_NEXT(
    label = "Auto-Next",
    description = "• Auto plays next ayah"
  )
}

/**
 * Word-level timing interval for a specific 1-based [wordPosition] inside an Ayah.
 * Carries both normalized [startFraction, endFraction] (0f..1f) and exact millisecond offsets
 * [startMs, endMs] relative to the verse's `timestamp_from` for ~99% accurate sync on
 * individual EveryAyah MP3 files.
 */
@Immutable
data class WordTimingSegment(
  val wordPosition: Int,
  val startFraction: Float,
  val endFraction: Float,
  val startMs: Long = 0L,
  val endMs: Long = 0L,
  val verseDurationMs: Long = 0L
)

/**
 * Immutable playback state shared across the Reader screen so only one audio
 * stream plays at a time and all word cards + Full Ayah hero boxes highlight in sync.
 */
@Immutable
data class AudioPlaybackState(
  val mode: AudioPlaybackMode = AudioPlaybackMode.IDLE,
  val activeVerseKey: String? = null,
  val activeWordPosition: Int? = null,
  val isPlaying: Boolean = false,
  val isBuffering: Boolean = false,
  val isPaused: Boolean = false,
  val isSpeakingMeaning: Boolean = false,
  val progress: Float = 0f,
  val currentPositionMs: Long = 0L,
  val durationMs: Long = 0L,
  val playbackSpeed: Float = 1.0f,
  val loopMode: AyahPlaybackLoopMode = AyahPlaybackLoopMode.ONCE,
  val repeatCount: Int = 0,
  val activeQari: QariInfo = QariCatalog.DEFAULT,
  val errorMessage: String? = null
) {
  fun isAyahActive(verseKey: String): Boolean =
    mode == AudioPlaybackMode.FULL_AYAH && activeVerseKey == verseKey

  fun isAyahPlaying(verseKey: String): Boolean =
    isAyahActive(verseKey) && isPlaying

  fun isAyahBuffering(verseKey: String): Boolean =
    isAyahActive(verseKey) && isBuffering

  fun isAyahPaused(verseKey: String): Boolean =
    isAyahActive(verseKey) && isPaused

  fun activeWordForVerse(verseKey: String): Int? =
    if (activeVerseKey == verseKey && (isPlaying || isBuffering || isPaused || isSpeakingMeaning || mode == AudioPlaybackMode.FULL_AYAH)) {
      activeWordPosition
    } else {
      null
    }

  fun isWordPlaying(verseKey: String, wordPosition: Int): Boolean =
    activeVerseKey == verseKey &&
      activeWordPosition == wordPosition &&
      (isPlaying || isBuffering || isSpeakingMeaning)
}

object QuranAudioUrls {
  val SUPPORTED_SPEEDS = listOf(0.75f, 1.0f, 1.25f, 1.5f, 1.75f, 2.0f)

  /**
   * Snaps any raw float to the closest supported speed in [SUPPORTED_SPEEDS].
   */
  fun sanitizeSpeed(raw: Float): Float {
    var best = SUPPORTED_SPEEDS[1]
    var bestDist = Float.MAX_VALUE
    for (candidate in SUPPORTED_SPEEDS) {
      val dist = kotlin.math.abs(raw - candidate)
      if (dist < bestDist) {
        bestDist = dist
        best = candidate
      }
    }
    return best
  }

  fun speedIndex(current: Float): Int {
    val snapped = sanitizeSpeed(current)
    val idx = SUPPORTED_SPEEDS.indexOfFirst { kotlin.math.abs(it - snapped) < 0.01f }
    return if (idx >= 0) idx else 1
  }

  /**
   * Steps one index down through [SUPPORTED_SPEEDS], clamped at `0.75x`.
   */
  fun previousSpeed(current: Float): Float {
    val idx = (speedIndex(current) - 1).coerceAtLeast(0)
    return SUPPORTED_SPEEDS[idx]
  }

  /**
   * Steps one index up through [SUPPORTED_SPEEDS], clamped at `2.0x`.
   */
  fun nextClampedSpeed(current: Float): Float {
    val idx = (speedIndex(current) + 1).coerceAtMost(SUPPORTED_SPEEDS.lastIndex)
    return SUPPORTED_SPEEDS[idx]
  }

  /**
   * Cycles playback speed one step at a time through 0.75x -> 1.0x -> 1.25x -> 1.5x -> 1.75x -> 2.0x -> 0.75x.
   */
  fun nextSpeed(current: Float): Float {
    val nextIdx = (speedIndex(current) + 1) % SUPPORTED_SPEEDS.size
    return SUPPORTED_SPEEDS[nextIdx]
  }

  fun formatSpeed(speed: Float): String = when (sanitizeSpeed(speed)) {
    0.75f -> "0.75x"
    1.0f -> "1.0x"
    1.25f -> "1.25x"
    1.5f -> "1.5x"
    1.75f -> "1.75x"
    else -> "2.0x"
  }

  /**
   * Official Quran.com Word-by-Word recitation MP3 URL.
   * Format: https://audio.qurancdn.com/wbw/{SSS}_{AAA}_{WWW}.mp3
   */
  fun wordAudioUrl(surahNumber: Int, ayahNumber: Int, wordPosition: Int): String {
    val s = String.format(Locale.US, "%03d", surahNumber)
    val a = String.format(Locale.US, "%03d", ayahNumber)
    val w = String.format(Locale.US, "%03d", wordPosition)
    return "https://audio.qurancdn.com/wbw/${s}_${a}_${w}.mp3"
  }

  /**
   * EveryAyah per-verse MP3 URL for any selected [QariInfo].
   * Format: https://everyayah.com/data/{everyAyahFolder}/{SSS}{AAA}.mp3
   */
  fun everyAyahUrl(qari: QariInfo, surahNumber: Int, ayahNumber: Int): String {
    val s = String.format(Locale.US, "%03d", surahNumber)
    val a = String.format(Locale.US, "%03d", ayahNumber)
    return "https://everyayah.com/data/${qari.everyAyahFolder}/${s}${a}.mp3"
  }

  /**
   * Official Quran.com Full Ayah recitation MP3 URL (Mishary Rashid Alafasy).
   * Format: https://verses.quran.com/Alafasy/mp3/{SSS}{AAA}.mp3
   */
  fun ayahAudioUrl(surahNumber: Int, ayahNumber: Int): String {
    val s = String.format(Locale.US, "%03d", surahNumber)
    val a = String.format(Locale.US, "%03d", ayahNumber)
    return "https://verses.quran.com/Alafasy/mp3/${s}${a}.mp3"
  }

  /**
   * Secondary CDN fallback for Full Ayah MP3.
   */
  fun ayahAudioFallbackUrl(qari: QariInfo, surahNumber: Int, ayahNumber: Int): String? {
    return if (qari.id == QariCatalog.DEFAULT.id) {
      ayahAudioUrl(surahNumber, ayahNumber)
    } else {
      null
    }
  }

  /**
   * Quran.com public v4 API endpoint returning word-level recitation timestamps for a Surah
   * for a specific reciter [quranComId].
   */
  fun chapterTimestampsUrl(quranComId: Int, surahNumber: Int): String =
    "https://api.quran.com/api/v4/chapter_recitations/$quranComId/$surahNumber?segments=true"

  fun chapterTimestampsUrl(surahNumber: Int): String =
    chapterTimestampsUrl(quranComId = 7, surahNumber = surahNumber)

  /**
   * Cleans word-by-word English glosses like "(of) Allah" or "[All] praise" so Android TTS
   * speaks them naturally without awkward pauses.
   */
  fun cleanEnglishForTts(raw: String): String {
    return raw
      .replace("(", "")
      .replace(")", "")
      .replace("[", "")
      .replace("]", "")
      .replace(Regex("\\s+"), " ")
      .trim()
  }

  fun formatDurationMs(ms: Long): String {
    val totalSeconds = (ms.coerceAtLeast(0L) / 1000L).toInt()
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return String.format(Locale.US, "%d:%02d", minutes, seconds)
  }
}
