package com.example.data.repository

import android.content.Context
import android.content.SharedPreferences
import com.example.model.LastReadPosition
import com.example.model.MushafPaperMode
import com.example.model.MushafScript
import com.example.model.ReadingMode
import com.example.model.ThemeMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class PreferencesRepository(context: Context) {
  private val prefs: SharedPreferences =
    context.applicationContext.getSharedPreferences("noor_quran_prefs", Context.MODE_PRIVATE)

  private val _appTheme = MutableStateFlow(getStoredAppTheme())
  val appTheme: StateFlow<com.example.model.AppTheme> = _appTheme.asStateFlow()

  private val _themeMode = MutableStateFlow(getStoredThemeMode())
  val themeMode: StateFlow<ThemeMode> = _themeMode.asStateFlow()

  private val _selectedLanguage = MutableStateFlow(prefs.getString(KEY_LANGUAGE, "en") ?: "en")
  val selectedLanguage: StateFlow<String> = _selectedLanguage.asStateFlow()

  private val _readingMode = MutableStateFlow(getStoredReadingMode())
  val readingMode: StateFlow<ReadingMode> = _readingMode.asStateFlow()

  private val _arabicFontSize = MutableStateFlow(prefs.getFloat(KEY_ARABIC_FONT_SIZE, 32f))
  val arabicFontSize: StateFlow<Float> = _arabicFontSize.asStateFlow()

  private val _translationFontSize = MutableStateFlow(prefs.getFloat(KEY_TRANS_FONT_SIZE, 16f))
  val translationFontSize: StateFlow<Float> = _translationFontSize.asStateFlow()

  private val _autoScrollSpeed = MutableStateFlow(prefs.getFloat(KEY_AUTO_SCROLL_SPEED, 2.0f).coerceIn(1.0f, 5.0f))
  val autoScrollSpeed: StateFlow<Float> = _autoScrollSpeed.asStateFlow()

  private val _lastReadPosition = MutableStateFlow(getStoredLastRead())
  val lastReadPosition: StateFlow<LastReadPosition> = _lastReadPosition.asStateFlow()

  private val _mushafScript = MutableStateFlow(getStoredMushafScript())
  val mushafScript: StateFlow<MushafScript> = _mushafScript.asStateFlow()

  private val _mushafPaperMode = MutableStateFlow(getStoredMushafPaperMode())
  val mushafPaperMode: StateFlow<MushafPaperMode> = _mushafPaperMode.asStateFlow()

  private val _mushafPageMadinah = MutableStateFlow(prefs.getInt(KEY_MUSHAF_PAGE_MADINAH, 1).coerceIn(1, 604))
  val mushafPageMadinah: StateFlow<Int> = _mushafPageMadinah.asStateFlow()

  private val _mushafPageIndopak = MutableStateFlow(prefs.getInt(KEY_MUSHAF_PAGE_INDOPAK, 1).coerceIn(1, 548))
  val mushafPageIndopak: StateFlow<Int> = _mushafPageIndopak.asStateFlow()

  private val _tajweedEnabled = MutableStateFlow(prefs.getBoolean(KEY_MUSHAF_TAJWEED_ENABLED, true))
  val tajweedEnabled: StateFlow<Boolean> = _tajweedEnabled.asStateFlow()

  private val _showWordTransliteration = MutableStateFlow(prefs.getBoolean(KEY_SHOW_WORD_TRANSLITERATION, false))
  val showWordTransliteration: StateFlow<Boolean> = _showWordTransliteration.asStateFlow()

  private val _showWordMeaning = MutableStateFlow(prefs.getBoolean(KEY_SHOW_WORD_MEANING, true))
  val showWordMeaning: StateFlow<Boolean> = _showWordMeaning.asStateFlow()

  private val _translationScale = MutableStateFlow(
    prefs.getFloat(KEY_TRANSLATION_SCALE, 1.0f).coerceIn(0.80f, 1.30f)
  )
  val translationScale: StateFlow<Float> = _translationScale.asStateFlow()

  private val _speakEnglishAfterWord = MutableStateFlow(prefs.getBoolean(KEY_SPEAK_ENGLISH_AFTER_WORD, false))
  val speakEnglishAfterWord: StateFlow<Boolean> = _speakEnglishAfterWord.asStateFlow()

  private val _audioPlaybackSpeed = MutableStateFlow(
    sanitizeAudioSpeed(prefs.getFloat(KEY_AUDIO_PLAYBACK_SPEED, 1.0f))
  )
  val audioPlaybackSpeed: StateFlow<Float> = _audioPlaybackSpeed.asStateFlow()

  private val _selectedQariId = MutableStateFlow(
    prefs.getString(KEY_SELECTED_QARI_ID, "alafasy") ?: "alafasy"
  )
  val selectedQariId: StateFlow<String> = _selectedQariId.asStateFlow()

  private val _pageScale = MutableStateFlow(
    prefs.getFloat(KEY_PAGE_SCALE, 0.80f).coerceIn(0.50f, 1.15f)
  )
  val pageScale: StateFlow<Float> = _pageScale.asStateFlow()

  private val _selectedTranslationBookId = MutableStateFlow(
    prefs.getString(KEY_TRANSLATION_BOOK_ID, "en_saheeh") ?: "en_saheeh"
  )
  val selectedTranslationBookId: StateFlow<String> = _selectedTranslationBookId.asStateFlow()

  private val _selectedTafsirBookId = MutableStateFlow(
    prefs.getString(KEY_TAFSIR_BOOK_ID, "en_ibn_kathir") ?: "en_ibn_kathir"
  )
  val selectedTafsirBookId: StateFlow<String> = _selectedTafsirBookId.asStateFlow()

  private val _isTranslationVisible = MutableStateFlow(
    prefs.getBoolean(KEY_TRANSLATION_VISIBLE, true)
  )
  val isTranslationVisible: StateFlow<Boolean> = _isTranslationVisible.asStateFlow()

  private val _isTafsirVisible = MutableStateFlow(
    prefs.getBoolean(KEY_TAFSIR_VISIBLE, false)
  )
  val isTafsirVisible: StateFlow<Boolean> = _isTafsirVisible.asStateFlow()

  private fun sanitizeAudioSpeed(raw: Float): Float =
    com.example.audio.QuranAudioUrls.sanitizeSpeed(raw)

  private fun getStoredAppTheme(): com.example.model.AppTheme {
    val storedName = prefs.getString(KEY_APP_THEME, null)
    if (!storedName.isNullOrBlank()) {
      return com.example.model.AppTheme.fromNameOrDefault(storedName)
    }
    return when (getStoredThemeMode()) {
      ThemeMode.DARK -> com.example.model.AppTheme.THEME_4_MIDNIGHT_SLATE
      else -> com.example.model.AppTheme.THEME_1_IVORY_EMERALD
    }
  }

  private fun getStoredThemeMode(): ThemeMode {
    val name = prefs.getString(KEY_THEME, ThemeMode.SYSTEM.name) ?: ThemeMode.SYSTEM.name
    return try {
      ThemeMode.valueOf(name)
    } catch (_: Exception) {
      ThemeMode.SYSTEM
    }
  }

  private fun getStoredReadingMode(): ReadingMode {
    val name = prefs.getString(KEY_READING_MODE, ReadingMode.CONTINUOUS.name) ?: ReadingMode.CONTINUOUS.name
    return try {
      ReadingMode.valueOf(name)
    } catch (_: Exception) {
      ReadingMode.CONTINUOUS
    }
  }

  private fun getStoredMushafScript(): MushafScript {
    val name = prefs.getString(KEY_MUSHAF_SCRIPT, MushafScript.UTHMANI.name) ?: MushafScript.UTHMANI.name
    return try {
      MushafScript.valueOf(name)
    } catch (_: Exception) {
      MushafScript.UTHMANI
    }
  }

  private fun getStoredMushafPaperMode(): MushafPaperMode {
    val name = prefs.getString(KEY_MUSHAF_PAPER_MODE, MushafPaperMode.MIDNIGHT_NAVY.name)
      ?: MushafPaperMode.MIDNIGHT_NAVY.name
    return try {
      MushafPaperMode.valueOf(name)
    } catch (_: Exception) {
      MushafPaperMode.MIDNIGHT_NAVY
    }
  }

  private fun getStoredLastRead(): LastReadPosition {
    return LastReadPosition(
      juzNumber = prefs.getInt(KEY_LAST_JUZ, 1),
      surahNumber = prefs.getInt(KEY_LAST_SURAH, 1),
      surahNameArabic = prefs.getString(KEY_LAST_SURAH_ARABIC, "الفاتحة") ?: "الفاتحة",
      surahNameEnglish = prefs.getString(KEY_LAST_SURAH_ENGLISH, "Al-Fatihah") ?: "Al-Fatihah",
      ayahNumber = prefs.getInt(KEY_LAST_AYAH, 1),
      readingMode = getStoredReadingMode(),
      timestamp = prefs.getLong(KEY_LAST_TIME, System.currentTimeMillis())
    )
  }

  fun setAppTheme(theme: com.example.model.AppTheme) {
    val mode = if (theme.isDark) ThemeMode.DARK else ThemeMode.LIGHT
    prefs.edit()
      .putString(KEY_APP_THEME, theme.name)
      .putString(KEY_THEME, mode.name)
      .apply()
    _appTheme.value = theme
    _themeMode.value = mode
  }

  fun cycleAppTheme(): com.example.model.AppTheme {
    val next = _appTheme.value.next()
    setAppTheme(next)
    return next
  }

  fun setThemeMode(mode: ThemeMode) {
    val mappedTheme = when (mode) {
      ThemeMode.LIGHT -> if (!_appTheme.value.isDark) _appTheme.value else com.example.model.AppTheme.THEME_1_IVORY_EMERALD
      ThemeMode.DARK -> if (_appTheme.value.isDark) _appTheme.value else com.example.model.AppTheme.THEME_4_MIDNIGHT_SLATE
      ThemeMode.SYSTEM -> _appTheme.value
    }
    prefs.edit()
      .putString(KEY_THEME, mode.name)
      .putString(KEY_APP_THEME, mappedTheme.name)
      .apply()
    _themeMode.value = mode
    _appTheme.value = mappedTheme
  }

  fun setSelectedLanguage(languageCode: String) {
    prefs.edit().putString(KEY_LANGUAGE, languageCode).apply()
    _selectedLanguage.value = languageCode
  }

  fun setReadingMode(mode: ReadingMode) {
    prefs.edit().putString(KEY_READING_MODE, mode.name).apply()
    _readingMode.value = mode
  }

  fun setArabicFontSize(size: Float) {
    prefs.edit().putFloat(KEY_ARABIC_FONT_SIZE, size).apply()
    _arabicFontSize.value = size
  }

  fun setTranslationFontSize(size: Float) {
    prefs.edit().putFloat(KEY_TRANS_FONT_SIZE, size).apply()
    _translationFontSize.value = size
  }

  fun setAutoScrollSpeed(speed: Float) {
    val clamped = speed.coerceIn(1.0f, 5.0f)
    prefs.edit().putFloat(KEY_AUTO_SCROLL_SPEED, clamped).apply()
    _autoScrollSpeed.value = clamped
  }

  fun setMushafScript(script: MushafScript) {
    prefs.edit().putString(KEY_MUSHAF_SCRIPT, script.name).apply()
    _mushafScript.value = script
  }

  fun setMushafPaperMode(mode: MushafPaperMode) {
    prefs.edit().putString(KEY_MUSHAF_PAPER_MODE, mode.name).apply()
    _mushafPaperMode.value = mode
  }

  fun setMushafPage(script: MushafScript, pageNumber: Int) {
    when (script) {
      MushafScript.UTHMANI -> {
        val clamped = pageNumber.coerceIn(1, 604)
        prefs.edit().putInt(KEY_MUSHAF_PAGE_MADINAH, clamped).apply()
        _mushafPageMadinah.value = clamped
      }
      MushafScript.INDOPAK -> {
        val clamped = pageNumber.coerceIn(1, 548)
        prefs.edit().putInt(KEY_MUSHAF_PAGE_INDOPAK, clamped).apply()
        _mushafPageIndopak.value = clamped
      }
    }
  }

  fun setTajweedEnabled(enabled: Boolean) {
    prefs.edit().putBoolean(KEY_MUSHAF_TAJWEED_ENABLED, enabled).apply()
    _tajweedEnabled.value = enabled
  }

  fun setShowWordTransliteration(enabled: Boolean) {
    prefs.edit().putBoolean(KEY_SHOW_WORD_TRANSLITERATION, enabled).apply()
    _showWordTransliteration.value = enabled
  }

  fun setShowWordMeaning(enabled: Boolean) {
    prefs.edit().putBoolean(KEY_SHOW_WORD_MEANING, enabled).apply()
    _showWordMeaning.value = enabled
  }

  fun setTranslationScale(scale: Float) {
    val snapped = (kotlin.math.round(scale.coerceIn(0.80f, 1.30f) * 20f) / 20f).coerceIn(0.80f, 1.30f)
    prefs.edit().putFloat(KEY_TRANSLATION_SCALE, snapped).apply()
    _translationScale.value = snapped
  }

  fun setSpeakEnglishAfterWord(enabled: Boolean) {
    prefs.edit().putBoolean(KEY_SPEAK_ENGLISH_AFTER_WORD, enabled).apply()
    _speakEnglishAfterWord.value = enabled
  }

  fun setAudioPlaybackSpeed(speed: Float) {
    val sanitized = sanitizeAudioSpeed(speed)
    prefs.edit().putFloat(KEY_AUDIO_PLAYBACK_SPEED, sanitized).apply()
    _audioPlaybackSpeed.value = sanitized
  }

  fun setSelectedQariId(qariId: String) {
    prefs.edit().putString(KEY_SELECTED_QARI_ID, qariId).apply()
    _selectedQariId.value = qariId
  }

  fun setPageScale(scale: Float) {
    val snapped = (kotlin.math.round(scale.coerceIn(0.50f, 1.15f) * 20f) / 20f).coerceIn(0.50f, 1.15f)
    prefs.edit().putFloat(KEY_PAGE_SCALE, snapped).apply()
    _pageScale.value = snapped
  }

  fun setSelectedTranslationBookId(bookId: String) {
    prefs.edit().putString(KEY_TRANSLATION_BOOK_ID, bookId).apply()
    _selectedTranslationBookId.value = bookId
  }

  fun setSelectedTafsirBookId(bookId: String) {
    prefs.edit().putString(KEY_TAFSIR_BOOK_ID, bookId).apply()
    _selectedTafsirBookId.value = bookId
  }

  fun setTranslationVisible(visible: Boolean) {
    prefs.edit().putBoolean(KEY_TRANSLATION_VISIBLE, visible).apply()
    _isTranslationVisible.value = visible
  }

  fun setTafsirVisible(visible: Boolean) {
    prefs.edit().putBoolean(KEY_TAFSIR_VISIBLE, visible).apply()
    _isTafsirVisible.value = visible
  }

  fun saveLastRead(position: LastReadPosition) {
    val current = _lastReadPosition.value
    if (current.juzNumber == position.juzNumber &&
        current.surahNumber == position.surahNumber &&
        current.ayahNumber == position.ayahNumber) {
      return
    }
    prefs.edit()
      .putInt(KEY_LAST_JUZ, position.juzNumber)
      .putInt(KEY_LAST_SURAH, position.surahNumber)
      .putString(KEY_LAST_SURAH_ARABIC, position.surahNameArabic)
      .putString(KEY_LAST_SURAH_ENGLISH, position.surahNameEnglish)
      .putInt(KEY_LAST_AYAH, position.ayahNumber)
      .putLong(KEY_LAST_TIME, position.timestamp)
      .apply()
    _lastReadPosition.value = position
  }

  companion object {
    private const val KEY_APP_THEME = "key_app_theme_6"
    private const val KEY_THEME = "key_theme_mode"
    private const val KEY_LANGUAGE = "key_language"
    private const val KEY_READING_MODE = "key_reading_mode"
    private const val KEY_ARABIC_FONT_SIZE = "key_arabic_font_size"
    private const val KEY_TRANS_FONT_SIZE = "key_trans_font_size"
    private const val KEY_AUTO_SCROLL_SPEED = "key_auto_scroll_speed"
    private const val KEY_LAST_JUZ = "key_last_juz"
    private const val KEY_LAST_SURAH = "key_last_surah"
    private const val KEY_LAST_SURAH_ARABIC = "key_last_surah_arabic"
    private const val KEY_LAST_SURAH_ENGLISH = "key_last_surah_english"
    private const val KEY_LAST_AYAH = "key_last_ayah"
    private const val KEY_LAST_TIME = "key_last_time"
    private const val KEY_MUSHAF_SCRIPT = "key_mushaf_script"
    private const val KEY_MUSHAF_PAPER_MODE = "key_mushaf_paper_mode"
    private const val KEY_MUSHAF_PAGE_MADINAH = "key_mushaf_page_madinah"
    private const val KEY_MUSHAF_PAGE_INDOPAK = "key_mushaf_page_indopak"
    private const val KEY_MUSHAF_TAJWEED_ENABLED = "key_mushaf_tajweed_enabled"
    private const val KEY_SHOW_WORD_TRANSLITERATION = "key_show_word_transliteration"
    private const val KEY_SHOW_WORD_MEANING = "key_show_word_meaning"
    private const val KEY_TRANSLATION_SCALE = "key_reader_translation_scale_v1"
    private const val KEY_SPEAK_ENGLISH_AFTER_WORD = "key_speak_english_after_word"
    private const val KEY_AUDIO_PLAYBACK_SPEED = "key_audio_playback_speed"
    private const val KEY_SELECTED_QARI_ID = "key_selected_qari_id"
    private const val KEY_PAGE_SCALE = "key_reader_page_scale_v2"
    private const val KEY_TRANSLATION_BOOK_ID = "key_reader_translation_book_id"
    private const val KEY_TRANSLATION_VISIBLE = "key_reader_translation_visible"
    private const val KEY_TAFSIR_BOOK_ID = "key_reader_tafsir_book_id"
    private const val KEY_TAFSIR_VISIBLE = "key_reader_tafsir_visible"
  }
}
