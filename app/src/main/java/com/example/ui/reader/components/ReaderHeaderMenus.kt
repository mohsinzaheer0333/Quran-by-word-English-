package com.example.ui.reader.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.repository.CatalogRepository
import com.example.data.repository.CatalogSnapshot
import com.example.ui.reader.QariDropdownEntry
import com.example.ui.reader.ReaderTextCatalog
import com.example.ui.reader.ReaderTextLanguage
import com.example.ui.reader.TafsirBook
import com.example.ui.reader.TranslationBook
import com.example.ui.theme.LocalNoorColors
import com.example.ui.theme.LocalUrduFontFamily
import com.example.ui.theme.NotoNaskhArabicFontFamily
import com.example.ui.theme.UrduFontManager
import com.example.ui.theme.UrduPlatformTextStyle
import java.util.Locale
import kotlin.math.roundToInt

private val FlyoutShape = RoundedCornerShape(6.dp)
private val PopupCloseBtnShape = RoundedCornerShape(5.dp)
private val Style4EGold = Color(0xFFB6862C)
private val Style4EGoldInkLight = Color(0xFF7A5410)
private val FlyoutHeaderWarmLight = Color(0xFFFAF9F5)
private val FlyoutActiveRowBgLight = Color(0xFFFFFBF0)

/**
 * Clean `Aa` Zoom Popover (`winZoom`, `214.dp` wide, `80%`–`135%`, step `5%`, `24.dp` `−`/`+`, `Reset`).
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
      shape = RoundedCornerShape(12.dp),
      color = MaterialTheme.colorScheme.surface,
      shadowElevation = 8.dp,
      modifier = Modifier
        .width(214.dp)
        .border(1.dp, noorColors.cardBorder, RoundedCornerShape(12.dp))
        .testTag("reader_zoom_popover")
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 11.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
          ) {
            Text(
              text = "Text Size",
              fontFamily = FontFamily.SansSerif,
              fontSize = 11.5.sp,
              fontWeight = FontWeight.SemiBold,
              color = MaterialTheme.colorScheme.onSurface
            )
            Text(
              text = String.format(Locale.US, "%d%%", scalePercent),
              fontFamily = FontFamily.SansSerif,
              fontSize = 11.sp,
              fontWeight = FontWeight.Bold,
              color = accentColor,
              modifier = Modifier.testTag("zoom_percent_label")
            )
          }

          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
          ) {
            Box(
              modifier = Modifier
                .clip(PopupCloseBtnShape)
                .background(noorColors.homeSubtleSurface)
                .border(1.dp, noorColors.cardBorder, PopupCloseBtnShape)
                .clickable(onClick = onReset)
                .padding(horizontal = 7.dp, vertical = 2.5.dp)
                .testTag("zoom_reset_button")
            ) {
              Text(
                text = "Reset",
                fontFamily = FontFamily.SansSerif,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
              )
            }

            PopupCloseIconButton(
              onClick = onDismiss,
              contentDescription = "Close Text Size",
              testTag = "zoom_close_button"
            )
          }
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
          val canDecrease = scalePercent > 80
          Box(
            modifier = Modifier
              .size(24.dp)
              .clip(RoundedCornerShape(6.dp))
              .background(noorColors.homeSubtleSurface)
              .border(1.dp, noorColors.cardBorder, RoundedCornerShape(6.dp))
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
              modifier = Modifier.size(13.dp)
            )
          }

          Slider(
            value = pageScale.coerceIn(0.80f, 1.35f),
            onValueChange = { raw ->
              val snappedPercent = (raw * 100f / 5f).roundToInt() * 5
              onScaleChange(snappedPercent.coerceIn(80, 135) / 100f)
            },
            valueRange = 0.80f..1.35f,
            steps = 10,
            colors = SliderDefaults.colors(
              thumbColor = accentColor,
              activeTrackColor = accentColor,
              inactiveTrackColor = noorColors.cardBorder
            ),
            modifier = Modifier
              .weight(1f)
              .height(24.dp)
              .testTag("zoom_slider")
          )

          val canIncrease = scalePercent < 135
          Box(
            modifier = Modifier
              .size(24.dp)
              .clip(RoundedCornerShape(6.dp))
              .background(noorColors.homeSubtleSurface)
              .border(1.dp, noorColors.cardBorder, RoundedCornerShape(6.dp))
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
              modifier = Modifier.size(13.dp)
            )
          }
        }
      }
    }
  }
}

/**
 * Windows Arrow-Anchored Cascading Menu (`fly1` -> `fly2`) for **Tafseer** (11 Ahle Sunnat Books):
 * - `fly1` (`102.dp` width): Arabic (7), English (2), اردو (2) with `2.5.dp` left gold bar & `▸`
 * - `fly2` (`176.dp–228.dp` width): scrollable book list with clean book & author names and gold `✓`
 */
@Composable
fun TafseerCascadingFlyoutOverlay(
  visible: Boolean,
  anchorTopPadding: Dp,
  selectedBook: TafsirBook,
  onSelectBook: (TafsirBook) -> Unit,
  onDismiss: () -> Unit,
  catalog: CatalogSnapshot = CatalogRepository.BUILT_IN_SNAPSHOT
) {
  if (visible) {
    BackHandler(onBack = onDismiss)
  }

  var activeLang by remember(visible, selectedBook.language) {
    mutableStateOf(selectedBook.language)
  }

  AnimatedVisibility(
    visible = visible,
    enter = fadeIn(tween(130)) + scaleIn(
      initialScale = 0.96f,
      transformOrigin = TransformOrigin(0.12f, 0f),
      animationSpec = tween(150)
    ),
    exit = fadeOut(tween(110)) + scaleOut(
      targetScale = 0.97f,
      transformOrigin = TransformOrigin(0.12f, 0f),
      animationSpec = tween(110)
    ),
    modifier = Modifier.fillMaxSize()
  ) {
    BoxWithConstraints(
      modifier = Modifier
        .fillMaxSize()
        .clickable(
          interactionSource = remember { MutableInteractionSource() },
          indication = null,
          onClick = onDismiss
        )
        .testTag("tafseer_cascading_menu")
    ) {
      val maxFlyoutHeight = maxHeight * 0.62f
      val fly2Width = (maxWidth - 20.dp - 102.dp - 4.dp).coerceIn(176.dp, 228.dp)

      Row(
        modifier = Modifier
          .padding(top = anchorTopPadding + 2.dp, start = 10.dp, end = 10.dp)
          .clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            onClick = {}
          ),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.Top
      ) {
        // Step 1: `fly1` Language Menu (`102.dp` width)
        Fly1LanguagePanel(
          headerText = "Tafseer",
          activeLanguage = activeLang,
          countForLanguage = { lang -> catalog.tafsirsForLanguage(lang).size },
          maxHeight = maxFlyoutHeight,
          onSelectLanguage = { activeLang = it },
          testTagPrefix = "tafseer"
        )

        // Step 2: `fly2` Book List (`176.dp–228.dp` width)
        val books = remember(activeLang, catalog) { catalog.tafsirsForLanguage(activeLang) }
        FlyoutPopupContainer(
          width = fly2Width,
          maxHeight = maxFlyoutHeight,
          headerText = catalog.tafsirFly2Header(activeLang),
          headerIsRtl = activeLang.isRtl,
          headerLanguage = activeLang,
          onClose = onDismiss,
          testTag = "tafseer_fly2_panel"
        ) {
          books.forEachIndexed { idx, book ->
            Fly2BookRow(
              title = book.name,
              author = book.author,
              language = book.language,
              isSelected = book.id == selectedBook.id,
              showBottomDivider = idx < books.lastIndex,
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
}

/**
 * Windows Arrow-Anchored Cascading Menu (`fly1` -> `fly2`) for **Translation** (13 Ahle Sunnat Books):
 * - `fly1` (`102.dp` width): Arabic (1), English (7), اردو (5) with `2.5.dp` left gold bar & `▸`
 * - `fly2` (`176.dp–228.dp` width): scrollable book list with clean book & author names and gold `✓`
 */
@Composable
fun TranslationCascadingFlyoutOverlay(
  visible: Boolean,
  anchorTopPadding: Dp,
  selectedBook: TranslationBook,
  onSelectBook: (TranslationBook) -> Unit,
  onDismiss: () -> Unit,
  catalog: CatalogSnapshot = CatalogRepository.BUILT_IN_SNAPSHOT
) {
  if (visible) {
    BackHandler(onBack = onDismiss)
  }

  var activeLang by remember(visible, selectedBook.language) {
    mutableStateOf(selectedBook.language)
  }

  AnimatedVisibility(
    visible = visible,
    enter = fadeIn(tween(130)) + scaleIn(
      initialScale = 0.96f,
      transformOrigin = TransformOrigin(0.35f, 0f),
      animationSpec = tween(150)
    ),
    exit = fadeOut(tween(110)) + scaleOut(
      targetScale = 0.97f,
      transformOrigin = TransformOrigin(0.35f, 0f),
      animationSpec = tween(110)
    ),
    modifier = Modifier.fillMaxSize()
  ) {
    BoxWithConstraints(
      modifier = Modifier
        .fillMaxSize()
        .clickable(
          interactionSource = remember { MutableInteractionSource() },
          indication = null,
          onClick = onDismiss
        )
        .testTag("translation_cascading_menu")
    ) {
      val maxFlyoutHeight = maxHeight * 0.62f
      val fly2Width = (maxWidth - 20.dp - 102.dp - 4.dp).coerceIn(176.dp, 228.dp)
      val totalWidth = 102.dp + 4.dp + fly2Width
      val idealStart = (maxWidth * 0.25f).coerceAtMost((maxWidth - totalWidth - 10.dp).coerceAtLeast(10.dp))

      Row(
        modifier = Modifier
          .padding(top = anchorTopPadding + 2.dp, start = idealStart, end = 10.dp)
          .clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            onClick = {}
          ),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.Top
      ) {
        // Step 1: `fly1` Language Menu (`102.dp` width)
        Fly1LanguagePanel(
          headerText = "Translation",
          activeLanguage = activeLang,
          countForLanguage = { lang -> catalog.translationsForLanguage(lang).size },
          maxHeight = maxFlyoutHeight,
          onSelectLanguage = { activeLang = it },
          testTagPrefix = "translation"
        )

        // Step 2: `fly2` Book List (`176.dp–228.dp` width)
        val books = remember(activeLang, catalog) { catalog.translationsForLanguage(activeLang) }
        FlyoutPopupContainer(
          width = fly2Width,
          maxHeight = maxFlyoutHeight,
          headerText = catalog.translationFly2Header(activeLang),
          headerIsRtl = activeLang.isRtl,
          headerLanguage = activeLang,
          onClose = onDismiss,
          testTag = "translation_fly2_panel"
        ) {
          books.forEachIndexed { idx, book ->
            Fly2BookRow(
              title = book.name,
              author = book.author,
              language = book.language,
              isSelected = book.id == selectedBook.id,
              showBottomDivider = idx < books.lastIndex,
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
}

/**
 * Anchored Qari Dropdown (`Select Qari`, width `212.dp`) containing all 12 curated reciters
 * with clean Qari name and recitation style only.
 */
@Composable
fun QariDropdownFlyoutOverlay(
  visible: Boolean,
  anchorTopPadding: Dp,
  selectedQariId: String,
  onSelectQariEntry: (QariDropdownEntry) -> Unit,
  onDismiss: () -> Unit,
  catalog: CatalogSnapshot = CatalogRepository.BUILT_IN_SNAPSHOT
) {
  if (visible) {
    BackHandler(onBack = onDismiss)
  }

  val entries = remember(catalog) { ReaderTextCatalog.qariDropdownEntries(catalog.qaris) }

  AnimatedVisibility(
    visible = visible,
    enter = fadeIn(tween(130)) + scaleIn(
      initialScale = 0.96f,
      transformOrigin = TransformOrigin(0.78f, 0f),
      animationSpec = tween(150)
    ),
    exit = fadeOut(tween(110)) + scaleOut(
      targetScale = 0.97f,
      transformOrigin = TransformOrigin(0.78f, 0f),
      animationSpec = tween(110)
    ),
    modifier = Modifier.fillMaxSize()
  ) {
    BoxWithConstraints(
      modifier = Modifier
        .fillMaxSize()
        .clickable(
          interactionSource = remember { MutableInteractionSource() },
          indication = null,
          onClick = onDismiss
        )
        .testTag("qari_dropdown_menu")
    ) {
      val maxFlyoutHeight = maxHeight * 0.62f
      val endOffset = if (maxWidth < 375.dp) 12.dp else 44.dp

      Box(
        modifier = Modifier
          .align(Alignment.TopEnd)
          .padding(top = anchorTopPadding + 2.dp, end = endOffset)
          .clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            onClick = {}
          )
      ) {
        FlyoutPopupContainer(
          width = 212.dp,
          maxHeight = maxFlyoutHeight,
          headerText = "Select Qari",
          headerIsRtl = false,
          headerLanguage = ReaderTextLanguage.ENGLISH,
          onClose = onDismiss,
          testTag = "qari_dropdown_panel"
        ) {
          val noorColors = LocalNoorColors.current
          val goldColor = if (noorColors.isDark) noorColors.primaryGold else Style4EGold

          entries.forEachIndexed { idx, entry ->
            val isSelected = entry.qariId == selectedQariId
            val rowBg = if (isSelected) {
              if (noorColors.isDark) noorColors.primaryGold.copy(alpha = 0.14f) else FlyoutActiveRowBgLight
            } else {
              Color.Transparent
            }

            Column(modifier = Modifier.fillMaxWidth()) {
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .background(rowBg)
                  .clickable {
                    onSelectQariEntry(entry)
                    onDismiss()
                  }
                  .padding(vertical = 7.dp, horizontal = 10.dp)
                  .testTag("qari_item_${entry.qariId}"),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Column(
                  modifier = Modifier
                    .weight(1f)
                    .padding(end = 6.dp),
                  verticalArrangement = Arrangement.spacedBy(1.5.dp)
                ) {
                  Text(
                    text = entry.displayTitle,
                    fontFamily = FontFamily.SansSerif,
                    fontSize = 11.5.sp,
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                    color = if (isSelected && !noorColors.isDark) Style4EGoldInkLight else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                  )
                  Text(
                    text = entry.subtitle,
                    fontFamily = FontFamily.SansSerif,
                    fontSize = 10.sp,
                    color = noorColors.mutedText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                  )
                }

                if (isSelected) {
                  Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "Selected Qari",
                    tint = goldColor,
                    modifier = Modifier.size(14.dp)
                  )
                }
              }

              if (idx < entries.lastIndex) {
                Box(
                  modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(noorColors.cardBorder.copy(alpha = 0.7f))
                )
              }
            }
          }
        }
      }
    }
  }
}

/**
 * Step 1 Language Menu (`fly1`, width `102.dp`, `32.dp` row height, `2.5.dp` left gold active bar).
 */
@Composable
private fun Fly1LanguagePanel(
  headerText: String,
  activeLanguage: ReaderTextLanguage,
  countForLanguage: (ReaderTextLanguage) -> Int,
  maxHeight: Dp,
  onSelectLanguage: (ReaderTextLanguage) -> Unit,
  testTagPrefix: String
) {
  val noorColors = LocalNoorColors.current
  val urduFontFamily = LocalUrduFontFamily.current
  val goldColor = if (noorColors.isDark) noorColors.primaryGold else Style4EGold

  FlyoutPopupContainer(
    width = 102.dp,
    maxHeight = maxHeight,
    headerText = headerText,
    headerIsRtl = false,
    headerLanguage = ReaderTextLanguage.ENGLISH,
    testTag = "${testTagPrefix}_fly1_panel"
  ) {
    ReaderTextCatalog.FLY1_LANGUAGE_ORDER.forEachIndexed { idx, lang ->
      val isActive = lang == activeLanguage
      val isUrdu = lang == ReaderTextLanguage.URDU
      val count = countForLanguage(lang)
      val rowBg = if (isActive) {
        if (noorColors.isDark) noorColors.primaryGold.copy(alpha = 0.15f) else FlyoutActiveRowBgLight
      } else {
        Color.Transparent
      }

      Column(modifier = Modifier.fillMaxWidth()) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .heightIn(min = if (isUrdu) 40.dp else 32.dp)
            .background(rowBg)
            .clickable { onSelectLanguage(lang) }
            .testTag("${testTagPrefix}_lang_${lang.badge.lowercase()}"),
          verticalAlignment = Alignment.CenterVertically
        ) {
          // Active left `2.5.dp` gold indicator bar
          Box(
            modifier = Modifier
              .width(2.5.dp)
              .fillMaxHeight()
              .background(if (isActive) goldColor else Color.Transparent)
          )

          Row(
            modifier = Modifier
              .weight(1f)
              .padding(
                start = 7.dp,
                end = 6.dp,
                top = if (isUrdu) 2.dp else 0.dp,
                bottom = if (isUrdu) 2.dp else 0.dp
              ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(3.dp),
              modifier = Modifier.weight(1f)
            ) {
              CompositionLocalProvider(
                LocalLayoutDirection provides if (isUrdu) LayoutDirection.Rtl else LayoutDirection.Ltr
              ) {
                Text(
                  text = lang.fly1Label,
                  fontFamily = if (isUrdu) urduFontFamily else FontFamily.SansSerif,
                  fontSize = if (isUrdu) 14.sp else 12.sp,
                  lineHeight = if (isUrdu) UrduFontManager.urduLineHeightSp(14f).sp else 16.sp,
                  fontWeight = if (isActive) FontWeight.SemiBold else FontWeight.Medium,
                  color = if (isActive) {
                    if (noorColors.isDark) noorColors.lightGold else Style4EGoldInkLight
                  } else {
                    MaterialTheme.colorScheme.onSurface
                  },
                  style = if (isUrdu) LocalTextStyle.current.copy(platformStyle = UrduPlatformTextStyle) else LocalTextStyle.current,
                  maxLines = 1
                )
              }
              Text(
                text = String.format(Locale.US, "(%d)", count),
                fontFamily = FontFamily.SansSerif,
                fontSize = 10.sp,
                fontWeight = FontWeight.Normal,
                color = if (isActive) goldColor else noorColors.mutedText,
                maxLines = 1
              )
            }

            FlyoutTriangleArrow(
              color = if (isActive) goldColor else noorColors.mutedText,
              modifier = Modifier.size(6.dp)
            )
          }
        }

        if (idx < ReaderTextCatalog.FLY1_LANGUAGE_ORDER.lastIndex) {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .height(1.dp)
              .background(noorColors.cardBorder.copy(alpha = 0.65f))
          )
        }
      }
    }
  }
}

/**
 * Shared popup shell (`6.dp` corner radius, `1.dp` strong border, `12.dp` shadow elevation,
 * `maxHeight` 62% of screen with vertical scrolling, warm `f-head` header bar `5.dp x 10.dp`).
 */
@Composable
private fun FlyoutPopupContainer(
  width: Dp,
  maxHeight: Dp,
  headerText: String,
  headerIsRtl: Boolean,
  headerLanguage: ReaderTextLanguage,
  testTag: String,
  onClose: (() -> Unit)? = null,
  content: @Composable () -> Unit
) {
  val noorColors = LocalNoorColors.current
  val goldColor = if (noorColors.isDark) noorColors.primaryGold else Style4EGold
  val strongBorder = if (noorColors.isDark) {
    noorColors.cardBorder.copy(alpha = 1f)
  } else {
    Color(0xFFCFC8B8)
  }
  val headerBg = if (noorColors.isDark) noorColors.homeSubtleSurface else FlyoutHeaderWarmLight

  Surface(
    shape = FlyoutShape,
    color = MaterialTheme.colorScheme.surface,
    shadowElevation = 12.dp,
    modifier = Modifier
      .width(width)
      .heightIn(max = maxHeight)
      .border(1.dp, strongBorder, FlyoutShape)
      .testTag(testTag)
  ) {
    Column(modifier = Modifier.fillMaxWidth()) {
      // Header bar (`f-head`): `5.dp x 10.dp` padding, `10.sp` gold text on warm tint + optional `20.dp` `✕` close button
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .background(headerBg)
          .padding(
            top = 5.dp,
            bottom = 5.dp,
            start = 10.dp,
            end = if (onClose != null) 6.dp else 10.dp
          ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
      ) {
        CompositionLocalProvider(
          LocalLayoutDirection provides if (headerIsRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
        ) {
          val urduFontFamily = LocalUrduFontFamily.current
          val isUrduHeader = headerLanguage == ReaderTextLanguage.URDU
          val headerSizeSp = if (isUrduHeader) 12.5f else 10f
          val headerLineHeightSp = when (headerLanguage) {
            ReaderTextLanguage.URDU -> UrduFontManager.urduLineHeightSp(headerSizeSp)
            ReaderTextLanguage.ARABIC -> headerSizeSp * 1.55f
            ReaderTextLanguage.ENGLISH -> 14f
          }
          Text(
            text = headerText,
            fontFamily = when (headerLanguage) {
              ReaderTextLanguage.URDU -> urduFontFamily
              ReaderTextLanguage.ARABIC -> NotoNaskhArabicFontFamily
              ReaderTextLanguage.ENGLISH -> FontFamily.SansSerif
            },
            fontSize = headerSizeSp.sp,
            lineHeight = headerLineHeightSp.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = if (headerIsRtl) 0.sp else 0.25.sp,
            color = goldColor,
            textAlign = if (headerIsRtl) TextAlign.Right else TextAlign.Left,
            style = if (isUrduHeader) LocalTextStyle.current.copy(platformStyle = UrduPlatformTextStyle) else LocalTextStyle.current,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
          )
        }

        if (onClose != null) {
          PopupCloseIconButton(
            onClick = onClose,
            contentDescription = "Close Menu",
            testTag = "${testTag}_close_button"
          )
        }
      }

      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(1.dp)
          .background(noorColors.cardBorder)
      )

      Column(
        modifier = Modifier
          .fillMaxWidth()
          .verticalScroll(rememberScrollState())
      ) {
        content()
      }
    }
  }
}

@Composable
private fun PopupCloseIconButton(
  onClick: () -> Unit,
  contentDescription: String,
  testTag: String
) {
  val noorColors = LocalNoorColors.current
  Box(
    modifier = Modifier
      .size(20.dp)
      .clip(PopupCloseBtnShape)
      .background(MaterialTheme.colorScheme.surface)
      .border(1.dp, noorColors.cardBorder, PopupCloseBtnShape)
      .clickable(onClick = onClick)
      .testTag(testTag),
    contentAlignment = Alignment.Center
  ) {
    Icon(
      imageVector = Icons.Default.Close,
      contentDescription = contentDescription,
      tint = noorColors.mutedText,
      modifier = Modifier.size(12.dp)
    )
  }
}

/**
 * Step 2 Book List row (`7.dp x 10.dp` padding, `1.dp` divider):
 * - Urdu: RTL, `Noto Nastaliq Urdu` (`LocalUrduFontFamily`, `15.5.sp` title, `12.sp` author, `2.25x` line-height, `includeFontPadding = true`)
 * - Arabic: RTL, `Noto Naskh Arabic` (`13.5.sp` title, `11.sp` author)
 * - English: LTR, Roboto (`12.sp` title, `10.5.sp` author)
 * - Clean book & author names only, with gold checkmark `✓` on selected book
 */
@Composable
private fun Fly2BookRow(
  title: String,
  author: String,
  language: ReaderTextLanguage,
  isSelected: Boolean,
  showBottomDivider: Boolean,
  onClick: () -> Unit,
  testTag: String
) {
  val noorColors = LocalNoorColors.current
  val urduFontFamily = LocalUrduFontFamily.current
  val goldColor = if (noorColors.isDark) noorColors.primaryGold else Style4EGold
  val isUrdu = language == ReaderTextLanguage.URDU || UrduFontManager.containsUrduCharacters(title)
  val isRtl = isUrdu || language.isRtl

  val rowBg = if (isSelected) {
    if (noorColors.isDark) noorColors.primaryGold.copy(alpha = 0.14f) else FlyoutActiveRowBgLight
  } else {
    Color.Transparent
  }

  val titleFont = when {
    isUrdu -> urduFontFamily
    language == ReaderTextLanguage.ARABIC -> NotoNaskhArabicFontFamily
    else -> FontFamily.SansSerif
  }
  val titleSize = when {
    isUrdu -> 15.5.sp
    language == ReaderTextLanguage.ARABIC -> 13.5.sp
    else -> 12.sp
  }
  val titleLineHeight = when {
    isUrdu -> UrduFontManager.urduLineHeightSp(15.5f).sp
    language == ReaderTextLanguage.ARABIC -> (13.5f * 1.55f).sp
    else -> 15.5.sp
  }
  val authorSize = when {
    isUrdu -> 12.sp
    language == ReaderTextLanguage.ARABIC -> 11.sp
    else -> 10.5.sp
  }
  val authorLineHeight = when {
    isUrdu -> UrduFontManager.urduLineHeightSp(12f).sp
    language == ReaderTextLanguage.ARABIC -> (11f * 1.55f).sp
    else -> 13.5.sp
  }
  val textStyle = if (isUrdu) {
    LocalTextStyle.current.copy(platformStyle = UrduPlatformTextStyle)
  } else {
    LocalTextStyle.current
  }

  Column(modifier = Modifier.fillMaxWidth()) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .background(rowBg)
        .clickable(onClick = onClick)
        .padding(vertical = 7.dp, horizontal = 10.dp)
        .testTag(testTag),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween
    ) {
      Column(
        modifier = Modifier
          .weight(1f)
          .padding(end = 6.dp),
        horizontalAlignment = if (isRtl) Alignment.End else Alignment.Start
      ) {
        CompositionLocalProvider(
          LocalLayoutDirection provides if (isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
        ) {
          Text(
            text = title,
            fontFamily = titleFont,
            fontSize = titleSize,
            lineHeight = titleLineHeight,
            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
            color = if (isSelected && !noorColors.isDark) Style4EGoldInkLight else MaterialTheme.colorScheme.onSurface,
            textAlign = if (isRtl) TextAlign.Right else TextAlign.Left,
            style = textStyle,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.fillMaxWidth()
          )

          Text(
            text = author,
            fontFamily = titleFont,
            fontSize = authorSize,
            lineHeight = authorLineHeight,
            fontWeight = FontWeight.Normal,
            color = noorColors.mutedText,
            textAlign = if (isRtl) TextAlign.Right else TextAlign.Left,
            style = textStyle,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.fillMaxWidth()
          )
        }
      }

      if (isSelected) {
        Icon(
          imageVector = Icons.Default.Check,
          contentDescription = "Selected",
          tint = goldColor,
          modifier = Modifier.size(14.dp)
        )
      }
    }

    if (showBottomDivider) {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(1.dp)
          .background(noorColors.cardBorder.copy(alpha = 0.7f))
      )
    }
  }
}

@Composable
private fun FlyoutTriangleArrow(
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
