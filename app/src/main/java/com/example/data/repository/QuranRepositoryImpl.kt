package com.example.data.repository

import android.content.Context
import com.example.data.local.CachedSurahVerseEntity
import com.example.data.local.QuranCacheDao
import com.example.model.Ayah
import com.example.model.JuzInfo
import com.example.model.SurahInfo
import com.example.model.TranslationLanguage
import com.example.model.WordTranslation
import com.example.ui.reader.ReaderTextRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.util.concurrent.ConcurrentHashMap

class QuranRepositoryImpl(
  private val context: Context,
  private val quranCacheDao: QuranCacheDao? = null
) : QuranRepository {

  private val assetJuzCache = ConcurrentHashMap<Int, List<Ayah>>()
  private val juzCache = ConcurrentHashMap<String, List<Ayah>>()
  private val surahCache = ConcurrentHashMap<String, List<Ayah>>()
  private var cachedSurahs: List<SurahInfo>? = null

  private val preloadScope = kotlinx.coroutines.CoroutineScope(Dispatchers.IO + kotlinx.coroutines.SupervisorJob())

  private fun surahCacheKey(surahNumber: Int): String =
    "surah_${surahNumber}${QuranIndoPakScriptApi.VERSE_CACHE_VERSION_SUFFIX}"

  private fun juzCacheKey(juzNumber: Int): String =
    "juz_${juzNumber}${QuranIndoPakScriptApi.VERSE_CACHE_VERSION_SUFFIX}"

  private fun versionedVerseKey(verseKey: String): String =
    "${verseKey}${QuranIndoPakScriptApi.VERSE_CACHE_VERSION_SUFFIX}"

  override fun getAllJuz(): List<JuzInfo> = all30JuzList

  override fun getJuzByNumber(number: Int): JuzInfo? =
    all30JuzList.find { it.number == number }

  override suspend fun getAyahsForJuz(juzNumber: Int, languageCode: String): List<Ayah> {
    val clampedJuz = juzNumber.coerceIn(1, 30)
    val cacheKey = juzCacheKey(clampedJuz)

    // 1. Check in-memory _indopak_v2 cache first for instant 0ms retrieval
    juzCache[cacheKey]?.let {
      preloadNeighbors(clampedJuz)
      return it
    }

    val result = withContext(Dispatchers.IO) {
      val expectedCount = getJuzByNumber(clampedJuz)?.totalVerses ?: 0

      // 2. Check persistent Room _indopak_v2 cache for instant repeat opens
      val cachedEntities = runCatching {
        quranCacheDao?.getJuzVerses(clampedJuz, QuranIndoPakScriptApi.VERSE_CACHE_VERSION_SUFFIX).orEmpty()
      }.getOrDefault(emptyList())
      if (cachedEntities.isNotEmpty() && (expectedCount <= 0 || cachedEntities.size >= expectedCount)) {
        val restored = cachedEntities.map { it.toAyah() }
        juzCache[cacheKey] = restored
        val oldestCachedAt = cachedEntities.minOf { it.cachedAt }
        if (ReaderTextRepository.isCacheStale(oldestCachedAt)) {
          preloadScope.launch {
            runCatching {
              val bundled = getBundledJuzAyahs(clampedJuz)
              val remote = QuranIndoPakScriptApi.fetchVersesByJuz(clampedJuz)
              if (remote.isNotEmpty()) {
                val fresh = QuranIndoPakScriptApi.mergeRemoteIndoPakScript(bundled, remote)
                juzCache[cacheKey] = fresh
                persistSurahVerses(fresh)
              }
            }
          }
        }
        return@withContext restored
      }

      // 3. Load bundled assets and enrich with official Quran Foundation API v4 text_indopak_nastaleeq
      val bundledAyahs = getBundledJuzAyahs(clampedJuz)
      val remoteVerses = QuranIndoPakScriptApi.fetchVersesByJuz(clampedJuz)
      if (remoteVerses.isNotEmpty()) {
        val enriched = QuranIndoPakScriptApi.mergeRemoteIndoPakScript(bundledAyahs, remoteVerses)
        juzCache[cacheKey] = enriched
        preloadScope.launch {
          runCatching { persistSurahVerses(enriched) }
        }
        enriched
      } else {
        // Offline fallback: return bundled ayahs gracefully without poisoning _indopak_v2 cache
        bundledAyahs
      }
    }

    // Pre-cache neighboring Juz in background to guarantee zero page turn latency
    preloadNeighbors(clampedJuz)

    return result
  }

  private fun getBundledJuzAyahs(juzNumber: Int): List<Ayah> {
    return assetJuzCache[juzNumber] ?: loadJuzFromAssets(juzNumber).also { assetJuzCache[juzNumber] = it }
  }

  private fun preloadNeighbors(currentJuz: Int) {
    preloadScope.launch {
      val neighbors = listOf(currentJuz - 1, currentJuz + 1).filter { it in 1..30 }
      for (neighbor in neighbors) {
        val key = juzCacheKey(neighbor)
        if (!juzCache.containsKey(key)) {
          runCatching {
            val bundled = getBundledJuzAyahs(neighbor)
            val expectedCount = getJuzByNumber(neighbor)?.totalVerses ?: 0
            val cached = quranCacheDao?.getJuzVerses(
              neighbor,
              QuranIndoPakScriptApi.VERSE_CACHE_VERSION_SUFFIX
            ).orEmpty()
            if (cached.isNotEmpty() && (expectedCount <= 0 || cached.size >= expectedCount)) {
              juzCache[key] = cached.map { it.toAyah() }
            } else {
              val remote = QuranIndoPakScriptApi.fetchVersesByJuz(neighbor)
              if (remote.isNotEmpty()) {
                val enriched = QuranIndoPakScriptApi.mergeRemoteIndoPakScript(bundled, remote)
                juzCache[key] = enriched
                persistSurahVerses(enriched)
              }
            }
          }
        }
      }
    }
  }

  override suspend fun getAyah(surahNumber: Int, ayahNumber: Int, languageCode: String): Ayah? {
    // Find which Juz this surah and ayah belong to
    val targetJuz = all30JuzList.find { juz ->
      if (surahNumber in juz.startSurahNumber..juz.endSurahNumber) {
        when {
          surahNumber == juz.startSurahNumber && surahNumber == juz.endSurahNumber ->
            ayahNumber in juz.startAyah..juz.endAyah
          surahNumber == juz.startSurahNumber -> ayahNumber >= juz.startAyah
          surahNumber == juz.endSurahNumber -> ayahNumber <= juz.endAyah
          else -> true
        }
      } else false
    } ?: return null

    val juzAyahs = getAyahsForJuz(targetJuz.number, languageCode)
    return juzAyahs.find { it.surahNumber == surahNumber && it.ayahNumber == ayahNumber }
  }

  override suspend fun getAyahsForSurah(surahNumber: Int): List<Ayah> {
    val clamped = surahNumber.coerceIn(1, 114)
    val cacheKey = surahCacheKey(clamped)
    surahCache[cacheKey]?.let { return it }

    return withContext(Dispatchers.IO) {
      // 1. Check persistent Room _indopak_v2 cache first for instant 0ms repeat opens
      val cachedEntities = runCatching {
        quranCacheDao?.getSurahVerses(clamped, QuranIndoPakScriptApi.VERSE_CACHE_VERSION_SUFFIX).orEmpty()
      }.getOrDefault(emptyList())
      if (cachedEntities.isNotEmpty()) {
        val restored = cachedEntities.map { it.toAyah() }
        surahCache[cacheKey] = restored
        val oldestCachedAt = cachedEntities.minOf { it.cachedAt }
        if (ReaderTextRepository.isCacheStale(oldestCachedAt)) {
          preloadScope.launch {
            runCatching {
              val bundled = loadSurahFromAssets(clamped)
              val remote = QuranIndoPakScriptApi.fetchVersesByChapter(clamped)
              if (remote.isNotEmpty()) {
                val fresh = QuranIndoPakScriptApi.mergeRemoteIndoPakScript(bundled, remote)
                surahCache[cacheKey] = fresh
                persistSurahVerses(fresh)
              }
            }
          }
        }
        return@withContext restored
      }

      // 2. Load bundled assets and fetch official text_indopak_nastaleeq from Quran Foundation API v4
      val bundledAyahs = loadSurahFromAssets(clamped)
      val remoteVerses = QuranIndoPakScriptApi.fetchVersesByChapter(clamped)
      if (remoteVerses.isNotEmpty()) {
        val enriched = QuranIndoPakScriptApi.mergeRemoteIndoPakScript(bundledAyahs, remoteVerses)
        surahCache[cacheKey] = enriched
        preloadScope.launch {
          runCatching { persistSurahVerses(enriched) }
        }
        enriched
      } else {
        // Offline fallback: return bundled ayahs gracefully without poisoning _indopak_v2 cache
        bundledAyahs
      }
    }
  }

  private fun loadSurahFromAssets(clampedSurah: Int): List<Ayah> {
    val matchingJuzNumbers = all30JuzList
      .filter { clampedSurah in it.startSurahNumber..it.endSurahNumber }
      .map { it.number }

    val ayahs = ArrayList<Ayah>()
    for (juzNum in matchingJuzNumbers) {
      val juzAyahs = getBundledJuzAyahs(juzNum)
      juzAyahs.forEach { ayah ->
        if (ayah.surahNumber == clampedSurah) {
          ayahs.add(ayah)
        }
      }
    }
    ayahs.sortBy { it.ayahNumber }
    return ayahs
  }

  private suspend fun persistSurahVerses(ayahs: List<Ayah>) {
    val dao = quranCacheDao ?: return
    if (ayahs.isEmpty()) return
    val now = System.currentTimeMillis()
    val entities = ayahs.map { ayah ->
      CachedSurahVerseEntity(
        verseKey = versionedVerseKey(ayah.verseKey),
        surahNumber = ayah.surahNumber,
        ayahNumber = ayah.ayahNumber,
        juzNumber = ayah.juzNumber,
        surahNameArabic = ayah.surahNameArabic,
        surahNameEnglish = ayah.surahNameEnglish,
        arabicText = ayah.arabicText,
        arabicTextIndopak = ayah.arabicTextIndopak,
        englishTranslation = ayah.englishTranslation,
        wordsJson = encodeWordsJson(ayah.words),
        cachedAt = now
      )
    }
    dao.insertSurahVerses(entities)
    runCatching {
      dao.purgeStaleVersionVerses(QuranIndoPakScriptApi.VERSE_CACHE_VERSION_SUFFIX)
    }
  }

  private fun CachedSurahVerseEntity.toAyah(): Ayah = Ayah(
    surahNumber = surahNumber,
    ayahNumber = ayahNumber,
    surahNameArabic = surahNameArabic,
    surahNameEnglish = surahNameEnglish,
    juzNumber = juzNumber,
    arabicText = arabicText,
    englishTranslation = stripTranslationFootnotes(englishTranslation),
    words = decodeWordsJson(wordsJson),
    arabicTextIndopak = arabicTextIndopak
  )

  private fun encodeWordsJson(words: List<WordTranslation>): String {
    val arr = JSONArray()
    for (word in words) {
      val obj = JSONObject()
      obj.put("id", word.id)
      obj.put("pos", word.position)
      obj.put("ar", word.arabic)
      obj.put("en", word.english)
      if (!word.transliteration.isNullOrEmpty()) {
        obj.put("tr", word.transliteration)
      }
      if (word.arabicIndopak != word.arabic) {
        obj.put("ip", word.arabicIndopak)
      }
      if (word.charTypeName != WordTranslation.CHAR_TYPE_WORD) {
        obj.put("ct", word.charTypeName)
      }
      arr.put(obj)
    }
    return arr.toString()
  }

  private fun decodeWordsJson(raw: String): List<WordTranslation> {
    if (raw.isBlank()) return emptyList()
    return try {
      val arr = JSONArray(raw)
      val words = ArrayList<WordTranslation>(arr.length())
      for (i in 0 until arr.length()) {
        val obj = arr.optJSONObject(i) ?: continue
        val ar = obj.optString("ar", "")
        val ip = obj.optString("ip", ar).ifEmpty { ar }
        val tr = if (obj.has("tr") && !obj.isNull("tr")) obj.optString("tr") else null
        val ct = obj.optString("ct", WordTranslation.CHAR_TYPE_WORD).ifBlank { WordTranslation.CHAR_TYPE_WORD }
        words.add(
          WordTranslation(
            id = obj.optInt("id", i + 1),
            position = obj.optInt("pos", i + 1),
            arabic = ar,
            english = obj.optString("en", ""),
            transliteration = tr,
            arabicIndopak = ip,
            charTypeName = ct
          )
        )
      }
      words
    } catch (_: Exception) {
      emptyList()
    }
  }

  override suspend fun getSurahByNumber(surahNumber: Int): SurahInfo? {
    return getAllSurahs().find { it.number == surahNumber }
  }

  override suspend fun getAllSurahs(): List<SurahInfo> {
    cachedSurahs?.let { return it }
    return withContext(Dispatchers.IO) {
      val surahs = loadSurahsFromAssets()
      cachedSurahs = surahs
      surahs
    }
  }

  override suspend fun searchQuran(query: String, limit: Int): List<Ayah> {
    val trimmed = query.trim()
    if (trimmed.length < 2) return emptyList()

    val isArabicQuery = trimmed.any { it in '\u0600'..'\u06FF' || it in '\u0750'..'\u077F' }
    val normalizedArabicQuery = if (isArabicQuery) normalizeArabicForSearch(trimmed) else ""
    val lowerQuery = trimmed.lowercase()

    return withContext(Dispatchers.IO) {
      val matches = ArrayList<Ayah>(limit.coerceAtMost(100))
      for (juzNum in 1..30) {
        val juzAyahs = getBundledJuzAyahs(juzNum)
        for (ayah in juzAyahs) {
          val matched = if (isArabicQuery) {
            normalizeArabicForSearch(ayah.arabicText).contains(normalizedArabicQuery) ||
              normalizeArabicForSearch(ayah.arabicTextIndopak).contains(normalizedArabicQuery) ||
              normalizeArabicForSearch(ayah.surahNameArabic).contains(normalizedArabicQuery)
          } else {
            ayah.englishTranslation.lowercase().contains(lowerQuery) ||
              ayah.surahNameEnglish.lowercase().contains(lowerQuery) ||
              ayah.verseKey == trimmed ||
              ayah.words.any { it.english.lowercase().contains(lowerQuery) }
          }
          if (matched) {
            matches.add(ayah)
            if (matches.size >= limit) return@withContext matches
          }
        }
      }
      matches
    }
  }

  private fun normalizeArabicForSearch(text: String): String {
    val sb = StringBuilder(text.length)
    for (ch in text) {
      when {
        // Skip Arabic harakat, Quranic annotation marks, tatweel
        ch in '\u0610'..'\u061A' ||
          ch in '\u064B'..'\u065F' ||
          ch == '\u0670' ||
          ch in '\u06D6'..'\u06ED' ||
          ch == '\u0640' -> continue
        // Normalize Alef variants (including Alef Wasla ٱ) to bare Alef ا
        ch == '\u0622' || ch == '\u0623' || ch == '\u0625' || ch == '\u0671' -> sb.append('\u0627')
        // Normalize Alef Maksura ى to Ya ي
        ch == '\u0649' -> sb.append('\u064A')
        // Normalize Teh Marbuta ة to Heh ه
        ch == '\u0629' -> sb.append('\u0647')
        else -> sb.append(ch)
      }
    }
    return sb.toString()
  }

  override fun getSupportedLanguages(): List<TranslationLanguage> {
    return listOf(
      TranslationLanguage("en", "English", "English", isAvailable = true)
    )
  }

  private fun loadJuzFromAssets(juzNumber: Int): List<Ayah> {
    val fileName = "quran/juz_$juzNumber.json"
    val jsonString = context.assets.open(fileName).use { inputStream ->
      BufferedReader(InputStreamReader(inputStream, Charsets.UTF_8)).readText()
    }

    val jsonArray = JSONArray(jsonString)
    val result = ArrayList<Ayah>(jsonArray.length())

    for (i in 0 until jsonArray.length()) {
      val obj = jsonArray.getJSONObject(i)
      val wordsArray = obj.getJSONArray("words")
      val words = ArrayList<WordTranslation>(wordsArray.length())

      for (w in 0 until wordsArray.length()) {
        val wordObj = wordsArray.getJSONObject(w)
        val uthmaniWord = wordObj.optString("arabic", "")
        val indopakWord = wordObj.optString("arabicIndopak", uthmaniWord).ifBlank { uthmaniWord }
        words.add(
          WordTranslation(
            id = wordObj.optInt("id", w + 1),
            position = wordObj.optInt("position", w + 1),
            arabic = uthmaniWord,
            english = wordObj.optString("english", ""),
            transliteration = wordObj.optString("transliteration", null),
            arabicIndopak = indopakWord
          )
        )
      }

      val uthmaniAyah = obj.getString("arabicText")
      val indopakAyah = obj.optString("arabicTextIndopak", uthmaniAyah).ifBlank { uthmaniAyah }
      result.add(
        Ayah(
          surahNumber = obj.getInt("surahNumber"),
          ayahNumber = obj.getInt("ayahNumber"),
          surahNameArabic = obj.getString("surahNameArabic"),
          surahNameEnglish = obj.getString("surahNameEnglish"),
          juzNumber = obj.getInt("juzNumber"),
          arabicText = uthmaniAyah,
          englishTranslation = stripTranslationFootnotes(obj.getString("englishTranslation")),
          words = words,
          arabicTextIndopak = indopakAyah
        )
      )
    }

    return result
  }

  private fun loadSurahsFromAssets(): List<SurahInfo> {
    val jsonString = context.assets.open("quran/surahs.json").use { inputStream ->
      BufferedReader(InputStreamReader(inputStream, Charsets.UTF_8)).readText()
    }
    val jsonArray = JSONArray(jsonString)
    val result = ArrayList<SurahInfo>(jsonArray.length())
    for (i in 0 until jsonArray.length()) {
      val obj = jsonArray.getJSONObject(i)
      result.add(
        SurahInfo(
          number = obj.getInt("number"),
          nameSimple = obj.getString("nameSimple"),
          nameArabic = obj.getString("nameArabic"),
          nameComplex = obj.getString("nameComplex"),
          versesCount = obj.getInt("versesCount"),
          revelationPlace = obj.getString("revelationPlace")
        )
      )
    }
    return result
  }

  companion object {
    private val SUP_FOOTNOTE_REGEX = Regex("(?is)<sup\\b[^>]*>.*?</sup>")
    private val HTML_TAG_REGEX = Regex("<[^>]+>")
    private val MULTI_SPACE_REGEX = Regex("\\s{2,}")
    private val SPACE_BEFORE_PUNCT_REGEX = Regex("\\s+([.,;:!?])")

    fun stripTranslationFootnotes(raw: String): String {
      if (!raw.contains('<') && !raw.contains('&')) return raw
      return raw
        .replace(SUP_FOOTNOTE_REGEX, "")
        .replace(HTML_TAG_REGEX, "")
        .replace("&nbsp;", " ")
        .replace("&quot;", "\"")
        .replace("&amp;", "&")
        .replace("&#39;", "'")
        .replace("&apos;", "'")
        .replace("&#8217;", "'")
        .replace(MULTI_SPACE_REGEX, " ")
        .replace(SPACE_BEFORE_PUNCT_REGEX, "$1")
        .trim()
    }

    // Official canonical mapping of all 30 Juz with exact Surah boundaries and verse counts
    val all30JuzList = listOf(
      JuzInfo(1, "الم", "Alif Lam Meem", "Al-Fatihah", 1, 1, "Al-Baqarah", 2, 141, 148, "Al-Fatihah 1 - Al-Baqarah 141"),
      JuzInfo(2, "سَيَقُولُ", "Sayaqool", "Al-Baqarah", 2, 142, "Al-Baqarah", 2, 252, 111, "Al-Baqarah 142 - 252"),
      JuzInfo(3, "تِلْكَ الرُّسُلُ", "Tilka-r-Rusul", "Al-Baqarah", 2, 253, "Ali 'Imran", 3, 92, 126, "Al-Baqarah 253 - Ali 'Imran 92"),
      JuzInfo(4, "لَنْ تَنَالُوا", "Lan Tanaloo", "Ali 'Imran", 3, 93, "An-Nisa", 4, 23, 131, "Ali 'Imran 93 - An-Nisa 23"),
      JuzInfo(5, "وَالْمُحْصَنَاتُ", "Wal Mohsanat", "An-Nisa", 4, 24, "An-Nisa", 4, 147, 124, "An-Nisa 24 - 147"),
      JuzInfo(6, "لَا يُحِبُّ اللَّهُ", "La Yuhibbullah", "An-Nisa", 4, 148, "Al-Ma'idah", 5, 81, 110, "An-Nisa 148 - Al-Ma'idah 81"),
      JuzInfo(7, "وَإِذَا سَمِعُوا", "Wa Iza Sami'oo", "Al-Ma'idah", 5, 82, "Al-An'am", 6, 110, 149, "Al-Ma'idah 82 - Al-An'am 110"),
      JuzInfo(8, "وَلَوْ أَنَّنَا", "Wa Lau Annana", "Al-An'am", 6, 111, "Al-A'raf", 7, 87, 142, "Al-An'am 111 - Al-A'raf 87"),
      JuzInfo(9, "قَالَ الْمَلَأُ", "Qalal Mala'o", "Al-A'raf", 7, 88, "Al-Anfal", 8, 40, 159, "Al-A'raf 88 - Al-Anfal 40"),
      JuzInfo(10, "وَاعْلَمُوا", "Wa'lamoo", "Al-Anfal", 8, 41, "At-Tawbah", 9, 92, 127, "Al-Anfal 41 - At-Tawbah 92"),
      JuzInfo(11, "يَعْتَذِرُونَ", "Ya'taziroon", "At-Tawbah", 9, 93, "Hud", 11, 5, 151, "At-Tawbah 93 - Hud 5"),
      JuzInfo(12, "وَمَا مِنْ دَابَّةٍ", "Wa Ma Min Dabbah", "Hud", 11, 6, "Yusuf", 12, 52, 170, "Hud 6 - Yusuf 52"),
      JuzInfo(13, "وَمَا أُبَرِّئُ", "Wa Ma Ubarri'u", "Yusuf", 12, 53, "Ibrahim", 14, 52, 154, "Yusuf 53 - Ibrahim 52"),
      JuzInfo(14, "رُبَمَا", "Rubama", "Al-Hijr", 15, 1, "An-Nahl", 16, 128, 227, "Al-Hijr 1 - An-Nahl 128"),
      JuzInfo(15, "سُبْحَانَ الَّذِي", "Subhanallazi", "Al-Isra", 17, 1, "Al-Kahf", 18, 74, 185, "Al-Isra 1 - Al-Kahf 74"),
      JuzInfo(16, "قَالَ أَلَمْ", "Qala Alam", "Al-Kahf", 18, 75, "Ta-Ha", 20, 135, 269, "Al-Kahf 75 - Ta-Ha 135"),
      JuzInfo(17, "اقْتَرَبَ", "Iqtaraba", "Al-Anbiya", 21, 1, "Al-Hajj", 22, 78, 190, "Al-Anbiya 1 - Al-Hajj 78"),
      JuzInfo(18, "قَدْ أَفْلَحَ", "Qad Aflaha", "Al-Mu'minun", 23, 1, "Al-Furqan", 25, 20, 202, "Al-Mu'minun 1 - Al-Furqan 20"),
      JuzInfo(19, "وَقَالَ الَّذِينَ", "Wa Qalal Lazina", "Al-Furqan", 25, 21, "An-Naml", 27, 55, 339, "Al-Furqan 21 - An-Naml 55"),
      JuzInfo(20, "أَمَّنْ خَلَقَ", "Amman Khalaqa", "An-Naml", 27, 56, "Al-Ankabut", 29, 45, 171, "An-Naml 56 - Al-Ankabut 45"),
      JuzInfo(21, "اتْلُ مَا أُوحِيَ", "Utlu Ma Oohiya", "Al-Ankabut", 29, 46, "Al-Ahzab", 33, 30, 178, "Al-Ankabut 46 - Al-Ahzab 30"),
      JuzInfo(22, "وَمَنْ يَقْنُتْ", "Wa Man Yaqnut", "Al-Ahzab", 33, 31, "Ya-Sin", 36, 27, 169, "Al-Ahzab 31 - Ya-Sin 27"),
      JuzInfo(23, "وَمَا لِيَ", "Wa Maliya", "Ya-Sin", 36, 28, "Az-Zumar", 39, 31, 357, "Ya-Sin 28 - Az-Zumar 31"),
      JuzInfo(24, "فَمَنْ أَظْلَمُ", "Faman Azlamu", "Az-Zumar", 39, 32, "Fussilat", 41, 46, 175, "Az-Zumar 32 - Fussilat 46"),
      JuzInfo(25, "إِلَيْهِ يُرَدُّ", "Ilayhi Yuraddu", "Fussilat", 41, 47, "Al-Jathiyah", 45, 37, 246, "Fussilat 47 - Al-Jathiyah 37"),
      JuzInfo(26, "حم", "Ha-Meem", "Al-Ahqaf", 46, 1, "Adh-Dhariyat", 51, 30, 195, "Al-Ahqaf 1 - Adh-Dhariyat 30"),
      JuzInfo(27, "قَالَ فَمَا خَطْبُكُمْ", "Qala Fama Khatbukum", "Adh-Dhariyat", 51, 31, "Al-Hadid", 57, 29, 399, "Adh-Dhariyat 31 - Al-Hadid 29"),
      JuzInfo(28, "قَدْ سَمِعَ اللَّهُ", "Qad Sami' Allah", "Al-Mujadila", 58, 1, "At-Tahrim", 66, 12, 137, "Al-Mujadila 1 - At-Tahrim 12"),
      JuzInfo(29, "تَبَارَكَ الَّذِي", "Tabarakallazi", "Al-Mulk", 67, 1, "Al-Mursalat", 77, 50, 431, "Al-Mulk 1 - Al-Mursalat 50"),
      JuzInfo(30, "عَمَّ يَتَسَاءَلُونَ", "Amma Yatasa'aloon", "An-Naba", 78, 1, "An-Nas", 114, 6, 564, "An-Naba 1 - An-Nas 6")
    )
  }
}
