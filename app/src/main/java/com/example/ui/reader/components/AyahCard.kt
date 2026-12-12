package com.example.ui.reader.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.AyahPlaybackLoopMode
import com.example.audio.QuranAudioUrls
import com.example.model.Ayah
import com.example.model.MushafScript
import com.example.model.WordTranslation
import com.example.ui.theme.LocalNoorColors
import com.example.ui.theme.quranFontFamily
import com.example.ui.theme.quranFontWeight
import java.util.Locale

private val AyahCardShape = RoundedCornerShape(10.dp)
private val HeaderControlShape = RoundedCornerShape(4.dp)
private val MushafBoxShape = RoundedCornerShape(8.dp)
private val HeroWordHighlightShape = RoundedCornerShape(6.dp)

/**
 * Refined Ayah Card (`10.dp` corner radius, `1.dp` border, `11.dp–13.dp` padding):
 * - Header: Left `3:1` ref pill (`23.dp`, `4.dp` radius) + `Read Tafseer` / `Hide Tafseer` button;
 *   Right compact `▶ Play` / `↻ Repeat` / `⏭ Auto` / gold `■ Stop` button (`23.dp`, `4.dp` radius) + Bookmark.
 * - Full Mushaf Box: Subtle tinted container (`8.dp` radius, centered RTL, `27.sp * pageScale`,
 *   line-height `2.05`) followed by gold Ayah end number `(1)` with real-time word highlighting.
 * - Word-by-Word Grid: Wrapping RTL grid (`6.dp` gap) of clean `7.dp` radius word cards
 *   (`20.sp * pageScale` Arabic, `11.sp * pageScale` English) synced with audio playback.
 * - Translation Section (`1.dp` top divider, `10.5.sp` gold translator name, Merriweather / Noto Naskh Arabic).
 * - Expandable Per-Ayah Tafseer Drawer (smoothly expands a dashed-border section with title, author & `Close ✕`).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AyahCard(
  ayah: Ayah,
  isBookmarked: Boolean,
  onToggleBookmark: () -> Unit,
  arabicFontSize: Float = 27f,
  translationFontSize: Float = 13.5f,
  pageScale: Float = 1.0f,
  mushafScript: MushafScript = MushafScript.UTHMANI,
  showTransliteration: Boolean = false,
  translationOverride: String? = null,
  translationLabel: String = "Saheeh International",
  isTranslationRtl: Boolean = false,
  isTafseerExpanded: Boolean = false,
  tafseerLabel: String = "Tafsir Ibn Kathir",
  tafseerAuthor: String = "Hafiz Ibn Kathir",
  tafseerText: String? = null,
  isTafseerRtl: Boolean = false,
  isLoadingTafseer: Boolean = false,
  onToggleTafseer: () -> Unit = {},
  onCloseTafseer: () -> Unit = {},
  audioLoopMode: AyahPlaybackLoopMode = AyahPlaybackLoopMode.ONCE,
  isAyahActive: Boolean = false,
  isAyahPlaying: Boolean = false,
  isAyahBuffering: Boolean = false,
  audioProgress: Float = 0f,
  audioPositionMs: Long = 0L,
  audioDurationMs: Long = 0L,
  activeWordPosition: Int? = null,
  isWordAudioActive: Boolean = false,
  isSpeakingMeaning: Boolean = false,
  onTogglePlayAyah: () -> Unit = {},
  onSeekAyah: (Float) -> Unit = {},
  onWordClick: (WordTranslation) -> Unit = {},
  modifier: Modifier = Modifier
) {
  val noorColors = LocalNoorColors.current
  val accentColor = if (noorColors.isDark) noorColors.primaryGold else noorColors.emeraldAccent
  val effectiveScale = pageScale.coerceIn(0.80f, 1.35f)
  val mushafFontSize = 27f * effectiveScale
  val mushafLineHeight = mushafFontSize * 2.05f
  val wordArabicFontSize = 20f * effectiveScale
  val wordEnglishFontSize = 11f * effectiveScale

  val isCardHighlighted = isAyahActive || isAyahPlaying || isAyahBuffering || isWordAudioActive
  val verseRefText = String.format(Locale.US, "%d:%d", ayah.surahNumber, ayah.ayahNumber)
  val verseEndNumber = String.format(Locale.US, "(%d)", ayah.ayahNumber)

  val cardBorderColor by animateColorAsState(
    targetValue = if (isCardHighlighted) noorColors.primaryGold else noorColors.cardBorder,
    animationSpec = tween(200),
    label = "ayah_card_border"
  )

  Card(
    modifier = modifier
      .fillMaxWidth()
      .graphicsLayer()
      .testTag("ayah_card_${ayah.surahNumber}_${ayah.ayahNumber}")
      .border(
        width = if (isCardHighlighted) 1.5.dp else 1.dp,
        color = cardBorderColor,
        shape = AyahCardShape
      ),
    shape = AyahCardShape,
    colors = CardDefaults.cardColors(
      containerColor = MaterialTheme.colorScheme.surface
    ),
    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 13.dp, vertical = 11.dp)
    ) {
      // 1. Ayah Card Header (`23.dp` height, `4.dp` radius controls)
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        // Left side: Ayah ref pill (`3:1`) + `Read Tafseer` / `Hide Tafseer` button
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          modifier = Modifier
            .weight(1f, fill = false)
            .padding(end = 6.dp)
        ) {
          // Ayah Reference Pill (`23.dp` height, `4.dp` radius)
          Box(
            modifier = Modifier
              .height(23.dp)
              .clip(HeaderControlShape)
              .background(
                if (isCardHighlighted) noorColors.primaryGold.copy(alpha = 0.16f)
                else noorColors.badgeBackground
              )
              .border(
                width = 1.dp,
                color = if (isCardHighlighted) noorColors.primaryGold else noorColors.badgeBorder,
                shape = HeaderControlShape
              )
              .padding(horizontal = 7.dp)
              .testTag("ayah_ref_pill_${ayah.surahNumber}_${ayah.ayahNumber}"),
            contentAlignment = Alignment.Center
          ) {
            Text(
              text = verseRefText,
              fontFamily = FontFamily.SansSerif,
              fontSize = 11.sp,
              fontWeight = FontWeight.Bold,
              color = if (isCardHighlighted) noorColors.primaryGold else noorColors.badgeText,
              maxLines = 1
            )
          }

          // `Read Tafseer` / `Hide Tafseer` button (`23.dp` height, `4.dp` radius, book icon)
          val tafseerBtnBg by animateColorAsState(
            targetValue = if (isTafseerExpanded) {
              accentColor.copy(alpha = if (noorColors.isDark) 0.18f else 0.12f)
            } else {
              noorColors.homeSubtleSurface
            },
            animationSpec = tween(160),
            label = "tafseer_btn_bg"
          )
          val tafseerBtnBorder by animateColorAsState(
            targetValue = if (isTafseerExpanded) accentColor else noorColors.cardBorder,
            animationSpec = tween(160),
            label = "tafseer_btn_border"
          )
          val tafseerContentColor = if (isTafseerExpanded) accentColor else noorColors.mutedText

          Row(
            modifier = Modifier
              .height(23.dp)
              .clip(HeaderControlShape)
              .background(tafseerBtnBg)
              .border(1.dp, tafseerBtnBorder, HeaderControlShape)
              .clickable(onClick = onToggleTafseer)
              .padding(horizontal = 7.dp)
              .testTag("read_tafseer_button_${ayah.surahNumber}_${ayah.ayahNumber}"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.MenuBook,
              contentDescription = null,
              tint = tafseerContentColor,
              modifier = Modifier.size(12.dp)
            )
            Text(
              text = if (isTafseerExpanded) "Hide Tafseer" else "Read Tafseer",
              fontFamily = FontFamily.SansSerif,
              fontSize = 10.5.sp,
              fontWeight = if (isTafseerExpanded) FontWeight.SemiBold else FontWeight.Medium,
              color = tafseerContentColor,
              maxLines = 1
            )
          }
        }

        // Right side: Mode-adaptive compact `▶ Play` / `↻ Repeat` / `⏭ Auto` / gold `■ Stop` button + Bookmark
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
          val isPlayButtonActive = isAyahActive || isAyahPlaying || isAyahBuffering
          val playBgColor by animateColorAsState(
            targetValue = if (isPlayButtonActive) {
              noorColors.primaryGold
            } else {
              noorColors.emeraldAccent
            },
            animationSpec = tween(160),
            label = "play_ayah_bg"
          )
          val playContentColor = if (isPlayButtonActive) {
            if (noorColors.isDark) MaterialTheme.colorScheme.background else Color.White
          } else {
            if (noorColors.isDark) MaterialTheme.colorScheme.background else Color.White
          }

          val idleIcon = when (audioLoopMode) {
            AyahPlaybackLoopMode.ONCE -> Icons.Default.PlayArrow
            AyahPlaybackLoopMode.REPEAT_ONE -> Icons.Default.Repeat
            AyahPlaybackLoopMode.AUTO_NEXT -> Icons.Default.SkipNext
          }
          val idleLabel = when (audioLoopMode) {
            AyahPlaybackLoopMode.ONCE -> "Play"
            AyahPlaybackLoopMode.REPEAT_ONE -> "Repeat"
            AyahPlaybackLoopMode.AUTO_NEXT -> "Auto"
          }

          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier
              .height(23.dp)
              .clip(HeaderControlShape)
              .background(playBgColor)
              .clickable(onClick = onTogglePlayAyah)
              .padding(horizontal = 8.dp)
              .testTag("play_ayah_button_${ayah.surahNumber}_${ayah.ayahNumber}")
          ) {
            if (isAyahBuffering) {
              CircularProgressIndicator(
                strokeWidth = 1.6.dp,
                color = playContentColor,
                modifier = Modifier.size(11.dp)
              )
            } else {
              Icon(
                imageVector = if (isPlayButtonActive) Icons.Default.Stop else idleIcon,
                contentDescription = if (isPlayButtonActive) "Stop Ayah" else "$idleLabel Ayah",
                tint = playContentColor,
                modifier = Modifier.size(13.dp)
              )
            }
            Spacer(modifier = Modifier.width(3.dp))
            Text(
              text = when {
                isAyahBuffering -> "Loading"
                isPlayButtonActive -> "Stop"
                else -> idleLabel
              },
              fontFamily = FontFamily.SansSerif,
              fontSize = 11.sp,
              fontWeight = FontWeight.Bold,
              color = playContentColor,
              maxLines = 1
            )
          }

          // Compact Bookmark Icon (`23.dp`, `4.dp` radius)
          Box(
            modifier = Modifier
              .size(23.dp)
              .clip(HeaderControlShape)
              .background(if (isBookmarked) noorColors.badgeBackground else noorColors.homeSubtleSurface)
              .border(
                width = 1.dp,
                color = if (isBookmarked) noorColors.primaryGold.copy(alpha = 0.65f) else noorColors.cardBorder,
                shape = HeaderControlShape
              )
              .clickable(onClick = onToggleBookmark)
              .testTag("bookmark_button_${ayah.ayahNumber}"),
            contentAlignment = Alignment.Center
          ) {
            Icon(
              imageVector = if (isBookmarked) Icons.Default.Bookmark else Icons.Outlined.BookmarkBorder,
              contentDescription = if (isBookmarked) "Remove Bookmark" else "Bookmark Ayah",
              tint = if (isBookmarked) noorColors.primaryGold else noorColors.mutedText,
              modifier = Modifier.size(13.dp)
            )
          }
        }
      }

      // Slim interactive seek bar shown cleanly while this Ayah is active/playing
      AnimatedVisibility(
        visible = isAyahActive || isAyahPlaying || isAyahBuffering,
        enter = expandVertically(tween(180)) + fadeIn(tween(140)),
        exit = shrinkVertically(tween(160)) + fadeOut(tween(120))
      ) {
        Column {
          Spacer(modifier = Modifier.height(6.dp))
          SlimAyahAudioProgressBar(
            progress = if (isAyahActive) audioProgress else 0f,
            isActive = isAyahActive,
            isPlaying = isAyahPlaying,
            positionMs = if (isAyahActive) audioPositionMs else 0L,
            durationMs = if (isAyahActive) audioDurationMs else 0L,
            onSeek = onSeekAyah,
            modifier = Modifier
              .fillMaxWidth()
              .testTag("ayah_audio_progress_${ayah.surahNumber}_${ayah.ayahNumber}")
          )
        }
      }

      Spacer(modifier = Modifier.height(9.dp))

      // 2. Full Mushaf Area (`8.dp` radius, centered RTL, `27.sp * pageScale`, line-height `2.05`, gold `(1)`)
      CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .clip(MushafBoxShape)
            .background(noorColors.fullAyahBoxBackground)
            .border(1.dp, noorColors.cardBorder.copy(alpha = 0.7f), MushafBoxShape)
            .padding(horizontal = 12.dp, vertical = 10.dp),
          contentAlignment = Alignment.Center
        ) {
          if (ayah.words.isNotEmpty()) {
            val heroWordSpacing = if (mushafScript == MushafScript.UTHMANI) 5.dp else 4.dp
            FlowRow(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(heroWordSpacing, Alignment.CenterHorizontally),
              verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
              ayah.words.forEach { word ->
                val isHeroWordActive = activeWordPosition == word.position
                HeroAyahWordToken(
                  word = word,
                  mushafScript = mushafScript,
                  arabicFontSize = mushafFontSize,
                  lineHeight = mushafLineHeight,
                  isHighlighted = isHeroWordActive,
                  onClick = { onWordClick(word) }
                )
              }

              // Gold Ayah end number `(1)`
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
                    fontSize = (mushafFontSize * 0.56f).coerceIn(13f, 24f).sp,
                    fontWeight = FontWeight.Bold,
                    color = noorColors.primaryGold,
                    lineHeight = mushafLineHeight.sp
                  )
                }
              }
            }
          } else {
            Text(
              text = "${ayah.arabicTextFor(mushafScript)} $verseEndNumber",
              fontFamily = mushafScript.quranFontFamily(),
              fontSize = mushafFontSize.sp,
              fontWeight = mushafScript.quranFontWeight(),
              lineHeight = mushafLineHeight.sp,
              color = noorColors.fullAyahArabicText,
              textAlign = TextAlign.Center,
              modifier = Modifier.fillMaxWidth()
            )
          }
        }
      }

      // 3. Word-by-Word Grid (`6.dp` gap, `7.dp` radius cards, `20.sp * pageScale` Arabic, `11.sp * pageScale` English)
      if (ayah.words.isNotEmpty()) {
        Spacer(modifier = Modifier.height(9.dp))

        WordByWordSection(
          words = ayah.words,
          arabicFontSize = wordArabicFontSize,
          translationFontSize = wordEnglishFontSize,
          mushafScript = mushafScript,
          showTransliteration = showTransliteration,
          activeWordPosition = activeWordPosition,
          isPlayingAudio = isWordAudioActive,
          isSpeakingMeaning = isSpeakingMeaning,
          onWordClick = onWordClick
        )
      }

      Spacer(modifier = Modifier.height(10.dp))

      // 4. Full Translation Section (`1.dp` top divider, `10.5.sp` gold translator name, Merriweather / Noto Naskh Arabic)
      TranslationSection(
        translation = translationOverride?.takeIf { it.isNotBlank() } ?: ayah.englishTranslation,
        pageScale = effectiveScale,
        label = translationLabel,
        isRtl = isTranslationRtl && !translationOverride.isNullOrBlank()
      )

      // 5. Expandable Per-Ayah Tafseer Drawer (dashed-border section at bottom of card)
      TafseerSection(
        visible = isTafseerExpanded,
        bookName = tafseerLabel,
        bookAuthor = tafseerAuthor,
        tafseerText = tafseerText,
        isLoading = isLoadingTafseer,
        pageScale = effectiveScale,
        isRtl = isTafseerRtl,
        onClose = onCloseTafseer,
        verseTag = "${ayah.surahNumber}_${ayah.ayahNumber}"
      )
    }
  }
}

/**
 * Individually tappable Arabic word inside the Full Ayah Mushaf Box.
 * Highlights in real-time using theme-adaptive dual highlighter tokens during playback.
 */
@Composable
private fun HeroAyahWordToken(
  word: WordTranslation,
  mushafScript: MushafScript,
  arabicFontSize: Float,
  lineHeight: Float,
  isHighlighted: Boolean,
  onClick: () -> Unit
) {
  val noorColors = LocalNoorColors.current

  val highlightBg by animateColorAsState(
    targetValue = if (isHighlighted) noorColors.heroWordHighlightBg else Color.Transparent,
    animationSpec = tween(120),
    label = "hero_word_bg"
  )
  val underlineColor by animateColorAsState(
    targetValue = if (isHighlighted) noorColors.heroWordHighlightUnderline else Color.Transparent,
    animationSpec = tween(120),
    label = "hero_word_underline"
  )
  val textColor by animateColorAsState(
    targetValue = if (isHighlighted) noorColors.heroWordHighlightText else noorColors.fullAyahArabicText,
    animationSpec = tween(120),
    label = "hero_word_text"
  )

  Box(
    modifier = Modifier
      .clip(HeroWordHighlightShape)
      .background(highlightBg)
      .drawBehind {
        if (underlineColor.alpha > 0.01f) {
          val strokeHeight = 2.2.dp.toPx()
          drawRoundRect(
            color = underlineColor,
            topLeft = Offset(2.dp.toPx(), size.height - strokeHeight),
            size = Size((size.width - 4.dp.toPx()).coerceAtLeast(0f), strokeHeight),
            cornerRadius = CornerRadius(strokeHeight / 2f, strokeHeight / 2f)
          )
        }
      }
      .clickable(onClick = onClick)
      .padding(horizontal = 4.dp, vertical = 1.dp)
      .testTag("hero_word_${word.position}")
  ) {
    Text(
      text = word.arabicFor(mushafScript),
      fontFamily = mushafScript.quranFontFamily(),
      fontSize = arabicFontSize.sp,
      fontWeight = mushafScript.quranFontWeight(),
      lineHeight = lineHeight.sp,
      color = textColor
    )
  }
}

/**
 * Slim 3.dp interactive audio progress bar beneath the Ayah card header during playback.
 */
@Composable
private fun SlimAyahAudioProgressBar(
  progress: Float,
  isActive: Boolean,
  isPlaying: Boolean,
  positionMs: Long,
  durationMs: Long,
  onSeek: (Float) -> Unit,
  modifier: Modifier = Modifier
) {
  val noorColors = LocalNoorColors.current
  val clampedProgress = progress.coerceIn(0f, 1f)

  val trackColor = noorColors.cardBorder.copy(alpha = if (noorColors.isDark) 0.9f else 0.75f)
  val fillStart = noorColors.emeraldAccent
  val fillEnd = noorColors.primaryGold

  Column(modifier = modifier) {
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .height(14.dp)
        .pointerInput(Unit) {
          detectTapGestures { offset ->
            if (size.width > 0) {
              onSeek((offset.x / size.width.toFloat()).coerceIn(0f, 1f))
            }
          }
        }
        .pointerInput(Unit) {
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
            brush = Brush.horizontalGradient(listOf(fillStart, fillEnd)),
            topLeft = Offset(0f, barTop),
            size = Size(fillWidth, barHeight),
            cornerRadius = cornerRadius
          )
        }

        if (isActive) {
          val thumbRadius = if (isPlaying) 4.2.dp.toPx() else 3.5.dp.toPx()
          val cx = fillWidth.coerceIn(thumbRadius, (size.width - thumbRadius).coerceAtLeast(thumbRadius))
          drawCircle(
            color = fillEnd,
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
          color = noorColors.primaryGold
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
