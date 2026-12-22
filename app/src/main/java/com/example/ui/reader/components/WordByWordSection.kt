package com.example.ui.reader.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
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
import androidx.compose.ui.text.TextStyle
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
import com.example.ui.reader.state.CachedIncludeFontPaddingPlatformStyle
import com.example.ui.reader.state.ImmutableList
import com.example.ui.reader.state.ReaderCardStyles
import com.example.ui.reader.state.rememberReaderCardStyles
import com.example.ui.theme.LocalIndoPakFontFamily
import com.example.ui.theme.LocalNoorColors
import com.example.ui.theme.LocalUthmaniFontFamily
import com.example.ui.theme.MerriweatherFontFamily

private val BoundedWordRipple = ripple(bounded = true)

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

/**
 * Exact scalable Word-by-Word RTL wrap grid (`wbw-grid`):
 * - Gap: `(4 + 4.5 * s).dp`
 * - Word cell (`w-cell`): radius `(5 + 4 * s).dp`, padding `(3 + 5.5 * s).dp` x `(4.5 + 6 * s).dp`,
 *   `minWidth = (36 + 42 * s).dp`, Arabic `(19 * s).sp`, English `(10 * s).sp` (`1.25x`),
 *   top margin `(1 + 1.5 * s).dp`, theme-specific dark fine light-gold border + subtle glow,
 *   and top-right `.w-spk` minimalist vector speaker icon.
 */
@Composable
fun WordByWordSection(
  words: List<WordTranslation>,
  arabicFontSize: Float = 19f * 0.80f,
  translationFontSize: Float = 10f * 0.80f,
  pageScale: Float = 0.80f,
  mushafScript: MushafScript = MushafScript.UTHMANI,
  showWordMeaning: Boolean = true,
  showTransliteration: Boolean = false,
  activeWordPosition: Int? = null,
  isPlayingAudio: Boolean = false,
  isSpeakingMeaning: Boolean = false,
  onWordClick: (WordTranslation) -> Unit = {},
  styles: ReaderCardStyles? = null,
  modifier: Modifier = Modifier
) {
  val immutableWords = remember(words) { ImmutableList(words) }
  WordByWordSectionImmutable(
    words = immutableWords,
    pageScale = pageScale,
    mushafScript = mushafScript,
    showWordMeaning = showWordMeaning,
    showTransliteration = showTransliteration,
    activeWordPosition = activeWordPosition,
    isPlayingAudio = isPlayingAudio,
    isSpeakingMeaning = isSpeakingMeaning,
    onWordClick = onWordClick,
    styles = styles,
    modifier = modifier
  )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun WordByWordSectionImmutable(
  words: ImmutableList<WordTranslation>,
  pageScale: Float = 0.80f,
  mushafScript: MushafScript = MushafScript.UTHMANI,
  showWordMeaning: Boolean = true,
  showTransliteration: Boolean = false,
  activeWordPosition: Int? = null,
  isPlayingAudio: Boolean = false,
  isSpeakingMeaning: Boolean = false,
  onWordClick: (WordTranslation) -> Unit = {},
  styles: ReaderCardStyles? = null,
  modifier: Modifier = Modifier
) {
  val noorColors = LocalNoorColors.current
  val resolvedStyles = styles ?: rememberReaderCardStyles(pageScale = pageScale, noorColors = noorColors)
  val activeQuranFont = if (mushafScript == MushafScript.INDOPAK) {
    LocalIndoPakFontFamily.current
  } else {
    LocalUthmaniFontFamily.current
  }
  val baseTextStyle = LocalTextStyle.current
  val arabicTextStyle = remember(baseTextStyle) {
    baseTextStyle.copy(platformStyle = CachedIncludeFontPaddingPlatformStyle)
  }

  CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
    FlowRow(
      modifier = modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(resolvedStyles.wordGridGap),
      verticalArrangement = Arrangement.spacedBy(resolvedStyles.wordGridGap)
    ) {
      words.items.forEach { word ->
        if (word.isPause) {
          if (mushafScript == MushafScript.INDOPAK) {
            key(word.position) {
              PauseSignWordCard(
                word = word,
                quranFontFamily = activeQuranFont,
                mushafScript = mushafScript,
                styles = resolvedStyles,
                arabicTextStyle = arabicTextStyle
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
              pageScale = resolvedStyles.s,
              mushafScript = mushafScript,
              quranFontFamily = activeQuranFont,
              showWordMeaning = showWordMeaning,
              showTransliteration = showTransliteration,
              isSelected = isHighlighted,
              isPlaying = isCardPlaying,
              isSpeakingMeaning = isCardSpeakingMeaning,
              onClick = onCardClick,
              styles = resolvedStyles,
              arabicTextStyle = arabicTextStyle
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
 * Uses zero hardware shadow layers (`drawBehind` glow stroke only) and single-pass sizing.
 */
@Composable
private fun PauseSignWordCard(
  word: WordTranslation,
  quranFontFamily: FontFamily,
  mushafScript: MushafScript,
  styles: ReaderCardStyles,
  arabicTextStyle: TextStyle
) {
  val noorColors = LocalNoorColors.current
  val cellShape = styles.wordCellShape
  val cellRadius = styles.wordCellRadius
  val idleGlow = styles.wordCellIdleGlow
  val arabicSp = styles.wordArabicFontSize
  val meaningSp = styles.wordEnglishFontSize

  val glowModifier = if (idleGlow != null) {
    Modifier.drawBehind {
      val strokePx = 1.5.dp.toPx()
      val rPx = cellRadius.toPx()
      drawRoundRect(
        color = idleGlow,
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
        .widthIn(min = styles.pauseMinWidth, max = styles.pauseMaxWidth)
        .then(glowModifier)
        .background(styles.wordCellIdleBg, cellShape)
        .border(
          width = 1.dp,
          color = styles.wordCellIdleBorder,
          shape = cellShape
        )
        .testTag("word_pause_card_${word.position}"),
      contentAlignment = Alignment.Center
    ) {
      Column(
        modifier = Modifier.padding(
          vertical = styles.wordPadVertical,
          horizontal = styles.wordPadHorizontal
        ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
      ) {
        val markerLabel = when (word.charTypeName) {
          WordTranslation.CHAR_TYPE_SAJDAH -> "Sajdah"
          WordTranslation.CHAR_TYPE_RUB_EL_HIZB -> "Hizb"
          else -> "Waqf"
        }
        Text(
          text = word.arabicFor(mushafScript),
          fontFamily = quranFontFamily,
          fontSize = arabicSp.sp,
          fontWeight = FontWeight.Normal,
          color = noorColors.wordArabicText,
          textAlign = TextAlign.Center,
          lineHeight = (arabicSp * 2.05f).sp,
          style = arabicTextStyle,
          modifier = Modifier.padding(horizontal = 2.dp)
        )
        Spacer(modifier = Modifier.height(styles.wordInnerSpacer))
        Text(
          text = markerLabel,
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
 * - Arabic: `(19 * s).sp`, `1.70x` (Uthmani) / `2.05x` (Indo-Pak); English: `(10 * s).sp`, `1.25x`, top margin `(1 + 1.5 * s).dp`
 * - Theme-specific exact backgrounds, dark-mode fine light-gold borders + subtle zero-layer gold glow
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
  showWordMeaning: Boolean = true,
  showTransliteration: Boolean = false,
  isSelected: Boolean = false,
  isPlaying: Boolean = false,
  isSpeakingMeaning: Boolean = false,
  onClick: () -> Unit = {},
  styles: ReaderCardStyles? = null,
  arabicTextStyle: TextStyle? = null,
  modifier: Modifier = Modifier
) {
  val noorColors = LocalNoorColors.current
  val resolvedStyles = styles ?: rememberReaderCardStyles(pageScale = pageScale, noorColors = noorColors)
  val cellShape = resolvedStyles.wordCellShape
  val cellRadius = resolvedStyles.wordCellRadius
  val interactionSource = remember { MutableInteractionSource() }
  val isActive = isSelected || isPlaying
  val resolvedQuranFont = quranFontFamily ?: if (mushafScript == MushafScript.INDOPAK) {
    LocalIndoPakFontFamily.current
  } else {
    LocalUthmaniFontFamily.current
  }
  val resolvedArabicStyle = arabicTextStyle ?: run {
    val base = LocalTextStyle.current
    remember(base) { base.copy(platformStyle = CachedIncludeFontPaddingPlatformStyle) }
  }

  val cardBgColor = if (isActive) resolvedStyles.wordCellPlayingBg else resolvedStyles.wordCellIdleBg
  val borderColor = if (isActive) resolvedStyles.wordCellGold else resolvedStyles.wordCellIdleBorder
  val speakerTint = if (isActive) resolvedStyles.wordSpeakerActiveTint else resolvedStyles.wordSpeakerIdleTint

  val exactArabicSp = resolvedStyles.wordArabicFontSize
  val exactEnglishSp = resolvedStyles.wordEnglishFontSize

  val formattedTransliteration = remember(word.transliteration, showTransliteration) {
    if (showTransliteration) formatTransliteration(word.transliteration) else ""
  }

  val idleGlow = resolvedStyles.wordCellIdleGlow
  val glowModifier = if (!isActive && idleGlow != null) {
    Modifier.drawBehind {
      val strokePx = 1.5.dp.toPx()
      val rPx = cellRadius.toPx()
      drawRoundRect(
        color = idleGlow,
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
        .widthIn(min = resolvedStyles.wordMinWidth, max = resolvedStyles.wordMaxWidth)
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
          indication = BoundedWordRipple,
          onClick = onClick
        )
        .testTag("word_card_${word.position}"),
      contentAlignment = Alignment.Center
    ) {
      // Main Word Content (single-pass layout without IntrinsicSize.Max)
      Column(
        modifier = Modifier.padding(
          vertical = resolvedStyles.wordPadVertical,
          horizontal = resolvedStyles.wordPadHorizontal
        ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
      ) {
        val isIndoPak = mushafScript == MushafScript.INDOPAK
        Text(
          text = word.arabicFor(mushafScript),
          fontFamily = resolvedQuranFont,
          fontSize = exactArabicSp.sp,
          fontWeight = FontWeight.Normal,
          color = if (isActive) {
            noorColors.wordArabicActiveText
          } else {
            noorColors.wordArabicText
          },
          textAlign = TextAlign.Center,
          lineHeight = (exactArabicSp * if (isIndoPak) 2.05f else 1.70f).sp,
          style = resolvedArabicStyle,
          modifier = if (isIndoPak) Modifier.padding(horizontal = 2.dp) else Modifier
        )

        Spacer(modifier = Modifier.height(resolvedStyles.wordInnerSpacer))

        // Optional Word Transliteration (strictly hidden by default unless enabled in Settings)
        if (showTransliteration && formattedTransliteration.isNotEmpty()) {
          Text(
            text = formattedTransliteration,
            fontFamily = FontFamily.SansSerif,
            fontSize = (exactEnglishSp * 0.95f).coerceIn(7f, 14f).sp,
            fontStyle = FontStyle.Italic,
            fontWeight = FontWeight.Medium,
            color = if (noorColors.isDark) resolvedStyles.wordCellGold else noorColors.emeraldAccent,
            textAlign = TextAlign.Center,
            lineHeight = (exactEnglishSp * 1.25f).sp,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.testTag("word_transliteration_${word.position}")
          )
          Spacer(modifier = Modifier.height(1.dp))
        }

        // English Word Meaning below (`(10 * s).sp`, `lineHeight = 1.25x`)
        if (showWordMeaning) {
          Text(
            text = word.english,
            fontFamily = MerriweatherFontFamily,
            fontSize = exactEnglishSp.sp,
            fontWeight = if (isSpeakingMeaning) FontWeight.SemiBold else FontWeight.Normal,
            color = if (isSpeakingMeaning) {
              if (noorColors.isDark) resolvedStyles.wordCellGold else noorColors.emeraldAccent
            } else {
              noorColors.wordEnglishText
            },
            textAlign = TextAlign.Center,
            lineHeight = (exactEnglishSp * 1.25f).sp,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis
          )
        }
      }

      // Tiny Speaker Icon inside Top-Right Corner (`.w-spk`)
      Icon(
        imageVector = MinimalSpeakerVector,
        contentDescription = null,
        tint = speakerTint,
        modifier = Modifier
          .align(Alignment.TopEnd)
          .padding(
            top = resolvedStyles.speakerPadTop,
            end = resolvedStyles.speakerPadEnd
          )
          .size(resolvedStyles.speakerSize)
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
