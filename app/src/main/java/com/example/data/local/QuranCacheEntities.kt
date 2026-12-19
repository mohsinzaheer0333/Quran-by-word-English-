package com.example.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Persistent Room cache for Surah verses with a [cachedAt] epoch millisecond timestamp.
 * Enables instant 0ms repeat opens and 7-day background staleness checks.
 */
@Entity(
  tableName = "cached_surah_verses",
  indices = [
    Index(value = ["surahNumber"]),
    Index(value = ["juzNumber"])
  ]
)
data class CachedSurahVerseEntity(
  @PrimaryKey val verseKey: String,
  val surahNumber: Int,
  val ayahNumber: Int,
  val juzNumber: Int,
  val surahNameArabic: String,
  val surahNameEnglish: String,
  val arabicText: String,
  val arabicTextIndopak: String,
  val englishTranslation: String,
  val wordsJson: String,
  val cachedAt: Long
)

/**
 * Persistent Room cache for Quran Foundation API v4 translations (and Arabic Meaning ID 16)
 * keyed by `"${resourceId}_${verseKey}"` with a [cachedAt] timestamp.
 */
@Entity(
  tableName = "cached_translations",
  indices = [
    Index(value = ["resourceId", "surahNumber"]),
    Index(value = ["resourceId", "verseKey"])
  ]
)
data class CachedTranslationEntity(
  @PrimaryKey val cacheKey: String,
  val resourceId: Int,
  val surahNumber: Int,
  val verseKey: String,
  val text: String,
  val cachedAt: Long
)

/**
 * Persistent Room cache for lazily fetched per-ayah tafsirs from Quran Foundation API v4,
 * keyed by `"${tafsirId}_${verseKey}"` with a [cachedAt] timestamp.
 */
@Entity(
  tableName = "cached_tafsirs",
  indices = [
    Index(value = ["tafsirId", "verseKey"]),
    Index(value = ["tafsirId", "surahNumber"])
  ]
)
data class CachedTafsirEntity(
  @PrimaryKey val cacheKey: String,
  val tafsirId: Int,
  val surahNumber: Int,
  val verseKey: String,
  val text: String,
  val cachedAt: Long
)
