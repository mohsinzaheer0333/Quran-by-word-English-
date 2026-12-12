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
import com.example.ui.theme.LocalNoorColors
import com.example.ui.theme.MerriweatherFontFamily
import com.example.ui.theme.NotoNaskhArabicFontFamily

private val TafseerInnerBoxShape = RoundedCornerShape(7.dp)
private val ClosePillShape = RoundedCornerShape(4.dp)
private val DashedBorderEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 7f), 0f)

/**
 * Full Translation Section separated by a `1.dp` top divider:
 * - Selected translator's name (`10.5.sp` gold)
 * - Translation text:
 *   * `Merriweather` (`13.5.sp * pageScale`, LTR) for English
 *   * `Noto Naskh Arabic` (`16.5.sp * pageScale`, RTL) for Urdu/Arabic
 * - All `<sup>` footnote tags stripped cleanly
 */
@Composable
fun TranslationSection(
  translation: String,
  pageScale: Float = 1.0f,
  label: String = "Saheeh International",
  isRtl: Boolean = false,
  modifier: Modifier = Modifier
) {
  val noorColors = LocalNoorColors.current
  val effectiveScale = pageScale.coerceIn(0.80f, 1.35f)
  val cleanTranslation = QuranRepositoryImpl.stripTranslationFootnotes(translation)

  val textSizeSp = if (isRtl) (16.5f * effectiveScale) else (13.5f * effectiveScale)
  val lineHeightSp = if (isRtl) (textSizeSp * 1.85f) else (textSizeSp * 1.62f)

  CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
    Column(modifier = modifier.fillMaxWidth()) {
      // `1.dp` top divider
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(1.dp)
          .background(noorColors.cardBorder)
      )

      Spacer(modifier = Modifier.height(9.dp))

      // Selected translator's name (`10.5.sp` gold)
      Text(
        text = label,
        fontFamily = FontFamily.SansSerif,
        fontSize = 10.5.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.25.sp,
        color = noorColors.primaryGold,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.fillMaxWidth(),
        textAlign = if (isRtl) TextAlign.Right else TextAlign.Left
      )

      Spacer(modifier = Modifier.height(4.dp))

      // Translation text (`Merriweather` 13.5.sp*pageScale LTR | `Noto Naskh Arabic` 16.5.sp*pageScale RTL)
      CompositionLocalProvider(
        LocalLayoutDirection provides if (isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
      ) {
        Text(
          text = cleanTranslation,
          fontFamily = if (isRtl) NotoNaskhArabicFontFamily else MerriweatherFontFamily,
          fontSize = textSizeSp.sp,
          fontWeight = FontWeight.Normal,
          lineHeight = lineHeightSp.sp,
          color = MaterialTheme.colorScheme.onSurface,
          textAlign = if (isRtl) TextAlign.Right else TextAlign.Left,
          modifier = Modifier.fillMaxWidth()
        )
      }
    }
  }
}

/**
 * Expandable Per-Ayah Tafseer Drawer:
 * - Smoothly expands a dashed-border section at the bottom of the Ayah card
 * - Header: Selected Tafsir title & author (`11.5.sp`) + `Close ✕` button
 * - Body: Subtle rounded box containing Tafsir text in `Merriweather` (LTR for English)
 *   or `Noto Naskh Arabic` (RTL for Arabic/Urdu), scaled dynamically by `pageScale`.
 */
@Composable
fun TafseerSection(
  visible: Boolean,
  bookName: String,
  bookAuthor: String,
  tafseerText: String?,
  isLoading: Boolean,
  pageScale: Float = 1.0f,
  isRtl: Boolean = false,
  onClose: () -> Unit,
  verseTag: String = "",
  modifier: Modifier = Modifier
) {
  val noorColors = LocalNoorColors.current
  val accentColor = if (noorColors.isDark) noorColors.primaryGold else noorColors.emeraldAccent
  val dashColor = accentColor.copy(alpha = if (noorColors.isDark) 0.45f else 0.40f)
  val effectiveScale = pageScale.coerceIn(0.80f, 1.35f)
  val hasContent = !tafseerText.isNullOrBlank()
  val renderRtl = isRtl && hasContent

  val bodySizeSp = if (renderRtl) (16.5f * effectiveScale) else (13.5f * effectiveScale)
  val bodyLineHeightSp = if (renderRtl) (bodySizeSp * 1.88f) else (bodySizeSp * 1.64f)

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
          Column(
            modifier = Modifier
              .weight(1f)
              .padding(end = 8.dp)
          ) {
            Text(
              text = if (bookAuthor.isNotBlank()) "$bookName — $bookAuthor" else bookName,
              fontFamily = FontFamily.SansSerif,
              fontSize = 11.5.sp,
              fontWeight = FontWeight.SemiBold,
              color = accentColor,
              maxLines = 2,
              overflow = TextOverflow.Ellipsis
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
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              CircularProgressIndicator(
                strokeWidth = 1.8.dp,
                color = accentColor,
                modifier = Modifier.size(14.dp)
              )
              Text(
                text = "Loading $bookName...",
                fontFamily = FontFamily.SansSerif,
                fontSize = 12.sp,
                color = noorColors.mutedText
              )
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
                fontFamily = if (renderRtl) NotoNaskhArabicFontFamily else MerriweatherFontFamily,
                fontSize = bodySizeSp.sp,
                fontWeight = FontWeight.Normal,
                lineHeight = bodyLineHeightSp.sp,
                color = if (hasContent) MaterialTheme.colorScheme.onSurface else noorColors.mutedText,
                textAlign = if (renderRtl) TextAlign.Right else TextAlign.Left,
                modifier = Modifier.fillMaxWidth()
              )
            }
          }
        }
      }
    }
  }
}
