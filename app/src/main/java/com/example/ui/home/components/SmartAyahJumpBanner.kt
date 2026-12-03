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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.SurahInfo
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.LocalNoorColors
import com.example.ui.theme.OutfitFontFamily

sealed class SmartAyahJumpMatch {
  data object None : SmartAyahJumpMatch()

  data class Valid(
    val surahNumber: Int,
    val surahNameEnglish: String,
    val surahNameArabic: String,
    val ayahNumber: Int,
    val totalVerses: Int
  ) : SmartAyahJumpMatch()

  data class OutOfRange(
    val surahNumber: Int,
    val surahNameEnglish: String,
    val requestedAyah: Int,
    val maxAyah: Int
  ) : SmartAyahJumpMatch()
}

/**
 * Parses Smart Ayah Jump queries in "Surah:Ayah" format (e.g., "2:255", "1:1", "114:6").
 */
object SmartAyahJumpParser {
  private val COLON_REF_REGEX = Regex("^\\s*(\\d{1,3})\\s*:\\s*(\\d{1,3})\\s*$")

  fun parse(query: String, surahs: List<SurahInfo>): SmartAyahJumpMatch {
    val match = COLON_REF_REGEX.matchEntire(query) ?: return SmartAyahJumpMatch.None
    val surahNum = match.groupValues[1].toIntOrNull() ?: return SmartAyahJumpMatch.None
    val ayahNum = match.groupValues[2].toIntOrNull() ?: return SmartAyahJumpMatch.None

    if (surahNum !in 1..114) return SmartAyahJumpMatch.None

    val surah = surahs.firstOrNull { it.number == surahNum }
    if (surah == null) {
      if (ayahNum < 1) return SmartAyahJumpMatch.None
      return SmartAyahJumpMatch.Valid(
        surahNumber = surahNum,
        surahNameEnglish = "Surah $surahNum",
        surahNameArabic = "",
        ayahNumber = ayahNum,
        totalVerses = ayahNum
      )
    }

    if (ayahNum !in 1..surah.versesCount) {
      return SmartAyahJumpMatch.OutOfRange(
        surahNumber = surah.number,
        surahNameEnglish = surah.nameSimple,
        requestedAyah = ayahNum,
        maxAyah = surah.versesCount
      )
    }

    return SmartAyahJumpMatch.Valid(
      surahNumber = surah.number,
      surahNameEnglish = surah.nameSimple,
      surahNameArabic = surah.nameArabic,
      ayahNumber = ayahNum,
      totalVerses = surah.versesCount
    )
  }
}

private val JumpBannerShape = RoundedCornerShape(16.dp)
private val JumpActionPillShape = RoundedCornerShape(999.dp)

/**
 * Gold-bordered "Jump to Ayah" banner revealed directly beneath the Home Screen search bar
 * whenever the user enters a Surah:Ayah reference such as "2:255".
 */
@Composable
fun SmartAyahJumpBanner(
  match: SmartAyahJumpMatch,
  onJumpToAyah: (surahNumber: Int, ayahIndex: Int) -> Unit,
  modifier: Modifier = Modifier
) {
  val noorColors = LocalNoorColors.current

  when (match) {
    SmartAyahJumpMatch.None -> Unit

    is SmartAyahJumpMatch.Valid -> {
      Row(
        modifier = modifier
          .fillMaxWidth()
          .heightIn(min = 64.dp)
          .clip(JumpBannerShape)
          .background(
            if (noorColors.isDark) {
              noorColors.primaryGold.copy(alpha = 0.12f)
            } else {
              noorColors.primaryGold.copy(alpha = 0.10f)
            }
          )
          .border(
            width = 1.5.dp,
            color = noorColors.primaryGold,
            shape = JumpBannerShape
          )
          .clickable {
            onJumpToAyah(match.surahNumber, (match.ayahNumber - 1).coerceAtLeast(0))
          }
          .padding(horizontal = 14.dp, vertical = 12.dp)
          .testTag("smart_jump_ayah_banner"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier
            .weight(1f)
            .padding(end = 10.dp)
        ) {
          Box(
            modifier = Modifier
              .size(38.dp)
              .clip(CircleShape)
              .background(noorColors.primaryGold.copy(alpha = if (noorColors.isDark) 0.22f else 0.18f))
              .border(1.dp, noorColors.primaryGold.copy(alpha = 0.55f), CircleShape),
            contentAlignment = Alignment.Center
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.MenuBook,
              contentDescription = null,
              tint = noorColors.primaryGold,
              modifier = Modifier.size(19.dp)
            )
          }

          Spacer(modifier = Modifier.width(12.dp))

          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "JUMP TO AYAH",
              fontFamily = OutfitFontFamily,
              style = MaterialTheme.typography.labelSmall.copy(
                letterSpacing = 1.1.sp,
                fontWeight = FontWeight.Bold
              ),
              color = noorColors.primaryGold,
              fontSize = 10.sp
            )
            Spacer(modifier = Modifier.height(2.dp))
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              Text(
                text = "${match.surahNameEnglish} ${match.surahNumber}:${match.ayahNumber}",
                fontFamily = OutfitFontFamily,
                style = MaterialTheme.typography.titleSmall.copy(
                  fontWeight = FontWeight.Bold,
                  fontSize = 14.5.sp
                ),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false)
              )
              if (match.surahNameArabic.isNotBlank()) {
                Text(
                  text = match.surahNameArabic,
                  fontFamily = AmiriFontFamily,
                  fontSize = 17.sp,
                  fontWeight = FontWeight.Bold,
                  color = if (noorColors.isDark) noorColors.lightGold else noorColors.emeraldAccent,
                  maxLines = 1
                )
              }
            }
          }
        }

        // Crisp Gold/Emerald Jump Action Pill
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(4.dp),
          modifier = Modifier
            .clip(JumpActionPillShape)
            .background(if (noorColors.isDark) noorColors.primaryGold else noorColors.emeraldAccent)
            .padding(horizontal = 12.dp, vertical = 7.dp)
        ) {
          Text(
            text = "Open",
            fontFamily = OutfitFontFamily,
            style = MaterialTheme.typography.labelMedium.copy(
              fontWeight = FontWeight.Bold,
              fontSize = 12.sp
            ),
            color = if (noorColors.isDark) Color(0xFF0B1117) else Color.White
          )
          Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
            contentDescription = "Jump to Ayah ${match.surahNumber}:${match.ayahNumber}",
            tint = if (noorColors.isDark) Color(0xFF0B1117) else Color.White,
            modifier = Modifier.size(14.dp)
          )
        }
      }
    }

    is SmartAyahJumpMatch.OutOfRange -> {
      Row(
        modifier = modifier
          .fillMaxWidth()
          .clip(JumpBannerShape)
          .background(noorColors.homeSubtleSurface)
          .border(1.dp, noorColors.primaryGold.copy(alpha = 0.5f), JumpBannerShape)
          .clickable {
            val clamped = match.requestedAyah.coerceIn(1, match.maxAyah)
            onJumpToAyah(match.surahNumber, (clamped - 1).coerceAtLeast(0))
          }
          .padding(horizontal = 14.dp, vertical = 11.dp)
          .testTag("smart_jump_ayah_out_of_range"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        Icon(
          imageVector = Icons.Default.Info,
          contentDescription = null,
          tint = noorColors.primaryGold,
          modifier = Modifier.size(18.dp)
        )
        Text(
          text = "${match.surahNameEnglish} has ${match.maxAyah} Ayahs (1–${match.maxAyah}). Tap to open Ayah ${match.requestedAyah.coerceIn(1, match.maxAyah)}.",
          fontFamily = OutfitFontFamily,
          style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
          color = MaterialTheme.colorScheme.onSurface,
          modifier = Modifier.weight(1f)
        )
      }
    }
  }
}
