package com.example.ui.reader

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.MutatePriority
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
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
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.audio.AudioPlaybackMode
import com.example.audio.AudioPlaybackState
import com.example.audio.AyahPlaybackLoopMode
import com.example.audio.QuranAudioUrls
import com.example.data.repository.CatalogRepository
import com.example.data.repository.PreferencesRepository
import com.example.model.Ayah
import com.example.model.MushafScript
import com.example.model.ReadingMode
import com.example.model.WordTranslation
import com.example.ui.reader.components.AyahCard
import com.example.ui.reader.components.QariDropdownFlyoutOverlay
import com.example.ui.reader.components.ReaderZoomPopoverOverlay
import com.example.ui.reader.components.Style4EMiniToast
import com.example.ui.reader.components.Style4EReaderStickyHeader
import com.example.ui.reader.components.TafseerCascadingFlyoutOverlay
import com.example.ui.reader.components.TranslationCascadingFlyoutOverlay
import com.example.ui.reader.state.ImmutableList
import com.example.ui.reader.state.ImmutableMap
import com.example.ui.reader.state.ImmutableSet
import com.example.ui.reader.state.ReadingViewStateManager
import com.example.ui.reader.state.rememberReaderCardStyles
import com.example.ui.reader.state.rememberReadingViewStateManager
import com.example.ui.theme.LocalNoorColors
import java.util.Locale
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

private val AudioErrorBannerShape = RoundedCornerShape(12.dp)
private val SwipeBadgeShape = RoundedCornerShape(12.dp)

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
  val context = LocalContext.current
  val density = LocalDensity.current
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val catalog by CatalogRepository.catalog.collectAsStateWithLifecycle()
  val arabicFontSize by preferencesRepository.arabicFontSize.collectAsStateWithLifecycle()
  val translationFontSize by preferencesRepository.translationFontSize.collectAsStateWithLifecycle()
  val autoScrollSpeed by preferencesRepository.autoScrollSpeed.collectAsStateWithLifecycle()

  var showQariDropdown by remember { mutableStateOf(false) }
  var showZoomPopover by remember { mutableStateOf(false) }
  var showTafseerMenu by remember { mutableStateOf(false) }
  var showTranslationMenu by remember { mutableStateOf(false) }
  var stickyHeaderHeightDp by remember { mutableStateOf(96.dp) }

  // Floating bottom pill toast (`mini-toast`) visible for ~1.4s on selection/speed/play mode change
  var toastMessage by remember { mutableStateOf<String?>(null) }
  var toastLanguage by remember { mutableStateOf(ReaderTextLanguage.ENGLISH) }
  var toastTriggerKey by remember { mutableIntStateOf(0) }

  fun showMiniToast(text: String, language: ReaderTextLanguage = ReaderTextLanguage.ENGLISH) {
    toastMessage = text
    toastLanguage = language
    toastTriggerKey += 1
  }

  LaunchedEffect(Unit) {
    ReaderTextRepository.initDiskCache(context.cacheDir)
    CatalogRepository.refreshIfConfigured(context.cacheDir)
  }

  LaunchedEffect(toastTriggerKey) {
    if (toastTriggerKey > 0 && toastMessage != null) {
      delay(1400L)
      toastMessage = null
    }
  }

  DisposableEffect(Unit) {
    onDispose {
      viewModel.stopAudio()
      viewModel.closeAutoScroll()
    }
  }

  LaunchedEffect(juzNumber, surahNumber, initialAyahIndex) {
    if (surahNumber > 0) {
      viewModel.loadSurah(surahNumber, initialAyahIndex)
    } else {
      viewModel.loadJuz(juzNumber.coerceIn(1, 30), initialAyahIndex)
    }
  }

  val viewStateManager = rememberReadingViewStateManager(
    currentMode = uiState.readingMode,
    initialAyahIndex = initialAyahIndex,
    totalAyahs = uiState.ayahs.size,
    onModeChanged = { mode -> viewModel.setReadingMode(mode) },
    onAyahChanged = { index -> viewModel.onAyahVisible(index) }
  )

  // Isolated auto-scroll-on-active-verse effect (NEVER recomposes QuranReaderScreen on 50ms audio ticks)
  val latestAyahs by rememberUpdatedState(uiState.ayahs)
  ReaderAudioAutoScrollEffect(
    audioStateFlow = viewModel.audioState,
    ayahsProvider = { latestAyahs },
    viewStateManager = viewStateManager
  )

  val noorColors = LocalNoorColors.current
  val headerTitle = when {
    uiState.currentSurah != null -> uiState.currentSurah!!.nameSimple
    surahNumber > 0 -> "Surah $surahNumber"
    else -> "Parah ${juzNumber.coerceIn(1, 30)}"
  }
  val ayahCountLabel = when {
    uiState.ayahs.isNotEmpty() -> "${uiState.ayahs.size} Ayahs"
    uiState.currentSurah != null -> "${uiState.currentSurah!!.versesCount} Ayahs"
    else -> "Loading..."
  }

  // Immutable collection wrappers so ContinuousReaderView & SwipeReaderView are strongly skippable
  val immutableAyahs = remember(uiState.ayahs) { ImmutableList(uiState.ayahs) }
  val immutableBookmarks = remember(uiState.bookmarkedVerseKeys) { ImmutableSet(uiState.bookmarkedVerseKeys) }
  val immutableTranslationOverrides = remember(uiState.translationOverrides) { ImmutableMap(uiState.translationOverrides) }
  val immutableExpandedTafsirs = remember(uiState.expandedTafsirVerseKeys) { ImmutableSet(uiState.expandedTafsirVerseKeys) }
  val immutableTafsirOverrides = remember(uiState.tafsirOverrides) { ImmutableMap(uiState.tafsirOverrides) }
  val immutableLoadingTafsirs = remember(uiState.loadingTafsirVerseKeys) { ImmutableSet(uiState.loadingTafsirVerseKeys) }

  Box(modifier = modifier.fillMaxSize()) {
    Scaffold(
      containerColor = MaterialTheme.colorScheme.background,
      topBar = {
        // Isolated speed observer so 50ms audio ticks NEVER recompose the sticky header
        ReaderStickyHeaderHost(
          audioStateFlow = viewModel.audioState,
          title = headerTitle,
          ayahCountText = ayahCountLabel,
          pageScale = uiState.pageScale,
          isZoomOpen = showZoomPopover,
          isAutoScrollExpanded = uiState.isAutoScrollActive,
          isAutoScrollPlaying = uiState.isAutoScrollPlaying,
          autoScrollSpeed = autoScrollSpeed.coerceIn(1f, 5f).toInt(),
          tafseerValue = uiState.selectedTafsirBook.shortName,
          tafseerLanguage = uiState.selectedTafsirBook.language,
          isTafseerMenuOpen = showTafseerMenu,
          translationValue = uiState.selectedTranslationBook.shortName,
          translationLanguage = uiState.selectedTranslationBook.language,
          isTranslationMenuOpen = showTranslationMenu,
          qariValue = ReaderTextCatalog.qariShortName(uiState.activeQari),
          isQariMenuOpen = showQariDropdown,
          onNavigateBack = onNavigateBack,
          onOpenZoomPopover = {
            showTafseerMenu = false
            showTranslationMenu = false
            showQariDropdown = false
            showZoomPopover = !showZoomPopover
          },
          onExpandAutoScroll = {
            showTafseerMenu = false
            showTranslationMenu = false
            showQariDropdown = false
            viewModel.startAutoScroll()
            showMiniToast("Auto-Scroll ${autoScrollSpeed.coerceIn(1f, 5f).toInt()}x")
          },
          onToggleAutoScrollPlay = { viewModel.toggleAutoScrollPlay() },
          onDecreaseAutoScrollSpeed = { viewModel.decreaseAutoScrollSpeed() },
          onIncreaseAutoScrollSpeed = { viewModel.increaseAutoScrollSpeed() },
          onCloseAutoScroll = { viewModel.closeAutoScroll() },
          onToggleTheme = {
            val nextTheme = noorColors.appTheme.next()
            viewModel.toggleThemeMode(noorColors.isDark)
            showMiniToast("Theme: ${nextTheme.shortName}")
          },
          onOpenTafseerMenu = {
            val next = !showTafseerMenu
            showTranslationMenu = false
            showQariDropdown = false
            showTafseerMenu = next
          },
          onOpenTranslationMenu = {
            val next = !showTranslationMenu
            showTafseerMenu = false
            showQariDropdown = false
            showTranslationMenu = next
          },
          onOpenQariSelector = {
            val next = !showQariDropdown
            showTafseerMenu = false
            showTranslationMenu = false
            showQariDropdown = next
          },
          onCyclePlaybackSpeed = {
            val nextSpeed = viewModel.cyclePlaybackSpeed()
            showMiniToast("Speed: ${QuranAudioUrls.formatSpeed(nextSpeed)}")
          },
          modifier = Modifier.onGloballyPositioned { coords ->
            val measured = with(density) { coords.size.height.toDp() }
            if (measured != stickyHeaderHeightDp) {
              stickyHeaderHeightDp = measured
            }
          }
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
        } else if (immutableAyahs.isEmpty()) {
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
          val handleTogglePlayPauseResume = remember(viewModel) {
            { ayah: Ayah ->
              val currentAudio = viewModel.audioState.value
              val wasActive = currentAudio.isAyahActive(ayah.verseKey)
              val wasPaused = currentAudio.isAyahPaused(ayah.verseKey)
              viewModel.togglePlayPauseResumeAyah(ayah)
              when {
                wasActive && wasPaused -> showMiniToast("Resumed Ayah ${ayah.verseKey}")
                wasActive -> showMiniToast("Paused Ayah ${ayah.verseKey}")
                else -> showMiniToast("Playing Ayah ${ayah.verseKey}")
              }
            }
          }

          val handlePlayAyahWithMode = remember(viewModel) {
            { ayah: Ayah, mode: AyahPlaybackLoopMode ->
              val currentAudio = viewModel.audioState.value
              val wasSameModeActive = currentAudio.isAyahActive(ayah.verseKey) && currentAudio.loopMode == mode
              viewModel.togglePlayAyahWithMode(ayah, mode)
              if (wasSameModeActive) {
                showMiniToast("Audio Stopped")
              } else {
                val modeToast = when (mode) {
                  AyahPlaybackLoopMode.ONCE -> "Playing Ayah ${ayah.verseKey}"
                  AyahPlaybackLoopMode.REPEAT_ONE -> "Repeating Ayah ${ayah.verseKey}"
                  AyahPlaybackLoopMode.AUTO_NEXT -> "Play All from ${ayah.verseKey}"
                }
                showMiniToast(modeToast)
              }
            }
          }

          val onRetryTranslationCb = remember(viewModel) { { viewModel.retryTranslationLoad() } }
          val onToggleAyahTafseerCb = remember(viewModel) { { verseKey: String -> viewModel.toggleAyahTafsir(verseKey) } }
          val onCloseAyahTafseerCb = remember(viewModel) { { verseKey: String -> viewModel.closeAyahTafsir(verseKey) } }
          val onRetryAyahTafseerCb = remember(viewModel) { { verseKey: String -> viewModel.retryAyahTafsir(verseKey) } }
          val onToggleBookmarkCb = remember(viewModel) { { ayah: Ayah -> viewModel.toggleBookmark(ayah) } }
          val onTogglePlayAyahCb = remember(viewModel) { { ayah: Ayah -> viewModel.togglePlayAyah(ayah) } }
          val onSeekAyahCb = remember(viewModel) { { ayah: Ayah, fraction: Float -> viewModel.seekAyah(ayah, fraction) } }
          val onWordClickCb = remember(viewModel) { { ayah: Ayah, word: WordTranslation -> viewModel.playWord(ayah, word) } }
          val onAyahVisibleCb = remember(viewStateManager) { { index: Int -> viewStateManager.onAyahVisible(index) } }
          val onPauseAutoScrollCb = remember(viewModel) { { viewModel.pauseAutoScroll() } }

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
                  ayahs = immutableAyahs,
                  listState = viewStateManager.lazyListState,
                  bookmarkedKeys = immutableBookmarks,
                  arabicFontSize = arabicFontSize,
                  translationFontSize = translationFontSize,
                  pageScale = uiState.pageScale,
                  mushafScript = uiState.mushafScript,
                  showTransliteration = uiState.showWordTransliteration,
                  translationOverrides = immutableTranslationOverrides,
                  translationLabel = uiState.selectedTranslationBook.name,
                  translationLanguage = uiState.selectedTranslationBook.language,
                  isLoadingTranslation = uiState.isLoadingTranslation,
                  translationErrorMessage = uiState.translationErrorMessage,
                  onRetryTranslation = onRetryTranslationCb,
                  expandedTafsirVerseKeys = immutableExpandedTafsirs,
                  tafseerLabel = uiState.selectedTafsirBook.name,
                  tafseerShortName = uiState.selectedTafsirBook.shortName,
                  tafseerAuthor = uiState.selectedTafsirBook.author,
                  tafsirOverrides = immutableTafsirOverrides,
                  tafseerLanguage = uiState.selectedTafsirBook.language,
                  loadingTafsirVerseKeys = immutableLoadingTafsirs,
                  onToggleAyahTafseer = onToggleAyahTafseerCb,
                  onCloseAyahTafseer = onCloseAyahTafseerCb,
                  onRetryAyahTafseer = onRetryAyahTafseerCb,
                  audioStateFlow = viewModel.audioState,
                  isAutoScrollActive = uiState.isAutoScrollActive,
                  isAutoScrollPlaying = uiState.isAutoScrollPlaying,
                  autoScrollSpeed = autoScrollSpeed.coerceIn(1f, 5f),
                  onToggleBookmark = onToggleBookmarkCb,
                  onPlayAyahWithMode = handlePlayAyahWithMode,
                  onTogglePlayPauseResume = handleTogglePlayPauseResume,
                  onTogglePlayAyah = onTogglePlayAyahCb,
                  onSeekAyah = onSeekAyahCb,
                  onWordClick = onWordClickCb,
                  onAyahVisible = onAyahVisibleCb,
                  onPauseAutoScroll = onPauseAutoScrollCb
                )
              }
              ReadingMode.SWIPE -> {
                SwipeReaderView(
                  ayahs = immutableAyahs,
                  pagerState = viewStateManager.pagerState,
                  bookmarkedKeys = immutableBookmarks,
                  arabicFontSize = arabicFontSize,
                  translationFontSize = translationFontSize,
                  pageScale = uiState.pageScale,
                  mushafScript = uiState.mushafScript,
                  showTransliteration = uiState.showWordTransliteration,
                  translationOverrides = immutableTranslationOverrides,
                  translationLabel = uiState.selectedTranslationBook.name,
                  translationLanguage = uiState.selectedTranslationBook.language,
                  isLoadingTranslation = uiState.isLoadingTranslation,
                  translationErrorMessage = uiState.translationErrorMessage,
                  onRetryTranslation = onRetryTranslationCb,
                  expandedTafsirVerseKeys = immutableExpandedTafsirs,
                  tafseerLabel = uiState.selectedTafsirBook.name,
                  tafseerShortName = uiState.selectedTafsirBook.shortName,
                  tafseerAuthor = uiState.selectedTafsirBook.author,
                  tafsirOverrides = immutableTafsirOverrides,
                  tafseerLanguage = uiState.selectedTafsirBook.language,
                  loadingTafsirVerseKeys = immutableLoadingTafsirs,
                  onToggleAyahTafseer = onToggleAyahTafseerCb,
                  onCloseAyahTafseer = onCloseAyahTafseerCb,
                  onRetryAyahTafseer = onRetryAyahTafseerCb,
                  audioStateFlow = viewModel.audioState,
                  onToggleBookmark = onToggleBookmarkCb,
                  onPlayAyahWithMode = handlePlayAyahWithMode,
                  onTogglePlayPauseResume = handleTogglePlayPauseResume,
                  onTogglePlayAyah = onTogglePlayAyahCb,
                  onSeekAyah = onSeekAyahCb,
                  onWordClick = onWordClickCb,
                  onPageChanged = onAyahVisibleCb
                )
              }
            }
          }
        }

        // Isolated Transient Audio Error Notice (NEVER recomposes on 50ms playback ticks)
        ReaderAudioErrorBanner(
          audioStateFlow = viewModel.audioState,
          modifier = Modifier
            .align(Alignment.BottomCenter)
            .padding(horizontal = 20.dp, vertical = 24.dp)
        )
      }
    }

    // Windows Arrow-Anchored Cascading Menus (`fly1` -> `fly2`) & `Select Qari` Dropdown
    TafseerCascadingFlyoutOverlay(
      visible = showTafseerMenu,
      anchorTopPadding = stickyHeaderHeightDp,
      selectedBook = uiState.selectedTafsirBook,
      onSelectBook = { book ->
        viewModel.selectTafsirBook(book)
        val toastText = if (book.language == ReaderTextLanguage.URDU) {
          "تفسیر: ${book.shortName}"
        } else {
          "Tafseer: ${book.shortName}"
        }
        showMiniToast(toastText, book.language)
      },
      onDismiss = { showTafseerMenu = false },
      catalog = catalog
    )

    TranslationCascadingFlyoutOverlay(
      visible = showTranslationMenu,
      anchorTopPadding = stickyHeaderHeightDp,
      selectedBook = uiState.selectedTranslationBook,
      onSelectBook = { book ->
        viewModel.selectTranslationBook(book)
        val toastText = if (book.language == ReaderTextLanguage.URDU) {
          "ترجمہ: ${book.shortName}"
        } else {
          "Translation: ${book.shortName}"
        }
        showMiniToast(toastText, book.language)
      },
      onDismiss = { showTranslationMenu = false },
      catalog = catalog
    )

    QariDropdownFlyoutOverlay(
      visible = showQariDropdown,
      anchorTopPadding = stickyHeaderHeightDp,
      selectedQariId = uiState.activeQari.id,
      onSelectQariEntry = { entry ->
        val qariInfo = catalog.qariById(entry.qariId)
        viewModel.selectQari(qariInfo)
        showMiniToast("Qari: ${entry.shortName}")
      },
      onDismiss = { showQariDropdown = false },
      catalog = catalog
    )

    // Floating Bottom Pill Toast (`mini-toast`)
    Style4EMiniToast(
      message = toastMessage,
      language = toastLanguage,
      modifier = Modifier.align(Alignment.BottomCenter)
    )

    // `Aa` Zoom Popover (`240.dp` wide, top-right aligned, `50%`–`115%`, default `80%`)
    ReaderZoomPopoverOverlay(
      visible = showZoomPopover,
      anchorTopPadding = stickyHeaderHeightDp,
      pageScale = uiState.pageScale,
      onScaleChange = { scale -> viewModel.setPageScale(scale) },
      onDismiss = { showZoomPopover = false }
    )
  }
}

/**
 * Isolated side-effect observer that scrolls the active Ayah card into view 160ms AFTER full-ayah
 * playback begins, without causing any Compose recomposition on audio progress ticks.
 */
@Composable
private fun ReaderAudioAutoScrollEffect(
  audioStateFlow: StateFlow<AudioPlaybackState>,
  ayahsProvider: () -> List<Ayah>,
  viewStateManager: ReadingViewStateManager
) {
  LaunchedEffect(audioStateFlow, viewStateManager) {
    audioStateFlow
      .map { it.activeVerseKey to it.mode }
      .distinctUntilChanged()
      .collectLatest { (activeKey, mode) ->
        val ayahs = ayahsProvider()
        if (mode == AudioPlaybackMode.FULL_AYAH && activeKey != null && ayahs.isNotEmpty()) {
          val targetIndex = ayahs.indexOfFirst { it.verseKey == activeKey }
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
  }
}

/**
 * Isolated header wrapper that observes ONLY `playbackSpeed` changes from [audioStateFlow],
 * keeping [Style4EReaderStickyHeader] completely immune to 50ms playback progress ticks.
 */
@Composable
private fun ReaderStickyHeaderHost(
  audioStateFlow: StateFlow<AudioPlaybackState>,
  title: String,
  ayahCountText: String,
  pageScale: Float,
  isZoomOpen: Boolean,
  isAutoScrollExpanded: Boolean,
  isAutoScrollPlaying: Boolean,
  autoScrollSpeed: Int,
  tafseerValue: String,
  tafseerLanguage: ReaderTextLanguage,
  isTafseerMenuOpen: Boolean,
  translationValue: String,
  translationLanguage: ReaderTextLanguage,
  isTranslationMenuOpen: Boolean,
  qariValue: String,
  isQariMenuOpen: Boolean,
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
  onOpenQariSelector: () -> Unit,
  onCyclePlaybackSpeed: () -> Unit,
  modifier: Modifier = Modifier
) {
  val speedFlow = remember(audioStateFlow) {
    audioStateFlow.map { it.playbackSpeed }.distinctUntilChanged()
  }
  val playbackSpeed by speedFlow.collectAsStateWithLifecycle(initialValue = audioStateFlow.value.playbackSpeed)

  Style4EReaderStickyHeader(
    title = title,
    ayahCountText = ayahCountText,
    pageScale = pageScale,
    isZoomOpen = isZoomOpen,
    isAutoScrollExpanded = isAutoScrollExpanded,
    isAutoScrollPlaying = isAutoScrollPlaying,
    autoScrollSpeed = autoScrollSpeed,
    tafseerValue = tafseerValue,
    tafseerLanguage = tafseerLanguage,
    isTafseerMenuOpen = isTafseerMenuOpen,
    translationValue = translationValue,
    translationLanguage = translationLanguage,
    isTranslationMenuOpen = isTranslationMenuOpen,
    qariValue = qariValue,
    isQariMenuOpen = isQariMenuOpen,
    playbackSpeed = playbackSpeed,
    onNavigateBack = onNavigateBack,
    onOpenZoomPopover = onOpenZoomPopover,
    onExpandAutoScroll = onExpandAutoScroll,
    onToggleAutoScrollPlay = onToggleAutoScrollPlay,
    onDecreaseAutoScrollSpeed = onDecreaseAutoScrollSpeed,
    onIncreaseAutoScrollSpeed = onIncreaseAutoScrollSpeed,
    onCloseAutoScroll = onCloseAutoScroll,
    onToggleTheme = onToggleTheme,
    onOpenTafseerMenu = onOpenTafseerMenu,
    onOpenTranslationMenu = onOpenTranslationMenu,
    onOpenQariSelector = onOpenQariSelector,
    onCyclePlaybackSpeed = onCyclePlaybackSpeed,
    modifier = modifier
  )
}

/**
 * Isolated transient audio error banner observing ONLY `errorMessage` changes.
 */
@Composable
private fun ReaderAudioErrorBanner(
  audioStateFlow: StateFlow<AudioPlaybackState>,
  modifier: Modifier = Modifier
) {
  val errorFlow = remember(audioStateFlow) {
    audioStateFlow.map { it.errorMessage }.distinctUntilChanged()
  }
  val errorMessage by errorFlow.collectAsStateWithLifecycle(initialValue = audioStateFlow.value.errorMessage)

  AnimatedVisibility(
    visible = errorMessage != null,
    enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
    exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
    modifier = modifier
  ) {
    Box(
      modifier = Modifier
        .clip(AudioErrorBannerShape)
        .background(MaterialTheme.colorScheme.errorContainer)
        .border(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.4f), AudioErrorBannerShape)
        .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
      Text(
        text = errorMessage.orEmpty(),
        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
        color = MaterialTheme.colorScheme.onErrorContainer
      )
    }
  }
}

@Composable
private fun ContinuousReaderView(
  ayahs: ImmutableList<Ayah>,
  listState: LazyListState,
  bookmarkedKeys: ImmutableSet<String>,
  arabicFontSize: Float,
  translationFontSize: Float,
  pageScale: Float,
  mushafScript: MushafScript,
  showTransliteration: Boolean,
  translationOverrides: ImmutableMap<String, String>,
  translationLabel: String,
  translationLanguage: ReaderTextLanguage,
  isLoadingTranslation: Boolean,
  translationErrorMessage: String?,
  onRetryTranslation: () -> Unit,
  expandedTafsirVerseKeys: ImmutableSet<String>,
  tafseerLabel: String,
  tafseerShortName: String,
  tafseerAuthor: String,
  tafsirOverrides: ImmutableMap<String, String>,
  tafseerLanguage: ReaderTextLanguage,
  loadingTafsirVerseKeys: ImmutableSet<String>,
  onToggleAyahTafseer: (String) -> Unit,
  onCloseAyahTafseer: (String) -> Unit,
  onRetryAyahTafseer: (String) -> Unit,
  audioStateFlow: StateFlow<AudioPlaybackState>,
  isAutoScrollActive: Boolean,
  isAutoScrollPlaying: Boolean,
  autoScrollSpeed: Float,
  onToggleBookmark: (Ayah) -> Unit,
  onPlayAyahWithMode: (Ayah, AyahPlaybackLoopMode) -> Unit,
  onTogglePlayPauseResume: (Ayah) -> Unit,
  onTogglePlayAyah: (Ayah) -> Unit,
  onSeekAyah: (Ayah, Float) -> Unit,
  onWordClick: (Ayah, WordTranslation) -> Unit,
  onAyahVisible: (Int) -> Unit,
  onPauseAutoScroll: () -> Unit
) {
  val density = LocalDensity.current
  val noorColors = LocalNoorColors.current

  // Collect State<AudioPlaybackState> WITHOUT reading `.value` here so neither ContinuousReaderView
  // nor LazyColumn nor non-playing AyahCards ever recompose on 50ms playback progress ticks.
  val audioStateHolder = audioStateFlow.collectAsStateWithLifecycle()
  val audioStateProvider = remember(audioStateHolder) { { audioStateHolder.value } }

  // Screen-level cached card styles (shapes, brushes, colors, paddings) computed ONCE per (pageScale, theme)
  val cardStyles = rememberReaderCardStyles(pageScale = pageScale, noorColors = noorColors)
  val s = cardStyles.s
  val listContentPadding = remember(s) {
    PaddingValues(vertical = (8f + 5f * s).dp, horizontal = 10.dp)
  }
  val listVerticalArrangement = remember(s) {
    Arrangement.spacedBy((9f + 5f * s).dp)
  }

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

  // Single container-level width check avoids running BoxWithConstraints (SubcomposeLayout) inside every AyahCard
  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val isNarrowCard = (maxWidth - 20.dp - cardStyles.cardPaddingHorizontal * 2) < 335.dp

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
      contentPadding = listContentPadding,
      verticalArrangement = listVerticalArrangement
    ) {
      itemsIndexed(
        items = ayahs.items,
        key = { _, item -> item.verseKey },
        contentType = { _, _ -> "ayah_card" }
      ) { _, ayah ->
        val verseKey = ayah.verseKey
        val itemToggleBookmark = remember(verseKey, onToggleBookmark) { { onToggleBookmark(ayah) } }
        val itemToggleTafseer = remember(verseKey, onToggleAyahTafseer) { { onToggleAyahTafseer(verseKey) } }
        val itemCloseTafseer = remember(verseKey, onCloseAyahTafseer) { { onCloseAyahTafseer(verseKey) } }
        val itemRetryTafseer = remember(verseKey, onRetryAyahTafseer) { { onRetryAyahTafseer(verseKey) } }
        val itemPlayWithMode = remember(verseKey, onPlayAyahWithMode) { { mode: AyahPlaybackLoopMode -> onPlayAyahWithMode(ayah, mode) } }
        val itemTogglePlayPauseResume = remember(verseKey, onTogglePlayPauseResume) { { onTogglePlayPauseResume(ayah) } }
        val itemTogglePlayAyah = remember(verseKey, onTogglePlayAyah) { { onTogglePlayAyah(ayah) } }
        val itemSeekAyah = remember(verseKey, onSeekAyah) { { fraction: Float -> onSeekAyah(ayah, fraction) } }
        val itemWordClick = remember(verseKey, onWordClick) { { word: WordTranslation -> onWordClick(ayah, word) } }

        AyahCard(
          ayah = ayah,
          isBookmarked = bookmarkedKeys.contains(verseKey),
          onToggleBookmark = itemToggleBookmark,
          arabicFontSize = arabicFontSize,
          translationFontSize = translationFontSize,
          pageScale = pageScale,
          mushafScript = mushafScript,
          showTransliteration = showTransliteration,
          translationOverride = translationOverrides[verseKey],
          translationLabel = translationLabel,
          translationLanguage = translationLanguage,
          isLoadingTranslation = isLoadingTranslation,
          translationErrorMessage = translationErrorMessage,
          onRetryTranslation = onRetryTranslation,
          isTafseerExpanded = expandedTafsirVerseKeys.contains(verseKey),
          tafseerLabel = tafseerLabel,
          tafseerShortName = tafseerShortName,
          tafseerAuthor = tafseerAuthor,
          tafseerText = tafsirOverrides[verseKey],
          tafseerLanguage = tafseerLanguage,
          isLoadingTafseer = loadingTafsirVerseKeys.contains(verseKey),
          onToggleTafseer = itemToggleTafseer,
          onCloseTafseer = itemCloseTafseer,
          onRetryTafseer = itemRetryTafseer,
          onPlayAyahWithMode = itemPlayWithMode,
          onTogglePlayPauseResume = itemTogglePlayPauseResume,
          onTogglePlayAyah = itemTogglePlayAyah,
          onSeekAyah = itemSeekAyah,
          onWordClick = itemWordClick,
          styles = cardStyles,
          isNarrowCard = isNarrowCard,
          audioStateProvider = audioStateProvider
        )
      }
    }
  }
}

@Composable
private fun SwipeReaderView(
  ayahs: ImmutableList<Ayah>,
  pagerState: PagerState,
  bookmarkedKeys: ImmutableSet<String>,
  arabicFontSize: Float,
  translationFontSize: Float,
  pageScale: Float,
  mushafScript: MushafScript,
  showTransliteration: Boolean,
  translationOverrides: ImmutableMap<String, String>,
  translationLabel: String,
  translationLanguage: ReaderTextLanguage,
  isLoadingTranslation: Boolean,
  translationErrorMessage: String?,
  onRetryTranslation: () -> Unit,
  expandedTafsirVerseKeys: ImmutableSet<String>,
  tafseerLabel: String,
  tafseerShortName: String,
  tafseerAuthor: String,
  tafsirOverrides: ImmutableMap<String, String>,
  tafseerLanguage: ReaderTextLanguage,
  loadingTafsirVerseKeys: ImmutableSet<String>,
  onToggleAyahTafseer: (String) -> Unit,
  onCloseAyahTafseer: (String) -> Unit,
  onRetryAyahTafseer: (String) -> Unit,
  audioStateFlow: StateFlow<AudioPlaybackState>,
  onToggleBookmark: (Ayah) -> Unit,
  onPlayAyahWithMode: (Ayah, AyahPlaybackLoopMode) -> Unit,
  onTogglePlayPauseResume: (Ayah) -> Unit,
  onTogglePlayAyah: (Ayah) -> Unit,
  onSeekAyah: (Ayah, Float) -> Unit,
  onWordClick: (Ayah, WordTranslation) -> Unit,
  onPageChanged: (Int) -> Unit
) {
  val scope = rememberCoroutineScope()
  val noorColors = LocalNoorColors.current
  val audioStateHolder = audioStateFlow.collectAsStateWithLifecycle()
  val audioStateProvider = remember(audioStateHolder) { { audioStateHolder.value } }
  val cardStyles = rememberReaderCardStyles(pageScale = pageScale, noorColors = noorColors)
  val s = cardStyles.s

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
      BoxWithConstraints(
        modifier = Modifier
          .weight(1f)
          .fillMaxWidth()
      ) {
        val isNarrowCard = (maxWidth - 20.dp - cardStyles.cardPaddingHorizontal * 2) < 335.dp

        HorizontalPager(
          state = pagerState,
          beyondViewportPageCount = 1,
          key = { page -> ayahs.getOrNull(page)?.verseKey ?: page },
          modifier = Modifier.fillMaxSize()
        ) { page ->
          val ayah = ayahs.getOrNull(page)
          if (ayah != null) {
            val verseKey = ayah.verseKey
            val itemToggleBookmark = remember(verseKey, onToggleBookmark) { { onToggleBookmark(ayah) } }
            val itemToggleTafseer = remember(verseKey, onToggleAyahTafseer) { { onToggleAyahTafseer(verseKey) } }
            val itemCloseTafseer = remember(verseKey, onCloseAyahTafseer) { { onCloseAyahTafseer(verseKey) } }
            val itemRetryTafseer = remember(verseKey, onRetryAyahTafseer) { { onRetryAyahTafseer(verseKey) } }
            val itemPlayWithMode = remember(verseKey, onPlayAyahWithMode) { { mode: AyahPlaybackLoopMode -> onPlayAyahWithMode(ayah, mode) } }
            val itemTogglePlayPauseResume = remember(verseKey, onTogglePlayPauseResume) { { onTogglePlayPauseResume(ayah) } }
            val itemTogglePlayAyah = remember(verseKey, onTogglePlayAyah) { { onTogglePlayAyah(ayah) } }
            val itemSeekAyah = remember(verseKey, onSeekAyah) { { fraction: Float -> onSeekAyah(ayah, fraction) } }
            val itemWordClick = remember(verseKey, onWordClick) { { word: WordTranslation -> onWordClick(ayah, word) } }

            Box(
              modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(vertical = (8f + 5f * s).dp, horizontal = 10.dp)
            ) {
              AyahCard(
                ayah = ayah,
                isBookmarked = bookmarkedKeys.contains(verseKey),
                onToggleBookmark = itemToggleBookmark,
                arabicFontSize = arabicFontSize,
                translationFontSize = translationFontSize,
                pageScale = pageScale,
                mushafScript = mushafScript,
                showTransliteration = showTransliteration,
                translationOverride = translationOverrides[verseKey],
                translationLabel = translationLabel,
                translationLanguage = translationLanguage,
                isLoadingTranslation = isLoadingTranslation,
                translationErrorMessage = translationErrorMessage,
                onRetryTranslation = onRetryTranslation,
                isTafseerExpanded = expandedTafsirVerseKeys.contains(verseKey),
                tafseerLabel = tafseerLabel,
                tafseerShortName = tafseerShortName,
                tafseerAuthor = tafseerAuthor,
                tafseerText = tafsirOverrides[verseKey],
                tafseerLanguage = tafseerLanguage,
                isLoadingTafseer = loadingTafsirVerseKeys.contains(verseKey),
                onToggleTafseer = itemToggleTafseer,
                onCloseTafseer = itemCloseTafseer,
                onRetryTafseer = itemRetryTafseer,
                onPlayAyahWithMode = itemPlayWithMode,
                onTogglePlayPauseResume = itemTogglePlayPauseResume,
                onTogglePlayAyah = itemTogglePlayAyah,
                onSeekAyah = itemSeekAyah,
                onWordClick = itemWordClick,
                styles = cardStyles,
                isNarrowCard = isNarrowCard,
                audioStateProvider = audioStateProvider
              )
            }
          }
        }
      }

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
                .clip(SwipeBadgeShape)
                .background(noorColors.badgeBackground)
                .border(1.dp, noorColors.badgeBorder, SwipeBadgeShape)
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
