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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.MushafScript
import com.example.ui.theme.IndoPakMushafFontFamily
import com.example.ui.theme.KfgqpcUthmanicFontFamily
import com.example.ui.theme.LocalNoorColors
import com.example.ui.theme.OutfitFontFamily

private val ScriptCardShape = RoundedCornerShape(18.dp)
private val PreviewWellShape = RoundedCornerShape(12.dp)

/**
 * Visual Dual Script Switcher rendered on the Main Home Screen:
 * Two side-by-side preview cards displaying live Arabic calligraphy samples
 * in official KFGQPCUthmanic and IndoPakMushaf fonts.
 */
@Composable
fun MushafScriptSwitcher(
  selectedScript: MushafScript,
  onSelectScript: (MushafScript) -> Unit,
  modifier: Modifier = Modifier
) {
  val noorColors = LocalNoorColors.current

  Column(
    modifier = modifier
      .fillMaxWidth()
      .testTag("mushaf_script_switcher")
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 2.dp, vertical = 2.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Text(
        text = "MUSHAF SCRIPT",
        fontFamily = OutfitFontFamily,
        style = MaterialTheme.typography.labelSmall.copy(
          letterSpacing = 1.1.sp,
          fontWeight = FontWeight.Bold
        ),
        color = noorColors.mutedText,
        fontSize = 10.5.sp
      )
      Text(
        text = if (selectedScript == MushafScript.INDOPAK) "Indo-Pak Active" else "Madinah Active",
        fontFamily = OutfitFontFamily,
        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
        color = if (noorColors.isDark) noorColors.primaryGold else noorColors.emeraldAccent,
        fontSize = 11.sp
      )
    }

    Spacer(modifier = Modifier.height(6.dp))

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(10.dp),
      verticalAlignment = Alignment.Top
    ) {
      ScriptPreviewCard(
        title = "Madinah",
        subtitle = "Uthmani Hafs",
        arabicSample = "بِسْمِ ٱللَّهِ ٱلرَّحْمَـٰنِ",
        sampleFontFamily = KfgqpcUthmanicFontFamily,
        sampleFontWeight = FontWeight.Normal,
        isSelected = selectedScript == MushafScript.UTHMANI,
        onClick = { onSelectScript(MushafScript.UTHMANI) },
        modifier = Modifier
          .weight(1f)
          .testTag("script_tab_uthmani")
      )

      ScriptPreviewCard(
        title = "Indo-Pak",
        subtitle = "16-Line Mushaf",
        arabicSample = "بِسْمِ اللّٰهِ الرَّحْمٰنِ",
        sampleFontFamily = IndoPakMushafFontFamily,
        sampleFontWeight = FontWeight.Bold,
        isSelected = selectedScript == MushafScript.INDOPAK,
        onClick = { onSelectScript(MushafScript.INDOPAK) },
        modifier = Modifier
          .weight(1f)
          .testTag("script_tab_indopak")
      )
    }
  }
}

@Composable
private fun ScriptPreviewCard(
  title: String,
  subtitle: String,
  arabicSample: String,
  sampleFontFamily: FontFamily,
  sampleFontWeight: FontWeight,
  isSelected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  val noorColors = LocalNoorColors.current
  val accentColor = if (noorColors.isDark) noorColors.primaryGold else noorColors.emeraldAccent

  val cardBg by animateColorAsState(
    targetValue = when {
      isSelected && noorColors.isDark -> noorColors.primaryGold.copy(alpha = 0.08f)
      isSelected -> MaterialTheme.colorScheme.surface
      else -> MaterialTheme.colorScheme.surface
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
      .padding(11.dp)
  ) {
    // Live Arabic Sample Preview Well
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(54.dp)
          .clip(PreviewWellShape)
          .background(previewWellBg)
          .padding(horizontal = 8.dp),
        contentAlignment = Alignment.Center
      ) {
        Text(
          text = arabicSample,
          fontFamily = sampleFontFamily,
          fontWeight = sampleFontWeight,
          fontSize = 19.sp,
          lineHeight = 36.sp,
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

    Spacer(modifier = Modifier.height(9.dp))

    // Label + Active Check Indicator
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = title,
          fontFamily = OutfitFontFamily,
          style = MaterialTheme.typography.labelLarge.copy(
            fontWeight = FontWeight.Bold,
            fontSize = 13.5.sp
          ),
          color = if (isSelected) accentColor else MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )
        Text(
          text = subtitle,
          fontFamily = OutfitFontFamily,
          style = MaterialTheme.typography.labelSmall,
          color = noorColors.mutedText,
          fontSize = 10.5.sp,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )
      }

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
            contentDescription = "$title Selected",
            tint = if (noorColors.isDark) Color(0xFF0B1117) else Color.White,
            modifier = Modifier.size(13.dp)
          )
        }
      }
    }
  }
}
