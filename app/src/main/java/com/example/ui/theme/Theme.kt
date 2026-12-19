package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.AppTheme
import com.example.model.ThemeMode

// ============================================================================
// Material 3 ColorSchemes for all 6 Themes
// ============================================================================
val Theme1LightColorScheme = lightColorScheme(
  primary = EmeraldPrimary,
  onPrimary = Color.White,
  primaryContainer = EmeraldPrimaryContainer,
  onPrimaryContainer = OnEmeraldContainer,
  secondary = GoldSecondary,
  onSecondary = Color.White,
  secondaryContainer = GoldSecondaryContainer,
  onSecondaryContainer = OnGoldSecondaryContainer,
  background = LightBackground,
  onBackground = LightOnBackground,
  surface = LightSurface,
  onSurface = LightOnSurface,
  surfaceVariant = LightSurfaceVariant,
  onSurfaceVariant = LightOnSurfaceVariant,
  outline = LightOutline,
  outlineVariant = LightOutlineVariant
)

val Theme2SapphireColorScheme = lightColorScheme(
  primary = SapphireEmeraldDeep,
  onPrimary = Color.White,
  primaryContainer = SapphirePrimaryContainer,
  onPrimaryContainer = SapphireEmeraldDeep,
  secondary = SapphireGoldAccent,
  onSecondary = Color.White,
  secondaryContainer = Color(0xFFFCF4DF),
  onSecondaryContainer = Color(0xFF4F3804),
  background = SapphirePageBg,
  onBackground = SapphireTextPrimary,
  surface = SapphireSurface,
  onSurface = SapphireTextPrimary,
  surfaceVariant = SapphireBox,
  onSurfaceVariant = SapphireTextSecondary,
  outline = SapphireBorderHairline,
  outlineVariant = SapphireBoxHover
)

val Theme3ParchmentColorScheme = lightColorScheme(
  primary = ParchmentEmeraldDeep,
  onPrimary = Color.White,
  primaryContainer = ParchmentPrimaryContainer,
  onPrimaryContainer = ParchmentEmeraldDeep,
  secondary = ParchmentGoldAccent,
  onSecondary = Color.White,
  secondaryContainer = Color(0xFFF3E7D2),
  onSecondaryContainer = ParchmentEmeraldDeep,
  background = ParchmentPageBg,
  onBackground = ParchmentTextPrimary,
  surface = ParchmentSurface,
  onSurface = ParchmentTextPrimary,
  surfaceVariant = ParchmentBox,
  onSurfaceVariant = ParchmentTextSecondary,
  outline = ParchmentBorderHairline,
  outlineVariant = ParchmentBoxHover
)

val Theme4MidnightColorScheme = darkColorScheme(
  primary = DarkGoldPrimary,
  onPrimary = DarkBackground,
  primaryContainer = DarkGoldBadgeBg,
  onPrimaryContainer = DarkGoldLight,
  secondary = DarkGoldPrimary,
  onSecondary = DarkBackground,
  secondaryContainer = DarkGoldBadgeBg,
  onSecondaryContainer = DarkGoldLight,
  tertiary = DarkEmeraldAccent,
  onTertiary = DarkBackground,
  background = DarkBackground,
  onBackground = DarkOnBackground,
  surface = DarkSurface,
  onSurface = DarkOnSurface,
  surfaceVariant = DarkSurfaceVariant,
  onSurfaceVariant = DarkOnSurfaceVariant,
  outline = DarkOutline,
  outlineVariant = DarkOutlineVariant
)

val Theme5OudColorScheme = darkColorScheme(
  primary = OudEmeraldDeep,
  onPrimary = OudPageBg,
  primaryContainer = OudGoldTint,
  onPrimaryContainer = OudGoldLight,
  secondary = OudGoldAccent,
  onSecondary = OudPageBg,
  secondaryContainer = OudGoldTint,
  onSecondaryContainer = OudGoldLight,
  tertiary = OudEmeraldDeep,
  onTertiary = OudPageBg,
  background = OudPageBg,
  onBackground = OudTextPrimary,
  surface = OudSurface,
  onSurface = OudTextPrimary,
  surfaceVariant = OudBox,
  onSurfaceVariant = OudTextSecondary,
  outline = OudBorderHairline,
  outlineVariant = OudBox
)

val Theme6KiswahColorScheme = darkColorScheme(
  primary = KiswahEmeraldDeep,
  onPrimary = KiswahPageBg,
  primaryContainer = KiswahGoldTint,
  onPrimaryContainer = KiswahGoldLight,
  secondary = KiswahGoldAccent,
  onSecondary = KiswahPageBg,
  secondaryContainer = KiswahGoldTint,
  onSecondaryContainer = KiswahGoldLight,
  tertiary = KiswahEmeraldDeep,
  onTertiary = KiswahPageBg,
  background = KiswahPageBg,
  onBackground = KiswahTextPrimary,
  surface = KiswahSurface,
  onSurface = KiswahTextPrimary,
  surfaceVariant = KiswahBox,
  onSurfaceVariant = KiswahTextSecondary,
  outline = KiswahBorderHairline,
  outlineVariant = KiswahBox
)

val LightColorScheme = Theme1LightColorScheme
val DarkColorScheme = Theme4MidnightColorScheme

@Immutable
data class NoorExtendedColors(
  val appTheme: AppTheme,
  val isDark: Boolean,
  val pageRadialGlow: Color = Color.Transparent,
  val topBarGradientStart: Color,
  val topBarGradientEnd: Color,
  val outerContainerStart: Color,
  val outerContainerEnd: Color,
  val innerCardBackground: Color,
  val innerBoxHover: Color,
  val homeSubtleSurface: Color,
  val fullAyahBoxBackground: Color,
  val wordCardBackground: Color,
  val wordCardKeyEdge: Color,
  val activeWordCardBackground: Color,
  val activeWordCardBorder: Color,
  val activeWordCardKeyEdge: Color,
  val goldTint: Color,
  val heroWordHighlightBg: Color,
  val heroWordHighlightText: Color,
  val heroWordHighlightUnderline: Color,
  val translationBoxBackground: Color,
  val cardBorder: Color,
  val emeraldAccent: Color,
  val primaryGold: Color,
  val lightGold: Color,
  val badgeBackground: Color,
  val badgeBorder: Color,
  val badgeText: Color,
  val sectionPillBackground: Color,
  val sectionPillBorder: Color,
  val sectionPillText: Color,
  val translationAccentStart: Color,
  val translationAccentEnd: Color,
  val fullAyahArabicText: Color,
  val wordArabicText: Color,
  val wordArabicActiveText: Color,
  val surahTitleText: Color,
  val surahArabicSubtitleText: Color,
  val wordEnglishText: Color,
  val mutedText: Color,
  val topBarActionIconTint: Color,
  val juzArabicNameText: Color
) {
  val topBarBrush: Brush
    get() = Brush.verticalGradient(listOf(topBarGradientStart, topBarGradientEnd))

  val outerContainerBrush: Brush
    get() = Brush.verticalGradient(listOf(outerContainerStart, outerContainerEnd))

  val translationAccentBrush: Brush
    get() = Brush.verticalGradient(listOf(translationAccentStart, translationAccentEnd))
}

// Theme 1 (Existing Light — Ivory & Emerald)
val Theme1IvoryNoorColors = NoorExtendedColors(
  appTheme = AppTheme.THEME_1_IVORY_EMERALD,
  isDark = false,
  pageRadialGlow = Color.Transparent,
  topBarGradientStart = LightSurface,
  topBarGradientEnd = LightSurface,
  outerContainerStart = LightSurface,
  outerContainerEnd = LightSurface,
  innerCardBackground = LightInnerBox,
  innerBoxHover = LightInnerBoxHover,
  homeSubtleSurface = HomeSubtleLight,
  fullAyahBoxBackground = LightInnerBox,
  wordCardBackground = LightInnerBox,
  wordCardKeyEdge = LightWordCardKeyEdge,
  activeWordCardBackground = Theme1GoldTint,
  activeWordCardBorder = GoldSecondary,
  activeWordCardKeyEdge = GoldSecondary,
  goldTint = Theme1GoldTint,
  heroWordHighlightBg = Color(0x33C29636),
  heroWordHighlightText = EmeraldPrimary,
  heroWordHighlightUnderline = GoldSecondary,
  translationBoxBackground = LightInnerBox,
  cardBorder = LightOutline,
  emeraldAccent = EmeraldPrimary,
  primaryGold = GoldSecondary,
  lightGold = GoldSecondary,
  badgeBackground = LightInnerBox,
  badgeBorder = GoldSecondary.copy(alpha = 0.45f),
  badgeText = EmeraldPrimary,
  sectionPillBackground = GoldSecondary.copy(alpha = 0.16f),
  sectionPillBorder = GoldSecondary.copy(alpha = 0.35f),
  sectionPillText = EmeraldPrimary,
  translationAccentStart = GoldSecondary,
  translationAccentEnd = GoldSecondary,
  fullAyahArabicText = LightArabicInk,
  wordArabicText = LightArabicInk,
  wordArabicActiveText = EmeraldPrimary,
  surahTitleText = LightOnSurface,
  surahArabicSubtitleText = EmeraldPrimary,
  wordEnglishText = LightOnSurfaceVariant,
  mutedText = LightOnSurfaceVariant,
  topBarActionIconTint = EmeraldPrimary,
  juzArabicNameText = EmeraldPrimary
)

// Theme 2 (New Light — Royal Sapphire & Pearl)
val Theme2SapphireNoorColors = NoorExtendedColors(
  appTheme = AppTheme.THEME_2_ROYAL_SAPPHIRE,
  isDark = false,
  pageRadialGlow = SapphireRadialGlow,
  topBarGradientStart = SapphireSurface,
  topBarGradientEnd = SapphireSurface,
  outerContainerStart = SapphireSurface,
  outerContainerEnd = SapphireSurface,
  innerCardBackground = SapphireBox,
  innerBoxHover = SapphireBoxHover,
  homeSubtleSurface = SapphireBox,
  fullAyahBoxBackground = SapphireBox,
  wordCardBackground = SapphireBox,
  wordCardKeyEdge = SapphireKeyEdge,
  activeWordCardBackground = SapphireGoldTint,
  activeWordCardBorder = SapphireGoldAccent,
  activeWordCardKeyEdge = SapphireGoldAccent,
  goldTint = SapphireGoldTint,
  heroWordHighlightBg = SapphireGoldTint,
  heroWordHighlightText = SapphireEmeraldDeep,
  heroWordHighlightUnderline = SapphireGoldAccent,
  translationBoxBackground = SapphireBox,
  cardBorder = SapphireBorderHairline,
  emeraldAccent = SapphireEmeraldDeep,
  primaryGold = SapphireGoldAccent,
  lightGold = SapphireGoldAccent,
  badgeBackground = SapphireBox,
  badgeBorder = SapphireGoldAccent.copy(alpha = 0.45f),
  badgeText = SapphireEmeraldDeep,
  sectionPillBackground = SapphireGoldTint,
  sectionPillBorder = SapphireGoldAccent.copy(alpha = 0.38f),
  sectionPillText = SapphireEmeraldDeep,
  translationAccentStart = SapphireGoldAccent,
  translationAccentEnd = SapphireGoldAccent,
  fullAyahArabicText = SapphireArabicInk,
  wordArabicText = SapphireArabicInk,
  wordArabicActiveText = SapphireEmeraldDeep,
  surahTitleText = SapphireTextPrimary,
  surahArabicSubtitleText = SapphireEmeraldDeep,
  wordEnglishText = SapphireTextSecondary,
  mutedText = SapphireTextSecondary,
  topBarActionIconTint = SapphireEmeraldDeep,
  juzArabicNameText = SapphireEmeraldDeep
)

// Theme 3 (New Light — Royal Parchment / Sepia Mushaf)
val Theme3ParchmentNoorColors = NoorExtendedColors(
  appTheme = AppTheme.THEME_3_ROYAL_PARCHMENT,
  isDark = false,
  pageRadialGlow = Color.Transparent,
  topBarGradientStart = ParchmentSurface,
  topBarGradientEnd = ParchmentSurface,
  outerContainerStart = ParchmentSurface,
  outerContainerEnd = ParchmentSurface,
  innerCardBackground = ParchmentBox,
  innerBoxHover = ParchmentBoxHover,
  homeSubtleSurface = ParchmentBox,
  fullAyahBoxBackground = ParchmentBox,
  wordCardBackground = ParchmentBox,
  wordCardKeyEdge = ParchmentKeyEdge,
  activeWordCardBackground = ParchmentGoldTint,
  activeWordCardBorder = ParchmentGoldAccent,
  activeWordCardKeyEdge = ParchmentGoldAccent,
  goldTint = ParchmentGoldTint,
  heroWordHighlightBg = ParchmentGoldTint,
  heroWordHighlightText = ParchmentEmeraldDeep,
  heroWordHighlightUnderline = ParchmentGoldAccent,
  translationBoxBackground = ParchmentBox,
  cardBorder = ParchmentBorderHairline,
  emeraldAccent = ParchmentEmeraldDeep,
  primaryGold = ParchmentGoldAccent,
  lightGold = ParchmentGoldAccent,
  badgeBackground = ParchmentBox,
  badgeBorder = ParchmentGoldAccent.copy(alpha = 0.45f),
  badgeText = ParchmentEmeraldDeep,
  sectionPillBackground = ParchmentGoldTint,
  sectionPillBorder = ParchmentGoldAccent.copy(alpha = 0.38f),
  sectionPillText = ParchmentEmeraldDeep,
  translationAccentStart = ParchmentGoldAccent,
  translationAccentEnd = ParchmentGoldAccent,
  fullAyahArabicText = ParchmentArabicInk,
  wordArabicText = ParchmentArabicInk,
  wordArabicActiveText = ParchmentEmeraldDeep,
  surahTitleText = ParchmentTextPrimary,
  surahArabicSubtitleText = ParchmentEmeraldDeep,
  wordEnglishText = ParchmentTextSecondary,
  mutedText = ParchmentTextSecondary,
  topBarActionIconTint = ParchmentEmeraldDeep,
  juzArabicNameText = ParchmentEmeraldDeep
)

// Theme 4 (Existing Dark — Midnight Slate)
val Theme4MidnightNoorColors = NoorExtendedColors(
  appTheme = AppTheme.THEME_4_MIDNIGHT_SLATE,
  isDark = true,
  pageRadialGlow = Color.Transparent,
  topBarGradientStart = DarkSurface,
  topBarGradientEnd = DarkSurfaceGradientEnd,
  outerContainerStart = DarkSurface,
  outerContainerEnd = DarkSurfaceGradientEnd,
  innerCardBackground = DarkInnerCard,
  innerBoxHover = DarkInnerBoxHover,
  homeSubtleSurface = HomeSubtleDark,
  fullAyahBoxBackground = DarkInnerCard,
  wordCardBackground = DarkInnerCard,
  wordCardKeyEdge = DarkWordCardKeyEdge,
  activeWordCardBackground = Theme4GoldTint,
  activeWordCardBorder = DarkGoldPrimary,
  activeWordCardKeyEdge = DarkGoldDeep,
  goldTint = Theme4GoldTint,
  heroWordHighlightBg = Color(0x38E2B64C),
  heroWordHighlightText = Color(0xFFF7DFA0),
  heroWordHighlightUnderline = DarkGoldPrimary,
  translationBoxBackground = DarkInnerCard,
  cardBorder = DarkOutline,
  emeraldAccent = DarkEmeraldAccent,
  primaryGold = DarkGoldPrimary,
  lightGold = DarkGoldLight,
  badgeBackground = DarkGoldBadgeBg,
  badgeBorder = DarkGoldBadgeBorder,
  badgeText = DarkGoldLight,
  sectionPillBackground = DarkGoldBadgeBg,
  sectionPillBorder = DarkGoldBadgeBorder,
  sectionPillText = DarkGoldLight,
  translationAccentStart = DarkGoldPrimary,
  translationAccentEnd = DarkGoldDeep,
  fullAyahArabicText = DarkArabicFullText,
  wordArabicText = DarkArabicWordText,
  wordArabicActiveText = DarkGoldPrimary,
  surahTitleText = DarkOnSurface,
  surahArabicSubtitleText = DarkOnSurfaceVariant,
  wordEnglishText = DarkOnSurfaceVariant,
  mutedText = DarkMutedText,
  topBarActionIconTint = DarkGoldPrimary,
  juzArabicNameText = DarkGoldLight
)

// Theme 5 (New Dark — Royal Oud & Espresso)
val Theme5OudNoorColors = NoorExtendedColors(
  appTheme = AppTheme.THEME_5_ROYAL_OUD,
  isDark = true,
  pageRadialGlow = OudRadialGlow,
  topBarGradientStart = OudSurface,
  topBarGradientEnd = OudSurfaceGradientEnd,
  outerContainerStart = OudSurface,
  outerContainerEnd = OudSurfaceGradientEnd,
  innerCardBackground = OudBox,
  innerBoxHover = OudBoxHover,
  homeSubtleSurface = OudBox,
  fullAyahBoxBackground = OudBox,
  wordCardBackground = OudBox,
  wordCardKeyEdge = OudKeyEdge,
  activeWordCardBackground = OudGoldTint,
  activeWordCardBorder = OudGoldAccent,
  activeWordCardKeyEdge = OudGoldDeep,
  goldTint = OudGoldTint,
  heroWordHighlightBg = OudGoldTint,
  heroWordHighlightText = OudGoldLight,
  heroWordHighlightUnderline = OudGoldAccent,
  translationBoxBackground = OudBox,
  cardBorder = OudBorderHairline,
  emeraldAccent = OudEmeraldDeep,
  primaryGold = OudGoldAccent,
  lightGold = OudGoldLight,
  badgeBackground = OudGoldTint,
  badgeBorder = OudGoldAccent.copy(alpha = 0.45f),
  badgeText = OudGoldLight,
  sectionPillBackground = OudGoldTint,
  sectionPillBorder = OudGoldAccent.copy(alpha = 0.45f),
  sectionPillText = OudGoldLight,
  translationAccentStart = OudGoldAccent,
  translationAccentEnd = OudGoldDeep,
  fullAyahArabicText = OudArabicInk,
  wordArabicText = OudArabicInk,
  wordArabicActiveText = OudEmeraldDeep,
  surahTitleText = OudTextPrimary,
  surahArabicSubtitleText = OudTextSecondary,
  wordEnglishText = OudTextSecondary,
  mutedText = OudTextSecondary,
  topBarActionIconTint = OudGoldAccent,
  juzArabicNameText = OudGoldLight
)

// Theme 6 (New Dark — Kaaba Kiswah OLED Black & 24K Gold)
val Theme6KiswahNoorColors = NoorExtendedColors(
  appTheme = AppTheme.THEME_6_KAABA_KISWAH,
  isDark = true,
  pageRadialGlow = Color.Transparent,
  topBarGradientStart = KiswahSurface,
  topBarGradientEnd = KiswahSurfaceGradientEnd,
  outerContainerStart = KiswahSurface,
  outerContainerEnd = KiswahSurfaceGradientEnd,
  innerCardBackground = KiswahBox,
  innerBoxHover = KiswahBoxHover,
  homeSubtleSurface = KiswahBox,
  fullAyahBoxBackground = KiswahBox,
  wordCardBackground = KiswahBox,
  wordCardKeyEdge = KiswahKeyEdge,
  activeWordCardBackground = KiswahGoldTint,
  activeWordCardBorder = KiswahGoldAccent,
  activeWordCardKeyEdge = KiswahGoldDeep,
  goldTint = KiswahGoldTint,
  heroWordHighlightBg = KiswahGoldTint,
  heroWordHighlightText = KiswahGoldLight,
  heroWordHighlightUnderline = KiswahGoldAccent,
  translationBoxBackground = KiswahBox,
  cardBorder = KiswahBorderHairline,
  emeraldAccent = KiswahEmeraldDeep,
  primaryGold = KiswahGoldAccent,
  lightGold = KiswahGoldLight,
  badgeBackground = KiswahGoldTint,
  badgeBorder = KiswahGoldAccent.copy(alpha = 0.48f),
  badgeText = KiswahGoldLight,
  sectionPillBackground = KiswahGoldTint,
  sectionPillBorder = KiswahGoldAccent.copy(alpha = 0.48f),
  sectionPillText = KiswahGoldLight,
  translationAccentStart = KiswahGoldAccent,
  translationAccentEnd = KiswahGoldDeep,
  fullAyahArabicText = KiswahArabicInk,
  wordArabicText = KiswahArabicInk,
  wordArabicActiveText = KiswahEmeraldDeep,
  surahTitleText = KiswahTextPrimary,
  surahArabicSubtitleText = KiswahTextSecondary,
  wordEnglishText = KiswahTextSecondary,
  mutedText = KiswahTextSecondary,
  topBarActionIconTint = KiswahGoldAccent,
  juzArabicNameText = KiswahGoldLight
)

val LightNoorColors = Theme1IvoryNoorColors
val DarkNoorColors = Theme4MidnightNoorColors

fun colorSchemeForTheme(appTheme: AppTheme): ColorScheme = when (appTheme) {
  AppTheme.THEME_1_IVORY_EMERALD -> Theme1LightColorScheme
  AppTheme.THEME_2_ROYAL_SAPPHIRE -> Theme2SapphireColorScheme
  AppTheme.THEME_3_ROYAL_PARCHMENT -> Theme3ParchmentColorScheme
  AppTheme.THEME_4_MIDNIGHT_SLATE -> Theme4MidnightColorScheme
  AppTheme.THEME_5_ROYAL_OUD -> Theme5OudColorScheme
  AppTheme.THEME_6_KAABA_KISWAH -> Theme6KiswahColorScheme
}

fun extendedColorsForTheme(appTheme: AppTheme): NoorExtendedColors = when (appTheme) {
  AppTheme.THEME_1_IVORY_EMERALD -> Theme1IvoryNoorColors
  AppTheme.THEME_2_ROYAL_SAPPHIRE -> Theme2SapphireNoorColors
  AppTheme.THEME_3_ROYAL_PARCHMENT -> Theme3ParchmentNoorColors
  AppTheme.THEME_4_MIDNIGHT_SLATE -> Theme4MidnightNoorColors
  AppTheme.THEME_5_ROYAL_OUD -> Theme5OudNoorColors
  AppTheme.THEME_6_KAABA_KISWAH -> Theme6KiswahNoorColors
}

val LocalNoorColors = staticCompositionLocalOf { LightNoorColors }

@Composable
fun NoorQuranTheme(
  appTheme: AppTheme? = null,
  themeMode: ThemeMode = ThemeMode.SYSTEM,
  content: @Composable () -> Unit
) {
  val resolvedTheme = appTheme ?: when (themeMode) {
    ThemeMode.LIGHT -> AppTheme.THEME_1_IVORY_EMERALD
    ThemeMode.DARK -> AppTheme.THEME_4_MIDNIGHT_SLATE
    ThemeMode.SYSTEM -> if (isSystemInDarkTheme()) {
      AppTheme.THEME_4_MIDNIGHT_SLATE
    } else {
      AppTheme.THEME_1_IVORY_EMERALD
    }
  }

  val context = LocalContext.current
  val urduFontFamily by UrduFontManager.urduFontFamily.collectAsStateWithLifecycle()
  LaunchedEffect(context) {
    UrduFontManager.ensureLoaded(context)
  }

  val colorScheme = colorSchemeForTheme(resolvedTheme)
  val extendedColors = extendedColorsForTheme(resolvedTheme)

  CompositionLocalProvider(
    LocalNoorColors provides extendedColors,
    LocalUrduFontFamily provides urduFontFamily
  ) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = AppTypography
    ) {
      androidx.compose.foundation.layout.Box(
        modifier = androidx.compose.ui.Modifier.drawWithContent {
          drawContent()
          if (extendedColors.pageRadialGlow.alpha > 0.005f) {
            drawRect(
              brush = Brush.radialGradient(
                colors = listOf(extendedColors.pageRadialGlow, Color.Transparent),
                center = androidx.compose.ui.geometry.Offset(size.width * 0.5f, -size.height * 0.10f),
                radius = (size.width * 0.95f).coerceAtLeast(1f)
              )
            )
          }
        }
      ) {
        content()
      }
    }
  }
}
