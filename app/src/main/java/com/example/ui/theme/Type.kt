package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.MushafScript

// High quality verified Open Source Fonts
val AmiriFontFamily = FontFamily(
  Font(R.font.amiri, FontWeight.Normal),
  Font(R.font.amiri, FontWeight.Bold)
)

// Official King Fahd Complex (KFGQPC) Madinah Uthmanic Hafs v18 font
val KfgqpcUthmanicFontFamily = FontFamily(
  Font(R.font.kfgqpc_uthmanic_hafs, FontWeight.Normal),
  Font(R.font.kfgqpc_uthmanic_hafs, FontWeight.Bold)
)

// Fallback Uthmanic Quran font
val AmiriQuranFontFamily = FontFamily(
  Font(R.font.amiri_quran, FontWeight.Normal),
  Font(R.font.amiri_quran, FontWeight.Bold)
)

// Official Quran.com Indo-Pak Mushaf font (indopak-nastaleeq-waqf-lazim-v4.2.1)
val IndoPakMushafFontFamily = FontFamily(
  Font(R.font.indopak_mushaf, FontWeight.Normal),
  Font(R.font.indopak_mushaf, FontWeight.Bold)
)

// Fallback Naskh Arabic font
val NotoNaskhArabicFontFamily = FontFamily(
  Font(R.font.noto_naskh_arabic, FontWeight.Normal),
  Font(R.font.noto_naskh_arabic, FontWeight.Bold)
)

// Bundled Nastaliq fallback font for Urdu tiles, cascading menus, translations, Tafseer, and toasts
// (used automatically until cached Jameel Noori Nastaleeq TTF is loaded by UrduFontManager)
val NotoNastaliqUrduFontFamily = FontFamily(
  Font(R.font.noto_nastaliq_urdu, FontWeight.Normal),
  Font(R.font.noto_nastaliq_urdu, FontWeight.Medium),
  Font(R.font.noto_nastaliq_urdu, FontWeight.SemiBold),
  Font(R.font.noto_nastaliq_urdu, FontWeight.Bold)
)

// Serif reading font for English word meanings & full translations
val MerriweatherFontFamily = FontFamily(
  Font(R.font.merriweather, FontWeight.Normal),
  Font(R.font.merriweather, FontWeight.Medium),
  Font(R.font.merriweather, FontWeight.SemiBold),
  Font(R.font.merriweather, FontWeight.Bold)
)

fun MushafScript.quranFontFamily(): FontFamily = when (this) {
  MushafScript.UTHMANI -> KfgqpcUthmanicFontFamily
  MushafScript.INDOPAK -> IndoPakMushafFontFamily
}

fun MushafScript.quranFontWeight(): FontWeight = when (this) {
  MushafScript.UTHMANI -> FontWeight.Normal
  MushafScript.INDOPAK -> FontWeight.Bold
}

fun MushafScript.lineHeightMultiplier(): Float = when (this) {
  MushafScript.UTHMANI -> 2.0f
  MushafScript.INDOPAK -> 2.05f
}

fun MushafScript.wordCardLineHeightMultiplier(): Float = when (this) {
  MushafScript.UTHMANI -> 1.65f
  MushafScript.INDOPAK -> 2.05f
}

val OutfitFontFamily = FontFamily(
  Font(R.font.outfit, FontWeight.Normal),
  Font(R.font.outfit, FontWeight.Medium),
  Font(R.font.outfit, FontWeight.SemiBold),
  Font(R.font.outfit, FontWeight.Bold)
)

val AppTypography = Typography(
  displayLarge = TextStyle(
    fontFamily = OutfitFontFamily,
    fontWeight = FontWeight.Bold,
    fontSize = 32.sp,
    lineHeight = 40.sp,
    letterSpacing = (-0.5).sp
  ),
  displayMedium = TextStyle(
    fontFamily = OutfitFontFamily,
    fontWeight = FontWeight.SemiBold,
    fontSize = 28.sp,
    lineHeight = 36.sp
  ),
  headlineLarge = TextStyle(
    fontFamily = OutfitFontFamily,
    fontWeight = FontWeight.Bold,
    fontSize = 24.sp,
    lineHeight = 32.sp
  ),
  headlineMedium = TextStyle(
    fontFamily = OutfitFontFamily,
    fontWeight = FontWeight.SemiBold,
    fontSize = 20.sp,
    lineHeight = 28.sp
  ),
  titleLarge = TextStyle(
    fontFamily = OutfitFontFamily,
    fontWeight = FontWeight.SemiBold,
    fontSize = 18.sp,
    lineHeight = 26.sp
  ),
  titleMedium = TextStyle(
    fontFamily = OutfitFontFamily,
    fontWeight = FontWeight.Medium,
    fontSize = 16.sp,
    lineHeight = 24.sp
  ),
  bodyLarge = TextStyle(
    fontFamily = OutfitFontFamily,
    fontWeight = FontWeight.Normal,
    fontSize = 16.sp,
    lineHeight = 24.sp,
    letterSpacing = 0.2.sp
  ),
  bodyMedium = TextStyle(
    fontFamily = OutfitFontFamily,
    fontWeight = FontWeight.Normal,
    fontSize = 14.sp,
    lineHeight = 20.sp,
    letterSpacing = 0.1.sp
  ),
  bodySmall = TextStyle(
    fontFamily = OutfitFontFamily,
    fontWeight = FontWeight.Normal,
    fontSize = 12.sp,
    lineHeight = 16.sp
  ),
  labelLarge = TextStyle(
    fontFamily = OutfitFontFamily,
    fontWeight = FontWeight.SemiBold,
    fontSize = 14.sp,
    lineHeight = 20.sp
  ),
  labelMedium = TextStyle(
    fontFamily = OutfitFontFamily,
    fontWeight = FontWeight.Medium,
    fontSize = 12.sp,
    lineHeight = 16.sp
  ),
  labelSmall = TextStyle(
    fontFamily = OutfitFontFamily,
    fontWeight = FontWeight.Medium,
    fontSize = 11.sp,
    lineHeight = 14.sp
  )
)
