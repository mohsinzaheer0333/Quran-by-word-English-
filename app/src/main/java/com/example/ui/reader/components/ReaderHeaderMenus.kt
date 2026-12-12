package com.example.ui.reader.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.reader.ReaderTextCatalog
import com.example.ui.reader.ReaderTextLanguage
import com.example.ui.reader.TafsirBook
import com.example.ui.reader.TranslationBook
import com.example.ui.theme.LocalNoorColors
import java.util.Locale
import kotlin.math.roundToInt

private val PopoverShape = RoundedCornerShape(16.dp)
private val PopoverItemShape = RoundedCornerShape(11.dp)
private val SmallPillShape = RoundedCornerShape(7.dp)

/**
 * Clean `Aa` Zoom Popover Slider (`80%` to `135%`, step `5%`, with `−`, `+`, and `Reset`)
 * that dynamically scales Arabic Mushaf text, Word-by-Word cells, Translation, and Tafseer text.
 */
@Composable
fun ReaderZoomPopoverDialog(
  pageScale: Float,
  onScaleChange: (Float) -> Unit,
  onReset: () -> Unit,
  onDismiss: () -> Unit
) {
  val noorColors = LocalNoorColors.current
  val accentColor = if (noorColors.isDark) noorColors.primaryGold else noorColors.emeraldAccent
  val scalePercent = (pageScale * 100f).roundToInt().coerceIn(80, 135)

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false)
  ) {
    Surface(
      shape = PopoverShape,
      color = MaterialTheme.colorScheme.surface,
      shadowElevation = 8.dp,
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 24.dp)
        .border(1.dp, noorColors.cardBorder, PopoverShape)
        .testTag("reader_zoom_popover")
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        // Header: "Text Size (Aa)" + Percentage + Reset + Close
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            Text(
              text = "Text Size",
              fontFamily = FontFamily.SansSerif,
              fontSize = 14.sp,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurface
            )
            Box(
              modifier = Modifier
                .clip(SmallPillShape)
                .background(noorColors.badgeBackground)
                .border(1.dp, noorColors.badgeBorder, SmallPillShape)
                .padding(horizontal = 7.dp, vertical = 2.dp)
            ) {
              Text(
                text = String.format(Locale.US, "%d%%", scalePercent),
                fontFamily = FontFamily.SansSerif,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Bold,
                color = accentColor,
                modifier = Modifier.testTag("zoom_percent_label")
              )
            }
          }

          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
          ) {
            Box(
              modifier = Modifier
                .clip(SmallPillShape)
                .background(noorColors.homeSubtleSurface)
                .border(1.dp, noorColors.cardBorder, SmallPillShape)
                .clickable(onClick = onReset)
                .padding(horizontal = 9.dp, vertical = 4.dp)
                .testTag("zoom_reset_button")
            ) {
              Text(
                text = "Reset",
                fontFamily = FontFamily.SansSerif,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
              )
            }

            Box(
              modifier = Modifier
                .size(26.dp)
                .clip(CircleShape)
                .background(noorColors.homeSubtleSurface)
                .clickable(onClick = onDismiss),
              contentAlignment = Alignment.Center
            ) {
              Icon(
                imageVector = Icons.Default.Close,
                contentDescription = "Close Zoom",
                tint = noorColors.mutedText,
                modifier = Modifier.size(14.dp)
              )
            }
          }
        }

        // Controls: `−` button, 80%–135% (5% step) slider, `+` button
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          val canDecrease = scalePercent > 80
          Box(
            modifier = Modifier
              .size(32.dp)
              .clip(CircleShape)
              .background(noorColors.homeSubtleSurface)
              .border(1.dp, noorColors.cardBorder, CircleShape)
              .clickable(enabled = canDecrease) {
                onScaleChange(((scalePercent - 5).coerceAtLeast(80)) / 100f)
              }
              .testTag("zoom_minus_button"),
            contentAlignment = Alignment.Center
          ) {
            Icon(
              imageVector = Icons.Default.Remove,
              contentDescription = "Decrease text size",
              tint = if (canDecrease) MaterialTheme.colorScheme.onSurface else noorColors.mutedText.copy(alpha = 0.35f),
              modifier = Modifier.size(16.dp)
            )
          }

          Slider(
            value = pageScale.coerceIn(0.80f, 1.35f),
            onValueChange = { raw ->
              val snappedPercent = (raw * 100f / 5f).roundToInt() * 5
              onScaleChange(snappedPercent.coerceIn(80, 135) / 100f)
            },
            valueRange = 0.80f..1.35f,
            steps = 10, // 80, 85, 90, 95, 100, 105, 110, 115, 120, 125, 130, 135 (11 intervals => 10 interior steps)
            colors = SliderDefaults.colors(
              thumbColor = accentColor,
              activeTrackColor = accentColor,
              inactiveTrackColor = noorColors.cardBorder
            ),
            modifier = Modifier
              .weight(1f)
              .testTag("zoom_slider")
          )

          val canIncrease = scalePercent < 135
          Box(
            modifier = Modifier
              .size(32.dp)
              .clip(CircleShape)
              .background(noorColors.homeSubtleSurface)
              .border(1.dp, noorColors.cardBorder, CircleShape)
              .clickable(enabled = canIncrease) {
                onScaleChange(((scalePercent + 5).coerceAtMost(135)) / 100f)
              }
              .testTag("zoom_plus_button"),
            contentAlignment = Alignment.Center
          ) {
            Icon(
              imageVector = Icons.Default.Add,
              contentDescription = "Increase text size",
              tint = if (canIncrease) MaterialTheme.colorScheme.onSurface else noorColors.mutedText.copy(alpha = 0.35f),
              modifier = Modifier.size(16.dp)
            )
          }
        }

        Text(
          text = "Scales Arabic Mushaf, Word-by-Word cards, Translation, and Tafseer (80% – 135%).",
          fontFamily = FontFamily.SansSerif,
          fontSize = 11.sp,
          color = noorColors.mutedText
        )
      }
    }
  }
}

/**
 * 2-Step Cascading Menu for `Tafseer ▸`:
 * - Step 1: Select language (`Arabic`, `English`, `Urdu`) + Show/Hide Tafseer toggle
 * - Step 2: Select Tafsir book for that language
 */
@Composable
fun TafseerCascadingMenuDialog(
  selectedBook: TafsirBook,
  isTafsirVisible: Boolean,
  onToggleTafsirVisible: (Boolean) -> Unit,
  onSelectBook: (TafsirBook) -> Unit,
  onDismiss: () -> Unit
) {
  var selectedLanguageStep by remember { mutableStateOf<ReaderTextLanguage?>(null) }

  CascadingMenuShell(
    title = "Tafseer",
    stepLanguage = selectedLanguageStep,
    onBackToLanguages = { selectedLanguageStep = null },
    onDismiss = onDismiss,
    testTag = "tafseer_cascading_menu",
    headerExtra = {
      val noorColors = LocalNoorColors.current
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .clip(PopoverItemShape)
          .background(noorColors.homeSubtleSurface)
          .border(1.dp, noorColors.cardBorder, PopoverItemShape)
          .padding(horizontal = 12.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "Show Tafseer on Ayahs",
            fontFamily = FontFamily.SansSerif,
            fontSize = 12.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface
          )
          Text(
            text = selectedBook.name,
            fontFamily = FontFamily.SansSerif,
            fontSize = 11.sp,
            color = noorColors.mutedText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
        }
        Switch(
          checked = isTafsirVisible,
          onCheckedChange = onToggleTafsirVisible,
          colors = SwitchDefaults.colors(
            checkedThumbColor = if (noorColors.isDark) MaterialTheme.colorScheme.background else Color.White,
            checkedTrackColor = if (noorColors.isDark) noorColors.primaryGold else noorColors.emeraldAccent
          ),
          modifier = Modifier.testTag("tafseer_visibility_switch")
        )
      }
    }
  ) { activeLang ->
    if (activeLang == null) {
      Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
        ReaderTextCatalog.TAFSIR_LANGUAGE_ORDER.forEach { lang ->
          val booksCount = ReaderTextCatalog.tafsirsForLanguage(lang).size
          CascadingLanguageRow(
            language = lang,
            booksCount = booksCount,
            isActiveLanguage = selectedBook.language == lang,
            onClick = { selectedLanguageStep = lang },
            testTag = "tafseer_lang_${lang.badge.lowercase()}"
          )
        }
      }
    } else {
      val books = ReaderTextCatalog.tafsirsForLanguage(activeLang)
      Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
        books.forEach { book ->
          CascadingBookRow(
            title = book.name,
            subtitle = book.subtitle,
            isRtl = book.language.isRtl,
            isSelected = selectedBook.id == book.id && isTafsirVisible,
            onClick = {
              onSelectBook(book)
              onDismiss()
            },
            testTag = "tafseer_book_${book.id}"
          )
        }
      }
    }
  }
}

/**
 * 2-Step Cascading Menu for `Translation ▸`:
 * - Step 1: Select language (`English`, `Urdu`, `Arabic`)
 * - Step 2: Select Translation book for that language
 */
@Composable
fun TranslationCascadingMenuDialog(
  selectedBook: TranslationBook,
  onSelectBook: (TranslationBook) -> Unit,
  onDismiss: () -> Unit
) {
  var selectedLanguageStep by remember { mutableStateOf<ReaderTextLanguage?>(null) }

  CascadingMenuShell(
    title = "Translation",
    stepLanguage = selectedLanguageStep,
    onBackToLanguages = { selectedLanguageStep = null },
    onDismiss = onDismiss,
    testTag = "translation_cascading_menu"
  ) { activeLang ->
    if (activeLang == null) {
      Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
        ReaderTextCatalog.TRANSLATION_LANGUAGE_ORDER.forEach { lang ->
          val booksCount = ReaderTextCatalog.translationsForLanguage(lang).size
          CascadingLanguageRow(
            language = lang,
            booksCount = booksCount,
            isActiveLanguage = selectedBook.language == lang,
            onClick = { selectedLanguageStep = lang },
            testTag = "translation_lang_${lang.badge.lowercase()}"
          )
        }
      }
    } else {
      val books = ReaderTextCatalog.translationsForLanguage(activeLang)
      Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
        books.forEach { book ->
          CascadingBookRow(
            title = book.name,
            subtitle = book.subtitle,
            isRtl = book.language.isRtl,
            isSelected = selectedBook.id == book.id,
            onClick = {
              onSelectBook(book)
              onDismiss()
            },
            testTag = "translation_book_${book.id}"
          )
        }
      }
    }
  }
}

@Composable
private fun CascadingMenuShell(
  title: String,
  stepLanguage: ReaderTextLanguage?,
  onBackToLanguages: () -> Unit,
  onDismiss: () -> Unit,
  testTag: String,
  headerExtra: (@Composable () -> Unit)? = null,
  content: @Composable (ReaderTextLanguage?) -> Unit
) {
  val noorColors = LocalNoorColors.current

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false)
  ) {
    Surface(
      shape = PopoverShape,
      color = MaterialTheme.colorScheme.surface,
      shadowElevation = 8.dp,
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 24.dp)
        .border(1.dp, noorColors.cardBorder, PopoverShape)
        .testTag(testTag)
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 14.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        // Header bar with Back arrow on Step 2
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
          ) {
            if (stepLanguage != null) {
              Box(
                modifier = Modifier
                  .size(28.dp)
                  .clip(CircleShape)
                  .background(noorColors.homeSubtleSurface)
                  .clickable(onClick = onBackToLanguages)
                  .testTag("${testTag}_back"),
                contentAlignment = Alignment.Center
              ) {
                Icon(
                  imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                  contentDescription = "Back to Languages",
                  tint = MaterialTheme.colorScheme.onSurface,
                  modifier = Modifier.size(15.dp)
                )
              }
            }
            Column {
              Text(
                text = if (stepLanguage == null) "$title • Select Language" else "$title • ${stepLanguage.displayName}",
                fontFamily = FontFamily.SansSerif,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
              )
              Text(
                text = if (stepLanguage == null) "Step 1 of 2" else "Step 2 of 2 — Choose Book",
                fontFamily = FontFamily.SansSerif,
                fontSize = 10.5.sp,
                color = noorColors.mutedText
              )
            }
          }

          Box(
            modifier = Modifier
              .size(26.dp)
              .clip(CircleShape)
              .background(noorColors.homeSubtleSurface)
              .clickable(onClick = onDismiss),
            contentAlignment = Alignment.Center
          ) {
            Icon(
              imageVector = Icons.Default.Close,
              contentDescription = "Close",
              tint = noorColors.mutedText,
              modifier = Modifier.size(14.dp)
            )
          }
        }

        if (headerExtra != null && stepLanguage == null) {
          headerExtra()
        }

        AnimatedContent(
          targetState = stepLanguage,
          transitionSpec = {
            fadeIn(tween(150)) togetherWith fadeOut(tween(120))
          },
          label = "cascading_menu_step"
        ) { activeLang ->
          content(activeLang)
        }
      }
    }
  }
}

@Composable
private fun CascadingLanguageRow(
  language: ReaderTextLanguage,
  booksCount: Int,
  isActiveLanguage: Boolean,
  onClick: () -> Unit,
  testTag: String
) {
  val noorColors = LocalNoorColors.current
  val accentColor = if (noorColors.isDark) noorColors.primaryGold else noorColors.emeraldAccent

  Row(
    modifier = Modifier
      .fillMaxWidth()
      .clip(PopoverItemShape)
      .background(if (isActiveLanguage) noorColors.badgeBackground else noorColors.homeSubtleSurface)
      .border(
        width = 1.dp,
        color = if (isActiveLanguage) accentColor else noorColors.cardBorder,
        shape = PopoverItemShape
      )
      .clickable(onClick = onClick)
      .padding(horizontal = 12.dp, vertical = 11.dp)
      .testTag(testTag),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      Box(
        modifier = Modifier
          .clip(SmallPillShape)
          .background(if (isActiveLanguage) accentColor else MaterialTheme.colorScheme.surface)
          .border(1.dp, if (isActiveLanguage) accentColor else noorColors.cardBorder, SmallPillShape)
          .padding(horizontal = 7.dp, vertical = 3.dp)
      ) {
        Text(
          text = language.badge,
          fontFamily = FontFamily.SansSerif,
          fontSize = 10.5.sp,
          fontWeight = FontWeight.Bold,
          color = if (isActiveLanguage) {
            if (noorColors.isDark) MaterialTheme.colorScheme.background else Color.White
          } else {
            MaterialTheme.colorScheme.onSurface
          }
        )
      }

      Column {
        Text(
          text = language.displayName,
          fontFamily = FontFamily.SansSerif,
          fontSize = 13.5.sp,
          fontWeight = FontWeight.SemiBold,
          color = MaterialTheme.colorScheme.onSurface
        )
        Text(
          text = String.format(Locale.US, "%d available", booksCount),
          fontFamily = FontFamily.SansSerif,
          fontSize = 11.sp,
          color = noorColors.mutedText
        )
      }
    }

    Icon(
      imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
      contentDescription = "Choose ${language.displayName} books",
      tint = if (isActiveLanguage) accentColor else noorColors.mutedText,
      modifier = Modifier.size(18.dp)
    )
  }
}

@Composable
private fun CascadingBookRow(
  title: String,
  subtitle: String,
  isRtl: Boolean,
  isSelected: Boolean,
  onClick: () -> Unit,
  testTag: String
) {
  val noorColors = LocalNoorColors.current
  val accentColor = if (noorColors.isDark) noorColors.primaryGold else noorColors.emeraldAccent

  Row(
    modifier = Modifier
      .fillMaxWidth()
      .clip(PopoverItemShape)
      .background(if (isSelected) noorColors.badgeBackground else noorColors.homeSubtleSurface)
      .border(
        width = 1.dp,
        color = if (isSelected) accentColor else noorColors.cardBorder,
        shape = PopoverItemShape
      )
      .clickable(onClick = onClick)
      .padding(horizontal = 12.dp, vertical = 10.dp)
      .testTag(testTag),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically
  ) {
    CompositionLocalProvider(
      LocalLayoutDirection provides if (isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
    ) {
      Column(
        modifier = Modifier
          .weight(1f)
          .padding(end = 8.dp)
      ) {
        Text(
          text = title,
          fontFamily = FontFamily.SansSerif,
          fontSize = if (isRtl) 15.sp else 13.5.sp,
          fontWeight = FontWeight.Bold,
          color = if (isSelected) accentColor else MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
          text = subtitle,
          fontFamily = FontFamily.SansSerif,
          fontSize = 11.sp,
          color = noorColors.mutedText,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )
      }
    }

    Box(
      modifier = Modifier
        .size(20.dp)
        .clip(CircleShape)
        .background(if (isSelected) accentColor else Color.Transparent)
        .border(1.5.dp, if (isSelected) accentColor else noorColors.cardBorder, CircleShape),
      contentAlignment = Alignment.Center
    ) {
      if (isSelected) {
        Icon(
          imageVector = Icons.Default.Check,
          contentDescription = "Selected",
          tint = if (noorColors.isDark) MaterialTheme.colorScheme.background else Color.White,
          modifier = Modifier.size(13.dp)
        )
      }
    }
  }
}
