package com.example.ui.reader.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.AudioPlaybackState
import com.example.audio.AyahPlaybackLoopMode
import com.example.audio.QuranAudioUrls
import com.example.model.Ayah
import com.example.model.MushafScript
import com.example.model.WordTranslation
import com.example.ui.reader.ReaderTextLanguage
import com.example.ui.reader.state.AyahHeaderAudioState
import com.example.ui.reader.state.AyahWordAudioHighlight
import com.example.ui.reader.state.CachedCompactLineHeightStyle
import com.example.ui.reader.state.CachedCompactPlatformTextStyle
import com.example.ui.reader.state.CachedIncludeFontPaddingPlatformStyle
import com.example.ui.reader.state.ImmutableList
import com.example.ui.reader.state.ReaderCardStyles
import com.example.ui.reader.state.rememberReaderCardStyles
import com.example.ui.theme.AudioSeekBarGold
import com.example.ui.theme.AudioSeekBarNavy
import com.example.ui.theme.IndoPakMushafDisplayFormatter
import com.example.ui.theme.LocalIndoPakFontFamily
import com.example.ui.theme.LocalNoorColors
import com.example.ui.theme.LocalUrduFontFamily
import com.example.ui.theme.LocalUthmaniFontFamily
import com.example.ui.theme.NotoNaskhArabicFontFamily
import com.example.ui.theme.UrduFontManager

private val TafseerTriggerShape = RoundedCornerShape(6.dp)
private val AudioCapsuleShape = RoundedCornerShape(6.dp)
private val ActBtnShape = RoundedCornerShape(4.5.dp)
private val HeroWordHighlightShape = RoundedCornerShape(5.dp)
private val PillPremBorder = Color(0x73B08538)
private val Style4EGoldInkLight = Color(0xFF7A5410)
private val TafseerPillFixedHeight = 26.dp
private val SeekBarFillColors = listOf(AudioSeekBarNavy, AudioSeekBarGold)
private val DarkSeekBarTrackColor = AudioSeekBarNavy.copy(alpha = 0.55f)

/**
 * Exact Style 4E Ayah Card (`ayah-card`):
 * - Uses screen-level cached [ReaderCardStyles] so zero `RoundedCornerShape`, `Brush`, `Color`,
 *   or `TextStyle` objects are allocated inside `LazyColumn` items during scrolling.
 * - Isolates live audio state via [audioStateProvider] + scoped `derivedStateOf` child slots so
 *   50ms playback progress ticks NEVER recompose non-playing Ayah cards or the parent `LazyColumn`.
 * - Avoids per-card `BoxWithConstraints` (`SubcomposeLayout`) and idle `Animatable` allocations.
 */
@Composable
fun AyahCard(
  ayah: Ayah,
  isBookmarked: Boolean,
  onToggleBookmark: () -> Unit,
  arabicFontSize: Float = 26f,
  translationFontSize: Float = 13.5f,
  pageScale: Float = 0.80f,
  translationScale: Float = 1.0f,
  mushafScript: MushafScript = MushafScript.UTHMANI,
  showWordMeaning: Boolean = true,
  showTransliteration: Boolean = false,
  isTranslationVisible: Boolean = true,
  translationOverride: String? = null,
  translationLabel: String = "Saheeh International",
  translationLanguage: ReaderTextLanguage = ReaderTextLanguage.ENGLISH,
  isLoadingTranslation: Boolean = false,
  translationErrorMessage: String? = null,
  onRetryTranslation: (() -> Unit)? = null,
  isTafseerExpanded: Boolean = false,
  tafseerLabel: String = "Tafsir Ibn Kathir",
  tafseerShortName: String = "Ibn Kathir",
  tafseerAuthor: String = "Hafiz Ibn Kathir",
  tafseerText: String? = null,
  tafseerLanguage: ReaderTextLanguage = ReaderTextLanguage.ENGLISH,
  isLoadingTafseer: Boolean = false,
  onToggleTafseer: () -> Unit = {},
  onCloseTafseer: () -> Unit = {},
  onRetryTafseer: (() -> Unit)? = null,
  audioLoopMode: AyahPlaybackLoopMode = AyahPlaybackLoopMode.ONCE,
  isAyahActive: Boolean = false,
  isAyahPlaying: Boolean = false,
  isAyahBuffering: Boolean = false,
  isAyahPaused: Boolean = false,
  audioProgress: Float = 0f,
  audioPositionMs: Long = 0L,
  audioDurationMs: Long = 0L,
  activeWordPosition: Int? = null,
  isWordAudioActive: Boolean = false,
  isSpeakingMeaning: Boolean = false,
  onPlayAyahWithMode: (AyahPlaybackLoopMode) -> Unit = {},
  onTogglePlayPauseResume: () -> Unit = { onPlayAyahWithMode(AyahPlaybackLoopMode.ONCE) },
  onTogglePlayAyah: () -> Unit = {},
  onSeekAyah: (Float) -> Unit = {},
  onWordClick: (WordTranslation) -> Unit = {},
  styles: ReaderCardStyles? = null,
  isNarrowCard: Boolean = false,
  audioStateProvider: (() -> AudioPlaybackState)? = null,
  modifier: Modifier = Modifier
) {
  val noorColors = LocalNoorColors.current
  val resolvedStyles = styles ?: rememberReaderCardStyles(pageScale = pageScale, noorColors = noorColors)
  val s = resolvedStyles.s
  val cardShape = resolvedStyles.cardShape
  val verseKey = ayah.verseKey
  val verseEndNumber = remember(ayah.ayahNumber) { "(${ayah.ayahNumber})" }
  val verseTag = remember(ayah.surahNumber, ayah.ayahNumber) { "${ayah.surahNumber}_${ayah.ayahNumber}" }

  // Boolean derived state flips ONLY when THIS specific ayah starts/stops — NEVER on 50ms progress ticks.
  val isCardHighlighted by remember(
    verseKey,
    audioStateProvider,
    isAyahActive,
    isAyahPlaying,
    isAyahBuffering,
    isWordAudioActive
  ) {
    derivedStateOf {
      if (audioStateProvider != null) {
        val st = audioStateProvider()
        st.isAyahActive(verseKey) ||
          (st.activeVerseKey == verseKey && (st.isPlaying || st.isBuffering || st.isSpeakingMeaning))
      } else {
        isAyahActive || isAyahPlaying || isAyahBuffering || isWordAudioActive
      }
    }
  }

  val cardBorderColor = if (isCardHighlighted) resolvedStyles.activeCardBorder else noorColors.cardBorder
  val glowModifier = if (isCardHighlighted) {
    Modifier.shadow(
      elevation = 5.dp,
      shape = cardShape,
      ambientColor = resolvedStyles.activeCardGlowShadow,
      spotColor = resolvedStyles.activeCardGlowShadow
    )
  } else {
    Modifier
  }

  val baseTextStyle = LocalTextStyle.current
  val quranTextStyle = remember(baseTextStyle) {
    baseTextStyle.copy(platformStyle = CachedIncludeFontPaddingPlatformStyle)
  }
  val compactPillStyle = remember(baseTextStyle) {
    baseTextStyle.copy(
      platformStyle = CachedCompactPlatformTextStyle,
      lineHeightStyle = CachedCompactLineHeightStyle
    )
  }

  Card(
    modifier = modifier
      .fillMaxWidth()
      .then(glowModifier)
      .testTag("ayah_card_$verseTag")
      .border(
        width = 1.dp,
        color = cardBorderColor,
        shape = cardShape
      ),
    shape = cardShape,
    colors = CardDefaults.cardColors(
      containerColor = MaterialTheme.colorScheme.surface
    ),
    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(
          top = resolvedStyles.cardPaddingTop,
          start = resolvedStyles.cardPaddingHorizontal,
          end = resolvedStyles.cardPaddingHorizontal,
          bottom = resolvedStyles.cardPaddingBottom
        )
    ) {
      // 1. Card Header (`ayah-head`): bottom padding 8.dp, 1.dp divider, 10.dp bottom margin
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(bottom = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        // Left: ONLY the Ayah key (`1:3`, `11.sp` Medium muted or gold when active)
        Text(
          text = verseKey,
          fontFamily = FontFamily.SansSerif,
          fontSize = 11.sp,
          fontWeight = FontWeight.Medium,
          color = if (isCardHighlighted) resolvedStyles.goldAccent else noorColors.mutedText,
          maxLines = 1,
          modifier = Modifier.testTag("ayah_ref_pill_$verseTag")
        )

        // Right (`ayah-audio-capsule`): isolated child slot so 50ms progress ticks NEVER recompose it
        AyahHeaderAudioCapsuleSlot(
          verseKey = verseKey,
          verseTag = verseTag,
          isNarrow = isNarrowCard,
          styles = resolvedStyles,
          audioStateProvider = audioStateProvider,
          fallbackLoopMode = audioLoopMode,
          fallbackIsActive = isAyahActive,
          fallbackIsBuffering = isAyahBuffering,
          fallbackIsPaused = isAyahPaused,
          onTogglePlayPauseResume = onTogglePlayPauseResume,
          onPlayAyahWithMode = onPlayAyahWithMode
        )
      }

      // `1.dp` bottom divider under `ayah-head`
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(1.dp)
          .background(noorColors.cardBorder)
      )

      // Slim interactive seek bar — completely isolated leaf composable (short-circuits on idle cards)
      AyahAudioSeekBarSlot(
        verseKey = verseKey,
        verseTag = verseTag,
        audioStateProvider = audioStateProvider,
        fallbackIsActive = isAyahActive,
        fallbackIsPlaying = isAyahPlaying,
        fallbackIsBuffering = isAyahBuffering,
        fallbackProgress = audioProgress,
        fallbackPositionMs = audioPositionMs,
        fallbackDurationMs = audioDurationMs,
        onSeekAyah = onSeekAyah
      )

      // `10.dp` bottom margin after `ayah-head`
      Spacer(modifier = Modifier.height(10.dp))

      // 2 & 3. Mushaf Area + Word-by-Word Grid — isolated slot reacting ONLY to activeWordPosition on THIS verse
      AyahMushafAndWordByWordSlot(
        ayah = ayah,
        verseKey = verseKey,
        verseTag = verseTag,
        verseEndNumber = verseEndNumber,
        mushafScript = mushafScript,
        showWordMeaning = showWordMeaning,
        showTransliteration = showTransliteration,
        styles = resolvedStyles,
        quranTextStyle = quranTextStyle,
        audioStateProvider = audioStateProvider,
        fallbackActiveWordPosition = activeWordPosition,
        fallbackIsWordAudioActive = isWordAudioActive,
        fallbackIsSpeakingMeaning = isSpeakingMeaning,
        onWordClick = onWordClick
      )

      // 4. Full Translation directly below `wbw-grid` (hidden when user picks "Hidden")
      if (isTranslationVisible) {
        val hasOverride = !translationOverride.isNullOrBlank()
        TranslationSection(
          translation = if (hasOverride) translationOverride!! else ayah.englishTranslation,
          pageScale = s,
          translationScale = translationScale,
          label = translationLabel,
          language = translationLanguage,
          isUsingFallbackEnglish = translationLanguage != ReaderTextLanguage.ENGLISH && !hasOverride,
          isLoading = isLoadingTranslation && !hasOverride,
          offlineErrorMessage = if (!hasOverride) translationErrorMessage else null,
          onRetryTranslation = onRetryTranslation
        )
      }

      // 5. Footer row (`.tr-foot`)
      Spacer(modifier = Modifier.height(resolvedStyles.footerTopMargin))
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(1.dp)
          .background(noorColors.cardBorder)
      )
      Spacer(modifier = Modifier.height(resolvedStyles.footerTopPadding))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        ReadTafseerTriggerBar(
          tafseerShortName = tafseerShortName,
          tafseerLanguage = tafseerLanguage,
          isExpanded = isTafseerExpanded,
          styles = resolvedStyles,
          compactStyle = compactPillStyle,
          onClick = onToggleTafseer,
          testTag = "read_tafseer_button_$verseTag",
          modifier = Modifier.weight(1f, fill = false)
        )

        Text(
          text = verseKey,
          fontFamily = FontFamily.SansSerif,
          fontSize = 9.5.sp,
          fontWeight = FontWeight.Normal,
          color = noorColors.mutedText,
          maxLines = 1,
          softWrap = false,
          modifier = Modifier
            .padding(start = 8.dp)
            .testTag("ayah_footer_ref_$verseTag")
        )
      }

      // 6. Expandable Per-Ayah Tafseer Drawer directly below the trigger
      TafseerSection(
        visible = isTafseerExpanded,
        bookName = tafseerLabel,
        bookAuthor = tafseerAuthor,
        tafseerText = tafseerText,
        isLoading = isLoadingTafseer,
        pageScale = s,
        language = tafseerLanguage,
        onClose = onCloseTafseer,
        onRetry = onRetryTafseer,
        verseTag = verseTag
      )
    }
  }
}

/**
 * Isolated Play / Repeat / Play All capsule.
 * Reads ONLY [AyahHeaderAudioState] via `derivedStateOf` so 50ms progress ticks never trigger recomposition.
 */
@Composable
private fun AyahHeaderAudioCapsuleSlot(
  verseKey: String,
  verseTag: String,
  isNarrow: Boolean,
  styles: ReaderCardStyles,
  audioStateProvider: (() -> AudioPlaybackState)?,
  fallbackLoopMode: AyahPlaybackLoopMode,
  fallbackIsActive: Boolean,
  fallbackIsBuffering: Boolean,
  fallbackIsPaused: Boolean,
  onTogglePlayPauseResume: () -> Unit,
  onPlayAyahWithMode: (AyahPlaybackLoopMode) -> Unit
) {
  val noorColors = LocalNoorColors.current
  val headerAudio by remember(
    verseKey,
    audioStateProvider,
    fallbackLoopMode,
    fallbackIsActive,
    fallbackIsBuffering,
    fallbackIsPaused
  ) {
    derivedStateOf {
      if (audioStateProvider != null) {
        val st = audioStateProvider()
        val active = st.isAyahActive(verseKey)
        if (!active && !st.isAyahBuffering(verseKey)) {
          AyahHeaderAudioState.IDLE
        } else {
          AyahHeaderAudioState(
            isAyahActive = active,
            isAyahBuffering = st.isAyahBuffering(verseKey),
            isAyahPaused = st.isAyahPaused(verseKey),
            loopMode = if (active) st.loopMode else AyahPlaybackLoopMode.ONCE
          )
        }
      } else {
        AyahHeaderAudioState(
          isAyahActive = fallbackIsActive,
          isAyahBuffering = fallbackIsBuffering,
          isAyahPaused = fallbackIsPaused,
          loopMode = if (fallbackIsActive) fallbackLoopMode else AyahPlaybackLoopMode.ONCE
        )
      }
    }
  }

  val isAyahActive = headerAudio.isAyahActive
  val isAyahPaused = headerAudio.isAyahPaused
  val isAyahBuffering = headerAudio.isAyahBuffering
  val audioLoopMode = headerAudio.loopMode

  val isPlayOnceActive = isAyahActive && audioLoopMode == AyahPlaybackLoopMode.ONCE
  val isRepeatActive = isAyahActive && audioLoopMode == AyahPlaybackLoopMode.REPEAT_ONE
  val isPlayAllActive = isAyahActive && audioLoopMode == AyahPlaybackLoopMode.AUTO_NEXT
  val primaryLabel = when {
    isAyahActive && isAyahPaused -> "Resume"
    isAyahActive -> "Pause"
    else -> "Play"
  }
  val primaryIcon = if (isAyahActive && !isAyahPaused) {
    Icons.Default.Pause
  } else {
    Icons.Default.PlayArrow
  }

  val onRepeatClick = remember(onPlayAyahWithMode) { { onPlayAyahWithMode(AyahPlaybackLoopMode.REPEAT_ONE) } }
  val onPlayAllClick = remember(onPlayAyahWithMode) { { onPlayAyahWithMode(AyahPlaybackLoopMode.AUTO_NEXT) } }

  Row(
    modifier = Modifier
      .height(24.dp)
      .clip(AudioCapsuleShape)
      .background(styles.capsuleBg)
      .border(1.dp, noorColors.cardBorder, AudioCapsuleShape)
      .padding(1.5.dp)
      .testTag("ayah_audio_capsule_$verseTag"),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(1.5.dp)
  ) {
    CapsuleActionButton(
      label = primaryLabel,
      icon = primaryIcon,
      isActive = isPlayOnceActive,
      isBuffering = isAyahBuffering && !isAyahPaused,
      showIconWhenActive = isAyahActive,
      accentIconWhenInactive = isAyahActive && !isPlayOnceActive,
      isNarrow = isNarrow,
      styles = styles,
      onClick = onTogglePlayPauseResume,
      testTag = "play_ayah_button_$verseTag"
    )

    CapsuleVerticalDivider(color = styles.capsuleDividerColor)

    CapsuleActionButton(
      label = "Repeat",
      icon = Icons.Default.Repeat,
      isActive = isRepeatActive,
      isNarrow = isNarrow,
      styles = styles,
      onClick = onRepeatClick,
      testTag = "repeat_ayah_button_$verseTag"
    )

    CapsuleVerticalDivider(color = styles.capsuleDividerColor)

    CapsuleActionButton(
      label = "Play All",
      icon = null,
      isActive = isPlayAllActive,
      isNarrow = isNarrow,
      styles = styles,
      onClick = onPlayAllClick,
      testTag = "play_all_ayah_button_$verseTag"
    )
  }
}

/**
 * Isolated seek bar slot.
 * Short-circuits immediately on idle cards (zero `AnimatedVisibility` allocation while scrolling),
 * and on the 1 active card delegates live progress reads strictly inside [SlimAyahAudioProgressBar].
 */
@Composable
private fun AyahAudioSeekBarSlot(
  verseKey: String,
  verseTag: String,
  audioStateProvider: (() -> AudioPlaybackState)?,
  fallbackIsActive: Boolean,
  fallbackIsPlaying: Boolean,
  fallbackIsBuffering: Boolean,
  fallbackProgress: Float,
  fallbackPositionMs: Long,
  fallbackDurationMs: Long,
  onSeekAyah: (Float) -> Unit
) {
  val isVisible by remember(
    verseKey,
    audioStateProvider,
    fallbackIsActive,
    fallbackIsPlaying,
    fallbackIsBuffering
  ) {
    derivedStateOf {
      if (audioStateProvider != null) {
        val st = audioStateProvider()
        st.isAyahActive(verseKey) || st.isAyahPlaying(verseKey) || st.isAyahBuffering(verseKey)
      } else {
        fallbackIsActive || fallbackIsPlaying || fallbackIsBuffering
      }
    }
  }

  var everVisible by remember { mutableStateOf(isVisible) }
  if (isVisible && !everVisible) {
    everVisible = true
  }
  if (!everVisible) return

  AnimatedVisibility(
    visible = isVisible,
    enter = expandVertically(tween(180)) + fadeIn(tween(140)),
    exit = shrinkVertically(tween(160)) + fadeOut(tween(120))
  ) {
    Column {
      Spacer(modifier = Modifier.height(6.dp))
      if (audioStateProvider != null) {
        val progressProvider = remember(verseKey, audioStateProvider) {
          {
            val st = audioStateProvider()
            if (st.isAyahActive(verseKey)) st.progress else 0f
          }
        }
        val activeState by remember(verseKey, audioStateProvider) {
          derivedStateOf {
            val st = audioStateProvider()
            val active = st.isAyahActive(verseKey)
            Triple(active, st.isAyahPlaying(verseKey), if (active) st.durationMs else 0L)
          }
        }
        val positionSeconds by remember(verseKey, audioStateProvider) {
          derivedStateOf {
            val st = audioStateProvider()
            if (st.isAyahActive(verseKey)) st.currentPositionMs / 1000L else 0L
          }
        }
        SlimAyahAudioProgressBar(
          progressProvider = progressProvider,
          isActive = activeState.first,
          isPlaying = activeState.second,
          positionMs = positionSeconds * 1000L,
          durationMs = activeState.third,
          onSeek = onSeekAyah,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("ayah_audio_progress_$verseTag")
        )
      } else {
        SlimAyahAudioProgressBar(
          progressProvider = { if (fallbackIsActive) fallbackProgress else 0f },
          isActive = fallbackIsActive,
          isPlaying = fallbackIsPlaying,
          positionMs = if (fallbackIsActive) fallbackPositionMs else 0L,
          durationMs = if (fallbackIsActive) fallbackDurationMs else 0L,
          onSeek = onSeekAyah,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("ayah_audio_progress_$verseTag")
        )
      }
    }
  }
}

/**
 * Isolated Mushaf + Word-by-Word slot.
 * Only recomposes when [AyahWordAudioHighlight] flips for THIS specific verse (never on 50ms progress ticks,
 * and never on non-playing Ayah cards).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AyahMushafAndWordByWordSlot(
  ayah: Ayah,
  verseKey: String,
  verseTag: String,
  verseEndNumber: String,
  mushafScript: MushafScript,
  showWordMeaning: Boolean,
  showTransliteration: Boolean,
  styles: ReaderCardStyles,
  quranTextStyle: TextStyle,
  audioStateProvider: (() -> AudioPlaybackState)?,
  fallbackActiveWordPosition: Int?,
  fallbackIsWordAudioActive: Boolean,
  fallbackIsSpeakingMeaning: Boolean,
  onWordClick: (WordTranslation) -> Unit
) {
  val noorColors = LocalNoorColors.current
  val s = styles.s
  val mushafShape = styles.mushafShape
  val mushafFontSize = styles.mushafFontSize
  val mushafLineHeight = if (mushafScript == MushafScript.INDOPAK) {
    mushafFontSize * 2.10f
  } else {
    mushafFontSize * 2.0f
  }

  val wordHighlight by remember(
    verseKey,
    audioStateProvider,
    fallbackActiveWordPosition,
    fallbackIsWordAudioActive,
    fallbackIsSpeakingMeaning
  ) {
    derivedStateOf {
      if (audioStateProvider != null) {
        val st = audioStateProvider()
        if (st.activeVerseKey != verseKey) {
          AyahWordAudioHighlight.NONE
        } else {
          AyahWordAudioHighlight(
            activeWordPosition = st.activeWordForVerse(verseKey),
            isWordAudioActive = st.isPlaying || st.isBuffering || st.isSpeakingMeaning,
            isSpeakingMeaning = st.isSpeakingMeaning
          )
        }
      } else {
        if (fallbackActiveWordPosition == null && !fallbackIsWordAudioActive && !fallbackIsSpeakingMeaning) {
          AyahWordAudioHighlight.NONE
        } else {
          AyahWordAudioHighlight(
            activeWordPosition = fallbackActiveWordPosition,
            isWordAudioActive = fallbackIsWordAudioActive,
            isSpeakingMeaning = fallbackIsSpeakingMeaning
          )
        }
      }
    }
  }

  val activeQuranFont = if (mushafScript == MushafScript.INDOPAK) {
    LocalIndoPakFontFamily.current
  } else {
    LocalUthmaniFontFamily.current
  }

  // 2. Mushaf Area (`mushaf-area`)
  CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
    if (mushafScript == MushafScript.INDOPAK) {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .background(noorColors.fullAyahBoxBackground, mushafShape)
          .border(1.dp, noorColors.cardBorder, mushafShape)
          .padding(
            vertical = styles.mushafIndoPakPaddingVertical,
            horizontal = styles.mushafIndoPakPaddingHorizontal
          ),
        contentAlignment = Alignment.Center
      ) {
        IndoPakMushafVerbatimText(
          ayah = ayah,
          verseTag = verseTag,
          verseEndNumber = verseEndNumber,
          quranFontFamily = activeQuranFont,
          quranTextStyle = quranTextStyle,
          mushafFontSize = mushafFontSize,
          mushafLineHeight = mushafLineHeight,
          pageScale = s,
          goldAccent = styles.goldAccent,
          activeBg = styles.indoPakActiveBg,
          activeWordPosition = wordHighlight.activeWordPosition,
          onWordClick = onWordClick
        )
      }
    } else {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .background(noorColors.fullAyahBoxBackground, mushafShape)
          .border(1.dp, noorColors.cardBorder, mushafShape)
          .padding(
            vertical = styles.mushafUthmaniPaddingVertical,
            horizontal = styles.mushafUthmaniPaddingHorizontal
          ),
        contentAlignment = Alignment.Center
      ) {
        if (ayah.words.isNotEmpty()) {
          FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(2.dp)
          ) {
            ayah.words.forEach { word ->
              if (!word.isPause) {
                key(word.position) {
                  val isHeroWordActive = wordHighlight.activeWordPosition == word.position
                  val onHeroWordClick = remember(word.position, onWordClick) {
                    { onWordClick(word) }
                  }
                  HeroAyahWordToken(
                    word = word,
                    mushafScript = mushafScript,
                    quranFontFamily = activeQuranFont,
                    quranTextStyle = quranTextStyle,
                    arabicFontSize = mushafFontSize,
                    lineHeight = mushafLineHeight,
                    goldOutline = styles.goldAccent,
                    activeBg = styles.heroWordActiveBg,
                    isHighlighted = isHeroWordActive,
                    onClick = onHeroWordClick
                  )
                }
              }
            }

            // Gold Ayah end `(2)` (`(12 * s).sp`)
            Box(
              modifier = Modifier
                .align(Alignment.CenterVertically)
                .padding(horizontal = 3.dp)
                .testTag("ayah_end_mark_${ayah.ayahNumber}")
            ) {
              CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Text(
                  text = verseEndNumber,
                  fontFamily = FontFamily.SansSerif,
                  fontSize = (12f * s).sp,
                  fontWeight = FontWeight.SemiBold,
                  color = styles.goldAccent,
                  lineHeight = mushafLineHeight.sp
                )
              }
            }
          }
        } else {
          Text(
            text = "${ayah.arabicTextFor(mushafScript)} $verseEndNumber",
            fontFamily = activeQuranFont,
            fontSize = mushafFontSize.sp,
            fontWeight = FontWeight.Normal,
            lineHeight = mushafLineHeight.sp,
            color = noorColors.fullAyahArabicText,
            textAlign = TextAlign.Center,
            style = quranTextStyle,
            modifier = Modifier.fillMaxWidth()
          )
        }
      }
    }
  }

  // Bottom spacing after Mushaf box: `(5 + 4 * s).dp`
  Spacer(modifier = Modifier.height(styles.mushafBottomSpacing))

  // 3. Side-aligned hint (`Tap word for audio`) + Word-by-Word Grid (`wbw-grid`)
  if (ayah.words.isNotEmpty()) {
    val immutableWords = remember(ayah.words) { ImmutableList(ayah.words) }
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(start = 2.dp, bottom = styles.hintBottomSpacing),
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = "Tap word for audio",
          fontFamily = FontFamily.SansSerif,
          fontSize = 8.8.sp,
          fontWeight = FontWeight.Normal,
          letterSpacing = 0.2.sp,
          color = styles.hintColor,
          maxLines = 1,
          modifier = Modifier.testTag("tap_word_audio_hint_$verseTag")
        )
      }
    }

    WordByWordSectionImmutable(
      words = immutableWords,
      pageScale = s,
      mushafScript = mushafScript,
      showWordMeaning = showWordMeaning,
      showTransliteration = showTransliteration,
      activeWordPosition = wordHighlight.activeWordPosition,
      isPlayingAudio = wordHighlight.isWordAudioActive,
      isSpeakingMeaning = wordHighlight.isSpeakingMeaning,
      onWordClick = onWordClick,
      styles = styles
    )
    // WBW grid bottom margin: `(8 + 6 * s).dp`
    Spacer(modifier = Modifier.height(styles.wbwBottomSpacing))
  }
}

/**
 * Exact Slim `26.dp` Bottom `Read Tafseer` Pill (`.taf-pill`):
 * Uses hoisted [ReaderCardStyles] brushes/colors and zero per-card `Animatable` allocations.
 */
@Composable
private fun ReadTafseerTriggerBar(
  tafseerShortName: String,
  tafseerLanguage: ReaderTextLanguage,
  isExpanded: Boolean,
  styles: ReaderCardStyles,
  compactStyle: TextStyle,
  onClick: () -> Unit,
  testTag: String,
  modifier: Modifier = Modifier
) {
  val noorColors = LocalNoorColors.current
  val urduFontFamily = LocalUrduFontFamily.current
  val goldAccent = styles.goldAccent
  val isUrdu = tafseerLanguage == ReaderTextLanguage.URDU || UrduFontManager.containsUrduCharacters(tafseerShortName)
  val isArabic = !isUrdu && tafseerLanguage == ReaderTextLanguage.ARABIC
  val isRtlBook = isUrdu || isArabic

  val textColor = if (isExpanded) styles.pillPremInk else MaterialTheme.colorScheme.onSurface
  val borderColor = if (isExpanded) PillPremBorder else noorColors.cardBorder

  val shortNameFont = when {
    isUrdu -> urduFontFamily
    isArabic -> NotoNaskhArabicFontFamily
    else -> FontFamily.SansSerif
  }
  val shortNameSizeSp = when {
    isUrdu -> 9f
    isArabic -> 9.8f
    else -> 9.2f
  }
  val shortNameLineHeight = when {
    isUrdu -> 9.sp
    isArabic -> 11.sp
    else -> 11.sp
  }

  val lineStrongColor = styles.pillLineStrong
  val backgroundModifier = if (isExpanded) {
    Modifier.background(styles.pillPremBg)
  } else {
    Modifier
      .background(styles.pillTileBrush)
      .drawWithContent {
        drawContent()
        val edgeH = 1.2.dp.toPx()
        drawRect(
          color = lineStrongColor,
          topLeft = Offset(0f, size.height - edgeH),
          size = Size(size.width, edgeH)
        )
      }
  }

  CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
    Row(
      modifier = modifier
        .wrapContentWidth()
        .height(TafseerPillFixedHeight)
        .clip(TafseerTriggerShape)
        .clipToBounds()
        .then(backgroundModifier)
        .border(1.dp, borderColor, TafseerTriggerShape)
        .clickable(onClick = onClick)
        .padding(horizontal = 8.dp)
        .testTag(testTag),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(4.5.dp)
    ) {
      Icon(
        imageVector = Icons.AutoMirrored.Filled.MenuBook,
        contentDescription = null,
        tint = goldAccent,
        modifier = Modifier.size(9.dp)
      )
      Text(
        text = if (isExpanded) "Hide Tafseer" else "Read Tafseer",
        fontFamily = FontFamily.SansSerif,
        fontSize = 9.2.sp,
        lineHeight = 11.sp,
        fontWeight = FontWeight.Normal,
        color = textColor,
        style = compactStyle,
        maxLines = 1,
        softWrap = false
      )
      Text(
        text = "·",
        fontFamily = FontFamily.SansSerif,
        fontSize = 9.2.sp,
        lineHeight = 11.sp,
        fontWeight = FontWeight.Normal,
        color = goldAccent,
        style = compactStyle,
        maxLines = 1,
        softWrap = false
      )
      Box(
        modifier = Modifier
          .weight(1f, fill = false)
          .then(if (isUrdu) Modifier.wrapContentHeight(unbounded = true) else Modifier),
        contentAlignment = Alignment.Center
      ) {
        CompositionLocalProvider(
          LocalLayoutDirection provides if (isRtlBook) LayoutDirection.Rtl else LayoutDirection.Ltr
        ) {
          Text(
            text = tafseerShortName,
            fontFamily = shortNameFont,
            fontSize = shortNameSizeSp.sp,
            lineHeight = shortNameLineHeight,
            fontWeight = FontWeight.Normal,
            color = textColor,
            style = compactStyle,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
            modifier = if (isUrdu) Modifier.offset(y = (-3).dp) else Modifier
          )
        }
      }
      Icon(
        imageVector = Icons.Default.KeyboardArrowDown,
        contentDescription = if (isExpanded) "Collapse Tafseer" else "Expand Tafseer",
        tint = if (isExpanded) goldAccent else noorColors.mutedText,
        modifier = Modifier
          .size(9.dp)
          .rotate(if (isExpanded) 180f else 0f)
      )
    }
  }
}

@Composable
private fun CapsuleVerticalDivider(color: Color) {
  Box(
    modifier = Modifier
      .width(1.dp)
      .height(11.dp)
      .background(color)
  )
}

/**
 * Exact `act-btn` inside `ayah-audio-capsule`.
 * Uses hoisted [ReaderCardStyles.capsuleActiveBgBrush] (zero per-button `Brush` allocations).
 */
@Composable
private fun CapsuleActionButton(
  label: String,
  icon: ImageVector?,
  isActive: Boolean,
  isNarrow: Boolean,
  styles: ReaderCardStyles,
  onClick: () -> Unit,
  testTag: String,
  isBuffering: Boolean = false,
  showIconWhenActive: Boolean = false,
  accentIconWhenInactive: Boolean = false
) {
  val noorColors = LocalNoorColors.current
  val goldAccent = styles.goldAccent

  val contentColor = when {
    isActive && noorColors.isDark -> noorColors.lightGold
    isActive -> Style4EGoldInkLight
    else -> MaterialTheme.colorScheme.onSurface
  }

  Row(
    modifier = Modifier
      .height(20.dp)
      .clip(ActBtnShape)
      .then(
        if (isActive) {
          Modifier
            .background(styles.capsuleActiveBgBrush)
            .border(1.dp, goldAccent, ActBtnShape)
        } else {
          Modifier
        }
      )
      .clickable(onClick = onClick)
      .padding(horizontal = if (isNarrow) 4.5.dp else 6.dp)
      .testTag(testTag),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(2.5.dp)
  ) {
    if (isBuffering) {
      CircularProgressIndicator(
        strokeWidth = 1.4.dp,
        color = goldAccent,
        modifier = Modifier.size(9.5.dp)
      )
    } else if (isActive && !showIconWhenActive) {
      Box(
        modifier = Modifier
          .size(4.dp)
          .clip(CircleShape)
          .background(goldAccent)
      )
    } else if (icon != null) {
      val iconTint = when {
        isActive -> contentColor
        accentIconWhenInactive -> goldAccent
        else -> contentColor.copy(alpha = 0.85f)
      }
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = iconTint,
        modifier = Modifier.size(10.dp)
      )
    }

    Text(
      text = label,
      fontFamily = FontFamily.SansSerif,
      fontSize = if (isNarrow) 9.5.sp else 10.sp,
      fontWeight = FontWeight.Medium,
      color = contentColor,
      maxLines = 1,
      softWrap = false
    )
  }
}

/**
 * Verbatim Indo-Pak Mushaf renderer using official Quran Foundation `text_indopak_nastaleeq`
 * paired strictly with `indopak-nastaleeq-waqf-lazim-v4.2.1.ttf`.
 */
@Composable
private fun IndoPakMushafVerbatimText(
  ayah: Ayah,
  verseTag: String,
  verseEndNumber: String,
  quranFontFamily: FontFamily,
  quranTextStyle: TextStyle,
  mushafFontSize: Float,
  mushafLineHeight: Float,
  pageScale: Float,
  goldAccent: Color,
  activeBg: Color,
  activeWordPosition: Int?,
  onWordClick: (WordTranslation) -> Unit
) {
  val noorColors = LocalNoorColors.current
  val verbatimText = remember(ayah.arabicTextIndopak, ayah.arabicText, ayah.words) {
    IndoPakMushafDisplayFormatter.resolveIndoPakVerseText(ayah)
  }

  val baseFormatted = remember(
    verbatimText,
    verseEndNumber,
    pageScale,
    goldAccent
  ) {
    IndoPakMushafDisplayFormatter.formatForCompose(
      rawText = verbatimText,
      fallbackVerseEndNumber = verseEndNumber,
      fallbackBadgeFontSize = (12f * pageScale).sp,
      fallbackBadgeColor = goldAccent
    )
  }

  val spokenWordRanges = remember(baseFormatted.tokenRanges, ayah.words) {
    val ranges = ArrayList<Pair<IntRange, WordTranslation>>()
    var tokenCursor = 0
    val tokenRanges = baseFormatted.tokenRanges
    for (word in ayah.words) {
      if (word.isPause) continue
      val wordText = word.arabicFor(MushafScript.INDOPAK).trim()
      if (wordText.isEmpty()) continue
      var matchedIdx = -1
      for (i in tokenCursor until tokenRanges.size) {
        val candidate = tokenRanges[i].tokenText
        if (candidate == wordText || candidate.contains(wordText) || wordText.contains(candidate)) {
          matchedIdx = i
          break
        }
      }
      if (matchedIdx >= 0) {
        ranges.add(tokenRanges[matchedIdx].range to word)
        tokenCursor = matchedIdx + 1
      }
    }
    ranges
  }

  val formatted = remember(
    baseFormatted,
    verbatimText,
    verseEndNumber,
    pageScale,
    goldAccent,
    activeWordPosition,
    spokenWordRanges,
    noorColors.heroWordHighlightText,
    activeBg
  ) {
    if (activeWordPosition == null) {
      baseFormatted
    } else {
      val matchedRange = spokenWordRanges.firstOrNull { it.second.position == activeWordPosition }?.first
      if (matchedRange == null) {
        baseFormatted
      } else {
        IndoPakMushafDisplayFormatter.formatForCompose(
          rawText = verbatimText,
          fallbackVerseEndNumber = verseEndNumber,
          fallbackBadgeFontSize = (12f * pageScale).sp,
          fallbackBadgeColor = goldAccent,
          activeWordRangeHighlight = { matchedRange },
          activeWordHighlightStyle = SpanStyle(
            color = noorColors.heroWordHighlightText,
            background = activeBg
          )
        )
      }
    }
  }

  var textLayoutResult by remember(formatted.annotatedString) { mutableStateOf<TextLayoutResult?>(null) }

  Text(
    text = formatted.annotatedString,
    inlineContent = formatted.inlineContent,
    fontFamily = quranFontFamily,
    fontSize = mushafFontSize.sp,
    fontWeight = FontWeight.Normal,
    lineHeight = mushafLineHeight.sp,
    color = noorColors.fullAyahArabicText,
    textAlign = TextAlign.Center,
    style = quranTextStyle,
    onTextLayout = { textLayoutResult = it },
    modifier = Modifier
      .fillMaxWidth()
      .padding(horizontal = 2.dp, vertical = 2.dp)
      .pointerInput(spokenWordRanges, onWordClick) {
        detectTapGestures { offset ->
          val layout = textLayoutResult ?: return@detectTapGestures
          val charOffset = layout.getOffsetForPosition(offset)
          val tappedWord = spokenWordRanges.firstOrNull { charOffset in it.first }?.second
          if (tappedWord != null) {
            onWordClick(tappedWord)
          }
        }
      }
      .testTag("indopak_mushaf_text_$verseTag")
  )
}

/**
 * Individually tappable Arabic word inside `mushaf-area`.
 */
@Composable
private fun HeroAyahWordToken(
  word: WordTranslation,
  mushafScript: MushafScript,
  quranFontFamily: FontFamily,
  quranTextStyle: TextStyle,
  arabicFontSize: Float,
  lineHeight: Float,
  goldOutline: Color,
  activeBg: Color,
  isHighlighted: Boolean,
  onClick: () -> Unit
) {
  val noorColors = LocalNoorColors.current
  val textColor = if (isHighlighted) noorColors.heroWordHighlightText else noorColors.fullAyahArabicText

  Box(
    modifier = Modifier
      .then(
        if (isHighlighted) {
          Modifier
            .background(activeBg, HeroWordHighlightShape)
            .border(1.dp, goldOutline, HeroWordHighlightShape)
        } else {
          Modifier
        }
      )
      .clickable(onClick = onClick)
      .padding(horizontal = 3.5.dp, vertical = 1.dp)
      .testTag("hero_word_${word.position}")
  ) {
    Text(
      text = word.arabicFor(mushafScript),
      fontFamily = quranFontFamily,
      fontSize = arabicFontSize.sp,
      fontWeight = FontWeight.Normal,
      lineHeight = lineHeight.sp,
      color = textColor,
      style = quranTextStyle
    )
  }
}

/**
 * Slim 3.dp interactive audio progress bar beneath the Ayah card header during playback.
 * Reads [progressProvider] directly inside the `Canvas` draw phase so 50ms audio progress
 * updates redraw the seek bar without even recomposing this composable.
 */
@Composable
private fun SlimAyahAudioProgressBar(
  progressProvider: () -> Float,
  isActive: Boolean,
  isPlaying: Boolean,
  positionMs: Long,
  durationMs: Long,
  onSeek: (Float) -> Unit,
  modifier: Modifier = Modifier
) {
  val noorColors = LocalNoorColors.current
  val trackColor = remember(noorColors.isDark, noorColors.cardBorder) {
    if (noorColors.isDark) DarkSeekBarTrackColor else noorColors.cardBorder.copy(alpha = 0.78f)
  }
  val thumbColor = AudioSeekBarGold
  val elapsedTextColor = if (noorColors.isDark) noorColors.primaryGold else AudioSeekBarGold

  Column(modifier = modifier) {
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .height(14.dp)
        .pointerInput(onSeek) {
          detectTapGestures { offset ->
            if (size.width > 0) {
              onSeek((offset.x / size.width.toFloat()).coerceIn(0f, 1f))
            }
          }
        }
        .pointerInput(onSeek) {
          detectHorizontalDragGestures { change, _ ->
            change.consume()
            if (size.width > 0) {
              onSeek((change.position.x / size.width.toFloat()).coerceIn(0f, 1f))
            }
          }
        },
      contentAlignment = Alignment.Center
    ) {
      Canvas(
        modifier = Modifier
          .fillMaxWidth()
          .height(12.dp)
      ) {
        val clampedProgress = progressProvider().coerceIn(0f, 1f)
        val barHeight = 3.dp.toPx()
        val barTop = (size.height - barHeight) / 2f
        val cornerRadius = CornerRadius(barHeight / 2f, barHeight / 2f)

        drawRoundRect(
          color = trackColor,
          topLeft = Offset(0f, barTop),
          size = Size(size.width, barHeight),
          cornerRadius = cornerRadius
        )

        val fillWidth = (size.width * clampedProgress).coerceIn(0f, size.width)
        if (fillWidth > 0f) {
          drawRoundRect(
            brush = Brush.horizontalGradient(
              colors = SeekBarFillColors,
              startX = 0f,
              endX = fillWidth.coerceAtLeast(1f)
            ),
            topLeft = Offset(0f, barTop),
            size = Size(fillWidth, barHeight),
            cornerRadius = cornerRadius
          )
        }

        if (isActive) {
          val thumbRadius = if (isPlaying) 4.2.dp.toPx() else 3.5.dp.toPx()
          val cx = fillWidth.coerceIn(thumbRadius, (size.width - thumbRadius).coerceAtLeast(thumbRadius))
          drawCircle(
            color = thumbColor,
            radius = thumbRadius,
            center = Offset(cx, size.height / 2f)
          )
        }
      }
    }

    if (isActive && durationMs > 0L) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(top = 1.dp),
        horizontalArrangement = Arrangement.SpaceBetween
      ) {
        Text(
          text = QuranAudioUrls.formatDurationMs(positionMs),
          fontFamily = FontFamily.SansSerif,
          fontSize = 10.sp,
          color = elapsedTextColor
        )
        Text(
          text = QuranAudioUrls.formatDurationMs(durationMs),
          fontFamily = FontFamily.SansSerif,
          fontSize = 10.sp,
          color = noorColors.mutedText
        )
      }
    }
  }
}
