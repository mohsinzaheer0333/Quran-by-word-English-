package com.example.ui.home.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.JuzInfo
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.LocalNoorColors
import com.example.ui.theme.OutfitFontFamily

private val JuzCardShape = RoundedCornerShape(18.dp)
private val VersesBadgeShape = RoundedCornerShape(6.dp)

@Composable
fun JuzCard(
  juz: JuzInfo,
  onClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  val noorColors = LocalNoorColors.current

  Card(
    modifier = modifier
      .fillMaxWidth()
      .graphicsLayer()
      .testTag("juz_card_${juz.number}")
      .clip(JuzCardShape)
      .clickable { onClick() },
    shape = JuzCardShape,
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
          shape = JuzCardShape
        )
        .padding(horizontal = 14.dp, vertical = 13.dp)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
      ) {
        // Matching Islamic 8-point star badge for Juz number
        IslamicStarNumberBadge(
          numberText = "${juz.number}",
          subtitle = "JUZ",
          size = 46.dp
        )

        Spacer(modifier = Modifier.width(14.dp))

        // Central details: English transliteration & Surah Range
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = juz.transliteration,
            fontFamily = OutfitFontFamily,
            style = MaterialTheme.typography.titleMedium.copy(
              fontWeight = FontWeight.Bold,
              fontSize = 15.5.sp
            ),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
          Spacer(modifier = Modifier.height(2.dp))
          Text(
            text = "${juz.startSurahName} ${juz.startAyah} - ${juz.endSurahName} ${juz.endAyah}",
            fontFamily = OutfitFontFamily,
            style = MaterialTheme.typography.bodySmall,
            color = noorColors.mutedText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
          Spacer(modifier = Modifier.height(5.dp))
          Box(
            modifier = Modifier
              .clip(VersesBadgeShape)
              .background(noorColors.homeSubtleSurface)
              .padding(horizontal = 7.dp, vertical = 2.dp)
          ) {
            Text(
              text = "${juz.totalVerses} Verses",
              fontFamily = OutfitFontFamily,
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
              color = if (noorColors.isDark) noorColors.primaryGold else noorColors.emeraldAccent,
              fontSize = 10.5.sp
            )
          }
        }

        Spacer(modifier = Modifier.width(10.dp))

        // Arabic Juz Name in Amiri Calligraphy
        Text(
          text = juz.arabicName,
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
