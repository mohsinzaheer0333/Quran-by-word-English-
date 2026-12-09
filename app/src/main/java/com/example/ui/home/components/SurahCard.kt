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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.MushafScript
import com.example.model.SurahInfo
import com.example.ui.theme.LocalNoorColors
import com.example.ui.theme.quranFontFamily
import java.util.Locale

private val UnifiedIndexCardShape = RoundedCornerShape(20.dp)
private val MetaPillShape = RoundedCornerShape(999.dp)

@Composable
fun SurahCard(
  surah: SurahInfo,
  mushafScript: MushafScript = MushafScript.UTHMANI,
  onClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  val placeLabel = if (surah.revelationPlace.equals("makkah", ignoreCase = true)) "Meccan" else "Medinan"
  val numberLabel = String.format(Locale.US, "%d", surah.number)
  val ayahsPillLabel = String.format(Locale.US, "%d Ayahs", surah.versesCount)

  UnifiedQuranIndexCard(
    numberText = numberLabel,
    title = surah.nameSimple,
    metaLeadingText = placeLabel,
    metaPillText = ayahsPillLabel,
    arabicName = surah.nameArabic,
    mushafScript = mushafScript,
    testTag = "surah_card_${surah.number}",
    onClick = onClick,
    modifier = modifier
  )
}

/**
 * Unified Style 5 Card Design shared identically across both Surah List and Parah (Juz) List:
 * - 20.dp corner radius, 1.dp hairline border, 16.dp vertical & 18.dp horizontal padding
 * - Left 29.dp circular number badge (1.5.dp border, subtle shadow, plain Latin digits 0-9 only)
 * - Middle Roboto bold 16.sp title (6.dp bottom spacing) + 11.sp metadata row with 2.5.dp dot
 *   separator & compact pill badge (10.5.sp, 1.5.dp vertical / 7.dp horizontal padding)
 * - Right 20.sp bold RTL Arabic name dynamically rendered in the active Uthmani or Indo-Pak script font
 */
@Composable
internal fun UnifiedQuranIndexCard(
  numberText: String,
  title: String,
  metaLeadingText: String,
  metaPillText: String,
  arabicName: String,
  mushafScript: MushafScript,
  testTag: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  val noorColors = LocalNoorColors.current
  val accentColor = if (noorColors.isDark) noorColors.primaryGold else noorColors.emeraldAccent

  Card(
    modifier = modifier
      .fillMaxWidth()
      .graphicsLayer()
      .testTag(testTag)
      .clip(UnifiedIndexCardShape)
      .clickable(onClick = onClick),
    shape = UnifiedIndexCardShape,
    colors = CardDefaults.cardColors(
      containerColor = MaterialTheme.colorScheme.surface
    ),
    elevation = CardDefaults.cardElevation(defaultElevation = if (noorColors.isDark) 0.dp else 1.dp)
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .border(
          width = 1.dp,
          color = noorColors.cardBorder,
          shape = UnifiedIndexCardShape
        )
        .padding(horizontal = 18.dp, vertical = 16.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      // Left Number Circle (29.dp diameter, 1.5.dp border, subtle shadow, plain digits only)
      Box(
        modifier = Modifier
          .size(29.dp)
          .shadow(
            elevation = if (noorColors.isDark) 2.dp else 3.dp,
            shape = CircleShape,
            ambientColor = if (noorColors.isDark) Color.Black.copy(alpha = 0.45f) else accentColor.copy(alpha = 0.20f),
            spotColor = if (noorColors.isDark) Color.Black.copy(alpha = 0.45f) else accentColor.copy(alpha = 0.24f)
          )
          .clip(CircleShape)
          .background(if (noorColors.isDark) noorColors.homeSubtleSurface else MaterialTheme.colorScheme.surface)
          .border(
            width = 1.5.dp,
            color = if (noorColors.isDark) noorColors.primaryGold.copy(alpha = 0.65f) else noorColors.primaryGold.copy(alpha = 0.72f),
            shape = CircleShape
          ),
        contentAlignment = Alignment.Center
      ) {
        Text(
          text = numberText,
          fontFamily = FontFamily.SansSerif,
          fontSize = if (numberText.length >= 3) 10.5.sp else 11.5.sp,
          fontWeight = FontWeight.Bold,
          color = if (noorColors.isDark) noorColors.lightGold else noorColors.emeraldAccent,
          maxLines = 1,
          softWrap = false
        )
      }

      Spacer(modifier = Modifier.width(14.dp))

      // Middle Title & Metadata Column (Roboto typography)
      Column(
        modifier = Modifier
          .weight(1f)
          .padding(end = 10.dp),
        verticalArrangement = Arrangement.Center
      ) {
        Text(
          text = title,
          fontFamily = FontFamily.SansSerif,
          fontSize = 16.sp,
          fontWeight = FontWeight.Bold,
          lineHeight = 20.sp,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )

        Spacer(modifier = Modifier.height(6.dp))

        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
          Text(
            text = metaLeadingText,
            fontFamily = FontFamily.SansSerif,
            fontSize = 11.sp,
            fontWeight = FontWeight.Normal,
            lineHeight = 14.sp,
            color = noorColors.mutedText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false)
          )

          // Crisp 2.5.dp circular dot separator
          Box(
            modifier = Modifier
              .size(2.5.dp)
              .clip(CircleShape)
              .background(noorColors.mutedText.copy(alpha = 0.7f))
          )

          // Compact metadata pill badge (10.5.sp, 1.5.dp vertical / 7.dp horizontal padding)
          Box(
            modifier = Modifier
              .clip(MetaPillShape)
              .background(noorColors.homeSubtleSurface)
              .border(
                width = 0.75.dp,
                color = noorColors.cardBorder.copy(alpha = 0.85f),
                shape = MetaPillShape
              )
              .padding(horizontal = 7.dp, vertical = 1.5.dp)
          ) {
            Text(
              text = metaPillText,
              fontFamily = FontFamily.SansSerif,
              fontSize = 10.5.sp,
              fontWeight = FontWeight.SemiBold,
              lineHeight = 13.sp,
              color = accentColor,
              maxLines = 1,
              softWrap = false
            )
          }
        }
      }

      // Right Arabic Name (20.sp, bold, RTL, synced dynamically with Uthmani / Indo-Pak script)
      CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Text(
          text = arabicName,
          fontFamily = mushafScript.quranFontFamily(),
          fontSize = 20.sp,
          fontWeight = FontWeight.Bold,
          lineHeight = 30.sp,
          color = if (noorColors.isDark) noorColors.fullAyahArabicText else noorColors.emeraldAccent,
          textAlign = TextAlign.End,
          maxLines = 1,
          softWrap = false
        )
      }
    }
  }
}
