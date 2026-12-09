package com.example.ui.home.components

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.MushafScript
import com.example.ui.theme.IndoPakMushafFontFamily
import com.example.ui.theme.KfgqpcUthmanicFontFamily
import com.example.ui.theme.LocalNoorColors
import com.example.ui.theme.OutfitFontFamily

private val ScriptCardShape = RoundedCornerShape(14.dp)
private val PreviewWellShape = RoundedCornerShape(9.dp)

/**
 * Compact 2-column Mushaf Script Selector Cards (Uthmani & Indo-Pak):
 * - 14.dp corner radius, 7.dp padding
 * - Top inner preview box: 40.dp height, 9.dp radius
 *   - Left: بِسْمِ ٱللَّهِ in Uthmani font (20.sp)
 *   - Right: بِسْمِ اللّٰهِ in Indo-Pak Nastaliq/Naskh font (21.sp, bold)
 * - Single-line compact footer (7.dp top padding) with label (13.sp medium)
 *   and right 20.dp circular radio checkmark badge.
 */
@Composable
fun MushafScriptSwitcher(
  selectedScript: MushafScript,
  onSelectScript: (MushafScript) -> Unit,
  modifier: Modifier = Modifier
) {
  Row(
    modifier = modifier
      .fillMaxWidth()
      .testTag("mushaf_script_switcher"),
    horizontalArrangement = Arrangement.spacedBy(10.dp),
    verticalAlignment = Alignment.Top
  ) {
    CompactScriptCard(
      label = "Uthmani",
      arabicSample = "بِسْمِ ٱللَّهِ",
      sampleFontFamily = KfgqpcUthmanicFontFamily,
      sampleFontSize = 20.sp,
      sampleFontWeight = FontWeight.Normal,
      isSelected = selectedScript == MushafScript.UTHMANI,
      onClick = { onSelectScript(MushafScript.UTHMANI) },
      modifier = Modifier
        .weight(1f)
        .testTag("script_tab_uthmani")
    )

    CompactScriptCard(
      label = "Indo-Pak",
      arabicSample = "بِسْمِ اللّٰهِ",
      sampleFontFamily = IndoPakMushafFontFamily,
      sampleFontSize = 21.sp,
      sampleFontWeight = FontWeight.Bold,
      isSelected = selectedScript == MushafScript.INDOPAK,
      onClick = { onSelectScript(MushafScript.INDOPAK) },
      modifier = Modifier
        .weight(1f)
        .testTag("script_tab_indopak")
    )
  }
}

@Composable
private fun CompactScriptCard(
  label: String,
  arabicSample: String,
  sampleFontFamily: FontFamily,
  sampleFontSize: TextUnit,
  sampleFontWeight: FontWeight,
  isSelected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  val noorColors = LocalNoorColors.current
  val accentColor = if (noorColors.isDark) noorColors.primaryGold else noorColors.emeraldAccent

  val cardBg by animateColorAsState(
    targetValue = if (isSelected && noorColors.isDark) {
      noorColors.primaryGold.copy(alpha = 0.08f)
    } else {
      MaterialTheme.colorScheme.surface
    },
    animationSpec = tween(180),
    label = "script_card_bg"
  )

  val borderColor by animateColorAsState(
    targetValue = if (isSelected) accentColor else noorColors.cardBorder,
    animationSpec = tween(180),
    label = "script_card_border"
  )

  val previewWellBg by animateColorAsState(
    targetValue = when {
      isSelected && noorColors.isDark -> noorColors.homeSubtleSurface
      isSelected -> noorColors.emeraldAccent.copy(alpha = 0.07f)
      else -> noorColors.homeSubtleSurface
    },
    animationSpec = tween(180),
    label = "script_preview_well_bg"
  )

  Column(
    modifier = modifier
      .clip(ScriptCardShape)
      .background(cardBg)
      .border(
        width = if (isSelected) 1.5.dp else 1.dp,
        color = borderColor,
        shape = ScriptCardShape
      )
      .semantics { selected = isSelected }
      .clickable(role = Role.Tab, onClick = onClick)
      .padding(7.dp)
  ) {
    // Top inner preview box (40.dp height, 9.dp radius)
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(40.dp)
          .clip(PreviewWellShape)
          .background(previewWellBg)
          .padding(horizontal = 6.dp),
        contentAlignment = Alignment.Center
      ) {
        Text(
          text = arabicSample,
          fontFamily = sampleFontFamily,
          fontWeight = sampleFontWeight,
          fontSize = sampleFontSize,
          lineHeight = 30.sp,
          color = if (isSelected) {
            if (noorColors.isDark) noorColors.fullAyahArabicText else noorColors.emeraldAccent
          } else {
            noorColors.fullAyahArabicText
          },
          textAlign = TextAlign.Center,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )
      }
    }

    Spacer(modifier = Modifier.height(7.dp))

    // Single-line compact footer: left label (13.sp medium) + right 20.dp circular radio checkmark badge
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 3.dp, vertical = 1.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Text(
        text = label,
        fontFamily = OutfitFontFamily,
        fontSize = 13.sp,
        fontWeight = FontWeight.Medium,
        color = if (isSelected) accentColor else MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.weight(1f)
      )

      Box(
        modifier = Modifier
          .size(20.dp)
          .clip(CircleShape)
          .background(if (isSelected) accentColor else Color.Transparent)
          .border(
            width = 1.5.dp,
            color = if (isSelected) accentColor else noorColors.cardBorder,
            shape = CircleShape
          ),
        contentAlignment = Alignment.Center
      ) {
        if (isSelected) {
          Icon(
            imageVector = Icons.Default.Check,
            contentDescription = "$label Selected",
            tint = if (noorColors.isDark) MaterialTheme.colorScheme.background else Color.White,
            modifier = Modifier.size(13.dp)
          )
        }
      }
    }
  }
}
