package com.example.ui.reader.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.QuranAudioUrls
import com.example.ui.reader.ReaderTextLanguage
import com.example.ui.theme.CrescentThemeCyclePillButton
import com.example.ui.theme.LocalNoorColors
import com.example.ui.theme.LocalUrduFontFamily
import com.example.ui.theme.NotoNaskhArabicFontFamily
import com.example.ui.theme.UrduFontManager
import com.example.ui.theme.UrduPlatformTextStyle
import java.util.Locale
import kotlin.math.abs

private val BackBtnShape = RoundedCornerShape(7.dp)
private val TopPillShape = RoundedCornerShape(6.dp)
private val CapsuleCtrlShape = RoundedCornerShape(4.dp)
private val SatinTileShape = RoundedCornerShape(7.dp)
private val MiniToastShape = RoundedCornerShape(999.dp)

private val Style4EGold = Color(0xFFB6862C)
private val LightSatinStart = Color(0xFFFAF9F6)
private val LightSatinEnd = Color(0xFFF2EFE8)
private val LightSatinOpenStart = Color(0xFFFFFDF8)
private val LightSatinOpenEnd = Color(0xFFFAF1DD)
private val LightSatinBevel = Color(0xFFDCD5C6)
private val LightSpeedStart = Color(0xFFFCF7EB)
private val LightSpeedEnd = Color(0xFFF5E8CA)
private val HeaderBoxFixedHeight = 46.dp
private val HeaderCompactPlatformTextStyle = PlatformTextStyle(includeFontPadding = false)
private val HeaderCompactLineHeightStyle = LineHeightStyle(
  alignment = LineHeightStyle.Alignment.Center,
  trim = LineHeightStyle.Trim.Both
)

/**
 * Exact Style 4E Ultra-Slim Satin Tiles Sticky Header:
 * - Row 1 (`r1`): min-height `35.dp`, padding `5.dp / 10.dp / 4.dp`, gap `6.dp`
 *   * Left (`r1-l`, gap `4.dp`): `26.dp` back (`7.dp` radius, `16.dp` arrow), `14.5.sp` Roboto Medium Surah name,
 *     `10.5.sp` muted Ayah count (`4.dp` start margin; hidden when Auto-Scroll expands)
 *   * Right (`r1-r`, gap `4.dp`): `24.dp` `Aa` zoom trigger, `24.dp` `Auto-Scroll` trigger/inline capsule,
 *     `24.dp` 6-Theme Crescent Moon & Star switcher (hides label when Auto-Scroll expands)
 * - Row 2 (`s4e-row`): 3 balanced Style 4E satin boxes (`minHeight = 44.dp`):
 *   * Box 1 (`Tafseer`), Box 2 (`Translation`), Box 3 (Unified `Qari | Speed` split by thin vertical divider)
 */
@Composable
fun Style4EReaderStickyHeader(
  title: String,
  ayahCountText: String,
  pageScale: Float,
  isZoomOpen: Boolean,
  isAutoScrollExpanded: Boolean,
  isAutoScrollPlaying: Boolean,
  autoScrollSpeed: Int,
  tafseerValue: String,
  tafseerLanguage: ReaderTextLanguage,
  isTafseerMenuOpen: Boolean,
  translationValue: String,
  translationLanguage: ReaderTextLanguage,
  isTranslationMenuOpen: Boolean,
  qariValue: String,
  isQariMenuOpen: Boolean,
  playbackSpeed: Float,
  onNavigateBack: () -> Unit,
  onOpenZoomPopover: () -> Unit,
  onExpandAutoScroll: () -> Unit,
  onToggleAutoScrollPlay: () -> Unit,
  onDecreaseAutoScrollSpeed: () -> Unit,
  onIncreaseAutoScrollSpeed: () -> Unit,
  onCloseAutoScroll: () -> Unit,
  onToggleTheme: () -> Unit,
  onOpenTafseerMenu: () -> Unit,
  onOpenTranslationMenu: () -> Unit,
  onOpenQariSelector: () -> Unit,
  onCyclePlaybackSpeed: () -> Unit,
  modifier: Modifier = Modifier
) {
  val noorColors = LocalNoorColors.current
  val goldColor = if (noorColors.isDark) noorColors.primaryGold else Style4EGold

  Surface(
    color = MaterialTheme.colorScheme.surface,
    shadowElevation = 2.dp,
    modifier = modifier
      .fillMaxWidth()
      .testTag("reader_constant_sticky_header")
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .statusBarsPadding()
    ) {
      // HEADER ROW 1 (`r1` — Ultra-Slim Top Bar)
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .heightIn(min = 35.dp)
          .padding(top = 5.dp, start = 10.dp, end = 10.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
      ) {
        // Left (`r1-l`, gap 4.dp)
        Row(
          modifier = Modifier.weight(1f),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
          // Back button (`bk`): 26.dp x 26.dp, radius 7.dp, 16.dp arrow
          Box(
            modifier = Modifier
              .size(26.dp)
              .clip(BackBtnShape)
              .background(noorColors.homeSubtleSurface)
              .border(1.dp, noorColors.cardBorder, BackBtnShape)
              .clickable(onClick = onNavigateBack)
              .testTag("reader_back_button"),
            contentAlignment = Alignment.Center
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowBack,
              contentDescription = "Back",
              tint = MaterialTheme.colorScheme.onSurface,
              modifier = Modifier.size(16.dp)
            )
          }

          // Surah Name (`s-name`): Roboto Medium (500), 14.5.sp, single-line ellipsis
          Text(
            text = title,
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Medium,
            fontSize = 14.5.sp,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false)
          )

          // Ayah Count (`s-meta`): Roboto 10.5.sp muted, 4.dp start margin (hidden when Auto-Scroll is active)
          if (!isAutoScrollExpanded) {
            Text(
              text = ayahCountText,
              fontFamily = FontFamily.SansSerif,
              fontWeight = FontWeight.Normal,
              fontSize = 10.5.sp,
              color = noorColors.mutedText,
              maxLines = 1,
              softWrap = false,
              modifier = Modifier
                .padding(start = 4.dp)
                .testTag("reader_ayah_count_label")
            )
          }
        }

        // Right (`r1-r`, gap 4.dp)
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
          // `Aa` Zoom button (`tp`): height 24.dp, hPad 6.dp, radius 6.dp, 11.sp Medium
          val isZoomHighlighted = isZoomOpen || abs(pageScale - 1.0f) > 0.01f
          Box(
            modifier = Modifier
              .height(24.dp)
              .clip(TopPillShape)
              .background(
                if (isZoomHighlighted) {
                  goldColor.copy(alpha = if (noorColors.isDark) 0.16f else 0.11f)
                } else {
                  noorColors.homeSubtleSurface
                }
              )
              .border(
                width = 1.dp,
                color = if (isZoomHighlighted) goldColor else noorColors.cardBorder,
                shape = TopPillShape
              )
              .clickable(onClick = onOpenZoomPopover)
              .padding(horizontal = 6.dp)
              .testTag("reader_zoom_button"),
            contentAlignment = Alignment.Center
          ) {
            Text(
              text = "Aa",
              fontFamily = FontFamily.SansSerif,
              fontSize = 11.sp,
              fontWeight = FontWeight.Medium,
              color = if (isZoomHighlighted) goldColor else MaterialTheme.colorScheme.onSurface,
              maxLines = 1
            )
          }

          // `Auto-Scroll` trigger (`tp`) / compact inline capsule (`as-cap`)
          Style4EAutoScrollControl(
            isExpanded = isAutoScrollExpanded,
            isPlaying = isAutoScrollPlaying,
            speed = autoScrollSpeed,
            onExpand = onExpandAutoScroll,
            onTogglePlay = onToggleAutoScrollPlay,
            onDecreaseSpeed = onDecreaseAutoScrollSpeed,
            onIncreaseSpeed = onIncreaseAutoScrollSpeed,
            onClose = onCloseAutoScroll
          )

          // Existing 6-Theme Crescent Moon & Star Switcher at 24.dp height (hides label when Auto-Scroll active)
          CrescentThemeCyclePillButton(
            appTheme = noorColors.appTheme,
            onClick = onToggleTheme,
            ultraSlim = true,
            hideLabel = isAutoScrollExpanded,
            modifier = Modifier.testTag("reader_theme_toggle_pill")
          )
        }
      }

      // HEADER ROW 2 (`s4e-row` — 3 LOCKED 46.dp STYLE 4E SATIN BOXES)
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(top = 2.dp, start = 10.dp, end = 10.dp, bottom = 7.dp),
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        // Box 1 (`Tafseer` — weight 0.92f, fixed 46.dp height)
        Style4ESatinTile(
          label = "Tafseer",
          value = tafseerValue,
          icon = Icons.AutoMirrored.Filled.MenuBook,
          valueLanguage = tafseerLanguage,
          isOpen = isTafseerMenuOpen,
          onClick = onOpenTafseerMenu,
          modifier = Modifier
            .weight(0.92f)
            .height(HeaderBoxFixedHeight)
            .testTag("reader_tafseer_pill")
        )

        // Box 2 (`Translation` — weight 1.02f, fixed 46.dp height)
        Style4ESatinTile(
          label = "Translation",
          value = translationValue,
          icon = Icons.Default.Language,
          valueLanguage = translationLanguage,
          isOpen = isTranslationMenuOpen,
          onClick = onOpenTranslationMenu,
          modifier = Modifier
            .weight(1.02f)
            .height(HeaderBoxFixedHeight)
            .testTag("reader_translation_pill")
        )

        // Box 3 (Unified `Qari | Spd` satin box — weight 1.32f, fixed 46.dp height)
        Style4EUnifiedQariSpeedBox(
          qariValue = qariValue,
          isQariOpen = isQariMenuOpen,
          speedLabel = QuranAudioUrls.formatSpeed(playbackSpeed),
          onOpenQari = onOpenQariSelector,
          onCycleSpeed = onCyclePlaybackSpeed,
          modifier = Modifier
            .weight(1.32f)
            .height(HeaderBoxFixedHeight)
        )
      }

      // `1.dp` bottom border (`--line`)
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(1.dp)
          .background(noorColors.cardBorder)
      )
    }
  }
}

/**
 * Exact `as-cap` / `tp` Auto-Scroll control:
 * - Collapsed: `24.dp` height, `6.dp` hPad, `6.dp` radius, `11.sp` Medium
 * - Expanded (`as-cap`): `24.dp` height, `3.dp` padding, `6.dp` radius, `1.dp` `#B6862C` gold border,
 *   `18.dp` Play/Pause (`4.dp` radius), `17.dp` `−`/`+`, `10.5.sp` speed (`1x–5x`), `17.dp` `✕`
 */
@Composable
private fun Style4EAutoScrollControl(
  isExpanded: Boolean,
  isPlaying: Boolean,
  speed: Int,
  onExpand: () -> Unit,
  onTogglePlay: () -> Unit,
  onDecreaseSpeed: () -> Unit,
  onIncreaseSpeed: () -> Unit,
  onClose: () -> Unit
) {
  val noorColors = LocalNoorColors.current
  val goldBorder = if (noorColors.isDark) noorColors.primaryGold else Style4EGold
  val playBg = if (noorColors.isDark) noorColors.primaryGold else noorColors.emeraldAccent

  Box(
    modifier = Modifier
      .animateContentSize(animationSpec = tween(180))
      .height(24.dp)
      .clip(TopPillShape)
      .background(
        if (isExpanded) {
          if (noorColors.isDark) noorColors.primaryGold.copy(alpha = 0.14f) else LightSatinOpenStart
        } else {
          noorColors.homeSubtleSurface
        }
      )
      .border(
        width = 1.dp,
        color = if (isExpanded) goldBorder else noorColors.cardBorder,
        shape = TopPillShape
      ),
    contentAlignment = Alignment.Center
  ) {
    if (!isExpanded) {
      Box(
        modifier = Modifier
          .height(24.dp)
          .clickable(onClick = onExpand)
          .padding(horizontal = 6.dp)
          .testTag("auto_scroll_expand_pill"),
        contentAlignment = Alignment.Center
      ) {
        Text(
          text = "Auto-Scroll",
          fontFamily = FontFamily.SansSerif,
          fontWeight = FontWeight.Medium,
          fontSize = 11.sp,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 1
        )
      }
    } else {
      Row(
        modifier = Modifier
          .height(24.dp)
          .padding(horizontal = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.5.dp)
      ) {
        // `18.dp` Play/Pause button (`4.dp` radius)
        Box(
          modifier = Modifier
            .size(18.dp)
            .clip(CapsuleCtrlShape)
            .background(playBg)
            .clickable(onClick = onTogglePlay)
            .testTag("auto_scroll_play_pause_button"),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
            contentDescription = if (isPlaying) "Pause Auto-Scroll" else "Resume Auto-Scroll",
            tint = if (noorColors.isDark) MaterialTheme.colorScheme.background else Color.White,
            modifier = Modifier.size(12.dp)
          )
        }

        // `17.dp` `−` button
        val canDecrease = speed > 1
        Box(
          modifier = Modifier
            .size(17.dp)
            .clip(CapsuleCtrlShape)
            .background(MaterialTheme.colorScheme.surface)
            .border(0.75.dp, noorColors.cardBorder, CapsuleCtrlShape)
            .clickable(enabled = canDecrease, onClick = onDecreaseSpeed)
            .testTag("auto_scroll_speed_minus"),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            imageVector = Icons.Default.Remove,
            contentDescription = "Decrease Auto-Scroll Speed",
            tint = if (canDecrease) MaterialTheme.colorScheme.onSurface else noorColors.mutedText.copy(alpha = 0.35f),
            modifier = Modifier.size(11.dp)
          )
        }

        // `10.5.sp` speed readout (`1x`–`5x`)
        Text(
          text = String.format(Locale.US, "%dx", speed),
          fontFamily = FontFamily.SansSerif,
          fontWeight = FontWeight.SemiBold,
          fontSize = 10.5.sp,
          color = MaterialTheme.colorScheme.onSurface,
          modifier = Modifier
            .padding(horizontal = 1.dp)
            .testTag("auto_scroll_speed_label")
        )

        // `17.dp` `+` button
        val canIncrease = speed < 5
        Box(
          modifier = Modifier
            .size(17.dp)
            .clip(CapsuleCtrlShape)
            .background(MaterialTheme.colorScheme.surface)
            .border(0.75.dp, noorColors.cardBorder, CapsuleCtrlShape)
            .clickable(enabled = canIncrease, onClick = onIncreaseSpeed)
            .testTag("auto_scroll_speed_plus"),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            imageVector = Icons.Default.Add,
            contentDescription = "Increase Auto-Scroll Speed",
            tint = if (canIncrease) MaterialTheme.colorScheme.onSurface else noorColors.mutedText.copy(alpha = 0.35f),
            modifier = Modifier.size(11.dp)
          )
        }

        // `17.dp` close (`✕`) button
        Box(
          modifier = Modifier
            .size(17.dp)
            .clip(CapsuleCtrlShape)
            .background(MaterialTheme.colorScheme.surface)
            .border(0.75.dp, noorColors.cardBorder, CapsuleCtrlShape)
            .clickable(onClick = onClose)
            .testTag("auto_scroll_close_button"),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            imageVector = Icons.Default.Close,
            contentDescription = "Stop & Close Auto-Scroll",
            tint = noorColors.mutedText,
            modifier = Modifier.size(11.dp)
          )
        }
      }
    }
  }
}

/**
 * Locked `46.dp` Style 4E Satin Tile (`Tafseer`, `Translation`):
 * - Fixed `46.dp` height, `Arrangement.SpaceBetween`, `padding(top = 5.dp, bottom = 5.dp, start = 8.dp, end = 7.dp)`
 *   so all top micro-labels align on the exact same horizontal line regardless of selected language.
 * - Compact header-only typography:
 *   * Urdu: `Noto Nastaliq Urdu` auto-fit `9.5.sp -> 8.5.sp`, `includeFontPadding = false`,
 *     `LineHeightStyle(Center, Trim.Both)`, `lineHeight = 14.sp`, inside unbounded `wrapContentHeight`
 *     with `5.dp` end padding before the `▸` arrow.
 *   * Arabic: `Noto Naskh Arabic` `10.5.sp`, `includeFontPadding = false`, `lineHeight = 14.sp`.
 *   * English: crisp `11.sp` Roboto, `lineHeight = 14.sp`.
 */
@Composable
private fun Style4ESatinTile(
  label: String,
  value: String,
  icon: ImageVector,
  valueLanguage: ReaderTextLanguage,
  isOpen: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  val noorColors = LocalNoorColors.current
  val goldColor = if (noorColors.isDark) noorColors.primaryGold else Style4EGold

  val bgBrush = when {
    noorColors.isDark && isOpen -> Brush.verticalGradient(
      listOf(
        noorColors.primaryGold.copy(alpha = 0.22f),
        noorColors.primaryGold.copy(alpha = 0.09f)
      )
    )
    noorColors.isDark -> Brush.verticalGradient(
      listOf(
        noorColors.homeSubtleSurface,
        MaterialTheme.colorScheme.surface
      )
    )
    isOpen -> Brush.verticalGradient(listOf(LightSatinOpenStart, LightSatinOpenEnd))
    else -> Brush.verticalGradient(listOf(LightSatinStart, LightSatinEnd))
  }

  val borderColor = if (isOpen) goldColor else noorColors.cardBorder
  val bottomBevelColor = when {
    isOpen -> goldColor
    noorColors.isDark -> Color(0xFF060A0F).copy(alpha = 0.85f)
    else -> LightSatinBevel
  }

  val urduFontFamily = LocalUrduFontFamily.current
  val isUrdu = valueLanguage == ReaderTextLanguage.URDU || UrduFontManager.containsUrduCharacters(value)
  val isArabic = !isUrdu && valueLanguage == ReaderTextLanguage.ARABIC
  val effectiveRtl = isUrdu || isArabic

  var urduAutoFitSizeSp by remember(value) { mutableFloatStateOf(9.5f) }

  val valueFontFamily = when {
    isUrdu -> urduFontFamily
    isArabic -> NotoNaskhArabicFontFamily
    else -> FontFamily.SansSerif
  }
  val valueFontSizeSp = when {
    isUrdu -> urduAutoFitSizeSp
    isArabic -> 10.5f
    else -> 11f
  }
  val valueTextStyle = if (isUrdu || isArabic) {
    LocalTextStyle.current.copy(
      platformStyle = HeaderCompactPlatformTextStyle,
      lineHeightStyle = HeaderCompactLineHeightStyle
    )
  } else {
    LocalTextStyle.current
  }

  Column(
    modifier = modifier
      .clip(SatinTileShape)
      .background(bgBrush)
      .drawWithContent {
        drawContent()
        val bevelH = 1.5.dp.toPx()
        drawRect(
          color = bottomBevelColor,
          topLeft = Offset(0f, size.height - bevelH),
          size = Size(size.width, bevelH)
        )
      }
      .border(1.dp, borderColor, SatinTileShape)
      .clickable(onClick = onClick)
      .padding(top = 5.dp, bottom = 5.dp, start = 8.dp, end = 7.dp),
    verticalArrangement = Arrangement.SpaceBetween
  ) {
    // Top micro-label aligned on the exact same top horizontal line across all 3 boxes
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = goldColor,
        modifier = Modifier.size(8.5.dp)
      )
      Text(
        text = label,
        fontFamily = FontFamily.SansSerif,
        fontSize = 7.5.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = 0.2.sp,
        lineHeight = 9.sp,
        color = noorColors.mutedText,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
      )
    }

    // Bottom value row: fixed compact slot; Urdu uses unbounded wrapContentHeight + 5.dp end padding
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .height(16.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      Box(
        modifier = Modifier
          .weight(1f)
          .then(if (isUrdu) Modifier.wrapContentHeight(unbounded = true) else Modifier)
          .padding(end = if (isUrdu) 5.dp else 3.dp),
        contentAlignment = Alignment.CenterStart
      ) {
        CompositionLocalProvider(
          LocalLayoutDirection provides if (effectiveRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
        ) {
          Text(
            text = value,
            fontFamily = valueFontFamily,
            fontSize = valueFontSizeSp.sp,
            lineHeight = 14.sp,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = if (effectiveRtl) TextAlign.Right else TextAlign.Left,
            style = valueTextStyle,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
            onTextLayout = { result ->
              if (isUrdu && result.hasVisualOverflow && urduAutoFitSizeSp > 8.5f) {
                urduAutoFitSizeSp = (urduAutoFitSizeSp - 0.5f).coerceAtLeast(8.5f)
              }
            },
            modifier = Modifier.fillMaxWidth()
          )
        }
      }

      RightTriangleArrow(
        color = if (isOpen) goldColor else noorColors.mutedText,
        modifier = Modifier.size(5.5.dp)
      )
    }
  }
}

/**
 * Locked `46.dp` Unified Style 4E `Qari | Spd` Satin Box (weight `1.32f`):
 * - Exact same `46.dp` height, `Arrangement.SpaceBetween`, and `top = 5.dp, bottom = 5.dp` padding so
 *   `Qari` and `Spd` micro-labels align seamlessly on the exact same top horizontal line as `Tafseer` and `Translation`.
 */
@Composable
private fun Style4EUnifiedQariSpeedBox(
  qariValue: String,
  isQariOpen: Boolean,
  speedLabel: String,
  onOpenQari: () -> Unit,
  onCycleSpeed: () -> Unit,
  modifier: Modifier = Modifier
) {
  val noorColors = LocalNoorColors.current
  val goldColor = if (noorColors.isDark) noorColors.primaryGold else Style4EGold
  val valueAccent = if (noorColors.isDark) noorColors.lightGold else noorColors.emeraldAccent

  val bgBrush = when {
    noorColors.isDark && isQariOpen -> Brush.verticalGradient(
      listOf(
        noorColors.primaryGold.copy(alpha = 0.22f),
        noorColors.primaryGold.copy(alpha = 0.09f)
      )
    )
    noorColors.isDark -> Brush.verticalGradient(
      listOf(
        noorColors.homeSubtleSurface,
        MaterialTheme.colorScheme.surface
      )
    )
    isQariOpen -> Brush.verticalGradient(listOf(LightSatinOpenStart, LightSatinOpenEnd))
    else -> Brush.verticalGradient(listOf(LightSatinStart, LightSatinEnd))
  }

  val speedTintBrush = if (noorColors.isDark) {
    Brush.verticalGradient(
      listOf(
        noorColors.primaryGold.copy(alpha = 0.16f),
        noorColors.primaryGold.copy(alpha = 0.07f)
      )
    )
  } else {
    Brush.verticalGradient(listOf(LightSpeedStart, LightSpeedEnd))
  }

  val borderColor = if (isQariOpen) goldColor else noorColors.cardBorder
  val bottomBevelColor = when {
    isQariOpen -> goldColor
    noorColors.isDark -> Color(0xFF060A0F).copy(alpha = 0.85f)
    else -> LightSatinBevel
  }
  val dividerColor = if (isQariOpen) {
    goldColor.copy(alpha = 0.45f)
  } else {
    goldColor.copy(alpha = if (noorColors.isDark) 0.28f else 0.30f)
  }

  Row(
    modifier = modifier
      .clip(SatinTileShape)
      .background(bgBrush)
      .drawWithContent {
        drawContent()
        val bevelH = 1.5.dp.toPx()
        drawRect(
          color = bottomBevelColor,
          topLeft = Offset(0f, size.height - bevelH),
          size = Size(size.width, bevelH)
        )
      }
      .border(1.dp, borderColor, SatinTileShape),
    verticalAlignment = Alignment.CenterVertically
  ) {
    // Left side: Qari selector aligned to exact top/bottom 5.dp baseline
    Column(
      modifier = Modifier
        .weight(1f)
        .fillMaxHeight()
        .clickable(onClick = onOpenQari)
        .padding(top = 5.dp, bottom = 5.dp, start = 8.dp, end = 7.dp)
        .testTag("qari_selector_pill"),
      verticalArrangement = Arrangement.SpaceBetween
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp)
      ) {
        Icon(
          imageVector = Icons.Default.Mic,
          contentDescription = null,
          tint = goldColor,
          modifier = Modifier.size(8.5.dp)
        )
        Text(
          text = "Qari",
          fontFamily = FontFamily.SansSerif,
          fontSize = 7.5.sp,
          fontWeight = FontWeight.Medium,
          letterSpacing = 0.2.sp,
          lineHeight = 9.sp,
          color = noorColors.mutedText,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )
      }

      Row(
        modifier = Modifier
          .fillMaxWidth()
          .height(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp)
      ) {
        Text(
          text = qariValue,
          fontFamily = FontFamily.SansSerif,
          fontSize = 11.sp,
          lineHeight = 14.sp,
          fontWeight = FontWeight.Medium,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.weight(1f)
        )
        RightTriangleArrow(
          color = if (isQariOpen) goldColor else noorColors.mutedText,
          modifier = Modifier.size(5.5.dp)
        )
      }
    }

    // `1.dp` vertical divider (`5.dp` top/bottom margin)
    Box(
      modifier = Modifier
        .width(1.dp)
        .fillMaxHeight()
        .padding(vertical = 5.dp)
        .background(dividerColor)
    )

    // Right side: compact `39.dp` fixed-width `Spd` / `1.0x` tap area aligned to exact top/bottom 5.dp baseline
    Column(
      modifier = Modifier
        .width(39.dp)
        .fillMaxHeight()
        .background(speedTintBrush)
        .clickable(onClick = onCycleSpeed)
        .padding(top = 5.dp, bottom = 5.dp, start = 2.dp, end = 2.dp)
        .testTag("dock_speed_pill"),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.SpaceBetween
    ) {
      Text(
        text = "Spd",
        fontFamily = FontFamily.SansSerif,
        fontSize = 7.5.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = 0.2.sp,
        lineHeight = 9.sp,
        color = goldColor,
        maxLines = 1,
        softWrap = false
      )
      Box(
        modifier = Modifier.height(16.dp),
        contentAlignment = Alignment.Center
      ) {
        Text(
          text = speedLabel,
          fontFamily = FontFamily.SansSerif,
          fontSize = 10.5.sp,
          lineHeight = 14.sp,
          fontWeight = FontWeight.SemiBold,
          color = valueAccent,
          maxLines = 1,
          softWrap = false,
          textAlign = TextAlign.Center
        )
      }
    }
  }
}

@Composable
private fun RightTriangleArrow(
  color: Color,
  modifier: Modifier = Modifier
) {
  Canvas(modifier = modifier) {
    val path = Path().apply {
      moveTo(size.width * 0.22f, size.height * 0.12f)
      lineTo(size.width * 0.86f, size.height * 0.50f)
      lineTo(size.width * 0.22f, size.height * 0.88f)
      close()
    }
    drawPath(path = path, color = color)
  }
}

/**
 * Floating Bottom Pill Toast (`mini-toast`):
 * - `bottom = 18.dp + safe inset`, `6.dp x 13.dp` padding, `999.dp` radius
 * - Accent fill with `1.dp` gold border, `11.sp` Medium text
 * - Automatically renders Urdu toasts in `Noto Nastaliq Urdu` (`LocalUrduFontFamily`), RTL,
 *   and `2.25x` line-height with `includeFontPadding = true` so Urdu curves and dots/nuqtay never clip.
 */
@Composable
fun Style4EMiniToast(
  message: String?,
  language: ReaderTextLanguage = ReaderTextLanguage.ENGLISH,
  modifier: Modifier = Modifier
) {
  val noorColors = LocalNoorColors.current
  val urduFontFamily = LocalUrduFontFamily.current
  val goldColor = if (noorColors.isDark) noorColors.primaryGold else Style4EGold
  val fillColor = if (noorColors.isDark) {
    noorColors.homeSubtleSurface
  } else {
    noorColors.emeraldAccent
  }
  val textColor = if (noorColors.isDark) {
    MaterialTheme.colorScheme.onSurface
  } else {
    Color.White
  }

  val textValue = message.orEmpty()
  val effectiveLanguage = when {
    language == ReaderTextLanguage.URDU -> ReaderTextLanguage.URDU
    language == ReaderTextLanguage.ENGLISH && UrduFontManager.containsUrduCharacters(textValue) ->
      ReaderTextLanguage.URDU
    else -> language
  }
  val isUrdu = effectiveLanguage == ReaderTextLanguage.URDU
  val isRtl = effectiveLanguage.isRtl
  val toastFontFamily = when (effectiveLanguage) {
    ReaderTextLanguage.URDU -> urduFontFamily
    ReaderTextLanguage.ARABIC -> NotoNaskhArabicFontFamily
    ReaderTextLanguage.ENGLISH -> FontFamily.SansSerif
  }
  val toastFontSizeSp = when (effectiveLanguage) {
    ReaderTextLanguage.URDU -> 13f
    ReaderTextLanguage.ARABIC -> 12.5f
    ReaderTextLanguage.ENGLISH -> 11f
  }
  val toastLineHeightSp = when (effectiveLanguage) {
    ReaderTextLanguage.URDU -> UrduFontManager.urduLineHeightSp(toastFontSizeSp)
    ReaderTextLanguage.ARABIC -> toastFontSizeSp * 1.55f
    ReaderTextLanguage.ENGLISH -> 15f
  }

  AnimatedVisibility(
    visible = !message.isNullOrBlank(),
    enter = slideInVertically(
      initialOffsetY = { it / 2 },
      animationSpec = tween(180)
    ) + fadeIn(animationSpec = tween(160)),
    exit = slideOutVertically(
      targetOffsetY = { it / 2 },
      animationSpec = tween(160)
    ) + fadeOut(animationSpec = tween(140)),
    modifier = modifier
      .navigationBarsPadding()
      .padding(bottom = 18.dp)
  ) {
    Box(
      modifier = Modifier
        .clip(MiniToastShape)
        .background(fillColor)
        .border(1.dp, goldColor, MiniToastShape)
        .padding(
          vertical = if (isUrdu) 4.dp else 6.dp,
          horizontal = if (isUrdu) 14.dp else 13.dp
        )
        .testTag("reader_mini_toast")
    ) {
      CompositionLocalProvider(
        LocalLayoutDirection provides if (isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
      ) {
        Text(
          text = textValue,
          fontFamily = toastFontFamily,
          fontSize = toastFontSizeSp.sp,
          lineHeight = toastLineHeightSp.sp,
          fontWeight = FontWeight.Medium,
          color = textColor,
          textAlign = if (isRtl) TextAlign.Right else TextAlign.Left,
          style = if (isUrdu) LocalTextStyle.current.copy(platformStyle = UrduPlatformTextStyle) else LocalTextStyle.current,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )
      }
    }
  }
}
