package com.example.ui.bookmarks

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.Color
import com.example.data.local.BookmarkEntity
import com.example.model.MushafScript
import com.example.ui.theme.IndoPakMushafDisplayFormatter
import com.example.ui.theme.LocalIndoPakFontFamily
import com.example.ui.theme.LocalNoorColors
import com.example.ui.theme.quranFontFamily

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookmarksScreen(
  bookmarks: List<BookmarkEntity>,
  onOpenAyah: (Int, Int) -> Unit,
  onDeleteBookmark: (Long) -> Unit,
  onNavigateBack: () -> Unit,
  mushafScript: MushafScript = MushafScript.UTHMANI,
  modifier: Modifier = Modifier
) {
  BackHandler {
    onNavigateBack()
  }

  val noorColors = LocalNoorColors.current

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
              text = "Saved Bookmarks",
              style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
              color = MaterialTheme.colorScheme.onSurface
            )
          },
          navigationIcon = {
            IconButton(
              onClick = onNavigateBack,
              modifier = Modifier.testTag("bookmarks_back_button")
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                tint = MaterialTheme.colorScheme.onSurface
              )
            }
          },
          colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Color.Transparent
          )
        )
        if (noorColors.isDark) {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .height(1.dp)
              .background(noorColors.cardBorder)
          )
        }
      }
    },
    modifier = modifier
  ) { innerPadding ->
    Box(
      modifier = Modifier
        .fillMaxSize()
        .background(MaterialTheme.colorScheme.background)
        .padding(innerPadding)
    ) {
      if (bookmarks.isEmpty()) {
        Column(
          modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.Center
        ) {
          Box(
            modifier = Modifier
              .size(72.dp)
              .clip(CircleShape)
              .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
          ) {
            Icon(
              imageVector = Icons.Default.BookmarkBorder,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(36.dp)
            )
          }

          Spacer(modifier = Modifier.height(16.dp))

          Text(
            text = "No Bookmarks Saved",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface
          )

          Spacer(modifier = Modifier.height(8.dp))

          Text(
            text = "While reading any Ayah, tap the bookmark icon to save it here for quick access.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 16.dp)
          )
        }
      } else {
        LazyColumn(
          modifier = Modifier
            .fillMaxSize()
            .testTag("bookmarks_list"),
          contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
          items(
            items = bookmarks,
            key = { it.id }
          ) { bookmark ->
            BookmarkItemCard(
              bookmark = bookmark,
              mushafScript = mushafScript,
              onClick = {
                onOpenAyah(bookmark.juzNumber, (bookmark.ayahNumber - 1).coerceAtLeast(0))
              },
              onDelete = { onDeleteBookmark(bookmark.id) }
            )
          }
        }
      }
    }
  }
}

@Composable
private fun BookmarkItemCard(
  bookmark: BookmarkEntity,
  mushafScript: MushafScript,
  onClick: () -> Unit,
  onDelete: () -> Unit,
  modifier: Modifier = Modifier
) {
  val noorColors = LocalNoorColors.current

  Card(
    modifier = modifier
      .fillMaxWidth()
      .testTag("bookmark_card_${bookmark.id}")
      .clip(RoundedCornerShape(16.dp))
      .clickable { onClick() },
    colors = CardDefaults.cardColors(
      containerColor = noorColors.innerCardBackground
    ),
    elevation = CardDefaults.cardElevation(defaultElevation = if (noorColors.isDark) 0.dp else 1.5.dp)
  ) {
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .border(
          width = 1.dp,
          color = noorColors.cardBorder,
          shape = RoundedCornerShape(16.dp)
        )
        .padding(16.dp)
    ) {
      Column(modifier = Modifier.fillMaxWidth()) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
              modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(noorColors.badgeBackground)
                .then(
                  if (noorColors.isDark) {
                    Modifier.border(1.dp, noorColors.badgeBorder, RoundedCornerShape(8.dp))
                  } else {
                    Modifier
                  }
                )
                .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
              Text(
                text = "Juz ${bookmark.juzNumber}",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = noorColors.badgeText
              )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Text(
              text = "${bookmark.surahNameEnglish}, Ayah ${bookmark.ayahNumber}",
              style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
              color = MaterialTheme.colorScheme.onSurface
            )
          }

          IconButton(
            onClick = onDelete,
            modifier = Modifier.size(36.dp)
          ) {
            Icon(
              imageVector = Icons.Default.DeleteOutline,
              contentDescription = "Delete Bookmark",
              tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
          }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Arabic text snippet
        if (mushafScript == MushafScript.INDOPAK) {
          val formattedBookmark = remember(bookmark.arabicTextPreview) {
            IndoPakMushafDisplayFormatter.formatForCompose(rawText = bookmark.arabicTextPreview)
          }
          Text(
            text = formattedBookmark.annotatedString,
            inlineContent = formattedBookmark.inlineContent,
            fontFamily = LocalIndoPakFontFamily.current,
            fontWeight = FontWeight.Normal,
            fontSize = 20.sp,
            lineHeight = (20f * 2.05f).sp,
            color = if (noorColors.isDark) noorColors.fullAyahArabicText else MaterialTheme.colorScheme.primary,
            style = LocalTextStyle.current.copy(
              platformStyle = PlatformTextStyle(includeFontPadding = true)
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
        } else {
          Text(
            text = bookmark.arabicTextPreview,
            fontFamily = mushafScript.quranFontFamily(),
            fontSize = 20.sp,
            color = if (noorColors.isDark) noorColors.fullAyahArabicText else MaterialTheme.colorScheme.primary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Translation text snippet
        Text(
          text = bookmark.translationPreview,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis
        )
      }
    }
  }
}
