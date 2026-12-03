package com.example.ui.reader.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.MushafScript
import com.example.model.WordTranslation
import com.example.ui.theme.LocalNoorColors
import com.example.ui.theme.MerriweatherFontFamily
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.quranFontFamily
import com.example.ui.theme.quranFontWeight
import com.example.ui.theme.wordCardLineHeightMultiplier

private val WordCardShape = RoundedCornerShape(12.dp)
private val DashedLineEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f)

/**
 * RTL Flex-Wrap Grid of 3D Tactile Word Boxes:
 * - border-radius: 12.dp, bottom key edge lip: 3.5.dp
 * - min-width: 74.dp, max-width: 142.dp
 * - Top-right corner small speaker icon (animated while playing)
 * - Arabic word (23.sp default) separated by dashed divider line
 * - Optional transliteration (11.sp, default OFF) + Merriweather English meaning (11.sp)
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WordByWordSection(
  words: List<WordTranslation>,
  arabicFontSize: Float = 23f,
  translationFontSize: Float = 11f,
  mushafScript: MushafScript = MushafScript.UTHMANI,
  showTransliteration: Boolean = false,
  activeWordPosition: Int? = null,
  isPlayingAudio: Boolean = false,
  isSpeakingMeaning: Boolean = false,
  onWordClick: (WordTranslation) -> Unit = {},
  modifier: Modifier = Modifier
) {
  // Word boxes wrapping naturally in RTL reading order
  CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
    FlowRow(
      modifier = modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      words.forEach { word ->
        key(word.position) {
          val isHighlighted = activeWordPosition == word.position
          val isCardPlaying = isHighlighted && isPlayingAudio
          val isCardSpeakingMeaning = isHighlighted && isSpeakingMeaning
          WordCard(
            word = word,
            arabicFontSize = arabicFontSize,
            translationFontSize = translationFontSize,
            mushafScript = mushafScript,
            showTransliteration = showTransliteration,
            isSelected = isHighlighted,
            isPlaying = isCardPlaying,
            isSpeakingMeaning = isCardSpeakingMeaning,
            onClick = { onWordClick(word) }
          )
        }
      }
    }
  }
}

/**
 * Tactile 3D keycap-style Word Card:
 * - 12.dp rounded corners with solid 3.5.dp bottom key edge border
 * - Width constrained between 74.dp and 142.dp
 * - Smooth spring press-down animation on tap
 * - Small subtle speaker icon anchored in the visual top-right corner (animated while playing)
 * - Horizontal dashed divider between Arabic word (23.sp) and transliteration/English meaning (11.sp)
 */
@Composable
fun WordCard(
  word: WordTranslation,
  arabicFontSize: Float = 23f,
  translationFontSize: Float = 11f,
  mushafScript: MushafScript = MushafScript.UTHMANI,
  showTransliteration: Boolean = false,
  isSelected: Boolean = false,
  isPlaying: Boolean = false,
  isSpeakingMeaning: Boolean = false,
  onClick: () -> Unit = {},
  modifier: Modifier = Modifier
) {
  val noorColors = LocalNoorColors.current
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  val isActive = isSelected || isPlaying

  val keyDepth = 3.5.dp
  val pressOffset by animateDpAsState(
    targetValue = when {
      isPressed -> 2.8.dp
      isPlaying -> 2.dp
      else -> 0.dp
    },
    animationSpec = spring(
      dampingRatio = Spring.DampingRatioNoBouncy,
      stiffness = Spring.StiffnessHigh
    ),
    label = "word_card_press_offset"
  )

  val keyEdgeColor by animateColorAsState(
    targetValue = if (isActive) noorColors.activeWordCardKeyEdge else noorColors.wordCardKeyEdge,
    animationSpec = tween(180),
    label = "word_card_edge_color"
  )
  val cardBgColor by animateColorAsState(
    targetValue = when {
      isActive -> noorColors.activeWordCardBackground
      isPressed -> noorColors.innerBoxHover
      else -> noorColors.wordCardBackground
    },
    animationSpec = tween(160),
    label = "word_card_bg_color"
  )
  val borderColor by animateColorAsState(
    targetValue = if (isActive) noorColors.activeWordCardBorder else noorColors.cardBorder,
    animationSpec = tween(180),
    label = "word_card_border_color"
  )
  val dividerColor = if (isActive) {
    noorColors.primaryGold.copy(alpha = 0.6f)
  } else {
    noorColors.cardBorder.copy(alpha = 0.9f)
  }
  val speakerTint = if (isActive) {
    noorColors.primaryGold
  } else {
    noorColors.mutedText.copy(alpha = 0.72f)
  }

  val formattedTransliteration = remember(word.transliteration) {
    formatTransliteration(word.transliteration)
  }

  // Force LTR inside individual card so the corner speaker icon is always visually top-right
  CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
    Box(
      modifier = modifier
        .width(IntrinsicSize.Max)
        .widthIn(min = 74.dp, max = 142.dp)
        .graphicsLayer()
        .testTag("word_card_${word.position}")
    ) {
      // Bottom 3.5.dp solid tactile keycap lip / edge
      Box(
        modifier = Modifier
          .matchParentSize()
          .padding(top = keyDepth)
          .clip(WordCardShape)
          .background(keyEdgeColor)
          .border(
            width = 1.dp,
            color = borderColor.copy(alpha = if (isActive) 0.9f else 0.75f),
            shape = WordCardShape
          )
      )

      // Top tactile key face with spring press-down offset
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .padding(bottom = keyDepth)
          .offset(y = pressOffset)
          .clip(WordCardShape)
          .background(cardBgColor)
          .border(
            width = if (isPlaying) 1.5.dp else 1.dp,
            color = borderColor,
            shape = WordCardShape
          )
          .clickable(
            interactionSource = interactionSource,
            indication = ripple(bounded = true),
            onClick = onClick
          )
      ) {
        // Small subtle speaker icon anchored in the top-right corner
        AnimatedCornerSpeakerIcon(
          isPlaying = isPlaying,
          tint = speakerTint,
          modifier = Modifier
            .align(Alignment.TopEnd)
            .padding(top = 5.dp, end = 6.dp)
            .testTag("word_speaker_icon_${word.position}")
        )

        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(start = 10.dp, end = 12.dp, top = 12.dp, bottom = 8.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.Center
        ) {
          // Arabic Word on top in active Mushaf script (23.sp default)
          Text(
            text = word.arabicFor(mushafScript),
            fontFamily = mushafScript.quranFontFamily(),
            fontSize = arabicFontSize.sp,
            fontWeight = mushafScript.quranFontWeight(),
            color = if (isActive) {
              noorColors.wordArabicActiveText
            } else {
              noorColors.wordArabicText
            },
            textAlign = TextAlign.Center,
            lineHeight = (arabicFontSize * mushafScript.wordCardLineHeightMultiplier()).sp
          )

          Spacer(modifier = Modifier.height(5.dp))

          // Subtle horizontal dashed divider separating Arabic word and English meaning
          Canvas(
            modifier = Modifier
              .fillMaxWidth()
              .height(1.dp)
          ) {
            drawLine(
              color = dividerColor,
              start = Offset(0f, size.height / 2f),
              end = Offset(size.width, size.height / 2f),
              strokeWidth = 1.dp.toPx(),
              pathEffect = DashedLineEffect
            )
          }

          Spacer(modifier = Modifier.height(5.dp))

          // Optional Word Transliteration (11.sp, hidden by default)
          AnimatedVisibility(
            visible = showTransliteration && formattedTransliteration.isNotEmpty(),
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
          ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
              Text(
                text = formattedTransliteration,
                fontFamily = OutfitFontFamily,
                fontSize = 11.sp,
                fontStyle = FontStyle.Italic,
                fontWeight = FontWeight.Medium,
                color = if (noorColors.isDark) noorColors.primaryGold else noorColors.emeraldAccent,
                textAlign = TextAlign.Center,
                lineHeight = 14.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.testTag("word_transliteration_${word.position}")
              )
              Spacer(modifier = Modifier.height(2.dp))
            }
          }

          // English Meaning underneath in Merriweather serif font (11.sp default)
          Text(
            text = word.english,
            fontFamily = MerriweatherFontFamily,
            fontSize = translationFontSize.sp,
            fontWeight = if (isSpeakingMeaning) FontWeight.SemiBold else FontWeight.Normal,
            color = if (isSpeakingMeaning) {
              if (noorColors.isDark) noorColors.primaryGold else noorColors.emeraldAccent
            } else {
              noorColors.wordEnglishText
            },
            textAlign = TextAlign.Center,
            lineHeight = (translationFontSize * 1.4f).sp,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis
          )
        }
      }
    }
  }
}

@Composable
private fun AnimatedCornerSpeakerIcon(
  isPlaying: Boolean,
  tint: Color,
  modifier: Modifier = Modifier
) {
  if (isPlaying) {
    val transition = rememberInfiniteTransition(label = "speaker_pulse_transition")
    val pulseScale by transition.animateFloat(
      initialValue = 1.0f,
      targetValue = 1.32f,
      animationSpec = infiniteRepeatable(
        animation = tween(durationMillis = 480, easing = FastOutSlowInEasing),
        repeatMode = RepeatMode.Reverse
      ),
      label = "speaker_pulse_scale"
    )
    val pulseAlpha by transition.animateFloat(
      initialValue = 0.65f,
      targetValue = 1.0f,
      animationSpec = infiniteRepeatable(
        animation = tween(durationMillis = 480, easing = FastOutSlowInEasing),
        repeatMode = RepeatMode.Reverse
      ),
      label = "speaker_pulse_alpha"
    )
    Icon(
      imageVector = Icons.AutoMirrored.Filled.VolumeUp,
      contentDescription = "Playing Word Audio",
      tint = tint,
      modifier = modifier
        .size(13.dp)
        .graphicsLayer {
          scaleX = pulseScale
          scaleY = pulseScale
          alpha = pulseAlpha
        }
    )
  } else {
    Icon(
      imageVector = Icons.AutoMirrored.Filled.VolumeUp,
      contentDescription = "Play Word Audio",
      tint = tint,
      modifier = modifier.size(12.dp)
    )
  }
}

private fun formatTransliteration(raw: String?): String {
  val trimmed = raw?.trim().orEmpty()
  if (trimmed.isEmpty()) return ""
  return trimmed.replaceFirstChar { ch ->
    if (ch.isLowerCase()) ch.titlecase() else ch.toString()
  }
}
