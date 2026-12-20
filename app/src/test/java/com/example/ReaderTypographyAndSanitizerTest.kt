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
    org.junit.Assert.assertTrue(chapterPrimary.contains("fields=text_indopak_nastaleeq,text_uthmani"))
    org.junit.Assert.assertTrue(chapterPrimary.contains("words=true&word_fields=text_indopak_nastaleeq,text_uthmani,char_type_name"))
    org.junit.Assert.assertTrue(chapterFallback.contains("api.qurancdn.com/api/v4/verses/by_chapter/2"))

    val (juzPrimary, _) = com.example.data.repository.QuranIndoPakScriptApi.versesByJuzUrls(1)
    org.junit.Assert.assertTrue(juzPrimary.contains("verses/by_juz/1"))
    org.junit.Assert.assertTrue(juzPrimary.contains("fields=text_indopak_nastaleeq,text_uthmani"))
    org.junit.Assert.assertTrue(juzPrimary.contains("words=true&word_fields=text_indopak_nastaleeq,text_uthmani,char_type_name"))

    assertEquals("_indopak_v2", com.example.data.repository.QuranIndoPakScriptApi.VERSE_CACHE_VERSION_SUFFIX)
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
              { "id": 1, "position": 1, "char_type_name": "word", "text_uthmani": "رَيْبَ", "text_indopak_nastaleeq": "رَیْبَ\u06D8" },
              { "id": 2, "position": 2, "char_type_name": "pause", "text_uthmani": "\u06DB", "text_indopak_nastaleeq": "\u06DB\u06DA" },
              { "id": 3, "position": 3, "char_type_name": "word", "text_uthmani": "فِيهِ", "text_indopak_nastaleeq": "فِیْهِ\u0615" },
              { "id": 4, "position": 4, "char_type_name": "end", "text_uthmani": "٢", "text_indopak_nastaleeq": "٢" }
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
    // End marker skipped, word + pause + word preserved
    assertEquals(3, ayah.words.size)
    assertEquals("رَیْبَ\u06D8", ayah.words[0].arabicIndopak)
    assertEquals(1, ayah.words[0].position)
    assertEquals("doubt", ayah.words[0].english)
    org.junit.Assert.assertTrue(ayah.words[1].isPause)
    assertEquals("\u06DB\u06DA", ayah.words[1].arabicIndopak)
    assertEquals("فِیْهِ\u0615", ayah.words[2].arabicIndopak)
    assertEquals(2, ayah.words[2].position)
    assertEquals("in it", ayah.words[2].english)
    // Uthmani preserved untouched
    assertEquals("رَيْبَ", ayah.words[0].arabic)
    // WordTimingCalculator skips pause tokens so audio sync aligns strictly with spoken words 1 & 2
    val segments = com.example.audio.WordTimingCalculator.buildPhoneticFallbackSegments(ayah.words)
    assertEquals(listOf(1, 2), segments.map { it.wordPosition })
  }
}
