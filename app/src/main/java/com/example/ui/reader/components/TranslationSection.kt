package com.example.ui.reader.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.repository.QuranRepositoryImpl
import com.example.ui.reader.ReaderTextLanguage
import com.example.ui.theme.LocalNoorColors
import com.example.ui.theme.LocalUrduFontFamily
import com.example.ui.theme.MerriweatherFontFamily
import com.example.ui.theme.NotoNaskhArabicFontFamily
import com.example.ui.theme.UrduFontManager
import com.example.ui.theme.UrduPlatformTextStyle

private val TafseerDrawerShape = RoundedCornerShape(8.dp)
private val ClosePillShape = RoundedCornerShape(5.dp)
private val OfflineNoticeShape = RoundedCornerShape(7.dp)
private val Style4EGold = Color(0xFFB08538)

/**
 * Exact Translation Section (`.tr-meta` + `.tr-txt`) directly below `wbw-grid`:
 * - Top divider `1.dp` (`--line`), top padding `(6 + 5 * s).dp`
 * - Very small, softly faded translator name (`.tr-meta`):
 *   * English: `8.5.sp` Regular, `--muted` alpha `0.48f`, `3.dp` bottom spacing
 *   * Urdu: `Noto Nastaliq Urdu`, `9.sp` Regular, `1.65x`, RTL right-aligned, `--muted` alpha `0.46f`, `3.dp` bottom spacing
 *   * Arabic: `Noto Naskh Arabic`, `9.5.sp` Regular, RTL right-aligned, `--muted` alpha `0.48f`, `3.dp` bottom spacing
 * - Translation body text (`.tr-txt`):
 *   * English: `Merriweather` Regular, `(13 * s).sp`, `1.7x`
 *   * Urdu: `Noto Nastaliq Urdu` Regular, `(14.5 * s).sp`, `2.35x`, RTL right-aligned
 *   * Arabic: `Noto Naskh Arabic` Regular, `(15 * s).sp`, `1.95x`, RTL right-aligned
 */
@Composable
fun TranslationSection(
  translation: String,
  pageScale: Float = 0.80f,
  translationScale: Float = 1.0f,
  label: String = "Saheeh International",
  language: ReaderTextLanguage = ReaderTextLanguage.ENGLISH,
  isUsingFallbackEnglish: Boolean = false,
  isLoading: Boolean = false,
  offlineErrorMessage: String? = null,
  onRetryTranslation: (() -> Unit)? = null,
  modifier: Modifier = Modifier
) {
  val noorColors = LocalNoorColors.current
  val urduFontFamily = LocalUrduFontFamily.current
  val s = pageScale.coerceIn(0.50f, 1.15f)
  val trScale = translationScale.coerceIn(0.80f, 1.30f)
  val cleanTranslation = remember(translation) {
    if (!translation.contains('<')) translation else QuranRepositoryImpl.stripTranslationFootnotes(translation)
  }

  val effectiveLanguage = if (isUsingFallbackEnglish) ReaderTextLanguage.ENGLISH else language
  val isRtl = effectiveLanguage.isRtl
  val isUrdu = effectiveLanguage == ReaderTextLanguage.URDU
  val fontFamily = when (effectiveLanguage) {
    ReaderTextLanguage.URDU -> urduFontFamily
    ReaderTextLanguage.ARABIC -> NotoNaskhArabicFontFamily
    ReaderTextLanguage.ENGLISH -> MerriweatherFontFamily
  }
  val textSizeSp = when (effectiveLanguage) {
    ReaderTextLanguage.URDU -> 14.5f * s * trScale
    ReaderTextLanguage.ARABIC -> 15f * s * trScale
    ReaderTextLanguage.ENGLISH -> 13f * s * trScale
  }
  val lineHeightSp = when (effectiveLanguage) {
    ReaderTextLanguage.URDU -> textSizeSp * 2.35f
    ReaderTextLanguage.ARABIC -> textSizeSp * 1.95f
    ReaderTextLanguage.ENGLISH -> textSizeSp * 1.7f
  }

  val goldColor = if (noorColors.isDark) noorColors.primaryGold else Style4EGold
  val isUrduLabel = language == ReaderTextLanguage.URDU || UrduFontManager.containsUrduCharacters(label)
  val isArabicLabel = !isUrduLabel && !isUsingFallbackEnglish && language == ReaderTextLanguage.ARABIC
  val isRtlLabel = isUrduLabel || isArabicLabel

  val labelFontFamily = when {
    isUrduLabel -> urduFontFamily
    isArabicLabel -> NotoNaskhArabicFontFamily
    else -> FontFamily.SansSerif
  }
  val labelSizeSp = when {
    isUrduLabel -> 9f
    isArabicLabel -> 9.5f
    else -> 8.5f
  }
  val labelLineHeightSp = when {
    isUrduLabel -> labelSizeSp * 1.65f
    isArabicLabel -> labelSizeSp * 1.45f
    else -> 11.5f
  }
  val labelAlpha = if (isUrduLabel) 0.46f else 0.48f
  val labelColor = remember(noorColors.mutedText, labelAlpha) {
    noorColors.mutedText.copy(alpha = labelAlpha)
  }
  val baseTextStyle = LocalTextStyle.current
  val urduTextStyle = remember(baseTextStyle) {
    baseTextStyle.copy(platformStyle = UrduPlatformTextStyle)
  }

  CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
    Column(modifier = modifier.fillMaxWidth()) {
      // `1.dp` top divider (`--line`)
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(1.dp)
          .background(noorColors.cardBorder)
      )

      // Top padding `(6 + 5 * s).dp`
      Spacer(modifier = Modifier.height((6f + 5f * s).dp))

      // Subtle / semi-invisible translator book name (`.tr-meta`) + loading spinner if fetching
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        CompositionLocalProvider(
          LocalLayoutDirection provides if (isRtlLabel) LayoutDirection.Rtl else LayoutDirection.Ltr
        ) {
          Text(
            text = label,
            fontFamily = labelFontFamily,
            fontSize = labelSizeSp.sp,
            lineHeight = labelLineHeightSp.sp,
            fontWeight = FontWeight.Normal,
            color = labelColor,
            style = if (isUrduLabel) urduTextStyle else baseTextStyle,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
            textAlign = if (isRtlLabel) TextAlign.Right else TextAlign.Left
          )
        }

        if (isLoading) {
          CircularProgressIndicator(
            strokeWidth = 1.5.dp,
            color = goldColor,
            modifier = Modifier
              .padding(start = 6.dp)
              .size(10.dp)
          )
        }
      }

      // Bottom spacing `3.dp`
      Spacer(modifier = Modifier.height(3.dp))

      if (!offlineErrorMessage.isNullOrBlank() && !isLoading) {
        OfflineRetryNotice(
          message = offlineErrorMessage,
          language = language,
          onRetry = onRetryTranslation,
          testTag = "translation_offline_retry_button"
        )
        Spacer(modifier = Modifier.height(6.dp))
      }

      // Translation body text (`.tr-txt`)
      CompositionLocalProvider(
        LocalLayoutDirection provides if (isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
      ) {
        Text(
          text = cleanTranslation,
          fontFamily = fontFamily,
          fontSize = textSizeSp.sp,
          fontWeight = FontWeight.Normal,
          lineHeight = lineHeightSp.sp,
          color = MaterialTheme.colorScheme.onSurface,
          textAlign = if (isRtl) TextAlign.Right else TextAlign.Left,
          style = if (isUrdu) urduTextStyle else baseTextStyle,
          modifier = Modifier.fillMaxWidth()
        )
      }
    }
  }
}

/**
 * Exact Expanded Tafseer Drawer (`.taf-drawer`):
 * - Top margin `7.dp`, background `--tint`, `1.dp` border `--line`, `8.dp` radius, padding `8.dp x 10.dp`
 * - Drawer header (`.td-h`): bottom padding `4.dp`, `1.dp` divider `--line`, bottom margin `4.dp`,
 *   `9.5.sp` Medium gold Tafseer name on left + `20.dp x 20.dp` close button (`5.dp` radius) on right
 * - Drawer body (`.td-b`):
 *   * English: `Merriweather` `(12 * s).sp`, `1.72x`
 *   * Urdu: `Noto Nastaliq Urdu` `(13 * s).sp`, `2.35x`, RTL
 *   * Arabic: `Noto Naskh Arabic` `(13.5 * s).sp`, `1.9x`, RTL
 */
@Composable
fun TafseerSection(
  visible: Boolean,
  bookName: String,
  bookAuthor: String,
  tafseerText: String?,
  isLoading: Boolean,
  pageScale: Float = 0.80f,
  language: ReaderTextLanguage = ReaderTextLanguage.ENGLISH,
  onClose: () -> Unit,
  onRetry: (() -> Unit)? = null,
  verseTag: String = "",
  modifier: Modifier = Modifier
) {
  // Fast-path: never allocate AnimatedVisibility transition state on collapsed scrolling cards
  var everExpanded by remember { mutableStateOf(visible) }
  if (visible && !everExpanded) {
    everExpanded = true
  }
  if (!everExpanded) return

  val noorColors = LocalNoorColors.current
  val urduFontFamily = LocalUrduFontFamily.current
  val goldColor = if (noorColors.isDark) noorColors.primaryGold else Style4EGold
  val s = pageScale.coerceIn(0.50f, 1.15f)
  val hasContent = !tafseerText.isNullOrBlank()
  val renderLanguage = if (hasContent) language else ReaderTextLanguage.ENGLISH
  val renderRtl = renderLanguage.isRtl
  val isHeaderUrdu = language == ReaderTextLanguage.URDU
  val isBodyUrdu = renderLanguage == ReaderTextLanguage.URDU

  val bodyFont = when (renderLanguage) {
    ReaderTextLanguage.URDU -> urduFontFamily
    ReaderTextLanguage.ARABIC -> NotoNaskhArabicFontFamily
    ReaderTextLanguage.ENGLISH -> MerriweatherFontFamily
  }
  val bodySizeSp = when (renderLanguage) {
    ReaderTextLanguage.URDU -> 13f * s
    ReaderTextLanguage.ARABIC -> 13.5f * s
    ReaderTextLanguage.ENGLISH -> 12f * s
  }
  val bodyLineHeightSp = when (renderLanguage) {
    ReaderTextLanguage.URDU -> bodySizeSp * 2.35f
    ReaderTextLanguage.ARABIC -> bodySizeSp * 1.9f
    ReaderTextLanguage.ENGLISH -> bodySizeSp * 1.72f
  }

  AnimatedVisibility(
    visible = visible,
    enter = expandVertically(animationSpec = tween(220)) + fadeIn(animationSpec = tween(180)),
    exit = shrinkVertically(animationSpec = tween(190)) + fadeOut(animationSpec = tween(140)),
    modifier = modifier.fillMaxWidth()
  ) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(top = 7.dp)
          .clip(TafseerDrawerShape)
          .background(noorColors.fullAyahBoxBackground)
          .border(1.dp, noorColors.cardBorder, TafseerDrawerShape)
          .padding(vertical = 8.dp, horizontal = 10.dp)
          .testTag("ayah_tafseer_drawer_$verseTag")
      ) {
        // Drawer Header (`.td-h`): bottom padding `4.dp`, `1.dp` divider `--line`, bottom margin `4.dp`
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 4.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          val headerSizeSp = 9.5f
          val headerLineHeightSp = when (language) {
            ReaderTextLanguage.URDU -> headerSizeSp * 1.95f
            ReaderTextLanguage.ARABIC -> headerSizeSp * 1.55f
            ReaderTextLanguage.ENGLISH -> 13f
          }
          CompositionLocalProvider(
            LocalLayoutDirection provides if (language.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
          ) {
            Text(
              text = if (bookAuthor.isNotBlank()) "$bookName — $bookAuthor" else bookName,
              fontFamily = when (language) {
                ReaderTextLanguage.URDU -> urduFontFamily
                ReaderTextLanguage.ARABIC -> NotoNaskhArabicFontFamily
                ReaderTextLanguage.ENGLISH -> FontFamily.SansSerif
              },
              fontSize = headerSizeSp.sp,
              lineHeight = headerLineHeightSp.sp,
              fontWeight = FontWeight.Medium,
              color = goldColor,
              textAlign = if (language.isRtl) TextAlign.Right else TextAlign.Left,
              style = if (isHeaderUrdu) LocalTextStyle.current.copy(platformStyle = UrduPlatformTextStyle) else LocalTextStyle.current,
              maxLines = 2,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier
                .weight(1f)
                .padding(end = 8.dp)
            )
          }

          Box(
            modifier = Modifier
              .size(20.dp)
              .clip(ClosePillShape)
              .background(MaterialTheme.colorScheme.surface)
              .border(1.dp, noorColors.cardBorder, ClosePillShape)
              .clickable(onClick = onClose)
              .testTag("ayah_tafseer_close_$verseTag"),
            contentAlignment = Alignment.Center
          ) {
            Icon(
              imageVector = Icons.Default.Close,
              contentDescription = "Close Tafseer",
              tint = noorColors.mutedText,
              modifier = Modifier.size(12.dp)
            )
          }
        }

        // `1.dp` bottom divider `--line` + `4.dp` bottom margin
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(noorColors.cardBorder)
        )
        Spacer(modifier = Modifier.height(4.dp))

        // Drawer Body (`.td-b`)
        if (isLoading && !hasContent) {
          CompositionLocalProvider(
            LocalLayoutDirection provides if (isHeaderUrdu) LayoutDirection.Rtl else LayoutDirection.Ltr
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              CircularProgressIndicator(
                strokeWidth = 1.6.dp,
                color = goldColor,
                modifier = Modifier.size(13.dp)
              )
              Text(
                text = if (isHeaderUrdu) "لوڈ ہو رہا ہے: $bookName..." else "Loading $bookName...",
                fontFamily = if (isHeaderUrdu) urduFontFamily else FontFamily.SansSerif,
                fontSize = if (isHeaderUrdu) 12.sp else 11.sp,
                lineHeight = if (isHeaderUrdu) (12f * 2.1f).sp else 15.sp,
                textAlign = if (isHeaderUrdu) TextAlign.Right else TextAlign.Left,
                style = if (isHeaderUrdu) LocalTextStyle.current.copy(platformStyle = UrduPlatformTextStyle) else LocalTextStyle.current,
                color = noorColors.mutedText
              )
            }
          }
        } else if (hasContent) {
          CompositionLocalProvider(
            LocalLayoutDirection provides if (renderRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
          ) {
            Text(
              text = tafseerText!!,
              fontFamily = bodyFont,
              fontSize = bodySizeSp.sp,
              fontWeight = FontWeight.Normal,
              lineHeight = bodyLineHeightSp.sp,
              color = MaterialTheme.colorScheme.onSurface,
              textAlign = if (renderRtl) TextAlign.Right else TextAlign.Left,
              style = if (isBodyUrdu) LocalTextStyle.current.copy(platformStyle = UrduPlatformTextStyle) else LocalTextStyle.current,
              modifier = Modifier.fillMaxWidth()
            )
          }
        } else {
          val politeMessage = when (language) {
            ReaderTextLanguage.URDU -> "آپ آف لائن ہیں اور یہ تفسیر محفوظ نہیں ہے۔ $bookName لوڈ کرنے کے لیے انٹرنیٹ سے منسلک ہو کر دوبارہ کوشش کریں۔"
            ReaderTextLanguage.ARABIC -> "أنت غير متصل بالإنترنت وهذا التفسير غير محفوظ بعد. يرجى الاتصال لإعادة تحميل $bookName."
            ReaderTextLanguage.ENGLISH -> "You're offline and this commentary isn't cached yet. Please connect to load $bookName."
          }
          OfflineRetryNotice(
            message = politeMessage,
            language = language,
            onRetry = onRetry,
            testTag = "tafseer_retry_button_$verseTag"
          )
        }
      }
    }
  }
}

@Composable
private fun OfflineRetryNotice(
  message: String,
  language: ReaderTextLanguage,
  onRetry: (() -> Unit)?,
  testTag: String
) {
  val noorColors = LocalNoorColors.current
  val urduFontFamily = LocalUrduFontFamily.current
  val goldColor = if (noorColors.isDark) noorColors.primaryGold else Style4EGold
  val isUrdu = language == ReaderTextLanguage.URDU
  val isRtl = language.isRtl

  Row(
    modifier = Modifier
      .fillMaxWidth()
      .clip(OfflineNoticeShape)
      .background(noorColors.homeSubtleSurface)
      .border(1.dp, goldColor.copy(alpha = 0.35f), OfflineNoticeShape)
      .padding(horizontal = 9.dp, vertical = 7.dp),
    horizontalArrangement = Arrangement.spacedBy(8.dp),
    verticalAlignment = Alignment.CenterVertically
  ) {
    CompositionLocalProvider(
      LocalLayoutDirection provides if (isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
    ) {
      val msgSize = if (isUrdu) 13f else 11.5f
      val msgLineHeight = when (language) {
        ReaderTextLanguage.URDU -> UrduFontManager.urduLineHeightSp(msgSize)
        ReaderTextLanguage.ARABIC -> msgSize * 1.6f
        ReaderTextLanguage.ENGLISH -> 16f
      }
      Text(
        text = message,
        fontFamily = when (language) {
          ReaderTextLanguage.URDU -> urduFontFamily
          ReaderTextLanguage.ARABIC -> NotoNaskhArabicFontFamily
          ReaderTextLanguage.ENGLISH -> FontFamily.SansSerif
        },
        fontSize = msgSize.sp,
        lineHeight = msgLineHeight.sp,
        color = noorColors.mutedText,
        textAlign = if (isRtl) TextAlign.Right else TextAlign.Left,
        style = if (isUrdu) LocalTextStyle.current.copy(platformStyle = UrduPlatformTextStyle) else LocalTextStyle.current,
        modifier = Modifier.weight(1f)
      )
    }

    if (onRetry != null) {
      Row(
        modifier = Modifier
          .minimumInteractiveComponentSize()
          .height(26.dp)
          .clip(ClosePillShape)
          .background(goldColor.copy(alpha = if (noorColors.isDark) 0.20f else 0.12f))
          .border(1.dp, goldColor.copy(alpha = 0.65f), ClosePillShape)
          .clickable(onClick = onRetry)
          .padding(horizontal = 8.dp)
          .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp)
      ) {
        Icon(
          imageVector = Icons.Default.Refresh,
          contentDescription = "Retry",
          tint = goldColor,
          modifier = Modifier.size(12.dp)
        )
        Text(
          text = "Retry",
          fontFamily = FontFamily.SansSerif,
          fontSize = 10.5.sp,
          fontWeight = FontWeight.SemiBold,
          color = if (noorColors.isDark) noorColors.lightGold else Color(0xFF7A5410),
          maxLines = 1
        )
      }
    }
  }
}
