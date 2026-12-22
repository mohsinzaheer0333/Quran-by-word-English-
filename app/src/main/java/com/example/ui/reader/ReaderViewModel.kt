package com.example.ui.reader

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.AudioPlaybackState
import com.example.audio.AyahPlaybackLoopMode
import com.example.audio.QariCatalog
import com.example.audio.QariInfo
import com.example.audio.QuranAudioPlayer
import com.example.audio.QuranAudioUrls
import com.example.data.local.BookmarkEntity
import com.example.data.repository.BookmarkRepository
import com.example.data.repository.CatalogRepository
import com.example.data.repository.PreferencesRepository
import com.example.data.repository.QuranRepository
import com.example.model.Ayah
import com.example.model.JuzInfo
import com.example.model.LastReadPosition
import com.example.model.MushafScript
import com.example.model.ReadingMode
import com.example.model.SurahInfo
import com.example.model.ThemeMode
import com.example.model.TranslationLanguage
import com.example.model.WordTranslation
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Immutable
data class ReaderUiState(
  val currentJuz: JuzInfo? = null,
  val currentSurah: SurahInfo? = null,
  val ayahs: List<Ayah> = emptyList(),
  val bookmarkedVerseKeys: Set<String> = emptySet(),
  val readingMode: ReadingMode = ReadingMode.CONTINUOUS,
  val isAutoScrollActive: Boolean = false,
  val isAutoScrollPlaying: Boolean = true,
  val autoScrollSpeed: Float = 2.0f,
  val arabicFontSize: Float = 32f,
  val translationFontSize: Float = 15f,
  val pageScale: Float = 0.80f,
  val translationScale: Float = 1.0f,
  val selectedLanguage: String = "en",
  val mushafScript: MushafScript = MushafScript.UTHMANI,
  val showWordMeaning: Boolean = true,
  val showWordTransliteration: Boolean = false,
  val activeQari: QariInfo = QariCatalog.DEFAULT,
  val selectedTranslationBook: TranslationBook = ReaderTextCatalog.DEFAULT_TRANSLATION,
  val isTranslationVisible: Boolean = true,
  val selectedTafsirBook: TafsirBook = ReaderTextCatalog.DEFAULT_TAFSIR,
  val isTafsirVisible: Boolean = false,
  val expandedTafsirVerseKeys: Set<String> = emptySet(),
  val translationOverrides: Map<String, String> = emptyMap(),
  val isLoadingTranslation: Boolean = false,
  val translationErrorMessage: String? = null,
  val tafsirOverrides: Map<String, String> = emptyMap(),
  val isLoadingTafsir: Boolean = false,
  val loadingTafsirVerseKeys: Set<String> = emptySet(),
  val tafsirErrorVerseKeys: Set<String> = emptySet(),
  val currentAyahIndex: Int = 0,
  val isLoading: Boolean = true
)

class ReaderViewModel(
  private val quranRepository: QuranRepository,
  private val bookmarkRepository: BookmarkRepository,
  private val preferencesRepository: PreferencesRepository,
  private val audioPlayer: QuranAudioPlayer? = null
) : ViewModel() {

  private val _uiState = MutableStateFlow(ReaderUiState())
  val uiState: StateFlow<ReaderUiState> = _uiState.asStateFlow()

  private val fallbackAudioState = MutableStateFlow(AudioPlaybackState())
  val audioState: StateFlow<AudioPlaybackState> = audioPlayer?.state ?: fallbackAudioState.asStateFlow()

  val allBookmarks: StateFlow<List<BookmarkEntity>> = bookmarkRepository.allBookmarks
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val availableLanguages: List<TranslationLanguage> = quranRepository.getSupportedLanguages()

  private var lastReadJob: Job? = null
  private var translationFetchJob: Job? = null
  private var tafsirFetchJob: Job? = null

  init {
    viewModelScope.launch {
      combine(
        preferencesRepository.readingMode,
        preferencesRepository.arabicFontSize,
        preferencesRepository.translationFontSize,
        preferencesRepository.autoScrollSpeed,
        preferencesRepository.selectedLanguage
      ) { mode, arSize, trSize, scrollSpeed, lang ->
        _uiState.update { current ->
          current.copy(
            readingMode = mode,
            arabicFontSize = arSize,
            translationFontSize = trSize,
            autoScrollSpeed = scrollSpeed,
            selectedLanguage = lang
          )
        }
      }.collect {}
    }

    viewModelScope.launch {
      preferencesRepository.mushafScript.collect { script ->
        _uiState.update { current ->
          current.copy(mushafScript = script)
        }
      }
    }

    viewModelScope.launch {
      preferencesRepository.showWordTransliteration.collect { showTranslit ->
        _uiState.update { current ->
          current.copy(showWordTransliteration = showTranslit)
        }
      }
    }

    viewModelScope.launch {
      preferencesRepository.showWordMeaning.collect { showMeaning ->
        _uiState.update { current ->
          current.copy(showWordMeaning = showMeaning)
        }
      }
    }

    viewModelScope.launch {
      preferencesRepository.translationScale.collect { scale ->
        _uiState.update { current ->
          current.copy(translationScale = scale)
        }
      }
    }

    viewModelScope.launch {
      preferencesRepository.audioPlaybackSpeed.collect { speed ->
        audioPlayer?.setPlaybackSpeed(speed)
        if (audioPlayer == null) {
          fallbackAudioState.update { it.copy(playbackSpeed = speed) }
        }
      }
    }

    viewModelScope.launch {
      combine(
        preferencesRepository.selectedQariId,
        CatalogRepository.catalog
      ) { qariId, snapshot ->
        snapshot.qariById(qariId)
      }.collect { qari ->
        _uiState.update { it.copy(activeQari = qari) }
        audioPlayer?.setQari(qari)
        if (audioPlayer == null) {
          fallbackAudioState.update { it.copy(activeQari = qari) }
        }
      }
    }

    viewModelScope.launch {
      preferencesRepository.pageScale.collect { scale ->
        _uiState.update { it.copy(pageScale = scale) }
      }
    }

    viewModelScope.launch {
      preferencesRepository.isTranslationVisible.collect { visible ->
        _uiState.update { it.copy(isTranslationVisible = visible) }
      }
    }

    viewModelScope.launch {
      combine(
        preferencesRepository.selectedTranslationBookId,
        CatalogRepository.catalog
      ) { bookId, snapshot ->
        snapshot.translationById(bookId)
      }.collect { book ->
        _uiState.update { it.copy(selectedTranslationBook = book) }
        refreshTranslationOverrides(book, _uiState.value.ayahs)
      }
    }

    viewModelScope.launch {
      combine(
        preferencesRepository.selectedTafsirBookId,
        preferencesRepository.isTafsirVisible,
        CatalogRepository.catalog
      ) { bookId, visible, snapshot ->
        snapshot.tafsirById(bookId) to visible
      }.collect { (book, visible) ->
        _uiState.update { it.copy(selectedTafsirBook = book, isTafsirVisible = visible) }
        val expanded = _uiState.value.expandedTafsirVerseKeys
        if (expanded.isNotEmpty()) {
          fetchExpandedTafsirsByAyah(book, expanded.toList())
        }
      }
    }

    audioPlayer?.setNextAyahProvider { currentAyah ->
      val list = _uiState.value.ayahs
      val idx = list.indexOfFirst { it.verseKey == currentAyah.verseKey }
      if (idx in 0 until list.lastIndex) {
        val next = list[idx + 1]
        if (next.surahNumber == currentAyah.surahNumber) next else null
      } else {
        null
      }
    }

    viewModelScope.launch {
      bookmarkRepository.allBookmarks.collect { bookmarks ->
        val bookmarkKeys = bookmarks.map { "${it.surahNumber}:${it.ayahNumber}" }.toSet()
        _uiState.update { current ->
          current.copy(bookmarkedVerseKeys = bookmarkKeys)
        }
      }
    }
  }

  fun playWord(ayah: Ayah, word: WordTranslation) {
    val speakEnglish = preferencesRepository.speakEnglishAfterWord.value
    audioPlayer?.playWord(
      ayah = ayah,
      word = word,
      speakEnglishMeaningAfter = speakEnglish
    )
  }

  fun togglePlayAyah(ayah: Ayah) {
    audioPlayer?.togglePlayAyah(ayah)
  }

  fun togglePlayPauseResumeAyah(ayah: Ayah) {
    audioPlayer?.togglePlayPauseResumeAyah(ayah)
    if (audioPlayer == null) {
      fallbackAudioState.update { current ->
        if (current.isAyahActive(ayah.verseKey)) {
          if (current.isPaused) {
            current.copy(isPlaying = true, isPaused = false)
          } else {
            current.copy(isPlaying = false, isPaused = true)
          }
        } else {
          current.copy(
            mode = com.example.audio.AudioPlaybackMode.FULL_AYAH,
            activeVerseKey = ayah.verseKey,
            isPlaying = true,
            isPaused = false,
            loopMode = AyahPlaybackLoopMode.ONCE
          )
        }
      }
    }
  }

  fun togglePlayAyahWithMode(ayah: Ayah, mode: AyahPlaybackLoopMode) {
    audioPlayer?.togglePlayAyahWithMode(ayah, mode)
    if (audioPlayer == null) {
      fallbackAudioState.update { it.copy(loopMode = mode) }
    }
  }

  fun seekAyah(ayah: Ayah, fraction: Float) {
    audioPlayer?.seekAyah(ayah, fraction)
  }

  fun cyclePlaybackSpeed(): Float {
    val current = preferencesRepository.audioPlaybackSpeed.value
    val next = QuranAudioUrls.nextSpeed(current)
    preferencesRepository.setAudioPlaybackSpeed(next)
    audioPlayer?.setPlaybackSpeed(next)
    if (audioPlayer == null) {
      fallbackAudioState.update { it.copy(playbackSpeed = next) }
    }
    return next
  }

  fun setAudioPlaybackSpeed(speed: Float) {
    preferencesRepository.setAudioPlaybackSpeed(speed)
    val sanitized = preferencesRepository.audioPlaybackSpeed.value
    audioPlayer?.setPlaybackSpeed(sanitized)
    if (audioPlayer == null) {
      fallbackAudioState.update { it.copy(playbackSpeed = sanitized) }
    }
  }

  fun setPlaybackLoopMode(mode: AyahPlaybackLoopMode) {
    audioPlayer?.setLoopMode(mode)
    if (audioPlayer == null) {
      fallbackAudioState.update { it.copy(loopMode = mode) }
    }
  }

  fun selectQari(qari: QariInfo) {
    preferencesRepository.setSelectedQariId(qari.id)
    _uiState.update { it.copy(activeQari = qari) }
    audioPlayer?.setQari(qari)
    if (audioPlayer == null) {
      fallbackAudioState.update { it.copy(activeQari = qari) }
    }
  }

  fun setMushafScript(script: MushafScript) {
    preferencesRepository.setMushafScript(script)
  }

  fun toggleMushafScript() {
    val next = if (preferencesRepository.mushafScript.value == MushafScript.UTHMANI) {
      MushafScript.INDOPAK
    } else {
      MushafScript.UTHMANI
    }
    preferencesRepository.setMushafScript(next)
  }

  fun setShowWordMeaning(enabled: Boolean) {
    preferencesRepository.setShowWordMeaning(enabled)
  }

  fun setShowWordTransliteration(enabled: Boolean) {
    preferencesRepository.setShowWordTransliteration(enabled)
  }

  fun toggleWordTransliteration() {
    val next = !preferencesRepository.showWordTransliteration.value
    preferencesRepository.setShowWordTransliteration(next)
  }

  fun decreaseArabicFontSize() {
    val next = (preferencesRepository.arabicFontSize.value - 2f).coerceIn(22f, 44f)
    setArabicFontSize(next)
  }

  fun increaseArabicFontSize() {
    val next = (preferencesRepository.arabicFontSize.value + 2f).coerceIn(22f, 44f)
    setArabicFontSize(next)
  }

  fun setAppTheme(theme: com.example.model.AppTheme) {
    preferencesRepository.setAppTheme(theme)
  }

  fun toggleThemeMode(currentlyDark: Boolean = false) {
    preferencesRepository.cycleAppTheme()
  }

  fun setPageScale(scale: Float) {
    preferencesRepository.setPageScale(scale)
  }

  fun resetPageScale() {
    preferencesRepository.setPageScale(0.80f)
  }

  fun setTranslationScale(scale: Float) {
    preferencesRepository.setTranslationScale(scale)
  }

  fun resetTranslationScale() {
    preferencesRepository.setTranslationScale(1.0f)
  }

  fun setTranslationVisible(visible: Boolean) {
    preferencesRepository.setTranslationVisible(visible)
    _uiState.update { it.copy(isTranslationVisible = visible) }
  }

  fun selectTranslationBook(book: TranslationBook) {
    preferencesRepository.setTranslationVisible(true)
    preferencesRepository.setSelectedTranslationBookId(book.id)
    _uiState.update {
      it.copy(
        selectedTranslationBook = book,
        isTranslationVisible = true,
        translationErrorMessage = null
      )
    }
    refreshTranslationOverrides(book, _uiState.value.ayahs)
  }

  fun retryTranslationLoad() {
    val state = _uiState.value
    _uiState.update { it.copy(translationErrorMessage = null) }
    refreshTranslationOverrides(state.selectedTranslationBook, state.ayahs)
  }

  fun selectTafsirBook(book: TafsirBook) {
    preferencesRepository.setSelectedTafsirBookId(book.id)
    _uiState.update {
      it.copy(
        selectedTafsirBook = book,
        tafsirOverrides = emptyMap(),
        loadingTafsirVerseKeys = emptySet(),
        tafsirErrorVerseKeys = emptySet()
      )
    }
    val expandedKeys = _uiState.value.expandedTafsirVerseKeys.toList()
    if (expandedKeys.isNotEmpty()) {
      fetchExpandedTafsirsByAyah(book, expandedKeys)
    }
  }

  fun setTafsirVisible(visible: Boolean) {
    preferencesRepository.setTafsirVisible(visible)
    _uiState.update { current ->
      current.copy(
        isTafsirVisible = visible,
        expandedTafsirVerseKeys = if (visible) current.expandedTafsirVerseKeys else emptySet()
      )
    }
  }

  /**
   * Strictly lazy-loads Tafsir on demand only when the user taps "Tafseer" for a specific Ayah.
   * Serves cached text at 0ms when already in memory, and refreshes silently if older than 7 days.
   */
  fun toggleAyahTafsir(verseKey: String) {
    var shouldFetchSingle = false
    val book = _uiState.value.selectedTafsirBook
    val immediateCached = ReaderTextRepository.getCachedTafsirImmediate(book.quranComId, verseKey)

    _uiState.update { current ->
      val isCurrentlyExpanded = current.expandedTafsirVerseKeys.contains(verseKey)
      if (isCurrentlyExpanded) {
        current.copy(
          expandedTafsirVerseKeys = current.expandedTafsirVerseKeys - verseKey,
          tafsirErrorVerseKeys = current.tafsirErrorVerseKeys - verseKey
        )
      } else {
        val updatedOverrides = if (!immediateCached.isNullOrEmpty()) {
          current.tafsirOverrides + (verseKey to immediateCached)
        } else {
          current.tafsirOverrides
        }
        shouldFetchSingle = true
        current.copy(
          expandedTafsirVerseKeys = current.expandedTafsirVerseKeys + verseKey,
          tafsirOverrides = updatedOverrides,
          loadingTafsirVerseKeys = if (immediateCached.isNullOrEmpty() && !current.tafsirOverrides.containsKey(verseKey)) {
            current.loadingTafsirVerseKeys + verseKey
          } else {
            current.loadingTafsirVerseKeys
          },
          tafsirErrorVerseKeys = current.tafsirErrorVerseKeys - verseKey
        )
      }
    }

    if (shouldFetchSingle) {
      loadSingleAyahTafsir(book, verseKey)
    }
  }

  fun retryAyahTafsir(verseKey: String) {
    val book = _uiState.value.selectedTafsirBook
    _uiState.update { current ->
      current.copy(
        expandedTafsirVerseKeys = current.expandedTafsirVerseKeys + verseKey,
        loadingTafsirVerseKeys = current.loadingTafsirVerseKeys + verseKey,
        tafsirErrorVerseKeys = current.tafsirErrorVerseKeys - verseKey
      )
    }
    loadSingleAyahTafsir(book, verseKey)
  }

  private fun loadSingleAyahTafsir(book: TafsirBook, verseKey: String) {
    viewModelScope.launch {
      val text = ReaderTextRepository.getTafsirByAyah(
        tafsirId = book.quranComId,
        verseKey = verseKey,
        onBackgroundRefresh = { refreshed ->
          _uiState.update { current ->
            if (current.selectedTafsirBook.id == book.id) {
              current.copy(
                tafsirOverrides = current.tafsirOverrides + (verseKey to refreshed),
                tafsirErrorVerseKeys = current.tafsirErrorVerseKeys - verseKey
              )
            } else {
              current
            }
          }
        }
      )
      _uiState.update { current ->
        if (current.selectedTafsirBook.id != book.id) {
          current
        } else if (!text.isNullOrEmpty()) {
          current.copy(
            tafsirOverrides = current.tafsirOverrides + (verseKey to text),
            loadingTafsirVerseKeys = current.loadingTafsirVerseKeys - verseKey,
            tafsirErrorVerseKeys = current.tafsirErrorVerseKeys - verseKey,
            isLoadingTafsir = (current.loadingTafsirVerseKeys - verseKey).isNotEmpty()
          )
        } else {
          current.copy(
            loadingTafsirVerseKeys = current.loadingTafsirVerseKeys - verseKey,
            tafsirErrorVerseKeys = current.tafsirErrorVerseKeys + verseKey,
            isLoadingTafsir = (current.loadingTafsirVerseKeys - verseKey).isNotEmpty()
          )
        }
      }
    }
  }

  fun closeAyahTafsir(verseKey: String) {
    _uiState.update { current ->
      current.copy(
        expandedTafsirVerseKeys = current.expandedTafsirVerseKeys - verseKey,
        tafsirErrorVerseKeys = current.tafsirErrorVerseKeys - verseKey
      )
    }
  }

  private fun fetchExpandedTafsirsByAyah(book: TafsirBook, verseKeys: List<String>) {
    tafsirFetchJob?.cancel()
    if (verseKeys.isEmpty()) return
    tafsirFetchJob = viewModelScope.launch {
      _uiState.update {
        it.copy(
          isLoadingTafsir = true,
          loadingTafsirVerseKeys = it.loadingTafsirVerseKeys + verseKeys,
          tafsirErrorVerseKeys = it.tafsirErrorVerseKeys - verseKeys.toSet()
        )
      }
      val fetched = ReaderTextRepository.getTafsirResourceByAyahs(
        tafsirId = book.quranComId,
        verseKeys = verseKeys,
        storeAsTranslation = false,
        onBatchLoaded = { partial ->
          _uiState.update { current ->
            if (current.selectedTafsirBook.id == book.id) {
              current.copy(
                tafsirOverrides = current.tafsirOverrides + partial,
                loadingTafsirVerseKeys = current.loadingTafsirVerseKeys - partial.keys,
                tafsirErrorVerseKeys = current.tafsirErrorVerseKeys - partial.keys
              )
            } else {
              current
            }
          }
        },
        onBackgroundRefresh = { refreshed ->
          _uiState.update { current ->
            if (current.selectedTafsirBook.id == book.id) {
              current.copy(tafsirOverrides = current.tafsirOverrides + refreshed)
            } else {
              current
            }
          }
        }
      )
      val missingKeys = verseKeys.filterNot { fetched.containsKey(it) }.toSet()
      _uiState.update { current ->
        if (current.selectedTafsirBook.id == book.id) {
          current.copy(
            tafsirOverrides = current.tafsirOverrides + fetched,
            loadingTafsirVerseKeys = current.loadingTafsirVerseKeys - verseKeys.toSet(),
            tafsirErrorVerseKeys = (current.tafsirErrorVerseKeys - fetched.keys) + missingKeys,
            isLoadingTafsir = false
          )
        } else {
          current
        }
      }
    }
  }

  private fun refreshTranslationOverrides(book: TranslationBook, ayahs: List<Ayah>) {
    translationFetchJob?.cancel()
    if (book.isBundledOffline || ayahs.isEmpty()) {
      _uiState.update {
        it.copy(
          translationOverrides = emptyMap(),
          isLoadingTranslation = false,
          translationErrorMessage = null
        )
      }
      return
    }
    if (book.isTafsirResource) {
      // Arabic Meaning (ID 16): fetch via /tafsirs/16/by_ayah/{ayah_key}, prioritizing visible verses first
      val startIdx = _uiState.value.currentAyahIndex.coerceIn(0, ayahs.lastIndex)
      val prioritizedKeys = buildList(ayahs.size) {
        for (i in startIdx until ayahs.size) add(ayahs[i].verseKey)
        for (i in 0 until startIdx) add(ayahs[i].verseKey)
      }
      translationFetchJob = viewModelScope.launch {
        _uiState.update {
          it.copy(
            translationOverrides = emptyMap(),
            isLoadingTranslation = true,
            translationErrorMessage = null
          )
        }
        val loaded = ReaderTextRepository.getTafsirResourceByAyahs(
          tafsirId = book.quranComId,
          verseKeys = prioritizedKeys,
          storeAsTranslation = true,
          onBatchLoaded = { partial ->
            _uiState.update { current ->
              if (current.selectedTranslationBook.id == book.id) {
                current.copy(
                  translationOverrides = partial,
                  translationErrorMessage = null
                )
              } else {
                current
              }
            }
          },
          onBackgroundRefresh = { refreshed ->
            _uiState.update { current ->
              if (current.selectedTranslationBook.id == book.id) {
                current.copy(translationOverrides = current.translationOverrides + refreshed)
              } else {
                current
              }
            }
          }
        )
        _uiState.update { current ->
          if (current.selectedTranslationBook.id == book.id) {
            current.copy(
              translationOverrides = loaded,
              isLoadingTranslation = false,
              translationErrorMessage = if (loaded.isEmpty()) offlineTranslationMessage(book) else null
            )
          } else {
            current
          }
        }
      }
      return
    }

    val surahNumbers = ayahs.map { it.surahNumber }.distinct()
    // 0ms synchronous memory cache hit -> serve immediately without loading flash
    val immediateCached = ReaderTextRepository.getCachedTranslationsImmediate(book, surahNumbers)
    if (!immediateCached.isNullOrEmpty()) {
      _uiState.update {
        it.copy(
          translationOverrides = immediateCached,
          isLoadingTranslation = false,
          translationErrorMessage = null
        )
      }
    }

    translationFetchJob = viewModelScope.launch {
      if (immediateCached.isNullOrEmpty()) {
        _uiState.update {
          it.copy(
            translationOverrides = emptyMap(),
            isLoadingTranslation = true,
            translationErrorMessage = null
          )
        }
      }
      val merged = LinkedHashMap<String, String>()
      for (surahNum in surahNumbers) {
        merged.putAll(
          ReaderTextRepository.getTranslationsForSurah(
            book = book,
            surahNumber = surahNum,
            onBackgroundRefresh = { refreshed ->
              _uiState.update { current ->
                if (current.selectedTranslationBook.id == book.id) {
                  current.copy(
                    translationOverrides = current.translationOverrides + refreshed,
                    translationErrorMessage = null
                  )
                } else {
                  current
                }
              }
            }
          )
        )
      }
      _uiState.update { current ->
        if (current.selectedTranslationBook.id == book.id) {
          current.copy(
            translationOverrides = merged,
            isLoadingTranslation = false,
            translationErrorMessage = if (merged.isEmpty()) offlineTranslationMessage(book) else null
          )
        } else {
          current
        }
      }
    }
  }

  private fun offlineTranslationMessage(book: TranslationBook): String {
    return when (book.language) {
      ReaderTextLanguage.URDU -> "آپ آف لائن ہیں۔ ${book.name} لوڈ کرنے کے لیے انٹرنیٹ سے منسلک ہو کر دوبارہ کوشش کریں۔"
      ReaderTextLanguage.ARABIC -> "أنت غير متصل بالإنترنت. يرجى الاتصال لإعادة تحميل ${book.name}."
      ReaderTextLanguage.ENGLISH -> "You're offline and ${book.name} isn't cached yet. Connect to retry."
    }
  }

  fun stopAudio() {
    audioPlayer?.stop()
  }

  override fun onCleared() {
    audioPlayer?.stop()
    super.onCleared()
  }

  fun loadJuz(juzNumber: Int, initialAyahIndex: Int = 0) {
    audioPlayer?.stop()
    viewModelScope.launch {
      _uiState.update { it.copy(isLoading = true) }
      val currentLang = preferencesRepository.selectedLanguage.value
      
      // Load data strictly off the main UI thread with active language
      val juz = withContext(Dispatchers.IO) {
        quranRepository.getJuzByNumber(juzNumber)
      }
      val ayahs = withContext(Dispatchers.IO) {
        quranRepository.getAyahsForJuz(juzNumber, currentLang)
      }
      val targetIndex = initialAyahIndex.coerceIn(0, (ayahs.size - 1).coerceAtLeast(0))

      _uiState.update {
        it.copy(
          currentJuz = juz,
          currentSurah = null,
          ayahs = ayahs,
          selectedLanguage = currentLang,
          currentAyahIndex = targetIndex,
          expandedTafsirVerseKeys = emptySet(),
          loadingTafsirVerseKeys = emptySet(),
          tafsirErrorVerseKeys = emptySet(),
          isLoading = false
        )
      }

      refreshTranslationOverrides(_uiState.value.selectedTranslationBook, ayahs)

      if (ayahs.isNotEmpty()) {
        val currentAyah = ayahs[targetIndex]
        viewModelScope.launch(Dispatchers.IO) {
          updateLastRead(juzNumber, currentAyah)
        }
      }
    }
  }

  fun loadSurah(surahNumber: Int, initialAyahIndex: Int = 0) {
    audioPlayer?.stop()
    viewModelScope.launch {
      _uiState.update { it.copy(isLoading = true) }
      val currentLang = preferencesRepository.selectedLanguage.value

      val surah = withContext(Dispatchers.IO) {
        quranRepository.getSurahByNumber(surahNumber)
      }
      val ayahs = withContext(Dispatchers.IO) {
        quranRepository.getAyahsForSurah(surahNumber)
      }
      val targetIndex = initialAyahIndex.coerceIn(0, (ayahs.size - 1).coerceAtLeast(0))

      _uiState.update {
        it.copy(
          currentJuz = null,
          currentSurah = surah,
          ayahs = ayahs,
          selectedLanguage = currentLang,
          currentAyahIndex = targetIndex,
          expandedTafsirVerseKeys = emptySet(),
          loadingTafsirVerseKeys = emptySet(),
          tafsirErrorVerseKeys = emptySet(),
          isLoading = false
        )
      }

      refreshTranslationOverrides(_uiState.value.selectedTranslationBook, ayahs)

      if (ayahs.isNotEmpty()) {
        val currentAyah = ayahs[targetIndex]
        viewModelScope.launch(Dispatchers.IO) {
          updateLastRead(currentAyah.juzNumber, currentAyah)
        }
      }
    }
  }

  fun setReadingMode(mode: ReadingMode) {
    viewModelScope.launch(Dispatchers.IO) {
      preferencesRepository.setReadingMode(mode)
    }
    _uiState.update { it.copy(readingMode = mode) }
  }

  fun setArabicFontSize(size: Float) {
    val clamped = size.coerceIn(20f, 44f)
    viewModelScope.launch(Dispatchers.IO) {
      preferencesRepository.setArabicFontSize(clamped)
    }
    _uiState.update { it.copy(arabicFontSize = clamped) }
  }

  fun setTranslationFontSize(size: Float) {
    val clamped = size.coerceIn(12f, 26f)
    viewModelScope.launch(Dispatchers.IO) {
      preferencesRepository.setTranslationFontSize(clamped)
    }
    _uiState.update { it.copy(translationFontSize = clamped) }
  }

  fun setLanguage(languageCode: String) {
    viewModelScope.launch {
      withContext(Dispatchers.IO) {
        preferencesRepository.setSelectedLanguage(languageCode)
      }
      _uiState.update { it.copy(selectedLanguage = languageCode) }
      
      // Refresh currently loaded Juz in the new language immediately
      val juzNum = _uiState.value.currentJuz?.number ?: 1
      val updatedAyahs = withContext(Dispatchers.IO) {
        quranRepository.getAyahsForJuz(juzNum, languageCode)
      }
      _uiState.update { it.copy(ayahs = updatedAyahs) }
    }
  }

  fun startAutoScroll() {
    _uiState.update {
      it.copy(
        isAutoScrollActive = true,
        isAutoScrollPlaying = true
      )
    }
  }

  fun toggleAutoScroll() {
    val next = !_uiState.value.isAutoScrollActive
    _uiState.value = _uiState.value.copy(
      isAutoScrollActive = next,
      isAutoScrollPlaying = next
    )
  }

  fun toggleAutoScrollPlay() {
    _uiState.value = _uiState.value.copy(
      isAutoScrollPlaying = !_uiState.value.isAutoScrollPlaying
    )
  }

  fun pauseAutoScroll() {
    _uiState.update { it.copy(isAutoScrollPlaying = false) }
  }

  fun resumeAutoScroll() {
    _uiState.update { it.copy(isAutoScrollPlaying = true) }
  }

  fun decreaseAutoScrollSpeed() {
    val newSpeed = (_uiState.value.autoScrollSpeed - 1.0f).coerceIn(1.0f, 5.0f)
    viewModelScope.launch(Dispatchers.IO) {
      preferencesRepository.setAutoScrollSpeed(newSpeed)
    }
    _uiState.update { it.copy(autoScrollSpeed = newSpeed) }
  }

  fun increaseAutoScrollSpeed() {
    val newSpeed = (_uiState.value.autoScrollSpeed + 1.0f).coerceIn(1.0f, 5.0f)
    viewModelScope.launch(Dispatchers.IO) {
      preferencesRepository.setAutoScrollSpeed(newSpeed)
    }
    _uiState.update { it.copy(autoScrollSpeed = newSpeed) }
  }

  fun setAutoScrollSpeed(speed: Float) {
    val clamped = speed.coerceIn(1.0f, 5.0f)
    viewModelScope.launch(Dispatchers.IO) {
      preferencesRepository.setAutoScrollSpeed(clamped)
    }
    _uiState.update { it.copy(autoScrollSpeed = clamped) }
  }

  fun closeAutoScroll() {
    _uiState.update {
      it.copy(
        isAutoScrollActive = false,
        isAutoScrollPlaying = false
      )
    }
  }

  fun toggleBookmark(ayah: Ayah) {
    viewModelScope.launch(Dispatchers.IO) {
      val isCurrentlyBookmarked = _uiState.value.bookmarkedVerseKeys.contains(ayah.verseKey)
      val entity = BookmarkEntity(
        juzNumber = ayah.juzNumber,
        surahNumber = ayah.surahNumber,
        surahNameArabic = ayah.surahNameArabic,
        surahNameEnglish = ayah.surahNameEnglish,
        ayahNumber = ayah.ayahNumber,
        arabicTextPreview = ayah.arabicTextFor(_uiState.value.mushafScript),
        translationPreview = ayah.englishTranslation
      )
      bookmarkRepository.toggleBookmark(entity, isCurrentlyBookmarked)
    }
  }

  fun onAyahVisible(index: Int) {
    val ayahs = _uiState.value.ayahs
    if (index in ayahs.indices && index != _uiState.value.currentAyahIndex) {
      _uiState.value = _uiState.value.copy(currentAyahIndex = index)
      
      // Debounce saving last read position to IO thread to prevent UI thread stutter while scrolling
      lastReadJob?.cancel()
      lastReadJob = viewModelScope.launch(Dispatchers.IO) {
        delay(600L) // Wait until scroll motion settles
        val ayah = ayahs.getOrNull(index) ?: return@launch
        updateLastRead(ayah.juzNumber, ayah)
      }
    }
  }

  private fun updateLastRead(juzNumber: Int, ayah: Ayah) {
    preferencesRepository.saveLastRead(
      LastReadPosition(
        juzNumber = juzNumber,
        surahNumber = ayah.surahNumber,
        surahNameArabic = ayah.surahNameArabic,
        surahNameEnglish = ayah.surahNameEnglish,
        ayahNumber = ayah.ayahNumber,
        readingMode = _uiState.value.readingMode,
        timestamp = System.currentTimeMillis()
      )
    )
  }
}
