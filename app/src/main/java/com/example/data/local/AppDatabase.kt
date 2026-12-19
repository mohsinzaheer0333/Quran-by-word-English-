package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
  entities = [
    BookmarkEntity::class,
    NoteEntity::class,
    CachedSurahVerseEntity::class,
    CachedTranslationEntity::class,
    CachedTafsirEntity::class
  ],
  version = 3,
  exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
  abstract fun bookmarkDao(): BookmarkDao
  abstract fun noteDao(): NoteDao
  abstract fun quranCacheDao(): QuranCacheDao

  companion object {
    @Volatile
    private var INSTANCE: AppDatabase? = null

    private val MIGRATION_1_2 = object : Migration(1, 2) {
      override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE bookmarks ADD COLUMN isMushafPage INTEGER NOT NULL DEFAULT 0")
        db.execSQL("ALTER TABLE bookmarks ADD COLUMN mushafPageNumber INTEGER NOT NULL DEFAULT 0")
        db.execSQL(
          """
          CREATE TABLE IF NOT EXISTS `notes` (
            `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
            `title` TEXT NOT NULL,
            `content` TEXT NOT NULL,
            `surahNumber` INTEGER,
            `surahNameEnglish` TEXT,
            `ayahNumber` INTEGER,
            `timestamp` INTEGER NOT NULL
          )
          """.trimIndent()
        )
      }
    }

    private val MIGRATION_2_3 = object : Migration(2, 3) {
      override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
          """
          CREATE TABLE IF NOT EXISTS `cached_surah_verses` (
            `verseKey` TEXT NOT NULL,
            `surahNumber` INTEGER NOT NULL,
            `ayahNumber` INTEGER NOT NULL,
            `juzNumber` INTEGER NOT NULL,
            `surahNameArabic` TEXT NOT NULL,
            `surahNameEnglish` TEXT NOT NULL,
            `arabicText` TEXT NOT NULL,
            `arabicTextIndopak` TEXT NOT NULL,
            `englishTranslation` TEXT NOT NULL,
            `wordsJson` TEXT NOT NULL,
            `cachedAt` INTEGER NOT NULL,
            PRIMARY KEY(`verseKey`)
          )
          """.trimIndent()
        )
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_cached_surah_verses_surahNumber` ON `cached_surah_verses` (`surahNumber`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_cached_surah_verses_juzNumber` ON `cached_surah_verses` (`juzNumber`)")

        db.execSQL(
          """
          CREATE TABLE IF NOT EXISTS `cached_translations` (
            `cacheKey` TEXT NOT NULL,
            `resourceId` INTEGER NOT NULL,
            `surahNumber` INTEGER NOT NULL,
            `verseKey` TEXT NOT NULL,
            `text` TEXT NOT NULL,
            `cachedAt` INTEGER NOT NULL,
            PRIMARY KEY(`cacheKey`)
          )
          """.trimIndent()
        )
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_cached_translations_resourceId_surahNumber` ON `cached_translations` (`resourceId`, `surahNumber`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_cached_translations_resourceId_verseKey` ON `cached_translations` (`resourceId`, `verseKey`)")

        db.execSQL(
          """
          CREATE TABLE IF NOT EXISTS `cached_tafsirs` (
            `cacheKey` TEXT NOT NULL,
            `tafsirId` INTEGER NOT NULL,
            `surahNumber` INTEGER NOT NULL,
            `verseKey` TEXT NOT NULL,
            `text` TEXT NOT NULL,
            `cachedAt` INTEGER NOT NULL,
            PRIMARY KEY(`cacheKey`)
          )
          """.trimIndent()
        )
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_cached_tafsirs_tafsirId_verseKey` ON `cached_tafsirs` (`tafsirId`, `verseKey`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_cached_tafsirs_tafsirId_surahNumber` ON `cached_tafsirs` (`tafsirId`, `surahNumber`)")
      }
    }

    fun getDatabase(context: Context): AppDatabase {
      return INSTANCE ?: synchronized(this) {
        val instance = Room.databaseBuilder(
          context.applicationContext,
          AppDatabase::class.java,
          "noor_quran_database"
        )
          .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
          .fallbackToDestructiveMigration(dropAllTables = true)
          .build()
        INSTANCE = instance
        instance
      }
    }
  }
}
