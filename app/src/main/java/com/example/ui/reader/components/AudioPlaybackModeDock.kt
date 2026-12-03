package com.example.ui.reader.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.RepeatOne
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.AyahPlaybackLoopMode
import com.example.audio.QariCatalog
import com.example.audio.QariInfo
import com.example.audio.QuranAudioUrls
import com.example.ui.theme.LocalNoorColors
import com.example.ui.theme.OutfitFontFamily

private val CommandBoxShape = RoundedCornerShape(16.dp)
private val QariPillShape = RoundedCornerShape(10.dp)
private val SegmentedTrackShape = RoundedCornerShape(12.dp)
private val ModeButtonShape = RoundedCornerShape(9.dp)
private val StatusPillShape = RoundedCornerShape(8.dp)

/**
 * Row 2 of the Constant Sticky Reader Header — Framed Gold-Accented "AYAH AUDIO" Command Box:
 * - Header row: "AYAH AUDIO" with speaker icon on left, Qari selector pill on right
 *   showing clean numbering without '#' (e.g., "1 Mishary Rashid Alafasy ▾")
 * - 3-button segmented control: "Ayat Once" | "Ayat Repeat" | "Ayat Auto-Next"
 * - Compact status strip: active mode description + live Repeat #N badge + 1.0x speed toggle
 */
@Composable
fun AudioPlaybackModeDock(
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

  Surface(
    shape = CommandBoxShape,
    color = if (noorColors.isDark) noorColors.homeSubtleSurface else noorColors.innerCardBackground,
    shadowElevation = if (noorColors.isDark) 0.dp else 1.dp,
    modifier = modifier
      .fillMaxWidth()
      .border(
        width = 1.dp,
        color = noorColors.primaryGold.copy(alpha = if (noorColors.isDark) 0.45f else 0.48f),
        shape = CommandBoxShape
      )
      .testTag("audio_playback_mode_dock")
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 10.dp, vertical = 9.dp)
    ) {
      // Command Box Header Row: "AYAH AUDIO" (left) + Ranked Qari Selector Pill (right)
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.padding(end = 8.dp)
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Filled.VolumeUp,
            contentDescription = null,
            tint = noorColors.primaryGold,
            modifier = Modifier.size(14.dp)
          )
          Spacer(modifier = Modifier.width(5.dp))
          Text(
            text = "AYAH AUDIO",
            fontFamily = OutfitFontFamily,
            style = MaterialTheme.typography.labelSmall.copy(
              letterSpacing = 1.sp,
              fontWeight = FontWeight.Bold
            ),
            color = if (noorColors.isDark) noorColors.primaryGold else noorColors.emeraldAccent,
            fontSize = 10.5.sp,
            maxLines = 1
          )
        }

        // Qari Selector Pill (clean numbering WITHOUT '#', e.g., "1 Mishary Rashid Alafasy ▾")
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier
            .weight(1f, fill = false)
            .clip(QariPillShape)
            .background(MaterialTheme.colorScheme.surface)
            .border(
              width = 1.dp,
              color = noorColors.primaryGold.copy(alpha = 0.52f),
              shape = QariPillShape
            )
            .clickable(onClick = onOpenQariSelector)
            .padding(horizontal = 9.dp, vertical = 5.dp)
            .testTag("qari_selector_pill")
        ) {
          Text(
            text = activeQari.compactDisplayLabel,
            fontFamily = OutfitFontFamily,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurface,
            fontSize = 11.5.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false)
          )
          Spacer(modifier = Modifier.width(2.dp))
          Icon(
            imageVector = Icons.Default.KeyboardArrowDown,
            contentDescription = "Select Reciter",
            tint = noorColors.primaryGold,
            modifier = Modifier.size(16.dp)
          )
        }
      }

      Spacer(modifier = Modifier.height(8.dp))

      // 3-Button Segmented Control: Ayat Once | Ayat Repeat | Ayat Auto-Next
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .clip(SegmentedTrackShape)
          .background(MaterialTheme.colorScheme.surface)
          .border(1.dp, noorColors.cardBorder, SegmentedTrackShape)
          .padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
      ) {
        AyahPlaybackLoopMode.values().forEachIndexed { index, mode ->
          val isSelected = selectedMode == mode
          val icon = when (mode) {
            AyahPlaybackLoopMode.ONCE -> Icons.Default.PlayArrow
            AyahPlaybackLoopMode.REPEAT_ONE -> Icons.Default.RepeatOne
            AyahPlaybackLoopMode.AUTO_NEXT -> Icons.Default.SkipNext
          }
          PlaybackModeSegmentButton(
            label = mode.label,
            icon = icon,
            selected = isSelected,
            onClick = { onSelectMode(mode) },
            modifier = Modifier
              .weight(1f)
              .testTag("modeBtn$index")
          )
        }
      }

      Spacer(modifier = Modifier.height(7.dp))

      // Compact Status Row: active mode description (left) + live repeat counter & 1.0x speed pill (right)
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = selectedMode.description,
          fontFamily = OutfitFontFamily,
          style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
          color = noorColors.mutedText,
          fontSize = 10.5.sp,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier
            .weight(1f)
            .padding(end = 8.dp)
            .testTag("dock_mode_description")
        )

        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
          val isRepeatActive = selectedMode == AyahPlaybackLoopMode.REPEAT_ONE || repeatCount > 0
          if (isRepeatActive) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier
                .clip(StatusPillShape)
                .background(noorColors.badgeBackground)
                .border(1.dp, noorColors.badgeBorder, StatusPillShape)
                .padding(horizontal = 7.dp, vertical = 2.dp)
                .testTag("dock_repeat_counter")
            ) {
              Icon(
                imageVector = Icons.Default.Repeat,
                contentDescription = "Repeat count",
                tint = noorColors.primaryGold,
                modifier = Modifier.size(11.dp)
              )
              Spacer(modifier = Modifier.width(3.dp))
              Text(
                text = "Repeat #$repeatCount",
                fontFamily = OutfitFontFamily,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = if (noorColors.isDark) noorColors.lightGold else noorColors.emeraldAccent,
                fontSize = 10.sp,
                maxLines = 1
              )
            }
          }

          // Interactive Speed Pill (cycles 1.0x -> 0.75x -> 1.25x)
          val isCustomSpeed = playbackSpeed < 0.9f || playbackSpeed > 1.15f
          Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
              .clip(StatusPillShape)
              .background(
                if (isCustomSpeed) noorColors.badgeBackground else MaterialTheme.colorScheme.surface
              )
              .border(
                width = 1.dp,
                color = if (isCustomSpeed) noorColors.primaryGold else noorColors.cardBorder,
                shape = StatusPillShape
              )
              .clickable(onClick = onCycleSpeed)
              .padding(horizontal = 8.dp, vertical = 2.dp)
              .testTag("dock_speed_pill")
          ) {
            Text(
              text = QuranAudioUrls.formatSpeed(playbackSpeed),
              fontFamily = OutfitFontFamily,
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
              color = if (isCustomSpeed) {
                if (noorColors.isDark) noorColors.primaryGold else noorColors.emeraldAccent
              } else {
                MaterialTheme.colorScheme.onSurface
              },
              fontSize = 10.5.sp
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
  icon: ImageVector,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  val noorColors = LocalNoorColors.current

  val bgColor by animateColorAsState(
    targetValue = if (selected) noorColors.emeraldAccent else Color.Transparent,
    animationSpec = tween(160),
    label = "playback_mode_bg"
  )
  val contentColor by animateColorAsState(
    targetValue = if (selected) {
      if (noorColors.isDark) Color(0xFF07130F) else Color.White
    } else {
      MaterialTheme.colorScheme.onSurface
    },
    animationSpec = tween(160),
    label = "playback_mode_content"
  )

  Row(
    modifier = modifier
      .height(32.dp)
      .clip(ModeButtonShape)
      .background(bgColor)
      .clickable(onClick = onClick)
      .padding(horizontal = 4.dp),
    horizontalArrangement = Arrangement.Center,
    verticalAlignment = Alignment.CenterVertically
  ) {
    Icon(
      imageVector = icon,
      contentDescription = label,
      tint = contentColor,
      modifier = Modifier.size(13.dp)
    )
    Spacer(modifier = Modifier.width(3.dp))
    Text(
      text = label,
      fontFamily = OutfitFontFamily,
      style = MaterialTheme.typography.labelSmall.copy(
        fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold
      ),
      color = contentColor,
      fontSize = 10.5.sp,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis
    )
  }
}
