package com.example.ui.home.components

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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.LastReadPosition
import com.example.model.ReadingMode
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.HeroEmeraldEnd
import com.example.ui.theme.HeroEmeraldStart
import com.example.ui.theme.HeroGoldArabic
import com.example.ui.theme.LocalNoorColors
import com.example.ui.theme.OutfitFontFamily

private val HeroCardShape = RoundedCornerShape(22.dp)
private val ResumePillShape = RoundedCornerShape(999.dp)
private val HeroBadgeShape = RoundedCornerShape(8.dp)

/**
 * Luxury Emerald "Continue Reading" Hero Card:
 * - Diagonal 135deg Deep Emerald gradient (#0B3B2E -> #135442)
 * - Subtle Islamic 8-point geometric star watermark drawn via Canvas
 * - Gold Surah Arabic calligraphy (#F3D17A)
 * - Crisp White "Resume" pill button
 */
@Composable
fun ContinueReadingCard(
  lastRead: LastReadPosition,
  onContinueClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  val noorColors = LocalNoorColors.current

  Box(
    modifier = modifier
      .fillMaxWidth()
      .clip(HeroCardShape)
      .drawBehind {
        // Exact 135deg linear-gradient(#0B3B2E 0%, #135442 100%)
        drawRect(
          brush = Brush.linearGradient(
            colors = listOf(HeroEmeraldStart, HeroEmeraldEnd),
            start = Offset(0f, 0f),
            end = Offset(size.width, size.height)
          )
        )

        // Subtle warm golden glow in the upper-right corner behind Arabic calligraphy
        drawCircle(
          brush = Brush.radialGradient(
            colors = listOf(
              HeroGoldArabic.copy(alpha = 0.14f),
              Color.Transparent
            ),
            center = Offset(size.width * 0.86f, size.height * 0.24f),
            radius = size.width * 0.45f
          ),
          radius = size.width * 0.45f,
          center = Offset(size.width * 0.86f, size.height * 0.24f)
        )

        // Subtle Islamic 8-point Rub el Hizb geometric watermark on trailing side
        val watermarkCenter = Offset(size.width * 0.86f, size.height * 0.54f)
        val outerSide = size.height * 0.72f
        val innerSide = size.height * 0.50f
        val strokeThin = 1.2.dp.toPx()
        val watermarkColor = HeroGoldArabic.copy(alpha = 0.10f)
        val watermarkColorSoft = Color.White.copy(alpha = 0.06f)

        // Outer concentric circle
        drawCircle(
          color = watermarkColorSoft,
          radius = outerSide * 0.72f,
          center = watermarkCenter,
          style = Stroke(width = strokeThin)
        )

        // Outer 8-point star (two overlapping squares rotated 0° and 45°)
        val outerTopLeft = Offset(
          watermarkCenter.x - outerSide / 2f,
          watermarkCenter.y - outerSide / 2f
        )
        drawRoundRect(
          color = watermarkColor,
          topLeft = outerTopLeft,
          size = Size(outerSide, outerSide),
          cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
          style = Stroke(width = strokeThin)
        )
        rotate(degrees = 45f, pivot = watermarkCenter) {
          drawRoundRect(
            color = watermarkColor,
            topLeft = outerTopLeft,
            size = Size(outerSide, outerSide),
            cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
            style = Stroke(width = strokeThin)
          )
        }

        // Inner nested 8-point star
        val innerTopLeft = Offset(
          watermarkCenter.x - innerSide / 2f,
          watermarkCenter.y - innerSide / 2f
        )
        rotate(degrees = 22.5f, pivot = watermarkCenter) {
          drawRoundRect(
            color = watermarkColorSoft,
            topLeft = innerTopLeft,
            size = Size(innerSide, innerSide),
            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
            style = Stroke(width = strokeThin)
          )
        }
        rotate(degrees = 67.5f, pivot = watermarkCenter) {
          drawRoundRect(
            color = watermarkColorSoft,
            topLeft = innerTopLeft,
            size = Size(innerSide, innerSide),
            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
            style = Stroke(width = strokeThin)
          )
        }
      }
      .border(
        width = 1.dp,
        color = if (noorColors.isDark) HeroGoldArabic.copy(alpha = 0.28f) else HeroGoldArabic.copy(alpha = 0.24f),
        shape = HeroCardShape
      )
      .clickable(onClick = onContinueClick)
      .padding(horizontal = 20.dp, vertical = 18.dp)
      .testTag("continue_reading_card")
  ) {
    Column(modifier = Modifier.fillMaxWidth()) {
      // Top Row: "CONTINUE READING" eyebrow on left + Gold Arabic Surah name on right
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier
            .clip(HeroBadgeShape)
            .background(Color.White.copy(alpha = 0.10f))
            .border(0.75.dp, HeroGoldArabic.copy(alpha = 0.35f), HeroBadgeShape)
            .padding(horizontal = 9.dp, vertical = 4.dp)
        ) {
          Icon(
            imageVector = Icons.Default.Bookmark,
            contentDescription = null,
            tint = HeroGoldArabic,
            modifier = Modifier.size(13.dp)
          )
          Spacer(modifier = Modifier.width(5.dp))
          Text(
            text = "CONTINUE READING",
            fontFamily = OutfitFontFamily,
            style = MaterialTheme.typography.labelSmall.copy(
              letterSpacing = 1.1.sp,
              fontWeight = FontWeight.Bold
            ),
            color = HeroGoldArabic,
            fontSize = 10.sp
          )
        }

        if (lastRead.surahNameArabic.isNotBlank()) {
          Text(
            text = lastRead.surahNameArabic,
            fontFamily = AmiriFontFamily,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = HeroGoldArabic,
            maxLines = 1
          )
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      // Bottom Row: Surah English title + metadata on left, Crisp White "Resume" Pill on right
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom
      ) {
        Column(
          modifier = Modifier
            .weight(1f)
            .padding(end = 12.dp)
        ) {
          Text(
            text = lastRead.surahNameEnglish,
            fontFamily = OutfitFontFamily,
            style = MaterialTheme.typography.headlineSmall.copy(
              fontWeight = FontWeight.Bold,
              fontSize = 22.sp
            ),
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )

          Spacer(modifier = Modifier.height(5.dp))

          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
          ) {
            Text(
              text = "Ayah ${lastRead.ayahNumber}",
              fontFamily = OutfitFontFamily,
              style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
              color = HeroGoldArabic
            )
            Text(
              text = "•",
              style = MaterialTheme.typography.bodySmall,
              color = Color.White.copy(alpha = 0.55f)
            )
            Text(
              text = "Juz ${lastRead.juzNumber}",
              fontFamily = OutfitFontFamily,
              style = MaterialTheme.typography.bodySmall,
              color = Color.White.copy(alpha = 0.82f)
            )
            Text(
              text = "•",
              style = MaterialTheme.typography.bodySmall,
              color = Color.White.copy(alpha = 0.55f)
            )
            Text(
              text = if (lastRead.readingMode == ReadingMode.CONTINUOUS) "Scroll" else "Swipe",
              fontFamily = OutfitFontFamily,
              style = MaterialTheme.typography.bodySmall,
              color = Color.White.copy(alpha = 0.72f)
            )
          }
        }

        // Crisp White "Resume" Pill Button
        Row(
          modifier = Modifier
            .heightIn(min = 42.dp)
            .clip(ResumePillShape)
            .background(Color.White)
            .clickable(onClick = onContinueClick)
            .padding(horizontal = 18.dp, vertical = 10.dp)
            .testTag("continue_reading_resume_button"),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
          Text(
            text = "Resume",
            fontFamily = OutfitFontFamily,
            style = MaterialTheme.typography.labelLarge.copy(
              fontWeight = FontWeight.Bold,
              fontSize = 13.5.sp
            ),
            color = HeroEmeraldStart
          )
          Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
            contentDescription = "Resume Reading",
            tint = HeroEmeraldStart,
            modifier = Modifier.size(16.dp)
          )
        }
      }
    }
  }
}
