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
import androidx.compose.foundation.layout.offset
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
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.draw.clipToBounds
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
import com.example.model.AppTheme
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
private val SatinTileShape = RoundedCornerShape(6.dp)
private val MiniToastShape = RoundedCornerShape(999.dp)

private val Style4EGold = Color(0xFFB08538)
private val Style4EOpenBorder = Color(0x73B08538)
private val Style4EDividerColor = Color(0x38B08538)
private val Style4ESpeedBgColor = Color(0x12B08538)

private val IvoryTileStart = Color(0xFFFDFBF7)
private val IvoryTileEnd = Color(0xFFF5F1E8)
private val IvoryTileOpenStart = Color(0xFFFFFDF8)
private val IvoryTileOpenEnd = Color(0xFFFAF1DC)
private val IvoryLineStrong = Color(0xFFD5CEBF)

private val NavyTileStart = Color(0xFF1A263B)
private val NavyTileEnd = Color(0xFF141E30)
private val NavyTileOpenStart = Color(0xFF22304A)
private val NavyTileOpenEnd = Color(0xFF1A253B)
private val NavyLineStrong = Color(0xFF0A111D)

private val DarkTileStart = Color(0xFF262626)
private val DarkTileEnd = Color(0xFF1F1F1F)
private val DarkTileOpenStart = Color(0xFF302B22)
private val DarkTileOpenEnd = Color(0xFF26211A)
private val DarkLineStrong = Color(0xFF121212)

private val HeaderBoxFixedHeight = 34.dp
private val HeaderCompactPlatformTextStyle = PlatformTextStyle(includeFontPadding = false)
private val HeaderCompactLineHeightStyle = LineHeightStyle(
  alignment = LineHeightStyle.Alignment.Center,
  trim = LineHeightStyle.Trim.Both
)

/**
 * Clean minimal Reader Top Bar:
 * - Left: Hamburger Menu button (opens the single left slide-out settings drawer)
 * - Center/Left: Surah or Parah title
 * - Right: Auto-Scroll trigger (expands into compact `❚❚ / − / 3x / + / ✕` capsule when active)
 */
@Composable
fun ReaderCleanTopBar(
  title: String,
  showAutoScroll: Boolean = true,
  isAutoScrollExpanded: Boolean,
  isAutoScrollPlaying: Boolean,
  autoScrollSpeed: Int,
  onOpenMenu: () -> Unit,
  onExpandAutoScroll: () -> Unit,
  onToggleAutoScrollPlay: () -> Unit,
  onDecreaseAutoScrollSpeed: () -> Unit,
  onIncreaseAutoScrollSpeed: () -> Unit,
  onCloseAutoScroll: () -> Unit,
  modifier: Modifier = Modifier
) {
  val noorColors = LocalNoorColors.current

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
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .heightIn(min = 50.dp)
          .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        // Left Hamburger Menu button with full 48.dp touch target
        Box(
          modifier = Modifier
            .minimumInteractiveComponentSize()
            .size(34.dp)
            .clip(BackBtnShape)
            .background(noorColors.homeSubtleSurface)
            .border(1.dp, noorColors.cardBorder, BackBtnShape)
            .clickable(onClick = onOpenMenu)
            .testTag("reader_menu_button"),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            imageVector = Icons.Default.Menu,
            contentDescription = "Open Menu",
            tint = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.size(19.dp)
          )
        }

        // Surah / Parah title
        Text(
          text = title,
          fontFamily = FontFamily.SansSerif,
          fontWeight = FontWeight.SemiBold,
          fontSize = 15.5.sp,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier
            .weight(1f)
            .testTag("reader_header_title")
        )

        // Right: Auto-Scroll trigger / compact `❚❚ / − / 3x / + / ✕` bar (hidden in Swipe mode)
        if (showAutoScroll) {
          Box(modifier = Modifier.padding(end = 2.dp)) {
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
          }
        }
      }

      // `1.dp` bottom divider (`--line`)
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
          val isZoomHighlighted = isZoomOpen || abs(pageScale - 0.80f) > 0.01f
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

      // HEADER ROW 2 (`.ctrl-row` — 3 SLIM FIXED `34.dp` STYLE 4E SATIN BOXES)
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(top = 1.dp, start = 10.dp, end = 10.dp, bottom = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(4.5.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        // Box 1 (`Tafseer` — weight 0.94f, strict 34.dp height)
        Style4ESatinTile(
          label = "Tafseer",
          value = tafseerValue,
          icon = Icons.AutoMirrored.Filled.MenuBook,
          valueLanguage = tafseerLanguage,
          isOpen = isTafseerMenuOpen,
          onClick = onOpenTafseerMenu,
          modifier = Modifier
            .weight(0.94f)
            .height(HeaderBoxFixedHeight)
            .testTag("reader_tafseer_pill")
        )

        // Box 2 (`Translation` — weight 1.02f, strict 34.dp height)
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

        // Box 3 (Unified `Qari | Spd` satin box — weight 1.34f, strict 34.dp height)
        Style4EUnifiedQariSpeedBox(
          qariValue = qariValue,
          isQariOpen = isQariMenuOpen,
          speedLabel = QuranAudioUrls.formatSpeed(playbackSpeed),
          onOpenQari = onOpenQariSelector,
          onCycleSpeed = onCyclePlaybackSpeed,
          modifier = Modifier
            .weight(1.34f)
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
          if (noorColors.isDark) noorColors.primaryGold.copy(alpha = 0.14f) else IvoryTileOpenStart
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

@Composable
private fun rememberStyle4ETileBrush(appTheme: AppTheme, isDark: Boolean, isOpen: Boolean): Brush {
  return when {
    !isDark && isOpen -> Brush.verticalGradient(listOf(IvoryTileOpenStart, IvoryTileOpenEnd))
    !isDark -> Brush.verticalGradient(listOf(IvoryTileStart, IvoryTileEnd))
    appTheme == AppTheme.THEME_4_MIDNIGHT_SLATE && isOpen -> Brush.verticalGradient(listOf(NavyTileOpenStart, NavyTileOpenEnd))
    appTheme == AppTheme.THEME_4_MIDNIGHT_SLATE -> Brush.verticalGradient(listOf(NavyTileStart, NavyTileEnd))
    isOpen -> Brush.verticalGradient(listOf(DarkTileOpenStart, DarkTileOpenEnd))
    else -> Brush.verticalGradient(listOf(DarkTileStart, DarkTileEnd))
  }
}

private fun style4EBottomEdgeColor(appTheme: AppTheme, isDark: Boolean, isOpen: Boolean): Color {
  return when {
    isOpen -> Style4EGold
    !isDark -> IvoryLineStrong
    appTheme == AppTheme.THEME_4_MIDNIGHT_SLATE -> NavyLineStrong
    else -> DarkLineStrong
  }
}

/**
 * Exact `.s4-box` (`34.dp` strict fixed height, `6.dp` radius, `1.dp` border + `1.2.dp` bottom edge, `clipToBounds`):
 * - Inner padding: `top = 3.dp, bottom = 4.dp, start = 6.dp, end = 6.dp`, `Arrangement.SpaceBetween`
 * - Micro-label (`.s4-k`): `6.8.sp` Regular muted + `7.2.dp` gold icon, `2.5.dp` gap
 * - Value row (`.s4-vr`): fixed `16.dp` height, `3.dp` gap, `4.5.dp` right triangle arrow
 * - Auto-fit single-line value (`9.8.sp` EN / `9.5.sp` UR / `10.5.sp` AR down to `7.sp` by `0.4.sp`),
 *   transparent background, lifted Urdu (`-4.dp`) and Arabic (`-1.dp`) with `includeFontPadding = false`.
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
  val bgBrush = rememberStyle4ETileBrush(noorColors.appTheme, noorColors.isDark, isOpen)
  val borderColor = if (isOpen) Style4EOpenBorder else noorColors.cardBorder
  val bottomEdgeColor = style4EBottomEdgeColor(noorColors.appTheme, noorColors.isDark, isOpen)

  val compactTextStyle = LocalTextStyle.current.copy(
    platformStyle = HeaderCompactPlatformTextStyle,
    lineHeightStyle = HeaderCompactLineHeightStyle
  )

  Column(
    modifier = modifier
      .clip(SatinTileShape)
      .clipToBounds()
      .background(bgBrush)
      .drawWithContent {
        drawContent()
        val edgeH = 1.2.dp.toPx()
        drawRect(
          color = bottomEdgeColor,
          topLeft = Offset(0f, size.height - edgeH),
          size = Size(size.width, edgeH)
        )
      }
      .border(1.dp, borderColor, SatinTileShape)
      .clickable(onClick = onClick)
      .padding(top = 3.dp, bottom = 4.dp, start = 6.dp, end = 6.dp),
    verticalArrangement = Arrangement.SpaceBetween
  ) {
    // Micro-label (`.s4-k`): `6.8.sp` Regular muted, `7.2.dp` gold icon, `2.5.dp` gap
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(2.5.dp)
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = goldColor,
        modifier = Modifier.size(7.2.dp)
      )
      Text(
        text = label,
        fontFamily = FontFamily.SansSerif,
        fontSize = 6.8.sp,
        fontWeight = FontWeight.Normal,
        lineHeight = 8.sp,
        color = noorColors.mutedText,
        style = compactTextStyle,
        maxLines = 1,
        softWrap = false,
        overflow = TextOverflow.Ellipsis
      )
    }

    // Value row (`.s4-vr`): fixed `16.dp` height, `3.dp` gap, `4.5.dp` right triangle arrow
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .height(16.dp)
        .background(Color.Transparent),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
      AutoFitHeaderValueText(
        value = value,
        valueLanguage = valueLanguage,
        modifier = Modifier.weight(1f)
      )

      RightTriangleArrow(
        color = if (isOpen) goldColor else noorColors.mutedText,
        modifier = Modifier.size(4.5.dp)
      )
    }
  }
}

/**
 * Exact `.qs-wrap` Unified `Qari | Spd` Satin Box (weight `1.34f`, strict `34.dp` fixed height):
 * - Left (`Qari`): `padding(top = 3.dp, bottom = 4.dp, start = 6.dp, end = 5.dp)`, `Arrangement.SpaceBetween`
 * - Divider: `1.dp` width, `5.dp` vertical margin, `Color(0x38B08538)`
 * - Right (`Spd`): fixed `34.dp` width, `Color(0x12B08538)` bg, `padding(top = 3.dp, bottom = 4.dp, horizontal = 2.dp)`,
 *   gold `Spd` micro-label (`6.8.sp` Regular), `9.sp` Medium value centered in `15.dp` height.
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
  val compactTextStyle = LocalTextStyle.current.copy(
    platformStyle = HeaderCompactPlatformTextStyle,
    lineHeightStyle = HeaderCompactLineHeightStyle
  )

  val bgBrush = rememberStyle4ETileBrush(noorColors.appTheme, noorColors.isDark, isQariOpen)
  val borderColor = if (isQariOpen) Style4EOpenBorder else noorColors.cardBorder
  val bottomEdgeColor = style4EBottomEdgeColor(noorColors.appTheme, noorColors.isDark, isQariOpen)

  Row(
    modifier = modifier
      .clip(SatinTileShape)
      .clipToBounds()
      .background(bgBrush)
      .drawWithContent {
        drawContent()
        val edgeH = 1.2.dp.toPx()
        drawRect(
          color = bottomEdgeColor,
          topLeft = Offset(0f, size.height - edgeH),
          size = Size(size.width, edgeH)
        )
      }
      .border(1.dp, borderColor, SatinTileShape),
    verticalAlignment = Alignment.CenterVertically
  ) {
    // Left side: Qari selector (`top = 3.dp, bottom = 4.dp, start = 6.dp, end = 5.dp`)
    Column(
      modifier = Modifier
        .weight(1f)
        .fillMaxHeight()
        .clickable(onClick = onOpenQari)
        .padding(top = 3.dp, bottom = 4.dp, start = 6.dp, end = 5.dp)
        .testTag("qari_selector_pill"),
      verticalArrangement = Arrangement.SpaceBetween
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.5.dp)
      ) {
        Icon(
          imageVector = Icons.Default.Mic,
          contentDescription = null,
          tint = goldColor,
          modifier = Modifier.size(7.2.dp)
        )
        Text(
          text = "Qari",
          fontFamily = FontFamily.SansSerif,
          fontSize = 6.8.sp,
          fontWeight = FontWeight.Normal,
          lineHeight = 8.sp,
          color = noorColors.mutedText,
          style = compactTextStyle,
          maxLines = 1,
          softWrap = false,
          overflow = TextOverflow.Ellipsis
        )
      }

      Row(
        modifier = Modifier
          .fillMaxWidth()
          .height(16.dp)
          .background(Color.Transparent),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp)
      ) {
        AutoFitHeaderValueText(
          value = qariValue,
          valueLanguage = ReaderTextLanguage.ENGLISH,
          modifier = Modifier.weight(1f)
        )
        RightTriangleArrow(
          color = if (isQariOpen) goldColor else noorColors.mutedText,
          modifier = Modifier.size(4.5.dp)
        )
      }
    }

    // `1.dp` vertical divider (`5.dp` top/bottom margin, `Color(0x38B08538)`)
    Box(
      modifier = Modifier
        .width(1.dp)
        .fillMaxHeight()
        .padding(vertical = 5.dp)
        .background(Style4EDividerColor)
    )

    // Right side: fixed `34.dp` width, `Color(0x12B08538)` bg, `top = 3.dp, bottom = 4.dp, horizontal = 2.dp`
    Column(
      modifier = Modifier
        .width(34.dp)
        .fillMaxHeight()
        .background(Style4ESpeedBgColor)
        .clickable(onClick = onCycleSpeed)
        .padding(top = 3.dp, bottom = 4.dp, start = 2.dp, end = 2.dp)
        .testTag("dock_speed_pill"),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.SpaceBetween
    ) {
      Text(
        text = "Spd",
        fontFamily = FontFamily.SansSerif,
        fontSize = 6.8.sp,
        fontWeight = FontWeight.Normal,
        lineHeight = 8.sp,
        color = goldColor,
        style = compactTextStyle,
        maxLines = 1,
        softWrap = false
      )
      Box(
        modifier = Modifier
          .height(15.dp)
          .background(Color.Transparent),
        contentAlignment = Alignment.Center
      ) {
        Text(
          text = speedLabel,
          fontFamily = FontFamily.SansSerif,
          fontSize = 9.sp,
          lineHeight = 10.sp,
          fontWeight = FontWeight.Medium,
          color = valueAccent,
          style = compactTextStyle,
          maxLines = 1,
          softWrap = false,
          textAlign = TextAlign.Center
        )
      }
    }
  }
}

/**
 * Auto-fitting transparent header value text for English, Urdu (`Noto Nastaliq Urdu`), and Arabic (`Noto Naskh Arabic`):
 * - Starts at `9.8.sp` (EN), `9.5.sp` (UR), `10.5.sp` (AR) and steps down by `0.4.sp` to `7.sp` minimum on horizontal overflow.
 * - Background strictly `Color.Transparent` (zero grey artifact).
 * - Urdu: Regular (`400`), RTL `Alignment.CenterEnd`, `includeFontPadding = false`, `lineHeight = fontSize`, lifted `-4.dp`.
 * - Arabic: Regular (`400`), RTL `Alignment.CenterEnd`, `includeFontPadding = false`, `lineHeight = fontSize`, lifted `-1.dp`.
 */
@Composable
private fun AutoFitHeaderValueText(
  value: String,
  valueLanguage: ReaderTextLanguage,
  modifier: Modifier = Modifier
) {
  val urduFontFamily = LocalUrduFontFamily.current
  val isUrdu = valueLanguage == ReaderTextLanguage.URDU || UrduFontManager.containsUrduCharacters(value)
  val isArabic = !isUrdu && valueLanguage == ReaderTextLanguage.ARABIC
  val effectiveRtl = isUrdu || isArabic

  val startSizeSp = when {
    isUrdu -> 9.5f
    isArabic -> 10.5f
    else -> 9.8f
  }
  var fontSizeSp by remember(value, isUrdu, isArabic) { mutableFloatStateOf(startSizeSp) }

  val valueFontFamily = when {
    isUrdu -> urduFontFamily
    isArabic -> NotoNaskhArabicFontFamily
    else -> FontFamily.SansSerif
  }
  val valueFontWeight = if (effectiveRtl) FontWeight.Normal else FontWeight.Medium
  val valueLineHeight = fontSizeSp.sp
  val compactTextStyle = LocalTextStyle.current.copy(
    platformStyle = HeaderCompactPlatformTextStyle,
    lineHeightStyle = HeaderCompactLineHeightStyle
  )
  val liftOffsetModifier = when {
    isUrdu -> Modifier.offset(y = (-4).dp)
    isArabic -> Modifier.offset(y = (-1).dp)
    else -> Modifier
  }

  Box(
    modifier = modifier
      .background(Color.Transparent)
      .then(if (effectiveRtl) Modifier.wrapContentHeight(unbounded = true) else Modifier),
    contentAlignment = if (effectiveRtl) Alignment.CenterEnd else Alignment.CenterStart
  ) {
    CompositionLocalProvider(
      LocalLayoutDirection provides if (effectiveRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
    ) {
      Text(
        text = value,
        fontFamily = valueFontFamily,
        fontSize = fontSizeSp.sp,
        lineHeight = valueLineHeight,
        fontWeight = valueFontWeight,
        color = MaterialTheme.colorScheme.onSurface,
        textAlign = if (effectiveRtl) TextAlign.Right else TextAlign.Left,
        style = compactTextStyle,
        maxLines = 1,
        softWrap = false,
        overflow = TextOverflow.Ellipsis,
        onTextLayout = { result ->
          if ((result.didOverflowWidth || result.isLineEllipsized(0)) && fontSizeSp > 7f) {
            fontSizeSp = (fontSizeSp - 0.4f).coerceAtLeast(7f)
          }
        },
        modifier = Modifier
          .fillMaxWidth()
          .background(Color.Transparent)
          .then(liftOffsetModifier)
      )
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
