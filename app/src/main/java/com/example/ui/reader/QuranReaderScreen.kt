package com.example.ui.reader

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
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
import com.example.ui.reader.state.rememberReadingViewStateManager
import com.example.ui.theme.LocalNoorColors
import com.example.ui.theme.OutfitFontFamily
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

private val HeaderPillShape = RoundedCornerShape(999.dp)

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
    surahNumber > 0 -> "Surah $surahNumber"
    else -> "Juz ${juzNumber.coerceIn(1, 30)}"
  }
  val ayahCountLabel = when {
    uiState.ayahs.isNotEmpty() -> "${uiState.ayahs.size} Ayahs"
    uiState.currentSurah != null -> "${uiState.currentSurah!!.versesCount} Ayahs"
    else -> "Loading..."
  }

  Box(modifier = modifier.fillMaxSize()) {
    Scaffold(
      containerColor = MaterialTheme.colorScheme.background,
      topBar = {
        // Constant Sticky Top Header (Row 1 + Row 2) — ONLY verses below scroll
        ReaderConstantStickyHeader(
          title = headerTitle,
          ayahCountText = ayahCountLabel,
          isDark = noorColors.isDark,
          isAutoScrollExpanded = uiState.isAutoScrollActive,
          isAutoScrollPlaying = uiState.isAutoScrollPlaying,
          autoScrollSpeed = autoScrollSpeed.coerceIn(1f, 5f).toInt(),
          selectedLoopMode = audioState.loopMode,
          repeatCount = audioState.repeatCount,
          playbackSpeed = audioState.playbackSpeed,
          activeQari = uiState.activeQari,
          onNavigateBack = onNavigateBack,
          onExpandAutoScroll = { viewModel.startAutoScroll() },
          onToggleAutoScrollPlay = { viewModel.toggleAutoScrollPlay() },
          onDecreaseAutoScrollSpeed = { viewModel.decreaseAutoScrollSpeed() },
          onIncreaseAutoScrollSpeed = { viewModel.increaseAutoScrollSpeed() },
          onCloseAutoScroll = { viewModel.closeAutoScroll() },
          onToggleTheme = { viewModel.toggleThemeMode(noorColors.isDark) },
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
                  mushafScript = uiState.mushafScript,
                  showTransliteration = uiState.showWordTransliteration,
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
                  mushafScript = uiState.mushafScript,
                  showTransliteration = uiState.showWordTransliteration,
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
 * Constant Sticky Top Header (`position: sticky; top: 0`) — Only Verses Below Scroll:
 * - Row 1: Back + Surah title & Ayah count (left); Expandable Auto-Scroll pill + visible Dark/Light pill (right)
 * - Row 2: Framed gold-accented AYAH AUDIO command box with ranked Qari selector & 3-mode control
 */
@Composable
private fun ReaderConstantStickyHeader(
  title: String,
  ayahCountText: String,
  isDark: Boolean,
  isAutoScrollExpanded: Boolean,
  isAutoScrollPlaying: Boolean,
  autoScrollSpeed: Int,
  selectedLoopMode: AyahPlaybackLoopMode,
  repeatCount: Int,
  playbackSpeed: Float,
  activeQari: QariInfo,
  onNavigateBack: () -> Unit,
  onExpandAutoScroll: () -> Unit,
  onToggleAutoScrollPlay: () -> Unit,
  onDecreaseAutoScrollSpeed: () -> Unit,
  onIncreaseAutoScrollSpeed: () -> Unit,
  onCloseAutoScroll: () -> Unit,
  onToggleTheme: () -> Unit,
  onOpenQariSelector: () -> Unit,
  onSelectLoopMode: (AyahPlaybackLoopMode) -> Unit,
  onCyclePlaybackSpeed: () -> Unit
) {
  val noorColors = LocalNoorColors.current

  Column(
    modifier = Modifier
      .fillMaxWidth()
      .background(MaterialTheme.colorScheme.surface)
      .statusBarsPadding()
      .testTag("reader_constant_sticky_header")
  ) {
    // Row 1: Surah Meta (Left) + Expandable Auto-Scroll Pill + Visible Theme Pill (Right)
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(start = 4.dp, end = 12.dp, top = 6.dp, bottom = 6.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween
    ) {
      // Back + Surah Title & Ayah Count
      Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
          .weight(1f)
          .padding(end = 8.dp)
      ) {
        IconButton(
          onClick = onNavigateBack,
          modifier = Modifier
            .size(38.dp)
            .testTag("reader_back_button")
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = "Back",
            tint = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.size(20.dp)
          )
        }

        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = title,
            fontFamily = OutfitFontFamily,
            style = MaterialTheme.typography.titleSmall.copy(
              fontWeight = FontWeight.Bold,
              fontSize = 15.sp
            ),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
          Text(
            text = ayahCountText,
            fontFamily = OutfitFontFamily,
            style = MaterialTheme.typography.labelSmall,
            color = noorColors.mutedText,
            fontSize = 11.sp,
            maxLines = 1
          )
        }
      }

      // Right Controls: Compact-to-Expandable Auto-Scroll Pill + Visible Dark/Light Mode Pill
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(7.dp)
      ) {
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

        VisibleThemeTogglePill(
          isDark = isDark,
          onClick = onToggleTheme
        )
      }
    }

    // Row 2: Framed AYAH AUDIO Command Box
    AudioPlaybackModeDock(
      selectedMode = selectedLoopMode,
      repeatCount = repeatCount,
      playbackSpeed = playbackSpeed,
      activeQari = activeQari,
      onOpenQariSelector = onOpenQariSelector,
      onSelectMode = onSelectLoopMode,
      onCycleSpeed = onCyclePlaybackSpeed,
      modifier = Modifier.padding(start = 12.dp, end = 12.dp, bottom = 10.dp)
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
 * Compact-to-Expandable Auto-Scroll Pill:
 * - Collapsed: Displays ONLY "Auto-Scroll"
 * - Expanded: Play/Pause circle + touch-friendly 30dp (-) & (+) steppers (1x..5x) + Close (✕)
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
      .animateContentSize(animationSpec = tween(220))
      .clip(HeaderPillShape)
      .background(
        if (isExpanded) {
          accentColor.copy(alpha = if (noorColors.isDark) 0.14f else 0.10f)
        } else {
          noorColors.homeSubtleSurface
        }
      )
      .border(
        width = 1.dp,
        color = if (isExpanded) accentColor else noorColors.cardBorder,
        shape = HeaderPillShape
      )
  ) {
    if (!isExpanded) {
      Box(
        modifier = Modifier
          .height(34.dp)
          .clickable(onClick = onExpand)
          .padding(horizontal = 12.dp)
          .testTag("auto_scroll_expand_pill"),
        contentAlignment = Alignment.Center
      ) {
        Text(
          text = "Auto-Scroll",
          fontFamily = OutfitFontFamily,
          style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
          color = if (noorColors.isDark) noorColors.lightGold else noorColors.emeraldAccent,
          fontSize = 11.5.sp,
          maxLines = 1
        )
      }
    } else {
      Row(
        modifier = Modifier
          .height(36.dp)
          .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
      ) {
        // Play/Pause Circle Button (30.dp)
        Box(
          modifier = Modifier
            .size(30.dp)
            .clip(CircleShape)
            .background(accentColor)
            .clickable(onClick = onTogglePlay)
            .testTag("auto_scroll_play_pause_button"),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
            contentDescription = if (isPlaying) "Pause Auto-Scroll" else "Resume Auto-Scroll",
            tint = if (noorColors.isDark) Color(0xFF0B1117) else Color.White,
            modifier = Modifier.size(16.dp)
          )
        }

        // Decrease Speed (-) Circle Button (30.dp)
        val canDecrease = speed > 1
        Box(
          modifier = Modifier
            .size(30.dp)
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
            modifier = Modifier.size(15.dp)
          )
        }

        // Live Speed Readout (1x .. 5x)
        Text(
          text = "${speed}x",
          fontFamily = OutfitFontFamily,
          style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
          color = MaterialTheme.colorScheme.onSurface,
          fontSize = 11.5.sp,
          modifier = Modifier
            .padding(horizontal = 1.dp)
            .testTag("auto_scroll_speed_label")
        )

        // Increase Speed (+) Circle Button (30.dp)
        val canIncrease = speed < 5
        Box(
          modifier = Modifier
            .size(30.dp)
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
            modifier = Modifier.size(15.dp)
          )
        }

        // Close (✕) Circle Button — stops scrolling and collapses back to "Auto-Scroll"
        Box(
          modifier = Modifier
            .size(30.dp)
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
            modifier = Modifier.size(15.dp)
          )
        }
      }
    }
  }
}

/**
 * Tap-to-Cycle Crescent Moon & Star Theme Pill (`height: 36.dp`, `border-radius: 18.dp`, `padding: 0 11.dp`)
 * displaying the 1.75px stroke Crescent Moon & Star SVG alongside the compact theme index/label.
 */
@Composable
private fun VisibleThemeTogglePill(
  isDark: Boolean,
  onClick: () -> Unit
) {
  val noorColors = LocalNoorColors.current

  com.example.ui.theme.CrescentThemeCyclePillButton(
    appTheme = noorColors.appTheme,
    onClick = onClick,
    modifier = Modifier.testTag("reader_theme_toggle_pill")
  )
}

@Composable
private fun ContinuousReaderView(
  ayahs: List<com.example.model.Ayah>,
  listState: LazyListState,
  bookmarkedKeys: Set<String>,
  arabicFontSize: Float,
  translationFontSize: Float,
  mushafScript: MushafScript,
  showTransliteration: Boolean,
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
        mushafScript = mushafScript,
        showTransliteration = showTransliteration,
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
  mushafScript: MushafScript,
  showTransliteration: Boolean,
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
              mushafScript = mushafScript,
              showTransliteration = showTransliteration,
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
                text = "Ayah ${pagerState.currentPage + 1} of ${ayahs.size}",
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
