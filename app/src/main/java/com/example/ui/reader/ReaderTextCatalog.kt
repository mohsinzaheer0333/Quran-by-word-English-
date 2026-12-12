package com.example.ui.reader

import androidx.compose.runtime.Immutable
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.ConcurrentHashMap

enum class ReaderTextLanguage(
  val displayName: String,
  val badge: String,
  val isRtl: Boolean
) {
  ENGLISH("English", "EN", isRtl = false),
  URDU("Urdu", "UR", isRtl = true),
  ARABIC("Arabic", "AR", isRtl = true)
}

@Immutable
data class TafsirBook(
  val id: String,
  val name: String,
  val subtitle: String,
  val author: String,
  val language: ReaderTextLanguage,
  val quranComId: Int? = null,
  val alQuranEdition: String? = null
)

@Immutable
data class TranslationBook(
  val id: String,
  val name: String,
  val subtitle: String,
  val language: ReaderTextLanguage,
  val isBundledOffline: Boolean = false,
  val quranComId: Int? = null,
  val alQuranEdition: String? = null,
  val isTafsirResource: Boolean = false
)

object ReaderTextCatalog {
  val TAFSIR_LANGUAGE_ORDER = listOf(
    ReaderTextLanguage.ARABIC,
    ReaderTextLanguage.ENGLISH,
    ReaderTextLanguage.URDU
  )

  val TRANSLATION_LANGUAGE_ORDER = listOf(
    ReaderTextLanguage.ENGLISH,
    ReaderTextLanguage.URDU,
    ReaderTextLanguage.ARABIC
  )

  val TAFSIR_BOOKS: List<TafsirBook> = listOf(
    // English
    TafsirBook(
      id = "en_ibn_kathir",
      name = "Tafsir Ibn Kathir",
      subtitle = "Abridged English Commentary",
      author = "Hafiz Ibn Kathir",
      language = ReaderTextLanguage.ENGLISH,
      quranComId = 169
    ),
    TafsirBook(
      id = "en_jalalayn",
      name = "Tafsir al-Jalalayn",
      subtitle = "Concise Classical Exegesis",
      author = "Al-Mahalli & As-Suyuti",
      language = ReaderTextLanguage.ENGLISH,
      quranComId = 74,
      alQuranEdition = "en.jalalayn"
    ),
    // Arabic
    TafsirBook(
      id = "ar_tabari",
      name = "تفسير الطبري",
      subtitle = "جامع البيان في تأويل القرآن",
      author = "الإمام ابن جرير الطبري",
      language = ReaderTextLanguage.ARABIC,
      quranComId = 15
    ),
    TafsirBook(
      id = "ar_ibn_kathir",
      name = "تفسير ابن كثير",
      subtitle = "تفسير القرآن العظيم",
      author = "الحافظ ابن كثير",
      language = ReaderTextLanguage.ARABIC,
      quranComId = 14
    ),
    TafsirBook(
      id = "ar_qurtubi",
      name = "تفسير القرطبي",
      subtitle = "الجامع لأحكام القرآن",
      author = "الإمام القرطبي",
      language = ReaderTextLanguage.ARABIC,
      quranComId = 90
    ),
    // Urdu
    TafsirBook(
      id = "ur_ibn_kathir",
      name = "تفسیر ابنِ کثیر",
      subtitle = "مستند اردو تفسیر",
      author = "حافظ ابنِ کثیر",
      language = ReaderTextLanguage.URDU,
      quranComId = 160
    ),
    TafsirBook(
      id = "ur_bayan_ul_quran",
      name = "تفسیر بیان القرآن",
      subtitle = "حکیم الامت مولانا اشرف علی تھانوی",
      author = "مولانا اشرف علی تھانوی",
      language = ReaderTextLanguage.URDU,
      quranComId = 159
    ),
    TafsirBook(
      id = "ur_usmani",
      name = "تفسیر عثمانی",
      subtitle = "شیخ الہند و علامہ شبیر احمد عثمانی",
      author = "علامہ شبیر احمد عثمانی",
      language = ReaderTextLanguage.URDU,
      quranComId = 157,
      alQuranEdition = "ur.usmani"
    )
  )

  val TRANSLATION_BOOKS: List<TranslationBook> = listOf(
    // English
    TranslationBook(
      id = "en_saheeh",
      name = "Saheeh International",
      subtitle = "Clear & Modern English (Offline)",
      language = ReaderTextLanguage.ENGLISH,
      isBundledOffline = true,
      quranComId = 20
    ),
    TranslationBook(
      id = "en_pickthall",
      name = "M. Pickthall",
      subtitle = "The Meaning of the Glorious Koran",
      language = ReaderTextLanguage.ENGLISH,
      quranComId = 19,
      alQuranEdition = "en.pickthall"
    ),
    TranslationBook(
      id = "en_yusuf_ali",
      name = "Abdullah Yusuf Ali",
      subtitle = "Classic Literary English",
      language = ReaderTextLanguage.ENGLISH,
      quranComId = 22,
      alQuranEdition = "en.yusufali"
    ),
    // Urdu
    TranslationBook(
      id = "ur_junagarhi",
      name = "ترجمہ جوناگڑھی",
      subtitle = "مولانا محمد جوناگڑھی",
      language = ReaderTextLanguage.URDU,
      quranComId = 54,
      alQuranEdition = "ur.junagarhi"
    ),
    TranslationBook(
      id = "ur_jalandhri",
      name = "ترجمہ جالندھری",
      subtitle = "فتح محمد جالندھری",
      language = ReaderTextLanguage.URDU,
      quranComId = 234,
      alQuranEdition = "ur.jalandhry"
    ),
    TranslationBook(
      id = "ur_kanzul_iman",
      name = "کنز الایمان",
      subtitle = "امام احمد رضا خان",
      language = ReaderTextLanguage.URDU,
      quranComId = 156,
      alQuranEdition = "ur.kanzuliman"
    ),
    // Arabic
    TranslationBook(
      id = "ar_muyassar",
      name = "التفسير الميسر",
      subtitle = "مجمع الملك فهد لطباعة المصحف",
      language = ReaderTextLanguage.ARABIC,
      quranComId = 16,
      alQuranEdition = "ar.muyassar",
      isTafsirResource = true
    ),
    TranslationBook(
      id = "ar_jalalayn",
      name = "الجلالين",
      subtitle = "تفسير الإمامين الجلالين",
      language = ReaderTextLanguage.ARABIC,
      alQuranEdition = "ar.jalalayn",
      isTafsirResource = true
    )
  )

  val DEFAULT_TAFSIR: TafsirBook = TAFSIR_BOOKS.first()
  val DEFAULT_TRANSLATION: TranslationBook = TRANSLATION_BOOKS.first()

  fun tafsirById(id: String?): TafsirBook =
    TAFSIR_BOOKS.firstOrNull { it.id == id } ?: DEFAULT_TAFSIR

  fun translationById(id: String?): TranslationBook =
    TRANSLATION_BOOKS.firstOrNull { it.id == id } ?: DEFAULT_TRANSLATION

  fun tafsirsForLanguage(language: ReaderTextLanguage): List<TafsirBook> =
    TAFSIR_BOOKS.filter { it.language == language }

  fun translationsForLanguage(language: ReaderTextLanguage): List<TranslationBook> =
    TRANSLATION_BOOKS.filter { it.language == language }
}

/**
 * Lightweight, memory-cached fetcher for alternate Quran translations and Tafsir commentaries
 * across Quran.com v4 & Al-Quran Cloud public endpoints.
 */
object ReaderTextRepository {
  private val translationCache = ConcurrentHashMap<String, Map<String, String>>()
  private val tafsirCache = ConcurrentHashMap<String, Map<String, String>>()

  private val supRegex = Regex("<sup[^>]*>.*?</sup>", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL))
  private val htmlTagRegex = Regex("<[^>]+>")
  private val whitespaceRegex = Regex("\\s+")

  suspend fun getTranslationsForSurah(
    book: TranslationBook,
    surahNumber: Int
  ): Map<String, String> = withContext(Dispatchers.IO) {
    if (book.isBundledOffline) return@withContext emptyMap()
    val cacheKey = "${book.id}_$surahNumber"
    translationCache[cacheKey]?.let { return@withContext it }

    val loaded = when {
      book.isTafsirResource && book.quranComId != null ->
        fetchQuranComTafsirChapter(book.quranComId, surahNumber)
          .ifEmpty { book.alQuranEdition?.let { fetchAlQuranCloudChapter(it, surahNumber) }.orEmpty() }
      book.quranComId != null ->
        fetchQuranComTranslationChapter(book.quranComId, surahNumber)
          .ifEmpty { book.alQuranEdition?.let { fetchAlQuranCloudChapter(it, surahNumber) }.orEmpty() }
      book.alQuranEdition != null ->
        fetchAlQuranCloudChapter(book.alQuranEdition, surahNumber)
      else -> emptyMap()
    }

    if (loaded.isNotEmpty()) {
      translationCache[cacheKey] = loaded
    }
    loaded
  }

  suspend fun getTafsirForSurah(
    book: TafsirBook,
    surahNumber: Int
  ): Map<String, String> = withContext(Dispatchers.IO) {
    val cacheKey = "${book.id}_$surahNumber"
    tafsirCache[cacheKey]?.let { return@withContext it }

    val loaded = when {
      book.quranComId != null ->
        fetchQuranComTafsirChapter(book.quranComId, surahNumber)
          .ifEmpty { book.alQuranEdition?.let { fetchAlQuranCloudChapter(it, surahNumber) }.orEmpty() }
      book.alQuranEdition != null ->
        fetchAlQuranCloudChapter(book.alQuranEdition, surahNumber)
      else -> emptyMap()
    }

    if (loaded.isNotEmpty()) {
      tafsirCache[cacheKey] = loaded
    }
    loaded
  }

  private fun fetchQuranComTranslationChapter(resourceId: Int, surahNumber: Int): Map<String, String> {
    val raw = httpGet("https://api.quran.com/api/v4/quran/translations/$resourceId?chapter_number=$surahNumber")
      ?: return emptyMap()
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

  private fun fetchQuranComTafsirChapter(tafsirId: Int, surahNumber: Int): Map<String, String> {
    val raw = httpGet("https://api.quran.com/api/v4/tafsirs/$tafsirId/by_chapter/$surahNumber?per_page=300")
      ?: return emptyMap()
    return try {
      val root = JSONObject(raw)
      val arr = root.optJSONArray("tafsirs") ?: return emptyMap()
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

  private fun fetchAlQuranCloudChapter(edition: String, surahNumber: Int): Map<String, String> {
    val raw = httpGet("https://api.alquran.cloud/v1/surah/$surahNumber/$edition")
      ?: return emptyMap()
    return try {
      val root = JSONObject(raw)
      val data = root.optJSONObject("data") ?: return emptyMap()
      val ayahs = data.optJSONArray("ayahs") ?: return emptyMap()
      val map = LinkedHashMap<String, String>(ayahs.length())
      for (i in 0 until ayahs.length()) {
        val item = ayahs.optJSONObject(i) ?: continue
        val ayahNum = item.optInt("numberInSurah", i + 1)
        val text = cleanHtmlText(item.optString("text"))
        if (text.isNotEmpty()) {
          map["$surahNumber:$ayahNum"] = text
        }
      }
      map
    } catch (_: Exception) {
      emptyMap()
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

  fun cleanHtmlText(raw: String): String {
    if (raw.isBlank()) return ""
    return raw
      .replace(supRegex, "")
      .replace("<br>", "\n", ignoreCase = true)
      .replace("<br/>", "\n", ignoreCase = true)
      .replace("<br />", "\n", ignoreCase = true)
      .replace("</p>", "\n", ignoreCase = true)
      .replace(htmlTagRegex, "")
      .replace("&nbsp;", " ")
      .replace("&quot;", "\"")
      .replace("&amp;", "&")
      .replace("&#39;", "'")
      .replace("&apos;", "'")
      .replace(whitespaceRegex, " ")
      .trim()
  }
}
