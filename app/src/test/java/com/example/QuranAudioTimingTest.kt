package com.example

import com.example.audio.AyahPlaybackLoopMode
import com.example.audio.QariCatalog
import com.example.audio.QuranAudioUrls
import com.example.audio.WordTimingCalculator
import com.example.model.WordTranslation
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class QuranAudioTimingTest {

  @Test
  fun wordAndAyahAudioUrls_formatWithThreeDigitZeroPadding() {
    assertEquals(
      "https://audio.qurancdn.com/wbw/001_001_001.mp3",
      QuranAudioUrls.wordAudioUrl(1, 1, 1)
    )
    assertEquals(
      "https://audio.qurancdn.com/wbw/002_255_012.mp3",
      QuranAudioUrls.wordAudioUrl(2, 255, 12)
    )
    assertEquals(
      "https://everyayah.com/data/Alafasy_128kbps/001001.mp3",
      QuranAudioUrls.everyAyahUrl(QariCatalog.DEFAULT, 1, 1)
    )
    assertEquals(
      "https://everyayah.com/data/Ayman_Sowaid_64kbps/114006.mp3",
      QuranAudioUrls.everyAyahUrl(QariCatalog.byId("ayman_suwaid"), 114, 6)
    )
    assertEquals(
      "https://everyayah.com/data/Saood_ash-Shuraym_192kbps/002255.mp3",
      QuranAudioUrls.everyAyahUrl(QariCatalog.byId("shuraim"), 2, 255)
    )
  }

  @Test
  fun qariCatalog_containsExact12EveryAyahQuraWithCleanStyles() {
    assertEquals(12, QariCatalog.ALL.size)
    val expectedFolders = listOf(
      "Alafasy_128kbps",
      "Husary_128kbps",
      "Abdurrahmaan_As-Sudais_192kbps",
      "Saood_ash-Shuraym_192kbps",
      "MaherAlMuaiqly128kbps",
      "Yasser_Ad-Dussary_128kbps",
      "Ghamadi_40kbps",
      "Abdul_Basit_Murattal_192kbps",
      "Minshawy_Murattal_128kbps",
      "Hudhaify_128kbps",
      "Abu_Bakr_Ash-Shaatree_128kbps",
      "Ayman_Sowaid_64kbps"
    )
    assertEquals(expectedFolders, QariCatalog.ALL.map { it.everyAyahFolder })

    val expectedStyles = listOf(
      "Murattal",
      "Clear Tajweed",
      "Masjid al-Haram",
      "Masjid al-Haram",
      "Masjid al-Haram",
      "Masjid al-Haram",
      "Smooth Murattal",
      "Classic Murattal",
      "Soulful Murattal",
      "Masjid an-Nabawi",
      "Calm Murattal",
      "Tajweed Master"
    )
    assertEquals(expectedStyles, QariCatalog.ALL.map { it.styleLabel })

    val forbiddenTerms = listOf("kbps", "everyayah", "live api", "public domain", "word sync", "json")
    QariCatalog.ALL.forEachIndexed { idx, qari ->
      assertEquals(idx + 1, qari.rank)
      assertFalse(qari.compactDisplayLabel.contains("#"))
      val combinedUiText = "${qari.name} ${qari.shortName} ${qari.styleLabel}".lowercase()
      forbiddenTerms.forEach { term ->
        assertFalse("Unexpected technical text '$term' in ${qari.id}", combinedUiText.contains(term))
      }
    }

    val dropdownEntries = com.example.ui.reader.ReaderTextCatalog.QARI_DROPDOWN_ENTRIES
    assertEquals(12, dropdownEntries.size)
    dropdownEntries.forEach { entry ->
      val combined = "${entry.displayTitle} ${entry.subtitle}".lowercase()
      forbiddenTerms.forEach { term ->
        assertFalse("Unexpected technical text '$term' in dropdown ${entry.qariId}", combined.contains(term))
      }
    }
  }

  @Test
  fun catalogRepository_mergesRemovesAndFallsBackSilently() {
    val base = com.example.data.repository.CatalogRepository.BUILT_IN_SNAPSHOT

    // Blank and malformed JSON fall back silently to built-in catalog
    assertEquals(base, com.example.data.repository.CatalogRepository.applyRemoteCatalogJson(base, ""))
    assertEquals(base, com.example.data.repository.CatalogRepository.applyRemoteCatalogJson(base, "{not valid json"))

    // Valid remote catalog.json merges new items, sanitizes style labels, and removes requested IDs
    val remoteJson = """
      {
        "removeTranslationIds": ["en_pickthall"],
        "removeTafsirIds": ["ar_wasit"],
        "removeQariIds": ["ghamdi"],
        "translations": [
          {
            "id": "en_public_domain_extra",
            "name": "Extra Public Domain Translation",
            "shortName": "Extra PD",
            "author": "Classical Scholar",
            "language": "en",
            "quranComId": 999
          }
        ],
        "tafsirs": [
          {
            "id": "en_extra_tafsir",
            "name": "Extra Classical Tafsir",
            "shortName": "Extra Tafsir",
            "author": "Classical Mufassir",
            "language": "en",
            "quranComId": 998
          }
        ],
        "qaris": [
          {
            "id": "custom_qari",
            "name": "Sheikh Custom Reciter",
            "shortName": "Custom",
            "everyAyahFolder": "Custom_128kbps",
            "styleLabel": "Murattal • 128kbps • EveryAyah"
          }
        ]
      }
    """.trimIndent()

    val merged = com.example.data.repository.CatalogRepository.applyRemoteCatalogJson(base, remoteJson)
    assertFalse(merged.translations.any { it.id == "en_pickthall" })
    assertTrue(merged.translations.any { it.id == "en_public_domain_extra" && it.quranComId == 999 })
    assertFalse(merged.tafsirs.any { it.id == "ar_wasit" })
    assertTrue(merged.tafsirs.any { it.id == "en_extra_tafsir" && it.quranComId == 998 })
    assertFalse(merged.qaris.any { it.id == "ghamdi" })
    val addedQari = merged.qaris.firstOrNull { it.id == "custom_qari" }
    assertNotNull(addedQari)
    assertEquals("Murattal", addedQari!!.styleLabel)
    assertEquals(12, merged.qaris.size)
    assertEquals((1..12).toList(), merged.qaris.map { it.rank })
  }

  @Test
  fun playbackSpeed_cyclesAndStepsThrough075_100_125_150_175_200() {
    assertEquals(1.0f, QuranAudioUrls.nextSpeed(0.75f), 0.001f)
    assertEquals(1.25f, QuranAudioUrls.nextSpeed(1.0f), 0.001f)
    assertEquals(1.5f, QuranAudioUrls.nextSpeed(1.25f), 0.001f)
    assertEquals(1.75f, QuranAudioUrls.nextSpeed(1.5f), 0.001f)
    assertEquals(2.0f, QuranAudioUrls.nextSpeed(1.75f), 0.001f)
    assertEquals(0.75f, QuranAudioUrls.nextSpeed(2.0f), 0.001f)

    // One-index clamped +/- stepping
    assertEquals(0.75f, QuranAudioUrls.previousSpeed(0.75f), 0.001f)
    assertEquals(0.75f, QuranAudioUrls.previousSpeed(1.0f), 0.001f)
    assertEquals(1.0f, QuranAudioUrls.previousSpeed(1.25f), 0.001f)
    assertEquals(1.25f, QuranAudioUrls.previousSpeed(1.5f), 0.001f)
    assertEquals(1.5f, QuranAudioUrls.previousSpeed(1.75f), 0.001f)
    assertEquals(1.75f, QuranAudioUrls.previousSpeed(2.0f), 0.001f)

    assertEquals(1.0f, QuranAudioUrls.nextClampedSpeed(0.75f), 0.001f)
    assertEquals(1.25f, QuranAudioUrls.nextClampedSpeed(1.0f), 0.001f)
    assertEquals(1.5f, QuranAudioUrls.nextClampedSpeed(1.25f), 0.001f)
    assertEquals(1.75f, QuranAudioUrls.nextClampedSpeed(1.5f), 0.001f)
    assertEquals(2.0f, QuranAudioUrls.nextClampedSpeed(1.75f), 0.001f)
    assertEquals(2.0f, QuranAudioUrls.nextClampedSpeed(2.0f), 0.001f)

    assertEquals("0.75x", QuranAudioUrls.formatSpeed(0.75f))
    assertEquals("1.0x", QuranAudioUrls.formatSpeed(1.0f))
    assertEquals("1.25x", QuranAudioUrls.formatSpeed(1.25f))
    assertEquals("1.5x", QuranAudioUrls.formatSpeed(1.5f))
    assertEquals("1.75x", QuranAudioUrls.formatSpeed(1.75f))
    assertEquals("2.0x", QuranAudioUrls.formatSpeed(2.0f))
  }

  @Test
  fun playbackLoopModes_matchExpectedLabelsAndStatusDescriptions() {
    val modes = AyahPlaybackLoopMode.values()
    assertEquals(3, modes.size)
    assertEquals("Once", modes[0].label)
    assertEquals("• Plays 1 ayah", modes[0].description)
    assertEquals("Repeat", modes[1].label)
    assertEquals("• Repeats same ayah", modes[1].description)
    assertEquals("Auto-Next", modes[2].label)
    assertEquals("• Auto plays next ayah", modes[2].description)
  }

  @Test
  fun readerTextCatalog_containsExpectedTafsirAndTranslationBooks() {
    val arTafsirs = com.example.ui.reader.ReaderTextCatalog.tafsirsForLanguage(com.example.ui.reader.ReaderTextLanguage.ARABIC)
    val enTafsirs = com.example.ui.reader.ReaderTextCatalog.tafsirsForLanguage(com.example.ui.reader.ReaderTextLanguage.ENGLISH)
    val urTafsirs = com.example.ui.reader.ReaderTextCatalog.tafsirsForLanguage(com.example.ui.reader.ReaderTextLanguage.URDU)

    assertEquals(11, com.example.ui.reader.ReaderTextCatalog.TAFSIR_BOOKS.size)
    assertEquals(listOf(14, 15, 90, 91, 94, 16, 93), arTafsirs.map { it.quranComId })
    assertEquals(listOf(168, 169), enTafsirs.map { it.quranComId })
    assertEquals(listOf(160, 159), urTafsirs.map { it.quranComId })

    val enTranslations = com.example.ui.reader.ReaderTextCatalog.translationsForLanguage(com.example.ui.reader.ReaderTextLanguage.ENGLISH)
    val urTranslations = com.example.ui.reader.ReaderTextCatalog.translationsForLanguage(com.example.ui.reader.ReaderTextLanguage.URDU)
    val arTranslations = com.example.ui.reader.ReaderTextCatalog.translationsForLanguage(com.example.ui.reader.ReaderTextLanguage.ARABIC)

    assertEquals(13, com.example.ui.reader.ReaderTextCatalog.TRANSLATION_BOOKS.size)
    assertEquals(listOf(20, 131, 84, 203, 85, 19, 22), enTranslations.map { it.quranComId })
    assertEquals(listOf(819, 54, 234, 151, 158), urTranslations.map { it.quranComId })
    assertEquals(listOf(16), arTranslations.map { it.quranComId })
    assertTrue(arTranslations.first().isTafsirResource)

    val (trPrimary, trFallback) = com.example.ui.reader.ReaderTextRepository.translationChapterUrls(131, 2)
    assertEquals("https://api.quran.com/api/v4/quran/translations/131?chapter_number=2", trPrimary)
    assertEquals("https://api.qurancdn.com/api/v4/quran/translations/131?chapter_number=2", trFallback)

    val (arPrimary, arFallback) = com.example.ui.reader.ReaderTextRepository.tafsirByAyahUrls(16, "2:255")
    assertEquals("https://api.quran.com/api/v4/tafsirs/16/by_ayah/2:255", arPrimary)
    assertEquals("https://api.qurancdn.com/api/v4/tafsirs/16/by_ayah/2:255", arFallback)

    assertEquals(12, com.example.ui.reader.ReaderTextCatalog.QARI_DROPDOWN_ENTRIES.size)
    assertEquals("Ibn Kathir", com.example.ui.reader.ReaderTextCatalog.DEFAULT_TAFSIR.shortName)
    assertEquals("Saheeh Int.", com.example.ui.reader.ReaderTextCatalog.DEFAULT_TRANSLATION.shortName)
    assertEquals(
      "In the name of Allah.",
      com.example.ui.reader.ReaderTextRepository.cleanHtmlText("<p>In the name of Allah.<sup foot_note=1>1</sup></p>")
    )
  }

  @Test
  fun cleanEnglishForTts_stripsParenthesesAndBrackets() {
    assertEquals("In the name", QuranAudioUrls.cleanEnglishForTts("In (the) name"))
    assertEquals("All praise", QuranAudioUrls.cleanEnglishForTts("[All]   praise"))
  }

  @Test
  fun parseChapterTimestampsJson_normalizesRelativeToTimestampFrom() {
    val sampleJson = """
      {
        "audio_file": {
          "timestamps": [
            {
              "verse_key": "1:2",
              "timestamp_from": 5000,
              "timestamp_to": 9000,
              "segments": [
                [1, 5000, 6000],
                [2, 6000, 7000],
                [3, 7000, 8000],
                [4, 8000, 9000]
              ]
            }
          ]
        }
      }
    """.trimIndent()

    val parsed = WordTimingCalculator.parseChapterTimestampsJson(sampleJson)
    val segments = parsed["1:2"]
    assertNotNull(segments)
    assertEquals(4, segments!!.size)
    assertEquals(0L, segments[0].startMs)
    assertEquals(1000L, segments[0].endMs)
    assertEquals(4000L, segments[0].verseDurationMs)
    assertEquals(1, WordTimingCalculator.findActiveWordPositionByMs(segments, 400L, 4000L))
    assertEquals(2, WordTimingCalculator.findActiveWordPositionByMs(segments, 1400L, 4000L))
    assertEquals(3, WordTimingCalculator.findActiveWordPositionByMs(segments, 2400L, 4000L))
    assertEquals(4, WordTimingCalculator.findActiveWordPositionByMs(segments, 3500L, 4000L))
  }

  @Test
  fun phoneticFallbackSegments_coverFullDurationMonotonically() {
    val words = listOf(
      WordTranslation(1, 1, "بِسْمِ", "In the name"),
      WordTranslation(2, 2, "ٱللَّهِ", "of Allah"),
      WordTranslation(3, 3, "ٱلرَّحْمَـٰنِ", "the Most Gracious"),
      WordTranslation(4, 4, "ٱلرَّحِيمِ", "the Most Merciful")
    )
    val segments = WordTimingCalculator.buildPhoneticFallbackSegments(words)
    assertEquals(4, segments.size)
    for (i in 0 until segments.lastIndex) {
      assertTrue(segments[i].endFraction <= segments[i + 1].startFraction + 0.0001f)
    }
    assertEquals(1, WordTimingCalculator.findActiveWordPosition(segments, 0.0f))
    assertEquals(4, WordTimingCalculator.findActiveWordPosition(segments, 0.99f))
  }

  @Test
  fun audioPlaybackState_pausedPreservesTimestampWordAndLoopMode() {
    for (mode in AyahPlaybackLoopMode.values()) {
      val pausedState = com.example.audio.AudioPlaybackState(
        mode = com.example.audio.AudioPlaybackMode.FULL_AYAH,
        activeVerseKey = "2:255",
        activeWordPosition = 7,
        isPlaying = false,
        isBuffering = false,
        isPaused = true,
        progress = 0.42f,
        currentPositionMs = 5240L,
        durationMs = 12480L,
        loopMode = mode
      )
      assertTrue(pausedState.isAyahActive("2:255"))
      assertFalse(pausedState.isAyahPlaying("2:255"))
      assertTrue(pausedState.isAyahPaused("2:255"))
      assertEquals(7, pausedState.activeWordForVerse("2:255"))
      assertEquals(5240L, pausedState.currentPositionMs)
      assertEquals(mode, pausedState.loopMode)
    }
  }

  @Test
  fun cachePolicy_respectsSevenDayStalenessAndCachedAtEntities() {
    val sevenDaysMs = 7L * 24L * 60L * 60L * 1000L
    assertEquals(sevenDaysMs, com.example.ui.reader.ReaderTextRepository.CACHE_STALE_MS)

    val now = 1_750_000_000_000L
    assertTrue(com.example.ui.reader.ReaderTextRepository.isCacheStale(0L, now))
    assertFalse(com.example.ui.reader.ReaderTextRepository.isCacheStale(now - (sevenDaysMs - 1_000L), now))
    assertTrue(com.example.ui.reader.ReaderTextRepository.isCacheStale(now - sevenDaysMs, now))
    assertTrue(com.example.ui.reader.ReaderTextRepository.isCacheStale(now - (sevenDaysMs + 60_000L), now))

    val verseEntity = com.example.data.local.CachedSurahVerseEntity(
      verseKey = "1:1",
      surahNumber = 1,
      ayahNumber = 1,
      juzNumber = 1,
      surahNameArabic = "الفاتحة",
      surahNameEnglish = "Al-Fatihah",
      arabicText = "بِسْمِ ٱللَّهِ ٱلرَّحْمَـٰنِ ٱلرَّحِيمِ",
      arabicTextIndopak = "بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّحِيْمِ",
      englishTranslation = "In the name of Allah",
      wordsJson = "[]",
      cachedAt = now
    )
    val trEntity = com.example.data.local.CachedTranslationEntity(
      cacheKey = "131_1:1",
      resourceId = 131,
      surahNumber = 1,
      verseKey = "1:1",
      text = "In the Name of Allah",
      cachedAt = now
    )
    val tafsirEntity = com.example.data.local.CachedTafsirEntity(
      cacheKey = "169_1:1",
      tafsirId = 169,
      surahNumber = 1,
      verseKey = "1:1",
      text = "Commentary text",
      cachedAt = now
    )
    assertEquals(now, verseEntity.cachedAt)
    assertEquals(now, trEntity.cachedAt)
    assertEquals(now, tafsirEntity.cachedAt)
  }

  @Test
  fun cleanHtmlText_stripsSupFootnotesEntitiesAndStrayPunctuationSpaces() {
    val raw = "<p>Guide us to the straight path <sup foot_note=195922>1</sup> , not those who earned anger.<sup foot_note=195923>2</sup></p><p>Second paragraph &mdash; &ldquo;clean&rdquo; &amp; &#8217;ok&#8217;.</p>"
    val cleaned = com.example.ui.reader.ReaderTextRepository.cleanHtmlText(raw)
    assertFalse(cleaned.contains("<sup"))
    assertFalse(cleaned.contains("195922"))
    assertTrue(cleaned.startsWith("Guide us to the straight path, not those who earned anger."))
    assertTrue(cleaned.contains("\nSecond paragraph — "))
    assertTrue(cleaned.contains("& 'ok'"))
  }

  @Test
  fun audioPlaybackState_reportsBufferingAndSupportedSpeedsAccurately() {
    assertEquals(listOf(0.75f, 1.0f, 1.25f, 1.5f, 1.75f, 2.0f), QuranAudioUrls.SUPPORTED_SPEEDS)

    val bufferingAyah = com.example.audio.AudioPlaybackState(
      mode = com.example.audio.AudioPlaybackMode.FULL_AYAH,
      activeVerseKey = "2:286",
      activeWordPosition = 1,
      isPlaying = false,
      isBuffering = true,
      playbackSpeed = 1.5f
    )
    assertTrue(bufferingAyah.isAyahActive("2:286"))
    assertTrue(bufferingAyah.isAyahBuffering("2:286"))
    assertFalse(bufferingAyah.isAyahPlaying("2:286"))
    assertEquals(1.5f, bufferingAyah.playbackSpeed, 0.001f)

    val bufferingWord = com.example.audio.AudioPlaybackState(
      mode = com.example.audio.AudioPlaybackMode.SINGLE_WORD,
      activeVerseKey = "1:1",
      activeWordPosition = 2,
      isPlaying = false,
      isBuffering = true,
      playbackSpeed = 0.75f
    )
    assertTrue(bufferingWord.isWordPlaying("1:1", 2))
    assertFalse(bufferingWord.isWordPlaying("1:1", 3))
  }
}
