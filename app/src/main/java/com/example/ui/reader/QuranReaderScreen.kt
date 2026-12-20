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
import com.example.ui.reader.state.rememberReadingViewStateManager
import com.example.ui.theme.LocalNoorColors
import java.util.Locale
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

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
  val audioState by viewModel.audioState.collectAsStateWithLifecycle()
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

  Box(modifier = modifier.fillMaxSize()) {
    Scaffold(
      containerColor = MaterialTheme.colorScheme.background,
      topBar = {
        Style4EReaderStickyHeader(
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
          playbackSpeed = audioState.playbackSpeed,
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
            stickyHeaderHeightDp = with(density) { coords.size.height.toDp() }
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
          val handleTogglePlayPauseResume = remember(viewModel) {
            { ayah: com.example.model.Ayah ->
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
            { ayah: com.example.model.Ayah, mode: AyahPlaybackLoopMode ->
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
          val onToggleBookmarkCb = remember(viewModel) { { ayah: com.example.model.Ayah -> viewModel.toggleBookmark(ayah) } }
          val onTogglePlayAyahCb = remember(viewModel) { { ayah: com.example.model.Ayah -> viewModel.togglePlayAyah(ayah) } }
          val onSeekAyahCb = remember(viewModel) { { ayah: com.example.model.Ayah, fraction: Float -> viewModel.seekAyah(ayah, fraction) } }
          val onWordClickCb = remember(viewModel) { { ayah: com.example.model.Ayah, word: WordTranslation -> viewModel.playWord(ayah, word) } }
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
                  ayahs = uiState.ayahs,
                  listState = viewStateManager.lazyListState,
                  bookmarkedKeys = uiState.bookmarkedVerseKeys,
                  arabicFontSize = arabicFontSize,
                  translationFontSize = translationFontSize,
                  pageScale = uiState.pageScale,
                  mushafScript = uiState.mushafScript,
                  showTransliteration = uiState.showWordTransliteration,
                  translationOverrides = uiState.translationOverrides,
                  translationLabel = uiState.selectedTranslationBook.name,
                  translationLanguage = uiState.selectedTranslationBook.language,
                  isLoadingTranslation = uiState.isLoadingTranslation,
                  translationErrorMessage = uiState.translationErrorMessage,
                  onRetryTranslation = onRetryTranslationCb,
                  expandedTafsirVerseKeys = uiState.expandedTafsirVerseKeys,
                  tafseerLabel = uiState.selectedTafsirBook.name,
                  tafseerShortName = uiState.selectedTafsirBook.shortName,
                  tafseerAuthor = uiState.selectedTafsirBook.author,
                  tafsirOverrides = uiState.tafsirOverrides,
                  tafseerLanguage = uiState.selectedTafsirBook.language,
                  loadingTafsirVerseKeys = uiState.loadingTafsirVerseKeys,
                  onToggleAyahTafseer = onToggleAyahTafseerCb,
                  onCloseAyahTafseer = onCloseAyahTafseerCb,
                  onRetryAyahTafseer = onRetryAyahTafseerCb,
                  audioState = audioState,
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
                  ayahs = uiState.ayahs,
                  pagerState = viewStateManager.pagerState,
                  bookmarkedKeys = uiState.bookmarkedVerseKeys,
                  arabicFontSize = arabicFontSize,
                  translationFontSize = translationFontSize,
                  pageScale = uiState.pageScale,
                  mushafScript = uiState.mushafScript,
                  showTransliteration = uiState.showWordTransliteration,
                  translationOverrides = uiState.translationOverrides,
                  translationLabel = uiState.selectedTranslationBook.name,
                  translationLanguage = uiState.selectedTranslationBook.language,
                  isLoadingTranslation = uiState.isLoadingTranslation,
                  translationErrorMessage = uiState.translationErrorMessage,
                  onRetryTranslation = onRetryTranslationCb,
                  expandedTafsirVerseKeys = uiState.expandedTafsirVerseKeys,
                  tafseerLabel = uiState.selectedTafsirBook.name,
                  tafseerShortName = uiState.selectedTafsirBook.shortName,
                  tafseerAuthor = uiState.selectedTafsirBook.author,
                  tafsirOverrides = uiState.tafsirOverrides,
                  tafseerLanguage = uiState.selectedTafsirBook.language,
                  loadingTafsirVerseKeys = uiState.loadingTafsirVerseKeys,
                  onToggleAyahTafseer = onToggleAyahTafseerCb,
                  onCloseAyahTafseer = onCloseAyahTafseerCb,
                  onRetryAyahTafseer = onRetryAyahTafseerCb,
                  audioState = audioState,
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
  translationLanguage: ReaderTextLanguage,
  isLoadingTranslation: Boolean,
  translationErrorMessage: String?,
  onRetryTranslation: () -> Unit,
  expandedTafsirVerseKeys: Set<String>,
  tafseerLabel: String,
  tafseerShortName: String,
  tafseerAuthor: String,
  tafsirOverrides: Map<String, String>,
  tafseerLanguage: ReaderTextLanguage,
  loadingTafsirVerseKeys: Set<String>,
  onToggleAyahTafseer: (String) -> Unit,
  onCloseAyahTafseer: (String) -> Unit,
  onRetryAyahTafseer: (String) -> Unit,
  audioState: AudioPlaybackState,
  isAutoScrollActive: Boolean,
  isAutoScrollPlaying: Boolean,
  autoScrollSpeed: Float,
  onToggleBookmark: (com.example.model.Ayah) -> Unit,
  onPlayAyahWithMode: (com.example.model.Ayah, AyahPlaybackLoopMode) -> Unit,
  onTogglePlayPauseResume: (com.example.model.Ayah) -> Unit,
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

  // Exact scalable feed padding (`vertical = (8 + 5 * s).dp`, `horizontal = 10.dp`) and card gap (`(9 + 5 * s).dp`)
  val s = pageScale.coerceIn(0.50f, 1.15f)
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
    contentPadding = PaddingValues(vertical = (8f + 5f * s).dp, horizontal = 10.dp),
    verticalArrangement = Arrangement.spacedBy((9f + 5f * s).dp)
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
        audioLoopMode = if (isThisAyahActive) audioState.loopMode else AyahPlaybackLoopMode.ONCE,
        isAyahActive = isThisAyahActive,
        isAyahPlaying = audioState.isAyahPlaying(verseKey),
        isAyahBuffering = audioState.isAyahBuffering(verseKey),
        isAyahPaused = audioState.isAyahPaused(verseKey),
        audioProgress = if (isThisAyahActive) audioState.progress else 0f,
        audioPositionMs = if (isThisAyahActive) audioState.currentPositionMs else 0L,
        audioDurationMs = if (isThisAyahActive) audioState.durationMs else 0L,
        activeWordPosition = activeWordPos,
        isWordAudioActive = isWordAudioActive,
        isSpeakingMeaning = audioState.activeVerseKey == verseKey && audioState.isSpeakingMeaning,
        onPlayAyahWithMode = itemPlayWithMode,
        onTogglePlayPauseResume = itemTogglePlayPauseResume,
        onTogglePlayAyah = itemTogglePlayAyah,
        onSeekAyah = itemSeekAyah,
        onWordClick = itemWordClick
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
  translationLanguage: ReaderTextLanguage,
  isLoadingTranslation: Boolean,
  translationErrorMessage: String?,
  onRetryTranslation: () -> Unit,
  expandedTafsirVerseKeys: Set<String>,
  tafseerLabel: String,
  tafseerShortName: String,
  tafseerAuthor: String,
  tafsirOverrides: Map<String, String>,
  tafseerLanguage: ReaderTextLanguage,
  loadingTafsirVerseKeys: Set<String>,
  onToggleAyahTafseer: (String) -> Unit,
  onCloseAyahTafseer: (String) -> Unit,
  onRetryAyahTafseer: (String) -> Unit,
  audioState: AudioPlaybackState,
  onToggleBookmark: (com.example.model.Ayah) -> Unit,
  onPlayAyahWithMode: (com.example.model.Ayah, AyahPlaybackLoopMode) -> Unit,
  onTogglePlayPauseResume: (com.example.model.Ayah) -> Unit,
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
          val s = pageScale.coerceIn(0.50f, 1.15f)
          Box(
            modifier = Modifier
              .fillMaxSize()
              .verticalScroll(rememberScrollState())
              .padding(vertical = (8f + 5f * s).dp, horizontal = 10.dp)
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
              onToggleTafseer = { onToggleAyahTafseer(verseKey) },
              onCloseTafseer = { onCloseAyahTafseer(verseKey) },
              onRetryTafseer = { onRetryAyahTafseer(verseKey) },
              audioLoopMode = audioState.loopMode,
              isAyahActive = isThisAyahActive,
              isAyahPlaying = audioState.isAyahPlaying(verseKey),
              isAyahBuffering = audioState.isAyahBuffering(verseKey),
              isAyahPaused = audioState.isAyahPaused(verseKey),
              audioProgress = if (isThisAyahActive) audioState.progress else 0f,
              audioPositionMs = if (isThisAyahActive) audioState.currentPositionMs else 0L,
              audioDurationMs = if (isThisAyahActive) audioState.durationMs else 0L,
              activeWordPosition = activeWordPos,
              isWordAudioActive = isWordAudioActive,
              isSpeakingMeaning = audioState.activeVerseKey == verseKey && audioState.isSpeakingMeaning,
              onPlayAyahWithMode = { mode -> onPlayAyahWithMode(ayah, mode) },
              onTogglePlayPauseResume = { onTogglePlayPauseResume(ayah) },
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
