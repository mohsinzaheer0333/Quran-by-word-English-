package com.example.ui.reader.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.ViewAgenda
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.QariInfo
import com.example.audio.QuranAudioUrls
import com.example.data.repository.CatalogSnapshot
import com.example.model.AppTheme
import com.example.model.MushafScript
import com.example.model.ReadingMode
import com.example.ui.reader.ReaderTextCatalog
import com.example.ui.reader.ReaderTextLanguage
import com.example.ui.reader.TafsirBook
import com.example.ui.reader.TranslationBook
import com.example.ui.theme.KiswahGoldAccent
import com.example.ui.theme.KiswahPageBg
import com.example.ui.theme.LightBackground
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkGoldPrimary
import com.example.ui.theme.LocalNoorColors
import com.example.ui.theme.LocalUrduFontFamily
import com.example.ui.theme.NotoNaskhArabicFontFamily
import com.example.ui.theme.OudGoldAccent
import com.example.ui.theme.OudPageBg
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.ParchmentGoldAccent
import com.example.ui.theme.ParchmentPageBg
import com.example.ui.theme.SapphireEmeraldDeep
import com.example.ui.theme.SapphirePageBg
import com.example.ui.theme.UrduFontManager
import kotlin.math.roundToInt

internal enum class DrawerSubPage(val title: String) {
  MAIN("Menu"),
  PAGE_MODE("Page mode"),
  SCRIPT("Script"),
  TRANSLATION("Translation"),
  TAFSIR("Tafseer"),
  RECITER("Reciter"),
  FONT_SIZE("Font size"),
  ABOUT("About and sources")
}

private val DrawerCardShape = RoundedCornerShape(12.dp)
private val SegmentedTrackShape = RoundedCornerShape(8.dp)
private val SegmentedPillShape = RoundedCornerShape(6.dp)
private val SpeedChipShape = RoundedCornerShape(7.dp)
private val DrawerHeaderBtnShape = RoundedCornerShape(8.dp)
private val DrawerGoldAccent = Color(0xFFB08538)
internal val DrawerUrduPlatformStyle = PlatformTextStyle(includeFontPadding = true)

private data class DrawerThemeSwatch(
  val theme: AppTheme,
  val label: String,
  val bgColor: Color,
  val accentColor: Color
)

private val OrderedThemeSwatches = listOf(
  DrawerThemeSwatch(AppTheme.THEME_1_IVORY_EMERALD, "Ivory", LightBackground, EmeraldPrimary),
  DrawerThemeSwatch(AppTheme.THEME_3_ROYAL_PARCHMENT, "Parchment", ParchmentPageBg, ParchmentGoldAccent),
  DrawerThemeSwatch(AppTheme.THEME_2_ROYAL_SAPPHIRE, "Sapphire", SapphirePageBg, SapphireEmeraldDeep),
  DrawerThemeSwatch(AppTheme.THEME_4_MIDNIGHT_SLATE, "Midnight", DarkBackground, DarkGoldPrimary),
  DrawerThemeSwatch(AppTheme.THEME_5_ROYAL_OUD, "Royal Oud", OudPageBg, OudGoldAccent),
  DrawerThemeSwatch(AppTheme.THEME_6_KAABA_KISWAH, "Kiswah", KiswahPageBg, KiswahGoldAccent)
)

/**
 * Single Left Slide-Out Settings Drawer:
 * - Width: 80% of screen width, capped at `330.dp`
 * - Header with optional `Back` arrow (on sub-pages), title, `✕` close button, and gold bottom border
 * - Main sections: Reading, Audio, Display, Theme (6 swatches), About and sources
 * - Clean RTL `Noto Nastaliq Urdu` styling with `includeFontPadding = true` so rows never clip
 */
@Composable
fun ReaderSettingsDrawerOverlay(
  visible: Boolean,
  readingMode: ReadingMode,
  mushafScript: MushafScript,
  selectedTranslationBook: TranslationBook,
  isTranslationVisible: Boolean,
  selectedTafsirBook: TafsirBook,
  activeQari: QariInfo,
  playbackSpeed: Float,
  pageScale: Float,
  translationScale: Float,
  showWordMeaning: Boolean,
  showRomanReading: Boolean,
  catalog: CatalogSnapshot,
  onSelectReadingMode: (ReadingMode) -> Unit,
  onSelectMushafScript: (MushafScript) -> Unit,
  onSelectTranslationBook: (TranslationBook) -> Unit,
  onHideTranslation: () -> Unit,
  onSelectTafsirBook: (TafsirBook) -> Unit,
  onSelectQari: (QariInfo) -> Unit,
  onSelectPlaybackSpeed: (Float) -> Unit,
  onPageScaleChange: (Float) -> Unit,
  onTranslationScaleChange: (Float) -> Unit,
  onToggleWordMeaning: (Boolean) -> Unit,
  onToggleRomanReading: (Boolean) -> Unit,
  onSelectTheme: (AppTheme) -> Unit,
  onDismiss: () -> Unit,
  modifier: Modifier = Modifier
) {
  var currentPage by remember(visible) { mutableStateOf(DrawerSubPage.MAIN) }
  val noorColors = LocalNoorColors.current
  val goldAccent = if (noorColors.isDark) noorColors.primaryGold else DrawerGoldAccent

  BackHandler(enabled = visible) {
    if (currentPage != DrawerSubPage.MAIN) {
      currentPage = DrawerSubPage.MAIN
    } else {
      onDismiss()
    }
  }

  BoxWithConstraints(modifier = modifier.fillMaxSize()) {
    val drawerWidth = (maxWidth * 0.80f).coerceAtMost(330.dp)

    // Dimmed Scrim
    AnimatedVisibility(
      visible = visible,
      enter = fadeIn(tween(200)),
      exit = fadeOut(tween(180))
    ) {
      Box(
        modifier = Modifier
          .fillMaxSize()
          .background(Color.Black.copy(alpha = 0.44f))
          .clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            onClick = onDismiss
          )
          .testTag("reader_drawer_scrim")
      )
    }

    // Sliding Left Panel
    AnimatedVisibility(
      visible = visible,
      enter = slideInHorizontally(tween(240)) { -it },
      exit = slideOutHorizontally(tween(200)) { -it },
      modifier = Modifier.align(Alignment.CenterStart)
    ) {
      CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Surface(
          color = MaterialTheme.colorScheme.surface,
          tonalElevation = 0.dp,
          shadowElevation = 14.dp,
          modifier = Modifier
            .fillMaxHeight()
            .width(drawerWidth)
            .clickable(
              interactionSource = remember { MutableInteractionSource() },
              indication = null,
              onClick = {}
            )
            .testTag("reader_settings_drawer")
        ) {
          Row(modifier = Modifier.fillMaxSize()) {
            Column(
              modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .statusBarsPadding()
                .navigationBarsPadding()
            ) {
              // Drawer Header with optional Back arrow, title, Close `✕`, and Gold bottom border
              DrawerHeaderBar(
                title = currentPage.title,
                showBack = currentPage != DrawerSubPage.MAIN,
                goldAccent = goldAccent,
                onBack = { currentPage = DrawerSubPage.MAIN },
                onClose = onDismiss
              )

              // Main / Sub-page animated content
              AnimatedContent(
                targetState = currentPage,
                transitionSpec = {
                  val goingForward = targetState != DrawerSubPage.MAIN
                  if (goingForward) {
                    (slideInHorizontally(tween(200)) { it / 3 } + fadeIn(tween(180))) togetherWith
                      (slideOutHorizontally(tween(160)) { -it / 4 } + fadeOut(tween(140)))
                  } else {
                    (slideInHorizontally(tween(200)) { -it / 3 } + fadeIn(tween(180))) togetherWith
                      (slideOutHorizontally(tween(160)) { it / 4 } + fadeOut(tween(140)))
                  }
                },
                label = "drawer_subpage_transition",
                modifier = Modifier
                  .weight(1f)
                  .fillMaxWidth()
              ) { page ->
                when (page) {
                  DrawerSubPage.MAIN -> DrawerMainContent(
                    readingMode = readingMode,
                    mushafScript = mushafScript,
                    selectedTranslationBook = selectedTranslationBook,
                    isTranslationVisible = isTranslationVisible,
                    selectedTafsirBook = selectedTafsirBook,
                    activeQari = activeQari,
                    playbackSpeed = playbackSpeed,
                    pageScale = pageScale,
                    translationScale = translationScale,
                    showWordMeaning = showWordMeaning,
                    showRomanReading = showRomanReading,
                    activeTheme = noorColors.appTheme,
                    goldAccent = goldAccent,
                    onSelectPlaybackSpeed = onSelectPlaybackSpeed,
                    onToggleWordMeaning = onToggleWordMeaning,
                    onToggleRomanReading = onToggleRomanReading,
                    onSelectTheme = onSelectTheme,
                    onOpenSubPage = { currentPage = it }
                  )
                  DrawerSubPage.PAGE_MODE -> DrawerPageModeSubPage(
                    readingMode = readingMode,
                    goldAccent = goldAccent,
                    onSelectReadingMode = { mode ->
                      onSelectReadingMode(mode)
                    }
                  )
                  DrawerSubPage.SCRIPT -> DrawerScriptSubPage(
                    mushafScript = mushafScript,
                    pageScale = pageScale,
                    goldAccent = goldAccent,
                    onSelectMushafScript = { script ->
                      onSelectMushafScript(script)
                    }
                  )
                  DrawerSubPage.TRANSLATION -> DrawerTranslationSubPage(
                    catalog = catalog,
                    selectedBook = selectedTranslationBook,
                    isTranslationVisible = isTranslationVisible,
                    goldAccent = goldAccent,
                    onHideTranslation = {
                      onHideTranslation()
                      currentPage = DrawerSubPage.MAIN
                    },
                    onSelectBook = { book ->
                      onSelectTranslationBook(book)
                      currentPage = DrawerSubPage.MAIN
                    }
                  )
                  DrawerSubPage.TAFSIR -> DrawerTafsirSubPage(
                    catalog = catalog,
                    selectedBook = selectedTafsirBook,
                    goldAccent = goldAccent,
                    onSelectBook = { book ->
                      onSelectTafsirBook(book)
                      currentPage = DrawerSubPage.MAIN
                    }
                  )
                  DrawerSubPage.RECITER -> DrawerReciterSubPage(
                    catalog = catalog,
                    selectedQariId = activeQari.id,
                    goldAccent = goldAccent,
                    onSelectQari = { qari ->
                      onSelectQari(qari)
                      currentPage = DrawerSubPage.MAIN
                    }
                  )
                  DrawerSubPage.FONT_SIZE -> DrawerFontSizeSubPage(
                    pageScale = pageScale,
                    translationScale = translationScale,
                    mushafScript = mushafScript,
                    selectedTranslationBook = selectedTranslationBook,
                    showWordMeaning = showWordMeaning,
                    showRomanReading = showRomanReading,
                    goldAccent = goldAccent,
                    onPageScaleChange = onPageScaleChange,
                    onTranslationScaleChange = onTranslationScaleChange
                  )
                  DrawerSubPage.ABOUT -> DrawerAboutSourcesSubPage(
                    goldAccent = goldAccent
                  )
                }
              }
            }

            // Crisp right border edge separating drawer from scrim
            Box(
              modifier = Modifier
                .width(1.dp)
                .fillMaxHeight()
                .background(noorColors.cardBorder)
            )
          }
        }
      }
    }
  }
}

@Composable
private fun DrawerHeaderBar(
  title: String,
  showBack: Boolean,
  goldAccent: Color,
  onBack: () -> Unit,
  onClose: () -> Unit
) {
  val noorColors = LocalNoorColors.current

  Column(modifier = Modifier.fillMaxWidth()) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .heightIn(min = 52.dp)
        .background(noorColors.topBarBrush)
        .padding(horizontal = 10.dp, vertical = 6.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      if (showBack) {
        Box(
          modifier = Modifier
            .minimumInteractiveComponentSize()
            .size(32.dp)
            .clip(DrawerHeaderBtnShape)
            .background(noorColors.homeSubtleSurface)
            .border(1.dp, noorColors.cardBorder, DrawerHeaderBtnShape)
            .clickable(onClick = onBack)
            .testTag("drawer_back_button"),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = "Back",
            tint = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.size(17.dp)
          )
        }
      }

      Text(
        text = title,
        fontFamily = OutfitFontFamily,
        fontSize = 16.sp,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier
          .weight(1f)
          .padding(start = if (showBack) 0.dp else 4.dp)
          .testTag("drawer_header_title")
      )

      Box(
        modifier = Modifier
          .minimumInteractiveComponentSize()
          .size(32.dp)
          .clip(DrawerHeaderBtnShape)
          .background(noorColors.homeSubtleSurface)
          .border(1.dp, noorColors.cardBorder, DrawerHeaderBtnShape)
          .clickable(onClick = onClose)
          .testTag("drawer_close_button"),
        contentAlignment = Alignment.Center
      ) {
        Icon(
          imageVector = Icons.Default.Close,
          contentDescription = "Close Menu",
          tint = MaterialTheme.colorScheme.onSurface,
          modifier = Modifier.size(17.dp)
        )
      }
    }

    // Gold bottom border under the drawer header
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .height(1.5.dp)
        .background(
          Brush.horizontalGradient(
            listOf(
              goldAccent,
              goldAccent.copy(alpha = 0.65f),
              goldAccent.copy(alpha = 0.25f)
            )
          )
        )
    )
  }
}

@Composable
private fun DrawerMainContent(
  readingMode: ReadingMode,
  mushafScript: MushafScript,
  selectedTranslationBook: TranslationBook,
  isTranslationVisible: Boolean,
  selectedTafsirBook: TafsirBook,
  activeQari: QariInfo,
  playbackSpeed: Float,
  pageScale: Float,
  translationScale: Float,
  showWordMeaning: Boolean,
  showRomanReading: Boolean,
  activeTheme: AppTheme,
  goldAccent: Color,
  onSelectPlaybackSpeed: (Float) -> Unit,
  onToggleWordMeaning: (Boolean) -> Unit,
  onToggleRomanReading: (Boolean) -> Unit,
  onSelectTheme: (AppTheme) -> Unit,
  onOpenSubPage: (DrawerSubPage) -> Unit
) {
  val noorColors = LocalNoorColors.current

  Column(
    modifier = Modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(horizontal = 14.dp, vertical = 14.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp)
  ) {
    // 1. READING
    DrawerSection(title = "READING", goldAccent = goldAccent) {
      DrawerNavRow(
        icon = Icons.Default.ViewAgenda,
        label = "Page mode",
        value = if (readingMode == ReadingMode.CONTINUOUS) "Scroll" else "Swipe",
        valueLanguage = ReaderTextLanguage.ENGLISH,
        goldAccent = goldAccent,
        onClick = { onOpenSubPage(DrawerSubPage.PAGE_MODE) },
        testTag = "drawer_row_page_mode"
      )
      DrawerRowDivider()
      DrawerNavRow(
        icon = Icons.Default.Translate,
        label = "Script",
        value = if (mushafScript == MushafScript.INDOPAK) "Indo-Pak" else "Uthmani",
        valueLanguage = ReaderTextLanguage.ENGLISH,
        goldAccent = goldAccent,
        onClick = { onOpenSubPage(DrawerSubPage.SCRIPT) },
        testTag = "drawer_row_script"
      )
      DrawerRowDivider()
      DrawerNavRow(
        icon = Icons.Default.Language,
        label = "Translation",
        value = if (isTranslationVisible) selectedTranslationBook.shortName else "Hidden",
        valueLanguage = if (isTranslationVisible) selectedTranslationBook.language else ReaderTextLanguage.ENGLISH,
        goldAccent = goldAccent,
        onClick = { onOpenSubPage(DrawerSubPage.TRANSLATION) },
        testTag = "drawer_row_translation"
      )
      DrawerRowDivider()
      DrawerNavRow(
        icon = Icons.AutoMirrored.Filled.MenuBook,
        label = "Tafseer",
        value = selectedTafsirBook.shortName,
        valueLanguage = selectedTafsirBook.language,
        goldAccent = goldAccent,
        onClick = { onOpenSubPage(DrawerSubPage.TAFSIR) },
        testTag = "drawer_row_tafseer"
      )
    }

    // 2. AUDIO
    DrawerSection(title = "AUDIO", goldAccent = goldAccent) {
      DrawerNavRow(
        icon = Icons.Default.GraphicEq,
        label = "Reciter",
        value = ReaderTextCatalog.qariShortName(activeQari),
        valueLanguage = ReaderTextLanguage.ENGLISH,
        goldAccent = goldAccent,
        onClick = { onOpenSubPage(DrawerSubPage.RECITER) },
        testTag = "drawer_row_reciter"
      )
      DrawerRowDivider()
      DrawerSpeedRow(
        currentSpeed = playbackSpeed,
        goldAccent = goldAccent,
        onSelectSpeed = onSelectPlaybackSpeed
      )
    }

    // 3. DISPLAY
    DrawerSection(title = "DISPLAY", goldAccent = goldAccent) {
      DrawerNavRow(
        icon = Icons.Default.FormatSize,
        label = "Font size",
        value = "${(pageScale * 100f).roundToInt()}% · ${(translationScale * 100f).roundToInt()}%",
        valueLanguage = ReaderTextLanguage.ENGLISH,
        goldAccent = goldAccent,
        onClick = { onOpenSubPage(DrawerSubPage.FONT_SIZE) },
        testTag = "drawer_row_font_size"
      )
      DrawerRowDivider()
      DrawerToggleRow(
        label = "Word meaning",
        checked = showWordMeaning,
        goldAccent = goldAccent,
        onCheckedChange = onToggleWordMeaning,
        testTag = "drawer_toggle_word_meaning"
      )
      DrawerRowDivider()
      DrawerToggleRow(
        label = "Roman reading",
        checked = showRomanReading,
        goldAccent = goldAccent,
        onCheckedChange = onToggleRomanReading,
        testTag = "drawer_toggle_roman_reading"
      )
    }

    // 4. THEME (6 swatches with active ring)
    DrawerSection(title = "THEME", goldAccent = goldAccent) {
      DrawerThemeSwatchesGrid(
        activeTheme = activeTheme,
        goldAccent = goldAccent,
        onSelectTheme = onSelectTheme
      )
    }

    // 5. About and sources
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .clip(DrawerCardShape)
        .background(noorColors.homeSubtleSurface)
        .border(1.dp, noorColors.cardBorder, DrawerCardShape)
    ) {
      DrawerNavRow(
        icon = Icons.Default.Info,
        label = "About and sources",
        value = null,
        valueLanguage = ReaderTextLanguage.ENGLISH,
        goldAccent = goldAccent,
        onClick = { onOpenSubPage(DrawerSubPage.ABOUT) },
        testTag = "drawer_row_about_sources"
      )
    }

    Spacer(modifier = Modifier.height(6.dp))
  }
}

@Composable
private fun DrawerSection(
  title: String,
  goldAccent: Color,
  content: @Composable () -> Unit
) {
  val noorColors = LocalNoorColors.current
  Column(
    modifier = Modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(6.dp)
  ) {
    Text(
      text = title,
      fontFamily = FontFamily.SansSerif,
      fontSize = 10.5.sp,
      fontWeight = FontWeight.Bold,
      letterSpacing = 1.1.sp,
      color = goldAccent,
      modifier = Modifier.padding(start = 4.dp)
    )
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .clip(DrawerCardShape)
        .background(noorColors.homeSubtleSurface)
        .border(1.dp, noorColors.cardBorder, DrawerCardShape)
    ) {
      content()
    }
  }
}

@Composable
internal fun DrawerRowDivider() {
  val noorColors = LocalNoorColors.current
  Box(
    modifier = Modifier
      .fillMaxWidth()
      .padding(horizontal = 12.dp)
      .height(1.dp)
      .background(noorColors.cardBorder.copy(alpha = 0.7f))
  )
}

@Composable
private fun DrawerSegmentedRow(
  label: String,
  leftLabel: String,
  rightLabel: String,
  isLeftSelected: Boolean,
  goldAccent: Color,
  onSelectLeft: () -> Unit,
  onSelectRight: () -> Unit,
  testTagPrefix: String
) {
  val noorColors = LocalNoorColors.current
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .heightIn(min = 48.dp)
      .padding(horizontal = 12.dp, vertical = 7.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween
  ) {
    Text(
      text = label,
      fontFamily = FontFamily.SansSerif,
      fontSize = 13.sp,
      fontWeight = FontWeight.Medium,
      color = MaterialTheme.colorScheme.onSurface,
      maxLines = 1,
      modifier = Modifier.padding(end = 8.dp)
    )

    Row(
      modifier = Modifier
        .clip(SegmentedTrackShape)
        .background(MaterialTheme.colorScheme.surface)
        .border(1.dp, noorColors.cardBorder, SegmentedTrackShape)
        .padding(2.dp),
      horizontalArrangement = Arrangement.spacedBy(2.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      SegmentedOptionButton(
        text = leftLabel,
        selected = isLeftSelected,
        goldAccent = goldAccent,
        onClick = onSelectLeft,
        testTag = "${testTagPrefix}_left"
      )
      SegmentedOptionButton(
        text = rightLabel,
        selected = !isLeftSelected,
        goldAccent = goldAccent,
        onClick = onSelectRight,
        testTag = "${testTagPrefix}_right"
      )
    }
  }
}

@Composable
private fun SegmentedOptionButton(
  text: String,
  selected: Boolean,
  goldAccent: Color,
  onClick: () -> Unit,
  testTag: String
) {
  val noorColors = LocalNoorColors.current
  val bg = if (selected) {
    goldAccent.copy(alpha = if (noorColors.isDark) 0.24f else 0.16f)
  } else {
    Color.Transparent
  }
  val ink = if (selected) {
    if (noorColors.isDark) noorColors.lightGold else Color(0xFF7A5410)
  } else {
    noorColors.mutedText
  }

  Box(
    modifier = Modifier
      .minimumInteractiveComponentSize()
      .clip(SegmentedPillShape)
      .background(bg)
      .then(
        if (selected) Modifier.border(1.dp, goldAccent.copy(alpha = 0.7f), SegmentedPillShape)
        else Modifier
      )
      .clickable(onClick = onClick)
      .padding(horizontal = 10.dp, vertical = 5.dp)
      .testTag(testTag),
    contentAlignment = Alignment.Center
  ) {
    Text(
      text = text,
      fontFamily = FontFamily.SansSerif,
      fontSize = 11.5.sp,
      fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
      color = ink,
      maxLines = 1,
      softWrap = false
    )
  }
}

@Composable
private fun DrawerNavRow(
  icon: ImageVector,
  label: String,
  value: String?,
  valueLanguage: ReaderTextLanguage,
  goldAccent: Color,
  onClick: () -> Unit,
  testTag: String
) {
  val noorColors = LocalNoorColors.current
  val urduFontFamily = LocalUrduFontFamily.current
  val isUrduValue = value != null &&
    (valueLanguage == ReaderTextLanguage.URDU || UrduFontManager.containsUrduCharacters(value))
  val isArabicValue = value != null && !isUrduValue && valueLanguage == ReaderTextLanguage.ARABIC
  val isRtlValue = isUrduValue || isArabicValue
  val baseStyle = LocalTextStyle.current

  Row(
    modifier = Modifier
      .fillMaxWidth()
      .heightIn(min = 48.dp)
      .clickable(onClick = onClick)
      .padding(horizontal = 12.dp, vertical = if (isUrduValue) 8.dp else 10.dp)
      .testTag(testTag),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(10.dp)
  ) {
    Icon(
      imageVector = icon,
      contentDescription = null,
      tint = goldAccent,
      modifier = Modifier.size(17.dp)
    )

    Text(
      text = label,
      fontFamily = FontFamily.SansSerif,
      fontSize = 13.sp,
      fontWeight = FontWeight.Medium,
      color = MaterialTheme.colorScheme.onSurface,
      maxLines = 1,
      modifier = Modifier.weight(1f, fill = false)
    )

    if (!value.isNullOrBlank()) {
      Box(
        modifier = Modifier
          .weight(1f)
          .padding(start = 6.dp),
        contentAlignment = Alignment.CenterEnd
      ) {
        CompositionLocalProvider(
          LocalLayoutDirection provides if (isRtlValue) LayoutDirection.Rtl else LayoutDirection.Ltr
        ) {
          Text(
            text = value,
            fontFamily = when {
              isUrduValue -> urduFontFamily
              isArabicValue -> NotoNaskhArabicFontFamily
              else -> FontFamily.SansSerif
            },
            fontSize = when {
              isUrduValue -> 11.5.sp
              isArabicValue -> 12.5.sp
              else -> 11.5.sp
            },
            lineHeight = when {
              isUrduValue -> 24.sp
              isArabicValue -> 18.sp
              else -> 15.sp
            },
            fontWeight = FontWeight.Normal,
            color = noorColors.mutedText,
            style = if (isUrduValue) baseStyle.copy(platformStyle = DrawerUrduPlatformStyle) else baseStyle,
            textAlign = if (isRtlValue) TextAlign.Right else TextAlign.End,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
        }
      }
    } else {
      Spacer(modifier = Modifier.weight(1f))
    }

    Icon(
      imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
      contentDescription = null,
      tint = noorColors.mutedText,
      modifier = Modifier.size(18.dp)
    )
  }
}

@Composable
private fun DrawerSpeedRow(
  currentSpeed: Float,
  goldAccent: Color,
  onSelectSpeed: (Float) -> Unit
) {
  val noorColors = LocalNoorColors.current
  val currentIdx = QuranAudioUrls.speedIndex(currentSpeed)
  val canDecrease = currentIdx > 0
  val canIncrease = currentIdx < QuranAudioUrls.SUPPORTED_SPEEDS.lastIndex

  Column(
    modifier = Modifier
      .fillMaxWidth()
      .padding(horizontal = 12.dp, vertical = 10.dp),
    verticalArrangement = Arrangement.spacedBy(8.dp)
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      Icon(
        imageVector = Icons.Default.Speed,
        contentDescription = null,
        tint = goldAccent,
        modifier = Modifier.size(17.dp)
      )
      Text(
        text = "Qari speed",
        fontFamily = FontFamily.SansSerif,
        fontSize = 13.sp,
        fontWeight = FontWeight.Medium,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.weight(1f)
      )

      // One-index stepper: `−`  `1.0x`  `+`
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
      ) {
        Box(
          modifier = Modifier
            .minimumInteractiveComponentSize()
            .size(30.dp)
            .clip(SpeedChipShape)
            .background(MaterialTheme.colorScheme.surface)
            .border(
              width = 1.dp,
              color = if (canDecrease) noorColors.cardBorder else noorColors.cardBorder.copy(alpha = 0.45f),
              shape = SpeedChipShape
            )
            .clickable(enabled = canDecrease) {
              onSelectSpeed(QuranAudioUrls.previousSpeed(currentSpeed))
            }
            .testTag("drawer_speed_minus"),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            imageVector = Icons.Default.Remove,
            contentDescription = "Decrease Qari speed",
            tint = if (canDecrease) MaterialTheme.colorScheme.onSurface else noorColors.mutedText.copy(alpha = 0.35f),
            modifier = Modifier.size(15.dp)
          )
        }

        Text(
          text = QuranAudioUrls.formatSpeed(currentSpeed),
          fontFamily = FontFamily.SansSerif,
          fontSize = 11.5.sp,
          fontWeight = FontWeight.Bold,
          color = goldAccent,
          textAlign = TextAlign.Center,
          modifier = Modifier
            .width(38.dp)
            .testTag("drawer_speed_value")
        )

        Box(
          modifier = Modifier
            .minimumInteractiveComponentSize()
            .size(30.dp)
            .clip(SpeedChipShape)
            .background(MaterialTheme.colorScheme.surface)
            .border(
              width = 1.dp,
              color = if (canIncrease) noorColors.cardBorder else noorColors.cardBorder.copy(alpha = 0.45f),
              shape = SpeedChipShape
            )
            .clickable(enabled = canIncrease) {
              onSelectSpeed(QuranAudioUrls.nextClampedSpeed(currentSpeed))
            }
            .testTag("drawer_speed_plus"),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            imageVector = Icons.Default.Add,
            contentDescription = "Increase Qari speed",
            tint = if (canIncrease) MaterialTheme.colorScheme.onSurface else noorColors.mutedText.copy(alpha = 0.35f),
            modifier = Modifier.size(15.dp)
          )
        }
      }
    }

    // 3x2 grid of all 6 short-step chips: 0.75x, 1.0x, 1.25x, 1.5x, 1.75x, 2.0x
    Column(
      modifier = Modifier.fillMaxWidth(),
      verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
      QuranAudioUrls.SUPPORTED_SPEEDS.chunked(3).forEach { speedRow ->
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
          speedRow.forEach { speed ->
            val label = QuranAudioUrls.formatSpeed(speed)
            val isSelected = QuranAudioUrls.formatSpeed(currentSpeed) == label
            Box(
              modifier = Modifier
                .weight(1f)
                .minimumInteractiveComponentSize()
                .clip(SpeedChipShape)
                .background(
                  if (isSelected) goldAccent.copy(alpha = if (noorColors.isDark) 0.24f else 0.16f)
                  else MaterialTheme.colorScheme.surface
                )
                .border(
                  width = 1.dp,
                  color = if (isSelected) goldAccent else noorColors.cardBorder,
                  shape = SpeedChipShape
                )
                .clickable { onSelectSpeed(speed) }
                .padding(vertical = 7.dp)
                .testTag("drawer_speed_${label.replace('.', '_')}"),
              contentAlignment = Alignment.Center
            ) {
              Text(
                text = label,
                fontFamily = FontFamily.SansSerif,
                fontSize = 11.5.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                color = if (isSelected) {
                  if (noorColors.isDark) noorColors.lightGold else Color(0xFF7A5410)
                } else {
                  MaterialTheme.colorScheme.onSurface
                },
                maxLines = 1,
                softWrap = false
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun DrawerToggleRow(
  label: String,
  checked: Boolean,
  goldAccent: Color,
  onCheckedChange: (Boolean) -> Unit,
  testTag: String
) {
  val noorColors = LocalNoorColors.current

  Row(
    modifier = Modifier
      .fillMaxWidth()
      .heightIn(min = 48.dp)
      .clickable { onCheckedChange(!checked) }
      .padding(horizontal = 12.dp, vertical = 4.dp)
      .testTag(testTag),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween
  ) {
    Text(
      text = label,
      fontFamily = FontFamily.SansSerif,
      fontSize = 13.sp,
      fontWeight = FontWeight.Medium,
      color = MaterialTheme.colorScheme.onSurface,
      modifier = Modifier
        .weight(1f)
        .padding(end = 8.dp)
    )
    Switch(
      checked = checked,
      onCheckedChange = onCheckedChange,
      colors = SwitchDefaults.colors(
        checkedThumbColor = if (noorColors.isDark) MaterialTheme.colorScheme.background else Color.White,
        checkedTrackColor = goldAccent,
        uncheckedThumbColor = noorColors.mutedText,
        uncheckedTrackColor = MaterialTheme.colorScheme.surface,
        uncheckedBorderColor = noorColors.cardBorder
      )
    )
  }
}

@Composable
private fun DrawerThemeSwatchesGrid(
  activeTheme: AppTheme,
  goldAccent: Color,
  onSelectTheme: (AppTheme) -> Unit
) {
  Column(
    modifier = Modifier
      .fillMaxWidth()
      .padding(horizontal = 10.dp, vertical = 12.dp),
    verticalArrangement = Arrangement.spacedBy(10.dp)
  ) {
    OrderedThemeSwatches.chunked(3).forEach { rowItems ->
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
      ) {
        rowItems.forEach { swatch ->
          val isSelected = activeTheme == swatch.theme
          Column(
            modifier = Modifier
              .weight(1f)
              .minimumInteractiveComponentSize()
              .clip(RoundedCornerShape(10.dp))
              .clickable { onSelectTheme(swatch.theme) }
              .padding(vertical = 4.dp)
              .testTag("drawer_theme_${swatch.theme.name}"),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(5.dp)
          ) {
            Box(
              modifier = Modifier
                .size(34.dp)
                .then(
                  if (isSelected) {
                    Modifier
                      .border(2.dp, goldAccent, CircleShape)
                      .padding(3.dp)
                  } else {
                    Modifier.border(1.dp, Color.Gray.copy(alpha = 0.35f), CircleShape)
                  }
                )
                .clip(CircleShape)
                .background(
                  Brush.linearGradient(listOf(swatch.bgColor, swatch.bgColor, swatch.accentColor))
                ),
              contentAlignment = Alignment.Center
            ) {
              if (isSelected) {
                Icon(
                  imageVector = Icons.Default.Check,
                  contentDescription = "Active theme",
                  tint = if (swatch.theme.isDark) Color.White else swatch.accentColor,
                  modifier = Modifier.size(14.dp)
                )
              }
            }
            Text(
              text = swatch.label,
              fontFamily = FontFamily.SansSerif,
              fontSize = 10.sp,
              fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
              color = if (isSelected) goldAccent else MaterialTheme.colorScheme.onSurface,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              textAlign = TextAlign.Center
            )
          }
        }
      }
    }
  }
}
