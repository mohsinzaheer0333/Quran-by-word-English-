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
  fun urduFontManager_defaultsToNotoFallback_validatesTtfAndComputes19xLineHeight() {
    assertEquals(
      com.example.ui.theme.NotoNastaliqUrduFontFamily,
      com.example.ui.theme.UrduFontManager.urduFontFamily.value
    )
    assertEquals(1.9f, com.example.ui.theme.URDU_LINE_HEIGHT_MULTIPLIER, 0.001f)
    assertEquals(30.4f, com.example.ui.theme.UrduFontManager.urduLineHeightSp(16f), 0.01f)
    org.junit.Assert.assertTrue(
      com.example.ui.theme.UrduFontManager.isValidFontHeader(byteArrayOf(0x00, 0x01, 0x00, 0x00))
    )
    org.junit.Assert.assertTrue(
      com.example.ui.theme.UrduFontManager.isValidFontHeader("OTTO".toByteArray())
    )
    org.junit.Assert.assertFalse(
      com.example.ui.theme.UrduFontManager.isValidFontHeader("<htm".toByteArray())
    )
    org.junit.Assert.assertTrue(
      com.example.ui.theme.UrduFontManager.containsUrduCharacters("کنز الایمان")
    )
    org.junit.Assert.assertTrue(
      com.example.ui.theme.UrduFontManager.containsUrduCharacters("اردو تفاسیر (3)")
    )
    org.junit.Assert.assertTrue(
      com.example.ui.theme.UrduFontManager.containsUrduCharacters("اردو")
    )
    org.junit.Assert.assertFalse(
      com.example.ui.theme.UrduFontManager.containsUrduCharacters("Saheeh International")
    )
  }
}
