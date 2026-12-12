package com.example.ui.reader

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.MutatePriority
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.audio.AudioPlaybackMode
import com.example.audio.AudioPlaybackState
import com.example.audio.AyahPlaybackLoopMode
import com.example.audio.QariInfo
import com.example.data.repository.PreferencesRepository
import com.example.model.MushafScript
import com.example.model.ReadingMode
import com.example.model.WordTranslation
import com.example.ui.reader.components.AudioPlaybackModeDock
import com.example.ui.reader.components.AyahCard
import com.example.ui.reader.components.QariSelectorPanel
import com.example.ui.reader.components.ReaderZoomPopoverDialog
import com.example.ui.reader.components.TafseerCascadingMenuDialog
import com.example.ui.reader.components.TranslationCascadingMenuDialog
import com.example.ui.reader.state.rememberReadingViewStateManager
import com.example.ui.theme.CrescentThemeCyclePillButton
import com.example.ui.theme.LocalNoorColors
import java.util.Locale
import kotlin.math.abs
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

private val CompactHeaderPillShape = RoundedCornerShape(6.dp)
private val L2BarPillShape = RoundedCornerShape(7.dp)
private val LangBadgeShape = RoundedCornerShape(4.dp)

@Composable
fun QuranReaderScreen(
  viewModel: ReaderViewModel,
  preferencesRepository: PreferencesRepository,
  juzNumber: Int = 0,
  surahNumber: Int = 0,
  initialAyahIndex: Int = 0,
  onNavigateBack: () -> Unit,
  modifier: Modifier = Modifier
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val audioState by viewModel.audioState.collectAsStateWithLifecycle()
  val arabicFontSize by preferencesRepository.arabicFontSize.collectAsStateWithLifecycle()
  val translationFontSize by preferencesRepository.translationFontSize.collectAsStateWithLifecycle()
  val autoScrollSpeed by preferencesRepository.autoScrollSpeed.collectAsStateWithLifecycle()

  var showQariPanel by remember { mutableStateOf(false) }
  var showZoomPopover by remember { mutableStateOf(false) }
  var showTafseerMenu by remember { mutableStateOf(false) }
  var showTranslationMenu by remember { mutableStateOf(false) }

  // Collapsible Audio Drawer starts OPEN at top and auto-folds on scroll or Auto-Scroll start
  var isAudioDrawerOpen by remember { mutableStateOf(true) }
  var drawerOpenedAtScrollPos by remember { mutableIntStateOf(0) }

  DisposableEffect(Unit) {
    onDispose {
      viewModel.stopAudio()
      viewModel.closeAutoScroll()
    }
  }

  LaunchedEffect(juzNumber, surahNumber, initialAyahIndex) {
    isAudioDrawerOpen = true
    drawerOpenedAtScrollPos = 0
    if (surahNumber > 0) {
      viewModel.loadSurah(surahNumber, initialAyahIndex)
    } else {
      viewModel.loadJuz(juzNumber.coerceIn(1, 30), initialAyahIndex)
    }
  }

  // Automatically fold the Audio drawer whenever Auto-Scroll activates
  LaunchedEffect(uiState.isAutoScrollActive) {
    if (uiState.isAutoScrollActive) {
      isAudioDrawerOpen = false
    }
  }

  val viewStateManager = rememberReadingViewStateManager(
    currentMode = uiState.readingMode,
    initialAyahIndex = initialAyahIndex,
    totalAyahs = uiState.ayahs.size,
    onModeChanged = { mode -> viewModel.setReadingMode(mode) },
    onAyahChanged = { index -> viewModel.onAyahVisible(index) }
  )

  // Smart Scroll Auto-Fold: folds when scrolling down into Ayahs, re-opens smoothly at top
  LaunchedEffect(viewStateManager.lazyListState, viewStateManager.currentMode) {
    if (viewStateManager.currentMode != ReadingMode.CONTINUOUS) return@LaunchedEffect
    var wasScrolledDown = false
    snapshotFlow {
      val idx = viewStateManager.lazyListState.firstVisibleItemIndex
      val off = viewStateManager.lazyListState.firstVisibleItemScrollOffset
      idx to off
    }.collect { (index, offset) ->
      val approxPos = index * 10000 + offset
      val isScrolledDown = index > 0 || offset > 72
      val isAtTop = index == 0 && offset < 24

      if (isScrolledDown && !wasScrolledDown) {
        isAudioDrawerOpen = false
      } else if (isScrolledDown && isAudioDrawerOpen && (approxPos - drawerOpenedAtScrollPos) > 140) {
        // User manually opened the drawer mid-Surah and then resumed scrolling down
        isAudioDrawerOpen = false
      } else if (isAtTop && wasScrolledDown && !uiState.isAutoScrollActive) {
        isAudioDrawerOpen = true
        drawerOpenedAtScrollPos = 0
      }

      if (isScrolledDown) {
        wasScrolledDown = true
      } else if (isAtTop) {
        wasScrolledDown = false
      }
    }
  }

  // Smoothly scroll the active Ayah card into view 160ms AFTER playback begins so word #1 never stutters
  LaunchedEffect(audioState.activeVerseKey, audioState.mode, uiState.ayahs) {
    val activeKey = audioState.activeVerseKey
    if (audioState.mode == AudioPlaybackMode.FULL_AYAH && activeKey != null && uiState.ayahs.isNotEmpty()) {
      val targetIndex = uiState.ayahs.indexOfFirst { it.verseKey == activeKey }
      if (targetIndex >= 0) {
        delay(160L)
        when (viewStateManager.currentMode) {
          ReadingMode.CONTINUOUS -> {
            val isAlreadyFirstVisible =
              viewStateManager.lazyListState.firstVisibleItemIndex == targetIndex &&
                viewStateManager.lazyListState.firstVisibleItemScrollOffset < 64
            if (!isAlreadyFirstVisible) {
              viewStateManager.lazyListState.animateScrollToItem(targetIndex)
            }
          }
          ReadingMode.SWIPE -> {
            if (viewStateManager.pagerState.currentPage != targetIndex) {
              viewStateManager.pagerState.animateScrollToPage(targetIndex)
            }
          }
        }
      }
    }
  }

  val noorColors = LocalNoorColors.current
  val headerTitle = when {
    uiState.currentSurah != null -> uiState.currentSurah!!.nameSimple
    surahNumber > 0 -> String.format(Locale.US, "Surah %d", surahNumber)
    else -> String.format(Locale.US, "Parah %d", juzNumber.coerceIn(1, 30))
  }
  val ayahCountLabel = when {
    uiState.ayahs.isNotEmpty() -> String.format(Locale.US, "%d Ayahs", uiState.ayahs.size)
    uiState.currentSurah != null -> String.format(Locale.US, "%d Ayahs", uiState.currentSurah!!.versesCount)
    else -> "Loading..."
  }

  val translationHeaderLabel = uiState.selectedTranslationBook.name

  Box(modifier = modifier.fillMaxSize()) {
    Scaffold(
      containerColor = MaterialTheme.colorScheme.background,
      topBar = {
        ReaderConstantStickyHeader(
          title = headerTitle,
          ayahCountText = ayahCountLabel,
          pageScale = uiState.pageScale,
          isAutoScrollExpanded = uiState.isAutoScrollActive,
          isAutoScrollPlaying = uiState.isAutoScrollPlaying,
          autoScrollSpeed = autoScrollSpeed.coerceIn(1f, 5f).toInt(),
          tafsirLanguageBadge = uiState.selectedTafsirBook.language.badge,
          isTafsirVisible = uiState.isTafsirVisible,
          translationLanguageBadge = uiState.selectedTranslationBook.language.badge,
          isAudioDrawerOpen = isAudioDrawerOpen,
          selectedLoopMode = audioState.loopMode,
          repeatCount = audioState.repeatCount,
          playbackSpeed = audioState.playbackSpeed,
          activeQari = uiState.activeQari,
          onNavigateBack = onNavigateBack,
          onOpenZoomPopover = { showZoomPopover = true },
          onExpandAutoScroll = {
            isAudioDrawerOpen = false
            viewModel.startAutoScroll()
          },
          onToggleAutoScrollPlay = { viewModel.toggleAutoScrollPlay() },
          onDecreaseAutoScrollSpeed = { viewModel.decreaseAutoScrollSpeed() },
          onIncreaseAutoScrollSpeed = { viewModel.increaseAutoScrollSpeed() },
          onCloseAutoScroll = { viewModel.closeAutoScroll() },
          onToggleTheme = { viewModel.toggleThemeMode(noorColors.isDark) },
          onOpenTafseerMenu = { showTafseerMenu = true },
          onOpenTranslationMenu = { showTranslationMenu = true },
          onToggleAudioDrawer = {
            val next = !isAudioDrawerOpen
            isAudioDrawerOpen = next
            if (next) {
              drawerOpenedAtScrollPos =
                viewStateManager.lazyListState.firstVisibleItemIndex * 10000 +
                  viewStateManager.lazyListState.firstVisibleItemScrollOffset
            }
          },
          onOpenQariSelector = { showQariPanel = true },
          onSelectLoopMode = { mode -> viewModel.setPlaybackLoopMode(mode) },
          onCyclePlaybackSpeed = { viewModel.cyclePlaybackSpeed() }
        )
      }
    ) { innerPadding ->
      Box(
        modifier = Modifier
          .fillMaxSize()
          .padding(innerPadding)
          .background(MaterialTheme.colorScheme.background)
      ) {
        if (uiState.isLoading) {
          Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
          ) {
            CircularProgressIndicator(
              color = noorColors.emeraldAccent,
              modifier = Modifier.testTag("reader_loading_spinner")
            )
          }
        } else if (uiState.ayahs.isEmpty()) {
          Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
          ) {
            Text(
              text = "No Ayahs available for this selection",
              style = MaterialTheme.typography.bodyLarge,
              color = noorColors.mutedText
            )
          }
        } else {
          AnimatedContent(
            targetState = viewStateManager.currentMode,
            transitionSpec = {
              fadeIn(animationSpec = tween(200)) togetherWith fadeOut(animationSpec = tween(150))
            },
            label = "reading_mode_switch_transition",
            modifier = Modifier.fillMaxSize()
          ) { activeMode ->
            when (activeMode) {
              ReadingMode.CONTINUOUS -> {
                ContinuousReaderView(
                  ayahs = uiState.ayahs,
                  listState = viewStateManager.lazyListState,
                  bookmarkedKeys = uiState.bookmarkedVerseKeys,
                  arabicFontSize = arabicFontSize,
                  translationFontSize = translationFontSize,
                  pageScale = uiState.pageScale,
                  mushafScript = uiState.mushafScript,
                  showTransliteration = uiState.showWordTransliteration,
                  translationOverrides = uiState.translationOverrides,
                  translationLabel = translationHeaderLabel,
                  isTranslationRtl = uiState.selectedTranslationBook.language.isRtl,
                  expandedTafsirVerseKeys = uiState.expandedTafsirVerseKeys,
                  tafseerLabel = uiState.selectedTafsirBook.name,
                  tafseerAuthor = uiState.selectedTafsirBook.author,
                  tafsirOverrides = uiState.tafsirOverrides,
                  isTafseerRtl = uiState.selectedTafsirBook.language.isRtl,
                  isLoadingTafseer = uiState.isLoadingTafsir,
                  onToggleAyahTafseer = { verseKey -> viewModel.toggleAyahTafsir(verseKey) },
                  onCloseAyahTafseer = { verseKey -> viewModel.closeAyahTafsir(verseKey) },
                  audioState = audioState,
                  isAutoScrollActive = uiState.isAutoScrollActive,
                  isAutoScrollPlaying = uiState.isAutoScrollPlaying,
                  autoScrollSpeed = autoScrollSpeed.coerceIn(1f, 5f),
                  onToggleBookmark = { ayah -> viewModel.toggleBookmark(ayah) },
                  onTogglePlayAyah = { ayah -> viewModel.togglePlayAyah(ayah) },
                  onSeekAyah = { ayah, fraction -> viewModel.seekAyah(ayah, fraction) },
                  onWordClick = { ayah, word -> viewModel.playWord(ayah, word) },
                  onAyahVisible = { index -> viewStateManager.onAyahVisible(index) },
                  onPauseAutoScroll = { viewModel.pauseAutoScroll() }
                )
              }
              ReadingMode.SWIPE -> {
                SwipeReaderView(
                  ayahs = uiState.ayahs,
                  pagerState = viewStateManager.pagerState,
                  bookmarkedKeys = uiState.bookmarkedVerseKeys,
                  arabicFontSize = arabicFontSize,
                  translationFontSize = translationFontSize,
                  pageScale = uiState.pageScale,
                  mushafScript = uiState.mushafScript,
                  showTransliteration = uiState.showWordTransliteration,
                  translationOverrides = uiState.translationOverrides,
                  translationLabel = translationHeaderLabel,
                  isTranslationRtl = uiState.selectedTranslationBook.language.isRtl,
                  expandedTafsirVerseKeys = uiState.expandedTafsirVerseKeys,
                  tafseerLabel = uiState.selectedTafsirBook.name,
                  tafseerAuthor = uiState.selectedTafsirBook.author,
                  tafsirOverrides = uiState.tafsirOverrides,
                  isTafseerRtl = uiState.selectedTafsirBook.language.isRtl,
                  isLoadingTafseer = uiState.isLoadingTafsir,
                  onToggleAyahTafseer = { verseKey -> viewModel.toggleAyahTafsir(verseKey) },
                  onCloseAyahTafseer = { verseKey -> viewModel.closeAyahTafsir(verseKey) },
                  audioState = audioState,
                  onToggleBookmark = { ayah -> viewModel.toggleBookmark(ayah) },
                  onTogglePlayAyah = { ayah -> viewModel.togglePlayAyah(ayah) },
                  onSeekAyah = { ayah, fraction -> viewModel.seekAyah(ayah, fraction) },
                  onWordClick = { ayah, word -> viewModel.playWord(ayah, word) },
                  onPageChanged = { index -> viewStateManager.onAyahVisible(index) }
                )
              }
            }
          }
        }

        // Transient Audio Error Notice
        AnimatedVisibility(
          visible = audioState.errorMessage != null,
          enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
          exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
          modifier = Modifier
            .align(Alignment.BottomCenter)
            .padding(horizontal = 20.dp, vertical = 24.dp)
        ) {
          Box(
            modifier = Modifier
              .clip(RoundedCornerShape(12.dp))
              .background(MaterialTheme.colorScheme.errorContainer)
              .border(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
              .padding(horizontal = 14.dp, vertical = 10.dp)
          ) {
            Text(
              text = audioState.errorMessage.orEmpty(),
              style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
              color = MaterialTheme.colorScheme.onErrorContainer
            )
          }
        }
      }
    }

    // Popover & 2-Step Cascading Header Menus
    if (showZoomPopover) {
      ReaderZoomPopoverDialog(
        pageScale = uiState.pageScale,
        onScaleChange = { scale -> viewModel.setPageScale(scale) },
        onReset = { viewModel.resetPageScale() },
        onDismiss = { showZoomPopover = false }
      )
    }

    if (showTafseerMenu) {
      TafseerCascadingMenuDialog(
        selectedBook = uiState.selectedTafsirBook,
        isTafsirVisible = uiState.isTafsirVisible,
        onToggleTafsirVisible = { visible -> viewModel.setTafsirVisible(visible) },
        onSelectBook = { book -> viewModel.selectTafsirBook(book) },
        onDismiss = { showTafseerMenu = false }
      )
    }

    if (showTranslationMenu) {
      TranslationCascadingMenuDialog(
        selectedBook = uiState.selectedTranslationBook,
        onSelectBook = { book -> viewModel.selectTranslationBook(book) },
        onDismiss = { showTranslationMenu = false }
      )
    }

    // Top-Down Full-Screen Ranked Qari Selector Panel
    AnimatedVisibility(
      visible = showQariPanel,
      enter = slideInVertically(
        initialOffsetY = { -it },
        animationSpec = tween(durationMillis = 280)
      ) + fadeIn(animationSpec = tween(220)),
      exit = slideOutVertically(
        targetOffsetY = { -it },
        animationSpec = tween(durationMillis = 240)
      ) + fadeOut(animationSpec = tween(180)),
      modifier = Modifier.fillMaxSize()
    ) {
      QariSelectorPanel(
        selectedQari = uiState.activeQari,
        onSelectQari = { qari -> viewModel.selectQari(qari) },
        onDismiss = { showQariPanel = false }
      )
    }
  }
}

/**
 * Compact Sticky Top Header (Row 1 + Row 2 `l2-bar` + Smart Auto-Fold Collapsible Audio Drawer):
 * - Row 1 (`40.dp` min-height): Back (`27.dp`), Roboto Medium `15.sp` Surah title, muted `11.sp` Ayah count
 *   (hidden while Auto-Scroll expands inline), plus `26.dp` height (`6.dp` radius) `Aa` Zoom,
 *   `Auto-Scroll`, and 6-Theme Crescent Moon & Star switcher pills.
 * - Row 2 (`l2-bar`): `Tafseer [EN/AR/UR] ▸`, `Translation [EN/UR/AR] ▸`, and right-aligned
 *   `🔊 Audio: [Mode] ▾` toggle pill (`28.dp` height).
 * - Below Row 2: Smooth AnimatedVisibility collapsible Audio drawer with Qari selector, live status,
 *   3-segment mode switcher (`Once | Repeat | Auto-Next`), and speed cycle (`0.75x..1.5x`).
 */
@Composable
private fun ReaderConstantStickyHeader(
  title: String,
  ayahCountText: String,
  pageScale: Float,
  isAutoScrollExpanded: Boolean,
  isAutoScrollPlaying: Boolean,
  autoScrollSpeed: Int,
  tafsirLanguageBadge: String,
  isTafsirVisible: Boolean,
  translationLanguageBadge: String,
  isAudioDrawerOpen: Boolean,
  selectedLoopMode: AyahPlaybackLoopMode,
  repeatCount: Int,
  playbackSpeed: Float,
  activeQari: QariInfo,
  onNavigateBack: () -> Unit,
  onOpenZoomPopover: () -> Unit,
  onExpandAutoScroll: () -> Unit,
  onToggleAutoScrollPlay: () -> Unit,
  onDecreaseAutoScrollSpeed: () -> Unit,
  onIncreaseAutoScrollSpeed: () -> Unit,
  onCloseAutoScroll: () -> Unit,
  onToggleTheme: () -> Unit,
  onOpenTafseerMenu: () -> Unit,
  onOpenTranslationMenu: () -> Unit,
  onToggleAudioDrawer: () -> Unit,
  onOpenQariSelector: () -> Unit,
  onSelectLoopMode: (AyahPlaybackLoopMode) -> Unit,
  onCyclePlaybackSpeed: () -> Unit
) {
  val noorColors = LocalNoorColors.current
  val accentColor = if (noorColors.isDark) noorColors.primaryGold else noorColors.emeraldAccent

  Column(
    modifier = Modifier
      .fillMaxWidth()
      .background(MaterialTheme.colorScheme.surface)
      .statusBarsPadding()
      .testTag("reader_constant_sticky_header")
  ) {
    // Row 1 (`40.dp` min-height)
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .heightIn(min = 40.dp)
        .padding(start = 10.dp, end = 10.dp, top = 5.dp, bottom = 5.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween
    ) {
      // Left: Back (`27.dp`) + Surah Title (`Roboto` Medium `15.sp`) + Muted Ayah Count (`11.sp`)
      Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
          .weight(1f)
          .padding(end = 6.dp)
      ) {
        Box(
          modifier = Modifier
            .size(27.dp)
            .clip(CompactHeaderPillShape)
            .background(noorColors.homeSubtleSurface)
            .border(1.dp, noorColors.cardBorder, CompactHeaderPillShape)
            .clickable(onClick = onNavigateBack)
            .testTag("reader_back_button"),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = "Back",
            tint = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.size(16.dp)
          )
        }

        Spacer(modifier = Modifier.width(8.dp))

        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          modifier = Modifier.weight(1f)
        ) {
          Text(
            text = title,
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Medium,
            fontSize = 15.sp,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false)
          )

          if (!isAutoScrollExpanded) {
            Text(
              text = ayahCountText,
              fontFamily = FontFamily.SansSerif,
              fontWeight = FontWeight.Normal,
              fontSize = 11.sp,
              color = noorColors.mutedText,
              maxLines = 1,
              softWrap = false,
              modifier = Modifier.testTag("reader_ayah_count_label")
            )
          }
        }
      }

      // Right: Compact `26.dp` height (`6.dp` radius) Action Pills: `Aa`, `Auto-Scroll`, 6-Theme Switcher
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
      ) {
        // 1. `Aa` Zoom Button
        val isZoomed = abs(pageScale - 1.0f) > 0.01f
        Box(
          modifier = Modifier
            .height(26.dp)
            .clip(CompactHeaderPillShape)
            .background(if (isZoomed) noorColors.badgeBackground else noorColors.homeSubtleSurface)
            .border(
              width = 1.dp,
              color = if (isZoomed) accentColor else noorColors.cardBorder,
              shape = CompactHeaderPillShape
            )
            .clickable(onClick = onOpenZoomPopover)
            .padding(horizontal = 7.dp)
            .testTag("reader_zoom_button"),
          contentAlignment = Alignment.Center
        ) {
          Text(
            text = "Aa",
            fontFamily = FontFamily.SansSerif,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = if (isZoomed) accentColor else MaterialTheme.colorScheme.onSurface,
            maxLines = 1
          )
        }

        // 2. Compact-to-Expandable `Auto-Scroll` Trigger / Inline Capsule
        ExpandableAutoScrollPill(
          isExpanded = isAutoScrollExpanded,
          isPlaying = isAutoScrollPlaying,
          speed = autoScrollSpeed,
          onExpand = onExpandAutoScroll,
          onTogglePlay = onToggleAutoScrollPlay,
          onDecreaseSpeed = onDecreaseAutoScrollSpeed,
          onIncreaseSpeed = onIncreaseAutoScrollSpeed,
          onClose = onCloseAutoScroll
        )

        // 3. Existing 6-Theme Crescent Moon & Star Switcher Button (compact `26.dp`, `6.dp` radius)
        CrescentThemeCyclePillButton(
          appTheme = noorColors.appTheme,
          onClick = onToggleTheme,
          compact = true,
          modifier = Modifier.testTag("reader_theme_toggle_pill")
        )
      }
    }

    // Subtle hairline between Row 1 and Row 2 (`l2-bar`)
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .height(1.dp)
        .background(noorColors.cardBorder.copy(alpha = 0.65f))
    )

    // Row 2 (`l2-bar`): `Tafseer ▸`, `Translation ▸`, and Right-Aligned `🔊 Audio: Once ▾`
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 10.dp, vertical = 5.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        modifier = Modifier.weight(1f, fill = false)
      ) {
        L2CascadingMenuPill(
          label = "Tafseer",
          langBadge = tafsirLanguageBadge,
          isActive = isTafsirVisible,
          onClick = onOpenTafseerMenu,
          testTag = "reader_tafseer_pill"
        )

        L2CascadingMenuPill(
          label = "Translation",
          langBadge = translationLanguageBadge,
          isActive = false,
          onClick = onOpenTranslationMenu,
          testTag = "reader_translation_pill"
        )
      }

      Spacer(modifier = Modifier.width(5.dp))

      // Right-Aligned `🔊 Audio: [Mode] ▾` Toggle Pill (`28.dp` height)
      AudioDrawerTogglePill(
        modeLabel = selectedLoopMode.label,
        isOpen = isAudioDrawerOpen,
        onClick = onToggleAudioDrawer
      )
    }

    // Smart Auto-Fold Collapsible Audio Drawer
    AudioPlaybackModeDock(
      isExpanded = isAudioDrawerOpen,
      selectedMode = selectedLoopMode,
      repeatCount = repeatCount,
      playbackSpeed = playbackSpeed,
      activeQari = activeQari,
      onOpenQariSelector = onOpenQariSelector,
      onSelectMode = onSelectLoopMode,
      onCycleSpeed = onCyclePlaybackSpeed
    )

    // Hairline divider cleanly separating sticky header from scrolling verses
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .height(1.dp)
        .background(noorColors.cardBorder)
    )
  }
}

/**
 * Row 2 (`l2-bar`) `28.dp` height pill displaying label + active language badge (`EN` / `AR` / `UR`) + `▸`.
 */
@Composable
private fun L2CascadingMenuPill(
  label: String,
  langBadge: String,
  isActive: Boolean,
  onClick: () -> Unit,
  testTag: String
) {
  val noorColors = LocalNoorColors.current
  val accentColor = if (noorColors.isDark) noorColors.primaryGold else noorColors.emeraldAccent

  Row(
    modifier = Modifier
      .height(28.dp)
      .clip(L2BarPillShape)
      .background(if (isActive) noorColors.badgeBackground else noorColors.homeSubtleSurface)
      .border(
        width = 1.dp,
        color = if (isActive) accentColor.copy(alpha = 0.7f) else noorColors.cardBorder,
        shape = L2BarPillShape
      )
      .clickable(onClick = onClick)
      .padding(start = 7.dp, end = 4.dp)
      .testTag(testTag),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(4.dp)
  ) {
    Text(
      text = label,
      fontFamily = FontFamily.SansSerif,
      fontSize = 11.sp,
      fontWeight = FontWeight.Medium,
      color = if (isActive) accentColor else MaterialTheme.colorScheme.onSurface,
      maxLines = 1,
      softWrap = false
    )

    Box(
      modifier = Modifier
        .clip(LangBadgeShape)
        .background(
          if (isActive) accentColor.copy(alpha = 0.16f)
          else MaterialTheme.colorScheme.surface
        )
        .border(
          width = 0.75.dp,
          color = if (isActive) accentColor.copy(alpha = 0.5f) else noorColors.cardBorder,
          shape = LangBadgeShape
        )
        .padding(horizontal = 3.5.dp, vertical = 1.dp),
      contentAlignment = Alignment.Center
    ) {
      Text(
        text = langBadge,
        fontFamily = FontFamily.SansSerif,
        fontSize = 9.sp,
        fontWeight = FontWeight.Bold,
        color = if (isActive) accentColor else noorColors.primaryGold,
        maxLines = 1
      )
    }

    Icon(
      imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
      contentDescription = "Open $label menu",
      tint = if (isActive) accentColor else noorColors.mutedText,
      modifier = Modifier.size(13.dp)
    )
  }
}

/**
 * Right-aligned `🔊 Audio: [Once/Repeat/Auto-Next] ▾` toggle pill (`28.dp` height) with rotating chevron.
 */
@Composable
private fun AudioDrawerTogglePill(
  modeLabel: String,
  isOpen: Boolean,
  onClick: () -> Unit
) {
  val noorColors = LocalNoorColors.current
  val accentColor = if (noorColors.isDark) noorColors.primaryGold else noorColors.emeraldAccent
  val arrowRotation by animateFloatAsState(
    targetValue = if (isOpen) 180f else 0f,
    animationSpec = tween(200),
    label = "audio_drawer_chevron_rotation"
  )

  Row(
    modifier = Modifier
      .height(28.dp)
      .clip(L2BarPillShape)
      .background(if (isOpen) noorColors.badgeBackground else noorColors.homeSubtleSurface)
      .border(
        width = 1.dp,
        color = if (isOpen) noorColors.primaryGold.copy(alpha = 0.65f) else noorColors.cardBorder,
        shape = L2BarPillShape
      )
      .clickable(onClick = onClick)
      .padding(start = 7.dp, end = 5.dp)
      .testTag("reader_audio_drawer_toggle"),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(3.dp)
  ) {
    Icon(
      imageVector = Icons.AutoMirrored.Filled.VolumeUp,
      contentDescription = null,
      tint = if (isOpen) noorColors.primaryGold else accentColor,
      modifier = Modifier.size(13.dp)
    )
    Text(
      text = "Audio: $modeLabel",
      fontFamily = FontFamily.SansSerif,
      fontSize = 11.sp,
      fontWeight = FontWeight.SemiBold,
      color = if (isOpen) {
        if (noorColors.isDark) noorColors.lightGold else noorColors.emeraldAccent
      } else {
        MaterialTheme.colorScheme.onSurface
      },
      maxLines = 1,
      softWrap = false
    )
    Icon(
      imageVector = Icons.Default.KeyboardArrowDown,
      contentDescription = if (isOpen) "Fold Audio Drawer" else "Expand Audio Drawer",
      tint = if (isOpen) noorColors.primaryGold else noorColors.mutedText,
      modifier = Modifier
        .size(14.dp)
        .rotate(arrowRotation)
    )
  }
}

/**
 * Compact `26.dp` (`6.dp` radius) Auto-Scroll Trigger that transforms inline into a compact capsule
 * (`⏸/▶`, `−`, `2x` speed `1x–5x`, `+`, `✕`).
 */
@Composable
private fun ExpandableAutoScrollPill(
  isExpanded: Boolean,
  isPlaying: Boolean,
  speed: Int,
  onExpand: () -> Unit,
  onTogglePlay: () -> Unit,
  onDecreaseSpeed: () -> Unit,
  onIncreaseSpeed: () -> Unit,
  onClose: () -> Unit
) {
  val noorColors = LocalNoorColors.current
  val accentColor = if (noorColors.isDark) noorColors.primaryGold else noorColors.emeraldAccent

  Box(
    modifier = Modifier
      .animateContentSize(animationSpec = tween(200))
      .height(26.dp)
      .clip(CompactHeaderPillShape)
      .background(
        if (isExpanded) {
          accentColor.copy(alpha = if (noorColors.isDark) 0.16f else 0.11f)
        } else {
          noorColors.homeSubtleSurface
        }
      )
      .border(
        width = 1.dp,
        color = if (isExpanded) accentColor else noorColors.cardBorder,
        shape = CompactHeaderPillShape
      ),
    contentAlignment = Alignment.Center
  ) {
    if (!isExpanded) {
      Box(
        modifier = Modifier
          .height(26.dp)
          .clickable(onClick = onExpand)
          .padding(horizontal = 8.dp)
          .testTag("auto_scroll_expand_pill"),
        contentAlignment = Alignment.Center
      ) {
        Text(
          text = "Auto-Scroll",
          fontFamily = FontFamily.SansSerif,
          fontWeight = FontWeight.SemiBold,
          color = if (noorColors.isDark) noorColors.lightGold else noorColors.emeraldAccent,
          fontSize = 11.sp,
          maxLines = 1
        )
      }
    } else {
      Row(
        modifier = Modifier
          .height(26.dp)
          .padding(horizontal = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp)
      ) {
        // Play/Pause button
        Box(
          modifier = Modifier
            .size(20.dp)
            .clip(CircleShape)
            .background(accentColor)
            .clickable(onClick = onTogglePlay)
            .testTag("auto_scroll_play_pause_button"),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
            contentDescription = if (isPlaying) "Pause Auto-Scroll" else "Resume Auto-Scroll",
            tint = if (noorColors.isDark) MaterialTheme.colorScheme.background else Color.White,
            modifier = Modifier.size(13.dp)
          )
        }

        // Decrease Speed (−)
        val canDecrease = speed > 1
        Box(
          modifier = Modifier
            .size(20.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, noorColors.cardBorder, CircleShape)
            .clickable(enabled = canDecrease, onClick = onDecreaseSpeed)
            .testTag("auto_scroll_speed_minus"),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            imageVector = Icons.Default.Remove,
            contentDescription = "Decrease Auto-Scroll Speed",
            tint = if (canDecrease) MaterialTheme.colorScheme.onSurface else noorColors.mutedText.copy(alpha = 0.35f),
            modifier = Modifier.size(12.dp)
          )
        }

        // Live Speed Readout (1x..5x)
        Text(
          text = String.format(Locale.US, "%dx", speed),
          fontFamily = FontFamily.SansSerif,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSurface,
          fontSize = 10.5.sp,
          modifier = Modifier
            .padding(horizontal = 1.dp)
            .testTag("auto_scroll_speed_label")
        )

        // Increase Speed (+)
        val canIncrease = speed < 5
        Box(
          modifier = Modifier
            .size(20.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, noorColors.cardBorder, CircleShape)
            .clickable(enabled = canIncrease, onClick = onIncreaseSpeed)
            .testTag("auto_scroll_speed_plus"),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            imageVector = Icons.Default.Add,
            contentDescription = "Increase Auto-Scroll Speed",
            tint = if (canIncrease) MaterialTheme.colorScheme.onSurface else noorColors.mutedText.copy(alpha = 0.35f),
            modifier = Modifier.size(12.dp)
          )
        }

        // Close (✕)
        Box(
          modifier = Modifier
            .size(20.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, noorColors.cardBorder, CircleShape)
            .clickable(onClick = onClose)
            .testTag("auto_scroll_close_button"),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            imageVector = Icons.Default.Close,
            contentDescription = "Stop & Close Auto-Scroll",
            tint = noorColors.mutedText,
            modifier = Modifier.size(12.dp)
          )
        }
      }
    }
  }
}

@Composable
private fun ContinuousReaderView(
  ayahs: List<com.example.model.Ayah>,
  listState: LazyListState,
  bookmarkedKeys: Set<String>,
  arabicFontSize: Float,
  translationFontSize: Float,
  pageScale: Float,
  mushafScript: MushafScript,
  showTransliteration: Boolean,
  translationOverrides: Map<String, String>,
  translationLabel: String,
  isTranslationRtl: Boolean,
  expandedTafsirVerseKeys: Set<String>,
  tafseerLabel: String,
  tafseerAuthor: String,
  tafsirOverrides: Map<String, String>,
  isTafseerRtl: Boolean,
  isLoadingTafseer: Boolean,
  onToggleAyahTafseer: (String) -> Unit,
  onCloseAyahTafseer: (String) -> Unit,
  audioState: AudioPlaybackState,
  isAutoScrollActive: Boolean,
  isAutoScrollPlaying: Boolean,
  autoScrollSpeed: Float,
  onToggleBookmark: (com.example.model.Ayah) -> Unit,
  onTogglePlayAyah: (com.example.model.Ayah) -> Unit,
  onSeekAyah: (com.example.model.Ayah, Float) -> Unit,
  onWordClick: (com.example.model.Ayah, WordTranslation) -> Unit,
  onAyahVisible: (Int) -> Unit,
  onPauseAutoScroll: () -> Unit
) {
  val density = LocalDensity.current

  LaunchedEffect(listState) {
    snapshotFlow { listState.firstVisibleItemIndex }
      .distinctUntilChanged()
      .collectLatest { index ->
        delay(200L)
        onAyahVisible(index)
      }
  }

  // Smooth 60fps frame-synced scroll (withFrameNanos) across 1x..5x speeds
  LaunchedEffect(isAutoScrollActive, isAutoScrollPlaying, autoScrollSpeed, listState) {
    if (isAutoScrollActive && isAutoScrollPlaying) {
      val speedDpPerSec = when (autoScrollSpeed.coerceIn(1f, 5f).toInt()) {
        1 -> 22f
        2 -> 42f
        3 -> 66f
        4 -> 94f
        else -> 128f
      }
      val speedPixelsPerSec = with(density) { speedDpPerSec.dp.toPx() }
      while (isActive && isAutoScrollActive && isAutoScrollPlaying) {
        try {
          listState.scroll(MutatePriority.Default) {
            var lastFrameNanos = 0L
            while (isActive && isAutoScrollActive && isAutoScrollPlaying) {
              withFrameNanos { frameTimeNanos ->
                if (lastFrameNanos != 0L) {
                  val dtSeconds = (frameTimeNanos - lastFrameNanos) / 1_000_000_000f
                  val clampedDt = dtSeconds.coerceIn(0f, 0.05f)
                  val delta = speedPixelsPerSec * clampedDt
                  scrollBy(delta)
                }
                lastFrameNanos = frameTimeNanos
              }
            }
          }
        } catch (e: kotlinx.coroutines.CancellationException) {
          if (!isActive) throw e
          delay(350L)
        } catch (_: Exception) {
          delay(200L)
        }
      }
    }
  }

  LazyColumn(
    state = listState,
    modifier = Modifier
      .fillMaxSize()
      .testTag("continuous_reader_list")
      .pointerInput(isAutoScrollActive, isAutoScrollPlaying) {
        if (isAutoScrollActive && isAutoScrollPlaying) {
          awaitPointerEventScope {
            while (true) {
              val event = awaitPointerEvent(PointerEventPass.Initial)
              if (event.changes.any { it.pressed }) {
                onPauseAutoScroll()
                break
              }
            }
          }
        }
      },
    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 72.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp)
  ) {
    itemsIndexed(
      items = ayahs,
      key = { _, item -> item.verseKey },
      contentType = { _, _ -> "ayah_card" }
    ) { _, ayah ->
      val verseKey = ayah.verseKey
      val isThisAyahActive = audioState.isAyahActive(verseKey)
      val activeWordPos = audioState.activeWordForVerse(verseKey)
      val isWordAudioActive = audioState.activeVerseKey == verseKey &&
        (audioState.isPlaying || audioState.isBuffering || audioState.isSpeakingMeaning)
      AyahCard(
        ayah = ayah,
        isBookmarked = bookmarkedKeys.contains(verseKey),
        onToggleBookmark = { onToggleBookmark(ayah) },
        arabicFontSize = arabicFontSize,
        translationFontSize = translationFontSize,
        pageScale = pageScale,
        mushafScript = mushafScript,
        showTransliteration = showTransliteration,
        translationOverride = translationOverrides[verseKey],
        translationLabel = translationLabel,
        isTranslationRtl = isTranslationRtl,
        isTafseerExpanded = expandedTafsirVerseKeys.contains(verseKey),
        tafseerLabel = tafseerLabel,
        tafseerAuthor = tafseerAuthor,
        tafseerText = tafsirOverrides[verseKey],
        isTafseerRtl = isTafseerRtl,
        isLoadingTafseer = isLoadingTafseer,
        onToggleTafseer = { onToggleAyahTafseer(verseKey) },
        onCloseTafseer = { onCloseAyahTafseer(verseKey) },
        audioLoopMode = audioState.loopMode,
        isAyahActive = isThisAyahActive,
        isAyahPlaying = audioState.isAyahPlaying(verseKey),
        isAyahBuffering = audioState.isAyahBuffering(verseKey),
        audioProgress = if (isThisAyahActive) audioState.progress else 0f,
        audioPositionMs = if (isThisAyahActive) audioState.currentPositionMs else 0L,
        audioDurationMs = if (isThisAyahActive) audioState.durationMs else 0L,
        activeWordPosition = activeWordPos,
        isWordAudioActive = isWordAudioActive,
        isSpeakingMeaning = audioState.activeVerseKey == verseKey && audioState.isSpeakingMeaning,
        onTogglePlayAyah = { onTogglePlayAyah(ayah) },
        onSeekAyah = { fraction -> onSeekAyah(ayah, fraction) },
        onWordClick = { word -> onWordClick(ayah, word) }
      )
    }
  }
}

@Composable
private fun SwipeReaderView(
  ayahs: List<com.example.model.Ayah>,
  pagerState: PagerState,
  bookmarkedKeys: Set<String>,
  arabicFontSize: Float,
  translationFontSize: Float,
  pageScale: Float,
  mushafScript: MushafScript,
  showTransliteration: Boolean,
  translationOverrides: Map<String, String>,
  translationLabel: String,
  isTranslationRtl: Boolean,
  expandedTafsirVerseKeys: Set<String>,
  tafseerLabel: String,
  tafseerAuthor: String,
  tafsirOverrides: Map<String, String>,
  isTafseerRtl: Boolean,
  isLoadingTafseer: Boolean,
  onToggleAyahTafseer: (String) -> Unit,
  onCloseAyahTafseer: (String) -> Unit,
  audioState: AudioPlaybackState,
  onToggleBookmark: (com.example.model.Ayah) -> Unit,
  onTogglePlayAyah: (com.example.model.Ayah) -> Unit,
  onSeekAyah: (com.example.model.Ayah, Float) -> Unit,
  onWordClick: (com.example.model.Ayah, WordTranslation) -> Unit,
  onPageChanged: (Int) -> Unit
) {
  val scope = rememberCoroutineScope()

  LaunchedEffect(pagerState) {
    snapshotFlow { pagerState.currentPage }
      .distinctUntilChanged()
      .collectLatest { page ->
        delay(100L)
        onPageChanged(page)
      }
  }

  CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .testTag("swipe_reader_view")
    ) {
      HorizontalPager(
        state = pagerState,
        beyondViewportPageCount = 1,
        key = { page -> ayahs.getOrNull(page)?.verseKey ?: page },
        modifier = Modifier
          .weight(1f)
          .fillMaxWidth()
      ) { page ->
        val ayah = ayahs.getOrNull(page)
        if (ayah != null) {
          Box(
            modifier = Modifier
              .fillMaxSize()
              .verticalScroll(rememberScrollState())
              .padding(horizontal = 16.dp, vertical = 12.dp)
          ) {
            val verseKey = ayah.verseKey
            val isThisAyahActive = audioState.isAyahActive(verseKey)
            val activeWordPos = audioState.activeWordForVerse(verseKey)
            val isWordAudioActive = audioState.activeVerseKey == verseKey &&
              (audioState.isPlaying || audioState.isBuffering || audioState.isSpeakingMeaning)
            AyahCard(
              ayah = ayah,
              isBookmarked = bookmarkedKeys.contains(verseKey),
              onToggleBookmark = { onToggleBookmark(ayah) },
              arabicFontSize = arabicFontSize,
              translationFontSize = translationFontSize,
              pageScale = pageScale,
              mushafScript = mushafScript,
              showTransliteration = showTransliteration,
              translationOverride = translationOverrides[verseKey],
              translationLabel = translationLabel,
              isTranslationRtl = isTranslationRtl,
              isTafseerExpanded = expandedTafsirVerseKeys.contains(verseKey),
              tafseerLabel = tafseerLabel,
              tafseerAuthor = tafseerAuthor,
              tafseerText = tafsirOverrides[verseKey],
              isTafseerRtl = isTafseerRtl,
              isLoadingTafseer = isLoadingTafseer,
              onToggleTafseer = { onToggleAyahTafseer(verseKey) },
              onCloseTafseer = { onCloseAyahTafseer(verseKey) },
              audioLoopMode = audioState.loopMode,
              isAyahActive = isThisAyahActive,
              isAyahPlaying = audioState.isAyahPlaying(verseKey),
              isAyahBuffering = audioState.isAyahBuffering(verseKey),
              audioProgress = if (isThisAyahActive) audioState.progress else 0f,
              audioPositionMs = if (isThisAyahActive) audioState.currentPositionMs else 0L,
              audioDurationMs = if (isThisAyahActive) audioState.durationMs else 0L,
              activeWordPosition = activeWordPos,
              isWordAudioActive = isWordAudioActive,
              isSpeakingMeaning = audioState.activeVerseKey == verseKey && audioState.isSpeakingMeaning,
              onTogglePlayAyah = { onTogglePlayAyah(ayah) },
              onSeekAyah = { fraction -> onSeekAyah(ayah, fraction) },
              onWordClick = { word -> onWordClick(ayah, word) }
            )
          }
        }
      }

      val noorColors = LocalNoorColors.current
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .background(MaterialTheme.colorScheme.surface)
      ) {
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(noorColors.cardBorder)
        )
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            IconButton(
              onClick = {
                if (pagerState.currentPage > 0) {
                  scope.launch { pagerState.animateScrollToPage(pagerState.currentPage - 1) }
                }
              },
              enabled = pagerState.currentPage > 0,
              modifier = Modifier.testTag("swipe_prev_ayah_button")
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Previous Ayah",
                tint = if (pagerState.currentPage > 0) noorColors.emeraldAccent else MaterialTheme.colorScheme.outline
              )
            }

            Box(
              modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .background(noorColors.badgeBackground)
                .border(1.dp, noorColors.badgeBorder, RoundedCornerShape(12.dp))
                .padding(horizontal = 14.dp, vertical = 6.dp)
            ) {
              Text(
                text = String.format(Locale.US, "Ayah %d of %d", pagerState.currentPage + 1, ayahs.size),
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = noorColors.badgeText
              )
            }

            IconButton(
              onClick = {
                if (pagerState.currentPage < ayahs.size - 1) {
                  scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                }
              },
              enabled = pagerState.currentPage < ayahs.size - 1,
              modifier = Modifier.testTag("swipe_next_ayah_button")
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = "Next Ayah",
                tint = if (pagerState.currentPage < ayahs.size - 1) noorColors.emeraldAccent else MaterialTheme.colorScheme.outline
              )
            }
          }
        }
      }
    }
  }
}
