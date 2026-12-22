package com.example.ui.settings

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.ViewStream
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.audio.QuranAudioUrls
import com.example.data.repository.PreferencesRepository
import com.example.model.MushafScript
import com.example.model.ReadingMode
import com.example.model.ThemeMode
import com.example.model.WordTranslation
import com.example.ui.reader.components.WordCard
import com.example.ui.theme.LocalNoorColors
import com.example.ui.theme.MerriweatherFontFamily
import com.example.ui.theme.lineHeightMultiplier
import com.example.ui.theme.quranFontFamily
import com.example.ui.theme.quranFontWeight

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
  preferencesRepository: PreferencesRepository,
  onNavigateBack: () -> Unit,
  onOpenAbout: () -> Unit,
  onOpenAboutSourcesLicenses: () -> Unit = {},
  modifier: Modifier = Modifier
) {
  BackHandler {
    onNavigateBack()
  }

  val appTheme by preferencesRepository.appTheme.collectAsStateWithLifecycle()
  val themeMode by preferencesRepository.themeMode.collectAsStateWithLifecycle()
  val readingMode by preferencesRepository.readingMode.collectAsStateWithLifecycle()
  val arabicFontSize by preferencesRepository.arabicFontSize.collectAsStateWithLifecycle()
  val translationFontSize by preferencesRepository.translationFontSize.collectAsStateWithLifecycle()
  val autoScrollSpeed by preferencesRepository.autoScrollSpeed.collectAsStateWithLifecycle()
  val mushafScript by preferencesRepository.mushafScript.collectAsStateWithLifecycle()
  val showWordTransliteration by preferencesRepository.showWordTransliteration.collectAsStateWithLifecycle()
  val speakEnglishAfterWord by preferencesRepository.speakEnglishAfterWord.collectAsStateWithLifecycle()
  val audioPlaybackSpeed by preferencesRepository.audioPlaybackSpeed.collectAsStateWithLifecycle()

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
  var previewWordSelected by remember { mutableStateOf(false) }

  val noorColors = LocalNoorColors.current

  Scaffold(
    containerColor = MaterialTheme.colorScheme.background,
    topBar = {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .background(noorColors.topBarBrush)
      ) {
        TopAppBar(
          title = {
            Text(
              text = "Settings",
              style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
              color = MaterialTheme.colorScheme.onSurface
            )
          },
          navigationIcon = {
            IconButton(
              onClick = onNavigateBack,
              modifier = Modifier.testTag("settings_back_button")
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                tint = MaterialTheme.colorScheme.onSurface
              )
            }
          },
          colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Color.Transparent
          )
        )
        if (noorColors.isDark) {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .height(1.dp)
              .background(noorColors.cardBorder)
          )
        }
      }
    },
    modifier = modifier
  ) { innerPadding ->
    Column(
      modifier = Modifier
        .fillMaxSize()
        .background(MaterialTheme.colorScheme.background)
        .padding(innerPadding)
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 16.dp, vertical = 16.dp),
      verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
      // Theme Preference Card (6-Theme System: 3 Light + 3 Dark)
      SettingsGroup(
        title = "APPEARANCE • 6 THEMES",
        icon = Icons.Default.LightMode
      ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          com.example.model.AppTheme.entries.chunked(2).forEach { rowThemes ->
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              rowThemes.forEach { theme ->
                FilterChip(
                  selected = appTheme == theme,
                  onClick = { preferencesRepository.setAppTheme(theme) },
                  label = {
                    Text(
                      text = "${theme.index}. ${theme.displayName}",
                      maxLines = 1
                    )
                  },
                  colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                  ),
                  modifier = Modifier
                    .weight(1f)
                    .testTag("theme_chip_${theme.index}")
                )
              }
            }
          }
        }
      }

      // Reading Mode Preference Card
      SettingsGroup(
        title = "DEFAULT READING MODE",
        icon = Icons.Default.ViewStream
      ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          com.example.ui.reader.components.ReadingModeSegmentedToggle(
            selectedMode = readingMode,
            onModeSelected = { mode -> preferencesRepository.setReadingMode(mode) }
          )
          Text(
            text = if (readingMode == ReadingMode.CONTINUOUS) {
              "Continuous Scroll: Smooth vertical scrolling through all ayahs with word cards and auto-scroll."
            } else {
              "Page-Turn / Swipe: Authentic Arabic Mushaf reading. Swipe from Left to Right to turn forward to next Ayah."
            },
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
      }

      // Word Transliteration (Pronunciation) + Live Preview Card
      SettingsGroup(
        title = "WORD TRANSLITERATION",
        icon = Icons.Default.RecordVoiceOver
      ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            Column(
              modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp)
            ) {
              Text(
                text = "Word Transliteration (Pronunciation)",
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface
              )
              Spacer(modifier = Modifier.height(2.dp))
              Text(
                text = "Show phonetic pronunciation (e.g., Bis'mi) inside each word card.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
            }
            Switch(
              checked = showWordTransliteration,
              onCheckedChange = { preferencesRepository.setShowWordTransliteration(it) },
              colors = SwitchDefaults.colors(
                checkedThumbColor = if (noorColors.isDark) noorColors.outerContainerStart else MaterialTheme.colorScheme.onPrimary,
                checkedTrackColor = if (noorColors.isDark) noorColors.primaryGold else MaterialTheme.colorScheme.primary
              ),
              modifier = Modifier.testTag("settings_transliteration_switch")
            )
          }

          // Live Preview Box directly below the toggle
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(12.dp))
              .background(
                if (noorColors.isDark) noorColors.innerCardBackground.copy(alpha = 0.7f)
                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
              )
              .border(
                width = 1.dp,
                color = noorColors.cardBorder,
                shape = RoundedCornerShape(12.dp)
              )
              .padding(horizontal = 14.dp, vertical = 12.dp)
              .testTag("settings_transliteration_preview"),
            horizontalAlignment = Alignment.CenterHorizontally
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Text(
                text = "LIVE PREVIEW",
                style = MaterialTheme.typography.labelSmall.copy(
                  letterSpacing = 1.sp,
                  fontWeight = FontWeight.Bold
                ),
                color = noorColors.mutedText
              )
              Box(
                modifier = Modifier
                  .clip(RoundedCornerShape(6.dp))
                  .background(noorColors.badgeBackground)
                  .border(1.dp, noorColors.badgeBorder, RoundedCornerShape(6.dp))
                  .padding(horizontal = 8.dp, vertical = 2.dp)
              ) {
                Text(
                  text = if (showWordTransliteration) "Transliteration ON" else "Transliteration OFF",
                  style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                  color = noorColors.badgeText
                )
              }
            }

            Spacer(modifier = Modifier.height(12.dp))

            WordCard(
              word = previewWord,
              arabicFontSize = (23f + (arabicFontSize - 32f) * 0.45f).coerceIn(19f, 30f),
              translationFontSize = 11f,
              mushafScript = mushafScript,
              showTransliteration = showWordTransliteration,
              isSelected = previewWordSelected,
              onClick = { previewWordSelected = !previewWordSelected }
            )
          }
        }
      }

      // Audio & Recitation Card (Speak English Meaning After Word + Default Speed)
      SettingsGroup(
        title = "AUDIO & RECITATION",
        icon = Icons.AutoMirrored.Filled.VolumeUp
      ) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            Column(
              modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp)
            ) {
              Text(
                text = "Speak English Meaning After Word",
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface
              )
              Spacer(modifier = Modifier.height(2.dp))
              Text(
                text = "Use Text-to-Speech to announce the English meaning right after a tapped Arabic word finishes.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
            }
            Switch(
              checked = speakEnglishAfterWord,
              onCheckedChange = { preferencesRepository.setSpeakEnglishAfterWord(it) },
              colors = SwitchDefaults.colors(
                checkedThumbColor = if (noorColors.isDark) noorColors.outerContainerStart else MaterialTheme.colorScheme.onPrimary,
                checkedTrackColor = if (noorColors.isDark) noorColors.primaryGold else MaterialTheme.colorScheme.primary
              ),
              modifier = Modifier.testTag("settings_speak_english_switch")
            )
          }

          Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
              text = "Default Recitation Speed",
              style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
              color = MaterialTheme.colorScheme.onSurface
            )
            Column(
              modifier = Modifier.fillMaxWidth(),
              verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
              QuranAudioUrls.SUPPORTED_SPEEDS.chunked(3).forEach { speedRow ->
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                  speedRow.forEach { speed ->
                    val isSelected = kotlin.math.abs(audioPlaybackSpeed - speed) < 0.05f
                    FilterChip(
                      selected = isSelected,
                      onClick = { preferencesRepository.setAudioPlaybackSpeed(speed) },
                      label = { Text(QuranAudioUrls.formatSpeed(speed)) },
                      colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                      ),
                      modifier = Modifier
                        .weight(1f)
                        .testTag("settings_speed_chip_${QuranAudioUrls.formatSpeed(speed)}")
                    )
                  }
                }
              }
            }
          }
        }
      }

      // Typography Sizing Card
      SettingsGroup(
        title = "TYPOGRAPHY & SIZING",
        icon = Icons.Default.FormatSize
      ) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
          // Arabic Size
          Column {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween
            ) {
              Text(
                text = "Arabic Quran Text",
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface
              )
              Text(
                text = "${arabicFontSize.toInt()} sp",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary
              )
            }
            Slider(
              value = arabicFontSize,
              onValueChange = { preferencesRepository.setArabicFontSize(it) },
              valueRange = 20f..44f,
              modifier = Modifier.testTag("settings_arabic_slider")
            )
            // Live Preview
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(if (noorColors.isDark) noorColors.innerCardBackground else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                .then(
                  if (noorColors.isDark) {
                    Modifier.border(1.dp, noorColors.cardBorder, RoundedCornerShape(8.dp))
                  } else {
                    Modifier
                  }
                )
                .padding(8.dp),
              contentAlignment = Alignment.Center
            ) {
              Text(
                text = if (mushafScript == MushafScript.INDOPAK) {
                  "بِسۡمِ اللهِ الرَّحۡمٰنِ الرَّحِيۡمِ"
                } else {
                  "بِسْمِ ٱللَّهِ ٱلرَّحْمَـٰنِ ٱلرَّحِيمِ"
                },
                fontFamily = mushafScript.quranFontFamily(),
                fontWeight = mushafScript.quranFontWeight(),
                fontSize = arabicFontSize.sp,
                lineHeight = (arabicFontSize * mushafScript.lineHeightMultiplier()).sp,
                color = if (noorColors.isDark) noorColors.fullAyahArabicText else MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center
              )
            }
          }

          // Translation Size
          Column {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween
            ) {
              Text(
                text = "English Translation Size",
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface
              )
              Text(
                text = "${translationFontSize.toInt()} sp",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary
              )
            }
            Slider(
              value = translationFontSize,
              onValueChange = { preferencesRepository.setTranslationFontSize(it) },
              valueRange = 12f..26f,
              modifier = Modifier.testTag("settings_trans_slider")
            )
            // Live Preview for Translation
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(if (noorColors.isDark) noorColors.innerCardBackground else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                .then(
                  if (noorColors.isDark) {
                    Modifier.border(1.dp, noorColors.cardBorder, RoundedCornerShape(8.dp))
                  } else {
                    Modifier
                  }
                )
                .padding(8.dp),
              contentAlignment = Alignment.Center
            ) {
              Text(
                text = "In the name of Allah, the Entirely Merciful, the Especially Merciful.",
                fontFamily = MerriweatherFontFamily,
                fontSize = translationFontSize.sp,
                lineHeight = (translationFontSize * 1.55f).sp,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
              )
            }
          }
        }
      }

      // Auto Scroll Default Speed
      SettingsGroup(
        title = "AUTO-SCROLL SPEED",
        icon = Icons.Default.Speed
      ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            Text(
              text = "Default Scrolling Pace",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurface
            )
            Text(
              text = "${autoScrollSpeed.toInt()}x • ${
                when (autoScrollSpeed.toInt()) {
                  1 -> "Gentle"
                  2 -> "Relaxed"
                  3 -> "Moderate"
                  4 -> "Brisk"
                  else -> "Fast"
                }
              }",
              style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
              color = MaterialTheme.colorScheme.secondary
            )
          }
          Slider(
            value = autoScrollSpeed.coerceIn(1.0f, 5.0f),
            onValueChange = { preferencesRepository.setAutoScrollSpeed(it) },
            valueRange = 1.0f..5.0f,
            steps = 3,
            modifier = Modifier.testTag("settings_auto_scroll_slider")
          )
        }
      }

      // About & Brand Card
      SettingsGroup(
        title = "ABOUT QURAN BY WORD ENGLISH",
        icon = Icons.Default.Info
      ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Text(
            text = "Quran by Word English — Read. Understand. Reflect.",
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface
          )
          Text(
            text = "Complete 114 Surahs and 30 Juz with authentic Uthmani text, word-by-word breakdowns, Sahih International translation, and 100% offline access.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(12.dp))
              .background(noorColors.homeSubtleSurface)
              .border(1.dp, noorColors.cardBorder, RoundedCornerShape(12.dp))
              .clickable(onClick = onOpenAboutSourcesLicenses)
              .padding(horizontal = 14.dp, vertical = 14.dp)
              .testTag("open_about_sources_licenses_button"),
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
              Column {
                Text(
                  text = "About, Sources & Licenses",
                  style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                  color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                  text = "Quran data, audio reciters, open-source fonts & privacy",
                  style = MaterialTheme.typography.bodySmall,
                  color = noorColors.mutedText,
                  fontSize = 11.sp
                )
              }
            }
            Icon(
              imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
              contentDescription = "Open About, Sources & Licenses",
              tint = noorColors.primaryGold,
              modifier = Modifier.size(20.dp)
            )
          }

          androidx.compose.material3.OutlinedButton(
            onClick = onOpenAbout,
            modifier = Modifier.fillMaxWidth().testTag("open_about_button")
          ) {
            Text("View Brand Identity, Features & Icon Quality Check")
          }
        }
      }

      Spacer(modifier = Modifier.height(24.dp))
    }
  }
}

@Composable
private fun SettingsGroup(
  title: String,
  icon: ImageVector,
  modifier: Modifier = Modifier,
  content: @Composable () -> Unit
) {
  val noorColors = LocalNoorColors.current

  Card(
    modifier = modifier.fillMaxWidth(),
    colors = CardDefaults.cardColors(
      containerColor = if (noorColors.isDark) noorColors.outerContainerStart else MaterialTheme.colorScheme.surface
    ),
    shape = RoundedCornerShape(18.dp),
    elevation = CardDefaults.cardElevation(defaultElevation = if (noorColors.isDark) 0.dp else 1.dp)
  ) {
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .then(
          if (noorColors.isDark) Modifier.background(noorColors.outerContainerBrush) else Modifier
        )
        .border(
          width = 1.dp,
          color = noorColors.cardBorder,
          shape = RoundedCornerShape(18.dp)
        )
        .padding(16.dp)
    ) {
      Column(modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.size(16.dp)
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = title,
            style = MaterialTheme.typography.labelSmall.copy(
              letterSpacing = 1.1.sp,
              fontWeight = FontWeight.Bold
            ),
            color = MaterialTheme.colorScheme.secondary
          )
        }

        Spacer(modifier = Modifier.height(12.dp))

        content()
      }
    }
  }
}
