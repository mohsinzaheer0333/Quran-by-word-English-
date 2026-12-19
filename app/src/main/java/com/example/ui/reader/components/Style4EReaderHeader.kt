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
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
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

      // HEADER ROW 2 (`s4e-row` — 3 BALANCED STYLE 4E SATIN BOXES)
      BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val isNarrow = maxWidth < 375.dp
        val gap = if (isNarrow) 4.dp else 5.dp
        val tafWeight = 1.0f
        val trWeight = 1.04f
        val qariSpeedWeight = if (isNarrow) 1.38f else 1.34f

        Row(
          modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .heightIn(min = 44.dp)
            .padding(top = 2.dp, start = 10.dp, end = 10.dp, bottom = 7.dp),
          horizontalArrangement = Arrangement.spacedBy(gap),
          verticalAlignment = Alignment.CenterVertically
        ) {
          // Box 1 (`Tafseer`)
          Style4ESatinTile(
            label = "Tafseer",
            value = tafseerValue,
            icon = Icons.AutoMirrored.Filled.MenuBook,
            valueLanguage = tafseerLanguage,
            isOpen = isTafseerMenuOpen,
            isNarrow = isNarrow,
            onClick = onOpenTafseerMenu,
            modifier = Modifier
              .weight(tafWeight)
              .fillMaxHeight()
              .heightIn(min = 44.dp)
              .testTag("reader_tafseer_pill")
          )

          // Box 2 (`Translation`)
          Style4ESatinTile(
            label = "Translation",
            value = translationValue,
            icon = Icons.Default.Language,
            valueLanguage = translationLanguage,
            isOpen = isTranslationMenuOpen,
            isNarrow = isNarrow,
            onClick = onOpenTranslationMenu,
            modifier = Modifier
              .weight(trWeight)
              .fillMaxHeight()
              .heightIn(min = 44.dp)
              .testTag("reader_translation_pill")
          )

          // Box 3 (Unified `Qari | Speed` satin box with subtle vertical divider)
          Style4EUnifiedQariSpeedBox(
            qariValue = qariValue,
            isQariOpen = isQariMenuOpen,
            speedLabel = QuranAudioUrls.formatSpeed(playbackSpeed),
            isNarrow = isNarrow,
            onOpenQari = onOpenQariSelector,
            onCycleSpeed = onCyclePlaybackSpeed,
            modifier = Modifier
              .weight(qariSpeedWeight)
              .fillMaxHeight()
              .heightIn(min = 44.dp)
          )
        }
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
 * Style 4E Satin Tile (`Tafseer`, `Translation`, `Qari`):
 * - Radius `7.dp`, padding `top = 4.dp, horizontal = 6.5.dp (5.dp narrow), bottom = 4.dp`, vertical gap `2.dp`
 * - Satin vertical gradient + `1.dp` border + `1.5.dp` bottom bevel edge (`#B6862C` when open)
 * - Top micro-label (`s4e-k`): `8.5.dp` gold icon + `3.dp` gap + `8.sp` Medium `0.2.sp` tracking muted label
 * - Bottom value row (`s4e-vr`, `15.dp` height): `11.sp` Medium (`12.5.sp` Nastaliq for Urdu, `11.5.sp` Naskh for Arabic) + `6.dp` right triangle (`▸`)
 */
@Composable
private fun Style4ESatinTile(
  label: String,
  value: String,
  icon: ImageVector,
  valueLanguage: ReaderTextLanguage,
  isOpen: Boolean,
  isNarrow: Boolean,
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
  val isUrdu = valueLanguage == ReaderTextLanguage.URDU
  val valueFontFamily = when (valueLanguage) {
    ReaderTextLanguage.URDU -> urduFontFamily
    ReaderTextLanguage.ARABIC -> NotoNaskhArabicFontFamily
    ReaderTextLanguage.ENGLISH -> FontFamily.SansSerif
  }
  val valueFontSizeSp = when (valueLanguage) {
    ReaderTextLanguage.URDU -> 13f
    ReaderTextLanguage.ARABIC -> 11.5f
    ReaderTextLanguage.ENGLISH -> 11f
  }
  val valueLineHeightSp = when (valueLanguage) {
    ReaderTextLanguage.URDU -> UrduFontManager.urduLineHeightSp(valueFontSizeSp)
    ReaderTextLanguage.ARABIC -> valueFontSizeSp * 1.45f
    ReaderTextLanguage.ENGLISH -> 14f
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
      .padding(
        top = 4.dp,
        start = if (isNarrow) 5.5.dp else 7.dp,
        end = if (isNarrow) 5.5.dp else 7.dp,
        bottom = 5.dp
      ),
    verticalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterVertically)
  ) {
    // Top micro-label (`s4e-k`): `8.5.dp` gold icon + `3.dp` gap + `8.sp` Medium muted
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
        fontSize = 8.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = 0.2.sp,
        lineHeight = 9.5.sp,
        color = noorColors.mutedText,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
      )
    }

    // Bottom value row (`s4e-vr`): generous height for Urdu Nastaleeq so dots/nuqtay never clip
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .heightIn(min = if (isUrdu) 28.dp else 15.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween
    ) {
      CompositionLocalProvider(
        LocalLayoutDirection provides if (valueLanguage.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
      ) {
        Text(
          text = value,
          fontFamily = valueFontFamily,
          fontSize = valueFontSizeSp.sp,
          lineHeight = valueLineHeightSp.sp,
          fontWeight = FontWeight.Medium,
          color = MaterialTheme.colorScheme.onSurface,
          textAlign = if (valueLanguage.isRtl) TextAlign.Right else TextAlign.Left,
          style = if (isUrdu) LocalTextStyle.current.copy(platformStyle = UrduPlatformTextStyle) else LocalTextStyle.current,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier
            .weight(1f)
            .padding(end = 2.dp)
        )
      }

      RightTriangleArrow(
        color = if (isOpen) goldColor else noorColors.mutedText,
        modifier = Modifier.size(6.dp)
      )
    }
  }
}

/**
 * Unified Style 4E `Qari | Speed` Satin Box (`minHeight = 44.dp`):
 * - Single satin container split by a thin subtle vertical divider (`|`)
 * - Left side: mic icon + `Qari` micro-label + selected Qari short name
 * - Right side inside the SAME box: subtle gold-tinted `Spd` / `1.0x` tap button (`0.75x`, `1.0x`, `1.25x`, `1.5x`)
 *   vertically centered inside `minHeight = 44.dp` so `1.0x` never clips on any screen size.
 */
@Composable
private fun Style4EUnifiedQariSpeedBox(
  qariValue: String,
  isQariOpen: Boolean,
  speedLabel: String,
  isNarrow: Boolean,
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
      .heightIn(min = 44.dp)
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
    // Left side: Qari selector (`mic` icon + `Qari` + selected Qari name)
    Column(
      modifier = Modifier
        .weight(1f)
        .fillMaxHeight()
        .heightIn(min = 44.dp)
        .clickable(onClick = onOpenQari)
        .padding(
          top = 4.dp,
          start = if (isNarrow) 5.5.dp else 7.dp,
          end = if (isNarrow) 4.dp else 5.5.dp,
          bottom = 5.dp
        )
        .testTag("qari_selector_pill"),
      verticalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterVertically)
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
          fontSize = 8.sp,
          fontWeight = FontWeight.Medium,
          letterSpacing = 0.2.sp,
          lineHeight = 9.5.sp,
          color = noorColors.mutedText,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )
      }

      Row(
        modifier = Modifier
          .fillMaxWidth()
          .heightIn(min = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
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
          modifier = Modifier
            .weight(1f)
            .padding(end = 2.dp)
        )
        RightTriangleArrow(
          color = if (isQariOpen) goldColor else noorColors.mutedText,
          modifier = Modifier.size(5.5.dp)
        )
      }
    }

    // Thin subtle vertical divider (`|`)
    Box(
      modifier = Modifier
        .width(1.dp)
        .fillMaxHeight()
        .padding(vertical = 6.dp)
        .background(dividerColor)
    )

    // Right side inside the SAME box: subtle gold-tinted `Spd` / `1.0x` tap button
    Column(
      modifier = Modifier
        .width(if (isNarrow) 42.dp else 46.dp)
        .fillMaxHeight()
        .heightIn(min = 44.dp)
        .background(speedTintBrush)
        .clickable(onClick = onCycleSpeed)
        .padding(horizontal = 3.dp, vertical = 4.dp)
        .testTag("dock_speed_pill"),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center
    ) {
      Text(
        text = "Spd",
        fontFamily = FontFamily.SansSerif,
        fontSize = 8.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = 0.2.sp,
        lineHeight = 10.sp,
        color = goldColor,
        maxLines = 1,
        softWrap = false
      )
      Spacer(modifier = Modifier.height(1.5.dp))
      Text(
        text = speedLabel,
        fontFamily = FontFamily.SansSerif,
        fontSize = 11.sp,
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
 * - Automatically renders Urdu toasts in bundled Noto Nastaliq Urdu (`LocalUrduFontFamily`), RTL,
 *   and `2.1x` line-height with `includeFontPadding = true` so Urdu dots/nuqtay never clip.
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
