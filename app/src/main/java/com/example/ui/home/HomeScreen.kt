package com.example.ui.home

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import java.util.Locale
import com.example.ui.brand.AppIconView
import com.example.ui.home.components.ContinueReadingCard
import com.example.ui.home.components.FindAyahDialog
import com.example.ui.home.components.HomeBottomNavBar
import com.example.ui.home.components.JuzCard
import com.example.ui.home.components.MushafScriptSwitcher
import com.example.ui.home.components.SettingsBottomSheetDrawer
import com.example.ui.home.components.SurahCard
import com.example.ui.home.tabs.BookmarksTabContent
import com.example.ui.home.tabs.MushafTabContent
import com.example.ui.home.tabs.SearchTabContent
import com.example.ui.theme.LocalNoorColors
import com.example.ui.theme.OutfitFontFamily

@Composable
fun HomeScreen(
  viewModel: HomeViewModel,
  onOpenSurah: (surahNumber: Int, ayahIndex: Int) -> Unit,
  onOpenJuz: (juzNumber: Int, ayahIndex: Int) -> Unit,
  onOpenNotes: () -> Unit,
  onOpenSettings: () -> Unit,
  onOpenAboutSourcesLicenses: () -> Unit = {},
  modifier: Modifier = Modifier
) {
  val lastRead by viewModel.lastRead.collectAsStateWithLifecycle()
  val mushafScript by viewModel.mushafScript.collectAsStateWithLifecycle()
  val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
  val surahList by viewModel.surahList.collectAsStateWithLifecycle()
  val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
  val searchResults by viewModel.searchResults.collectAsStateWithLifecycle()
  val isSearching by viewModel.isSearching.collectAsStateWithLifecycle()
  val mushafPaperMode by viewModel.mushafPaperMode.collectAsStateWithLifecycle()
  val tajweedEnabled by viewModel.tajweedEnabled.collectAsStateWithLifecycle()
  val mushafEditionData by viewModel.mushafEditionData.collectAsStateWithLifecycle()
  val currentMushafPage by viewModel.currentMushafPage.collectAsStateWithLifecycle()
  val isMushafLoading by viewModel.isMushafLoading.collectAsStateWithLifecycle()
  val allBookmarks by viewModel.allBookmarks.collectAsStateWithLifecycle()
  val allNotes by viewModel.allNotes.collectAsStateWithLifecycle()
  val arabicFontSize by viewModel.arabicFontSize.collectAsStateWithLifecycle()
  val showWordTransliteration by viewModel.showWordTransliteration.collectAsStateWithLifecycle()
  val speakEnglishAfterWord by viewModel.speakEnglishAfterWord.collectAsStateWithLifecycle()

  val noorColors = LocalNoorColors.current
  var showFindAyahDialog by remember { mutableStateOf(false) }
  var showSettingsDrawer by remember { mutableStateOf(false) }

  val lastReadSurahTotalAyahs = remember(surahList, lastRead.surahNumber) {
    surahList.firstOrNull { it.number == lastRead.surahNumber }?.versesCount ?: 7
  }

  Scaffold(
    containerColor = MaterialTheme.colorScheme.background,
    topBar = {
      HomeTopHeader(
        isDark = noorColors.isDark,
        onToggleTheme = { viewModel.toggleTheme() },
        onOpenSettings = { showSettingsDrawer = true }
      )
    },
    bottomBar = {
      HomeBottomNavBar(
        selectedTab = selectedTab,
        onTabSelected = { tab -> viewModel.selectTab(tab) }
      )
    },
    modifier = modifier
  ) { innerPadding ->
    when (selectedTab) {
      HomeTab.SURAH, HomeTab.PARAH -> {
        // Allow Surah/Parah cards to scroll smoothly beneath the frosted glass bottom nav bar
        LazyColumn(
          modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(top = innerPadding.calculateTopPadding())
            .testTag(if (selectedTab == HomeTab.SURAH) "home_surah_list" else "home_juz_list"),
          contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 14.dp,
            bottom = innerPadding.calculateBottomPadding() + 18.dp
          ),
          verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
          // 1. Sleek 84.dp "Continue Reading" Card with Circular Progress Ring
          item(key = "continue_reading_card") {
            ContinueReadingCard(
              lastRead = lastRead,
              totalAyahsInSurah = lastReadSurahTotalAyahs,
              mushafScript = mushafScript,
              onContinueClick = {
                onOpenSurah(lastRead.surahNumber, (lastRead.ayahNumber - 1).coerceAtLeast(0))
              }
            )
          }

          // 2. Compact 2-Column Mushaf Script Switcher (Uthmani & Indo-Pak)
          item(key = "mushaf_script_switcher") {
            MushafScriptSwitcher(
              selectedScript = mushafScript,
              onSelectScript = { script -> viewModel.setMushafScript(script) }
            )
          }

          // 3. Section Header — Unified Roboto Header & Subtitle on BOTH Surah and Parah/Juz tabs
          item(key = "list_section_header") {
            val surahCount = if (surahList.isNotEmpty()) surahList.size else 114
            val parahCount = if (viewModel.juzList.isNotEmpty()) viewModel.juzList.size else 30
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(top = 2.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Column(
                modifier = Modifier
                  .weight(1f)
                  .padding(end = 10.dp)
              ) {
                Text(
                  text = if (selectedTab == HomeTab.SURAH) {
                    String.format(Locale.US, "All %d Surahs", surahCount)
                  } else {
                    String.format(Locale.US, "All %d Parahs", parahCount)
                  },
                  fontFamily = FontFamily.SansSerif,
                  fontSize = 18.sp,
                  fontWeight = FontWeight.Bold,
                  lineHeight = 23.sp,
                  color = MaterialTheme.colorScheme.onBackground,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                  text = "Read word-by-word English & full translation",
                  fontFamily = FontFamily.SansSerif,
                  fontSize = 12.5.sp,
                  fontWeight = FontWeight.Normal,
                  lineHeight = 16.sp,
                  color = noorColors.mutedText,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis
                )
              }

              Box(
                modifier = Modifier
                  .clip(RoundedCornerShape(999.dp))
                  .background(noorColors.homeSubtleSurface)
                  .border(1.dp, noorColors.cardBorder, RoundedCornerShape(999.dp))
                  .padding(horizontal = 10.dp, vertical = 5.dp)
              ) {
                Text(
                  text = if (selectedTab == HomeTab.SURAH) {
                    String.format(Locale.US, "%d Surahs", surahCount)
                  } else {
                    String.format(Locale.US, "%d Parahs", parahCount)
                  },
                  fontFamily = FontFamily.SansSerif,
                  fontSize = 11.5.sp,
                  fontWeight = FontWeight.Bold,
                  color = if (noorColors.isDark) noorColors.primaryGold else noorColors.emeraldAccent,
                  maxLines = 1
                )
              }
            }
          }

          // 4. Primary List: 114 Surahs OR 30 Parahs (Unified Style 5 Cards + Dynamic Script Font)
          if (selectedTab == HomeTab.SURAH) {
            items(
              items = surahList,
              key = { "surah_${it.number}" },
              contentType = { "surah_card" }
            ) { surah ->
              SurahCard(
                surah = surah,
                mushafScript = mushafScript,
                onClick = { onOpenSurah(surah.number, 0) }
              )
            }
          } else {
            items(
              items = viewModel.juzList,
              key = { "juz_${it.number}" },
              contentType = { "juz_card" }
            ) { juz ->
              JuzCard(
                juz = juz,
                mushafScript = mushafScript,
                onClick = { onOpenJuz(juz.number, 0) }
              )
            }
          }
        }
      }

      HomeTab.SEARCH -> {
        Box(
          modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(innerPadding)
        ) {
          SearchTabContent(
            query = searchQuery,
            results = searchResults,
            isSearching = isSearching,
            surahs = surahList,
            notesCount = allNotes.size,
            mushafScript = mushafScript,
            onQueryChange = { viewModel.updateSearchQuery(it) },
            onOpenAyah = { surahNum, ayahIdx -> onOpenSurah(surahNum, ayahIdx) },
            onFindAyahClick = { showFindAyahDialog = true },
            onMyNotesClick = onOpenNotes
          )
        }
      }

      HomeTab.MUSHAF -> {
        Box(
          modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(innerPadding)
        ) {
          val isCurrentMushafBookmarked = allBookmarks.any {
            it.isMushafPage && it.mushafPageNumber == currentMushafPage
          }
          MushafTabContent(
            edition = mushafEditionData,
            isLoading = isMushafLoading,
            currentPage = currentMushafPage,
            selectedScript = mushafScript,
            paperMode = mushafPaperMode,
            tajweedEnabled = tajweedEnabled,
            surahs = surahList,
            juzList = viewModel.juzList,
            isCurrentPageBookmarked = isCurrentMushafBookmarked,
            onSelectScript = { script -> viewModel.setMushafScript(script) },
            onSelectPaperMode = { mode -> viewModel.setMushafPaperMode(mode) },
            onToggleTajweed = { viewModel.toggleTajweedEnabled() },
            onPageChanged = { page -> viewModel.setMushafPage(page) },
            onToggleBookmark = { pageData, surah -> viewModel.toggleMushafPageBookmark(pageData, surah) }
          )
        }
      }

      HomeTab.BOOKMARKS -> {
        Box(
          modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(innerPadding)
        ) {
          BookmarksTabContent(
            bookmarks = allBookmarks,
            mushafScript = mushafScript,
            onOpenAyah = { surahNum, ayahIdx -> onOpenSurah(surahNum, ayahIdx) },
            onOpenMushafPage = { pageNum, surahNum -> viewModel.openMushafBookmark(pageNum, surahNum) },
            onDeleteBookmark = { id -> viewModel.deleteBookmark(id) }
          )
        }
      }
    }
  }

  if (showFindAyahDialog) {
    FindAyahDialog(
      surahs = surahList,
      onDismiss = { showFindAyahDialog = false },
      onJumpToAyah = { surahNumber, ayahIndex ->
        showFindAyahDialog = false
        onOpenSurah(surahNumber, ayahIndex)
      }
    )
  }

  if (showSettingsDrawer) {
    SettingsBottomSheetDrawer(
      arabicFontSize = arabicFontSize,
      mushafScript = mushafScript,
      showWordTransliteration = showWordTransliteration,
      speakEnglishAfterWord = speakEnglishAfterWord,
      onDecreaseArabicFont = { viewModel.adjustArabicFontSize(-2f) },
      onIncreaseArabicFont = { viewModel.adjustArabicFontSize(2f) },
      onToggleWordTransliteration = { viewModel.setShowWordTransliteration(it) },
      onToggleSpeakEnglishAfterWord = { viewModel.setSpeakEnglishAfterWord(it) },
      onOpenFullSettings = onOpenSettings,
      onOpenAboutSourcesLicenses = onOpenAboutSourcesLicenses,
      onDismiss = { showSettingsDrawer = false }
    )
  }
}

/**
 * Main Home Screen Top Header:
 * - App logo badge on left + "Quran Word by Word" title
 * - Circular Dark/Light Theme toggle & circular Settings gear buttons on right
 */
@Composable
private fun HomeTopHeader(
  isDark: Boolean,
  onToggleTheme: () -> Unit,
  onOpenSettings: () -> Unit
) {
  val noorColors = LocalNoorColors.current

  Column(
    modifier = Modifier
      .fillMaxWidth()
      .background(MaterialTheme.colorScheme.surface)
      .statusBarsPadding()
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 12.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      // App logo badge + title on the left
      Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
          .weight(1f)
          .padding(end = 10.dp)
      ) {
        AppIconView(size = 38.dp)
        Spacer(modifier = Modifier.width(11.dp))
        Column {
          Text(
            text = "Quran Word by Word",
            fontFamily = OutfitFontFamily,
            style = MaterialTheme.typography.titleMedium.copy(
              fontWeight = FontWeight.Bold,
              fontSize = 17.sp
            ),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
          Text(
            text = "English Translation",
            fontFamily = OutfitFontFamily,
            style = MaterialTheme.typography.labelSmall,
            fontSize = 11.5.sp,
            color = noorColors.primaryGold,
            maxLines = 1
          )
        }
      }

      // Tap-to-Cycle Crescent Moon & Star Theme Pill + Settings gear button on the right
      Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        com.example.ui.theme.CrescentThemeCyclePillButton(
          appTheme = noorColors.appTheme,
          onClick = onToggleTheme,
          modifier = Modifier.testTag("theme_toggle_button")
        )

        CircularHeaderActionButton(
          icon = Icons.Default.Settings,
          contentDescription = "Settings",
          iconTint = if (isDark) noorColors.primaryGold else noorColors.emeraldAccent,
          onClick = onOpenSettings,
          modifier = Modifier.testTag("home_settings_button")
        )
      }
    }

    // Subtle hairline bottom border
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .height(1.dp)
        .background(noorColors.cardBorder)
    )
  }
}

@Composable
private fun CircularHeaderActionButton(
  icon: ImageVector,
  contentDescription: String,
  iconTint: androidx.compose.ui.graphics.Color,
  onClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  val noorColors = LocalNoorColors.current

  Box(
    modifier = modifier
      .minimumInteractiveComponentSize()
      .size(40.dp)
      .clip(CircleShape)
      .background(noorColors.homeSubtleSurface)
      .border(1.dp, noorColors.cardBorder, CircleShape)
      .clickable(onClick = onClick),
    contentAlignment = Alignment.Center
  ) {
    Icon(
      imageVector = icon,
      contentDescription = contentDescription,
      tint = iconTint,
      modifier = Modifier.size(20.dp)
    )
  }
}
