package com.example.ui.home.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.home.HomeTab
import com.example.ui.theme.LocalNoorColors
import com.example.ui.theme.OutfitFontFamily

/**
 * Frosted Glass 5-Tab Bottom Navigation Bar preserving all 5 tabs:
 * Surah, Parah, Search, Mushaf, Bookmarks.
 */
@Composable
fun HomeBottomNavBar(
  selectedTab: HomeTab,
  onTabSelected: (HomeTab) -> Unit,
  modifier: Modifier = Modifier
) {
  val noorColors = LocalNoorColors.current

  val frostBrush = if (noorColors.isDark) {
    Brush.verticalGradient(
      colors = listOf(
        MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
        MaterialTheme.colorScheme.surface.copy(alpha = 0.96f)
      )
    )
  } else {
    Brush.verticalGradient(
      colors = listOf(
        Color.White.copy(alpha = 0.84f),
        Color.White.copy(alpha = 0.94f)
      )
    )
  }

  val topHighlightBrush = if (noorColors.isDark) {
    Brush.horizontalGradient(
      colors = listOf(
        noorColors.cardBorder.copy(alpha = 0.7f),
        noorColors.primaryGold.copy(alpha = 0.35f),
        noorColors.cardBorder.copy(alpha = 0.7f)
      )
    )
  } else {
    Brush.horizontalGradient(
      colors = listOf(
        noorColors.cardBorder.copy(alpha = 0.8f),
        noorColors.primaryGold.copy(alpha = 0.4f),
        noorColors.cardBorder.copy(alpha = 0.8f)
      )
    )
  }

  Column(
    modifier = modifier
      .fillMaxWidth()
      .background(frostBrush)
      .testTag("home_bottom_nav_bar")
  ) {
    // Luminous frosted glass top hairline
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .height(1.dp)
        .background(topHighlightBrush)
    )

    NavigationBar(
      containerColor = Color.Transparent,
      tonalElevation = 0.dp,
      windowInsets = WindowInsets.navigationBars
    ) {
      HomeTab.entries.forEach { tab ->
        val isSelected = selectedTab == tab
        NavigationBarItem(
          selected = isSelected,
          onClick = { onTabSelected(tab) },
          modifier = Modifier.testTag("bottom_nav_${tab.name.lowercase()}"),
          icon = {
            Icon(
              imageVector = tab.icon(),
              contentDescription = tab.label,
              modifier = Modifier.size(22.dp)
            )
          },
          label = {
            Text(
              text = tab.label,
              fontFamily = OutfitFontFamily,
              style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                fontSize = 11.sp
              ),
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
          },
          colors = NavigationBarItemDefaults.colors(
            selectedIconColor = if (noorColors.isDark) noorColors.primaryGold else noorColors.emeraldAccent,
            selectedTextColor = if (noorColors.isDark) noorColors.primaryGold else noorColors.emeraldAccent,
            indicatorColor = if (noorColors.isDark) {
              noorColors.primaryGold.copy(alpha = 0.16f)
            } else {
              noorColors.emeraldAccent.copy(alpha = 0.12f)
            },
            unselectedIconColor = noorColors.mutedText,
            unselectedTextColor = noorColors.mutedText
          )
        )
      }
    }
  }
}

private fun HomeTab.icon(): ImageVector = when (this) {
  HomeTab.SURAH -> Icons.AutoMirrored.Filled.MenuBook
  HomeTab.PARAH -> Icons.Default.Layers
  HomeTab.SEARCH -> Icons.Default.Search
  HomeTab.MUSHAF -> Icons.Default.AutoStories
  HomeTab.BOOKMARKS -> Icons.Default.Bookmark
}
