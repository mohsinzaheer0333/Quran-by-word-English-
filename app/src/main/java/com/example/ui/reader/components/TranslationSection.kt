package com.example.ui.reader.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.repository.QuranRepositoryImpl
import com.example.ui.theme.LocalNoorColors
import com.example.ui.theme.MerriweatherFontFamily
import com.example.ui.theme.OutfitFontFamily

private val TranslationStripShape = RoundedCornerShape(12.dp)

/**
 * Clean English Translation Strip at the bottom of each Ayah card:
 * - Inner box background (#F3F0E7 light / #192533 dark)
 * - Full-height 3.5dp left gold accent border (#C29636 light / #E2B64C dark)
 * - Merriweather serif translation text with all <sup> footnote tags stripped cleanly
 */
@Composable
fun TranslationSection(
  translation: String,
  fontSize: Float = 15f,
  modifier: Modifier = Modifier
) {
  val noorColors = LocalNoorColors.current
  val cleanTranslation = QuranRepositoryImpl.stripTranslationFootnotes(translation)

  Row(
    modifier = modifier
      .fillMaxWidth()
      .height(IntrinsicSize.Min)
      .graphicsLayer()
      .clip(TranslationStripShape)
      .background(noorColors.translationBoxBackground)
      .border(1.dp, noorColors.cardBorder.copy(alpha = 0.7f), TranslationStripShape)
  ) {
    // Full-height 3.5dp solid gold left accent strip
    Box(
      modifier = Modifier
        .width(3.5.dp)
        .fillMaxHeight()
        .background(noorColors.primaryGold)
    )

    Column(
      modifier = Modifier
        .weight(1f)
        .padding(horizontal = 13.dp, vertical = 11.dp)
    ) {
      Text(
        text = "SAHIH INTERNATIONAL",
        fontFamily = OutfitFontFamily,
        style = MaterialTheme.typography.labelSmall.copy(
          letterSpacing = 1.sp,
          fontWeight = FontWeight.Bold
        ),
        color = noorColors.primaryGold,
        fontSize = 9.5.sp
      )

      Spacer(modifier = Modifier.height(4.dp))

      Text(
        text = cleanTranslation,
        fontFamily = MerriweatherFontFamily,
        fontSize = fontSize.sp,
        fontWeight = FontWeight.Normal,
        lineHeight = (fontSize * 1.6f).sp,
        color = MaterialTheme.colorScheme.onSurface,
        textAlign = TextAlign.Left,
        modifier = Modifier.fillMaxWidth()
      )
    }
  }
}
