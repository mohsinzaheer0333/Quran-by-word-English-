package com.example.ui.home.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.LastReadPosition
import com.example.model.MushafScript
import com.example.ui.theme.LocalNoorColors
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.quranFontFamily
import java.util.Locale
import kotlin.math.roundToInt

private val ContinueCardShape = RoundedCornerShape(20.dp)
private val AccentBarShape = RoundedCornerShape(999.dp)
private val ResumeOuterHaloShape = RoundedCornerShape(999.dp)
private val ResumePillShape = RoundedCornerShape(999.dp)

// Warm Bronze gradient tokens (preserved across all 6 themes)
private val BronzeLight = Color(0xFFD8B592)
private val BronzeDark = Color(0xFFA67B52)

// Light/Ivory warm porcelain & dark espresso palette
private val PorcelainTop = Color(0xFFFFFFFF)
private val PorcelainBottom = Color(0xFFFBF6EF)
private val PorcelainBorder = Color(0xFFE7DCCA)
private val EspressoTop = Color(0xFF4A2E1E)
private val EspressoBottom = Color(0xFF321C12)
private val EspressoInk = Color(0xFF2B1A10)
private val EspressoMuted = Color(0xFF7B6655)
private val BronzeEyebrowLight = Color(0xFF9C724A)

/**
 * Sleek 84.dp "Continue Reading" Card with Circular Progress Ring:
 * - Left floating vertical accent bar (3.5.dp width, 16.dp top/bottom margin, 8.dp start offset)
 *   with warm bronze gradient (#D8B592 -> #A67B52).
 * - 48.dp circular progress ring (3.4.dp stroke, rounded caps) showing real-time Surah reading %.
 * - Middle column: CONTINUE READING eyebrow (9.sp bold, 1.15.sp tracking), Surah English title (18.sp bold),
 *   and metadata ("Ayah X · Juz Y", 11.5.sp).
 * - Right side: Surah Arabic name (26.sp bold, adapting to Uthmani/Indo-Pak script) + compact 33.dp
 *   Resume pill button with subtle double-ring halo border.
 */
@Composable
fun ContinueReadingCard(
  lastRead: LastReadPosition,
  totalAyahsInSurah: Int = 7,
  mushafScript: MushafScript = MushafScript.UTHMANI,
  onContinueClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  val noorColors = LocalNoorColors.current
  val isDark = noorColors.isDark

  val safeTotal = totalAyahsInSurah.coerceAtLeast(1)
  val progressFraction = (lastRead.ayahNumber.toFloat() / safeTotal.toFloat()).coerceIn(0f, 1f)
  val progressPercent = (progressFraction * 100f).roundToInt().coerceIn(0, 100)

  val surfaceTop = if (isDark) MaterialTheme.colorScheme.surface else PorcelainTop
  val surfaceBottom = if (isDark) noorColors.innerCardBackground else PorcelainBottom
  val cardBorderColor = if (isDark) noorColors.cardBorder else PorcelainBorder
  val eyebrowColor = if (isDark) BronzeLight else BronzeEyebrowLight
  val titleColor = if (isDark) MaterialTheme.colorScheme.onSurface else EspressoInk
  val metaColor = if (isDark) noorColors.mutedText else EspressoMuted
  val arabicColor = if (isDark) noorColors.fullAyahArabicText else EspressoInk
  val ringTrackColor = if (isDark) BronzeLight.copy(alpha = 0.18f) else BronzeDark.copy(alpha = 0.16f)
  val ringPercentColor = if (isDark) MaterialTheme.colorScheme.onSurface else EspressoInk

  val buttonTopColor = if (isDark) noorColors.primaryGold else EspressoTop
  val buttonBottomColor = if (isDark) noorColors.translationAccentEnd else EspressoBottom
  val buttonTextColor = if (isDark) MaterialTheme.colorScheme.background else Color(0xFFFFFAF3)
  val haloOuterColor = if (isDark) noorColors.primaryGold.copy(alpha = 0.34f) else BronzeDark.copy(alpha = 0.34f)
  val haloInnerGapColor = if (isDark) MaterialTheme.colorScheme.surface else PorcelainBottom

  Box(
    modifier = modifier
      .fillMaxWidth()
      .height(84.dp)
      .clip(ContinueCardShape)
      .drawBehind {
        drawRect(
          brush = Brush.verticalGradient(
            colors = listOf(surfaceTop, surfaceBottom)
          )
        )
      }
      .border(
        width = 1.dp,
        color = cardBorderColor,
        shape = ContinueCardShape
      )
      .clickable(onClick = onContinueClick)
      .testTag("continue_reading_card")
  ) {
    // Left floating vertical accent bar (3.5.dp width, 16.dp top/bottom margin, 8.dp start offset)
    Box(
      modifier = Modifier
        .align(Alignment.CenterStart)
        .padding(start = 8.dp, top = 16.dp, bottom = 16.dp)
        .width(3.5.dp)
        .fillMaxHeight()
        .clip(AccentBarShape)
        .background(
          brush = Brush.verticalGradient(
            colors = listOf(BronzeLight, BronzeDark)
          )
        )
    )

    Row(
      modifier = Modifier
        .fillMaxWidth()
        .fillMaxHeight()
        .padding(start = 20.dp, end = 12.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      // 48.dp Circular Progress Ring (3.4.dp stroke, rounded caps, real-time Surah %)
      Box(
        modifier = Modifier
          .size(48.dp)
          .testTag("continue_reading_progress_ring"),
        contentAlignment = Alignment.Center
      ) {
        Canvas(modifier = Modifier.size(48.dp)) {
          val strokeWidthPx = 3.4.dp.toPx()
          val inset = strokeWidthPx / 2f
          val arcSize = Size(size.width - strokeWidthPx, size.height - strokeWidthPx)
          val arcTopLeft = Offset(inset, inset)

          // Subtle background track
          drawArc(
            color = ringTrackColor,
            startAngle = 0f,
            sweepAngle = 360f,
            useCenter = false,
            topLeft = arcTopLeft,
            size = arcSize,
            style = Stroke(width = strokeWidthPx, cap = StrokeCap.Round)
          )

          // Bronze gradient fill arc
          val sweep = (progressFraction * 360f).coerceAtLeast(if (progressPercent > 0) 6f else 0f)
          if (sweep > 0f) {
            drawArc(
              brush = Brush.linearGradient(
                colors = listOf(BronzeLight, BronzeDark),
                start = Offset(0f, 0f),
                end = Offset(size.width, size.height)
              ),
              startAngle = -90f,
              sweepAngle = sweep,
              useCenter = false,
              topLeft = arcTopLeft,
              size = arcSize,
              style = Stroke(width = strokeWidthPx, cap = StrokeCap.Round)
            )
          }
        }

        Text(
          text = String.format(Locale.US, "%d%%", progressPercent),
          fontFamily = androidx.compose.ui.text.font.FontFamily.SansSerif,
          fontSize = 11.5.sp,
          fontWeight = FontWeight.Bold,
          color = ringPercentColor,
          maxLines = 1
        )
      }

      Spacer(modifier = Modifier.width(11.dp))

      // Middle info column: eyebrow, Surah English title, metadata
      Column(
        modifier = Modifier
          .weight(1f)
          .padding(end = 6.dp),
        verticalArrangement = Arrangement.Center
      ) {
        Text(
          text = "CONTINUE READING",
          fontFamily = OutfitFontFamily,
          fontSize = 9.sp,
          fontWeight = FontWeight.Bold,
          letterSpacing = 1.15.sp,
          lineHeight = 11.sp,
          color = eyebrowColor,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )

        Spacer(modifier = Modifier.height(2.dp))

        Text(
          text = lastRead.surahNameEnglish,
          fontFamily = OutfitFontFamily,
          fontSize = 18.sp,
          fontWeight = FontWeight.Bold,
          lineHeight = 21.sp,
          color = titleColor,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )

        Spacer(modifier = Modifier.height(1.5.dp))

        Text(
          text = String.format(Locale.US, "Ayah %d · Juz %d", lastRead.ayahNumber, lastRead.juzNumber),
          fontFamily = androidx.compose.ui.text.font.FontFamily.SansSerif,
          fontSize = 11.5.sp,
          fontWeight = FontWeight.Medium,
          lineHeight = 14.sp,
          color = metaColor,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )
      }

      // Right side: Dynamic-script Surah Arabic name (26.sp) + Compact 33.dp Resume pill with double-ring halo
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        if (lastRead.surahNameArabic.isNotBlank()) {
          CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Text(
              text = lastRead.surahNameArabic,
              fontFamily = mushafScript.quranFontFamily(),
              fontSize = 26.sp,
              fontWeight = FontWeight.Bold,
              lineHeight = 32.sp,
              color = arabicColor,
              maxLines = 1,
              softWrap = false
            )
          }
        }

        // Double-ring halo border wrapping the compact 33.dp Resume pill
        Box(
          modifier = Modifier
            .clip(ResumeOuterHaloShape)
            .border(width = 1.dp, color = haloOuterColor, shape = ResumeOuterHaloShape)
            .background(haloInnerGapColor)
            .padding(2.dp)
        ) {
          Box(
            modifier = Modifier
              .height(33.dp)
              .clip(ResumePillShape)
              .background(
                brush = Brush.verticalGradient(
                  colors = listOf(buttonTopColor, buttonBottomColor)
                )
              )
              .border(
                width = 0.75.dp,
                color = if (isDark) Color.White.copy(alpha = 0.22f) else BronzeLight.copy(alpha = 0.35f),
                shape = ResumePillShape
              )
              .clickable(onClick = onContinueClick)
              .padding(horizontal = 13.dp)
              .testTag("continue_reading_resume_button"),
            contentAlignment = Alignment.Center
          ) {
            Text(
              text = "Resume",
              fontFamily = OutfitFontFamily,
              fontSize = 12.sp,
              fontWeight = FontWeight.Bold,
              color = buttonTextColor,
              maxLines = 1
            )
          }
        }
      }
    }
  }
}
