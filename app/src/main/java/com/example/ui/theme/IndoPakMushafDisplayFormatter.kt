package com.example.ui.theme

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlaceholderVerticalAlign
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.example.model.Ayah
import com.example.model.MushafScript
import com.example.model.WordTranslation

/**
 * Single global display-layer formatter for ALL Indo-Pak Mushaf verses across the entire Quran
 * (all 114 Surahs, all 30 Parahs/Juzs, all 6,236 Ayahs, Search, Bookmarks, and Mushaf pages).
 *
 * Strictly display-only: NEVER deletes, modifies, or alters any Arabic letter or Waqf character
 * in stored or fetched Quran text.
 *
 * Solves two global Indo-Pak Nastaleeq rendering issues:
 * 1. `indopak-nastaleeq-waqf-lazim-v4.2.1` draws zero-width Waqf glyphs overhanging to the LEFT
 *    (onto the start of the next RTL word). This formatter dynamically detects every mid-verse
 *    Waqf mark (standalone Waqf tokens AND word-attached trailing Waqf marks, excluding mid-word
 *    Tajweed marks like Iqlab `\u06E2` or Sifr `\u06DF`) and inserts a proportional Compose
 *    `inlineContent` spacer (`1.25.em` wide/compound, `0.90.em` single) immediately AFTER the Waqf
 *    mark and BEFORE the space + next word.
 * 2. Detects built-in end-of-ayah medallions (PUA `\uE000`–`\uF8FF`, Arabic-Indic digits
 *    `[\u0660-\u0669]`, or `\u06DD`). When present, suppresses the duplicate gold `(${verseNumber})`
 *    badge and inserts only a small `0.30.em` breathing spacer before the built-in medallion.
 */
object IndoPakMushafDisplayFormatter {

  const val INLINE_GAP_WIDE_ID = "indopak_waqf_gap_wide"
  const val INLINE_GAP_SINGLE_ID = "indopak_waqf_gap_single"
  const val INLINE_GAP_MEDALLION_ID = "indopak_medallion_gap"
  private const val INLINE_ALT_TEXT = "\uFFFD"

  private val WHITESPACE_SPLIT_REGEX = Regex("[\\s\\u00A0\\u2000-\\u200A\\u202F\\u205F]+")

  enum class WaqfGapKind(val inlineId: String?, val widthEm: Float) {
    NONE(null, 0f),
    SINGLE(INLINE_GAP_SINGLE_ID, 0.90f),
    WIDE(INLINE_GAP_WIDE_ID, 1.25f)
  }

  data class TokenDisplayRange(
    val tokenText: String,
    val range: IntRange
  )

  data class FormattedIndoPakMushaf(
    val annotatedString: AnnotatedString,
    val inlineContent: Map<String, InlineTextContent>,
    val hasBuiltInMedallion: Boolean,
    val tokenRanges: List<TokenDisplayRange>
  )

  /**
   * Shared immutable `InlineTextContent` map for all Indo-Pak Mushaf `Text` composables.
   * All placeholders use `height = 1.sp` and `PlaceholderVerticalAlign.Center`.
   */
  val inlineContentMap: Map<String, InlineTextContent> = mapOf(
    INLINE_GAP_WIDE_ID to InlineTextContent(
      placeholder = Placeholder(
        width = 1.25.em,
        height = 1.sp,
        placeholderVerticalAlign = PlaceholderVerticalAlign.Center
      )
    ) {
      Spacer(modifier = Modifier.fillMaxSize())
    },
    INLINE_GAP_SINGLE_ID to InlineTextContent(
      placeholder = Placeholder(
        width = 0.90.em,
        height = 1.sp,
        placeholderVerticalAlign = PlaceholderVerticalAlign.Center
      )
    ) {
      Spacer(modifier = Modifier.fillMaxSize())
    },
    INLINE_GAP_MEDALLION_ID to InlineTextContent(
      placeholder = Placeholder(
        width = 0.30.em,
        height = 1.sp,
        placeholderVerticalAlign = PlaceholderVerticalAlign.Center
      )
    ) {
      Spacer(modifier = Modifier.fillMaxSize())
    }
  )

  /**
   * Resolves verbatim Indo-Pak text for an [Ayah] whether sourced from `text_indopak_nastaleeq`
   * or joined non-end `verse.words`, without stripping or altering any Arabic/Waqf character.
   */
  fun resolveIndoPakVerseText(ayah: Ayah): String {
    val direct = ayah.arabicTextIndopak
    return when {
      direct.isNotEmpty() -> direct
      ayah.words.isNotEmpty() -> ayah.words
        .filter { it.charTypeName != WordTranslation.CHAR_TYPE_END }
        .joinToString(separator = " ") { it.arabicFor(MushafScript.INDOPAK) }
      else -> ayah.arabicText
    }
  }

  internal fun isArabicBaseLetter(ch: Char): Boolean =
    ch in '\u0621'..'\u064A' || ch in '\u0671'..'\u06D3'

  /**
   * Genuine Waqf/pause marks ONLY (`\u0615`, `\u0617`, `\u06D6`–`\u06DC`, `\u06E9`).
   * Strictly excludes mid-word Tajweed marks such as Iqlab `\u06E2` (`ۢ`) and Sifr `\u06DF` (`۟`).
   */
  internal fun isCoreWaqfMark(ch: Char): Boolean =
    ch == '\u0615' ||
      ch == '\u0617' ||
      ch in '\u06D6'..'\u06DC' ||
      ch == '\u06E9'

  internal fun isPuaChar(ch: Char): Boolean = ch in '\uE000'..'\uF8FF'

  internal fun isPauseModifier(ch: Char): Boolean =
    ch == '\u06E6' || ch == '\u06EC' || ch == '\u06ED'

  internal fun isWideCoreWaqfMark(ch: Char): Boolean =
    ch == '\u06D8' || ch == '\u06D6' || ch == '\u06D7'

  private fun isInvisibleFormatChar(ch: Char): Boolean =
    ch in '\u200B'..'\u200F' || ch in '\u202A'..'\u202E' || ch in '\u2066'..'\u2069'

  private fun isMedallionIndicator(ch: Char): Boolean =
    isPuaChar(ch) || ch in '\u0660'..'\u0669' || ch == '\u06DD'

  private fun isMedallionClusterChar(ch: Char): Boolean =
    isMedallionIndicator(ch) || ch == '\uFD3E' || ch == '\uFD3F' || isInvisibleFormatChar(ch)

  /**
   * Returns true if the token is a standalone end-of-ayah medallion token (no Arabic base letters
   * and contains PUA `\uE000`–`\uF8FF`, Arabic-Indic digits `[\u0660-\u0669]`, or `\u06DD`).
   */
  fun isStandaloneEndMedallionToken(token: String): Boolean {
    if (token.isEmpty()) return false
    var hasBaseLetter = false
    var hasMedallion = false
    for (ch in token) {
      if (isArabicBaseLetter(ch)) hasBaseLetter = true
      if (isMedallionIndicator(ch)) hasMedallion = true
    }
    return !hasBaseLetter && hasMedallion
  }

  /**
   * If a final token has an end-of-ayah medallion attached directly to the end of the final word
   * (no intervening space), returns the index where the trailing medallion cluster starts;
   * otherwise returns -1.
   */
  private fun findAttachedTrailingMedallionStart(token: String): Int {
    if (token.isEmpty()) return -1
    var idx = token.lastIndex
    var sawIndicator = false
    while (idx >= 0 && isMedallionClusterChar(token[idx])) {
      if (isMedallionIndicator(token[idx])) {
        sawIndicator = true
      }
      idx--
    }
    if (!sawIndicator) return -1
    val clusterStart = idx + 1
    // Must have an actual word prefix before the medallion cluster
    return if (clusterStart > 0) clusterStart else -1
  }

  /**
   * Returns true if the rendered Indo-Pak verse already contains a built-in end-of-ayah medallion
   * (PUA `\uE000`–`\uF8FF` on the final token, Arabic-Indic digits `[\u0660-\u0669]`, or `\u06DD`).
   */
  fun hasBuiltInEndMedallion(rawText: String): Boolean {
    if (rawText.isEmpty()) return false
    val tokens = tokenize(rawText)
    if (tokens.isEmpty()) return false
    val lastToken = tokens.last()
    if (lastToken.any { isMedallionIndicator(it) }) return true
    return rawText.any { it in '\u0660'..'\u0669' || it == '\u06DD' }
  }

  /**
   * Dynamically detects whether a non-medallion token contains a Waqf/pause mark requiring a
   * proportional visual gap immediately after it:
   * - Check (a) Standalone Waqf token: NO Arabic base letters (`[\u0621-\u064A\u0671-\u06D3]`)
   *   and contains any Waqf/pause mark (`\u0615`, `\u0617`, `\u06D6`–`\u06DC`, `\u06E9`, or PUA `\uE000`–`\uF8FF`).
   * - Check (b) Word-attached trailing Waqf: ends with a Waqf mark (`\u0615`, `\u0617`, `\u06D6`–`\u06DC`,
   *   `\u06E9`) optionally followed by pause modifiers (`\u06E6`, `\u06EC`, `\u06ED`), or a trailing
   *   non-end PUA pause glyph (`\uE000`–`\uF8FF`).
   *
   * Strictly ignores mid-word Tajweed marks such as `\u06E2` (Iqlab) and `\u06DF` (Sifr).
   */
  fun detectWaqfGap(token: String): WaqfGapKind {
    if (token.isEmpty()) return WaqfGapKind.NONE

    val hasBaseLetter = token.any { isArabicBaseLetter(it) }
    if (!hasBaseLetter) {
      // Check (a): Standalone Waqf token
      var waqfCount = 0
      var hasWideOrCompound = false
      for (ch in token) {
        when {
          isCoreWaqfMark(ch) -> {
            waqfCount++
            if (isWideCoreWaqfMark(ch)) hasWideOrCompound = true
          }
          isPuaChar(ch) -> {
            waqfCount++
            hasWideOrCompound = true
          }
          isPauseModifier(ch) -> {
            hasWideOrCompound = true
          }
        }
      }
      if (waqfCount == 0) return WaqfGapKind.NONE
      return if (hasWideOrCompound || waqfCount >= 2) WaqfGapKind.WIDE else WaqfGapKind.SINGLE
    }

    // Check (b): Word-attached trailing Waqf (scan backwards from end of token)
    var idx = token.lastIndex
    while (idx >= 0 && isInvisibleFormatChar(token[idx])) {
      idx--
    }
    var waqfCount = 0
    var modifierCount = 0
    var hasWideOrPua = false
    while (idx >= 0) {
      val ch = token[idx]
      when {
        isInvisibleFormatChar(ch) -> idx--
        isPauseModifier(ch) -> {
          modifierCount++
          idx--
        }
        isCoreWaqfMark(ch) -> {
          waqfCount++
          if (isWideCoreWaqfMark(ch)) hasWideOrPua = true
          idx--
        }
        isPuaChar(ch) -> {
          waqfCount++
          hasWideOrPua = true
          idx--
        }
        else -> break
      }
    }

    if (waqfCount == 0) return WaqfGapKind.NONE
    return if (hasWideOrPua || waqfCount >= 2 || modifierCount > 0) {
      WaqfGapKind.WIDE
    } else {
      WaqfGapKind.SINGLE
    }
  }

  private fun tokenize(rawText: String): List<String> =
    rawText.trim().split(WHITESPACE_SPLIT_REGEX).filter { it.isNotEmpty() }

  /**
   * Formats ANY Indo-Pak Mushaf verse string for Jetpack Compose `Text(..., inlineContent = ...)`:
   * - Preserves every Arabic letter and Waqf mark verbatim.
   * - Inserts `1.25.em` (wide/compound) or `0.90.em` (single) `inlineContent` spacers immediately
   *   after every detected Waqf mark and before the space + next word.
   * - Suppresses the fallback gold `(${verseNumber})` badge whenever a built-in end-of-ayah
   *   medallion is present, inserting only a `0.30.em` breathing spacer before the medallion.
   * - Records exact [TokenDisplayRange]s in the resulting [AnnotatedString] so word-tap and
   *   active-word highlighting remain 100% character-accurate across inline spacers.
   */
  fun formatForCompose(
    rawText: String,
    fallbackVerseEndNumber: String? = null,
    fallbackBadgeFontSize: TextUnit = 10.sp,
    fallbackBadgeColor: Color = Color.Unspecified,
    activeWordRangeHighlight: ((List<TokenDisplayRange>) -> IntRange?)? = null,
    activeWordHighlightStyle: SpanStyle? = null
  ): FormattedIndoPakMushaf {
    val tokens = tokenize(rawText)
    if (tokens.isEmpty()) {
      return FormattedIndoPakMushaf(
        annotatedString = AnnotatedString(rawText),
        inlineContent = inlineContentMap,
        hasBuiltInMedallion = false,
        tokenRanges = emptyList()
      )
    }

    val lastToken = tokens.last()
    val lastIsStandaloneMedallion = isStandaloneEndMedallionToken(lastToken)
    val attachedMedallionStart = if (!lastIsStandaloneMedallion) {
      findAttachedTrailingMedallionStart(lastToken)
    } else {
      -1
    }
    val hasBuiltInMedallion = lastIsStandaloneMedallion ||
      attachedMedallionStart >= 0 ||
      hasBuiltInEndMedallion(rawText)

    val tokenRanges = ArrayList<TokenDisplayRange>(tokens.size)

    val baseAnnotated = buildAnnotatedString {
      for (i in tokens.indices) {
        val token = tokens[i]
        val isFinalToken = i == tokens.lastIndex

        if (isFinalToken && lastIsStandaloneMedallion) {
          // Final standalone built-in medallion: never treat as Waqf;
          // breathing spacer was placed right before it.
          val start = length
          append(token)
          tokenRanges.add(TokenDisplayRange(token, start until length))
          continue
        }

        if (isFinalToken && attachedMedallionStart > 0) {
          // Final word has built-in medallion attached directly with no space:
          // preserve 100% of characters and place 0.30.em breathing spacer before the medallion.
          val wordPrefix = token.substring(0, attachedMedallionStart)
          val medallionSuffix = token.substring(attachedMedallionStart)
          val prefixStart = length
          append(wordPrefix)
          tokenRanges.add(TokenDisplayRange(wordPrefix, prefixStart until length))

          val prefixGap = detectWaqfGap(wordPrefix)
          if (prefixGap.inlineId != null) {
            appendInlineContent(prefixGap.inlineId, INLINE_ALT_TEXT)
          }
          appendInlineContent(INLINE_GAP_MEDALLION_ID, INLINE_ALT_TEXT)
          append(medallionSuffix)
          continue
        }

        val start = length
        append(token)
        tokenRanges.add(TokenDisplayRange(token, start until length))

        val gap = detectWaqfGap(token)
        val hasFollowingContent = !isFinalToken || (!hasBuiltInMedallion && fallbackVerseEndNumber != null)
        if (hasFollowingContent && gap.inlineId != null) {
          // Insert proportional visual gap IMMEDIATELY AFTER the Waqf mark (BEFORE space + next word)
          appendInlineContent(gap.inlineId, INLINE_ALT_TEXT)
        }

        if (!isFinalToken) {
          val nextIsStandaloneMedallion = (i + 1 == tokens.lastIndex) && lastIsStandaloneMedallion
          if (nextIsStandaloneMedallion) {
            // Small 0.30.em breathing spacer before built-in end-of-ayah medallion (prevents orphan wrap)
            appendInlineContent(INLINE_GAP_MEDALLION_ID, INLINE_ALT_TEXT)
          } else {
            append(" ")
          }
        }
      }

      // Only show fallback (${verseNumber}) badge if this verse has NO built-in medallion
      if (!hasBuiltInMedallion && !fallbackVerseEndNumber.isNullOrEmpty()) {
        append("\u2009\u00A0\u2009")
        withStyle(
          SpanStyle(
            fontFamily = FontFamily.SansSerif,
            fontSize = fallbackBadgeFontSize,
            fontWeight = FontWeight.SemiBold,
            color = fallbackBadgeColor
          )
        ) {
          append("\u2066$fallbackVerseEndNumber\u2069")
        }
      }
    }

    val finalAnnotated = if (activeWordRangeHighlight != null && activeWordHighlightStyle != null) {
      val highlightRange = activeWordRangeHighlight(tokenRanges)
      if (highlightRange != null && highlightRange.first >= 0 && highlightRange.last < baseAnnotated.length) {
        buildAnnotatedString {
          append(baseAnnotated)
          addStyle(
            style = activeWordHighlightStyle,
            start = highlightRange.first,
            end = highlightRange.last + 1
          )
        }
      } else {
        baseAnnotated
      }
    } else {
      baseAnnotated
    }

    return FormattedIndoPakMushaf(
      annotatedString = finalAnnotated,
      inlineContent = inlineContentMap,
      hasBuiltInMedallion = hasBuiltInMedallion,
      tokenRanges = tokenRanges
    )
  }

  /**
   * Formats a single Indo-Pak word token on a justified Mushaf page line (`MushafPageCanvas`),
   * preserving any optional Tajweed [AnnotatedString] spans and appending the exact Waqf inline
   * spacer (`1.25.em` or `0.90.em`) when the token carries a mid-verse Waqf mark.
   */
  fun formatMushafLineToken(
    rawTokenText: String,
    coloredToken: AnnotatedString? = null
  ): AnnotatedString {
    val gap = detectWaqfGap(rawTokenText)
    if (gap.inlineId == null) {
      return coloredToken ?: AnnotatedString(rawTokenText)
    }
    return buildAnnotatedString {
      if (coloredToken != null) {
        append(coloredToken)
      } else {
        append(rawTokenText)
      }
      appendInlineContent(gap.inlineId, INLINE_ALT_TEXT)
    }
  }
}
