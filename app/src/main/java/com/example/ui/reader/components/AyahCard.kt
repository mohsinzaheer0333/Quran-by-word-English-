package com.example.ui.reader.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.QuranAudioUrls
import com.example.model.Ayah
import com.example.model.MushafScript
import com.example.model.WordTranslation
import com.example.ui.mushaf.toArabicIndic
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.LocalNoorColors
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.lineHeightMultiplier
import com.example.ui.theme.quranFontFamily
import com.example.ui.theme.quranFontWeight

private val AyahCardShape = RoundedCornerShape(22.dp)
private val RefPillShape = RoundedCornerShape(10.dp)
private val PlayPillShape = RoundedCornerShape(11.dp)
private val MushafBoxShape = RoundedCornerShape(15.dp)
private val HeroWordHighlightShape = RoundedCornerShape(8.dp)

/**
 * Exact Ayah Card (border-radius: 22.dp):
 * - Top bar: Ayah reference pill (e.g., "1:1") on left, "Play Ayah" pill + Bookmark on right
 *   (card border turns Gold when active/playing)
 * - 3.dp interactive progress bar track directly below the header bar
 * - Full Ayah Mushaf Box (border-radius: 15.dp, 32.sp default, 2.0 line-height, 2px word-spacing)
 *   with clickable words and gold Ayah end mark (﴿١﴾)
 * - Hint row: "Tap any word for audio" on left, active word status on right
 * - RTL Flex-Wrap Grid of 3D Tactile Word Boxes
 * - Clean English Translation Strip with 3.5.dp left gold border
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AyahCard(
  ayah: Ayah,
  isBookmarked: Boolean,
  onToggleBookmark: () -> Unit,
  arabicFontSize: Float = 32f,
  translationFontSize: Float = 15f,
  mushafScript: MushafScript = MushafScript.UTHMANI,
  showTransliteration: Boolean = false,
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
  val isCardHighlighted = isAyahActive || isAyahPlaying || isAyahBuffering || isWordAudioActive

  val cardBorderColor by animateColorAsState(
    targetValue = if (isCardHighlighted) noorColors.primaryGold else noorColors.cardBorder,
    animationSpec = tween(200),
    label = "ayah_card_border"
  )

  val activeWord = remember(ayah.words, activeWordPosition) {
    if (activeWordPosition != null) ayah.words.firstOrNull { it.position == activeWordPosition } else null
  }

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
    elevation = CardDefaults.cardElevation(defaultElevation = if (noorColors.isDark) 0.dp else 1.5.dp)
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(16.dp)
    ) {
      // Top Bar: Ayah reference pill (1:1) on left, "Play Ayah" pill button + Bookmark on right
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier
            .weight(1f)
            .padding(end = 8.dp)
        ) {
          // Ayah Reference Pill (e.g., "1:1")
          Box(
            modifier = Modifier
              .clip(RefPillShape)
              .background(
                if (isCardHighlighted) noorColors.primaryGold.copy(alpha = 0.18f)
                else noorColors.badgeBackground
              )
              .border(
                width = 1.dp,
                color = if (isCardHighlighted) noorColors.primaryGold else noorColors.badgeBorder,
                shape = RefPillShape
              )
              .padding(horizontal = 10.dp, vertical = 5.dp)
              .testTag("ayah_ref_pill_${ayah.surahNumber}_${ayah.ayahNumber}")
          ) {
            Text(
              text = ayah.verseKey,
              fontFamily = OutfitFontFamily,
              style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
              color = if (isCardHighlighted) noorColors.primaryGold else noorColors.badgeText,
              maxLines = 1
            )
          }

          Spacer(modifier = Modifier.width(8.dp))

          Text(
            text = ayah.surahNameEnglish,
            fontFamily = OutfitFontFamily,
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
            color = noorColors.mutedText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
        }

        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
          // "Play Ayah" / "Stop" Pill Button
          val isPlayButtonActive = isAyahActive || isAyahPlaying || isAyahBuffering
          val playBgColor by animateColorAsState(
            targetValue = if (isPlayButtonActive) {
              noorColors.primaryGold
            } else {
              noorColors.emeraldAccent
            },
            animationSpec = tween(180),
            label = "play_ayah_bg"
          )
          val playContentColor = if (isPlayButtonActive) {
            if (noorColors.isDark) Color(0xFF0B1117) else Color.White
          } else {
            if (noorColors.isDark) Color(0xFF07130F) else Color.White
          }

          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier
              .height(34.dp)
              .clip(PlayPillShape)
              .background(playBgColor)
              .clickable(onClick = onTogglePlayAyah)
              .padding(horizontal = 12.dp)
              .testTag("play_ayah_button_${ayah.surahNumber}_${ayah.ayahNumber}")
          ) {
            if (isAyahBuffering) {
              CircularProgressIndicator(
                strokeWidth = 1.8.dp,
                color = playContentColor,
                modifier = Modifier.size(14.dp)
              )
            } else {
              Icon(
                imageVector = if (isPlayButtonActive) Icons.Default.Stop else Icons.Default.PlayArrow,
                contentDescription = if (isPlayButtonActive) "Stop Ayah" else "Play Ayah",
                tint = playContentColor,
                modifier = Modifier.size(16.dp)
              )
            }
            Spacer(modifier = Modifier.width(4.dp))
            Text(
              text = when {
                isAyahBuffering -> "Loading"
                isPlayButtonActive -> "Stop"
                else -> "Play Ayah"
              },
              fontFamily = OutfitFontFamily,
              style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
              color = playContentColor,
              fontSize = 12.sp,
              maxLines = 1
            )
          }

          IconButton(
            onClick = onToggleBookmark,
            modifier = Modifier
              .testTag("bookmark_button_${ayah.ayahNumber}")
              .size(34.dp)
          ) {
            Icon(
              imageVector = if (isBookmarked) Icons.Default.Bookmark else Icons.Outlined.BookmarkBorder,
              contentDescription = if (isBookmarked) "Remove Bookmark" else "Bookmark Ayah",
              tint = if (isBookmarked) noorColors.primaryGold else noorColors.mutedText,
              modifier = Modifier.size(20.dp)
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(8.dp))

      // 3px (3.dp) Progress Bar Track directly below the header bar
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

      Spacer(modifier = Modifier.height(10.dp))

      // Full Ayah Mushaf Box (border-radius: 15.dp, 32.sp default, line-height: 2.0, word-spacing: 2px)
      CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .clip(MushafBoxShape)
            .background(noorColors.fullAyahBoxBackground)
            .border(1.dp, noorColors.cardBorder.copy(alpha = 0.75f), MushafBoxShape)
            .padding(horizontal = 14.dp, vertical = 14.dp)
        ) {
          if (ayah.words.isNotEmpty()) {
            val heroWordSpacing = if (mushafScript == MushafScript.UTHMANI) 5.dp else 4.dp
            FlowRow(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(heroWordSpacing, Alignment.Start),
              verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
              ayah.words.forEach { word ->
                val isHeroWordActive = activeWordPosition == word.position
                HeroAyahWordToken(
                  word = word,
                  mushafScript = mushafScript,
                  arabicFontSize = arabicFontSize,
                  isHighlighted = isHeroWordActive,
                  onClick = { onWordClick(word) }
                )
              }

              // Gold Ayah End Mark (e.g., ﴿١﴾)
              Box(
                modifier = Modifier
                  .align(Alignment.CenterVertically)
                  .padding(horizontal = 3.dp)
                  .testTag("ayah_end_mark_${ayah.ayahNumber}")
              ) {
                Text(
                  text = "﴿${toArabicIndic(ayah.ayahNumber)}﴾",
                  fontFamily = AmiriFontFamily,
                  fontSize = (arabicFontSize * 0.72f).coerceIn(18f, 28f).sp,
                  fontWeight = FontWeight.Bold,
                  color = noorColors.primaryGold,
                  lineHeight = (arabicFontSize * mushafScript.lineHeightMultiplier()).sp
                )
              }
            }
          } else {
            Text(
              text = "${ayah.arabicTextFor(mushafScript)} ﴿${toArabicIndic(ayah.ayahNumber)}﴾",
              fontFamily = mushafScript.quranFontFamily(),
              fontSize = arabicFontSize.sp,
              fontWeight = mushafScript.quranFontWeight(),
              lineHeight = (arabicFontSize * mushafScript.lineHeightMultiplier()).sp,
              color = noorColors.fullAyahArabicText,
              textAlign = TextAlign.Right,
              modifier = Modifier.fillMaxWidth()
            )
          }
        }
      }

      // Hint Row + RTL Flex-Wrap Grid of 3D Tactile Word Boxes
      if (ayah.words.isNotEmpty()) {
        Spacer(modifier = Modifier.height(10.dp))

        // Hint Row: "Tap any word for audio" on left, active word status on right
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 2.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = "Tap any word for audio",
            fontFamily = OutfitFontFamily,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
            color = noorColors.mutedText,
            fontSize = 11.sp
          )

          Text(
            text = when {
              activeWord != null && isSpeakingMeaning -> "Meaning: ${activeWord.english}"
              activeWord != null -> "Playing: ${activeWord.arabicFor(mushafScript)} • ${activeWord.english}"
              else -> "${ayah.words.size} words"
            },
            fontFamily = OutfitFontFamily,
            style = MaterialTheme.typography.labelSmall.copy(
              fontWeight = if (activeWord != null) FontWeight.SemiBold else FontWeight.Medium
            ),
            color = if (activeWord != null) noorColors.primaryGold else noorColors.mutedText,
            fontSize = 11.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.End,
            modifier = Modifier
              .weight(1f, fill = false)
              .padding(start = 10.dp)
              .testTag("ayah_word_status_${ayah.surahNumber}_${ayah.ayahNumber}")
          )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // 3D Tactile Word Boxes (23.sp Arabic default, 11.sp transliteration & Merriweather meaning)
        val wordArabicSize = (23f + (arabicFontSize - 32f) * 0.45f).coerceIn(19f, 30f)
        WordByWordSection(
          words = ayah.words,
          arabicFontSize = wordArabicSize,
          translationFontSize = 11f,
          mushafScript = mushafScript,
          showTransliteration = showTransliteration,
          activeWordPosition = activeWordPosition,
          isPlayingAudio = isWordAudioActive,
          isSpeakingMeaning = isSpeakingMeaning,
          onWordClick = onWordClick
        )
      }

      Spacer(modifier = Modifier.height(14.dp))

      // Clean English Translation Strip with 3.5.dp left gold border
      TranslationSection(
        translation = ayah.englishTranslation,
        fontSize = translationFontSize
      )
    }
  }
}

/**
 * Individually tappable Arabic word inside the Full Ayah Mushaf Box.
 * Smoothly lights up with a warm gold highlight during single-word or Full Ayah recitation.
 */
@Composable
private fun HeroAyahWordToken(
  word: WordTranslation,
  mushafScript: MushafScript,
  arabicFontSize: Float,
  isHighlighted: Boolean,
  onClick: () -> Unit
) {
  val noorColors = LocalNoorColors.current

  val highlightBg by animateColorAsState(
    targetValue = if (isHighlighted) {
      noorColors.heroWordHighlightBg
    } else {
      Color.Transparent
    },
    animationSpec = tween(120),
    label = "hero_word_bg"
  )
  val underlineColor by animateColorAsState(
    targetValue = if (isHighlighted) {
      noorColors.heroWordHighlightUnderline
    } else {
      Color.Transparent
    },
    animationSpec = tween(120),
    label = "hero_word_underline"
  )
  val textColor by animateColorAsState(
    targetValue = if (isHighlighted) {
      noorColors.heroWordHighlightText
    } else {
      noorColors.fullAyahArabicText
    },
    animationSpec = tween(120),
    label = "hero_word_text"
  )

  Box(
    modifier = Modifier
      .clip(HeroWordHighlightShape)
      .background(highlightBg)
      .drawBehind {
        if (underlineColor.alpha > 0.01f) {
          val strokeHeight = 2.5.dp.toPx()
          drawRoundRect(
            color = underlineColor,
            topLeft = Offset(2.dp.toPx(), size.height - strokeHeight),
            size = Size((size.width - 4.dp.toPx()).coerceAtLeast(0f), strokeHeight),
            cornerRadius = CornerRadius(strokeHeight / 2f, strokeHeight / 2f)
          )
        }
      }
      .clickable(onClick = onClick)
      .padding(horizontal = 5.dp, vertical = 2.dp)
      .testTag("hero_word_${word.position}")
  ) {
    Text(
      text = word.arabicFor(mushafScript),
      fontFamily = mushafScript.quranFontFamily(),
      fontSize = arabicFontSize.sp,
      fontWeight = mushafScript.quranFontWeight(),
      lineHeight = (arabicFontSize * mushafScript.lineHeightMultiplier()).sp,
      color = textColor
    )
  }
}

/**
 * Slim 3.dp interactive audio progress bar directly beneath the Ayah card header.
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

        // 3.dp background track
        drawRoundRect(
          color = trackColor,
          topLeft = Offset(0f, barTop),
          size = Size(size.width, barHeight),
          cornerRadius = cornerRadius
        )

        // Active emerald-to-gold progress fill
        val fillWidth = (size.width * clampedProgress).coerceIn(0f, size.width)
        if (fillWidth > 0f) {
          drawRoundRect(
            brush = Brush.horizontalGradient(listOf(fillStart, fillEnd)),
            topLeft = Offset(0f, barTop),
            size = Size(fillWidth, barHeight),
            cornerRadius = cornerRadius
          )
        }

        // Subtle thumb dot while active
        if (isActive) {
          val thumbRadius = if (isPlaying) 4.5.dp.toPx() else 3.8.dp.toPx()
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
          style = MaterialTheme.typography.labelSmall,
          fontSize = 10.sp,
          color = noorColors.primaryGold
        )
        Text(
          text = QuranAudioUrls.formatDurationMs(durationMs),
          style = MaterialTheme.typography.labelSmall,
          fontSize = 10.sp,
          color = noorColors.mutedText
        )
      }
    }
  }
}
