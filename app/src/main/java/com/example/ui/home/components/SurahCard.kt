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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.SurahInfo
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.LocalNoorColors
import com.example.ui.theme.OutfitFontFamily

private val SurahCardShape = RoundedCornerShape(18.dp)
private val SurahMetaBadgeShape = RoundedCornerShape(6.dp)

@Composable
fun SurahCard(
  surah: SurahInfo,
  onClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  val noorColors = LocalNoorColors.current
  val placeLabel = if (surah.revelationPlace.equals("makkah", ignoreCase = true)) "Meccan" else "Medinan"

  Card(
    modifier = modifier
      .fillMaxWidth()
      .graphicsLayer()
      .testTag("surah_card_${surah.number}")
      .clip(SurahCardShape)
      .clickable { onClick() },
    shape = SurahCardShape,
    colors = CardDefaults.cardColors(
      containerColor = MaterialTheme.colorScheme.surface
    ),
    elevation = CardDefaults.cardElevation(defaultElevation = if (noorColors.isDark) 0.dp else 1.dp)
  ) {
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .border(
          width = 1.dp,
          color = noorColors.cardBorder,
          shape = SurahCardShape
        )
        .padding(horizontal = 14.dp, vertical = 13.dp)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
      ) {
        // Islamic 8-Point Star Badge (Rub el Hizb) with Surah number
        IslamicStarNumberBadge(
          numberText = "${surah.number}",
          size = 46.dp
        )

        Spacer(modifier = Modifier.width(14.dp))

        // Surah English Name & Metadata
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = surah.nameSimple,
            fontFamily = OutfitFontFamily,
            style = MaterialTheme.typography.titleMedium.copy(
              fontWeight = FontWeight.Bold,
              fontSize = 15.5.sp
            ),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
          Spacer(modifier = Modifier.height(4.dp))
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
          ) {
            Text(
              text = placeLabel,
              fontFamily = OutfitFontFamily,
              style = MaterialTheme.typography.bodySmall,
              color = noorColors.mutedText
            )
            Text(
              text = "•",
              style = MaterialTheme.typography.bodySmall,
              color = noorColors.mutedText
            )
            Box(
              modifier = Modifier
                .clip(SurahMetaBadgeShape)
                .background(noorColors.homeSubtleSurface)
                .padding(horizontal = 7.dp, vertical = 2.dp)
            ) {
              Text(
                text = "${surah.versesCount} Ayahs",
                fontFamily = OutfitFontFamily,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = if (noorColors.isDark) noorColors.primaryGold else noorColors.emeraldAccent,
                fontSize = 10.5.sp
              )
            }
          }
        }

        Spacer(modifier = Modifier.width(10.dp))

        // Authentic Arabic Calligraphy on the right
        Text(
          text = surah.nameArabic,
          fontFamily = AmiriFontFamily,
          fontSize = 24.sp,
          fontWeight = FontWeight.Bold,
          color = if (noorColors.isDark) noorColors.fullAyahArabicText else noorColors.emeraldAccent,
          textAlign = TextAlign.End,
          modifier = Modifier.padding(end = 2.dp)
        )
      }
    }
  }
}

/**
 * Custom-drawn 8-point Islamic geometric star badge (Rub el Hizb) with centered numeral.
 */
@Composable
internal fun IslamicStarNumberBadge(
  numberText: String,
  subtitle: String? = null,
  size: Dp = 46.dp,
  modifier: Modifier = Modifier
) {
  val noorColors = LocalNoorColors.current
  val fillColor = if (noorColors.isDark) {
    noorColors.primaryGold.copy(alpha = 0.12f)
  } else {
    noorColors.homeSubtleSurface
  }
  val strokeColor = if (noorColors.isDark) {
    noorColors.primaryGold.copy(alpha = 0.72f)
  } else {
    noorColors.primaryGold.copy(alpha = 0.85f)
  }
  val numberColor = if (noorColors.isDark) {
    noorColors.lightGold
  } else {
    noorColors.emeraldAccent
  }

  Box(
    modifier = modifier.size(size),
    contentAlignment = Alignment.Center
  ) {
    Canvas(modifier = Modifier.matchParentSize()) {
      val side = this.size.minDimension * 0.66f
      val topLeft = Offset((this.size.width - side) / 2f, (this.size.height - side) / 2f)
      val corner = CornerRadius(3.dp.toPx(), 3.dp.toPx())
      val stroke = Stroke(width = 1.25.dp.toPx())

      // Square 1 (0 deg) fill + stroke
      drawRoundRect(
        color = fillColor,
        topLeft = topLeft,
        size = Size(side, side),
        cornerRadius = corner
      )
      // Square 2 (45 deg) fill
      rotate(degrees = 45f) {
        drawRoundRect(
          color = fillColor,
          topLeft = topLeft,
          size = Size(side, side),
          cornerRadius = corner
        )
      }
      // Crisp gold outline on both rotated squares
      drawRoundRect(
        color = strokeColor,
        topLeft = topLeft,
        size = Size(side, side),
        cornerRadius = corner,
        style = stroke
      )
      rotate(degrees = 45f) {
        drawRoundRect(
          color = strokeColor,
          topLeft = topLeft,
          size = Size(side, side),
          cornerRadius = corner,
          style = stroke
        )
      }
      // Subtle center tint circle to ensure numeral legibility
      drawCircle(
        color = if (noorColors.isDark) Color(0xFF131C26).copy(alpha = 0.55f) else Color.White.copy(alpha = 0.55f),
        radius = side * 0.38f
      )
    }

    if (subtitle != null) {
      Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
          text = subtitle,
          fontFamily = OutfitFontFamily,
          fontSize = 7.5.sp,
          fontWeight = FontWeight.Bold,
          color = noorColors.primaryGold,
          lineHeight = 8.sp
        )
        Text(
          text = numberText,
          fontFamily = OutfitFontFamily,
          fontSize = 13.sp,
          fontWeight = FontWeight.Bold,
          color = numberColor,
          lineHeight = 14.sp
        )
      }
    } else {
      Text(
        text = numberText,
        fontFamily = OutfitFontFamily,
        fontSize = if (numberText.length >= 3) 12.sp else 13.5.sp,
        fontWeight = FontWeight.Bold,
        color = numberColor,
        maxLines = 1
      )
    }
  }
}
