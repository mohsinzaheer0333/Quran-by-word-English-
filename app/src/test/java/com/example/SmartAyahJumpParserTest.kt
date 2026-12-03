package com.example

import com.example.model.SurahInfo
import com.example.ui.home.components.SmartAyahJumpMatch
import com.example.ui.home.components.SmartAyahJumpParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SmartAyahJumpParserTest {

  private val sampleSurahs = listOf(
    SurahInfo(1, "Al-Fatihah", "الفاتحة", "Al-Fātiĥah", 7, "makkah"),
    SurahInfo(2, "Al-Baqarah", "البقرة", "Al-Baqarah", 286, "madinah"),
    SurahInfo(114, "An-Nas", "الناس", "An-Nās", 6, "makkah")
  )

  @Test
  fun parse_validSurahAyahReference_returnsValidMatch() {
    val result = SmartAyahJumpParser.parse("2:255", sampleSurahs)
    assertTrue(result is SmartAyahJumpMatch.Valid)
    val valid = result as SmartAyahJumpMatch.Valid
    assertEquals(2, valid.surahNumber)
    assertEquals("Al-Baqarah", valid.surahNameEnglish)
    assertEquals("البقرة", valid.surahNameArabic)
    assertEquals(255, valid.ayahNumber)
  }

  @Test
  fun parse_whitespaceAroundColon_returnsValidMatch() {
    val result = SmartAyahJumpParser.parse("  1 : 7 ", sampleSurahs)
    assertTrue(result is SmartAyahJumpMatch.Valid)
    val valid = result as SmartAyahJumpMatch.Valid
    assertEquals(1, valid.surahNumber)
    assertEquals(7, valid.ayahNumber)
  }

  @Test
  fun parse_ayahExceedsSurahLength_returnsOutOfRange() {
    val result = SmartAyahJumpParser.parse("1:99", sampleSurahs)
    assertTrue(result is SmartAyahJumpMatch.OutOfRange)
    val outOfRange = result as SmartAyahJumpMatch.OutOfRange
    assertEquals(1, outOfRange.surahNumber)
    assertEquals(7, outOfRange.maxAyah)
  }

  @Test
  fun parse_plainSurahNameOrNumber_returnsNone() {
    assertEquals(SmartAyahJumpMatch.None, SmartAyahJumpParser.parse("Baqarah", sampleSurahs))
    assertEquals(SmartAyahJumpMatch.None, SmartAyahJumpParser.parse("36", sampleSurahs))
    assertEquals(SmartAyahJumpMatch.None, SmartAyahJumpParser.parse("115:1", sampleSurahs))
    assertEquals(SmartAyahJumpMatch.None, SmartAyahJumpParser.parse("", sampleSurahs))
  }
}
