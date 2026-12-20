package com.example.ui.reader

import androidx.compose.runtime.Immutable
import com.example.audio.QariCatalog
import com.example.audio.QariInfo
import com.example.data.local.CachedTafsirEntity
import com.example.data.local.CachedTranslationEntity
import com.example.data.local.QuranCacheDao
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedReader
import java.io.File
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.ConcurrentHashMap

enum class ReaderTextLanguage(
  val displayName: String,
  val fly1Label: String,
  val badge: String,
  val isRtl: Boolean
) {
  ARABIC("Arabic", "العربية", "AR", isRtl = true),
  ENGLISH("English", "English", "EN", isRtl = false),
  URDU("Urdu", "اردو", "UR", isRtl = true)
}

@Immutable
data class TafsirBook(
  val id: String,
  val name: String,
  val shortName: String,
  val author: String,
  val language: ReaderTextLanguage,
  val quranComId: Int
) {
  val subtitle: String get() = author
}

@Immutable
data class TranslationBook(
  val id: String,
  val name: String,
  val shortName: String,
  val author: String,
  val language: ReaderTextLanguage,
  val quranComId: Int,
  val isBundledOffline: Boolean = false,
  val isTafsirResource: Boolean = false
) {
  val subtitle: String get() = author
}

@Immutable
data class QariDropdownEntry(
  val qariId: String,
  val shortName: String,
  val displayTitle: String,
  val subtitle: String
)

object ReaderTextCatalog {
  // Exact fly1 language order: اردو, English, العربية
  val FLY1_LANGUAGE_ORDER = listOf(
    ReaderTextLanguage.URDU,
    ReaderTextLanguage.ENGLISH,
    ReaderTextLanguage.ARABIC
  )

  val TAFSIR_LANGUAGE_ORDER = FLY1_LANGUAGE_ORDER
  val TRANSLATION_LANGUAGE_ORDER = FLY1_LANGUAGE_ORDER

  fun tafsirFly2Header(language: ReaderTextLanguage): String = when (language) {
    ReaderTextLanguage.ARABIC -> "التفاسير العربية (${tafsirsForLanguage(language).size})"
    ReaderTextLanguage.ENGLISH -> "English Tafsirs (${tafsirsForLanguage(language).size})"
    ReaderTextLanguage.URDU -> "اردو تفاسیر (${tafsirsForLanguage(language).size})"
  }

  fun translationFly2Header(language: ReaderTextLanguage): String = when (language) {
    ReaderTextLanguage.ENGLISH -> "English Translations (${translationsForLanguage(language).size})"
    ReaderTextLanguage.URDU -> "اردو تراجم (${translationsForLanguage(language).size})"
    ReaderTextLanguage.ARABIC -> "المعاني العربية (${translationsForLanguage(language).size})"
  }

  /**
   * Commercial-safe Ahle Sunnat Tafseer Catalog powered exclusively by Quran Foundation API v4
   * (11 Books Total: 7 Arabic, 2 English, 2 Urdu).
   */
  val TAFSIR_BOOKS: List<TafsirBook> = listOf(
    // ================= ARABIC TAFSIRS (7) =================
    TafsirBook(
      id = "ar_ibn_kathir",
      name = "تفسير ابن كثير",
      shortName = "ابن كثير",
      author = "الحافظ عماد الدين ابن كثير",
      language = ReaderTextLanguage.ARABIC,
      quranComId = 14
    ),
    TafsirBook(
      id = "ar_tabari",
      name = "تفسير الطبري",
      shortName = "الطبري",
      author = "الإمام محمد بن جرير الطبري",
      language = ReaderTextLanguage.ARABIC,
      quranComId = 15
    ),
    TafsirBook(
      id = "ar_qurtubi",
      name = "تفسير القرطبي",
      shortName = "القرطبي",
      author = "الإمام أبو عبد الله القرطبي",
      language = ReaderTextLanguage.ARABIC,
      quranComId = 90
    ),
    TafsirBook(
      id = "ar_saadi",
      name = "تفسير السعدي",
      shortName = "السعدي",
      author = "الشيخ عبد الرحمن بن ناصر السعدي",
      language = ReaderTextLanguage.ARABIC,
      quranComId = 91
    ),
    TafsirBook(
      id = "ar_baghawi",
      name = "تفسير البغوي",
      shortName = "البغوي",
      author = "الإمام الحسين بن مسعود البغوي",
      language = ReaderTextLanguage.ARABIC,
      quranComId = 94
    ),
    TafsirBook(
      id = "ar_muyassar",
      name = "التفسير الميسر",
      shortName = "الميسر",
      author = "مجمع الملك فهد",
      language = ReaderTextLanguage.ARABIC,
      quranComId = 16
    ),
    TafsirBook(
      id = "ar_wasit",
      name = "التفسير الوسيط",
      shortName = "الوسيط",
      author = "الشيخ محمد سيد طنطاوي",
      language = ReaderTextLanguage.ARABIC,
      quranComId = 93
    ),

    // ================= ENGLISH TAFSIRS (2) =================
    TafsirBook(
      id = "en_maarif",
      name = "Ma'arif al-Qur'an",
      shortName = "Ma'arif",
      author = "Mufti Muhammad Shafi Usmani",
      language = ReaderTextLanguage.ENGLISH,
      quranComId = 168
    ),
    TafsirBook(
      id = "en_ibn_kathir",
      name = "Tafsir Ibn Kathir (Abridged)",
      shortName = "Ibn Kathir",
      author = "Hafiz Imad al-Din Ibn Kathir",
      language = ReaderTextLanguage.ENGLISH,
      quranComId = 169
    ),

    // ================= URDU TAFSIRS (2) =================
    TafsirBook(
      id = "ur_ibn_kathir",
      name = "تفسیر ابنِ کثیر اردو",
      shortName = "ابنِ کثیر",
      author = "ترجمہ: مولانا محمد جوناگڑھیؒ (مصنف: حافظ ابنِ کثیرؒ)",
      language = ReaderTextLanguage.URDU,
      quranComId = 160
    ),
    TafsirBook(
      id = "ur_bayan_ul_quran",
      name = "تفسیر بیان القرآن",
      shortName = "بیان القرآن",
      author = "ڈاکٹر اسرار احمدؒ",
      language = ReaderTextLanguage.URDU,
      quranComId = 159
    )
  )

  /**
   * Commercial-safe Ahle Sunnat Translation Catalog powered exclusively by Quran Foundation API v4
   * (13 Books Total: 7 English, 5 Urdu, 1 Arabic Meaning).
   */
  val TRANSLATION_BOOKS: List<TranslationBook> = listOf(
    // ================= ENGLISH TRANSLATIONS (7) =================
    TranslationBook(
      id = "en_saheeh",
      name = "Saheeh International",
      shortName = "Saheeh Int.",
      author = "Umm Muhammad",
      language = ReaderTextLanguage.ENGLISH,
      quranComId = 20,
      isBundledOffline = true
    ),
    TranslationBook(
      id = "en_clear_quran",
      name = "The Clear Quran",
      shortName = "Clear Quran",
      author = "Dr. Mustafa Khattab",
      language = ReaderTextLanguage.ENGLISH,
      quranComId = 131
    ),
    TranslationBook(
      id = "en_taqi_usmani",
      name = "Mufti Taqi Usmani",
      shortName = "Taqi Usmani",
      author = "Mufti Muhammad Taqi Usmani",
      language = ReaderTextLanguage.ENGLISH,
      quranComId = 84
    ),
    TranslationBook(
      id = "en_hilali_khan",
      name = "The Noble Quran",
      shortName = "Hilali & Khan",
      author = "Hilali & Khan",
      language = ReaderTextLanguage.ENGLISH,
      quranComId = 203
    ),
    TranslationBook(
      id = "en_abdel_haleem",
      name = "M.A.S. Abdel Haleem",
      shortName = "Abdel Haleem",
      author = "Prof. M.A.S. Abdel Haleem",
      language = ReaderTextLanguage.ENGLISH,
      quranComId = 85
    ),
    TranslationBook(
      id = "en_pickthall",
      name = "M. Marmaduke Pickthall",
      shortName = "Pickthall",
      author = "Muhammad Marmaduke Pickthall",
      language = ReaderTextLanguage.ENGLISH,
      quranComId = 19
    ),
    TranslationBook(
      id = "en_yusuf_ali",
      name = "Abdullah Yusuf Ali",
      shortName = "Yusuf Ali",
      author = "Abdullah Yusuf Ali",
      language = ReaderTextLanguage.ENGLISH,
      quranComId = 22
    ),

    // ================= URDU TRANSLATIONS (5) =================
    TranslationBook(
      id = "ur_taqi_usmani",
      name = "آسان ترجمہ قرآن",
      shortName = "تقی عثمانی",
      author = "مفتی محمد تقی عثمانی",
      language = ReaderTextLanguage.URDU,
      quranComId = 819
    ),
    TranslationBook(
      id = "ur_junagarhi",
      name = "ترجمہ جوناگڑھی",
      shortName = "جوناگڑھی",
      author = "مولانا محمد جوناگڑھیؒ",
      language = ReaderTextLanguage.URDU,
      quranComId = 54
    ),
    TranslationBook(
      id = "ur_jalandhri",
      name = "ترجمہ فتح محمد جالندھری",
      shortName = "جالندھری",
      author = "مولانا فتح محمد جالندھریؒ",
      language = ReaderTextLanguage.URDU,
      quranComId = 234
    ),
    TranslationBook(
      id = "ur_sheikh_ul_hind",
      name = "ترجمہ شیخ الہندؒ",
      shortName = "شیخ الہندؒ",
      author = "مولانا محمود الحسنؒ",
      language = ReaderTextLanguage.URDU,
      quranComId = 151
    ),
    TranslationBook(
      id = "ur_bayan_ul_quran",
      name = "ترجمہ بیان القرآن",
      shortName = "بیان القرآن",
      author = "ڈاکٹر اسرار احمدؒ",
      language = ReaderTextLanguage.URDU,
      quranComId = 158
    ),

    // ================= ARABIC MEANING (1) =================
    TranslationBook(
      id = "ar_muyassar",
      name = "التفسير الميسر",
      shortName = "الميسر",
      author = "مجمع الملك فهد",
      language = ReaderTextLanguage.ARABIC,
      quranComId = 16,
      isTafsirResource = true
    )
  )

  /**
   * Clean Qari dropdown entries for all 12 EveryAyah Qura (name + recitation style only).
   */
  val QARI_DROPDOWN_ENTRIES: List<QariDropdownEntry>
    get() = qariDropdownEntries(QariCatalog.ALL)

  fun qariDropdownEntries(qaris: List<QariInfo>): List<QariDropdownEntry> =
    qaris.map { qari ->
      QariDropdownEntry(
        qariId = qari.id,
        shortName = qari.shortName,
        displayTitle = "${qari.rank}. ${qari.name}",
        subtitle = qari.styleLabel
      )
    }

  val DEFAULT_TAFSIR: TafsirBook = TAFSIR_BOOKS.first { it.id == "en_ibn_kathir" }
  val DEFAULT_TRANSLATION: TranslationBook = TRANSLATION_BOOKS.first { it.id == "en_saheeh" }

  fun tafsirById(id: String?): TafsirBook =
    TAFSIR_BOOKS.firstOrNull { it.id == id } ?: DEFAULT_TAFSIR

  fun translationById(id: String?): TranslationBook =
    TRANSLATION_BOOKS.firstOrNull { it.id == id } ?: DEFAULT_TRANSLATION

  fun tafsirsForLanguage(language: ReaderTextLanguage): List<TafsirBook> =
    TAFSIR_BOOKS.filter { it.language == language }

  fun translationsForLanguage(language: ReaderTextLanguage): List<TranslationBook> =
    TRANSLATION_BOOKS.filter { it.language == language }

  fun qariShortName(qari: QariInfo): String =
    qari.shortName.ifBlank { qari.name.substringAfterLast(' ').ifBlank { qari.name } }

  fun qariInfoForDropdownEntry(entry: QariDropdownEntry): QariInfo =
    QariCatalog.byId(entry.qariId)
}

/**
 * Commercial-safe Quran Foundation API v4 repository with persistent Room + disk + memory caching.
 * - Primary base URL: `https://api.quran.com/api/v4`
 * - Automatic fallback base URL: `https://api.qurancdn.com/api/v4`
 * - Serves cached entries immediately (0ms delay from memory / instant from Room) on repeat opens.
 * - Automatically refreshes entries in the background if `cachedAt` is older than 7 days.
 * - Strictly lazy-loads Tafsir per Ayah on demand (`/tafsirs/{id}/by_ayah/{ayah_key}`).
 */
object ReaderTextRepository {
  const val QURAN_FOUNDATION_API_BASE = "https://api.quran.com/api/v4"
  const val QURAN_FOUNDATION_FALLBACK_BASE = "https://api.qurancdn.com/api/v4"
  const val CACHE_STALE_MS: Long = 7L * 24L * 60L * 60L * 1000L // 7 days

  private data class CachedMapEntry(
    val data: Map<String, String>,
    val cachedAt: Long
  )

  private data class CachedTextEntry(
    val text: String,
    val cachedAt: Long
  )

  private val translationCache = ConcurrentHashMap<String, CachedMapEntry>()
  private val ayahTranslationCache = ConcurrentHashMap<String, CachedTextEntry>()
  private val ayahTafsirCache = ConcurrentHashMap<String, CachedTextEntry>()
  private val backgroundRefreshInFlight = ConcurrentHashMap.newKeySet<String>()
  private val backgroundScope = CoroutineScope(Dispatchers.IO + SupervisorJob())

  @Volatile
  private var diskCacheDir: File? = null

  @Volatile
  private var cacheDao: QuranCacheDao? = null

  private val supRegex = Regex("<sup\\b[^>]*>.*?</sup>|<sup\\b[^>]*/\\s*>", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL))
  private val blockBreakRegex = Regex("<(?:br\\s*/?|/p|/div|/li)>", RegexOption.IGNORE_CASE)
  private val htmlTagRegex = Regex("<[^>]+>")
  private val horizontalWhitespaceRegex = Regex("[ \\t\\x0B\\f\\r]+")
  private val multiNewlineRegex = Regex("\\n{3,}")
  private val spaceAroundNewlineRegex = Regex("[ \\t]*\\n[ \\t]*")
  private val spaceBeforePunctRegex = Regex(" +([.,;:!?؛،؟])")

  fun isCacheStale(cachedAt: Long, nowMs: Long = System.currentTimeMillis()): Boolean {
    if (cachedAt <= 0L) return true
    return (nowMs - cachedAt) >= CACHE_STALE_MS
  }

  fun initCache(cacheRoot: File, quranCacheDao: QuranCacheDao? = null) {
    initDiskCache(cacheRoot)
    if (quranCacheDao != null) {
      cacheDao = quranCacheDao
    }
  }

  fun initDiskCache(cacheRoot: File) {
    if (diskCacheDir == null) {
      // Avoid touching the filesystem on the main thread; directory is created lazily on Dispatchers.IO.
      diskCacheDir = File(cacheRoot, "quran_foundation_v4_cache")
    }
  }

  fun translationChapterUrls(resourceId: Int, surahNumber: Int): Pair<String, String> {
    val path = "/quran/translations/$resourceId?chapter_number=$surahNumber"
    return "$QURAN_FOUNDATION_API_BASE$path" to "$QURAN_FOUNDATION_FALLBACK_BASE$path"
  }

  fun tafsirByAyahUrls(tafsirId: Int, verseKey: String): Pair<String, String> {
    val path = "/tafsirs/$tafsirId/by_ayah/$verseKey"
    return "$QURAN_FOUNDATION_API_BASE$path" to "$QURAN_FOUNDATION_FALLBACK_BASE$path"
  }

  /**
   * 0ms synchronous memory cache check for already-loaded Surah translations so repeat opens
   * render immediately without flashing a loading indicator.
   */
  fun getCachedTranslationsImmediate(
    book: TranslationBook,
    surahNumbers: List<Int>
  ): Map<String, String>? {
    if (book.isBundledOffline || surahNumbers.isEmpty()) return emptyMap()
    val merged = LinkedHashMap<String, String>()
    for (surahNum in surahNumbers) {
      val cacheKey = translationCacheKey(book, surahNum)
      val entry = translationCache[cacheKey] ?: return null
      merged.putAll(entry.data)
    }
    return merged.takeIf { it.isNotEmpty() }
  }

  /**
   * 0ms synchronous memory cache check for a single Ayah's lazily loaded Tafsir.
   */
  fun getCachedTafsirImmediate(tafsirId: Int, verseKey: String): String? {
    return ayahTafsirCache[ayahTafsirMemKey(tafsirId, verseKey)]?.text
  }

  /**
   * Serves cached Surah translation immediately from memory/Room/disk and automatically refreshes
   * in the background if `cachedAt` is older than 7 days.
   */
  suspend fun getTranslationsForSurah(
    book: TranslationBook,
    surahNumber: Int,
    onBackgroundRefresh: ((Map<String, String>) -> Unit)? = null
  ): Map<String, String> = withContext(Dispatchers.IO) {
    if (book.isBundledOffline) return@withContext emptyMap()
    val cacheKey = translationCacheKey(book, surahNumber)

    // 1. In-memory cache (0ms)
    translationCache[cacheKey]?.let { entry ->
      if (isCacheStale(entry.cachedAt)) {
        scheduleTranslationSurahRefresh(book, surahNumber, cacheKey, onBackgroundRefresh)
      }
      return@withContext entry.data
    }

    // 2. Persistent Room cache
    val roomEntries = runCatching {
      cacheDao?.getTranslationsForSurah(book.quranComId, surahNumber).orEmpty()
    }.getOrDefault(emptyList())
    if (roomEntries.isNotEmpty()) {
      val map = LinkedHashMap<String, String>(roomEntries.size)
      var oldestCachedAt = Long.MAX_VALUE
      for (entity in roomEntries) {
        map[entity.verseKey] = sanitizeIfNeeded(entity.text)
        if (entity.cachedAt < oldestCachedAt) oldestCachedAt = entity.cachedAt
      }
      translationCache[cacheKey] = CachedMapEntry(map, oldestCachedAt)
      if (isCacheStale(oldestCachedAt)) {
        scheduleTranslationSurahRefresh(book, surahNumber, cacheKey, onBackgroundRefresh)
      }
      return@withContext map
    }

    // 3. Disk cache fallback (preserves cachedAt metadata)
    readDiskCacheWithMeta(cacheKey)?.let { diskEntry ->
      translationCache[cacheKey] = diskEntry
      persistTranslationsToRoom(book.quranComId, surahNumber, diskEntry.data, diskEntry.cachedAt)
      if (isCacheStale(diskEntry.cachedAt)) {
        scheduleTranslationSurahRefresh(book, surahNumber, cacheKey, onBackgroundRefresh)
      }
      return@withContext diskEntry.data
    }

    // 4. Network fetch (Quran Foundation API v4 with automatic fallback)
    val loaded = fetchQuranFoundationTranslationChapter(book.quranComId, surahNumber)
    if (loaded.isNotEmpty()) {
      val now = System.currentTimeMillis()
      translationCache[cacheKey] = CachedMapEntry(loaded, now)
      persistTranslationsToRoom(book.quranComId, surahNumber, loaded, now)
      writeDiskCacheWithMeta(cacheKey, loaded, now)
    }
    loaded
  }

  /**
   * Fetches Arabic Meaning (ID 16 - التفسير الميسر) or explicitly expanded Ayah tafsirs via
   * `/tafsirs/{id}/by_ayah/{ayah_key}`, serving cached entries immediately from memory/Room/disk
   * and refreshing entries older than 7 days silently in the background.
   */
  suspend fun getTafsirResourceByAyahs(
    tafsirId: Int,
    verseKeys: List<String>,
    storeAsTranslation: Boolean = false,
    onBatchLoaded: (Map<String, String>) -> Unit = {},
    onBackgroundRefresh: ((Map<String, String>) -> Unit)? = null
  ): Map<String, String> = withContext(Dispatchers.IO) {
    val result = LinkedHashMap<String, String>(verseKeys.size)
    val missingKeys = ArrayList<String>()
    val staleKeys = ArrayList<String>()

    for (key in verseKeys) {
      val cached = if (storeAsTranslation) {
        getCachedAyahTranslationEntry(tafsirId, key)
      } else {
        getCachedAyahTafsirEntry(tafsirId, key)
      }
      if (cached != null && cached.text.isNotEmpty()) {
        result[key] = cached.text
        if (isCacheStale(cached.cachedAt)) {
          staleKeys.add(key)
        }
      } else {
        missingKeys.add(key)
      }
    }

    if (result.isNotEmpty()) {
      onBatchLoaded(LinkedHashMap(result))
    }

    if (staleKeys.isNotEmpty()) {
      scheduleAyahTafsirBatchRefresh(tafsirId, staleKeys, storeAsTranslation, onBackgroundRefresh)
    }

    if (missingKeys.isEmpty()) {
      return@withContext result
    }

    for (chunk in missingKeys.chunked(6)) {
      val fetchedPairs = coroutineScope {
        chunk.map { verseKey ->
          async(Dispatchers.IO) {
            val text = fetchQuranFoundationTafsirByAyah(tafsirId, verseKey)
            verseKey to text
          }
        }.awaitAll()
      }
      val now = System.currentTimeMillis()
      var updated = false
      for ((verseKey, text) in fetchedPairs) {
        if (!text.isNullOrEmpty()) {
          if (storeAsTranslation) {
            cacheAyahTranslation(tafsirId, verseKey, text, now)
          } else {
            cacheAyahTafsir(tafsirId, verseKey, text, now)
          }
          result[verseKey] = text
          updated = true
        }
      }
      if (updated) {
        onBatchLoaded(LinkedHashMap(result))
      }
    }
    result
  }

  /**
   * Lazily fetches a single Ayah's Tafsir on demand via `/tafsirs/{tafsirId}/by_ayah/{ayah_key}`.
   * Serves cached text immediately (0ms from memory / instant from Room) and automatically
   * refreshes in the background if older than 7 days.
   */
  suspend fun getTafsirByAyah(
    tafsirId: Int,
    verseKey: String,
    onBackgroundRefresh: ((String) -> Unit)? = null
  ): String? = withContext(Dispatchers.IO) {
    getCachedAyahTafsirEntry(tafsirId, verseKey)?.let { cached ->
      if (isCacheStale(cached.cachedAt)) {
        scheduleSingleAyahTafsirRefresh(tafsirId, verseKey, onBackgroundRefresh)
      }
      return@withContext cached.text
    }

    val fetched = fetchQuranFoundationTafsirByAyah(tafsirId, verseKey)
    if (!fetched.isNullOrEmpty()) {
      cacheAyahTafsir(tafsirId, verseKey, fetched, System.currentTimeMillis())
    }
    fetched
  }

  private fun scheduleTranslationSurahRefresh(
    book: TranslationBook,
    surahNumber: Int,
    cacheKey: String,
    onBackgroundRefresh: ((Map<String, String>) -> Unit)?
  ) {
    val refreshKey = "tr_refresh_$cacheKey"
    if (!backgroundRefreshInFlight.add(refreshKey)) return
    backgroundScope.launch {
      try {
        val refreshed = fetchQuranFoundationTranslationChapter(book.quranComId, surahNumber)
        if (refreshed.isNotEmpty()) {
          val now = System.currentTimeMillis()
          translationCache[cacheKey] = CachedMapEntry(refreshed, now)
          persistTranslationsToRoom(book.quranComId, surahNumber, refreshed, now)
          writeDiskCacheWithMeta(cacheKey, refreshed, now)
          onBackgroundRefresh?.invoke(refreshed)
        }
      } finally {
        backgroundRefreshInFlight.remove(refreshKey)
      }
    }
  }

  private fun scheduleSingleAyahTafsirRefresh(
    tafsirId: Int,
    verseKey: String,
    onBackgroundRefresh: ((String) -> Unit)?
  ) {
    val refreshKey = "taf_refresh_${tafsirId}_$verseKey"
    if (!backgroundRefreshInFlight.add(refreshKey)) return
    backgroundScope.launch {
      try {
        val refreshed = fetchQuranFoundationTafsirByAyah(tafsirId, verseKey)
        if (!refreshed.isNullOrEmpty()) {
          cacheAyahTafsir(tafsirId, verseKey, refreshed, System.currentTimeMillis())
          onBackgroundRefresh?.invoke(refreshed)
        }
      } finally {
        backgroundRefreshInFlight.remove(refreshKey)
      }
    }
  }

  private fun scheduleAyahTafsirBatchRefresh(
    tafsirId: Int,
    staleKeys: List<String>,
    storeAsTranslation: Boolean,
    onBackgroundRefresh: ((Map<String, String>) -> Unit)?
  ) {
    val refreshKey = "batch_refresh_${storeAsTranslation}_${tafsirId}_${staleKeys.firstOrNull()}"
    if (!backgroundRefreshInFlight.add(refreshKey)) return
    backgroundScope.launch {
      try {
        val refreshedMap = LinkedHashMap<String, String>()
        for (chunk in staleKeys.chunked(4)) {
          val fetchedPairs = coroutineScope {
            chunk.map { key ->
              async(Dispatchers.IO) { key to fetchQuranFoundationTafsirByAyah(tafsirId, key) }
            }.awaitAll()
          }
          val now = System.currentTimeMillis()
          for ((key, text) in fetchedPairs) {
            if (!text.isNullOrEmpty()) {
              if (storeAsTranslation) {
                cacheAyahTranslation(tafsirId, key, text, now)
              } else {
                cacheAyahTafsir(tafsirId, key, text, now)
              }
              refreshedMap[key] = text
            }
          }
        }
        if (refreshedMap.isNotEmpty()) {
          onBackgroundRefresh?.invoke(refreshedMap)
        }
      } finally {
        backgroundRefreshInFlight.remove(refreshKey)
      }
    }
  }

  private suspend fun getCachedAyahTranslationEntry(resourceId: Int, verseKey: String): CachedTextEntry? {
    val memKey = "${resourceId}_$verseKey"
    ayahTranslationCache[memKey]?.let { return it }

    val roomEntity = runCatching { cacheDao?.getTranslationByAyah(resourceId, verseKey) }.getOrNull()
    if (roomEntity != null && roomEntity.text.isNotEmpty()) {
      val entry = CachedTextEntry(sanitizeIfNeeded(roomEntity.text), roomEntity.cachedAt)
      ayahTranslationCache[memKey] = entry
      return entry
    }

    val diskKey = "qf4_tr_ayah_${resourceId}_${verseKey.replace(':', '_')}"
    val diskEntry = readDiskCacheWithMeta(diskKey)
    val text = diskEntry?.data?.get(verseKey)
    if (!text.isNullOrEmpty()) {
      val entry = CachedTextEntry(text, diskEntry.cachedAt)
      ayahTranslationCache[memKey] = entry
      persistTranslationsToRoom(resourceId, parseSurahNumber(verseKey), mapOf(verseKey to text), entry.cachedAt)
      return entry
    }
    return null
  }

  private suspend fun cacheAyahTranslation(resourceId: Int, verseKey: String, text: String, cachedAt: Long) {
    val memKey = "${resourceId}_$verseKey"
    ayahTranslationCache[memKey] = CachedTextEntry(text, cachedAt)
    persistTranslationsToRoom(resourceId, parseSurahNumber(verseKey), mapOf(verseKey to text), cachedAt)
    val diskKey = "qf4_tr_ayah_${resourceId}_${verseKey.replace(':', '_')}"
    writeDiskCacheWithMeta(diskKey, mapOf(verseKey to text), cachedAt)
  }

  private suspend fun getCachedAyahTafsirEntry(tafsirId: Int, verseKey: String): CachedTextEntry? {
    val memKey = ayahTafsirMemKey(tafsirId, verseKey)
    ayahTafsirCache[memKey]?.let { return it }

    val roomEntity = runCatching { cacheDao?.getTafsirByAyah(tafsirId, verseKey) }.getOrNull()
    if (roomEntity != null && roomEntity.text.isNotEmpty()) {
      val entry = CachedTextEntry(sanitizeIfNeeded(roomEntity.text), roomEntity.cachedAt)
      ayahTafsirCache[memKey] = entry
      return entry
    }

    val diskKey = "qf4_ayah_${tafsirId}_${verseKey.replace(':', '_')}"
    val diskEntry = readDiskCacheWithMeta(diskKey)
    val text = diskEntry?.data?.get(verseKey)
    if (!text.isNullOrEmpty()) {
      val entry = CachedTextEntry(text, diskEntry.cachedAt)
      ayahTafsirCache[memKey] = entry
      persistTafsirToRoom(tafsirId, verseKey, text, entry.cachedAt)
      return entry
    }
    return null
  }

  private suspend fun cacheAyahTafsir(tafsirId: Int, verseKey: String, text: String, cachedAt: Long) {
    val memKey = ayahTafsirMemKey(tafsirId, verseKey)
    ayahTafsirCache[memKey] = CachedTextEntry(text, cachedAt)
    persistTafsirToRoom(tafsirId, verseKey, text, cachedAt)
    val diskKey = "qf4_ayah_${tafsirId}_${verseKey.replace(':', '_')}"
    writeDiskCacheWithMeta(diskKey, mapOf(verseKey to text), cachedAt)
  }

  private suspend fun persistTranslationsToRoom(
    resourceId: Int,
    surahNumber: Int,
    data: Map<String, String>,
    cachedAt: Long
  ) {
    val dao = cacheDao ?: return
    if (data.isEmpty()) return
    val entities = data.map { (verseKey, text) ->
      CachedTranslationEntity(
        cacheKey = "${resourceId}_$verseKey",
        resourceId = resourceId,
        surahNumber = parseSurahNumber(verseKey).takeIf { it > 0 } ?: surahNumber,
        verseKey = verseKey,
        text = text,
        cachedAt = cachedAt
      )
    }
    runCatching { dao.insertTranslations(entities) }
  }

  private suspend fun persistTafsirToRoom(
    tafsirId: Int,
    verseKey: String,
    text: String,
    cachedAt: Long
  ) {
    val dao = cacheDao ?: return
    val entity = CachedTafsirEntity(
      cacheKey = "${tafsirId}_$verseKey",
      tafsirId = tafsirId,
      surahNumber = parseSurahNumber(verseKey),
      verseKey = verseKey,
      text = text,
      cachedAt = cachedAt
    )
    runCatching { dao.insertTafsir(entity) }
  }

  private fun translationCacheKey(book: TranslationBook, surahNumber: Int): String =
    "qf4_tr_${book.id}_${book.quranComId}_$surahNumber"

  private fun ayahTafsirMemKey(tafsirId: Int, verseKey: String): String =
    "qf4_ayah_${tafsirId}_$verseKey"

  private fun parseSurahNumber(verseKey: String): Int =
    verseKey.substringBefore(':').toIntOrNull() ?: 0

  private fun fetchQuranFoundationTranslationChapter(resourceId: Int, surahNumber: Int): Map<String, String> {
    val (primaryUrl, fallbackUrl) = translationChapterUrls(resourceId, surahNumber)
    val raw = httpGetWithFallback(primaryUrl, fallbackUrl) ?: return emptyMap()
    return try {
      val root = JSONObject(raw)
      val arr = root.optJSONArray("translations") ?: return emptyMap()
      val map = LinkedHashMap<String, String>(arr.length())
      for (i in 0 until arr.length()) {
        val item = arr.optJSONObject(i) ?: continue
        val verseKey = item.optString("verse_key").ifBlank { "$surahNumber:${i + 1}" }
        val text = cleanHtmlText(item.optString("text"))
        if (text.isNotEmpty()) {
          map[verseKey] = text
        }
      }
      map
    } catch (_: Exception) {
      emptyMap()
    }
  }

  private fun fetchQuranFoundationTafsirByAyah(tafsirId: Int, verseKey: String): String? {
    val (primaryUrl, fallbackUrl) = tafsirByAyahUrls(tafsirId, verseKey)
    val raw = httpGetWithFallback(primaryUrl, fallbackUrl) ?: return null
    return try {
      val root = JSONObject(raw)
      val tafsirObj = root.optJSONObject("tafsir") ?: return null
      val text = cleanHtmlText(tafsirObj.optString("text"))
      text.takeIf { it.isNotEmpty() }
    } catch (_: Exception) {
      null
    }
  }

  private fun httpGetWithFallback(primaryUrl: String, fallbackUrl: String): String? {
    return httpGet(primaryUrl) ?: httpGet(fallbackUrl)
  }

  private fun readDiskCacheWithMeta(cacheKey: String): CachedMapEntry? {
    val dir = diskCacheDir ?: return null
    val file = File(dir, "$cacheKey.json")
    if (!file.exists()) return null
    return try {
      val json = JSONObject(file.readText())
      val cachedAt: Long
      val payload: JSONObject
      if (json.has("cachedAt") && json.has("data")) {
        cachedAt = json.optLong("cachedAt", file.lastModified())
        payload = json.optJSONObject("data") ?: return null
      } else {
        cachedAt = file.lastModified()
        payload = json
      }
      val map = LinkedHashMap<String, String>(payload.length())
      val keys = payload.keys()
      while (keys.hasNext()) {
        val k = keys.next()
        map[k] = sanitizeIfNeeded(payload.optString(k))
      }
      if (map.isEmpty()) null else CachedMapEntry(map, cachedAt)
    } catch (_: Exception) {
      null
    }
  }

  private fun writeDiskCacheWithMeta(cacheKey: String, data: Map<String, String>, cachedAt: Long) {
    val dir = diskCacheDir ?: return
    try {
      if (!dir.exists()) {
        dir.mkdirs()
      }
      val payload = JSONObject()
      data.forEach { (k, v) -> payload.put(k, v) }
      val envelope = JSONObject().apply {
        put("cachedAt", cachedAt)
        put("data", payload)
      }
      File(dir, "$cacheKey.json").writeText(envelope.toString())
    } catch (_: Exception) {
    }
  }

  private fun httpGet(urlString: String): String? {
    var conn: HttpURLConnection? = null
    return try {
      conn = (URL(urlString).openConnection() as HttpURLConnection).apply {
        requestMethod = "GET"
        connectTimeout = 8000
        readTimeout = 10000
        setRequestProperty("Accept", "application/json")
      }
      if (conn.responseCode in 200..299) {
        BufferedReader(InputStreamReader(conn.inputStream)).use { it.readText() }
      } else {
        null
      }
    } catch (_: Exception) {
      null
    } finally {
      conn?.disconnect()
    }
  }

  private fun sanitizeIfNeeded(text: String): String =
    if (text.contains('<') || text.contains('&')) cleanHtmlText(text) else text

  fun cleanHtmlText(raw: String): String {
    if (raw.isBlank()) return ""
    return raw
      .replace(supRegex, "")
      .replace(blockBreakRegex, "\n")
      .replace(htmlTagRegex, "")
      .replace("&nbsp;", " ")
      .replace("&quot;", "\"")
      .replace("&amp;", "&")
      .replace("&#39;", "'")
      .replace("&apos;", "'")
      .replace("&#8217;", "'")
      .replace("&#8220;", "\"")
      .replace("&#8221;", "\"")
      .replace("&lt;", "<")
      .replace("&gt;", ">")
      .replace("&mdash;", "—")
      .replace("&ndash;", "–")
      .replace(horizontalWhitespaceRegex, " ")
      .replace(spaceBeforePunctRegex, "$1")
      .replace(spaceAroundNewlineRegex, "\n")
      .replace(multiNewlineRegex, "\n\n")
      .trim()
  }
}
