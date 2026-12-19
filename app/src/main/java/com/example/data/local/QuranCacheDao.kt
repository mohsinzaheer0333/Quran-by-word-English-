package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface QuranCacheDao {

  @Query("SELECT * FROM cached_surah_verses WHERE surahNumber = :surahNumber ORDER BY ayahNumber ASC")
  fun observeSurahVerses(surahNumber: Int): Flow<List<CachedSurahVerseEntity>>

  @Query("SELECT * FROM cached_surah_verses WHERE surahNumber = :surahNumber ORDER BY ayahNumber ASC")
  suspend fun getSurahVerses(surahNumber: Int): List<CachedSurahVerseEntity>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertSurahVerses(verses: List<CachedSurahVerseEntity>)

  @Query("SELECT * FROM cached_translations WHERE resourceId = :resourceId AND surahNumber = :surahNumber")
  fun observeTranslationsForSurah(resourceId: Int, surahNumber: Int): Flow<List<CachedTranslationEntity>>

  @Query("SELECT * FROM cached_translations WHERE resourceId = :resourceId AND surahNumber = :surahNumber")
  suspend fun getTranslationsForSurah(resourceId: Int, surahNumber: Int): List<CachedTranslationEntity>

  @Query("SELECT * FROM cached_translations WHERE resourceId = :resourceId AND verseKey = :verseKey LIMIT 1")
  suspend fun getTranslationByAyah(resourceId: Int, verseKey: String): CachedTranslationEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertTranslations(entries: List<CachedTranslationEntity>)

  @Query("SELECT * FROM cached_tafsirs WHERE tafsirId = :tafsirId AND verseKey = :verseKey LIMIT 1")
  fun observeTafsirByAyah(tafsirId: Int, verseKey: String): Flow<CachedTafsirEntity?>

  @Query("SELECT * FROM cached_tafsirs WHERE tafsirId = :tafsirId AND verseKey = :verseKey LIMIT 1")
  suspend fun getTafsirByAyah(tafsirId: Int, verseKey: String): CachedTafsirEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertTafsir(entry: CachedTafsirEntity)
}
