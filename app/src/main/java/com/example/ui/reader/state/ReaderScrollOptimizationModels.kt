package com.example.ui.reader.state

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.audio.AyahPlaybackLoopMode
import com.example.model.AppTheme
import com.example.ui.theme.NoorExtendedColors

/**
 * Lightweight Compose-immutable collection wrappers so list/set/map parameters
 * passed into reader composables are treated as strongly stable and skippable.
 */
@Immutable
data class ImmutableList<out T>(val items: List<T>) {
  val size: Int get() = items.size
  fun isEmpty(): Boolean = items.isEmpty()
  fun isNotEmpty(): Boolean = items.isNotEmpty()
  operator fun get(index: Int): T = items[index]
  fun getOrNull(index: Int): T? = items.getOrNull(index)
}

@Immutable
data class ImmutableSet<out T>(val items: Set<T>) {
  operator fun contains(element: @UnsafeVariance T): Boolean = items.contains(element)
}

@Immutable
data class ImmutableMap<K, out V>(val items: Map<K, V>) {
  operator fun get(key: K): V? = items[key]
}

/**
 * Scoped header audio state for a single Ayah card.
 * Excludes 50ms progress/position ticks so play/pause/repeat buttons NEVER recompose during playback ticks.
 */
@Immutable
data class AyahHeaderAudioState(
  val isAyahActive: Boolean,
  val isAyahBuffering: Boolean,
  val isAyahPaused: Boolean,
  val loopMode: AyahPlaybackLoopMode
) {
  companion object {
    val IDLE = AyahHeaderAudioState(
      isAyahActive = false,
      isAyahBuffering = false,
      isAyahPaused = false,
      loopMode = AyahPlaybackLoopMode.ONCE
    )
  }
}

/**
 * Scoped word-highlight audio state for a single Ayah card.
 * Only changes when the active spoken word index flips for THIS specific verse.
 */
@Immutable
data class AyahWordAudioHighlight(
  val activeWordPosition: Int?,
  val isWordAudioActive: Boolean,
  val isSpeakingMeaning: Boolean
) {
  companion object {
    val NONE = AyahWordAudioHighlight(
      activeWordPosition = null,
      isWordAudioActive = false,
      isSpeakingMeaning = false
    )
  }
}

// Top-level cached theme constants (zero per-item allocation)
private val CachedStyle4EGold = Color(0xFFB08538)
private val CachedStyle4EGoldInkLight = Color(0xFF7A5410)
private val CachedStyle4ECapsuleBgLight = Color(0xFFF4F2EC)
private val CachedHintIvoryColor = Color(0xFF6E7B8C).copy(alpha = 0.78f)
private val CachedHintNavyColor = Color(0xFF90A4BE).copy(alpha = 0.78f)
private val CachedHintDarkColor = Color(0xFF9EA5B0).copy(alpha = 0.78f)

private val CachedPillIvoryBrush = Brush.verticalGradient(listOf(Color(0xFFFDFBF7), Color(0xFFF5F1E8)))
private val CachedPillNavyBrush = Brush.verticalGradient(listOf(Color(0xFF1A263B), Color(0xFF141E30)))
private val CachedPillDarkBrush = Brush.verticalGradient(listOf(Color(0xFF262626), Color(0xFF1F1F1F)))
private val CachedCapsuleLightActiveBrush = Brush.verticalGradient(listOf(Color(0xFFFFFDF7), Color(0xFFFBF2DC)))

private val CachedPillIvoryLineStrong = Color(0xFFD5CEBF)
private val CachedPillNavyLineStrong = Color(0xFF0A111D)
private val CachedPillDarkLineStrong = Color(0xFF121212)

private val CachedPillPremBgIvory = Color(0xFFFAF2DF)
private val CachedPillPremBgNavy = Color(0x29D4AF5A)
private val CachedPillPremBgDark = Color(0x29E5A93C)

private val CachedIvoryWordBg = Color(0xFFF7F4EC)
private val CachedIvoryWordBorder = Color(0xFFE8E2D4)
private val CachedIvoryWordPlayingBg = Color(0xFFFAF2DF)
private val CachedIvoryGold = Color(0xFFB08538)

private val CachedNavyWordBg = Color(0xFF162134)
private val CachedNavyWordBorder = Color(0x70D4AF5A)
private val CachedNavyWordGlow = Color(0x1FD4AF5A)
private val CachedNavyWordPlayingBg = Color(0x29D4AF5A)
private val CachedNavyGold = Color(0xFFD4AF5A)

private val CachedDarkWordBg = Color(0xFF222222)
private val CachedDarkWordBorder = Color(0x6BE5A93C)
private val CachedDarkWordGlow = Color(0x1CE5A93C)
private val CachedDarkWordPlayingBg = Color(0x29E5A93C)
private val CachedDarkGold = Color(0xFFE5A93C)

val CachedIncludeFontPaddingPlatformStyle = PlatformTextStyle(includeFontPadding = true)
val CachedCompactPlatformTextStyle = PlatformTextStyle(includeFontPadding = false)
val CachedCompactLineHeightStyle = LineHeightStyle(
  alignment = LineHeightStyle.Alignment.Center,
  trim = LineHeightStyle.Trim.Both
)

/**
 * Screen-level cached visual tokens for [com.example.ui.reader.components.AyahCard] and
 * [com.example.ui.reader.components.WordByWordSection].
 *
 * Computed ONCE per `(pageScale, appTheme, isDark)` at the list level rather than inside
 * every `LazyColumn` item or every WordCard cell.
 */
@Immutable
data class ReaderCardStyles(
  val s: Float,
  val cardShape: RoundedCornerShape,
  val mushafShape: RoundedCornerShape,
  val wordCellRadius: Dp,
  val wordCellShape: RoundedCornerShape,
  val wordGridGap: Dp,
  val cardPaddingTop: Dp,
  val cardPaddingHorizontal: Dp,
  val cardPaddingBottom: Dp,
  val mushafIndoPakPaddingVertical: Dp,
  val mushafIndoPakPaddingHorizontal: Dp,
  val mushafUthmaniPaddingVertical: Dp,
  val mushafUthmaniPaddingHorizontal: Dp,
  val mushafBottomSpacing: Dp,
  val hintBottomSpacing: Dp,
  val wbwBottomSpacing: Dp,
  val footerTopMargin: Dp,
  val footerTopPadding: Dp,
  val mushafFontSize: Float,
  val wordArabicFontSize: Float,
  val wordEnglishFontSize: Float,
  val goldAccent: Color,
  val activeCardBorder: Color,
  val activeCardGlowShadow: Color,
  val hintColor: Color,
  val capsuleBg: Color,
  val capsuleDividerColor: Color,
  val capsuleActiveBgBrush: Brush,
  val heroWordActiveBg: Color,
  val indoPakActiveBg: Color,
  val pillTileBrush: Brush,
  val pillPremBg: Color,
  val pillLineStrong: Color,
  val pillPremInk: Color,
  val wordCellIdleBg: Color,
  val wordCellIdleBorder: Color,
  val wordCellIdleGlow: Color?,
  val wordCellPlayingBg: Color,
  val wordCellGold: Color,
  val wordSpeakerIdleTint: Color,
  val wordSpeakerActiveTint: Color,
  val wordMinWidth: Dp,
  val wordMaxWidth: Dp,
  val pauseMinWidth: Dp,
  val pauseMaxWidth: Dp,
  val wordPadVertical: Dp,
  val wordPadHorizontal: Dp,
  val wordInnerSpacer: Dp,
  val speakerPadTop: Dp,
  val speakerPadEnd: Dp,
  val speakerSize: Dp
)

@Composable
fun rememberReaderCardStyles(
  pageScale: Float,
  noorColors: NoorExtendedColors
): ReaderCardStyles {
  val s = pageScale.coerceIn(0.50f, 1.15f)
  return remember(s, noorColors.appTheme, noorColors.isDark, noorColors.primaryGold, noorColors.cardBorder) {
    val wordRadius = (5f + 4f * s).dp
    val goldAccent = if (noorColors.isDark) noorColors.primaryGold else CachedStyle4EGold
    val isMidnight = noorColors.appTheme == AppTheme.THEME_4_MIDNIGHT_SLATE

    val wordIdleBg = when {
      !noorColors.isDark -> CachedIvoryWordBg
      isMidnight -> CachedNavyWordBg
      else -> CachedDarkWordBg
    }
    val wordIdleBorder = when {
      !noorColors.isDark -> CachedIvoryWordBorder
      isMidnight -> CachedNavyWordBorder
      else -> CachedDarkWordBorder
    }
    val wordIdleGlow = when {
      !noorColors.isDark -> null
      isMidnight -> CachedNavyWordGlow
      else -> CachedDarkWordGlow
    }
    val wordPlayingBg = when {
      !noorColors.isDark -> CachedIvoryWordPlayingBg
      isMidnight -> CachedNavyWordPlayingBg
      else -> CachedDarkWordPlayingBg
    }
    val wordGold = when {
      !noorColors.isDark -> CachedIvoryGold
      isMidnight -> CachedNavyGold
      else -> CachedDarkGold
    }

    ReaderCardStyles(
      s = s,
      cardShape = RoundedCornerShape((9f + 3f * s).dp),
      mushafShape = RoundedCornerShape((7f + 3f * s).dp),
      wordCellRadius = wordRadius,
      wordCellShape = RoundedCornerShape(wordRadius),
      wordGridGap = (4f + 4.5f * s).dp,
      cardPaddingTop = (8f + 6f * s).dp,
      cardPaddingHorizontal = (10f + 4f * s).dp,
      cardPaddingBottom = (9f + 5f * s).dp,
      mushafIndoPakPaddingVertical = (9f + 10f * s).dp,
      mushafIndoPakPaddingHorizontal = (12f + 5f * s).dp,
      mushafUthmaniPaddingVertical = (7f + 10f * s).dp,
      mushafUthmaniPaddingHorizontal = (8f + 5f * s).dp,
      mushafBottomSpacing = (5f + 4f * s).dp,
      hintBottomSpacing = (5f + 4f * s).dp,
      wbwBottomSpacing = (8f + 6f * s).dp,
      footerTopMargin = (7f + 4f * s).dp,
      footerTopPadding = (6f + 4f * s).dp,
      mushafFontSize = 25f * s,
      wordArabicFontSize = 19f * s,
      wordEnglishFontSize = 10f * s,
      goldAccent = goldAccent,
      activeCardBorder = if (noorColors.isDark) {
        noorColors.primaryGold.copy(alpha = 0.62f)
      } else {
        CachedStyle4EGold.copy(alpha = 0.58f)
      },
      activeCardGlowShadow = goldAccent.copy(alpha = 0.35f),
      hintColor = when {
        !noorColors.isDark -> CachedHintIvoryColor
        isMidnight -> CachedHintNavyColor
        else -> CachedHintDarkColor
      },
      capsuleBg = if (noorColors.isDark) noorColors.homeSubtleSurface else CachedStyle4ECapsuleBgLight,
      capsuleDividerColor = noorColors.cardBorder.copy(alpha = 0.85f),
      capsuleActiveBgBrush = if (noorColors.isDark) {
        Brush.verticalGradient(
          listOf(
            noorColors.primaryGold.copy(alpha = 0.28f),
            noorColors.primaryGold.copy(alpha = 0.14f)
          )
        )
      } else {
        CachedCapsuleLightActiveBrush
      },
      heroWordActiveBg = if (noorColors.isDark) {
        noorColors.primaryGold.copy(alpha = 0.16f)
      } else {
        CachedStyle4EGold.copy(alpha = 0.12f)
      },
      indoPakActiveBg = if (noorColors.isDark) {
        noorColors.primaryGold.copy(alpha = 0.18f)
      } else {
        CachedStyle4EGold.copy(alpha = 0.14f)
      },
      pillTileBrush = when {
        !noorColors.isDark -> CachedPillIvoryBrush
        isMidnight -> CachedPillNavyBrush
        else -> CachedPillDarkBrush
      },
      pillPremBg = when {
        !noorColors.isDark -> CachedPillPremBgIvory
        isMidnight -> CachedPillPremBgNavy
        else -> CachedPillPremBgDark
      },
      pillLineStrong = when {
        !noorColors.isDark -> CachedPillIvoryLineStrong
        isMidnight -> CachedPillNavyLineStrong
        else -> CachedPillDarkLineStrong
      },
      pillPremInk = if (noorColors.isDark) noorColors.lightGold else CachedStyle4EGoldInkLight,
      wordCellIdleBg = wordIdleBg,
      wordCellIdleBorder = wordIdleBorder,
      wordCellIdleGlow = wordIdleGlow,
      wordCellPlayingBg = wordPlayingBg,
      wordCellGold = wordGold,
      wordSpeakerIdleTint = wordGold.copy(alpha = 0.36f),
      wordSpeakerActiveTint = wordGold.copy(alpha = 0.90f),
      wordMinWidth = (36f + 42f * s).dp,
      wordMaxWidth = (96f + 72f * s).dp,
      pauseMinWidth = (32f + 32f * s).dp,
      pauseMaxWidth = (64f + 44f * s).dp,
      wordPadVertical = (3f + 5.5f * s).dp,
      wordPadHorizontal = (4.5f + 6f * s).dp,
      wordInnerSpacer = (1f + 1.5f * s).dp,
      speakerPadTop = (2f + 1.8f * s).dp,
      speakerPadEnd = (2.5f + 2f * s).dp,
      speakerSize = (5.5f + 2.5f * s).dp
    )
  }
}
