package com.example

import androidx.compose.ui.graphics.Color
import com.example.model.AppTheme
import com.example.ui.theme.colorSchemeForTheme
import com.example.ui.theme.extendedColorsForTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SixThemeSystemTest {

  @Test
  fun `cycling through 6 themes advances 1 to 6 and wraps back to 1`() {
    var current = AppTheme.THEME_1_IVORY_EMERALD
    assertEquals(1, current.index)
    assertFalse(current.isDark)

    current = current.next()
    assertEquals(AppTheme.THEME_2_ROYAL_SAPPHIRE, current)
    assertEquals(2, current.index)
    assertFalse(current.isDark)

    current = current.next()
    assertEquals(AppTheme.THEME_3_ROYAL_PARCHMENT, current)
    assertEquals(3, current.index)
    assertFalse(current.isDark)

    current = current.next()
    assertEquals(AppTheme.THEME_4_MIDNIGHT_SLATE, current)
    assertEquals(4, current.index)
    assertTrue(current.isDark)

    current = current.next()
    assertEquals(AppTheme.THEME_5_ROYAL_OUD, current)
    assertEquals(5, current.index)
    assertTrue(current.isDark)

    current = current.next()
    assertEquals(AppTheme.THEME_6_KAABA_KISWAH, current)
    assertEquals(6, current.index)
    assertTrue(current.isDark)

    current = current.next()
    assertEquals(AppTheme.THEME_1_IVORY_EMERALD, current)
  }

  @Test
  fun `all 6 themes match exact hex and highlighter color specifications`() {
    // Theme 2: Royal Sapphire & Pearl
    val t2Scheme = colorSchemeForTheme(AppTheme.THEME_2_ROYAL_SAPPHIRE)
    val t2Ext = extendedColorsForTheme(AppTheme.THEME_2_ROYAL_SAPPHIRE)
    assertEquals(Color(0xFFF4F7FC), t2Scheme.background)
    assertEquals(Color(0xFFFFFFFF), t2Scheme.surface)
    assertEquals(Color(0xFFEDF2FA), t2Ext.wordCardBackground)
    assertEquals(Color(0xFFC5D4E8), t2Ext.wordCardKeyEdge)
    assertEquals(Color(0xFF0A1629), t2Ext.fullAyahArabicText)
    assertEquals(Color(0xFF0D1B2E), t2Scheme.onSurface)
    assertEquals(Color(0xFF5C6F8C), t2Ext.mutedText)
    assertEquals(Color(0xFF1B4F8C), t2Ext.emeraldAccent)
    assertEquals(Color(0xFFD4A017), t2Ext.primaryGold)

    // Theme 3: Royal Parchment / Sepia Mushaf
    val t3Scheme = colorSchemeForTheme(AppTheme.THEME_3_ROYAL_PARCHMENT)
    val t3Ext = extendedColorsForTheme(AppTheme.THEME_3_ROYAL_PARCHMENT)
    assertEquals(Color(0xFFEFE6D5), t3Scheme.background)
    assertEquals(Color(0xFFFAF4E8), t3Scheme.surface)
    assertEquals(Color(0xFFE8DEC9), t3Ext.wordCardBackground)
    assertEquals(Color(0xFFC4B497), t3Ext.wordCardKeyEdge)
    assertEquals(Color(0xFF26180D), t3Ext.fullAyahArabicText)
    assertEquals(Color(0xFF2C1D11), t3Scheme.onSurface)
    assertEquals(Color(0xFF75604D), t3Ext.mutedText)
    assertEquals(Color(0xFF5C3B21), t3Ext.emeraldAccent)
    assertEquals(Color(0xFFA86F28), t3Ext.primaryGold)

    // Theme 5: Royal Oud & Espresso
    val t5Scheme = colorSchemeForTheme(AppTheme.THEME_5_ROYAL_OUD)
    val t5Ext = extendedColorsForTheme(AppTheme.THEME_5_ROYAL_OUD)
    assertEquals(Color(0xFF140D09), t5Scheme.background)
    assertEquals(Color(0xFF1F150F), t5Scheme.surface)
    assertEquals(Color(0xFF2A1D15), t5Ext.wordCardBackground)
    assertEquals(Color(0xFF0D0805), t5Ext.wordCardKeyEdge)
    assertEquals(Color(0xFFF7EFE2), t5Ext.fullAyahArabicText)
    assertEquals(Color(0xFFF5ECE0), t5Scheme.onSurface)
    assertEquals(Color(0xFFA69382), t5Ext.mutedText)
    assertEquals(Color(0xFFE2B354), t5Ext.emeraldAccent)
    assertEquals(Color(0xFFD8A648), t5Ext.primaryGold)

    // Theme 6: Kaaba Kiswah OLED Black & 24K Gold
    val t6Scheme = colorSchemeForTheme(AppTheme.THEME_6_KAABA_KISWAH)
    val t6Ext = extendedColorsForTheme(AppTheme.THEME_6_KAABA_KISWAH)
    assertEquals(Color(0xFF000000), t6Scheme.background)
    assertEquals(Color(0xFF0D0D0F), t6Scheme.surface)
    assertEquals(Color(0xFF161619), t6Ext.wordCardBackground)
    assertEquals(Color(0xFF050506), t6Ext.wordCardKeyEdge)
    assertEquals(Color(0xFFF7F3E8), t6Ext.fullAyahArabicText)
    assertEquals(Color(0xFFF5F2EB), t6Scheme.onSurface)
    assertEquals(Color(0xFF8E8B82), t6Ext.mutedText)
    assertEquals(Color(0xFFD4AF37), t6Ext.emeraldAccent)
    assertEquals(Color(0xFFD4AF37), t6Ext.primaryGold)
  }
}
