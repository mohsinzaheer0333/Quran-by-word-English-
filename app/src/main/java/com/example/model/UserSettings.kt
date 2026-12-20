package com.example.model

enum class AppTheme(
  val index: Int,
  val displayName: String,
  val shortName: String,
  val isDark: Boolean
) {
  THEME_1_IVORY_EMERALD(
    index = 1,
    displayName = "Ivory & Emerald",
    shortName = "Ivory",
    isDark = false
  ),
  THEME_2_ROYAL_SAPPHIRE(
    index = 2,
    displayName = "Royal Sapphire & Pearl",
    shortName = "Sapphire",
    isDark = false
  ),
  THEME_3_ROYAL_PARCHMENT(
    index = 3,
    displayName = "Royal Parchment / Sepia",
    shortName = "Sepia",
    isDark = false
  ),
  THEME_4_MIDNIGHT_SLATE(
    index = 4,
    displayName = "Midnight Slate",
    shortName = "Midnight",
    isDark = true
  ),
  THEME_5_ROYAL_OUD(
    index = 5,
    displayName = "Royal Oud & Espresso",
    shortName = "Royal Oud",
    isDark = true
  ),
  THEME_6_KAABA_KISWAH(
    index = 6,
    displayName = "Kaaba Kiswah 24K Gold",
    shortName = "Kiswah Gold",
    isDark = true
  );

  val pillBadgeText: String
    get() = "${index}/6 • $shortName"

  fun next(): AppTheme {
    val all = entries
    return all[(ordinal + 1) % all.size]
  }

  companion object {
    val DEFAULT: AppTheme = THEME_1_IVORY_EMERALD

    fun fromNameOrDefault(name: String?): AppTheme {
      if (name.isNullOrBlank()) return DEFAULT
      return entries.firstOrNull { it.name == name } ?: DEFAULT
    }
  }
}

enum class ThemeMode {
  LIGHT,
  DARK,
  SYSTEM
}

enum class ReadingMode {
  CONTINUOUS,
  SWIPE
}

enum class MushafScript(val label: String) {
  UTHMANI("Madinah (Uthmani)"),
  INDOPAK("Indo-Pak Script")
}

enum class MushafPaperMode(val label: String) {
  CLASSIC_CREAM("Classic Cream"),
  MIDNIGHT_NAVY("Midnight Navy")
}

@androidx.compose.runtime.Immutable
data class TranslationLanguage(
  val code: String,
  val displayName: String,
  val nativeName: String,
  val isAvailable: Boolean = true
)

@androidx.compose.runtime.Immutable
data class LastReadPosition(
  val juzNumber: Int = 1,
  val surahNumber: Int = 1,
  val surahNameArabic: String = "الفاتحة",
  val surahNameEnglish: String = "Al-Fatihah",
  val ayahNumber: Int = 1,
  val readingMode: ReadingMode = ReadingMode.CONTINUOUS,
  val timestamp: Long = System.currentTimeMillis()
)
