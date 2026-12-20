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

private val FlyoutShape = RoundedCornerShape(8.dp)
private val PopupSmallRadiusShape = RoundedCornerShape(5.dp)
private val PopupScrimColor = Color(0x1F0F172A)
private val SelectedRowBg = Color(0x1CB08538)
private val Style4EGold = Color(0xFFB08538)
private val Style4EGoldInkLight = Color(0xFF7A5410)
private val FlyoutHeaderWarmLight = Color(0xFFFAF9F5)
private val LightStrongBorder = Color(0xFFCFC8B8)
private val PopupMaxScrollHeight = 290.dp
private val Fly1Width = 106.dp

private data class ZoomPresetChip(
  val label: String,
  val percent: Int
)

private val ZoomPresets = listOf(
  ZoomPresetChip("XS 50%", 50),
  ZoomPresetChip("S 65%", 65),
  ZoomPresetChip("M 80%", 80),
  ZoomPresetChip("Max 115%", 115)
)

/**
 * Exact `Aa` Zoom Popover (`240.dp` wide, top-right aligned, `50%`–`115%`, step `5%`, default `80%`):
 * - Scrim `Color(0x1F0F172A)`, `8.dp` radius, `1.dp` `--line-s` border, `10.dp` shadow elevation
 * - Header: `Box & Text Size (80%)` (`10.sp` Medium gold on `--warm`, `1.dp` divider) + `20.dp` close button
 * - Slider (`0.50f..1.15f`, step `5%`) + `24.dp` `−`/`+` buttons (`5.dp` radius)
 * - 4 preset chips (`XS 50%`, `S 65%`, `M 80%`, `Max 115%`, `4.dp` gap, `22.dp` height, `5.dp` radius, `9.sp` Regular)
 */
@Composable
fun ReaderZoomPopoverOverlay(
  visible: Boolean,
  anchorTopPadding: Dp,
  pageScale: Float,
  onScaleChange: (Float) -> Unit,
  onDismiss: () -> Unit
) {
  if (visible) {
    BackHandler(onBack = onDismiss)
  }

  val noorColors = LocalNoorColors.current
  val goldColor = if (noorColors.isDark) noorColors.primaryGold else Style4EGold
  val accentBg = if (noorColors.isDark) noorColors.primaryGold else noorColors.emeraldAccent
  val accentInk = if (noorColors.isDark) MaterialTheme.colorScheme.background else Color.White
  val strongBorder = if (noorColors.isDark) noorColors.cardBorder else LightStrongBorder
  val headerBg = if (noorColors.isDark) noorColors.homeSubtleSurface else FlyoutHeaderWarmLight
  val scalePercent = (pageScale * 100f).roundToInt().coerceIn(50, 115)

  AnimatedVisibility(
    visible = visible,
    enter = fadeIn(tween(130)) + scaleIn(
      initialScale = 0.96f,
      transformOrigin = TransformOrigin(0.92f, 0f),
      animationSpec = tween(150)
    ),
    exit = fadeOut(tween(110)) + scaleOut(
      targetScale = 0.97f,
      transformOrigin = TransformOrigin(0.92f, 0f),
      animationSpec = tween(110)
    ),
    modifier = Modifier.fillMaxSize()
  ) {
    Box(
      modifier = Modifier
        .fillMaxSize()
        .background(PopupScrimColor)
        .clickable(
          interactionSource = remember { MutableInteractionSource() },
          indication = null,
          onClick = onDismiss
        )
        .testTag("reader_zoom_scrim")
    ) {
      Surface(
        shape = FlyoutShape,
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 10.dp,
        modifier = Modifier
          .align(Alignment.TopEnd)
          .padding(top = anchorTopPadding + 2.dp, end = 10.dp)
          .width(240.dp)
          .border(1.dp, strongBorder, FlyoutShape)
          .clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            onClick = {}
          )
          .testTag("reader_zoom_popover")
      ) {
        Column(modifier = Modifier.fillMaxWidth()) {
          // Exact `.f-head`: `top = 5.dp, end = 7.dp, bottom = 5.dp, start = 10.dp`, `10.sp` Medium gold on `--warm`
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .background(headerBg)
              .padding(top = 5.dp, end = 7.dp, bottom = 5.dp, start = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            Text(
              text = String.format(Locale.US, "Box & Text Size (%d%%)", scalePercent),
              fontFamily = FontFamily.SansSerif,
              fontSize = 10.sp,
              fontWeight = FontWeight.Medium,
              color = goldColor,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier
                .weight(1f)
                .padding(end = 6.dp)
                .testTag("zoom_percent_label")
            )

            PopupCloseIconButton(
              onClick = onDismiss,
              contentDescription = "Close Box and Text Size",
              strongBorder = strongBorder,
              testTag = "zoom_close_button"
            )
          }

          // `1.dp` bottom divider `--line`
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .height(1.dp)
              .background(noorColors.cardBorder)
          )

          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 10.dp, vertical = 9.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            // Slider (`50%`..`115%`, step `5%`) + `24.dp` `−` and `+` buttons (`5.dp` radius)
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
              val canDecrease = scalePercent > 50
              Box(
                modifier = Modifier
                  .size(24.dp)
                  .clip(PopupSmallRadiusShape)
                  .background(noorColors.homeSubtleSurface)
                  .border(1.dp, strongBorder, PopupSmallRadiusShape)
                  .clickable(enabled = canDecrease) {
                    onScaleChange(((scalePercent - 5).coerceAtLeast(50)) / 100f)
                  }
                  .testTag("zoom_minus_button"),
                contentAlignment = Alignment.Center
              ) {
                Icon(
                  imageVector = Icons.Default.Remove,
                  contentDescription = "Decrease size",
                  tint = if (canDecrease) MaterialTheme.colorScheme.onSurface else noorColors.mutedText.copy(alpha = 0.35f),
                  modifier = Modifier.size(13.dp)
                )
              }

              Slider(
                value = pageScale.coerceIn(0.50f, 1.15f),
                onValueChange = { raw ->
                  val snappedPercent = (raw * 100f / 5f).roundToInt() * 5
                  onScaleChange(snappedPercent.coerceIn(50, 115) / 100f)
                },
                valueRange = 0.50f..1.15f,
                steps = 12,
                colors = SliderDefaults.colors(
                  thumbColor = accentBg,
                  activeTrackColor = accentBg,
                  inactiveTrackColor = noorColors.cardBorder
                ),
                modifier = Modifier
                  .weight(1f)
                  .height(24.dp)
                  .testTag("zoom_slider")
              )

              val canIncrease = scalePercent < 115
              Box(
                modifier = Modifier
                  .size(24.dp)
                  .clip(PopupSmallRadiusShape)
                  .background(noorColors.homeSubtleSurface)
                  .border(1.dp, strongBorder, PopupSmallRadiusShape)
                  .clickable(enabled = canIncrease) {
                    onScaleChange(((scalePercent + 5).coerceAtMost(115)) / 100f)
                  }
                  .testTag("zoom_plus_button"),
                contentAlignment = Alignment.Center
              ) {
                Icon(
                  imageVector = Icons.Default.Add,
                  contentDescription = "Increase size",
                  tint = if (canIncrease) MaterialTheme.colorScheme.onSurface else noorColors.mutedText.copy(alpha = 0.35f),
                  modifier = Modifier.size(13.dp)
                )
              }
            }

            // 4 Preset Chips in 4-column row (`4.dp` gap, `22.dp` height, `5.dp` radius, `9.sp` Regular)
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(4.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              ZoomPresets.forEach { preset ->
                val isActive = scalePercent == preset.percent
                Box(
                  modifier = Modifier
                    .weight(1f)
                    .height(22.dp)
                    .clip(PopupSmallRadiusShape)
                    .background(if (isActive) accentBg else noorColors.homeSubtleSurface)
                    .border(
                      width = 1.dp,
                      color = if (isActive) goldColor else noorColors.cardBorder,
                      shape = PopupSmallRadiusShape
                    )
                    .clickable { onScaleChange(preset.percent / 100f) }
                    .testTag("zoom_preset_${preset.percent}"),
                  contentAlignment = Alignment.Center
                ) {
                  Text(
                    text = preset.label,
                    fontFamily = FontFamily.SansSerif,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Normal,
                    color = if (isActive) accentInk else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    softWrap = false,
                    textAlign = TextAlign.Center
                  )
                }
              }
            }
          }
        }
      }
    }
  }
}

/**
 * Windows Arrow-Anchored Cascading Menu (`fly1` -> `fly2`) for **Tafseer**:
 * - Scrim `Color(0x1F0F172A)`
 * - `fly1` (`106.dp` width): `اردو`, `English`, `العربية`
 * - `fly2` (max width `234.dp`, max height `290.dp`): scrollable book list with clean titles/authors and gold `✓`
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
        .background(PopupScrimColor)
        .clickable(
          interactionSource = remember { MutableInteractionSource() },
          indication = null,
          onClick = onDismiss
        )
        .testTag("tafseer_cascading_menu")
    ) {
      val maxFlyoutHeight = (maxHeight - anchorTopPadding - 16.dp).coerceIn(140.dp, PopupMaxScrollHeight)
      val fly2Width = (maxWidth - 20.dp - Fly1Width - 4.dp).coerceIn(176.dp, 234.dp)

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
        // Step 1: `fly1` Language Menu (`106.dp` width)
        Fly1LanguagePanel(
          headerText = "Tafseer",
          activeLanguage = activeLang,
          countForLanguage = { lang -> catalog.tafsirsForLanguage(lang).size },
          maxHeight = maxFlyoutHeight,
          onSelectLanguage = { activeLang = it },
          testTagPrefix = "tafseer"
        )

        // Step 2: `fly2` Book List (max width `234.dp`)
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
 * Windows Arrow-Anchored Cascading Menu (`fly1` -> `fly2`) for **Translation**:
 * - Scrim `Color(0x1F0F172A)`
 * - `fly1` (`106.dp` width): `اردو`, `English`, `العربية`
 * - `fly2` (max width `234.dp`, max height `290.dp`): scrollable book list with clean titles/authors and gold `✓`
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
        .background(PopupScrimColor)
        .clickable(
          interactionSource = remember { MutableInteractionSource() },
          indication = null,
          onClick = onDismiss
        )
        .testTag("translation_cascading_menu")
    ) {
      val maxFlyoutHeight = (maxHeight - anchorTopPadding - 16.dp).coerceIn(140.dp, PopupMaxScrollHeight)
      val fly2Width = (maxWidth - 20.dp - Fly1Width - 4.dp).coerceIn(176.dp, 234.dp)
      val totalWidth = Fly1Width + 4.dp + fly2Width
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
        // Step 1: `fly1` Language Menu (`106.dp` width)
        Fly1LanguagePanel(
          headerText = "Translation",
          activeLanguage = activeLang,
          countForLanguage = { lang -> catalog.translationsForLanguage(lang).size },
          maxHeight = maxFlyoutHeight,
          onSelectLanguage = { activeLang = it },
          testTagPrefix = "translation"
        )

        // Step 2: `fly2` Book List (max width `234.dp`)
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
 * Anchored Qari Dropdown (`Select Qari`, width `200.dp`, aligned `10.dp` from right edge, max height `290.dp`)
 * containing all 12 curated reciters with clean Qari name and recitation style only.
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
      transformOrigin = TransformOrigin(0.86f, 0f),
      animationSpec = tween(150)
    ),
    exit = fadeOut(tween(110)) + scaleOut(
      targetScale = 0.97f,
      transformOrigin = TransformOrigin(0.86f, 0f),
      animationSpec = tween(110)
    ),
    modifier = Modifier.fillMaxSize()
  ) {
    BoxWithConstraints(
      modifier = Modifier
        .fillMaxSize()
        .background(PopupScrimColor)
        .clickable(
          interactionSource = remember { MutableInteractionSource() },
          indication = null,
          onClick = onDismiss
        )
        .testTag("qari_dropdown_menu")
    ) {
      val maxFlyoutHeight = (maxHeight - anchorTopPadding - 16.dp).coerceIn(140.dp, PopupMaxScrollHeight)

      Box(
        modifier = Modifier
          .align(Alignment.TopEnd)
          .padding(top = anchorTopPadding + 2.dp, end = 10.dp)
          .clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            onClick = {}
          )
      ) {
        FlyoutPopupContainer(
          width = 200.dp,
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
            val rowBg = if (isSelected) SelectedRowBg else Color.Transparent

            Column(modifier = Modifier.fillMaxWidth()) {
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .background(rowBg)
                  .clickable {
                    onSelectQariEntry(entry)
                    onDismiss()
                  }
                  .padding(vertical = 7.dp, horizontal = 9.dp)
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
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = if (isSelected && !noorColors.isDark) Style4EGoldInkLight else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                  )
                  Text(
                    text = entry.subtitle,
                    fontFamily = FontFamily.SansSerif,
                    fontSize = 9.5.sp,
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
 * Exact Step 1 Language Menu (`fly1`, width `106.dp`, `minHeight = 31.dp`, padding `4.dp x 10.dp`, `11.sp`):
 * Rows in exact order:
 * 1. `اردو` (`12.sp` Noto Nastaliq)
 * 2. `English` (`11.sp` Roboto)
 * 3. `العربية` (`12.sp` Noto Naskh)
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
    width = Fly1Width,
    maxHeight = maxHeight,
    headerText = headerText,
    headerIsRtl = false,
    headerLanguage = ReaderTextLanguage.ENGLISH,
    testTag = "${testTagPrefix}_fly1_panel"
  ) {
    ReaderTextCatalog.FLY1_LANGUAGE_ORDER.forEachIndexed { idx, lang ->
      val isActive = lang == activeLanguage
      val isUrdu = lang == ReaderTextLanguage.URDU
      val isArabic = lang == ReaderTextLanguage.ARABIC
      val isRtl = isUrdu || isArabic
      val count = countForLanguage(lang)
      val rowBg = if (isActive) SelectedRowBg else Color.Transparent

      val labelFontFamily = when (lang) {
        ReaderTextLanguage.URDU -> urduFontFamily
        ReaderTextLanguage.ARABIC -> NotoNaskhArabicFontFamily
        ReaderTextLanguage.ENGLISH -> FontFamily.SansSerif
      }
      val labelSizeSp = when (lang) {
        ReaderTextLanguage.URDU -> 12f
        ReaderTextLanguage.ARABIC -> 12f
        ReaderTextLanguage.ENGLISH -> 11f
      }
      val labelLineHeightSp = when (lang) {
        ReaderTextLanguage.URDU -> labelSizeSp * 2.05f
        ReaderTextLanguage.ARABIC -> labelSizeSp * 1.45f
        ReaderTextLanguage.ENGLISH -> 14.5f
      }

      Column(modifier = Modifier.fillMaxWidth()) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .heightIn(min = 31.dp)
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
              .padding(start = 7.5.dp, end = 10.dp, top = 4.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(3.dp),
              modifier = Modifier.weight(1f)
            ) {
              CompositionLocalProvider(
                LocalLayoutDirection provides if (isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
              ) {
                Text(
                  text = lang.fly1Label,
                  fontFamily = labelFontFamily,
                  fontSize = labelSizeSp.sp,
                  lineHeight = labelLineHeightSp.sp,
                  fontWeight = if (isUrdu) FontWeight.Normal else if (isActive) FontWeight.Medium else FontWeight.Normal,
                  color = if (isActive) {
                    if (noorColors.isDark) noorColors.lightGold else Style4EGoldInkLight
                  } else {
                    MaterialTheme.colorScheme.onSurface
                  },
                  style = if (isUrdu) LocalTextStyle.current.copy(platformStyle = UrduPlatformTextStyle) else LocalTextStyle.current,
                  maxLines = 1,
                  softWrap = false
                )
              }
              Text(
                text = String.format(Locale.US, "(%d)", count),
                fontFamily = FontFamily.SansSerif,
                fontSize = 9.5.sp,
                fontWeight = FontWeight.Normal,
                color = if (isActive) goldColor else noorColors.mutedText,
                maxLines = 1
              )
            }

            FlyoutTriangleArrow(
              color = if (isActive) goldColor else noorColors.mutedText,
              modifier = Modifier.size(5.dp)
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
 * Exact shared popup shell (`.fly` & `.f-head`):
 * - `8.dp` corner radius, `1.dp` `--line-s` border, `10.dp` shadow elevation, max scroll height `290.dp`
 * - `.f-head`: `padding(top = 5.dp, end = 7.dp, bottom = 5.dp, start = 10.dp)`, `10.sp` Medium gold text on `--warm`,
 *   `1.dp` bottom divider `--line`, optional `20.dp x 20.dp` close button (`5.dp` radius, `1.dp` `--line-s` border, `--surface` bg).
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
  val strongBorder = if (noorColors.isDark) noorColors.cardBorder else LightStrongBorder
  val headerBg = if (noorColors.isDark) noorColors.homeSubtleSurface else FlyoutHeaderWarmLight

  Surface(
    shape = FlyoutShape,
    color = MaterialTheme.colorScheme.surface,
    shadowElevation = 10.dp,
    modifier = Modifier
      .width(width)
      .heightIn(max = maxHeight)
      .border(1.dp, strongBorder, FlyoutShape)
      .testTag(testTag)
  ) {
    Column(modifier = Modifier.fillMaxWidth()) {
      // Exact `.f-head`: `top = 5.dp, end = 7.dp, bottom = 5.dp, start = 10.dp`
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .background(headerBg)
          .padding(top = 5.dp, end = 7.dp, bottom = 5.dp, start = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
      ) {
        CompositionLocalProvider(
          LocalLayoutDirection provides if (headerIsRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
        ) {
          val urduFontFamily = LocalUrduFontFamily.current
          val isUrduHeader = headerLanguage == ReaderTextLanguage.URDU
          val headerSizeSp = if (isUrduHeader) 11.5f else 10f
          val headerLineHeightSp = when (headerLanguage) {
            ReaderTextLanguage.URDU -> headerSizeSp * 2.0f
            ReaderTextLanguage.ARABIC -> headerSizeSp * 1.5f
            ReaderTextLanguage.ENGLISH -> 13.5f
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
            fontWeight = if (isUrduHeader) FontWeight.Normal else FontWeight.Medium,
            letterSpacing = if (headerIsRtl) 0.sp else 0.15.sp,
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
            strongBorder = strongBorder,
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
  strongBorder: Color,
  testTag: String
) {
  val noorColors = LocalNoorColors.current
  Box(
    modifier = Modifier
      .size(20.dp)
      .clip(PopupSmallRadiusShape)
      .background(MaterialTheme.colorScheme.surface)
      .border(1.dp, strongBorder, PopupSmallRadiusShape)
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
 * Exact `.f-book` row (`7.dp x 9.dp` padding, `1.dp` divider, selected bg `Color(0x1CB08538)`, gold `✓`):
 * - English: title `11.sp` Medium, author `9.5.sp` muted
 * - Urdu: RTL right-aligned, title `12.5.sp` Regular Noto Nastaliq (`2.05x`), author `10.sp` Regular Noto Nastaliq (`1.9x`)
 * - Arabic: RTL right-aligned, title `12.5.sp` Noto Naskh, author `10.sp` muted Noto Naskh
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
  val isArabic = !isUrdu && language == ReaderTextLanguage.ARABIC
  val isRtl = isUrdu || isArabic

  val rowBg = if (isSelected) SelectedRowBg else Color.Transparent

  val titleFont = when {
    isUrdu -> urduFontFamily
    isArabic -> NotoNaskhArabicFontFamily
    else -> FontFamily.SansSerif
  }
  val titleSize = when {
    isUrdu -> 12.5.sp
    isArabic -> 12.5.sp
    else -> 11.sp
  }
  val titleLineHeight = when {
    isUrdu -> (12.5f * 2.05f).sp
    isArabic -> (12.5f * 1.55f).sp
    else -> 14.5.sp
  }
  val titleWeight = when {
    isUrdu -> FontWeight.Normal
    isArabic -> FontWeight.Medium
    else -> FontWeight.Medium
  }
  val authorSize = when {
    isUrdu -> 10.sp
    isArabic -> 10.sp
    else -> 9.5.sp
  }
  val authorLineHeight = when {
    isUrdu -> (10f * 1.9f).sp
    isArabic -> (10f * 1.5f).sp
    else -> 13.sp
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
        .padding(vertical = 7.dp, horizontal = 9.dp)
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
            fontWeight = titleWeight,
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
