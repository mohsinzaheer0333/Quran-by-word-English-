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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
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

private val TafseerInnerBoxShape = RoundedCornerShape(7.dp)
private val ClosePillShape = RoundedCornerShape(4.dp)
private val DashedBorderEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 7f), 0f)
private val Style4EGold = Color(0xFFB6862C)

/**
 * Full Translation Section directly below `wbw-grid`:
 * - Separated by a `1.dp` top divider
 * - Selected translator's name (`10.5.sp` gold)
 * - Language-authentic typography scaled by `pageScale`:
 *   * English (LTR): `Merriweather` (`13.5.sp * pageScale`)
 *   * Urdu (RTL): `Jameel Noori Nastaleeq` (`LocalUrduFontFamily`, `Noto Nastaliq Urdu` fallback, `16.5.sp * pageScale`, `1.9x` line-height)
 *   * Arabic (RTL): `Noto Naskh Arabic` (`16.5.sp * pageScale`, line-height `1.85`)
 */
@Composable
fun TranslationSection(
  translation: String,
  pageScale: Float = 1.0f,
  label: String = "Saheeh International",
  language: ReaderTextLanguage = ReaderTextLanguage.ENGLISH,
  isUsingFallbackEnglish: Boolean = false,
  isLoading: Boolean = false,
  modifier: Modifier = Modifier
) {
  val noorColors = LocalNoorColors.current
  val urduFontFamily = LocalUrduFontFamily.current
  val effectiveScale = pageScale.coerceIn(0.80f, 1.35f)
  val cleanTranslation = QuranRepositoryImpl.stripTranslationFootnotes(translation)

  val effectiveLanguage = if (isUsingFallbackEnglish) ReaderTextLanguage.ENGLISH else language
  val isRtl = effectiveLanguage.isRtl
  val isUrdu = effectiveLanguage == ReaderTextLanguage.URDU
  val fontFamily = when (effectiveLanguage) {
    ReaderTextLanguage.URDU -> urduFontFamily
    ReaderTextLanguage.ARABIC -> NotoNaskhArabicFontFamily
    ReaderTextLanguage.ENGLISH -> MerriweatherFontFamily
  }
  val textSizeSp = when (effectiveLanguage) {
    ReaderTextLanguage.URDU -> 16.5f * effectiveScale
    ReaderTextLanguage.ARABIC -> 16.5f * effectiveScale
    ReaderTextLanguage.ENGLISH -> 13.5f * effectiveScale
  }
  val lineHeightSp = when (effectiveLanguage) {
    ReaderTextLanguage.URDU -> UrduFontManager.urduLineHeightSp(textSizeSp)
    ReaderTextLanguage.ARABIC -> textSizeSp * 1.85f
    ReaderTextLanguage.ENGLISH -> textSizeSp * 1.62f
  }
  val goldColor = if (noorColors.isDark) noorColors.primaryGold else Style4EGold
  val isUrduLabel = !isUsingFallbackEnglish && language == ReaderTextLanguage.URDU
  val labelSizeSp = if (isUrduLabel) 13f else 10.5f
  val labelLineHeightSp = if (isUrduLabel) UrduFontManager.urduLineHeightSp(labelSizeSp) else 15f

  CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
    Column(modifier = modifier.fillMaxWidth()) {
      // `1.dp` top divider
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(1.dp)
          .background(noorColors.cardBorder)
      )

      Spacer(modifier = Modifier.height(8.dp))

      // Selected translator's name (`10.5.sp` / Urdu `13.sp` gold) + smooth loading indicator while fetching
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        CompositionLocalProvider(
          LocalLayoutDirection provides if (isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
        ) {
          Text(
            text = label,
            fontFamily = when {
              isUsingFallbackEnglish -> FontFamily.SansSerif
              language == ReaderTextLanguage.URDU -> urduFontFamily
              language == ReaderTextLanguage.ARABIC -> NotoNaskhArabicFontFamily
              else -> FontFamily.SansSerif
            },
            fontSize = labelSizeSp.sp,
            lineHeight = labelLineHeightSp.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = if (isRtl) 0.sp else 0.2.sp,
            color = goldColor,
            style = if (isUrduLabel) LocalTextStyle.current.copy(platformStyle = UrduPlatformTextStyle) else LocalTextStyle.current,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
            textAlign = if (isRtl) TextAlign.Right else TextAlign.Left
          )
        }

        if (isLoading) {
          CircularProgressIndicator(
            strokeWidth = 1.6.dp,
            color = goldColor,
            modifier = Modifier
              .padding(start = 6.dp)
              .size(11.dp)
          )
        }
      }

      Spacer(modifier = Modifier.height(4.dp))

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
          style = if (isUrdu) LocalTextStyle.current.copy(platformStyle = UrduPlatformTextStyle) else LocalTextStyle.current,
          modifier = Modifier.fillMaxWidth()
        )
      }
    }
  }
}

/**
 * Expandable Per-Ayah Tafseer Drawer at the bottom of the Ayah card:
 * - Smoothly expands a dashed-border section showing Tafsir title & author (`11.5.sp`) + `Close ✕`
 * - Renders Tafsir text inside a subtle rounded box in `Merriweather` (English LTR),
 *   `Jameel Noori Nastaleeq` (`LocalUrduFontFamily`, `Noto Nastaliq Urdu` fallback, Urdu RTL, `1.9x` line-height),
 *   or `Noto Naskh Arabic` (Arabic RTL), scaled by `pageScale`.
 */
@Composable
fun TafseerSection(
  visible: Boolean,
  bookName: String,
  bookAuthor: String,
  tafseerText: String?,
  isLoading: Boolean,
  pageScale: Float = 1.0f,
  language: ReaderTextLanguage = ReaderTextLanguage.ENGLISH,
  onClose: () -> Unit,
  verseTag: String = "",
  modifier: Modifier = Modifier
) {
  val noorColors = LocalNoorColors.current
  val urduFontFamily = LocalUrduFontFamily.current
  val goldColor = if (noorColors.isDark) noorColors.primaryGold else Style4EGold
  val accentColor = if (noorColors.isDark) noorColors.primaryGold else Color(0xFF7A5410)
  val dashColor = goldColor.copy(alpha = if (noorColors.isDark) 0.45f else 0.48f)
  val effectiveScale = pageScale.coerceIn(0.80f, 1.35f)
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
    ReaderTextLanguage.URDU -> 16.5f * effectiveScale
    ReaderTextLanguage.ARABIC -> 16.5f * effectiveScale
    ReaderTextLanguage.ENGLISH -> 13.5f * effectiveScale
  }
  val bodyLineHeightSp = when (renderLanguage) {
    ReaderTextLanguage.URDU -> UrduFontManager.urduLineHeightSp(bodySizeSp)
    ReaderTextLanguage.ARABIC -> bodySizeSp * 1.88f
    ReaderTextLanguage.ENGLISH -> bodySizeSp * 1.64f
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
          .padding(top = 10.dp)
          .drawBehind {
            val strokePx = 1.dp.toPx()
            val radiusPx = 8.dp.toPx()
            drawRoundRect(
              color = dashColor,
              topLeft = Offset(strokePx / 2f, strokePx / 2f),
              size = size.copy(
                width = (size.width - strokePx).coerceAtLeast(0f),
                height = (size.height - strokePx).coerceAtLeast(0f)
              ),
              cornerRadius = CornerRadius(radiusPx, radiusPx),
              style = Stroke(width = strokePx, pathEffect = DashedBorderEffect)
            )
          }
          .padding(10.dp)
          .testTag("ayah_tafseer_drawer_$verseTag")
      ) {
        // Drawer Header: Tafsir Title & Author (`11.5.sp`) + `Close ✕` Button
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          val headerSizeSp = if (isHeaderUrdu) 13.5f else 11.5f
          val headerLineHeightSp = when (language) {
            ReaderTextLanguage.URDU -> UrduFontManager.urduLineHeightSp(headerSizeSp)
            ReaderTextLanguage.ARABIC -> headerSizeSp * 1.55f
            ReaderTextLanguage.ENGLISH -> 15.5f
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
              fontWeight = FontWeight.SemiBold,
              color = accentColor,
              textAlign = if (language.isRtl) TextAlign.Right else TextAlign.Left,
              style = if (isHeaderUrdu) LocalTextStyle.current.copy(platformStyle = UrduPlatformTextStyle) else LocalTextStyle.current,
              maxLines = 2,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier
                .weight(1f)
                .padding(end = 8.dp)
            )
          }

          Row(
            modifier = Modifier
              .height(22.dp)
              .clip(ClosePillShape)
              .background(noorColors.homeSubtleSurface)
              .border(1.dp, noorColors.cardBorder, ClosePillShape)
              .clickable(onClick = onClose)
              .padding(horizontal = 6.dp)
              .testTag("ayah_tafseer_close_$verseTag"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp)
          ) {
            Text(
              text = "Close",
              fontFamily = FontFamily.SansSerif,
              fontSize = 10.5.sp,
              fontWeight = FontWeight.Medium,
              color = noorColors.mutedText
            )
            Icon(
              imageVector = Icons.Default.Close,
              contentDescription = "Close Tafseer",
              tint = noorColors.mutedText,
              modifier = Modifier.size(11.dp)
            )
          }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Subtle Rounded Box containing Tafsir text
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .clip(TafseerInnerBoxShape)
            .background(noorColors.homeSubtleSurface)
            .border(1.dp, noorColors.cardBorder.copy(alpha = 0.7f), TafseerInnerBoxShape)
            .padding(horizontal = 11.dp, vertical = 10.dp)
        ) {
          if (isLoading && !hasContent) {
            CompositionLocalProvider(
              LocalLayoutDirection provides if (isHeaderUrdu) LayoutDirection.Rtl else LayoutDirection.Ltr
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
              ) {
                CircularProgressIndicator(
                  strokeWidth = 1.8.dp,
                  color = goldColor,
                  modifier = Modifier.size(14.dp)
                )
                Text(
                  text = if (isHeaderUrdu) "لوڈ ہو رہا ہے: $bookName..." else "Loading $bookName...",
                  fontFamily = if (isHeaderUrdu) urduFontFamily else FontFamily.SansSerif,
                  fontSize = if (isHeaderUrdu) 13.sp else 12.sp,
                  lineHeight = if (isHeaderUrdu) UrduFontManager.urduLineHeightSp(13f).sp else 16.sp,
                  textAlign = if (isHeaderUrdu) TextAlign.Right else TextAlign.Left,
                  style = if (isHeaderUrdu) LocalTextStyle.current.copy(platformStyle = UrduPlatformTextStyle) else LocalTextStyle.current,
                  color = noorColors.mutedText
                )
              }
            }
          } else {
            val bodyText = if (hasContent) {
              tafseerText!!
            } else {
              "Commentary for this verse is unavailable offline. Connect to load $bookName."
            }

            CompositionLocalProvider(
              LocalLayoutDirection provides if (renderRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
            ) {
              Text(
                text = bodyText,
                fontFamily = bodyFont,
                fontSize = bodySizeSp.sp,
                fontWeight = FontWeight.Normal,
                lineHeight = bodyLineHeightSp.sp,
                color = if (hasContent) MaterialTheme.colorScheme.onSurface else noorColors.mutedText,
                textAlign = if (renderRtl) TextAlign.Right else TextAlign.Left,
                style = if (isBodyUrdu) LocalTextStyle.current.copy(platformStyle = UrduPlatformTextStyle) else LocalTextStyle.current,
                modifier = Modifier.fillMaxWidth()
              )
            }
          }
        }
      }
    }
  }
}
