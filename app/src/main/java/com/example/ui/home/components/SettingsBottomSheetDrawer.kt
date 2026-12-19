package com.example.ui.home.components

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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.MushafScript
import com.example.model.WordTranslation
import com.example.ui.reader.components.WordCard
import com.example.ui.theme.LocalNoorColors
import com.example.ui.theme.OutfitFontFamily

private val DrawerTopShape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp)
private val PreviewStageShape = RoundedCornerShape(18.dp)
private val SettingRowCardShape = RoundedCornerShape(16.dp)
private val StepperContainerShape = RoundedCornerShape(12.dp)
private val StatusPillShape = RoundedCornerShape(8.dp)

/**
 * Smooth Settings Bottom Sheet Drawer (`border-top-radius: 26.dp`) with backdrop scrim,
 * drag handle, Live 3D Word-Box Preview Card, Arabic Font Size stepper (- / +),
 * Word Transliteration toggle (strictly OFF by default), and Speak English Meaning toggle (OFF by default).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsBottomSheetDrawer(
  arabicFontSize: Float,
  mushafScript: MushafScript,
  showWordTransliteration: Boolean,
  speakEnglishAfterWord: Boolean,
  onDecreaseArabicFont: () -> Unit,
  onIncreaseArabicFont: () -> Unit,
  onToggleWordTransliteration: (Boolean) -> Unit,
  onToggleSpeakEnglishAfterWord: (Boolean) -> Unit,
  onOpenFullSettings: () -> Unit,
  onOpenAboutSourcesLicenses: () -> Unit = {},
  onDismiss: () -> Unit
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  val noorColors = LocalNoorColors.current

  val previewWord = remember {
    WordTranslation(
      id = 1,
      position = 1,
      arabic = "بِسْمِ",
      arabicIndopak = "بِسۡمِ",
      english = "In the name",
      transliteration = "Bis'mi"
    )
  }
  var isPreviewWordActive by remember { mutableStateOf(false) }

  // Exact same live scaling formula used by the Reading Screen Word-by-Word cards
  val previewWordArabicSize = (23f + (arabicFontSize - 32f) * 0.45f).coerceIn(19f, 30f)

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    shape = DrawerTopShape,
    containerColor = MaterialTheme.colorScheme.surface,
    scrimColor = Color.Black.copy(alpha = if (noorColors.isDark) 0.62f else 0.44f),
    dragHandle = {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .padding(top = 12.dp, bottom = 6.dp),
        contentAlignment = Alignment.Center
      ) {
        Box(
          modifier = Modifier
            .width(42.dp)
            .height(4.dp)
            .clip(CircleShape)
            .background(noorColors.mutedText.copy(alpha = 0.38f))
        )
      }
    },
    modifier = Modifier.testTag("settings_bottom_sheet_drawer")
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 20.dp)
        .navigationBarsPadding()
        .padding(bottom = 22.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
      // Sheet Header Row
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Column {
          Text(
            text = "Reading Settings",
            fontFamily = OutfitFontFamily,
            style = MaterialTheme.typography.titleLarge.copy(
              fontWeight = FontWeight.Bold,
              fontSize = 20.sp
            ),
            color = MaterialTheme.colorScheme.onSurface
          )
          Text(
            text = "Changes update live across your Reading Screen",
            fontFamily = OutfitFontFamily,
            style = MaterialTheme.typography.bodySmall,
            color = noorColors.mutedText
          )
        }

        Box(
          modifier = Modifier
            .minimumInteractiveComponentSize()
            .size(36.dp)
            .clip(CircleShape)
            .background(noorColors.homeSubtleSurface)
            .border(1.dp, noorColors.cardBorder, CircleShape)
            .clickable(onClick = onDismiss)
            .testTag("settings_drawer_close_button"),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            imageVector = Icons.Default.Close,
            contentDescription = "Close Settings",
            tint = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.size(18.dp)
          )
        }
      }

      // Live Word-Box Preview Stage (#EFECE3 light / #1A2634 dark)
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .clip(PreviewStageShape)
          .background(noorColors.homeSubtleSurface)
          .border(1.dp, noorColors.cardBorder, PreviewStageShape)
          .padding(horizontal = 16.dp, vertical = 14.dp)
          .testTag("settings_drawer_live_preview"),
        horizontalAlignment = Alignment.CenterHorizontally
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = "LIVE WORD-BOX PREVIEW",
            fontFamily = OutfitFontFamily,
            style = MaterialTheme.typography.labelSmall.copy(
              letterSpacing = 1.1.sp,
              fontWeight = FontWeight.Bold
            ),
            color = noorColors.mutedText,
            fontSize = 10.sp
          )

          Box(
            modifier = Modifier
              .clip(StatusPillShape)
              .background(
                if (showWordTransliteration) {
                  noorColors.primaryGold.copy(alpha = if (noorColors.isDark) 0.18f else 0.16f)
                } else {
                  MaterialTheme.colorScheme.surface
                }
              )
              .border(
                width = 1.dp,
                color = if (showWordTransliteration) noorColors.primaryGold else noorColors.cardBorder,
                shape = StatusPillShape
              )
              .padding(horizontal = 8.dp, vertical = 3.dp)
          ) {
            Text(
              text = if (showWordTransliteration) "Transliteration ON" else "Transliteration OFF",
              fontFamily = OutfitFontFamily,
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
              color = if (showWordTransliteration) {
                if (noorColors.isDark) noorColors.primaryGold else noorColors.emeraldAccent
              } else {
                noorColors.mutedText
              },
              fontSize = 10.5.sp
            )
          }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Live 3D Tactile Word Card (Bis'mi is strictly hidden when showWordTransliteration == false)
        WordCard(
          word = previewWord,
          arabicFontSize = previewWordArabicSize,
          translationFontSize = 11f,
          mushafScript = mushafScript,
          showTransliteration = showWordTransliteration,
          isSelected = isPreviewWordActive,
          onClick = { isPreviewWordActive = !isPreviewWordActive }
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(
          text = if (mushafScript == MushafScript.INDOPAK) {
            "Indo-Pak Script • ${arabicFontSize.toInt()} sp"
          } else {
            "Madinah Uthmani • ${arabicFontSize.toInt()} sp"
          },
          fontFamily = OutfitFontFamily,
          style = MaterialTheme.typography.labelSmall,
          color = noorColors.mutedText,
          fontSize = 11.sp
        )
      }

      // 1. Arabic Font Size Stepper (- / +)
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .clip(SettingRowCardShape)
          .background(MaterialTheme.colorScheme.surface)
          .border(1.dp, noorColors.cardBorder, SettingRowCardShape)
          .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier
            .weight(1f)
            .padding(end = 10.dp)
        ) {
          SettingIconBadge(icon = Icons.Default.FormatSize)
          Spacer(modifier = Modifier.width(12.dp))
          Column {
            Text(
              text = "Arabic Font Size",
              fontFamily = OutfitFontFamily,
              style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
              color = MaterialTheme.colorScheme.onSurface
            )
            Text(
              text = "Updates Ayah & word boxes live",
              fontFamily = OutfitFontFamily,
              style = MaterialTheme.typography.bodySmall,
              color = noorColors.mutedText,
              fontSize = 11.5.sp
            )
          }
        }

        // - / Value / + Stepper Pill
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier
            .clip(StepperContainerShape)
            .background(noorColors.homeSubtleSurface)
            .border(1.dp, noorColors.cardBorder, StepperContainerShape)
            .padding(horizontal = 4.dp, vertical = 3.dp)
        ) {
          val canDecrease = arabicFontSize > 22f
          val canIncrease = arabicFontSize < 44f

          Box(
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .size(34.dp)
              .clip(RoundedCornerShape(9.dp))
              .background(if (canDecrease) MaterialTheme.colorScheme.surface else Color.Transparent)
              .clickable(enabled = canDecrease, onClick = onDecreaseArabicFont)
              .testTag("drawer_font_decrease_button"),
            contentAlignment = Alignment.Center
          ) {
            Icon(
              imageVector = Icons.Default.Remove,
              contentDescription = "Decrease Arabic Font Size",
              tint = if (canDecrease) {
                if (noorColors.isDark) noorColors.primaryGold else noorColors.emeraldAccent
              } else {
                noorColors.mutedText.copy(alpha = 0.4f)
              },
              modifier = Modifier.size(18.dp)
            )
          }

          Text(
            text = "${arabicFontSize.toInt()}",
            fontFamily = OutfitFontFamily,
            style = MaterialTheme.typography.labelLarge.copy(
              fontWeight = FontWeight.Bold,
              fontSize = 14.sp
            ),
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier
              .padding(horizontal = 10.dp)
              .testTag("drawer_font_size_value")
          )

          Box(
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .size(34.dp)
              .clip(RoundedCornerShape(9.dp))
              .background(if (canIncrease) MaterialTheme.colorScheme.surface else Color.Transparent)
              .clickable(enabled = canIncrease, onClick = onIncreaseArabicFont)
              .testTag("drawer_font_increase_button"),
            contentAlignment = Alignment.Center
          ) {
            Icon(
              imageVector = Icons.Default.Add,
              contentDescription = "Increase Arabic Font Size",
              tint = if (canIncrease) {
                if (noorColors.isDark) noorColors.primaryGold else noorColors.emeraldAccent
              } else {
                noorColors.mutedText.copy(alpha = 0.4f)
              },
              modifier = Modifier.size(18.dp)
            )
          }
        }
      }

      // 2. Word Transliteration (Pronunciation) Toggle — OFF by default
      DrawerToggleSettingCard(
        icon = Icons.Default.RecordVoiceOver,
        title = "Word Transliteration (Pronunciation)",
        subtitle = "Show phonetic pronunciation (e.g., Bis'mi) in word boxes",
        checked = showWordTransliteration,
        onCheckedChange = onToggleWordTransliteration,
        switchTestTag = "drawer_transliteration_switch"
      )

      // 3. Speak English Meaning After Word Toggle — OFF by default
      DrawerToggleSettingCard(
        icon = Icons.AutoMirrored.Filled.VolumeUp,
        title = "Speak English Meaning After Word",
        subtitle = "Announce English meaning via TTS after Arabic word audio",
        checked = speakEnglishAfterWord,
        onCheckedChange = onToggleSpeakEnglishAfterWord,
        switchTestTag = "drawer_speak_english_switch"
      )

      // Direct link to About, Sources & Licenses
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .minimumInteractiveComponentSize()
          .clip(SettingRowCardShape)
          .background(MaterialTheme.colorScheme.surface)
          .border(1.dp, noorColors.cardBorder, SettingRowCardShape)
          .clickable {
            onDismiss()
            onOpenAboutSourcesLicenses()
          }
          .padding(horizontal = 14.dp, vertical = 14.dp)
          .testTag("drawer_about_sources_licenses_button"),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          modifier = Modifier.weight(1f)
        ) {
          Icon(
            imageVector = Icons.Default.MenuBook,
            contentDescription = null,
            tint = noorColors.primaryGold,
            modifier = Modifier.size(18.dp)
          )
          Text(
            text = "About, Sources & Licenses",
            fontFamily = OutfitFontFamily,
            style = MaterialTheme.typography.labelLarge.copy(
              fontWeight = FontWeight.SemiBold,
              fontSize = 13.sp
            ),
            color = MaterialTheme.colorScheme.onSurface
          )
        }
        Icon(
          imageVector = Icons.AutoMirrored.Filled.ArrowForward,
          contentDescription = "Open About, Sources & Licenses",
          tint = noorColors.primaryGold,
          modifier = Modifier.size(17.dp)
        )
      }

      // Secondary link to full App Settings & About
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .clip(SettingRowCardShape)
          .background(noorColors.homeSubtleSurface)
          .border(1.dp, noorColors.cardBorder, SettingRowCardShape)
          .clickable {
            onDismiss()
            onOpenFullSettings()
          }
          .padding(horizontal = 14.dp, vertical = 13.dp)
          .testTag("drawer_more_settings_button"),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = "All Settings, Reading Mode & About",
          fontFamily = OutfitFontFamily,
          style = MaterialTheme.typography.labelLarge.copy(
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.sp
          ),
          color = if (noorColors.isDark) noorColors.primaryGold else noorColors.emeraldAccent
        )
        Icon(
          imageVector = Icons.AutoMirrored.Filled.ArrowForward,
          contentDescription = "Open All Settings",
          tint = if (noorColors.isDark) noorColors.primaryGold else noorColors.emeraldAccent,
          modifier = Modifier.size(17.dp)
        )
      }
    }
  }
}

@Composable
private fun DrawerToggleSettingCard(
  icon: ImageVector,
  title: String,
  subtitle: String,
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit,
  switchTestTag: String
) {
  val noorColors = LocalNoorColors.current

  Row(
    modifier = Modifier
      .fillMaxWidth()
      .clip(SettingRowCardShape)
      .background(MaterialTheme.colorScheme.surface)
      .border(1.dp, noorColors.cardBorder, SettingRowCardShape)
      .clickable { onCheckedChange(!checked) }
      .padding(horizontal = 14.dp, vertical = 12.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier
        .weight(1f)
        .padding(end = 12.dp)
    ) {
      SettingIconBadge(icon = icon)
      Spacer(modifier = Modifier.width(12.dp))
      Column {
        Text(
          text = title,
          fontFamily = OutfitFontFamily,
          style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
          color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
          text = subtitle,
          fontFamily = OutfitFontFamily,
          style = MaterialTheme.typography.bodySmall,
          color = noorColors.mutedText,
          fontSize = 11.5.sp
        )
      }
    }

    Switch(
      checked = checked,
      onCheckedChange = onCheckedChange,
      colors = SwitchDefaults.colors(
        checkedThumbColor = if (noorColors.isDark) Color(0xFF0B1117) else Color.White,
        checkedTrackColor = if (noorColors.isDark) noorColors.primaryGold else noorColors.emeraldAccent,
        uncheckedThumbColor = noorColors.mutedText,
        uncheckedTrackColor = noorColors.homeSubtleSurface,
        uncheckedBorderColor = noorColors.cardBorder
      ),
      modifier = Modifier.testTag(switchTestTag)
    )
  }
}

@Composable
private fun SettingIconBadge(icon: ImageVector) {
  val noorColors = LocalNoorColors.current
  Box(
    modifier = Modifier
      .size(36.dp)
      .clip(CircleShape)
      .background(noorColors.homeSubtleSurface),
    contentAlignment = Alignment.Center
  ) {
    Icon(
      imageVector = icon,
      contentDescription = null,
      tint = if (noorColors.isDark) noorColors.primaryGold else noorColors.emeraldAccent,
      modifier = Modifier.size(18.dp)
    )
  }
}
