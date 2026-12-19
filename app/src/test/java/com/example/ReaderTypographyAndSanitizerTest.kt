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
}
