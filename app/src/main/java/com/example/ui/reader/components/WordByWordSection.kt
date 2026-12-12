package com.example.ui.reader.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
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
import com.example.ui.theme.quranFontFamily
import com.example.ui.theme.quranFontWeight
import com.example.ui.theme.wordCardLineHeightMultiplier

private val WordCardShape = RoundedCornerShape(7.dp)

/**
 * Wrapping RTL Word-by-Word Grid (`6.dp` gap) of clean word cards (`7.dp` radius, `1.dp` border):
 * - Arabic word (`20.sp * pageScale`) on top in the active Indo-Pak or Uthmani font
 * - Optional transliteration (hidden by default unless enabled in Settings)
 * - English word meaning (`11.sp * pageScale`) below
 * - Synced in real-time with audio playback and tappable to highlight/play
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WordByWordSection(
  words: List<WordTranslation>,
  arabicFontSize: Float = 20f,
  translationFontSize: Float = 11f,
  mushafScript: MushafScript = MushafScript.UTHMANI,
  showTransliteration: Boolean = false,
  activeWordPosition: Int? = null,
  isPlayingAudio: Boolean = false,
  isSpeakingMeaning: Boolean = false,
  onWordClick: (WordTranslation) -> Unit = {},
  modifier: Modifier = Modifier
) {
  CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
    FlowRow(
      modifier = modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(6.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp)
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
 * Clean Word-by-Word Card (`7.dp` corner radius, `1.dp` border):
 * - Arabic word (`20.sp * pageScale`) on top
 * - English word meaning (`11.sp * pageScale`) below
 * - Real-time theme-adaptive highlighting during playback and tactile tap response
 */
@Composable
fun WordCard(
  word: WordTranslation,
  arabicFontSize: Float = 20f,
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

  val cardBgColor by animateColorAsState(
    targetValue = when {
      isActive -> noorColors.activeWordCardBackground
      isPressed -> noorColors.innerBoxHover
      else -> noorColors.wordCardBackground
    },
    animationSpec = tween(140),
    label = "word_card_bg_color"
  )
  val borderColor by animateColorAsState(
    targetValue = if (isActive) noorColors.activeWordCardBorder else noorColors.cardBorder,
    animationSpec = tween(160),
    label = "word_card_border_color"
  )

  val formattedTransliteration = remember(word.transliteration) {
    formatTransliteration(word.transliteration)
  }

  CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
    Box(
      modifier = modifier
        .width(IntrinsicSize.Max)
        .widthIn(min = 66.dp, max = 148.dp)
        .graphicsLayer()
        .clip(WordCardShape)
        .background(cardBgColor)
        .border(
          width = if (isActive) 1.4.dp else 1.dp,
          color = borderColor,
          shape = WordCardShape
        )
        .clickable(
          interactionSource = interactionSource,
          indication = ripple(bounded = true),
          onClick = onClick
        )
        .testTag("word_card_${word.position}")
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 8.dp, vertical = 7.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
      ) {
        // Arabic Word on top (`20.sp * pageScale`)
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

        Spacer(modifier = Modifier.height(3.dp))

        // Optional Word Transliteration (strictly hidden by default unless enabled in Settings)
        AnimatedVisibility(
          visible = showTransliteration && formattedTransliteration.isNotEmpty(),
          enter = expandVertically() + fadeIn(),
          exit = shrinkVertically() + fadeOut()
        ) {
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
              text = formattedTransliteration,
              fontFamily = FontFamily.SansSerif,
              fontSize = (translationFontSize * 0.95f).coerceIn(9f, 15f).sp,
              fontStyle = FontStyle.Italic,
              fontWeight = FontWeight.Medium,
              color = if (noorColors.isDark) noorColors.primaryGold else noorColors.emeraldAccent,
              textAlign = TextAlign.Center,
              lineHeight = (translationFontSize * 1.25f).sp,
              maxLines = 2,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.testTag("word_transliteration_${word.position}")
            )
            Spacer(modifier = Modifier.height(1.dp))
          }
        }

        // English Word Meaning below (`11.sp * pageScale`)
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
          lineHeight = (translationFontSize * 1.38f).sp,
          maxLines = 3,
          overflow = TextOverflow.Ellipsis
        )
      }
    }
  }
}

private fun formatTransliteration(raw: String?): String {
  val trimmed = raw?.trim().orEmpty()
  if (trimmed.isEmpty()) return ""
  return trimmed.replaceFirstChar { ch ->
    if (ch.isLowerCase()) ch.titlecase() else ch.toString()
  }
}
