package com.example.ui.reader.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.ViewAgenda
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.QariInfo
import com.example.data.repository.CatalogSnapshot
import com.example.model.MushafScript
import com.example.model.ReadingMode
import com.example.ui.about.AboutSourcesLicensesContent
import com.example.ui.brand.AppIconView
import com.example.ui.reader.ReaderTextCatalog
import com.example.ui.reader.ReaderTextLanguage
import com.example.ui.reader.TafsirBook
import com.example.ui.reader.TranslationBook
import com.example.ui.theme.IndoPakMushafDisplayFormatter
import com.example.ui.theme.LocalIndoPakFontFamily
import com.example.ui.theme.LocalNoorColors
import com.example.ui.theme.LocalUrduFontFamily
import com.example.ui.theme.LocalUthmaniFontFamily
import com.example.ui.theme.MerriweatherFontFamily
import com.example.ui.theme.NotoNaskhArabicFontFamily
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.UrduFontManager
import kotlin.math.roundToInt

private val SubPageCardShape = RoundedCornerShape(12.dp)
private val SubPageBadgeShape = RoundedCornerShape(5.dp)
private val SampleChipShape = RoundedCornerShape(7.dp)

@Composable
internal fun DrawerPageModeSubPage(
  readingMode: ReadingMode,
  goldAccent: Color,
  onSelectReadingMode: (ReadingMode) -> Unit
) {
  Column(
    modifier = Modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(horizontal = 14.dp, vertical = 14.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp)
  ) {
    Text(
      text = "CHOOSE READING LAYOUT",
      fontFamily = FontFamily.SansSerif,
      fontSize = 10.5.sp,
      fontWeight = FontWeight.Bold,
      letterSpacing = 1.1.sp,
      color = goldAccent,
      modifier = Modifier.padding(start = 4.dp)
    )

    DrawerSelectorCard(
      icon = Icons.Default.ViewAgenda,
      title = "Scroll",
      subtitle = "Continuous vertical list with Auto-Scroll support.",
      selected = readingMode == ReadingMode.CONTINUOUS,
      goldAccent = goldAccent,
      onClick = { onSelectReadingMode(ReadingMode.CONTINUOUS) },
      testTag = "drawer_mode_card_scroll"
    )

    DrawerSelectorCard(
      icon = Icons.Default.SwapHoriz,
      title = "Swipe",
      subtitle = "One Ayah per page with RTL swipe and pager controls.",
      selected = readingMode == ReadingMode.SWIPE,
      goldAccent = goldAccent,
      onClick = { onSelectReadingMode(ReadingMode.SWIPE) },
      testTag = "drawer_mode_card_swipe"
    )

    Spacer(modifier = Modifier.height(6.dp))
  }
}

@Composable
internal fun DrawerScriptSubPage(
  mushafScript: MushafScript,
  pageScale: Float,
  goldAccent: Color,
  onSelectMushafScript: (MushafScript) -> Unit
) {
  val noorColors = LocalNoorColors.current
  val indoPakFont = LocalIndoPakFontFamily.current
  val uthmaniFont = LocalUthmaniFontFamily.current
  val baseStyle = LocalTextStyle.current
  val s = pageScale.coerceIn(0.50f, 1.15f)
  val isIndoPak = mushafScript == MushafScript.INDOPAK
  val activeFont = if (isIndoPak) indoPakFont else uthmaniFont
  val indoPakSample = remember(goldAccent, s) {
    IndoPakMushafDisplayFormatter.formatForCompose(
      rawText = "اَلْحَمْدُ لِلّٰهِ رَبِّ الْعٰلَمِيْنَۙ",
      fallbackVerseEndNumber = "(2)",
      fallbackBadgeFontSize = (12f * s).sp,
      fallbackBadgeColor = goldAccent
    )
  }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(horizontal = 14.dp, vertical = 14.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp)
  ) {
    // Live Arabic Preview Box
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .clip(SubPageCardShape)
        .background(noorColors.fullAyahBoxBackground)
        .border(1.dp, noorColors.cardBorder, SubPageCardShape)
        .padding(14.dp)
        .testTag("drawer_script_preview_box"),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      Text(
        text = if (isIndoPak) "LIVE PREVIEW · INDO-PAK" else "LIVE PREVIEW · UTHMANI",
        fontFamily = FontFamily.SansSerif,
        fontSize = 9.5.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.sp,
        color = goldAccent
      )

      CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        if (isIndoPak) {
          Text(
            text = indoPakSample.annotatedString,
            inlineContent = indoPakSample.inlineContent,
            fontFamily = activeFont,
            fontSize = (24f * s).sp,
            lineHeight = (24f * s * 2.15f).sp,
            color = noorColors.fullAyahArabicText,
            textAlign = TextAlign.Center,
            style = baseStyle.copy(platformStyle = DrawerUrduPlatformStyle),
            modifier = Modifier.fillMaxWidth()
          )
        } else {
          Text(
            text = "ٱلْحَمْدُ لِلَّهِ رَبِّ ٱلْعَـٰلَمِينَ (2)",
            fontFamily = activeFont,
            fontSize = (24f * s).sp,
            lineHeight = (24f * s * 2.0f).sp,
            color = noorColors.fullAyahArabicText,
            textAlign = TextAlign.Center,
            style = baseStyle.copy(platformStyle = DrawerUrduPlatformStyle),
            modifier = Modifier.fillMaxWidth()
          )
        }
      }
    }

    Text(
      text = "SELECT MUSHAF SCRIPT",
      fontFamily = FontFamily.SansSerif,
      fontSize = 10.5.sp,
      fontWeight = FontWeight.Bold,
      letterSpacing = 1.1.sp,
      color = goldAccent,
      modifier = Modifier.padding(start = 4.dp)
    )

    DrawerScriptOptionCard(
      title = "Indo-Pak",
      subtitle = "Nastaleeq script with authentic Waqf signs",
      sampleText = "بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّحِيْمِ",
      sampleFont = indoPakFont,
      selected = isIndoPak,
      goldAccent = goldAccent,
      onClick = { onSelectMushafScript(MushafScript.INDOPAK) },
      testTag = "drawer_script_card_indopak"
    )

    DrawerScriptOptionCard(
      title = "Uthmani",
      subtitle = "QPC Hafs Madani Mushaf typography",
      sampleText = "بِسْمِ ٱللَّهِ ٱلرَّحْمَـٰنِ ٱلرَّحِيمِ",
      sampleFont = uthmaniFont,
      selected = !isIndoPak,
      goldAccent = goldAccent,
      onClick = { onSelectMushafScript(MushafScript.UTHMANI) },
      testTag = "drawer_script_card_uthmani"
    )

    Spacer(modifier = Modifier.height(6.dp))
  }
}

@Composable
private fun DrawerSelectorCard(
  icon: ImageVector,
  title: String,
  subtitle: String,
  selected: Boolean,
  goldAccent: Color,
  onClick: () -> Unit,
  testTag: String
) {
  val noorColors = LocalNoorColors.current
  val bg = if (selected) {
    goldAccent.copy(alpha = if (noorColors.isDark) 0.16f else 0.10f)
  } else {
    noorColors.homeSubtleSurface
  }
  val borderColor = if (selected) goldAccent else noorColors.cardBorder

  Row(
    modifier = Modifier
      .fillMaxWidth()
      .clip(SubPageCardShape)
      .background(bg)
      .border(1.dp, borderColor, SubPageCardShape)
      .clickable(onClick = onClick)
      .padding(horizontal = 13.dp, vertical = 12.dp)
      .testTag(testTag),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(12.dp)
  ) {
    Box(
      modifier = Modifier
        .size(36.dp)
        .clip(SampleChipShape)
        .background(
          if (selected) goldAccent.copy(alpha = if (noorColors.isDark) 0.25f else 0.16f)
          else MaterialTheme.colorScheme.surface
        )
        .border(1.dp, borderColor.copy(alpha = 0.7f), SampleChipShape),
      contentAlignment = Alignment.Center
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = if (selected) goldAccent else noorColors.mutedText,
        modifier = Modifier.size(18.dp)
      )
    }

    Column(
      modifier = Modifier.weight(1f),
      verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
      Text(
        text = title,
        fontFamily = OutfitFontFamily,
        fontSize = 14.sp,
        fontWeight = FontWeight.SemiBold,
        color = if (selected) {
          if (noorColors.isDark) noorColors.lightGold else Color(0xFF7A5410)
        } else {
          MaterialTheme.colorScheme.onSurface
        }
      )
      Text(
        text = subtitle,
        fontFamily = FontFamily.SansSerif,
        fontSize = 11.2.sp,
        lineHeight = 15.5.sp,
        color = noorColors.mutedText
      )
    }

    if (selected) {
      Icon(
        imageVector = Icons.Default.Check,
        contentDescription = "Selected",
        tint = goldAccent,
        modifier = Modifier.size(19.dp)
      )
    }
  }
}

@Composable
private fun DrawerScriptOptionCard(
  title: String,
  subtitle: String,
  sampleText: String,
  sampleFont: FontFamily,
  selected: Boolean,
  goldAccent: Color,
  onClick: () -> Unit,
  testTag: String
) {
  val noorColors = LocalNoorColors.current
  val baseStyle = LocalTextStyle.current
  val bg = if (selected) {
    goldAccent.copy(alpha = if (noorColors.isDark) 0.16f else 0.10f)
  } else {
    noorColors.homeSubtleSurface
  }
  val borderColor = if (selected) goldAccent else noorColors.cardBorder

  Column(
    modifier = Modifier
      .fillMaxWidth()
      .clip(SubPageCardShape)
      .background(bg)
      .border(1.dp, borderColor, SubPageCardShape)
      .clickable(onClick = onClick)
      .padding(horizontal = 13.dp, vertical = 12.dp)
      .testTag(testTag),
    verticalArrangement = Arrangement.spacedBy(6.dp)
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween
    ) {
      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
        Text(
          text = title,
          fontFamily = OutfitFontFamily,
          fontSize = 14.sp,
          fontWeight = FontWeight.SemiBold,
          color = if (selected) {
            if (noorColors.isDark) noorColors.lightGold else Color(0xFF7A5410)
          } else {
            MaterialTheme.colorScheme.onSurface
          }
        )
        Text(
          text = subtitle,
          fontFamily = FontFamily.SansSerif,
          fontSize = 11.sp,
          color = noorColors.mutedText
        )
      }
      if (selected) {
        Icon(
          imageVector = Icons.Default.Check,
          contentDescription = "Selected",
          tint = goldAccent,
          modifier = Modifier.size(19.dp)
        )
      }
    }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
      Text(
        text = sampleText,
        fontFamily = sampleFont,
        fontSize = 19.sp,
        lineHeight = 36.sp,
        color = noorColors.fullAyahArabicText,
        textAlign = TextAlign.Right,
        style = baseStyle.copy(platformStyle = DrawerUrduPlatformStyle),
        modifier = Modifier.fillMaxWidth()
      )
    }
  }
}

@Composable
internal fun DrawerTranslationSubPage(
  catalog: CatalogSnapshot,
  selectedBook: TranslationBook,
  isTranslationVisible: Boolean,
  goldAccent: Color,
  onHideTranslation: () -> Unit,
  onSelectBook: (TranslationBook) -> Unit
) {
  val noorColors = LocalNoorColors.current

  Column(
    modifier = Modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(horizontal = 14.dp, vertical = 14.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp)
  ) {
    // Hidden option
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .clip(SubPageCardShape)
        .background(
          if (!isTranslationVisible) goldAccent.copy(alpha = if (noorColors.isDark) 0.16f else 0.11f)
          else noorColors.homeSubtleSurface
        )
        .border(
          width = 1.dp,
          color = if (!isTranslationVisible) goldAccent else noorColors.cardBorder,
          shape = SubPageCardShape
        )
        .clickable(onClick = onHideTranslation)
        .padding(horizontal = 12.dp, vertical = 11.dp)
        .testTag("drawer_translation_hidden")
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        Icon(
          imageVector = Icons.Default.VisibilityOff,
          contentDescription = null,
          tint = if (!isTranslationVisible) goldAccent else noorColors.mutedText,
          modifier = Modifier.size(18.dp)
        )
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
          Text(
            text = "Hidden",
            fontFamily = FontFamily.SansSerif,
            fontSize = 13.sp,
            fontWeight = if (!isTranslationVisible) FontWeight.SemiBold else FontWeight.Medium,
            color = if (!isTranslationVisible) {
              if (noorColors.isDark) noorColors.lightGold else Color(0xFF7A5410)
            } else {
              MaterialTheme.colorScheme.onSurface
            }
          )
          Text(
            text = "Show Arabic & Word-by-Word only",
            fontFamily = FontFamily.SansSerif,
            fontSize = 10.8.sp,
            color = noorColors.mutedText
          )
        }
        if (!isTranslationVisible) {
          Icon(
            imageVector = Icons.Default.Check,
            contentDescription = "Selected",
            tint = goldAccent,
            modifier = Modifier.size(18.dp)
          )
        }
      }
    }

    ReaderTextCatalog.FLY1_LANGUAGE_ORDER.forEach { lang ->
      val books = catalog.translationsForLanguage(lang)
      if (books.isNotEmpty()) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          LanguageSectionHeader(language = lang, count = books.size, goldAccent = goldAccent)
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .clip(SubPageCardShape)
              .background(noorColors.homeSubtleSurface)
              .border(1.dp, noorColors.cardBorder, SubPageCardShape)
          ) {
            books.forEachIndexed { idx, book ->
              DrawerBookOptionRow(
                title = book.name,
                subtitle = book.author,
                language = book.language,
                selected = isTranslationVisible && book.id == selectedBook.id,
                goldAccent = goldAccent,
                onClick = { onSelectBook(book) },
                testTag = "drawer_translation_${book.id}"
              )
              if (idx < books.lastIndex) DrawerRowDivider()
            }
          }
        }
      }
    }
    Spacer(modifier = Modifier.height(6.dp))
  }
}

@Composable
internal fun DrawerTafsirSubPage(
  catalog: CatalogSnapshot,
  selectedBook: TafsirBook,
  goldAccent: Color,
  onSelectBook: (TafsirBook) -> Unit
) {
  Column(
    modifier = Modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(horizontal = 14.dp, vertical = 14.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp)
  ) {
    ReaderTextCatalog.FLY1_LANGUAGE_ORDER.forEach { lang ->
      val books = catalog.tafsirsForLanguage(lang)
      if (books.isNotEmpty()) {
        val noorColors = LocalNoorColors.current
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          LanguageSectionHeader(language = lang, count = books.size, goldAccent = goldAccent)
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .clip(SubPageCardShape)
              .background(noorColors.homeSubtleSurface)
              .border(1.dp, noorColors.cardBorder, SubPageCardShape)
          ) {
            books.forEachIndexed { idx, book ->
              DrawerBookOptionRow(
                title = book.name,
                subtitle = book.author,
                language = book.language,
                selected = book.id == selectedBook.id,
                goldAccent = goldAccent,
                onClick = { onSelectBook(book) },
                testTag = "drawer_tafsir_${book.id}"
              )
              if (idx < books.lastIndex) DrawerRowDivider()
            }
          }
        }
      }
    }
    Spacer(modifier = Modifier.height(6.dp))
  }
}

@Composable
private fun LanguageSectionHeader(
  language: ReaderTextLanguage,
  count: Int,
  goldAccent: Color
) {
  val urduFontFamily = LocalUrduFontFamily.current
  val isUrdu = language == ReaderTextLanguage.URDU
  val isArabic = language == ReaderTextLanguage.ARABIC
  val baseStyle = LocalTextStyle.current

  Row(
    modifier = Modifier
      .fillMaxWidth()
      .padding(horizontal = 4.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
      Text(
        text = language.displayName.uppercase(),
        fontFamily = FontFamily.SansSerif,
        fontSize = 10.5.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.0.sp,
        color = goldAccent
      )
      if (language != ReaderTextLanguage.ENGLISH) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
          Text(
            text = language.fly1Label,
            fontFamily = if (isUrdu) urduFontFamily else NotoNaskhArabicFontFamily,
            fontSize = if (isUrdu) 12.sp else 12.5.sp,
            lineHeight = if (isUrdu) 24.sp else 17.sp,
            fontWeight = FontWeight.Medium,
            color = goldAccent.copy(alpha = 0.88f),
            style = if (isUrdu) baseStyle.copy(platformStyle = DrawerUrduPlatformStyle) else baseStyle
          )
        }
      }
    }
    Text(
      text = "$count",
      fontFamily = FontFamily.SansSerif,
      fontSize = 10.5.sp,
      fontWeight = FontWeight.SemiBold,
      color = goldAccent.copy(alpha = 0.8f)
    )
  }
}

@Composable
private fun DrawerBookOptionRow(
  title: String,
  subtitle: String,
  language: ReaderTextLanguage,
  selected: Boolean,
  goldAccent: Color,
  onClick: () -> Unit,
  testTag: String
) {
  val noorColors = LocalNoorColors.current
  val urduFontFamily = LocalUrduFontFamily.current
  val isUrdu = language == ReaderTextLanguage.URDU || UrduFontManager.containsUrduCharacters(title)
  val isArabic = !isUrdu && language == ReaderTextLanguage.ARABIC
  val isRtl = isUrdu || isArabic
  val baseStyle = LocalTextStyle.current

  Row(
    modifier = Modifier
      .fillMaxWidth()
      .heightIn(min = 50.dp)
      .background(if (selected) goldAccent.copy(alpha = if (noorColors.isDark) 0.16f else 0.11f) else Color.Transparent)
      .clickable(onClick = onClick)
      .padding(horizontal = 12.dp, vertical = if (isUrdu) 10.dp else 9.dp)
      .testTag(testTag),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(10.dp)
  ) {
    CompositionLocalProvider(
      LocalLayoutDirection provides if (isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
    ) {
      Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(if (isUrdu) 3.dp else 2.dp)
      ) {
        Text(
          text = title,
          fontFamily = when {
            isUrdu -> urduFontFamily
            isArabic -> NotoNaskhArabicFontFamily
            else -> FontFamily.SansSerif
          },
          fontSize = when {
            isUrdu -> 13.5.sp
            isArabic -> 14.sp
            else -> 13.sp
          },
          lineHeight = when {
            isUrdu -> 28.sp
            isArabic -> 22.sp
            else -> 17.sp
          },
          fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
          color = if (selected) {
            if (noorColors.isDark) noorColors.lightGold else Color(0xFF7A5410)
          } else {
            MaterialTheme.colorScheme.onSurface
          },
          style = if (isUrdu) baseStyle.copy(platformStyle = DrawerUrduPlatformStyle) else baseStyle,
          textAlign = if (isRtl) TextAlign.Right else TextAlign.Left,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis
        )
        if (subtitle.isNotBlank()) {
          Text(
            text = subtitle,
            fontFamily = when {
              isUrdu -> urduFontFamily
              isArabic -> NotoNaskhArabicFontFamily
              else -> FontFamily.SansSerif
            },
            fontSize = when {
              isUrdu -> 10.5.sp
              isArabic -> 11.sp
              else -> 10.8.sp
            },
            lineHeight = when {
              isUrdu -> 22.sp
              isArabic -> 17.sp
              else -> 14.sp
            },
            color = noorColors.mutedText,
            style = if (isUrdu) baseStyle.copy(platformStyle = DrawerUrduPlatformStyle) else baseStyle,
            textAlign = if (isRtl) TextAlign.Right else TextAlign.Left,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
          )
        }
      }
    }

    if (selected) {
      Icon(
        imageVector = Icons.Default.Check,
        contentDescription = "Selected",
        tint = goldAccent,
        modifier = Modifier.size(18.dp)
      )
    }
  }
}

@Composable
internal fun DrawerReciterSubPage(
  catalog: CatalogSnapshot,
  selectedQariId: String,
  goldAccent: Color,
  onSelectQari: (QariInfo) -> Unit
) {
  val noorColors = LocalNoorColors.current

  Column(
    modifier = Modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(horizontal = 14.dp, vertical = 14.dp),
    verticalArrangement = Arrangement.spacedBy(10.dp)
  ) {
    Text(
      text = "${catalog.qaris.size} RECITERS",
      fontFamily = FontFamily.SansSerif,
      fontSize = 10.5.sp,
      fontWeight = FontWeight.Bold,
      letterSpacing = 1.1.sp,
      color = goldAccent,
      modifier = Modifier.padding(start = 4.dp)
    )

    Column(
      modifier = Modifier
        .fillMaxWidth()
        .clip(SubPageCardShape)
        .background(noorColors.homeSubtleSurface)
        .border(1.dp, noorColors.cardBorder, SubPageCardShape)
    ) {
      catalog.qaris.forEachIndexed { idx, qari ->
        val selected = qari.id == selectedQariId
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .background(if (selected) goldAccent.copy(alpha = if (noorColors.isDark) 0.16f else 0.11f) else Color.Transparent)
            .clickable { onSelectQari(qari) }
            .padding(horizontal = 12.dp, vertical = 9.dp)
            .testTag("drawer_qari_${qari.id}"),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          Box(
            modifier = Modifier
              .size(24.dp)
              .clip(SubPageBadgeShape)
              .background(
                if (selected) goldAccent.copy(alpha = 0.22f)
                else MaterialTheme.colorScheme.surface
              )
              .border(
                width = 1.dp,
                color = if (selected) goldAccent else noorColors.cardBorder,
                shape = SubPageBadgeShape
              ),
            contentAlignment = Alignment.Center
          ) {
            Text(
              text = "${qari.rank}",
              fontFamily = FontFamily.SansSerif,
              fontSize = 10.5.sp,
              fontWeight = FontWeight.Bold,
              color = if (selected) goldAccent else noorColors.mutedText
            )
          }

          Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
          ) {
            Text(
              text = qari.name,
              fontFamily = FontFamily.SansSerif,
              fontSize = 12.8.sp,
              fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
              color = if (selected) {
                if (noorColors.isDark) noorColors.lightGold else Color(0xFF7A5410)
              } else {
                MaterialTheme.colorScheme.onSurface
              },
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
              Text(
                text = qari.styleLabel,
                fontFamily = FontFamily.SansSerif,
                fontSize = 10.5.sp,
                color = noorColors.mutedText,
                maxLines = 1
              )
              if (qari.hasWordSync) {
                Text(
                  text = "Word Sync",
                  fontFamily = FontFamily.SansSerif,
                  fontSize = 9.sp,
                  fontWeight = FontWeight.SemiBold,
                  color = goldAccent,
                  modifier = Modifier
                    .clip(SubPageBadgeShape)
                    .background(goldAccent.copy(alpha = 0.14f))
                    .padding(horizontal = 5.dp, vertical = 1.dp)
                )
              }
            }
          }

          if (selected) {
            Icon(
              imageVector = Icons.Default.Check,
              contentDescription = "Selected",
              tint = goldAccent,
              modifier = Modifier.size(18.dp)
            )
          }
        }
        if (idx < catalog.qaris.lastIndex) DrawerRowDivider()
      }
    }
    Spacer(modifier = Modifier.height(6.dp))
  }
}

@Composable
internal fun DrawerFontSizeSubPage(
  pageScale: Float,
  translationScale: Float,
  mushafScript: MushafScript,
  selectedTranslationBook: TranslationBook,
  showWordMeaning: Boolean,
  showRomanReading: Boolean,
  goldAccent: Color,
  onPageScaleChange: (Float) -> Unit,
  onTranslationScaleChange: (Float) -> Unit
) {
  val noorColors = LocalNoorColors.current
  val quranFont = if (mushafScript == MushafScript.INDOPAK) {
    LocalIndoPakFontFamily.current
  } else {
    LocalUthmaniFontFamily.current
  }
  val urduFont = LocalUrduFontFamily.current
  val baseStyle = LocalTextStyle.current

  val s = pageScale.coerceIn(0.50f, 1.15f)
  val trScale = translationScale.coerceIn(0.80f, 1.30f)
  val arPct = (s * 100f).roundToInt()
  val trPct = (trScale * 100f).roundToInt()

  val trLang = selectedTranslationBook.language
  val sampleTranslationText = when (trLang) {
    ReaderTextLanguage.URDU -> "تمام تعریفیں اللہ ہی کے لیے ہیں جو تمام جہانوں کا رب ہے۔"
    ReaderTextLanguage.ARABIC -> "الحمد لله الذي ربّى جميع الخلق بنعمته."
    ReaderTextLanguage.ENGLISH -> "All praise is due to Allah, Lord of the worlds."
  }
  val trFont = when (trLang) {
    ReaderTextLanguage.URDU -> urduFont
    ReaderTextLanguage.ARABIC -> NotoNaskhArabicFontFamily
    ReaderTextLanguage.ENGLISH -> MerriweatherFontFamily
  }
  val trSizeSp = when (trLang) {
    ReaderTextLanguage.URDU -> 14.5f * s * trScale
    ReaderTextLanguage.ARABIC -> 15f * s * trScale
    ReaderTextLanguage.ENGLISH -> 13f * s * trScale
  }
  val trLineHeightSp = when (trLang) {
    ReaderTextLanguage.URDU -> trSizeSp * 2.25f
    ReaderTextLanguage.ARABIC -> trSizeSp * 1.9f
    ReaderTextLanguage.ENGLISH -> trSizeSp * 1.65f
  }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(horizontal = 14.dp, vertical = 14.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp)
  ) {
    // Live Sample Preview Card
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .clip(SubPageCardShape)
        .background(noorColors.fullAyahBoxBackground)
        .border(1.dp, noorColors.cardBorder, SubPageCardShape)
        .padding(14.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      Text(
        text = "LIVE PREVIEW",
        fontFamily = FontFamily.SansSerif,
        fontSize = 9.5.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.sp,
        color = goldAccent
      )

      CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Text(
          text = "اَلْحَمْدُ لِلّٰهِ رَبِّ الْعٰلَمِيْنَ",
          fontFamily = quranFont,
          fontSize = (24f * s).sp,
          lineHeight = (24f * s * 2.0f).sp,
          color = noorColors.fullAyahArabicText,
          textAlign = TextAlign.Center,
          style = baseStyle.copy(platformStyle = DrawerUrduPlatformStyle)
        )
      }

      // Sample WBW Chip
      Column(
        modifier = Modifier
          .clip(SampleChipShape)
          .background(MaterialTheme.colorScheme.surface)
          .border(1.dp, noorColors.cardBorder, SampleChipShape)
          .padding(horizontal = 10.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
      ) {
        Text(
          text = "الْحَمْدُ",
          fontFamily = quranFont,
          fontSize = (18f * s).sp,
          lineHeight = (18f * s * 1.8f).sp,
          color = noorColors.wordArabicText,
          style = baseStyle.copy(platformStyle = DrawerUrduPlatformStyle)
        )
        if (showRomanReading) {
          Text(
            text = "Al-hamdu",
            fontFamily = FontFamily.SansSerif,
            fontSize = (9.5f * s).sp,
            fontStyle = FontStyle.Italic,
            color = goldAccent
          )
        }
        if (showWordMeaning) {
          Text(
            text = "All praise",
            fontFamily = MerriweatherFontFamily,
            fontSize = (10f * s).sp,
            color = noorColors.wordEnglishText
          )
        }
      }

      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(1.dp)
          .background(noorColors.cardBorder)
      )

      CompositionLocalProvider(
        LocalLayoutDirection provides if (trLang.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
      ) {
        Text(
          text = sampleTranslationText,
          fontFamily = trFont,
          fontSize = trSizeSp.sp,
          lineHeight = trLineHeightSp.sp,
          color = MaterialTheme.colorScheme.onSurface,
          textAlign = if (trLang.isRtl) TextAlign.Right else TextAlign.Left,
          style = if (trLang == ReaderTextLanguage.URDU) baseStyle.copy(platformStyle = DrawerUrduPlatformStyle) else baseStyle,
          modifier = Modifier.fillMaxWidth()
        )
      }
    }

    // Slider 1: Arabic & WBW (50% - 115%)
    FontScaleSliderCard(
      title = "Arabic & Word-by-Word",
      percent = arPct,
      value = s,
      valueRange = 0.50f..1.15f,
      steps = 12,
      defaultValue = 0.80f,
      minLabel = "50%",
      maxLabel = "115%",
      goldAccent = goldAccent,
      onValueChange = onPageScaleChange,
      testTag = "drawer_slider_arabic_scale"
    )

    // Slider 2: Translation (80% - 130%)
    FontScaleSliderCard(
      title = "Translation",
      percent = trPct,
      value = trScale,
      valueRange = 0.80f..1.30f,
      steps = 9,
      defaultValue = 1.0f,
      minLabel = "80%",
      maxLabel = "130%",
      goldAccent = goldAccent,
      onValueChange = onTranslationScaleChange,
      testTag = "drawer_slider_translation_scale"
    )

    Spacer(modifier = Modifier.height(6.dp))
  }
}

@Composable
private fun FontScaleSliderCard(
  title: String,
  percent: Int,
  value: Float,
  valueRange: ClosedFloatingPointRange<Float>,
  steps: Int,
  defaultValue: Float,
  minLabel: String,
  maxLabel: String,
  goldAccent: Color,
  onValueChange: (Float) -> Unit,
  testTag: String
) {
  val noorColors = LocalNoorColors.current

  Column(
    modifier = Modifier
      .fillMaxWidth()
      .clip(SubPageCardShape)
      .background(noorColors.homeSubtleSurface)
      .border(1.dp, noorColors.cardBorder, SubPageCardShape)
      .padding(horizontal = 12.dp, vertical = 12.dp),
    verticalArrangement = Arrangement.spacedBy(4.dp)
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(6.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      Text(
        text = title,
        fontFamily = FontFamily.SansSerif,
        fontSize = 12.5.sp,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.weight(1f)
      )
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp)
      ) {
        Text(
          text = "$percent%",
          fontFamily = FontFamily.SansSerif,
          fontSize = 12.sp,
          fontWeight = FontWeight.Bold,
          color = goldAccent
        )
        Box(
          modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(SubPageBadgeShape)
            .clickable { onValueChange(defaultValue) }
            .padding(horizontal = 6.dp, vertical = 4.dp)
            .testTag("${testTag}_reset"),
          contentAlignment = Alignment.Center
        ) {
          Text(
            text = "Reset",
            fontFamily = FontFamily.SansSerif,
            fontSize = 10.5.sp,
            fontWeight = FontWeight.Medium,
            color = noorColors.mutedText
          )
        }
      }
    }

    Slider(
      value = value,
      onValueChange = onValueChange,
      valueRange = valueRange,
      steps = steps,
      colors = SliderDefaults.colors(
        thumbColor = goldAccent,
        activeTrackColor = goldAccent,
        inactiveTrackColor = noorColors.cardBorder
      ),
      modifier = Modifier.testTag(testTag)
    )

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween
    ) {
      Text(
        text = minLabel,
        fontFamily = FontFamily.SansSerif,
        fontSize = 10.sp,
        color = noorColors.mutedText
      )
      Text(
        text = maxLabel,
        fontFamily = FontFamily.SansSerif,
        fontSize = 10.sp,
        color = noorColors.mutedText
      )
    }
  }
}

@Composable
internal fun DrawerAboutSourcesSubPage(
  goldAccent: Color
) {
  val noorColors = LocalNoorColors.current

  Column(
    modifier = Modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(horizontal = 14.dp, vertical = 14.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp)
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .clip(SubPageCardShape)
        .background(noorColors.homeSubtleSurface)
        .border(1.dp, noorColors.cardBorder, SubPageCardShape)
        .padding(12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
      AppIconView(size = 42.dp)
      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
          text = "Quran by Word English",
          fontFamily = OutfitFontFamily,
          fontSize = 15.sp,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSurface
        )
        Text(
          text = "Read · Understand · Reflect",
          fontFamily = FontFamily.SansSerif,
          fontSize = 11.sp,
          color = goldAccent
        )
      }
    }

    AboutSourcesLicensesContent.ATTRIBUTION_BLOCKS.forEach { block ->
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .clip(SubPageCardShape)
          .background(noorColors.homeSubtleSurface)
          .border(1.dp, noorColors.cardBorder, SubPageCardShape)
          .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
      ) {
        Text(
          text = block.title,
          fontFamily = OutfitFontFamily,
          fontSize = 13.sp,
          fontWeight = FontWeight.SemiBold,
          color = MaterialTheme.colorScheme.onSurface
        )
        Text(
          text = block.body,
          fontFamily = FontFamily.SansSerif,
          fontSize = 11.5.sp,
          lineHeight = 16.5.sp,
          color = noorColors.mutedText
        )
      }
    }

    Spacer(modifier = Modifier.height(6.dp))
  }
}
