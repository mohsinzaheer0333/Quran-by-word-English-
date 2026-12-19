package com.example.ui.about

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.brand.AppIconView
import com.example.ui.theme.AudioSeekBarGold
import com.example.ui.theme.AudioSeekBarNavy
import com.example.ui.theme.LocalNoorColors
import com.example.ui.theme.OutfitFontFamily

data class AttributionBlock(
  val id: String,
  val title: String,
  val body: String
)

object AboutSourcesLicensesContent {
  const val SCREEN_TITLE = "About, Sources & Licenses"

  val ATTRIBUTION_BLOCKS: List<AttributionBlock> = listOf(
    AttributionBlock(
      id = "quran_data",
      title = "Quran Data & Translations",
      body = "Quranic text, translations, and tafsirs are provided by Quran Foundation (quran.com). Displayed without modification."
    ),
    AttributionBlock(
      id = "audio_recitations",
      title = "Audio Recitations",
      body = "Ayah-by-ayah recitations by 12 Qura are streamed from EveryAyah.com and word-by-word pronunciation audio from QuranCDN (Quran Foundation)."
    ),
    AttributionBlock(
      id = "fonts_public_domain",
      title = "Open-Source Fonts & Public Domain Works",
      body = "Typography uses commercial-safe open-license fonts: Noto Nastaliq Urdu (SIL OFL 1.1), Noto Naskh Arabic (SIL OFL 1.1), Roboto (Apache 2.0), Merriweather (SIL OFL 1.1), and Indo-Pak script font (Quran Foundation). Any classical Public Domain texts or CC BY 4.0 works loaded via remote catalog remain attributed to their original authors."
    ),
    AttributionBlock(
      id = "privacy_advertising",
      title = "Privacy & Advertising Notice",
      body = "User reading history, bookmarks, and Quranic content are kept strictly separate and are never used for advertising profiling."
    )
  )
}

private val SectionCardShape = RoundedCornerShape(14.dp)
private val HeaderCardShape = RoundedCornerShape(16.dp)

/**
 * Minimalist, professional "About, Sources & Licenses" screen matching the Ivory, Navy,
 * Parchment, and Dark themes. Accessible from Settings with full system and top-bar Back support.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AboutSourcesLicensesScreen(
  onNavigateBack: () -> Unit,
  modifier: Modifier = Modifier
) {
  BackHandler(onBack = onNavigateBack)

  val noorColors = LocalNoorColors.current
  val accentGold = if (noorColors.isDark) noorColors.primaryGold else AudioSeekBarGold
  val accentBarBrush = Brush.verticalGradient(
    colors = if (noorColors.isDark) {
      listOf(noorColors.primaryGold, AudioSeekBarNavy)
    } else {
      listOf(AudioSeekBarNavy, AudioSeekBarGold)
    }
  )

  Scaffold(
    containerColor = MaterialTheme.colorScheme.background,
    topBar = {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .background(noorColors.topBarBrush)
      ) {
        TopAppBar(
          title = {
            Text(
              text = AboutSourcesLicensesContent.SCREEN_TITLE,
              fontFamily = OutfitFontFamily,
              style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.SemiBold,
                fontSize = 17.sp
              ),
              color = MaterialTheme.colorScheme.onSurface,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
          },
          navigationIcon = {
            IconButton(
              onClick = onNavigateBack,
              modifier = Modifier.testTag("about_sources_back_button")
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                tint = if (noorColors.isDark) noorColors.primaryGold else MaterialTheme.colorScheme.onSurface
              )
            }
          },
          colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Color.Transparent
          )
        )
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(noorColors.cardBorder)
        )
      }
    },
    modifier = modifier.testTag("about_sources_licenses_screen")
  ) { innerPadding ->
    Box(
      modifier = Modifier
        .fillMaxSize()
        .background(MaterialTheme.colorScheme.background)
        .padding(innerPadding),
      contentAlignment = Alignment.TopCenter
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .widthIn(max = 600.dp)
          .verticalScroll(rememberScrollState())
          .navigationBarsPadding()
          .padding(horizontal = 16.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
      ) {
        // Minimalist editorial identity strip
        Card(
          modifier = Modifier.fillMaxWidth(),
          shape = HeaderCardShape,
          colors = CardDefaults.cardColors(
            containerColor = if (noorColors.isDark) Color.Transparent else MaterialTheme.colorScheme.surface
          ),
          elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .then(
                if (noorColors.isDark) Modifier.background(noorColors.outerContainerBrush) else Modifier
              )
              .border(1.dp, noorColors.cardBorder, HeaderCardShape)
              .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
              AppIconView(size = 44.dp)
              Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
              ) {
                Text(
                  text = "Quran by Word English",
                  fontFamily = OutfitFontFamily,
                  fontSize = 16.5.sp,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.onSurface,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis
                )
                Text(
                  text = "Sources, Attribution & Open-Source Licenses",
                  fontFamily = FontFamily.SansSerif,
                  fontSize = 12.sp,
                  color = noorColors.mutedText,
                  maxLines = 2
                )
              }
            }

            Box(
              modifier = Modifier
                .fillMaxWidth()
                .height(1.5.dp)
                .clip(CircleShape)
                .background(
                  Brush.horizontalGradient(
                    colors = listOf(AudioSeekBarNavy, accentGold, Color.Transparent)
                  )
                )
            )
          }
        }

        // 4 Verbatim Attribution & License Blocks
        AboutSourcesLicensesContent.ATTRIBUTION_BLOCKS.forEach { block ->
          AttributionBlockCard(
            block = block,
            icon = iconForBlock(block.id),
            accentGold = accentGold,
            accentBarBrush = accentBarBrush
          )
        }

        Spacer(modifier = Modifier.height(8.dp))
      }
    }
  }
}

private fun iconForBlock(id: String): ImageVector = when (id) {
  "quran_data" -> Icons.AutoMirrored.Filled.MenuBook
  "audio_recitations" -> Icons.Default.GraphicEq
  "fonts_public_domain" -> Icons.Default.TextFields
  else -> Icons.Default.Shield
}

@Composable
private fun AttributionBlockCard(
  block: AttributionBlock,
  icon: ImageVector,
  accentGold: Color,
  accentBarBrush: Brush
) {
  val noorColors = LocalNoorColors.current

  Card(
    modifier = Modifier
      .fillMaxWidth()
      .testTag("attribution_card_${block.id}"),
    shape = SectionCardShape,
    colors = CardDefaults.cardColors(
      containerColor = if (noorColors.isDark) Color.Transparent else MaterialTheme.colorScheme.surface
    ),
    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .height(IntrinsicSize.Min)
        .then(
          if (noorColors.isDark) Modifier.background(noorColors.outerContainerBrush) else Modifier
        )
        .border(1.dp, noorColors.cardBorder, SectionCardShape)
    ) {
      // Subtle Navy-to-Gold vertical accent bar
      Box(
        modifier = Modifier
          .width(3.dp)
          .fillMaxHeight()
          .background(accentBarBrush)
      )

      Column(
        modifier = Modifier
          .weight(1f)
          .padding(horizontal = 14.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(9.dp)
        ) {
          Box(
            modifier = Modifier
              .size(28.dp)
              .clip(CircleShape)
              .background(noorColors.homeSubtleSurface)
              .border(1.dp, noorColors.cardBorder, CircleShape),
            contentAlignment = Alignment.Center
          ) {
            Icon(
              imageVector = icon,
              contentDescription = null,
              tint = accentGold,
              modifier = Modifier.size(15.dp)
            )
          }

          Text(
            text = block.title,
            fontFamily = OutfitFontFamily,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
          )
        }

        Text(
          text = block.body,
          fontFamily = FontFamily.SansSerif,
          fontSize = 13.sp,
          lineHeight = 20.sp,
          fontWeight = FontWeight.Normal,
          color = noorColors.mutedText
        )
      }
    }
  }
}
