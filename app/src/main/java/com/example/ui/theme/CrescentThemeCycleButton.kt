package com.example.ui.theme

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppTheme

private val ThemeCyclePillShape = RoundedCornerShape(18.dp)

private val CrescentMoonPath by lazy {
  PathParser().parsePathString("M12 3a6 6 0 0 0 9 9 9 9 0 1 1-9-9Z").toPath()
}
private val StarVerticalPath by lazy {
  PathParser().parsePathString("M19 3v4").toPath()
}
private val StarHorizontalPath by lazy {
  PathParser().parsePathString("M21 5h-4").toPath()
}

/**
 * Exact 1.75px stroke Crescent Moon & Star SVG:
 * <svg width="17" height="17" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.75" stroke-linecap="round" stroke-linejoin="round">
 *   <path d="M12 3a6 6 0 0 0 9 9 9 9 0 1 1-9-9Z"/>
 *   <path d="M19 3v4"/>
 *   <path d="M21 5h-4"/>
 * </svg>
 */
@Composable
fun CrescentMoonStarIcon(
  tint: Color,
  size: Dp = 17.dp,
  modifier: Modifier = Modifier
) {
  Canvas(modifier = modifier.size(size)) {
    val scaleX = this.size.width / 24f
    val scaleY = this.size.height / 24f
    val scale = minOf(scaleX, scaleY)
    val strokePx = 1.75f * scale

    val matrix = androidx.compose.ui.graphics.Matrix().apply {
      scale(scaleX, scaleY)
    }

    val moon = androidx.compose.ui.graphics.Path().apply {
      addPath(CrescentMoonPath)
      transform(matrix)
    }
    val starV = androidx.compose.ui.graphics.Path().apply {
      addPath(StarVerticalPath)
      transform(matrix)
    }
    val starH = androidx.compose.ui.graphics.Path().apply {
      addPath(StarHorizontalPath)
      transform(matrix)
    }

    val strokeStyle = Stroke(
      width = strokePx,
      cap = StrokeCap.Round,
      join = StrokeJoin.Round
    )

    drawPath(path = moon, color = tint, style = strokeStyle)
    drawPath(path = starV, color = tint, style = strokeStyle)
    drawPath(path = starH, color = tint, style = strokeStyle)
  }
}

/**
 * Visible Tap-to-Cycle Crescent Moon & Star Button (`height: 36.dp`, `border-radius: 18.dp`, `padding: 0 11.dp`)
 * displaying the 1.75px stroke Crescent Moon & Star SVG alongside the compact theme index/label
 * (e.g., "1/6 • Ivory", "2/6 • Sapphire", ..., "6/6 • Kiswah Gold").
 */
@Composable
fun CrescentThemeCyclePillButton(
  appTheme: AppTheme,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  compact: Boolean = false,
  ultraSlim: Boolean = false,
  hideLabel: Boolean = false
) {
  val noorColors = LocalNoorColors.current
  val iconTint = when {
    ultraSlim -> noorColors.primaryGold
    noorColors.isDark -> noorColors.primaryGold
    else -> noorColors.emeraldAccent
  }
  val shape = if (compact || ultraSlim) RoundedCornerShape(6.dp) else ThemeCyclePillShape
  val buttonHeight = when {
    ultraSlim -> 24.dp
    compact -> 26.dp
    else -> 36.dp
  }
  val hPad = when {
    ultraSlim && hideLabel -> 5.5.dp
    ultraSlim -> 6.dp
    compact -> 7.dp
    else -> 11.dp
  }
  val iconSize = when {
    ultraSlim -> 12.5.dp
    compact -> 14.dp
    else -> 17.dp
  }

  Row(
    modifier = modifier
      .height(buttonHeight)
      .clip(shape)
      .background(noorColors.homeSubtleSurface)
      .border(1.dp, noorColors.cardBorder, shape)
      .clickable(onClick = onClick)
      .padding(horizontal = hPad),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(if (ultraSlim || compact) 4.dp else 5.dp)
  ) {
    CrescentMoonStarIcon(
      tint = iconTint,
      size = iconSize
    )
    if (!hideLabel) {
      Text(
        text = when {
          ultraSlim -> appTheme.shortName
          compact -> "${appTheme.index}/6"
          else -> "${appTheme.index}/6 • ${appTheme.shortName}"
        },
        fontFamily = if (ultraSlim) androidx.compose.ui.text.font.FontFamily.SansSerif else OutfitFontFamily,
        fontWeight = if (ultraSlim) FontWeight.Medium else FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface,
        fontSize = when {
          ultraSlim -> 11.sp
          compact -> 10.5.sp
          else -> 11.5.sp
        },
        maxLines = 1
      )
    }
  }
}
