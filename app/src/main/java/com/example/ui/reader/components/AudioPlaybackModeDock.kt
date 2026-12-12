package com.example.ui.reader.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.AyahPlaybackLoopMode
import com.example.audio.QariCatalog
import com.example.audio.QariInfo
import com.example.audio.QuranAudioUrls
import com.example.ui.theme.LocalNoorColors
import java.util.Locale

private val QariInlinePillShape = RoundedCornerShape(7.dp)
private val SegmentedTrackShape = RoundedCornerShape(8.dp)
private val ModeButtonShape = RoundedCornerShape(6.dp)
private val SpeedPillShape = RoundedCornerShape(7.dp)
private val RepeatBadgeShape = RoundedCornerShape(6.dp)

/**
 * Smart Auto-Fold Collapsible Audio Drawer rendered directly below Row 2 (`l2-bar`):
 * - Top row: Inline `Qari: [Name] ▸` selector pill (left) + live status indicator
 *   (`• Plays 1 ayah` / `• Repeats same ayah` / `• Auto plays next ayah`) on right.
 * - Bottom row: 3-segment mode switcher (`Once` | `Repeat` | `Auto-Next`)
 *   + playback speed cycle button (`0.75x`, `1.0x`, `1.25x`, `1.5x`).
 * - Smoothly folds/unfolds via AnimatedVisibility and adapts across all 6 themes.
 */
@Composable
fun AudioPlaybackModeDock(
  isExpanded: Boolean,
  selectedMode: AyahPlaybackLoopMode,
  repeatCount: Int,
  playbackSpeed: Float,
  activeQari: QariInfo = QariCatalog.DEFAULT,
  onOpenQariSelector: () -> Unit = {},
  onSelectMode: (AyahPlaybackLoopMode) -> Unit,
  onCycleSpeed: () -> Unit,
  modifier: Modifier = Modifier
) {
  val noorColors = LocalNoorColors.current

  AnimatedVisibility(
    visible = isExpanded,
    enter = expandVertically(animationSpec = tween(220)) + fadeIn(animationSpec = tween(180)),
    exit = shrinkVertically(animationSpec = tween(200)) + fadeOut(animationSpec = tween(150)),
    modifier = modifier.fillMaxWidth()
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .background(if (noorColors.isDark) noorColors.homeSubtleSurface else noorColors.innerCardBackground)
        .testTag("audio_playback_mode_dock")
    ) {
      // Subtle top hairline separating l2-bar from collapsible audio drawer
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(1.dp)
          .background(noorColors.cardBorder.copy(alpha = 0.8f))
      )

      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(7.dp)
      ) {
        // Top Row: Inline `Qari: [Name] ▸` pill (left) + live status indicator (right)
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
              .weight(1f, fill = false)
              .clip(QariInlinePillShape)
              .background(MaterialTheme.colorScheme.surface)
              .border(
                width = 1.dp,
                color = noorColors.primaryGold.copy(alpha = if (noorColors.isDark) 0.48f else 0.55f),
                shape = QariInlinePillShape
              )
              .clickable(onClick = onOpenQariSelector)
              .padding(start = 8.dp, end = 5.dp, top = 4.dp, bottom = 4.dp)
              .testTag("qari_selector_pill")
          ) {
            Text(
              text = "Qari: ",
              fontFamily = FontFamily.SansSerif,
              fontSize = 11.sp,
              fontWeight = FontWeight.Bold,
              color = noorColors.primaryGold,
              maxLines = 1
            )
            Text(
              text = activeQari.name,
              fontFamily = FontFamily.SansSerif,
              fontSize = 11.sp,
              fontWeight = FontWeight.Medium,
              color = MaterialTheme.colorScheme.onSurface,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.weight(1f, fill = false)
            )
            Icon(
              imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
              contentDescription = "Select Qari",
              tint = noorColors.primaryGold,
              modifier = Modifier.size(14.dp)
            )
          }

          Spacer(modifier = Modifier.width(8.dp))

          // Right status indicator (`• Plays 1 ayah` / `• Repeats same ayah` / `• Auto plays next ayah`)
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
          ) {
            if (selectedMode == AyahPlaybackLoopMode.REPEAT_ONE && repeatCount > 0) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                  .clip(RepeatBadgeShape)
                  .background(noorColors.badgeBackground)
                  .border(1.dp, noorColors.badgeBorder, RepeatBadgeShape)
                  .padding(horizontal = 5.dp, vertical = 1.5.dp)
                  .testTag("dock_repeat_counter")
              ) {
                Icon(
                  imageVector = Icons.Default.Repeat,
                  contentDescription = null,
                  tint = noorColors.primaryGold,
                  modifier = Modifier.size(10.dp)
                )
                Spacer(modifier = Modifier.width(2.dp))
                Text(
                  text = String.format(Locale.US, "%d", repeatCount),
                  fontFamily = FontFamily.SansSerif,
                  fontSize = 10.sp,
                  fontWeight = FontWeight.Bold,
                  color = if (noorColors.isDark) noorColors.lightGold else noorColors.emeraldAccent
                )
              }
            }

            Text(
              text = selectedMode.description,
              fontFamily = FontFamily.SansSerif,
              fontSize = 10.5.sp,
              fontWeight = FontWeight.Medium,
              color = noorColors.mutedText,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.testTag("dock_mode_description")
            )
          }
        }

        // Bottom Row: 3-Segment Mode Switcher (`Once` | `Repeat` | `Auto-Next`) + Speed Cycle Pill (`0.75x..1.5x`)
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          Row(
            modifier = Modifier
              .weight(1f)
              .clip(SegmentedTrackShape)
              .background(MaterialTheme.colorScheme.surface)
              .border(1.dp, noorColors.cardBorder, SegmentedTrackShape)
              .padding(2.5.dp),
            horizontalArrangement = Arrangement.spacedBy(3.dp)
          ) {
            AyahPlaybackLoopMode.entries.forEachIndexed { index, mode ->
              val isSelected = selectedMode == mode
              PlaybackModeSegmentButton(
                label = mode.label,
                selected = isSelected,
                onClick = { onSelectMode(mode) },
                modifier = Modifier
                  .weight(1f)
                  .testTag("modeBtn$index")
              )
            }
          }

          // Playback Speed Cycle Button (`0.75x`, `1.0x`, `1.25x`, `1.5x`)
          val isCustomSpeed = kotlin.math.abs(playbackSpeed - 1.0f) > 0.05f
          Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
              .height(30.dp)
              .clip(SpeedPillShape)
              .background(
                if (isCustomSpeed) noorColors.badgeBackground else MaterialTheme.colorScheme.surface
              )
              .border(
                width = 1.dp,
                color = if (isCustomSpeed) noorColors.primaryGold else noorColors.cardBorder,
                shape = SpeedPillShape
              )
              .clickable(onClick = onCycleSpeed)
              .padding(horizontal = 10.dp)
              .testTag("dock_speed_pill")
          ) {
            Text(
              text = QuranAudioUrls.formatSpeed(playbackSpeed),
              fontFamily = FontFamily.SansSerif,
              fontSize = 11.sp,
              fontWeight = FontWeight.Bold,
              color = if (isCustomSpeed) {
                if (noorColors.isDark) noorColors.primaryGold else noorColors.emeraldAccent
              } else {
                MaterialTheme.colorScheme.onSurface
              },
              maxLines = 1
            )
          }
        }
      }
    }
  }
}

@Composable
private fun PlaybackModeSegmentButton(
  label: String,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  val noorColors = LocalNoorColors.current

  val bgColor by animateColorAsState(
    targetValue = if (selected) noorColors.emeraldAccent else Color.Transparent,
    animationSpec = tween(150),
    label = "playback_mode_bg"
  )
  val contentColor by animateColorAsState(
    targetValue = if (selected) {
      if (noorColors.isDark) MaterialTheme.colorScheme.background else Color.White
    } else {
      MaterialTheme.colorScheme.onSurface
    },
    animationSpec = tween(150),
    label = "playback_mode_content"
  )

  Box(
    modifier = modifier
      .height(25.dp)
      .clip(ModeButtonShape)
      .background(bgColor)
      .clickable(onClick = onClick)
      .padding(horizontal = 4.dp),
    contentAlignment = Alignment.Center
  ) {
    Text(
      text = label,
      fontFamily = FontFamily.SansSerif,
      fontSize = 11.sp,
      fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
      color = contentColor,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis
    )
  }
}
