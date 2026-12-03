package com.example.ui.reader.components

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.QariCatalog
import com.example.audio.QariInfo
import com.example.ui.theme.HeroEmeraldEnd
import com.example.ui.theme.HeroEmeraldStart
import com.example.ui.theme.HeroGoldArabic
import com.example.ui.theme.LocalNoorColors
import com.example.ui.theme.OutfitFontFamily

private val QariCardShape = RoundedCornerShape(16.dp)
private val WordSyncBadgeShape = RoundedCornerShape(7.dp)
private val SearchBoxShape = RoundedCornerShape(14.dp)

/**
 * Top-Down Full-Screen Ranked Qari Selector Panel:
 * - Emerald gradient header with title, subtitle, close button, and live search bar
 * - Clean numbered reciter cards (1 to 12, strictly NO '#' prefix) ranked by global popularity
 * - "Word Sync" badge on all 9 reciters supporting exact Quran.com v4 word-level timestamps
 */
@Composable
fun QariSelectorPanel(
  selectedQari: QariInfo,
  onSelectQari: (QariInfo) -> Unit,
  onDismiss: () -> Unit,
  modifier: Modifier = Modifier
) {
  BackHandler(onBack = onDismiss)

  val noorColors = LocalNoorColors.current
  var query by remember { mutableStateOf("") }

  val filteredQaris = remember(query) {
    val q = query.trim().lowercase()
    if (q.isEmpty()) QariCatalog.ALL
    else QariCatalog.ALL.filter {
      it.name.lowercase().contains(q) ||
        it.rank.toString() == q ||
        it.styleLabel.lowercase().contains(q) ||
        (q.contains("sync") && it.hasWordSync)
    }
  }

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background)
      .testTag("qari_selector_panel")
  ) {
    // Emerald Gradient Header + Search Bar
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .drawBehind {
          drawRect(
            brush = Brush.linearGradient(
              colors = listOf(HeroEmeraldStart, HeroEmeraldEnd),
              start = Offset.Zero,
              end = Offset(size.width, size.height)
            )
          )
        }
        .statusBarsPadding()
        .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "Select Reciter (Qari)",
            fontFamily = OutfitFontFamily,
            style = MaterialTheme.typography.titleLarge.copy(
              fontWeight = FontWeight.Bold,
              fontSize = 20.sp
            ),
            color = Color.White
          )
          Spacer(modifier = Modifier.height(2.dp))
          Text(
            text = "Ranked 1–12 by global popularity • Word Sync supported",
            fontFamily = OutfitFontFamily,
            style = MaterialTheme.typography.bodySmall,
            color = HeroGoldArabic.copy(alpha = 0.92f),
            fontSize = 11.5.sp
          )
        }

        Box(
          modifier = Modifier
            .minimumInteractiveComponentSize()
            .size(38.dp)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.14f))
            .border(1.dp, HeroGoldArabic.copy(alpha = 0.35f), CircleShape)
            .clickable(onClick = onDismiss)
            .testTag("qari_panel_close_button"),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            imageVector = Icons.Default.Close,
            contentDescription = "Close Reciter Panel",
            tint = Color.White,
            modifier = Modifier.size(19.dp)
          )
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      // Embedded Search Bar inside Header
      OutlinedTextField(
        value = query,
        onValueChange = { query = it },
        placeholder = {
          Text(
            text = "Search reciter by name or rank (1–12)...",
            fontFamily = OutfitFontFamily,
            style = MaterialTheme.typography.bodyMedium,
            color = Color.White.copy(alpha = 0.72f)
          )
        },
        leadingIcon = {
          Icon(
            imageVector = Icons.Default.Search,
            contentDescription = null,
            tint = HeroGoldArabic
          )
        },
        trailingIcon = {
          if (query.isNotEmpty()) {
            IconButton(onClick = { query = "" }) {
              Icon(
                imageVector = Icons.Default.Close,
                contentDescription = "Clear Search",
                tint = Color.White.copy(alpha = 0.85f)
              )
            }
          }
        },
        singleLine = true,
        shape = SearchBoxShape,
        colors = OutlinedTextFieldDefaults.colors(
          focusedTextColor = Color.White,
          unfocusedTextColor = Color.White,
          cursorColor = HeroGoldArabic,
          focusedBorderColor = HeroGoldArabic,
          unfocusedBorderColor = Color.White.copy(alpha = 0.28f),
          focusedContainerColor = Color.White.copy(alpha = 0.12f),
          unfocusedContainerColor = Color.White.copy(alpha = 0.10f)
        ),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("qari_search_input")
      )
    }

    // Ranked Qari Cards (1 to 12, NO '#' prefix)
    LazyColumn(
      modifier = Modifier
        .weight(1f)
        .fillMaxWidth()
        .navigationBarsPadding(),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      items(
        items = filteredQaris,
        key = { it.id }
      ) { qari ->
        val isSelected = qari.id == selectedQari.id
        RankedQariCard(
          qari = qari,
          isSelected = isSelected,
          onClick = {
            onSelectQari(qari)
            onDismiss()
          }
        )
      }

      if (filteredQaris.isEmpty()) {
        item {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .padding(vertical = 36.dp),
            contentAlignment = Alignment.Center
          ) {
            Text(
              text = "No reciters match \"$query\"",
              fontFamily = OutfitFontFamily,
              style = MaterialTheme.typography.bodyMedium,
              color = noorColors.mutedText
            )
          }
        }
      }
    }
  }
}

@Composable
private fun RankedQariCard(
  qari: QariInfo,
  isSelected: Boolean,
  onClick: () -> Unit
) {
  val noorColors = LocalNoorColors.current
  val accentColor = if (noorColors.isDark) noorColors.primaryGold else noorColors.emeraldAccent

  Row(
    modifier = Modifier
      .fillMaxWidth()
      .clip(QariCardShape)
      .background(
        if (isSelected) {
          accentColor.copy(alpha = if (noorColors.isDark) 0.12f else 0.08f)
        } else {
          MaterialTheme.colorScheme.surface
        }
      )
      .border(
        width = if (isSelected) 1.5.dp else 1.dp,
        color = if (isSelected) accentColor else noorColors.cardBorder,
        shape = QariCardShape
      )
      .clickable(onClick = onClick)
      .padding(horizontal = 14.dp, vertical = 13.dp)
      .testTag("qari_card_${qari.rank}"),
    verticalAlignment = Alignment.CenterVertically
  ) {
    // Clean Rank Number Circle (1 to 12, strictly NO '#' prefix)
    Box(
      modifier = Modifier
        .size(38.dp)
        .clip(CircleShape)
        .background(
          if (isSelected) accentColor else noorColors.homeSubtleSurface
        )
        .border(
          width = 1.dp,
          color = if (isSelected) accentColor else noorColors.cardBorder,
          shape = CircleShape
        ),
      contentAlignment = Alignment.Center
    ) {
      Text(
        text = "${qari.rank}",
        fontFamily = OutfitFontFamily,
        style = MaterialTheme.typography.titleSmall.copy(
          fontWeight = FontWeight.Bold,
          fontSize = 14.sp
        ),
        color = if (isSelected) {
          if (noorColors.isDark) Color(0xFF0B1117) else Color.White
        } else {
          if (noorColors.isDark) noorColors.lightGold else noorColors.emeraldAccent
        }
      )
    }

    Spacer(modifier = Modifier.width(13.dp))

    // Reciter Name, Style & Optional "Word Sync" Badge
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = qari.name,
        fontFamily = OutfitFontFamily,
        style = MaterialTheme.typography.titleSmall.copy(
          fontWeight = FontWeight.Bold,
          fontSize = 15.sp
        ),
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
      )

      Spacer(modifier = Modifier.height(4.dp))

      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        Text(
          text = qari.styleLabel,
          fontFamily = OutfitFontFamily,
          style = MaterialTheme.typography.bodySmall,
          color = noorColors.mutedText,
          fontSize = 11.5.sp
        )

        if (qari.hasWordSync) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
              .clip(WordSyncBadgeShape)
              .background(noorColors.primaryGold.copy(alpha = if (noorColors.isDark) 0.16f else 0.14f))
              .border(
                width = 0.8.dp,
                color = noorColors.primaryGold.copy(alpha = 0.55f),
                shape = WordSyncBadgeShape
              )
              .padding(horizontal = 7.dp, vertical = 2.dp)
              .testTag("qari_word_sync_badge_${qari.rank}")
          ) {
            Icon(
              imageVector = Icons.Default.GraphicEq,
              contentDescription = null,
              tint = noorColors.primaryGold,
              modifier = Modifier.size(11.dp)
            )
            Spacer(modifier = Modifier.width(3.dp))
            Text(
              text = "Word Sync",
              fontFamily = OutfitFontFamily,
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
              color = if (noorColors.isDark) noorColors.lightGold else noorColors.emeraldAccent,
              fontSize = 10.sp
            )
          }
        }
      }
    }

    Spacer(modifier = Modifier.width(8.dp))

    // Selection Indicator
    Box(
      modifier = Modifier
        .size(24.dp)
        .clip(CircleShape)
        .background(if (isSelected) accentColor else Color.Transparent)
        .border(
          width = 1.5.dp,
          color = if (isSelected) accentColor else noorColors.cardBorder,
          shape = CircleShape
        ),
      contentAlignment = Alignment.Center
    ) {
      if (isSelected) {
        Icon(
          imageVector = Icons.Default.Check,
          contentDescription = "Selected",
          tint = if (noorColors.isDark) Color(0xFF0B1117) else Color.White,
          modifier = Modifier.size(14.dp)
        )
      }
    }
  }
}
