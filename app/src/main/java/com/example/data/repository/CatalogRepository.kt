package com.example.data.repository

import androidx.compose.runtime.Immutable
import com.example.audio.QariCatalog
import com.example.audio.QariInfo
import com.example.ui.reader.ReaderTextCatalog
import com.example.ui.reader.ReaderTextLanguage
import com.example.ui.reader.TafsirBook
import com.example.ui.reader.TranslationBook
import com.squareup.moshi.JsonReader
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import okio.Buffer
import java.io.BufferedReader
import java.io.File
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL

@Immutable
data class CatalogSnapshot(
  val translations: List<TranslationBook>,
  val tafsirs: List<TafsirBook>,
  val qaris: List<QariInfo>
) {
  fun tafsirsForLanguage(language: ReaderTextLanguage): List<TafsirBook> =
    tafsirs.filter { it.language == language }

  fun translationsForLanguage(language: ReaderTextLanguage): List<TranslationBook> =
    translations.filter { it.language == language }

  fun tafsirById(id: String?): TafsirBook =
    tafsirs.firstOrNull { it.id == id }
      ?: tafsirs.firstOrNull { it.id == ReaderTextCatalog.DEFAULT_TAFSIR.id }
      ?: tafsirs.firstOrNull()
      ?: ReaderTextCatalog.DEFAULT_TAFSIR

  fun translationById(id: String?): TranslationBook =
    translations.firstOrNull { it.id == id }
      ?: translations.firstOrNull { it.id == ReaderTextCatalog.DEFAULT_TRANSLATION.id }
      ?: translations.firstOrNull()
      ?: ReaderTextCatalog.DEFAULT_TRANSLATION

  fun qariById(id: String?): QariInfo =
    qaris.firstOrNull { it.id == id }
      ?: qaris.firstOrNull { it.id == QariCatalog.DEFAULT.id }
      ?: qaris.firstOrNull()
      ?: QariCatalog.DEFAULT

  fun tafsirFly2Header(language: ReaderTextLanguage): String {
    val count = tafsirsForLanguage(language).size
    return when (language) {
      ReaderTextLanguage.ARABIC -> "التفاسير العربية ($count)"
      ReaderTextLanguage.ENGLISH -> "English Tafsirs ($count)"
      ReaderTextLanguage.URDU -> "اردو تفاسیر ($count)"
    }
  }

  fun translationFly2Header(language: ReaderTextLanguage): String {
    val count = translationsForLanguage(language).size
    return when (language) {
      ReaderTextLanguage.ENGLISH -> "English Translations ($count)"
      ReaderTextLanguage.URDU -> "اردو تراجم ($count)"
      ReaderTextLanguage.ARABIC -> "المعاني العربية ($count)"
    }
  }
}

/**
 * Optional remote catalog repository for dynamically merging or removing Public Domain
 * translations, tafsirs, and Qura from a hosted `catalog.json` (e.g., on Cloudflare R2)
 * alongside the built-in commercial-safe catalog.
 *
 * When [REMOTE_CATALOG_URL] is blank, offline, or returns malformed data, the repository
 * falls back silently to the built-in safe catalog without interrupting reading or playback.
 */
object CatalogRepository {
  /**
   * Configurable optional URL pointing to a hosted `catalog.json` (e.g., Cloudflare R2).
   * Leave empty to use only the built-in commercial-safe catalog.
   */
  const val REMOTE_CATALOG_URL: String = ""

  private const val CACHE_FILE_NAME = "remote_catalog_cache.json"

  val BUILT_IN_SNAPSHOT: CatalogSnapshot = CatalogSnapshot(
    translations = ReaderTextCatalog.TRANSLATION_BOOKS,
    tafsirs = ReaderTextCatalog.TAFSIR_BOOKS,
    qaris = QariCatalog.ALL
  )

  private val _catalog = MutableStateFlow(BUILT_IN_SNAPSHOT)
  val catalog: StateFlow<CatalogSnapshot> = _catalog.asStateFlow()

  private val technicalNoiseRegex = Regex(
    pattern = "\\b\\d+\\s*kbps\\b|\\beveryayah(?:\\.com)?\\b|\\blive\\s*api\\b|\\bpublic\\s*domain\\b|\\bword\\s*sync\\b|\\bjson\\b",
    option = RegexOption.IGNORE_CASE
  )
  private val separatorTrimRegex = Regex("^[•|\\-–—\\s]+|[•|\\-–—\\s]+$")
  private val multiSpaceRegex = Regex("\\s{2,}")

  fun tafsirById(id: String?): TafsirBook = _catalog.value.tafsirById(id)

  fun translationById(id: String?): TranslationBook = _catalog.value.translationById(id)

  fun qariById(id: String?): QariInfo = _catalog.value.qariById(id)

  /**
   * Fetches and merges the remote `catalog.json` if [urlOverride] (default [REMOTE_CATALOG_URL])
   * is configured. Falls back silently to cached or built-in safe entries on any failure.
   */
  suspend fun refreshIfConfigured(
    cacheDir: File? = null,
    urlOverride: String = REMOTE_CATALOG_URL
  ): Boolean = withContext(Dispatchers.IO) {
    val url = urlOverride.trim()
    if (url.isEmpty()) {
      return@withContext false
    }

    val cacheFile = cacheDir?.let { File(it, CACHE_FILE_NAME) }
    if (cacheFile != null && cacheFile.exists()) {
      runCatching {
        val cachedJson = cacheFile.readText()
        val cachedSnapshot = applyRemoteCatalogJson(BUILT_IN_SNAPSHOT, cachedJson)
        _catalog.value = cachedSnapshot
      }
    }

    val fetchedJson = httpGet(url) ?: return@withContext false
    val merged = parseAndMergeOrNull(BUILT_IN_SNAPSHOT, fetchedJson) ?: return@withContext false
    _catalog.value = merged
    if (cacheFile != null) {
      runCatching {
        cacheFile.parentFile?.mkdirs()
        cacheFile.writeText(fetchedJson)
      }
    }
    true
  }

  /**
   * Pure merge/remove function applying a `catalog.json` document on top of [base].
   * Falls back silently to [base] if [rawJson] is blank or malformed.
   */
  fun applyRemoteCatalogJson(
    base: CatalogSnapshot = BUILT_IN_SNAPSHOT,
    rawJson: String
  ): CatalogSnapshot {
    return parseAndMergeOrNull(base, rawJson) ?: base
  }

  private fun parseAndMergeOrNull(
    base: CatalogSnapshot,
    rawJson: String
  ): CatalogSnapshot? {
    if (rawJson.isBlank()) return null
    return try {
      val reader = JsonReader.of(Buffer().writeUtf8(rawJson))
      if (reader.peek() != JsonReader.Token.BEGIN_OBJECT) return null

      val removeTranslationIds = LinkedHashSet<String>()
      val removeTafsirIds = LinkedHashSet<String>()
      val removeQariIds = LinkedHashSet<String>()
      val remoteTranslations = ArrayList<Map<String, Any?>>()
      val remoteTafsirs = ArrayList<Map<String, Any?>>()
      val remoteQaris = ArrayList<Map<String, Any?>>()

      reader.beginObject()
      while (reader.hasNext()) {
        when (reader.nextName()) {
          "removeTranslationIds", "remove_translation_ids" -> readStringArray(reader, removeTranslationIds)
          "removeTafsirIds", "remove_tafsir_ids" -> readStringArray(reader, removeTafsirIds)
          "removeQariIds", "remove_qari_ids" -> readStringArray(reader, removeQariIds)
          "translations" -> readObjectArray(reader, remoteTranslations)
          "tafsirs" -> readObjectArray(reader, remoteTafsirs)
          "qaris", "reciters" -> readObjectArray(reader, remoteQaris)
          else -> reader.skipValue()
        }
      }
      reader.endObject()

      val mergedTranslations = mergeTranslations(
        base = base.translations,
        removeIds = removeTranslationIds,
        remoteItems = remoteTranslations
      ).ifEmpty { base.translations }

      val mergedTafsirs = mergeTafsirs(
        base = base.tafsirs,
        removeIds = removeTafsirIds,
        remoteItems = remoteTafsirs
      ).ifEmpty { base.tafsirs }

      val mergedQaris = mergeQaris(
        base = base.qaris,
        removeIds = removeQariIds,
        remoteItems = remoteQaris
      ).ifEmpty { base.qaris }

      CatalogSnapshot(
        translations = mergedTranslations,
        tafsirs = mergedTafsirs,
        qaris = mergedQaris
      )
    } catch (_: Exception) {
      null
    }
  }

  private fun readStringArray(reader: JsonReader, target: MutableSet<String>) {
    if (reader.peek() != JsonReader.Token.BEGIN_ARRAY) {
      reader.skipValue()
      return
    }
    reader.beginArray()
    while (reader.hasNext()) {
      if (reader.peek() == JsonReader.Token.STRING) {
        val value = reader.nextString().trim()
        if (value.isNotEmpty()) target.add(value)
      } else {
        reader.skipValue()
      }
    }
    reader.endArray()
  }

  private fun readObjectArray(reader: JsonReader, target: MutableList<Map<String, Any?>>) {
    if (reader.peek() != JsonReader.Token.BEGIN_ARRAY) {
      reader.skipValue()
      return
    }
    reader.beginArray()
    while (reader.hasNext()) {
      if (reader.peek() == JsonReader.Token.BEGIN_OBJECT) {
        val obj = LinkedHashMap<String, Any?>()
        reader.beginObject()
        while (reader.hasNext()) {
          val key = reader.nextName()
          when (reader.peek()) {
            JsonReader.Token.STRING -> obj[key] = reader.nextString()
            JsonReader.Token.NUMBER -> obj[key] = reader.nextDouble()
            JsonReader.Token.BOOLEAN -> obj[key] = reader.nextBoolean()
            JsonReader.Token.NULL -> {
              reader.nextNull<Unit>()
              obj[key] = null
            }
            else -> reader.skipValue()
          }
        }
        reader.endObject()
        target.add(obj)
      } else {
        reader.skipValue()
      }
    }
    reader.endArray()
  }

  private fun mergeTranslations(
    base: List<TranslationBook>,
    removeIds: Set<String>,
    remoteItems: List<Map<String, Any?>>
  ): List<TranslationBook> {
    val map = LinkedHashMap<String, TranslationBook>()
    for (item in base) {
      if (item.id !in removeIds) {
        map[item.id] = item
      }
    }
    for (obj in remoteItems) {
      val id = obj.stringOf("id")
      val name = obj.stringOf("name")
      val author = obj.stringOf("author")
      val language = parseLanguage(obj.stringOf("language"))
      val quranComId = obj.intOf("quranComId", "quran_com_id") ?: -1
      if (id.isEmpty() || id in removeIds || name.isEmpty() || language == null || quranComId <= 0) {
        continue
      }
      val shortName = obj.stringOf("shortName", "short_name").ifEmpty { name }
      val isTafsirResource = obj.boolOf("isTafsirResource", "is_tafsir_resource") ?: false
      val isBundledOffline = obj.boolOf("isBundledOffline") ?: (map[id]?.isBundledOffline ?: false)
      map[id] = TranslationBook(
        id = id,
        name = name,
        shortName = shortName,
        author = author.ifEmpty { name },
        language = language,
        quranComId = quranComId,
        isBundledOffline = isBundledOffline,
        isTafsirResource = isTafsirResource
      )
    }
    return map.values.toList()
  }

  private fun mergeTafsirs(
    base: List<TafsirBook>,
    removeIds: Set<String>,
    remoteItems: List<Map<String, Any?>>
  ): List<TafsirBook> {
    val map = LinkedHashMap<String, TafsirBook>()
    for (item in base) {
      if (item.id !in removeIds) {
        map[item.id] = item
      }
    }
    for (obj in remoteItems) {
      val id = obj.stringOf("id")
      val name = obj.stringOf("name")
      val author = obj.stringOf("author")
      val language = parseLanguage(obj.stringOf("language"))
      val quranComId = obj.intOf("quranComId", "quran_com_id") ?: -1
      if (id.isEmpty() || id in removeIds || name.isEmpty() || language == null || quranComId <= 0) {
        continue
      }
      val shortName = obj.stringOf("shortName", "short_name").ifEmpty { name }
      map[id] = TafsirBook(
        id = id,
        name = name,
        shortName = shortName,
        author = author.ifEmpty { name },
        language = language,
        quranComId = quranComId
      )
    }
    return map.values.toList()
  }

  private fun mergeQaris(
    base: List<QariInfo>,
    removeIds: Set<String>,
    remoteItems: List<Map<String, Any?>>
  ): List<QariInfo> {
    val map = LinkedHashMap<String, QariInfo>()
    for (item in base) {
      if (item.id !in removeIds) {
        map[item.id] = item
      }
    }
    for (obj in remoteItems) {
      val id = obj.stringOf("id")
      val name = obj.stringOf("name")
      val folder = obj.stringOf("everyAyahFolder", "every_ayah_folder")
      if (id.isEmpty() || id in removeIds || name.isEmpty() || folder.isEmpty()) {
        continue
      }
      val rawStyle = obj.stringOf("styleLabel", "style_label", "style")
      val cleanStyle = sanitizeStyleLabel(rawStyle)
      val shortName = obj.stringOf("shortName", "short_name")
        .ifEmpty { name.substringAfterLast(' ').ifBlank { name } }
      val quranComId = obj.intOf("quranComId", "quran_com_id")?.takeIf { it > 0 }
      map[id] = QariInfo(
        rank = map.size + 1,
        id = id,
        name = name,
        quranComId = quranComId,
        everyAyahFolder = folder,
        styleLabel = cleanStyle,
        shortName = shortName
      )
    }
    return map.values.mapIndexed { index, qari ->
      qari.copy(rank = index + 1)
    }
  }

  private fun Map<String, Any?>.stringOf(vararg keys: String): String {
    for (key in keys) {
      val value = this[key] as? String
      if (!value.isNullOrBlank()) return value.trim()
    }
    return ""
  }

  private fun Map<String, Any?>.intOf(vararg keys: String): Int? {
    for (key in keys) {
      val value = this[key]
      if (value is Number) return value.toInt()
    }
    return null
  }

  private fun Map<String, Any?>.boolOf(vararg keys: String): Boolean? {
    for (key in keys) {
      val value = this[key]
      if (value is Boolean) return value
    }
    return null
  }

  fun sanitizeStyleLabel(raw: String): String {
    val stripped = raw
      .replace(technicalNoiseRegex, "")
      .replace(multiSpaceRegex, " ")
      .replace(separatorTrimRegex, "")
      .trim()
    return stripped.ifEmpty { "Murattal" }
  }

  private fun parseLanguage(raw: String): ReaderTextLanguage? = when (raw.trim().lowercase()) {
    "en", "eng", "english" -> ReaderTextLanguage.ENGLISH
    "ur", "urd", "urdu" -> ReaderTextLanguage.URDU
    "ar", "ara", "arabic" -> ReaderTextLanguage.ARABIC
    else -> null
  }

  private fun httpGet(urlString: String): String? {
    var conn: HttpURLConnection? = null
    return try {
      conn = (URL(urlString).openConnection() as HttpURLConnection).apply {
        requestMethod = "GET"
        connectTimeout = 6000
        readTimeout = 8000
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
}
