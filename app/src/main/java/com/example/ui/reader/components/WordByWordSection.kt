package com.example.ui.reader.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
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
import com.example.model.AppTheme
import com.example.model.MushafScript
import com.example.model.WordTranslation
import com.example.ui.theme.LocalIndoPakFontFamily
import com.example.ui.theme.LocalNoorColors
import com.example.ui.theme.MerriweatherFontFamily
import com.example.ui.theme.quranFontFamily
import com.example.ui.theme.quranFontWeight

// Exact theme-specific word cell palette
private val IvoryWordBg = Color(0xFFF7F4EC)
private val IvoryWordBorder = Color(0xFFE8E2D4)
private val IvoryWordPlayingBg = Color(0xFFFAF2DF)
private val IvoryGold = Color(0xFFB08538)

private val NavyWordBg = Color(0xFF162134)
private val NavyWordBorder = Color(0x70D4AF5A)
private val NavyWordGlow = Color(0x1FD4AF5A)
private val NavyWordPlayingBg = Color(0x29D4AF5A)
private val NavyGold = Color(0xFFD4AF5A)

private val DarkWordBg = Color(0xFF222222)
private val DarkWordBorder = Color(0x6BE5A93C)
private val DarkWordGlow = Color(0x1CE5A93C)
private val DarkWordPlayingBg = Color(0x29E5A93C)
private val DarkGold = Color(0xFFE5A93C)

/**
 * Crisp minimalist vector speaker icon (`.w-spk`: polygon + single sound wave arc, `strokeWidth = 1.7`).
 */
private val MinimalSpeakerVector: ImageVector by lazy {
  ImageVector.Builder(
    name = "MinimalWordSpeaker",
    defaultWidth = 24.dp,
    defaultHeight = 24.dp,
    viewportWidth = 24f,
    viewportHeight = 24f
  ).apply {
    path(
      fill = null,
      stroke = SolidColor(Color.White),
      strokeLineWidth = 1.7f,
      strokeLineCap = StrokeCap.Round,
      strokeLineJoin = StrokeJoin.Round
    ) {
      moveTo(11f, 5f)
      lineTo(6f, 9f)
      lineTo(2f, 9f)
      lineTo(2f, 15f)
      lineTo(6f, 15f)
      lineTo(11f, 19f)
      close()
    }
    path(
      fill = null,
      stroke = SolidColor(Color.White),
      strokeLineWidth = 1.7f,
      strokeLineCap = StrokeCap.Round,
      strokeLineJoin = StrokeJoin.Round
    ) {
      moveTo(15.54f, 8.46f)
      arcTo(
        horizontalEllipseRadius = 5f,
        verticalEllipseRadius = 5f,
        theta = 0f,
        isMoreThanHalf = false,
        isPositiveArc = true,
        x1 = 15.54f,
        y1 = 15.54f
      )
    }
  }.build()
}

private data class WordCellStyleColors(
  val idleBg: Color,
  val idleBorder: Color,
  val idleGlow: Color?,
  val playingBg: Color,
  val goldColor: Color
)

private fun wordCellStyleColors(appTheme: AppTheme, isDark: Boolean): WordCellStyleColors = when {
  !isDark -> WordCellStyleColors(
    idleBg = IvoryWordBg,
    idleBorder = IvoryWordBorder,
    idleGlow = null,
    playingBg = IvoryWordPlayingBg,
    goldColor = IvoryGold
  )
  appTheme == AppTheme.THEME_4_MIDNIGHT_SLATE -> WordCellStyleColors(
    idleBg = NavyWordBg,
    idleBorder = NavyWordBorder,
    idleGlow = NavyWordGlow,
    playingBg = NavyWordPlayingBg,
    goldColor = NavyGold
  )
  else -> WordCellStyleColors(
    idleBg = DarkWordBg,
    idleBorder = DarkWordBorder,
    idleGlow = DarkWordGlow,
    playingBg = DarkWordPlayingBg,
    goldColor = DarkGold
  )
}

/**
 * Exact scalable Word-by-Word RTL wrap grid (`wbw-grid`):
 * - Gap: `(4 + 4.5 * s).dp`
 * - Word cell (`w-cell`): radius `(5 + 4 * s).dp`, padding `(3 + 5.5 * s).dp` x `(4.5 + 6 * s).dp`,
 *   `minWidth = (36 + 42 * s).dp`, Arabic `(19 * s).sp` (`1.5x`), English `(10 * s).sp` (`1.25x`),
 *   top margin `(1 + 1.5 * s).dp`, theme-specific dark fine light-gold border + subtle glow,
 *   and top-right `.w-spk` minimalist vector speaker icon.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WordByWordSection(
  words: List<WordTranslation>,
  arabicFontSize: Float = 19f * 0.80f,
  translationFontSize: Float = 10f * 0.80f,
  pageScale: Float = 0.80f,
  mushafScript: MushafScript = MushafScript.UTHMANI,
  showTransliteration: Boolean = false,
  activeWordPosition: Int? = null,
  isPlayingAudio: Boolean = false,
  isSpeakingMeaning: Boolean = false,
  onWordClick: (WordTranslation) -> Unit = {},
  modifier: Modifier = Modifier
) {
  val s = pageScale.coerceIn(0.50f, 1.15f)
  val gridGap = (4f + 4.5f * s).dp
  val activeQuranFont = if (mushafScript == MushafScript.INDOPAK) {
    LocalIndoPakFontFamily.current
  } else {
    mushafScript.quranFontFamily()
  }

  CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
    FlowRow(
      modifier = modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(gridGap),
      verticalArrangement = Arrangement.spacedBy(gridGap)
    ) {
      words.forEach { word ->
        if (word.isPause) {
          if (mushafScript == MushafScript.INDOPAK) {
            key(word.position) {
              PauseSignWordCard(
                word = word,
                quranFontFamily = activeQuranFont,
                pageScale = s,
                mushafScript = mushafScript
              )
            }
          }
        } else {
          key(word.position) {
            val isHighlighted = activeWordPosition == word.position
            val isCardPlaying = isHighlighted && isPlayingAudio
            val isCardSpeakingMeaning = isHighlighted && isSpeakingMeaning
            val onCardClick = remember(word.position, onWordClick) {
              { onWordClick(word) }
            }
            WordCard(
              word = word,
              arabicFontSize = arabicFontSize,
              translationFontSize = translationFontSize,
              pageScale = s,
              mushafScript = mushafScript,
              quranFontFamily = activeQuranFont,
              showTransliteration = showTransliteration,
              isSelected = isHighlighted,
              isPlaying = isCardPlaying,
              isSpeakingMeaning = isCardSpeakingMeaning,
              onClick = onCardClick
            )
          }
        }
      }
    }
  }
}

/**
 * Compact Waqf / pause sign cell for `char_type_name == "pause"` tokens in Indo-Pak Word-by-Word mode.
 * Preserves South Asian pause marks (`م، ط، ج، ز، ص، قف، لا`) intact with matching scalable styling.
 */
@Composable
private fun PauseSignWordCard(
  word: WordTranslation,
  quranFontFamily: FontFamily,
  pageScale: Float,
  mushafScript: MushafScript
) {
  val noorColors = LocalNoorColors.current
  val s = pageScale.coerceIn(0.50f, 1.15f)
  val cellRadius = (5f + 4f * s).dp
  val cellShape = RoundedCornerShape(cellRadius)
  val styleColors = wordCellStyleColors(noorColors.appTheme, noorColors.isDark)
  val arabicSp = 19f * s
  val meaningSp = 10f * s

  val glowModifier = if (styleColors.idleGlow != null) {
    Modifier
      .shadow(
        elevation = 2.dp,
        shape = cellShape,
        ambientColor = styleColors.idleGlow,
        spotColor = styleColors.idleGlow
      )
      .drawBehind {
        val strokePx = 1.5.dp.toPx()
        val rPx = cellRadius.toPx()
        drawRoundRect(
          color = styleColors.idleGlow,
          topLeft = Offset(-strokePx / 2f, -strokePx / 2f),
          size = size.copy(width = size.width + strokePx, height = size.height + strokePx),
          cornerRadius = CornerRadius(rPx + strokePx / 2f, rPx + strokePx / 2f),
          style = Stroke(width = strokePx)
        )
      }
  } else {
    Modifier
  }

  CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
    Box(
      modifier = Modifier
        .width(IntrinsicSize.Max)
        .widthIn(min = (32f + 32f * s).dp, max = (64f + 44f * s).dp)
        .then(glowModifier)
        .clip(cellShape)
        .background(styleColors.idleBg)
        .border(
          width = 1.dp,
          color = styleColors.idleBorder,
          shape = cellShape
        )
        .testTag("word_pause_card_${word.position}")
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(
            vertical = (3f + 5.5f * s).dp,
            horizontal = (4.5f + 6f * s).dp
          ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
      ) {
        Text(
          text = word.arabicFor(mushafScript),
          fontFamily = quranFontFamily,
          fontSize = arabicSp.sp,
          fontWeight = mushafScript.quranFontWeight(),
          color = noorColors.wordArabicText,
          textAlign = TextAlign.Center,
          lineHeight = (arabicSp * 1.5f).sp
        )
        Spacer(modifier = Modifier.height((1f + 1.5f * s).dp))
        Text(
          text = "Waqf",
          fontFamily = MerriweatherFontFamily,
          fontSize = meaningSp.sp,
          color = noorColors.mutedText,
          textAlign = TextAlign.Center,
          lineHeight = (meaningSp * 1.25f).sp,
          maxLines = 1
        )
      }
    }
  }
}

/**
 * Exact scalable `w-cell` Word Box:
 * - Radius: `(5 + 4 * s).dp`, padding `(3 + 5.5 * s).dp` x `(4.5 + 6 * s).dp`, `minWidth = (36 + 42 * s).dp`
 * - Arabic: `(19 * s).sp`, `1.5x` lineHeight; English: `(10 * s).sp`, `1.25x` lineHeight, top margin `(1 + 1.5 * s).dp`
 * - Theme-specific exact backgrounds, dark-mode fine light-gold borders + subtle soft gold glow
 * - Top-right `.w-spk` minimalist vector speaker icon (`(5.5 + 2.5 * s).dp`, `top = (2 + 1.8 * s).dp`,
 *   `end = (2.5 + 2 * s).dp`, gold alpha `0.36f` at rest / `0.90f` while active/playing).
 */
@Composable
fun WordCard(
  word: WordTranslation,
  arabicFontSize: Float = 19f * 0.80f,
  translationFontSize: Float = 10f * 0.80f,
  pageScale: Float = 0.80f,
  mushafScript: MushafScript = MushafScript.UTHMANI,
  quranFontFamily: FontFamily? = null,
  showTransliteration: Boolean = false,
  isSelected: Boolean = false,
  isPlaying: Boolean = false,
  isSpeakingMeaning: Boolean = false,
  onClick: () -> Unit = {},
  modifier: Modifier = Modifier
) {
  val noorColors = LocalNoorColors.current
  val s = pageScale.coerceIn(0.50f, 1.15f)
  val cellRadius = (5f + 4f * s).dp
  val cellShape = RoundedCornerShape(cellRadius)
  val interactionSource = remember { MutableInteractionSource() }
  val isActive = isSelected || isPlaying
  val resolvedQuranFont = quranFontFamily ?: if (mushafScript == MushafScript.INDOPAK) {
    LocalIndoPakFontFamily.current
  } else {
    mushafScript.quranFontFamily()
  }

  val styleColors = wordCellStyleColors(noorColors.appTheme, noorColors.isDark)
  val cardBgColor = if (isActive) styleColors.playingBg else styleColors.idleBg
  val borderColor = if (isActive) styleColors.goldColor else styleColors.idleBorder
  val speakerAlpha by animateFloatAsState(
    targetValue = if (isActive) 0.90f else 0.36f,
    animationSpec = tween(140),
    label = "word_speaker_alpha"
  )

  val exactArabicSp = 19f * s
  val exactEnglishSp = 10f * s

  val formattedTransliteration = remember(word.transliteration, showTransliteration) {
    if (showTransliteration) formatTransliteration(word.transliteration) else ""
  }

  val glowModifier = if (!isActive && styleColors.idleGlow != null) {
    Modifier
      .shadow(
        elevation = 2.dp,
        shape = cellShape,
        ambientColor = styleColors.idleGlow,
        spotColor = styleColors.idleGlow
      )
      .drawBehind {
        val strokePx = 1.5.dp.toPx()
        val rPx = cellRadius.toPx()
        drawRoundRect(
          color = styleColors.idleGlow,
          topLeft = Offset(-strokePx / 2f, -strokePx / 2f),
          size = size.copy(width = size.width + strokePx, height = size.height + strokePx),
          cornerRadius = CornerRadius(rPx + strokePx / 2f, rPx + strokePx / 2f),
          style = Stroke(width = strokePx)
        )
      }
  } else {
    Modifier
  }

  CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
    Box(
      modifier = modifier
        .width(IntrinsicSize.Max)
        .widthIn(min = (36f + 42f * s).dp, max = (96f + 72f * s).dp)
        .then(glowModifier)
        .clip(cellShape)
        .background(cardBgColor)
        .border(
          width = 1.dp,
          color = borderColor,
          shape = cellShape
        )
        .clickable(
          interactionSource = interactionSource,
          indication = ripple(bounded = true),
          onClick = onClick
        )
        .testTag("word_card_${word.position}")
    ) {
      // Main Word Content
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(
            vertical = (3f + 5.5f * s).dp,
            horizontal = (4.5f + 6f * s).dp
          ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
      ) {
        // Arabic Word on top (`(19 * s).sp`, `lineHeight = 1.5x`)
        Text(
          text = word.arabicFor(mushafScript),
          fontFamily = resolvedQuranFont,
          fontSize = exactArabicSp.sp,
          fontWeight = mushafScript.quranFontWeight(),
          color = if (isActive) {
            noorColors.wordArabicActiveText
          } else {
            noorColors.wordArabicText
          },
          textAlign = TextAlign.Center,
          lineHeight = (exactArabicSp * 1.5f).sp
        )

        Spacer(modifier = Modifier.height((1f + 1.5f * s).dp))

        // Optional Word Transliteration (strictly hidden by default unless enabled in Settings)
        if (showTransliteration && formattedTransliteration.isNotEmpty()) {
          Text(
            text = formattedTransliteration,
            fontFamily = FontFamily.SansSerif,
            fontSize = (exactEnglishSp * 0.95f).coerceIn(7f, 14f).sp,
            fontStyle = FontStyle.Italic,
            fontWeight = FontWeight.Medium,
            color = if (noorColors.isDark) styleColors.goldColor else noorColors.emeraldAccent,
            textAlign = TextAlign.Center,
            lineHeight = (exactEnglishSp * 1.25f).sp,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.testTag("word_transliteration_${word.position}")
          )
          Spacer(modifier = Modifier.height(1.dp))
        }

        // English Word Meaning below (`(10 * s).sp`, `lineHeight = 1.25x`)
        Text(
          text = word.english,
          fontFamily = MerriweatherFontFamily,
          fontSize = exactEnglishSp.sp,
          fontWeight = if (isSpeakingMeaning) FontWeight.SemiBold else FontWeight.Normal,
          color = if (isSpeakingMeaning) {
            if (noorColors.isDark) styleColors.goldColor else noorColors.emeraldAccent
          } else {
            noorColors.wordEnglishText
          },
          textAlign = TextAlign.Center,
          lineHeight = (exactEnglishSp * 1.25f).sp,
          maxLines = 3,
          overflow = TextOverflow.Ellipsis
        )
      }

      // Tiny Speaker Icon inside Top-Right Corner (`.w-spk`)
      Icon(
        imageVector = MinimalSpeakerVector,
        contentDescription = null,
        tint = styleColors.goldColor.copy(alpha = speakerAlpha),
        modifier = Modifier
          .align(Alignment.TopEnd)
          .padding(
            top = (2f + 1.8f * s).dp,
            end = (2.5f + 2f * s).dp
          )
          .size((5.5f + 2.5f * s).dp)
          .testTag("word_speaker_icon_${word.position}")
      )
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
