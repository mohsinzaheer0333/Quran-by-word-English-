package com.example.ui.home.tabs

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.material3.LocalTextStyle
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.Ayah
import com.example.model.MushafScript
import com.example.model.SurahInfo
import com.example.ui.home.components.QuickActionRow
import com.example.ui.home.components.SmartAyahJumpBanner
import com.example.ui.home.components.SmartAyahJumpMatch
import com.example.ui.home.components.SmartAyahJumpParser
import com.example.ui.home.components.SurahCard
import com.example.ui.theme.IndoPakMushafDisplayFormatter
import com.example.ui.theme.LocalIndoPakFontFamily
import com.example.ui.theme.LocalNoorColors
import com.example.ui.theme.MerriweatherFontFamily
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.lineHeightMultiplier
import com.example.ui.theme.quranFontFamily
import com.example.ui.theme.quranFontWeight

private val QuickSearchSuggestions = listOf("Mercy", "Patience", "Guidance", "Forgiveness", "الرحمن", "الحمد")
private val ResultCardShape = RoundedCornerShape(16.dp)

@Composable
fun SearchTabContent(
  query: String,
  results: List<Ayah>,
  isSearching: Boolean,
  surahs: List<SurahInfo>,
  notesCount: Int,
  mushafScript: MushafScript,
  onQueryChange: (String) -> Unit,
  onOpenAyah: (surahNumber: Int, ayahIndex: Int) -> Unit,
  onFindAyahClick: () -> Unit,
  onMyNotesClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  val noorColors = LocalNoorColors.current

  val smartJumpMatch = remember(query, surahs) {
    SmartAyahJumpParser.parse(query, surahs)
  }

  val matchingSurahs = remember(query, surahs, smartJumpMatch) {
    val q = query.trim().lowercase()
    when {
      q.isEmpty() -> emptyList()
      smartJumpMatch is SmartAyahJumpMatch.Valid ->
        surahs.filter { it.number == smartJumpMatch.surahNumber }
      smartJumpMatch is SmartAyahJumpMatch.OutOfRange ->
        surahs.filter { it.number == smartJumpMatch.surahNumber }
      else -> surahs.filter {
        it.nameSimple.lowercase().contains(q) ||
          it.nameArabic.contains(q) ||
          it.number.toString() == q
      }.take(6)
    }
  }

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background)
      .testTag("search_tab_content")
  ) {
    // Search Bar, Smart Ayah Jump Banner, Quick Tools (Find Ayah & My Notes) & Suggestions Header
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      Column {
        Text(
          text = "Search & Study Tools",
          fontFamily = OutfitFontFamily,
          style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
          color = MaterialTheme.colorScheme.onBackground
        )
        Text(
          text = "Jump to Surah:Ayah, filter Surahs, or search all 6,236 verses",
          fontFamily = OutfitFontFamily,
          style = MaterialTheme.typography.bodySmall,
          color = noorColors.mutedText
        )
      }

      // Unified Search Surah or Jump (e.g. 2:255) & Keyword Input Bar
      OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        placeholder = {
          Text(
            text = "Search Surah or jump (e.g. 2:255)...",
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
          if (query.isNotEmpty()) {
            IconButton(
              onClick = { onQueryChange("") },
              modifier = Modifier.testTag("search_clear_button")
            ) {
              Icon(
                imageVector = Icons.Default.Close,
                contentDescription = "Clear search",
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
              onOpenAyah(match.surahNumber, (match.ayahNumber - 1).coerceAtLeast(0))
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
          .testTag("quran_keyword_search_input")
      )

      // Gold-bordered "Jump to Ayah" banner revealed when typing Surah:Ayah (e.g. 2:255)
      AnimatedVisibility(
        visible = smartJumpMatch != SmartAyahJumpMatch.None,
        enter = expandVertically() + fadeIn(),
        exit = shrinkVertically() + fadeOut()
      ) {
        SmartAyahJumpBanner(
          match = smartJumpMatch,
          onJumpToAyah = { surahNumber, ayahIndex ->
            onOpenAyah(surahNumber, ayahIndex)
          }
        )
      }

      // Moved Tools: Find Ayah & My Notes
      QuickActionRow(
        notesCount = notesCount,
        onFindAyahClick = onFindAyahClick,
        onMyNotesClick = onMyNotesClick
      )

      // Quick keyword chips
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        QuickSearchSuggestions.forEach { chip ->
          Box(
            modifier = Modifier
              .clip(RoundedCornerShape(10.dp))
              .background(noorColors.badgeBackground)
              .border(1.dp, noorColors.badgeBorder, RoundedCornerShape(10.dp))
              .clickable { onQueryChange(chip) }
              .padding(horizontal = 12.dp, vertical = 6.dp)
          ) {
            Text(
              text = chip,
              fontFamily = OutfitFontFamily,
              style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
              color = noorColors.badgeText
            )
          }
        }
      }
    }

    // Results Body
    when {
      isSearching && matchingSurahs.isEmpty() -> {
        Box(
          modifier = Modifier.fillMaxSize(),
          contentAlignment = Alignment.Center
        ) {
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator(
              color = if (noorColors.isDark) noorColors.primaryGold else MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
              text = "Searching 6,236 verses...",
              style = MaterialTheme.typography.bodySmall,
              color = noorColors.mutedText
            )
          }
        }
      }

      query.trim().isEmpty() -> {
        Box(
          modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
          contentAlignment = Alignment.Center
        ) {
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
              imageVector = Icons.Default.Search,
              contentDescription = null,
              tint = if (noorColors.isDark) noorColors.primaryGold else MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(44.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
              text = "Instant Offline Quran Search",
              fontFamily = OutfitFontFamily,
              style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
              color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
              text = "Search a Surah name or number, jump to Surah:Ayah (e.g. 2:255), or search English & Arabic keywords.",
              fontFamily = OutfitFontFamily,
              style = MaterialTheme.typography.bodySmall,
              color = noorColors.mutedText,
              textAlign = TextAlign.Center
            )
          }
        }
      }

      matchingSurahs.isEmpty() && results.isEmpty() && !isSearching && smartJumpMatch == SmartAyahJumpMatch.None -> {
        Box(
          modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
          contentAlignment = Alignment.Center
        ) {
          Text(
            text = "No Surahs or verses matched \"$query\". Try another name, reference (e.g. 2:255), or keyword.",
            style = MaterialTheme.typography.bodyMedium,
            color = noorColors.mutedText,
            textAlign = TextAlign.Center
          )
        }
      }

      else -> {
        LazyColumn(
          modifier = Modifier
            .fillMaxSize()
            .testTag("search_results_list"),
          contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
          if (matchingSurahs.isNotEmpty()) {
            item(key = "matching_surahs_header") {
              Text(
                text = "MATCHING SURAHS (${matchingSurahs.size})",
                fontFamily = OutfitFontFamily,
                style = MaterialTheme.typography.labelSmall.copy(
                  letterSpacing = 1.sp,
                  fontWeight = FontWeight.Bold
                ),
                color = noorColors.mutedText
              )
            }
            items(matchingSurahs, key = { "search_surah_${it.number}" }) { surah ->
              SurahCard(
                surah = surah,
                mushafScript = mushafScript,
                onClick = { onOpenAyah(surah.number, 0) }
              )
            }
          }

          if (results.isNotEmpty()) {
            item(key = "matching_verses_header") {
              Text(
                text = "MATCHING VERSES (${results.size}${if (results.size >= 80) "+" else ""})",
                fontFamily = OutfitFontFamily,
                style = MaterialTheme.typography.labelSmall.copy(
                  letterSpacing = 1.sp,
                  fontWeight = FontWeight.Bold
                ),
                color = noorColors.mutedText,
                modifier = Modifier.padding(top = if (matchingSurahs.isNotEmpty()) 6.dp else 0.dp)
              )
            }
            items(results, key = { it.verseKey }) { ayah ->
              SearchResultCard(
                ayah = ayah,
                mushafScript = mushafScript,
                onClick = { onOpenAyah(ayah.surahNumber, (ayah.ayahNumber - 1).coerceAtLeast(0)) }
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun SearchResultCard(
  ayah: Ayah,
  mushafScript: MushafScript,
  onClick: () -> Unit
) {
  val noorColors = LocalNoorColors.current

  Column(
    modifier = Modifier
      .fillMaxWidth()
      .clip(ResultCardShape)
      .background(noorColors.innerCardBackground)
      .border(1.dp, noorColors.cardBorder, ResultCardShape)
      .clickable(onClick = onClick)
      .padding(14.dp)
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.weight(1f)
      ) {
        Box(
          modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(noorColors.badgeBackground)
            .border(1.dp, noorColors.badgeBorder, RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp, vertical = 3.dp)
        ) {
          Text(
            text = ayah.verseKey,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = noorColors.badgeText
          )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = "${ayah.surahNameEnglish} (${ayah.surahNameArabic})",
          style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )
      }
      Text(
        text = "Juz ${ayah.juzNumber}",
        style = MaterialTheme.typography.labelSmall,
        color = noorColors.mutedText
      )
    }

    Spacer(modifier = Modifier.height(10.dp))

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
      if (mushafScript == MushafScript.INDOPAK) {
        val rawIndoPak = remember(ayah.arabicTextIndopak, ayah.arabicText, ayah.words) {
          IndoPakMushafDisplayFormatter.resolveIndoPakVerseText(ayah)
        }
        val formattedIndoPak = remember(rawIndoPak) {
          IndoPakMushafDisplayFormatter.formatForCompose(rawText = rawIndoPak)
        }
        Text(
          text = formattedIndoPak.annotatedString,
          inlineContent = formattedIndoPak.inlineContent,
          fontFamily = LocalIndoPakFontFamily.current,
          fontWeight = FontWeight.Normal,
          fontSize = 21.sp,
          lineHeight = (21f * 2.10f).sp,
          color = noorColors.fullAyahArabicText,
          textAlign = TextAlign.Right,
          style = LocalTextStyle.current.copy(
            platformStyle = PlatformTextStyle(includeFontPadding = true)
          ),
          modifier = Modifier.fillMaxWidth()
        )
      } else {
        Text(
          text = ayah.arabicTextFor(mushafScript),
          fontFamily = mushafScript.quranFontFamily(),
          fontWeight = mushafScript.quranFontWeight(),
          fontSize = 21.sp,
          lineHeight = (21f * mushafScript.lineHeightMultiplier()).sp,
          color = noorColors.fullAyahArabicText,
          textAlign = TextAlign.Right,
          modifier = Modifier.fillMaxWidth()
        )
      }
    }

    Spacer(modifier = Modifier.height(8.dp))

    Text(
      text = ayah.englishTranslation,
      style = MaterialTheme.typography.bodyMedium.copy(fontFamily = MerriweatherFontFamily),
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      maxLines = 3,
      overflow = TextOverflow.Ellipsis
    )
  }
}
