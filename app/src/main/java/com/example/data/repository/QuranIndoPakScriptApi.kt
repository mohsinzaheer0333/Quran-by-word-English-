package com.example.data.repository

import com.example.model.Ayah
import com.example.model.WordTranslation
import com.example.ui.reader.ReaderTextRepository
import com.squareup.moshi.JsonReader
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import okio.Buffer

/**
 * Official Quran Foundation API v4 verse script fetcher for `text_indopak_nastaleeq` & `text_uthmani`:
 * - Uses `fields=text_indopak_nastaleeq,text_uthmani` and
 *   `words=true&word_fields=text_indopak_nastaleeq,text_uthmani,char_type_name`.
 * - Strictly preserves ALL Arabic waqf Unicode marks (`U+06D6`–`U+06ED`, `U+0615`) and ALL
 *   pause/waqf tokens (`char_type_name == "pause"`) without stripping or sanitizing.
 * - Only skips `char_type_name == "end"` because the reader renders its own Ayah number badge.
 */
object QuranIndoPakScriptApi {
  /**
   * Uthmani QPC Hafs cache version marker ensuring previously cached chapters/juzs re-fetch once
   * with official `text_qpc_hafs` while keeping the existing 7-day refresh policy intact.
   */
  const val UTHMANI_CACHE_VERSION_SUFFIX = "_qpc_hafs_v2"

  /**
   * Combined cache version suffix appended to local verse cache keys so cached Surahs/Parahs
   * automatically re-fetch once with complete `text_indopak_nastaleeq` and `text_qpc_hafs` scripts
   * while preserving the existing 7-day refresh policy.
   */
  const val VERSE_CACHE_VERSION_SUFFIX = "_indopak_nastaleeq_v5_qpc_hafs_v2"

  private const val VERSE_FIELDS = "text_indopak_nastaleeq,text_qpc_hafs,text_uthmani"
  private const val WORD_FIELDS = "text_indopak_nastaleeq,text_qpc_hafs,text_uthmani,char_type_name"
  private const val DEFAULT_PER_PAGE = 300

  data class RemoteWordToken(
    val id: Int,
    val position: Int,
    val charTypeName: String,
    val textIndopakNastaleeq: String,
    val textUthmani: String,
    val textQpcHafs: String = ""
  )

  data class RemoteVerseScript(
    val verseKey: String,
    val textIndopakNastaleeq: String,
    val textUthmani: String,
    val words: List<RemoteWordToken>,
    val textQpcHafs: String = ""
  )

  internal data class ParsedVersePage(
    val verses: Map<String, RemoteVerseScript>,
    val nextPage: Int?
  )

  fun versesByChapterUrls(
    surahNumber: Int,
    page: Int = 1,
    perPage: Int = DEFAULT_PER_PAGE
  ): Pair<String, String> {
    val path = "/verses/by_chapter/$surahNumber" +
      "?fields=$VERSE_FIELDS" +
      "&words=true&word_fields=$WORD_FIELDS" +
      "&per_page=$perPage&page=$page"
    return "${ReaderTextRepository.QURAN_FOUNDATION_API_BASE}$path" to
      "${ReaderTextRepository.QURAN_FOUNDATION_FALLBACK_BASE}$path"
  }

  fun versesByJuzUrls(
    juzNumber: Int,
    page: Int = 1,
    perPage: Int = DEFAULT_PER_PAGE
  ): Pair<String, String> {
    val path = "/verses/by_juz/$juzNumber" +
      "?fields=$VERSE_FIELDS" +
      "&words=true&word_fields=$WORD_FIELDS" +
      "&per_page=$perPage&page=$page"
    return "${ReaderTextRepository.QURAN_FOUNDATION_API_BASE}$path" to
      "${ReaderTextRepository.QURAN_FOUNDATION_FALLBACK_BASE}$path"
  }

  /**
   * Official Quran Foundation fallback endpoint for `text_indopak_nastaleeq` by chapter
   * when any verse in `/verses/by_chapter/{ch}` has a null/empty `text_indopak_nastaleeq` field.
   */
  fun indopakNastaleeqChapterUrls(surahNumber: Int): Pair<String, String> {
    val path = "/quran/verses/indopak_nastaleeq?chapter_number=$surahNumber"
    return "${ReaderTextRepository.QURAN_FOUNDATION_API_BASE}$path" to
      "${ReaderTextRepository.QURAN_FOUNDATION_FALLBACK_BASE}$path"
  }

  /**
   * Official Quran Foundation fallback endpoint for `text_indopak_nastaleeq` by juz
   * when any verse in `/verses/by_juz/{juz}` has a null/empty `text_indopak_nastaleeq` field.
   */
  fun indopakNastaleeqJuzUrls(juzNumber: Int): Pair<String, String> {
    val path = "/quran/verses/indopak_nastaleeq?juz_number=$juzNumber"
    return "${ReaderTextRepository.QURAN_FOUNDATION_API_BASE}$path" to
      "${ReaderTextRepository.QURAN_FOUNDATION_FALLBACK_BASE}$path"
  }

  fun fetchVersesByChapter(surahNumber: Int): Map<String, RemoteVerseScript> {
    val primary = fetchAllPages { page -> versesByChapterUrls(surahNumber, page = page) }
    return supplementWithIndopakFallbackIfNeeded(primary) {
      fetchIndopakNastaleeqFallback(indopakNastaleeqChapterUrls(surahNumber))
    }
  }

  fun fetchVersesByJuz(juzNumber: Int): Map<String, RemoteVerseScript> {
    val primary = fetchAllPages { page -> versesByJuzUrls(juzNumber, page = page) }
    return supplementWithIndopakFallbackIfNeeded(primary) {
      fetchIndopakNastaleeqFallback(indopakNastaleeqJuzUrls(juzNumber))
    }
  }

  private fun fetchIndopakNastaleeqFallback(urls: Pair<String, String>): Map<String, String> {
    val (primaryUrl, fallbackUrl) = urls
    val raw = httpGet(primaryUrl) ?: httpGet(fallbackUrl) ?: return emptyMap()
    return parseIndopakNastaleeqVersesJson(raw)
  }

  internal fun supplementWithIndopakFallbackIfNeeded(
    primary: Map<String, RemoteVerseScript>,
    fetchFallback: () -> Map<String, String>
  ): Map<String, RemoteVerseScript> {
    val needsFallback = primary.isEmpty() || primary.values.any { it.textIndopakNastaleeq.isEmpty() }
    if (!needsFallback) return primary

    val fallbackByKey = fetchFallback()
    if (fallbackByKey.isEmpty()) return primary

    val merged = LinkedHashMap<String, RemoteVerseScript>(maxOf(primary.size, fallbackByKey.size))
    primary.forEach { (key, script) ->
      val patchedText = script.textIndopakNastaleeq.ifEmpty { fallbackByKey[key].orEmpty() }
      merged[key] = script.copy(textIndopakNastaleeq = patchedText)
    }
    fallbackByKey.forEach { (key, indopakText) ->
      if (!merged.containsKey(key) && indopakText.isNotEmpty()) {
        merged[key] = RemoteVerseScript(
          verseKey = key,
          textIndopakNastaleeq = indopakText,
          textUthmani = "",
          words = emptyList()
        )
      }
    }
    return merged
  }

  private fun fetchAllPages(
    urlsForPage: (Int) -> Pair<String, String>
  ): Map<String, RemoteVerseScript> {
    val merged = LinkedHashMap<String, RemoteVerseScript>()
    var page = 1
    var safetyLimit = 0
    while (safetyLimit < 12) {
      safetyLimit++
      val (primaryUrl, fallbackUrl) = urlsForPage(page)
      val raw = httpGet(primaryUrl) ?: httpGet(fallbackUrl) ?: return if (page == 1) emptyMap() else merged
      val parsed = parseVersesPageJson(raw)
      if (parsed.verses.isEmpty()) break
      merged.putAll(parsed.verses)
      val next = parsed.nextPage
      if (next == null || next <= page) break
      page = next
    }
    return merged
  }

  /**
   * Parses Quran Foundation API v4 `/quran/verses/indopak_nastaleeq` fallback responses verbatim.
   * Preserves every Arabic character and Waqf/pause/ruku/sajdah codepoint without stripping or trimming.
   */
  internal fun parseIndopakNastaleeqVersesJson(rawJson: String): Map<String, String> {
    return try {
      val result = LinkedHashMap<String, String>()
      val reader = JsonReader.of(Buffer().writeUtf8(rawJson))
      reader.beginObject()
      while (reader.hasNext()) {
        if (reader.nextName() == "verses" && reader.peek() == JsonReader.Token.BEGIN_ARRAY) {
          reader.beginArray()
          while (reader.hasNext()) {
            if (reader.peek() != JsonReader.Token.BEGIN_OBJECT) {
              reader.skipValue()
              continue
            }
            var verseKey = ""
            var textIndopakNastaleeq = ""
            reader.beginObject()
            while (reader.hasNext()) {
              when (reader.nextName()) {
                "verse_key" -> verseKey = reader.nextStringOrEmpty()
                "text_indopak_nastaleeq" -> textIndopakNastaleeq = reader.nextStringOrEmpty()
                else -> reader.skipValue()
              }
            }
            reader.endObject()
            if (verseKey.isNotBlank() && textIndopakNastaleeq.isNotEmpty()) {
              result[verseKey] = textIndopakNastaleeq
            }
          }
          reader.endArray()
        } else {
          reader.skipValue()
        }
      }
      reader.endObject()
      reader.close()
      result
    } catch (_: Exception) {
      emptyMap()
    }
  }

  /**
   * Parses a Quran Foundation API v4 `/verses/by_chapter` or `/verses/by_juz` response.
   * Preserves all `text_indopak_nastaleeq` characters including waqf marks (`U+06D6`–`U+06ED`, `U+0615`,
   * `U+0600`–`U+0605`, and font-mapped Waqf codepoints) and all non-end tokens (`word`, `pause`,
   * `sajdah`, `rub-el-hizb`), skipping ONLY `char_type_name == "end"`.
   */
  internal fun parseVersesPageJson(rawJson: String): ParsedVersePage {
    return try {
      val result = LinkedHashMap<String, RemoteVerseScript>()
      var nextPage: Int? = null
      val reader = JsonReader.of(Buffer().writeUtf8(rawJson))
      reader.beginObject()
      while (reader.hasNext()) {
        when (reader.nextName()) {
          "verses" -> {
            if (reader.peek() == JsonReader.Token.BEGIN_ARRAY) {
              reader.beginArray()
              while (reader.hasNext()) {
                parseVerseObject(reader)?.let { verse ->
                  result[verse.verseKey] = verse
                }
              }
              reader.endArray()
            } else {
              reader.skipValue()
            }
          }
          "pagination" -> {
            if (reader.peek() == JsonReader.Token.BEGIN_OBJECT) {
              reader.beginObject()
              while (reader.hasNext()) {
                if (reader.nextName() == "next_page" && reader.peek() == JsonReader.Token.NUMBER) {
                  nextPage = reader.nextInt().takeIf { it > 0 }
                } else {
                  reader.skipValue()
                }
              }
              reader.endObject()
            } else {
              reader.skipValue()
            }
          }
          else -> reader.skipValue()
        }
      }
      reader.endObject()
      reader.close()
      ParsedVersePage(verses = result, nextPage = nextPage)
    } catch (_: Exception) {
      ParsedVersePage(emptyMap(), null)
    }
  }

  private fun parseVerseObject(reader: JsonReader): RemoteVerseScript? {
    if (reader.peek() != JsonReader.Token.BEGIN_OBJECT) {
      reader.skipValue()
      return null
    }
    var verseKey = ""
    var indopakVerse = ""
    var qpcHafsVerse = ""
    var uthmaniVerse = ""
    val parsedWords = ArrayList<RemoteWordToken>()

    reader.beginObject()
    while (reader.hasNext()) {
      when (reader.nextName()) {
        "verse_key" -> verseKey = reader.nextStringOrEmpty()
        "text_indopak_nastaleeq" -> indopakVerse = reader.nextStringOrEmpty()
        "text_qpc_hafs" -> qpcHafsVerse = reader.nextStringOrEmpty()
        "text_uthmani" -> uthmaniVerse = reader.nextStringOrEmpty()
        "words" -> {
          if (reader.peek() == JsonReader.Token.BEGIN_ARRAY) {
            reader.beginArray()
            var fallbackIndex = 1
            while (reader.hasNext()) {
              parseWordObject(reader, fallbackIndex)?.let { parsedWords.add(it) }
              fallbackIndex++
            }
            reader.endArray()
          } else {
            reader.skipValue()
          }
        }
        else -> reader.skipValue()
      }
    }
    reader.endObject()

    if (verseKey.isBlank()) return null
    return RemoteVerseScript(
      verseKey = verseKey,
      textIndopakNastaleeq = indopakVerse,
      textUthmani = uthmaniVerse,
      words = parsedWords,
      textQpcHafs = qpcHafsVerse
    )
  }

  private fun parseWordObject(reader: JsonReader, fallbackIndex: Int): RemoteWordToken? {
    if (reader.peek() != JsonReader.Token.BEGIN_OBJECT) {
      reader.skipValue()
      return null
    }
    var id = fallbackIndex
    var position = fallbackIndex
    var charType = WordTranslation.CHAR_TYPE_WORD
    var wordIndopak = ""
    var wordQpcHafs = ""
    var wordUthmani = ""

    reader.beginObject()
    while (reader.hasNext()) {
      when (reader.nextName()) {
        "id" -> id = if (reader.peek() == JsonReader.Token.NUMBER) reader.nextInt() else {
          reader.skipValue(); fallbackIndex
        }
        "position" -> position = if (reader.peek() == JsonReader.Token.NUMBER) reader.nextInt() else {
          reader.skipValue(); fallbackIndex
        }
        "char_type_name" -> charType = reader.nextStringOrEmpty().ifBlank { WordTranslation.CHAR_TYPE_WORD }
        "text_indopak_nastaleeq" -> wordIndopak = reader.nextStringOrEmpty()
        "text_qpc_hafs" -> wordQpcHafs = reader.nextStringOrEmpty()
        "text_uthmani" -> wordUthmani = reader.nextStringOrEmpty()
        else -> reader.skipValue()
      }
    }
    reader.endObject()

    // Skip ONLY end-of-ayah marker because we render our own Ayah number badge
    if (charType == WordTranslation.CHAR_TYPE_END) return null
    if (wordIndopak.isEmpty() && wordQpcHafs.isEmpty() && wordUthmani.isEmpty()) return null

    return RemoteWordToken(
      id = id,
      position = position,
      charTypeName = charType,
      textIndopakNastaleeq = wordIndopak,
      textUthmani = wordUthmani,
      textQpcHafs = wordQpcHafs
    )
  }

  private fun JsonReader.nextStringOrEmpty(): String =
    if (peek() == JsonReader.Token.STRING) {
      nextString()
    } else {
      skipValue()
      ""
    }

  /**
   * Merges official Quran Foundation `text_indopak_nastaleeq` verse text, word text, and all
   * non-end marker tokens (`pause`, `sajdah`, `rub-el-hizb`) onto the bundled [Ayah] list while
   * preserving bundled English word-by-word meanings, transliterations, Uthmani text, and 1-based
   * spoken word audio positions.
   */
  fun mergeRemoteIndoPakScript(
    bundledAyahs: List<Ayah>,
    remoteByVerseKey: Map<String, RemoteVerseScript>
  ): List<Ayah> {
    if (remoteByVerseKey.isEmpty()) return bundledAyahs

    return bundledAyahs.map { ayah ->
      val remote = remoteByVerseKey[ayah.verseKey] ?: return@map ayah
      val mergedWords = mergeWords(ayah.words, remote.words)
      val joinedNonEndWords = if (remote.textIndopakNastaleeq.isEmpty() && remote.words.isNotEmpty()) {
        remote.words
          .filter { it.charTypeName != WordTranslation.CHAR_TYPE_END }
          .mapNotNull { token -> token.textIndopakNastaleeq.ifEmpty { token.textUthmani }.ifEmpty { null } }
          .joinToString(separator = " ")
      } else {
        ""
      }
      val mergedIndopakText = when {
        remote.textIndopakNastaleeq.isNotEmpty() -> remote.textIndopakNastaleeq
        joinedNonEndWords.isNotEmpty() -> joinedNonEndWords
        else -> ayah.arabicTextIndopak
      }
      // Uthmani mode: strictly prefer official verbatim `text_qpc_hafs` (falling back to `text_uthmani`)
      // without stripping or altering U+06DF or any Waqf/diacritic marks.
      val mergedUthmaniText = when {
        remote.textQpcHafs.isNotEmpty() -> remote.textQpcHafs
        remote.textUthmani.isNotEmpty() -> remote.textUthmani
        else -> ayah.arabicText
      }
      ayah.copy(
        arabicText = mergedUthmaniText,
        arabicTextIndopak = mergedIndopakText,
        words = mergedWords
      )
    }
  }

  private fun isNonSpokenMarkerType(charTypeName: String): Boolean =
    charTypeName == WordTranslation.CHAR_TYPE_PAUSE ||
      charTypeName == WordTranslation.CHAR_TYPE_SAJDAH ||
      charTypeName == WordTranslation.CHAR_TYPE_RUB_EL_HIZB

  private fun mergeWords(
    bundledWords: List<WordTranslation>,
    remoteTokens: List<RemoteWordToken>
  ): List<WordTranslation> {
    if (remoteTokens.isEmpty()) return bundledWords

    val spokenBundled = bundledWords.filterNot { it.isPause }
    val merged = ArrayList<WordTranslation>(remoteTokens.size)
    var spokenIndex = 0
    var markerCounter = 1

    for (token in remoteTokens) {
      if (token.charTypeName == WordTranslation.CHAR_TYPE_END) continue

      if (isNonSpokenMarkerType(token.charTypeName)) {
        val indopakMarker = token.textIndopakNastaleeq.ifEmpty { token.textUthmani }
        val uthmaniMarker = token.textQpcHafs
          .ifEmpty { token.textUthmani }
          .ifEmpty { indopakMarker }
        if (indopakMarker.isNotEmpty() || uthmaniMarker.isNotEmpty()) {
          merged.add(
            WordTranslation(
              id = token.id,
              position = -(markerCounter++),
              arabic = uthmaniMarker,
              english = "",
              transliteration = null,
              arabicIndopak = indopakMarker,
              charTypeName = token.charTypeName
            )
          )
        }
      } else {
        val bundled = spokenBundled.getOrNull(spokenIndex)
        val audioPosition = bundled?.position ?: (spokenIndex + 1)
        spokenIndex++

        val indopakWord = token.textIndopakNastaleeq.ifEmpty {
          bundled?.arabicIndopak ?: token.textUthmani
        }
        // Strictly use official `text_qpc_hafs` for Uthmani WBW & Mushaf words, falling back to `text_uthmani`
        val uthmaniWord = token.textQpcHafs
          .ifEmpty { token.textUthmani }
          .ifEmpty { bundled?.arabic.orEmpty() }
          .ifEmpty { indopakWord }

        merged.add(
          WordTranslation(
            id = bundled?.id ?: token.id,
            position = audioPosition,
            arabic = uthmaniWord,
            english = bundled?.english.orEmpty(),
            transliteration = bundled?.transliteration,
            arabicIndopak = indopakWord,
            charTypeName = WordTranslation.CHAR_TYPE_WORD
          )
        )
      }
    }

    // Preserve any trailing bundled spoken words if API returned fewer tokens
    while (spokenIndex < spokenBundled.size) {
      merged.add(spokenBundled[spokenIndex++])
    }

    return if (merged.isNotEmpty()) merged else bundledWords
  }

  private fun httpGet(urlString: String): String? {
    var conn: HttpURLConnection? = null
    return try {
      conn = (URL(urlString).openConnection() as HttpURLConnection).apply {
        requestMethod = "GET"
        connectTimeout = 8000
        readTimeout = 12000
        setRequestProperty("Accept", "application/json")
        setRequestProperty("User-Agent", "QuranWordByWord-Android/1.0")
      }
      if (conn.responseCode in 200..299) {
        BufferedReader(InputStreamReader(conn.inputStream, Charsets.UTF_8)).use { it.readText() }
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
