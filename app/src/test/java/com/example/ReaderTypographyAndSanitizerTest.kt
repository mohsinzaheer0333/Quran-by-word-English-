package com.example

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import com.example.data.repository.QuranRepositoryImpl
import com.example.model.MushafScript
import com.example.ui.theme.DarkArabicFullText
import com.example.ui.theme.DarkArabicWordText
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkWordCardKeyEdge
import com.example.ui.theme.IndoPakMushafFontFamily
import com.example.ui.theme.KfgqpcUthmanicFontFamily
import com.example.ui.theme.LightArabicInk
import com.example.ui.theme.LightBackground
import com.example.ui.theme.LightWordCardKeyEdge
import com.example.ui.theme.lineHeightMultiplier
import com.example.ui.theme.quranFontFamily
import com.example.ui.theme.quranFontWeight
import com.example.ui.theme.wordCardLineHeightMultiplier
import org.junit.Assert.assertEquals
import org.junit.Test

class ReaderTypographyAndSanitizerTest {

  @Test
  fun stripTranslationFootnotes_removesSupTagsAndNormalizesSpacing() {
    val raw = "All praise is due to Allah<sup foot_note=195932>1</sup>, Lord of the worlds<sup>2</sup>."
    val cleaned = QuranRepositoryImpl.stripTranslationFootnotes(raw)
    assertEquals("All praise is due to Allah, Lord of the worlds.", cleaned)
  }

  @Test
  fun stripTranslationFootnotes_preservesCleanText() {
    val raw = "In the name of Allah, the Entirely Merciful, the Especially Merciful."
    val cleaned = QuranRepositoryImpl.stripTranslationFootnotes(raw)
    assertEquals(raw, cleaned)
  }

  @Test
  fun indoPakScript_usesBoldIndoPakMushafFontAndGenerousLineHeight() {
    assertEquals(IndoPakMushafFontFamily, MushafScript.INDOPAK.quranFontFamily())
    assertEquals(FontWeight.Bold, MushafScript.INDOPAK.quranFontWeight())
    assertEquals(2.05f, MushafScript.INDOPAK.lineHeightMultiplier(), 0.001f)
    assertEquals(2.05f, MushafScript.INDOPAK.wordCardLineHeightMultiplier(), 0.001f)
  }

  @Test
  fun uthmaniScript_usesKfgqpcUthmanicFontAndStandardLineHeight() {
    assertEquals(KfgqpcUthmanicFontFamily, MushafScript.UTHMANI.quranFontFamily())
    assertEquals(FontWeight.Normal, MushafScript.UTHMANI.quranFontWeight())
    assertEquals(2.0f, MushafScript.UTHMANI.lineHeightMultiplier(), 0.001f)
    assertEquals(1.65f, MushafScript.UTHMANI.wordCardLineHeightMultiplier(), 0.001f)
  }

  @Test
  fun lightAndDarkColorPalettes_matchExactSpecification() {
    assertEquals(Color(0xFFF7F5EE), LightBackground)
    assertEquals(Color(0xFF11241E), LightArabicInk)
    assertEquals(Color(0xFFC8BFA6), LightWordCardKeyEdge)
    assertEquals(Color(0xFF0B1117), DarkBackground)
    assertEquals(Color(0xFFF4EFE6), DarkArabicFullText)
    assertEquals(Color(0xFFF4EFE6), DarkArabicWordText)
    assertEquals(Color(0xFF070C12), DarkWordCardKeyEdge)
  }

  @Test
  fun urduFontLoader_usesFullGlyphNotoNastaliqUrduWith225xLineHeightAndValidatesTtf() {
    assertEquals(
      com.example.ui.theme.NotoNastaliqUrduFontFamily,
      com.example.ui.theme.UrduFontLoader.urduFontFamily.value
    )
    assertEquals(
      com.example.ui.theme.NotoNastaliqUrduFontFamily,
      com.example.ui.theme.UrduFontFamily.value
    )
    assertEquals(
      com.example.ui.theme.NotoNastaliqUrduFontFamily,
      com.example.ui.theme.UrduFontManager.urduFontFamily.value
    )
    assertEquals(2.25f, com.example.ui.theme.URDU_LINE_HEIGHT_MULTIPLIER, 0.001f)
    assertEquals(34.875f, com.example.ui.theme.UrduFontManager.urduLineHeightSp(15.5f), 0.01f)
    assertEquals(true, com.example.ui.theme.UrduPlatformTextStyle.paragraphStyle?.includeFontPadding)
    org.junit.Assert.assertTrue(
      com.example.ui.theme.UrduFontLoader.isValidFontHeader(byteArrayOf(0x00, 0x01, 0x00, 0x00))
    )
    org.junit.Assert.assertTrue(
      com.example.ui.theme.UrduFontLoader.isValidFontHeader("OTTO".toByteArray())
    )
    org.junit.Assert.assertFalse(
      com.example.ui.theme.UrduFontLoader.isValidFontHeader("<htm".toByteArray())
    )
    org.junit.Assert.assertTrue(
      com.example.ui.theme.UrduFontManager.containsUrduCharacters("آسان ترجمہ قرآن")
    )
    org.junit.Assert.assertTrue(
      com.example.ui.theme.UrduFontManager.containsUrduCharacters("اردو تفاسیر (2)")
    )
    org.junit.Assert.assertTrue(
      com.example.ui.theme.UrduFontManager.containsUrduCharacters("اردو")
    )
    org.junit.Assert.assertFalse(
      com.example.ui.theme.UrduFontManager.containsUrduCharacters("Saheeh International")
    )
  }

  @Test
  fun audioSeekBarPalette_usesMidnightNavyAndWarmGoldWithZeroGreen() {
    assertEquals(Color(0xFF182C4C), com.example.ui.theme.AudioSeekBarNavy)
    assertEquals(Color(0xFFB6862C), com.example.ui.theme.AudioSeekBarGold)
  }

  @Test
  fun aboutSourcesLicenses_containsExactRequiredAttributionBlocksAndRoute() {
    assertEquals("about_sources_licenses", com.example.ui.navigation.Screen.AboutSourcesLicenses.route)
    assertEquals("About, Sources & Licenses", com.example.ui.about.AboutSourcesLicensesContent.SCREEN_TITLE)

    val blocks = com.example.ui.about.AboutSourcesLicensesContent.ATTRIBUTION_BLOCKS
    assertEquals(4, blocks.size)

    assertEquals("Quran Data & Translations", blocks[0].title)
    assertEquals(
      "Quranic text, translations, and tafsirs are provided by Quran Foundation (quran.com). Displayed without modification.",
      blocks[0].body
    )

    assertEquals("Audio Recitations", blocks[1].title)
    assertEquals(
      "Ayah-by-ayah recitations by 12 Qura are streamed from EveryAyah.com and word-by-word pronunciation audio from QuranCDN (Quran Foundation).",
      blocks[1].body
    )

    assertEquals("Open-Source Fonts & Public Domain Works", blocks[2].title)
    assertEquals(
      "Typography uses commercial-safe open-license fonts: Noto Nastaliq Urdu (SIL OFL 1.1), Noto Naskh Arabic (SIL OFL 1.1), Roboto (Apache 2.0), Merriweather (SIL OFL 1.1), and Indo-Pak script font (Quran Foundation). Any classical Public Domain texts or CC BY 4.0 works loaded via remote catalog remain attributed to their original authors.",
      blocks[2].body
    )

    assertEquals("Privacy & Advertising Notice", blocks[3].title)
    assertEquals(
      "User reading history, bookmarks, and Quranic content are kept strictly separate and are never used for advertising profiling.",
      blocks[3].body
    )
  }

  @Test
  fun indoPakScriptApi_requestsOfficialTextIndopakNastaleeqAndPreservesAllWaqfAndPauseTokens() {
    val (chapterPrimary, chapterFallback) = com.example.data.repository.QuranIndoPakScriptApi.versesByChapterUrls(2)
    org.junit.Assert.assertTrue(chapterPrimary.contains("fields=text_indopak_nastaleeq,text_qpc_hafs,text_uthmani"))
    org.junit.Assert.assertTrue(chapterPrimary.contains("words=true&word_fields=text_indopak_nastaleeq,text_qpc_hafs,text_uthmani,char_type_name"))
    org.junit.Assert.assertFalse(chapterPrimary.contains("mushaf=7"))
    org.junit.Assert.assertTrue(chapterFallback.contains("api.qurancdn.com/api/v4/verses/by_chapter/2"))

    val (juzPrimary, _) = com.example.data.repository.QuranIndoPakScriptApi.versesByJuzUrls(1)
    org.junit.Assert.assertTrue(juzPrimary.contains("verses/by_juz/1"))
    org.junit.Assert.assertTrue(juzPrimary.contains("fields=text_indopak_nastaleeq,text_qpc_hafs,text_uthmani"))
    org.junit.Assert.assertTrue(juzPrimary.contains("words=true&word_fields=text_indopak_nastaleeq,text_qpc_hafs,text_uthmani,char_type_name"))
    org.junit.Assert.assertFalse(juzPrimary.contains("mushaf=7"))

    val (fallbackChPrimary, fallbackChSecondary) =
      com.example.data.repository.QuranIndoPakScriptApi.indopakNastaleeqChapterUrls(2)
    org.junit.Assert.assertTrue(fallbackChPrimary.endsWith("/quran/verses/indopak_nastaleeq?chapter_number=2"))
    org.junit.Assert.assertTrue(fallbackChSecondary.endsWith("/quran/verses/indopak_nastaleeq?chapter_number=2"))

    val (fallbackJuzPrimary, _) =
      com.example.data.repository.QuranIndoPakScriptApi.indopakNastaleeqJuzUrls(3)
    org.junit.Assert.assertTrue(fallbackJuzPrimary.endsWith("/quran/verses/indopak_nastaleeq?juz_number=3"))

    assertEquals(
      "_qpc_hafs_v2",
      com.example.data.repository.QuranIndoPakScriptApi.UTHMANI_CACHE_VERSION_SUFFIX
    )
    assertEquals(
      "_indopak_nastaleeq_v5_qpc_hafs_v2",
      com.example.data.repository.QuranIndoPakScriptApi.VERSE_CACHE_VERSION_SUFFIX
    )
    assertEquals(
      "https://verses.quran.foundation/fonts/quran/hafs/nastaleeq/indopak/indopak-nastaleeq-waqf-lazim-v4.2.1.ttf",
      com.example.ui.theme.IndoPakFontLoader.OFFICIAL_INDOPAK_TTF_URL
    )
    assertEquals(
      "indopak_nastaleeq_waqf_lazim.ttf",
      com.example.ui.theme.IndoPakFontLoader.CACHE_FILE_NAME
    )

    val sampleJson = """
      {
        "verses": [
          {
            "verse_key": "2:2",
            "text_uthmani": "ذَٰلِكَ ٱلْكِتَـٰبُ لَا رَيْبَ ۛ فِيهِ ۛ",
            "text_indopak_nastaleeq": "ذٰلِكَ الْكِتٰبُ لَا رَیْبَ\u06DB\u06DA فِیْهِ\u0615",
            "words": [
              { "id": 1, "position": 1, "char_type_name": "rub-el-hizb", "text_uthmani": "\u06DE", "text_indopak_nastaleeq": "\u06DE" },
              { "id": 2, "position": 2, "char_type_name": "word", "text_uthmani": "رَيْبَ", "text_indopak_nastaleeq": "رَیْبَ\u06D8" },
              { "id": 3, "position": 3, "char_type_name": "pause", "text_uthmani": "\u06DB", "text_indopak_nastaleeq": "\u06DB\u06DA" },
              { "id": 4, "position": 4, "char_type_name": "word", "text_uthmani": "فِيهِ", "text_indopak_nastaleeq": "فِیْهِ\u0615" },
              { "id": 5, "position": 5, "char_type_name": "sajdah", "text_uthmani": "\u06E9", "text_indopak_nastaleeq": "\u06E9" },
              { "id": 6, "position": 6, "char_type_name": "end", "text_uthmani": "٢", "text_indopak_nastaleeq": "٢" }
            ]
          }
        ],
        "pagination": { "next_page": null }
      }
    """.trimIndent()

    val bundled = listOf(
      com.example.model.Ayah(
        surahNumber = 2,
        ayahNumber = 2,
        surahNameArabic = "البقرة",
        surahNameEnglish = "Al-Baqarah",
        juzNumber = 1,
        arabicText = "رَيْبَ فِيهِ",
        englishTranslation = "No doubt in it",
        words = listOf(
          com.example.model.WordTranslation(id = 10, position = 1, arabic = "رَيْبَ", english = "doubt"),
          com.example.model.WordTranslation(id = 11, position = 2, arabic = "فِيهِ", english = "in it")
        )
      )
    )

    val parsed = com.example.data.repository.QuranIndoPakScriptApi.parseVersesPageJson(sampleJson)
    val merged = com.example.data.repository.QuranIndoPakScriptApi.mergeRemoteIndoPakScript(bundled, parsed.verses)
    assertEquals(1, merged.size)
    val ayah = merged.first()
    // End marker skipped; rub-el-hizb + word + pause + word + sajdah preserved in original API order
    assertEquals(5, ayah.words.size)
    assertEquals(com.example.model.WordTranslation.CHAR_TYPE_RUB_EL_HIZB, ayah.words[0].charTypeName)
    org.junit.Assert.assertTrue(ayah.words[0].isPause)
    assertEquals("رَیْبَ\u06D8", ayah.words[1].arabicIndopak)
    assertEquals(1, ayah.words[1].position)
    assertEquals("doubt", ayah.words[1].english)
    org.junit.Assert.assertTrue(ayah.words[2].isPause)
    assertEquals("\u06DB\u06DA", ayah.words[2].arabicIndopak)
    assertEquals("فِیْهِ\u0615", ayah.words[3].arabicIndopak)
    assertEquals(2, ayah.words[3].position)
    assertEquals("in it", ayah.words[3].english)
    assertEquals(com.example.model.WordTranslation.CHAR_TYPE_SAJDAH, ayah.words[4].charTypeName)
    org.junit.Assert.assertTrue(ayah.words[4].isPause)
    // Uthmani falls back to text_uthmani when text_qpc_hafs is absent
    assertEquals("رَيْبَ", ayah.words[1].arabic)
    // WordTimingCalculator skips pause/sajdah/rub-el-hizb tokens so audio sync aligns strictly with spoken words 1 & 2
    val segments = com.example.audio.WordTimingCalculator.buildPhoneticFallbackSegments(ayah.words)
    assertEquals(listOf(1, 2), segments.map { it.wordPosition })

    // Verify fallback /quran/verses/indopak_nastaleeq fills missing verse text verbatim (e.g. 2:253 trailing mark)
    val fallbackJson = """
      {
        "verses": [
          { "id": 260, "verse_key": "2:253", "text_indopak_nastaleeq": "وَلٰكِنَّ اللّٰهَ یَفْعَلُ مَا یُرِیْدُ \u06D8" }
        ]
      }
    """.trimIndent()
    val fallbackParsed = com.example.data.repository.QuranIndoPakScriptApi.parseIndopakNastaleeqVersesJson(fallbackJson)
    assertEquals("وَلٰكِنَّ اللّٰهَ یَفْعَلُ مَا یُرِیْدُ \u06D8", fallbackParsed["2:253"])

    val missingPrimary = mapOf(
      "2:253" to com.example.data.repository.QuranIndoPakScriptApi.RemoteVerseScript(
        verseKey = "2:253",
        textIndopakNastaleeq = "",
        textUthmani = "وَلَـٰكِنَّ ٱللَّهَ يَفْعَلُ مَا يُرِيدُ",
        words = emptyList()
      )
    )
    val supplemented = com.example.data.repository.QuranIndoPakScriptApi.supplementWithIndopakFallbackIfNeeded(
      primary = missingPrimary,
      fetchFallback = { fallbackParsed }
    )
    assertEquals("وَلٰكِنَّ اللّٰهَ یَفْعَلُ مَا یُرِیْدُ \u06D8", supplemented["2:253"]?.textIndopakNastaleeq)
  }

  @Test
  fun uthmaniQpcHafs_pairsOfficialFontAndPreservesSilentAlifU06DFIn2_148() {
    assertEquals(
      "https://verses.quran.foundation/fonts/quran/hafs/uthmanic_hafs/UthmanicHafs1Ver18.ttf",
      com.example.ui.theme.UthmaniFontLoader.OFFICIAL_UTHMANI_TTF_URL
    )
    assertEquals(
      "uthmanic_hafs_v18.ttf",
      com.example.ui.theme.UthmaniFontLoader.CACHE_FILE_NAME
    )

    val qpcWord1 = "فَٱسۡتَبِقُوا\u06DF"
    val qpcWord2 = "تَكُونُوا\u06DF"
    val qpcVerse = "فَٱسۡتَبِقُوا\u06DF ٱلۡخَيۡرَٰتِ أَيۡنَ مَا تَكُونُوا\u06DF"
    val sample2148Json = """
      {
        "verses": [
          {
            "verse_key": "2:148",
            "text_qpc_hafs": "$qpcVerse",
            "text_uthmani": "فَٱسْتَبِقُوا۟ ٱلْخَيْرَٰتِ أَيْنَ مَا تَكُونُوا۟",
            "text_indopak_nastaleeq": "فَاسْتَبِقُوا الْخَیْرٰتِ",
            "words": [
              { "id": 101, "position": 1, "char_type_name": "word", "text_qpc_hafs": "$qpcWord1", "text_uthmani": "فَٱسْتَبِقُوا۟", "text_indopak_nastaleeq": "فَاسْتَبِقُوا" },
              { "id": 102, "position": 2, "char_type_name": "word", "text_qpc_hafs": "$qpcWord2", "text_uthmani": "تَكُونُوا۟", "text_indopak_nastaleeq": "تَكُوْنُوْا" }
            ]
          }
        ],
        "pagination": { "next_page": null }
      }
    """.trimIndent()

    val bundled = listOf(
      com.example.model.Ayah(
        surahNumber = 2,
        ayahNumber = 148,
        surahNameArabic = "البقرة",
        surahNameEnglish = "Al-Baqarah",
        juzNumber = 2,
        arabicText = "فَٱسْتَبِقُوا۟ تَكُونُوا۟",
        englishTranslation = "So race to all that is good; wherever you may be",
        words = listOf(
          com.example.model.WordTranslation(id = 1, position = 1, arabic = "فَٱسْتَبِقُوا۟", english = "So race"),
          com.example.model.WordTranslation(id = 2, position = 2, arabic = "تَكُونُوا۟", english = "you may be")
        )
      )
    )

    val parsed = com.example.data.repository.QuranIndoPakScriptApi.parseVersesPageJson(sample2148Json)
    val merged = com.example.data.repository.QuranIndoPakScriptApi.mergeRemoteIndoPakScript(bundled, parsed.verses)
    val ayah = merged.first()

    // Verbatim text_qpc_hafs with U+06DF strictly preserved (never stripped or altered)
    assertEquals(qpcVerse, ayah.arabicTextFor(MushafScript.UTHMANI))
    org.junit.Assert.assertTrue(ayah.arabicText.contains('\u06DF'))
    assertEquals(qpcWord1, ayah.words[0].arabicFor(MushafScript.UTHMANI))
    assertEquals(qpcWord2, ayah.words[1].arabicFor(MushafScript.UTHMANI))
    org.junit.Assert.assertTrue(ayah.words[0].arabic.contains('\u06DF'))
    org.junit.Assert.assertTrue(ayah.words[1].arabic.contains('\u06DF'))
    // Indo-Pak untouched
    assertEquals("فَاسْتَبِقُوا الْخَیْرٰتِ", ayah.arabicTextFor(MushafScript.INDOPAK))
  }

  @Test
  fun indoPakMushafDisplayFormatter_handlesWaqfGapsExclusionsAndMedallionDeduplicationGlobally() {
    val formatter = com.example.ui.theme.IndoPakMushafDisplayFormatter

    // 1. Standalone Waqf tokens (check a)
    assertEquals(com.example.ui.theme.IndoPakMushafDisplayFormatter.WaqfGapKind.WIDE, formatter.detectWaqfGap("\u06D8"))
    assertEquals(com.example.ui.theme.IndoPakMushafDisplayFormatter.WaqfGapKind.WIDE, formatter.detectWaqfGap("\u06D6"))
    assertEquals(com.example.ui.theme.IndoPakMushafDisplayFormatter.WaqfGapKind.WIDE, formatter.detectWaqfGap("\u06D7"))
    assertEquals(com.example.ui.theme.IndoPakMushafDisplayFormatter.WaqfGapKind.WIDE, formatter.detectWaqfGap("\u06DB\u06DA"))
    assertEquals(com.example.ui.theme.IndoPakMushafDisplayFormatter.WaqfGapKind.WIDE, formatter.detectWaqfGap("\uE005"))
    assertEquals(com.example.ui.theme.IndoPakMushafDisplayFormatter.WaqfGapKind.SINGLE, formatter.detectWaqfGap("\u0615"))
    assertEquals(com.example.ui.theme.IndoPakMushafDisplayFormatter.WaqfGapKind.SINGLE, formatter.detectWaqfGap("\u0617"))
    assertEquals(com.example.ui.theme.IndoPakMushafDisplayFormatter.WaqfGapKind.SINGLE, formatter.detectWaqfGap("\u06D9"))
    assertEquals(com.example.ui.theme.IndoPakMushafDisplayFormatter.WaqfGapKind.SINGLE, formatter.detectWaqfGap("\u06DA"))
    assertEquals(com.example.ui.theme.IndoPakMushafDisplayFormatter.WaqfGapKind.SINGLE, formatter.detectWaqfGap("\u06DB"))
    assertEquals(com.example.ui.theme.IndoPakMushafDisplayFormatter.WaqfGapKind.SINGLE, formatter.detectWaqfGap("\u06DC"))

    // 2. Word-attached trailing Waqf (check b)
    assertEquals(com.example.ui.theme.IndoPakMushafDisplayFormatter.WaqfGapKind.WIDE, formatter.detectWaqfGap("اللّٰهُ\u06D8"))
    assertEquals(com.example.ui.theme.IndoPakMushafDisplayFormatter.WaqfGapKind.WIDE, formatter.detectWaqfGap("بَلٰى\u06D6"))
    assertEquals(com.example.ui.theme.IndoPakMushafDisplayFormatter.WaqfGapKind.WIDE, formatter.detectWaqfGap("فِیْهِ\u0615\u06E6"))
    assertEquals(com.example.ui.theme.IndoPakMushafDisplayFormatter.WaqfGapKind.WIDE, formatter.detectWaqfGap("کَلِمَةً\uE006"))
    assertEquals(com.example.ui.theme.IndoPakMushafDisplayFormatter.WaqfGapKind.SINGLE, formatter.detectWaqfGap("رَیْبَ\u06DB"))
    assertEquals(com.example.ui.theme.IndoPakMushafDisplayFormatter.WaqfGapKind.SINGLE, formatter.detectWaqfGap("تَقُوۡلُوۡنَ\u06D9"))
    assertEquals(com.example.ui.theme.IndoPakMushafDisplayFormatter.WaqfGapKind.SINGLE, formatter.detectWaqfGap("نَـصۡرًا\u200B\u06DA\u200F"))

    // 3. Mid-word Tajweed marks MUST NOT trigger Waqf spacing
    assertEquals(com.example.ui.theme.IndoPakMushafDisplayFormatter.WaqfGapKind.NONE, formatter.detectWaqfGap("قَوۡمً\u06E2ا"))
    assertEquals(com.example.ui.theme.IndoPakMushafDisplayFormatter.WaqfGapKind.NONE, formatter.detectWaqfGap("فَٱسۡتَبِقُوا\u06DF"))
    assertEquals(com.example.ui.theme.IndoPakMushafDisplayFormatter.WaqfGapKind.NONE, formatter.detectWaqfGap("الْعٰلَمِیْنَ"))

    // 4. Placeholder dimensions (1.25em wide, 0.90em single, 0.30em medallion, height = 1.sp)
    assertEquals(1.25f, formatter.inlineContentMap[formatter.INLINE_GAP_WIDE_ID]!!.placeholder.width.value, 0.001f)
    assertEquals(0.90f, formatter.inlineContentMap[formatter.INLINE_GAP_SINGLE_ID]!!.placeholder.width.value, 0.001f)
    assertEquals(0.30f, formatter.inlineContentMap[formatter.INLINE_GAP_MEDALLION_ID]!!.placeholder.width.value, 0.001f)
    assertEquals(1f, formatter.inlineContentMap[formatter.INLINE_GAP_WIDE_ID]!!.placeholder.height.value, 0.001f)

    // 5. Inline spacer sits immediately AFTER Waqf mark and BEFORE space + next word;
    //    when NO built-in medallion exists, fallback gold (2) badge is shown.
    val noMedallionFormatted = formatter.formatForCompose(
      rawText = "ذٰلِكَ الْكِتٰبُ لَا رَیْبَ\u06D8 فِیْهِ\u06DB هُدًی",
      fallbackVerseEndNumber = "(2)"
    )
    org.junit.Assert.assertFalse(noMedallionFormatted.hasBuiltInMedallion)
    org.junit.Assert.assertTrue(noMedallionFormatted.annotatedString.text.contains("(2)"))
    val inlineAnns = noMedallionFormatted.annotatedString.getStringAnnotations(
      tag = "androidx.compose.foundation.text.inlineContent",
      start = 0,
      end = noMedallionFormatted.annotatedString.length
    )
    assertEquals(listOf(formatter.INLINE_GAP_WIDE_ID, formatter.INLINE_GAP_SINGLE_ID), inlineAnns.map { it.item })
    // Verify placeholder sits immediately before the space separating the next word
    assertEquals(' ', noMedallionFormatted.annotatedString.text[inlineAnns[0].end])
    assertEquals(' ', noMedallionFormatted.annotatedString.text[inlineAnns[1].end])

    // 6. Built-in medallion deduplication: standalone PUA / Arabic-Indic digits / \u06DD suppresses duplicate (253)
    //    and inserts 0.30.em breathing spacer before the medallion.
    val withStandaloneMedallion = formatter.formatForCompose(
      rawText = "وَلٰكِنَّ اللّٰهَ یَفْعَلُ مَا یُرِیْدُ \uE0FD",
      fallbackVerseEndNumber = "(253)"
    )
    org.junit.Assert.assertTrue(withStandaloneMedallion.hasBuiltInMedallion)
    org.junit.Assert.assertFalse(withStandaloneMedallion.annotatedString.text.contains("(253)"))
    val medallionAnns = withStandaloneMedallion.annotatedString.getStringAnnotations(
      tag = "androidx.compose.foundation.text.inlineContent",
      start = 0,
      end = withStandaloneMedallion.annotatedString.length
    )
    assertEquals(listOf(formatter.INLINE_GAP_MEDALLION_ID), medallionAnns.map { it.item })

    // 7. Attached built-in medallion (\u06DD + Arabic-Indic digit) also deduplicates cleanly
    val withAttachedMedallion = formatter.formatForCompose(
      rawText = "الْحَمْدُ لِلّٰهِ رَبِّ الْعٰلَمِیْنَ\u06DD١",
      fallbackVerseEndNumber = "(1)"
    )
    org.junit.Assert.assertTrue(withAttachedMedallion.hasBuiltInMedallion)
    org.junit.Assert.assertFalse(withAttachedMedallion.annotatedString.text.contains("(1)"))
    val attachedAnns = withAttachedMedallion.annotatedString.getStringAnnotations(
      tag = "androidx.compose.foundation.text.inlineContent",
      start = 0,
      end = withAttachedMedallion.annotatedString.length
    )
    assertEquals(listOf(formatter.INLINE_GAP_MEDALLION_ID), attachedAnns.map { it.item })
  }
}
