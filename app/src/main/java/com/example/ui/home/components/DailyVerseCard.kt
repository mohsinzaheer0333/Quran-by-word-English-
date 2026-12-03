package com.example.ui.home.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.repository.QuranRepositoryImpl
import com.example.model.Ayah
import com.example.model.MushafScript
import com.example.ui.mushaf.toArabicIndic
import com.example.ui.theme.LocalNoorColors
import com.example.ui.theme.MerriweatherFontFamily
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.lineHeightMultiplier
import com.example.ui.theme.quranFontFamily
import com.example.ui.theme.quranFontWeight

private val DailyVerseCardShape = RoundedCornerShape(20.dp)
private val DailyArabicBoxShape = RoundedCornerShape(14.dp)
private val DailyTagShape = RoundedCornerShape(8.dp)

/**
 * Daily Verse Card on the Home Screen:
 * Displays a featured Quranic Ayah in the active Mushaf script (Indo-Pak or Madinah Uthmani)
 * along with its clean English translation and one-tap jump to read word by word.
 */
@Composable
fun DailyVerseCard(
  ayah: Ayah,
  mushafScript: MushafScript,
  onClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  val noorColors = LocalNoorColors.current
  val cleanTranslation = remember(ayah.englishTranslation) {
    QuranRepositoryImpl.stripTranslationFootnotes(ayah.englishTranslation)
  }
  val arabicLine = remember(ayah, mushafScript) {
    "${ayah.arabicTextFor(mushafScript)} ﴿${toArabicIndic(ayah.ayahNumber)}﴾"
  }

  Column(
    modifier = modifier
      .fillMaxWidth()
      .clip(DailyVerseCardShape)
      .background(MaterialTheme.colorScheme.surface)
      .border(1.dp, noorColors.cardBorder, DailyVerseCardShape)
      .clickable(onClick = onClick)
      .padding(16.dp)
      .testTag("daily_verse_card")
  ) {
    // Top Row: "DAILY VERSE" gold tag on left, Surah Reference pill on right
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
          .clip(DailyTagShape)
          .background(noorColors.primaryGold.copy(alpha = if (noorColors.isDark) 0.14f else 0.13f))
          .border(
            width = 1.dp,
            color = noorColors.primaryGold.copy(alpha = 0.35f),
            shape = DailyTagShape
          )
          .padding(horizontal = 8.dp, vertical = 4.dp)
      ) {
        Icon(
          imageVector = Icons.Default.AutoAwesome,
          contentDescription = null,
          tint = noorColors.primaryGold,
          modifier = Modifier.size(12.dp)
        )
        Spacer(modifier = Modifier.width(5.dp))
        Text(
          text = "DAILY VERSE",
          fontFamily = OutfitFontFamily,
          style = MaterialTheme.typography.labelSmall.copy(
            letterSpacing = 1.sp,
            fontWeight = FontWeight.Bold
          ),
          color = noorColors.primaryGold,
          fontSize = 10.sp
        )
      }

      Box(
        modifier = Modifier
          .clip(DailyTagShape)
          .background(noorColors.homeSubtleSurface)
          .padding(horizontal = 9.dp, vertical = 4.dp)
      ) {
        Text(
          text = "${ayah.surahNameEnglish} • ${ayah.verseKey}",
          fontFamily = OutfitFontFamily,
          style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
          color = if (noorColors.isDark) noorColors.lightGold else noorColors.emeraldAccent,
          fontSize = 11.sp,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )
      }
    }

    Spacer(modifier = Modifier.height(12.dp))

    // Featured Arabic Ayah inside warm subtle surface box in active Mushaf Script
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .clip(DailyArabicBoxShape)
          .background(noorColors.homeSubtleSurface)
          .padding(horizontal = 14.dp, vertical = 13.dp)
      ) {
        Text(
          text = arabicLine,
          fontFamily = mushafScript.quranFontFamily(),
          fontWeight = mushafScript.quranFontWeight(),
          fontSize = 24.sp,
          lineHeight = (24f * mushafScript.lineHeightMultiplier()).sp,
          color = noorColors.fullAyahArabicText,
          textAlign = TextAlign.Right,
          maxLines = 3,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("daily_verse_arabic")
        )
      }
    }

    Spacer(modifier = Modifier.height(12.dp))

    // Clean English Translation with vertical gold accent bar
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .height(IntrinsicSize.Min)
    ) {
      Box(
        modifier = Modifier
          .width(3.dp)
          .fillMaxHeight()
          .clip(RoundedCornerShape(99.dp))
          .background(noorColors.primaryGold)
      )
      Spacer(modifier = Modifier.width(10.dp))
      Text(
        text = cleanTranslation,
        fontFamily = MerriweatherFontFamily,
        fontSize = 13.5.sp,
        lineHeight = 22.sp,
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 3,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier
          .weight(1f)
          .testTag("daily_verse_translation")
      )
    }

    Spacer(modifier = Modifier.height(10.dp))

    // Subtle footer CTA
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.End,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Text(
        text = "Read Word by Word",
        fontFamily = OutfitFontFamily,
        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
        color = if (noorColors.isDark) noorColors.emeraldAccent else noorColors.emeraldAccent,
        fontSize = 12.sp
      )
      Spacer(modifier = Modifier.width(4.dp))
      Icon(
        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
        contentDescription = "Read Daily Verse",
        tint = noorColors.emeraldAccent,
        modifier = Modifier.size(14.dp)
      )
    }
  }
}
