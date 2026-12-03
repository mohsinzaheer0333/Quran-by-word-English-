package com.example.ui.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.brand.AppIconView
import com.example.ui.home.components.ContinueReadingCard
import com.example.ui.home.components.DailyVerseCard
import com.example.ui.home.components.FindAyahDialog
import com.example.ui.home.components.HomeBottomNavBar
import com.example.ui.home.components.JuzCard
import com.example.ui.home.components.MushafScriptSwitcher
import com.example.ui.home.components.QuickActionRow
import com.example.ui.home.components.SettingsBottomSheetDrawer
import com.example.ui.home.components.SmartAyahJumpBanner
import com.example.ui.home.components.SmartAyahJumpMatch
import com.example.ui.home.components.SmartAyahJumpParser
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
  modifier: Modifier = Modifier
) {
  val lastRead by viewModel.lastRead.collectAsStateWithLifecycle()
  val mushafScript by viewModel.mushafScript.collectAsStateWithLifecycle()
  val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
  val surahList by viewModel.surahList.collectAsStateWithLifecycle()
  val filterQuery by viewModel.filterQuery.collectAsStateWithLifecycle()
  val dailyVerse by viewModel.dailyVerse.collectAsStateWithLifecycle()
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

  val smartJumpMatch = remember(filterQuery, surahList) {
    SmartAyahJumpParser.parse(filterQuery, surahList)
  }

  val filteredSurahs = remember(surahList, filterQuery, smartJumpMatch) {
    val q = filterQuery.trim().lowercase()
    when {
      q.isEmpty() -> surahList
      smartJumpMatch is SmartAyahJumpMatch.Valid ->
        surahList.filter { it.number == smartJumpMatch.surahNumber }
      smartJumpMatch is SmartAyahJumpMatch.OutOfRange ->
        surahList.filter { it.number == smartJumpMatch.surahNumber }
      else -> surahList.filter {
        it.nameSimple.lowercase().contains(q) ||
          it.nameArabic.contains(q) ||
          it.number.toString() == q ||
          it.revelationPlace.lowercase().contains(q)
      }
    }
  }

  val filteredJuzList = remember(viewModel.juzList, filterQuery) {
    val q = filterQuery.trim().lowercase()
    if (q.isEmpty()) viewModel.juzList
    else viewModel.juzList.filter {
      it.transliteration.lowercase().contains(q) ||
        it.arabicName.contains(q) ||
        it.startSurahName.lowercase().contains(q) ||
        it.endSurahName.lowercase().contains(q) ||
        it.number.toString() == q
    }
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
          verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
          // 1. Luxury Emerald "Continue Reading" Hero Card
          item(key = "continue_reading_card") {
            ContinueReadingCard(
              lastRead = lastRead,
              onContinueClick = {
                onOpenSurah(lastRead.surahNumber, (lastRead.ayahNumber - 1).coerceAtLeast(0))
              }
            )
          }

          // 2. Visual Dual Script Switcher (IndoPakMushaf & KFGQPCUthmanic live samples)
          item(key = "mushaf_script_switcher") {
            MushafScriptSwitcher(
              selectedScript = mushafScript,
              onSelectScript = { script -> viewModel.setMushafScript(script) }
            )
          }

          // 3. Daily Verse Card (Active script Arabic + clean English translation)
          item(key = "daily_verse_card") {
            DailyVerseCard(
              ayah = dailyVerse,
              mushafScript = mushafScript,
              onClick = {
                onOpenSurah(dailyVerse.surahNumber, (dailyVerse.ayahNumber - 1).coerceAtLeast(0))
              }
            )
          }

          // 4. 2-Column Quick Action Row: Find Ayah & My Notes
          item(key = "quick_action_row") {
            QuickActionRow(
              notesCount = allNotes.size,
              onFindAyahClick = { showFindAyahDialog = true },
              onMyNotesClick = onOpenNotes
            )
          }

          // 5. Unified Search & Smart Ayah Jump Bar (e.g., Surah name, number, or "2:255")
          item(key = "home_filter_bar") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
              OutlinedTextField(
                value = filterQuery,
                onValueChange = { viewModel.updateFilterQuery(it) },
                placeholder = {
                  Text(
                    text = if (selectedTab == HomeTab.SURAH) {
                      "Search Surah or jump (e.g. 2:255)..."
                    } else {
                      "Search Parah or jump (e.g. 2:255)..."
                    },
                    fontFamily = OutfitFontFamily,
                    style = MaterialTheme.typography.bodyMedium,
                    color = noorColors.mutedText
                  )
                },
                leadingIcon = {
                  Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = null,
                    tint = if (noorColors.isDark) noorColors.primaryGold else noorColors.emeraldAccent
                  )
                },
                trailingIcon = {
                  if (filterQuery.isNotEmpty()) {
                    IconButton(
                      onClick = { viewModel.updateFilterQuery("") },
                      modifier = Modifier.testTag("home_filter_clear_button")
                    ) {
                      Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Clear filter",
                        tint = noorColors.mutedText
                      )
                    }
                  }
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(
                  onSearch = {
                    val match = smartJumpMatch
                    if (match is SmartAyahJumpMatch.Valid) {
                      onOpenSurah(match.surahNumber, (match.ayahNumber - 1).coerceAtLeast(0))
                    }
                  }
                ),
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                  focusedBorderColor = if (noorColors.isDark) noorColors.primaryGold else noorColors.emeraldAccent,
                  unfocusedBorderColor = noorColors.cardBorder,
                  focusedContainerColor = MaterialTheme.colorScheme.surface,
                  unfocusedContainerColor = noorColors.homeSubtleSurface
                ),
                modifier = Modifier
                  .fillMaxWidth()
                  .testTag("home_filter_input")
              )

              // Gold-bordered "Jump to Ayah" banner revealed when typing Surah:Ayah (e.g., 2:255)
              AnimatedVisibility(
                visible = smartJumpMatch != SmartAyahJumpMatch.None,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
              ) {
                SmartAyahJumpBanner(
                  match = smartJumpMatch,
                  onJumpToAyah = { surahNumber, ayahIndex ->
                    onOpenSurah(surahNumber, ayahIndex)
                  }
                )
              }
            }
          }

          // 6. Section Header
          item(key = "list_section_header") {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(top = 2.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Column {
                Text(
                  text = if (selectedTab == HomeTab.SURAH) "All 114 Surahs" else "The 30 Parah (Juz)",
                  fontFamily = OutfitFontFamily,
                  style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                  color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                  text = if (selectedTab == HomeTab.SURAH) {
                    "Read word-by-word English & full translation"
                  } else {
                    "Explore the Holy Quran section by section"
                  },
                  fontFamily = OutfitFontFamily,
                  style = MaterialTheme.typography.bodySmall,
                  color = noorColors.mutedText
                )
              }

              Box(
                modifier = Modifier
                  .clip(RoundedCornerShape(10.dp))
                  .background(noorColors.homeSubtleSurface)
                  .border(1.dp, noorColors.cardBorder, RoundedCornerShape(10.dp))
                  .padding(horizontal = 10.dp, vertical = 5.dp)
              ) {
                Text(
                  text = if (selectedTab == HomeTab.SURAH) {
                    "${filteredSurahs.size} Surahs"
                  } else {
                    "${filteredJuzList.size} Parah"
                  },
                  fontFamily = OutfitFontFamily,
                  style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                  color = if (noorColors.isDark) noorColors.primaryGold else noorColors.emeraldAccent
                )
              }
            }
          }

          // 7. Primary List: 114 Surahs OR 30 Parah (Juz)
          if (selectedTab == HomeTab.SURAH) {
            items(
              items = filteredSurahs,
              key = { "surah_${it.number}" },
              contentType = { "surah_card" }
            ) { surah ->
              SurahCard(
                surah = surah,
                onClick = { onOpenSurah(surah.number, 0) }
              )
            }
          } else {
            items(
              items = filteredJuzList,
              key = { "juz_${it.number}" },
              contentType = { "juz_card" }
            ) { juz ->
              JuzCard(
                juz = juz,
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
            mushafScript = mushafScript,
            onQueryChange = { viewModel.updateSearchQuery(it) },
            onOpenAyah = { surahNum, ayahIdx -> onOpenSurah(surahNum, ayahIdx) }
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
