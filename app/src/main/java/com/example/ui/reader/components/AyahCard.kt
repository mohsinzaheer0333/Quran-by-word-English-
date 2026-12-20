package com.example.ui.reader.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.AyahPlaybackLoopMode
import com.example.audio.QuranAudioUrls
import com.example.model.AppTheme
import com.example.model.Ayah
import com.example.model.MushafScript
import com.example.model.WordTranslation
import com.example.ui.reader.ReaderTextLanguage
import com.example.ui.theme.AudioSeekBarGold
import com.example.ui.theme.AudioSeekBarNavy
import com.example.ui.theme.LocalIndoPakFontFamily
import com.example.ui.theme.LocalNoorColors
import com.example.ui.theme.LocalUrduFontFamily
import com.example.ui.theme.NotoNaskhArabicFontFamily
import com.example.ui.theme.UrduFontManager
import com.example.ui.theme.quranFontFamily
import com.example.ui.theme.quranFontWeight
import java.util.Locale

private val TafseerTriggerShape = RoundedCornerShape(6.dp)
private val AudioCapsuleShape = RoundedCornerShape(6.dp)
private val ActBtnShape = RoundedCornerShape(4.5.dp)
private val HeroWordHighlightShape = RoundedCornerShape(5.dp)
private val HintIvoryColor = Color(0xFF6E7B8C)
private val HintNavyColor = Color(0xFF90A4BE)
private val HintDarkColor = Color(0xFF9EA5B0)

private val Style4EGold = Color(0xFFB08538)
private val Style4EGoldInkLight = Color(0xFF7A5410)
private val Style4EGoldGradStartLight = Color(0xFFFFFDF7)
private val Style4EGoldGradEndLight = Color(0xFFFBF2DC)
private val PillIvoryStart = Color(0xFFFDFBF7)
private val PillIvoryEnd = Color(0xFFF5F1E8)
private val PillIvoryLineStrong = Color(0xFFD5CEBF)
private val PillNavyStart = Color(0xFF1A263B)
private val PillNavyEnd = Color(0xFF141E30)
private val PillNavyLineStrong = Color(0xFF0A111D)
private val PillDarkStart = Color(0xFF262626)
private val PillDarkEnd = Color(0xFF1F1F1F)
private val PillDarkLineStrong = Color(0xFF121212)
private val PillPremBorder = Color(0x73B08538)
private val PillPremBgIvory = Color(0xFFFAF2DF)
private val PillPremBgNavy = Color(0x29D4AF5A)
private val PillPremBgDark = Color(0x29E5A93C)
private val Style4ECapsuleBgLight = Color(0xFFF4F2EC)
private val TafseerPillFixedHeight = 26.dp
private val PillCompactPlatformTextStyle = PlatformTextStyle(includeFontPadding = false)
private val PillCompactLineHeightStyle = LineHeightStyle(
  alignment = LineHeightStyle.Alignment.Center,
  trim = LineHeightStyle.Trim.Both
)

/**
 * Exact Style 4E Ayah Card (`ayah-card`):
 * - Card radius `10.dp`, `1.dp` border (`--line`), inner padding `top = 10.dp, horizontal = 11.dp, bottom = 12.dp`
 * - Active playing card gets gold border (`rgba(182,134,44,0.58)`) + subtle gold glow
 * - Header (`ayah-head`): bottom padding `8.dp`, `1.dp` divider, `10.dp` bottom margin
 *   * Left: Ayah key (`3:2`, `11.sp` Medium muted) + `taf-mini-btn` (`22.dp` height, `5.dp` radius)
 *   * Right: `ayah-audio-capsule` (`24.dp` height, `6.dp` radius) with `▶ Play` | `↻ Repeat` | `Play All`
 * - Mushaf Area (`mushaf-area`): `8.dp` radius, `12.dp*pageScale` x `12.dp` padding, `26.sp*pageScale`,
 *   line-height `2.05`, gold Ayah end `(2)` (`14.sp*pageScale`), active word `rgba(182,134,44,0.12)` + `1.dp` `#B6862C` outline
 * - Word-by-Word Grid (`wbw-grid`): `6.dp` gap, `7.dp` radius `word-cell` (`19.5.sp*pageScale` / `10.5.sp*pageScale`)
 * - Full Translation (English Merriweather / Urdu Nastaliq / Arabic Naskh) + Expandable per-Ayah Tafseer drawer
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AyahCard(
  ayah: Ayah,
  isBookmarked: Boolean,
  onToggleBookmark: () -> Unit,
  arabicFontSize: Float = 26f,
  translationFontSize: Float = 13.5f,
  pageScale: Float = 0.80f,
  mushafScript: MushafScript = MushafScript.UTHMANI,
  showTransliteration: Boolean = false,
  translationOverride: String? = null,
  translationLabel: String = "Saheeh International",
  translationLanguage: ReaderTextLanguage = ReaderTextLanguage.ENGLISH,
  isLoadingTranslation: Boolean = false,
  translationErrorMessage: String? = null,
  onRetryTranslation: (() -> Unit)? = null,
  isTafseerExpanded: Boolean = false,
  tafseerLabel: String = "Tafsir Ibn Kathir",
  tafseerShortName: String = "Ibn Kathir",
  tafseerAuthor: String = "Hafiz Ibn Kathir",
  tafseerText: String? = null,
  tafseerLanguage: ReaderTextLanguage = ReaderTextLanguage.ENGLISH,
  isLoadingTafseer: Boolean = false,
  onToggleTafseer: () -> Unit = {},
  onCloseTafseer: () -> Unit = {},
  onRetryTafseer: (() -> Unit)? = null,
  audioLoopMode: AyahPlaybackLoopMode = AyahPlaybackLoopMode.ONCE,
  isAyahActive: Boolean = false,
  isAyahPlaying: Boolean = false,
  isAyahBuffering: Boolean = false,
  isAyahPaused: Boolean = false,
  audioProgress: Float = 0f,
  audioPositionMs: Long = 0L,
  audioDurationMs: Long = 0L,
  activeWordPosition: Int? = null,
  isWordAudioActive: Boolean = false,
  isSpeakingMeaning: Boolean = false,
  onPlayAyahWithMode: (AyahPlaybackLoopMode) -> Unit = {},
  onTogglePlayPauseResume: () -> Unit = { onPlayAyahWithMode(AyahPlaybackLoopMode.ONCE) },
  onTogglePlayAyah: () -> Unit = {},
  onSeekAyah: (Float) -> Unit = {},
  onWordClick: (WordTranslation) -> Unit = {},
  modifier: Modifier = Modifier
) {
  val noorColors = LocalNoorColors.current
  val s = pageScale.coerceIn(0.50f, 1.15f)
  val cardShape = RoundedCornerShape((9f + 3f * s).dp)
  val mushafShape = RoundedCornerShape((7f + 3f * s).dp)
  val mushafFontSize = 25f * s
  val mushafLineHeight = mushafFontSize * 1.9f
  val wordArabicFontSize = 19f * s
  val wordEnglishFontSize = 10f * s

  val goldAccent = if (noorColors.isDark) noorColors.primaryGold else Style4EGold
  val isCardHighlighted = isAyahActive || isAyahPlaying || isAyahBuffering || isWordAudioActive
  val verseRefText = remember(ayah.surahNumber, ayah.ayahNumber) {
    String.format(Locale.US, "%d:%d", ayah.surahNumber, ayah.ayahNumber)
  }
  val verseEndNumber = remember(ayah.ayahNumber) {
    String.format(Locale.US, "(%d)", ayah.ayahNumber)
  }

  val activeCardBorder = if (noorColors.isDark) {
    noorColors.primaryGold.copy(alpha = 0.62f)
  } else {
    Style4EGold.copy(alpha = 0.58f)
  }
  val cardBorderColor by animateColorAsState(
    targetValue = if (isCardHighlighted) activeCardBorder else noorColors.cardBorder,
    animationSpec = tween(180),
    label = "ayah_card_border"
  )

  val glowModifier = if (isCardHighlighted) {
    Modifier.shadow(
      elevation = 5.dp,
      shape = cardShape,
      ambientColor = goldAccent.copy(alpha = 0.35f),
      spotColor = goldAccent.copy(alpha = 0.35f)
    )
  } else {
    Modifier
  }

  Card(
    modifier = modifier
      .fillMaxWidth()
      .then(glowModifier)
      .testTag("ayah_card_${ayah.surahNumber}_${ayah.ayahNumber}")
      .border(
        width = 1.dp,
        color = cardBorderColor,
        shape = cardShape
      ),
    shape = cardShape,
    colors = CardDefaults.cardColors(
      containerColor = MaterialTheme.colorScheme.surface
    ),
    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
  ) {
    BoxWithConstraints(
      modifier = Modifier
        .fillMaxWidth()
        .padding(
          top = (8f + 6f * s).dp,
          start = (10f + 4f * s).dp,
          end = (10f + 4f * s).dp,
          bottom = (9f + 5f * s).dp
        )
    ) {
      val isNarrow = maxWidth < 335.dp

      Column(modifier = Modifier.fillMaxWidth()) {
        // 1. Card Header (`ayah-head`): bottom padding 8.dp, 1.dp divider, 10.dp bottom margin
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          // Left: ONLY the Ayah key (`1:3`, `11.sp` Medium muted or gold when active)
          Text(
            text = verseRefText,
            fontFamily = FontFamily.SansSerif,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            color = if (isCardHighlighted) goldAccent else noorColors.mutedText,
            maxLines = 1,
            modifier = Modifier.testTag("ayah_ref_pill_${ayah.surahNumber}_${ayah.ayahNumber}")
          )

          // Right (`ayah-audio-capsule`): 24.dp height, 6.dp radius, 1.5.dp padding/gap, 1.dp border, tint bg
          val capsuleBg = if (noorColors.isDark) noorColors.homeSubtleSurface else Style4ECapsuleBgLight
          val isPlayOnceActive = isAyahActive && audioLoopMode == AyahPlaybackLoopMode.ONCE
          val isRepeatActive = isAyahActive && audioLoopMode == AyahPlaybackLoopMode.REPEAT_ONE
          val isPlayAllActive = isAyahActive && audioLoopMode == AyahPlaybackLoopMode.AUTO_NEXT
          val primaryLabel = when {
            isAyahActive && isAyahPaused -> "Resume"
            isAyahActive -> "Pause"
            else -> "Play"
          }
          val primaryIcon = if (isAyahActive && !isAyahPaused) {
            Icons.Default.Pause
          } else {
            Icons.Default.PlayArrow
          }

          Row(
            modifier = Modifier
              .height(24.dp)
              .clip(AudioCapsuleShape)
              .background(capsuleBg)
              .border(1.dp, noorColors.cardBorder, AudioCapsuleShape)
              .padding(1.5.dp)
              .testTag("ayah_audio_capsule_${ayah.surahNumber}_${ayah.ayahNumber}"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(1.5.dp)
          ) {
            CapsuleActionButton(
              label = primaryLabel,
              icon = primaryIcon,
              isActive = isPlayOnceActive,
              isBuffering = isAyahBuffering && !isAyahPaused,
              showIconWhenActive = isAyahActive,
              accentIconWhenInactive = isAyahActive && !isPlayOnceActive,
              isNarrow = isNarrow,
              onClick = onTogglePlayPauseResume,
              testTag = "play_ayah_button_${ayah.surahNumber}_${ayah.ayahNumber}"
            )

            CapsuleVerticalDivider(color = noorColors.cardBorder)

            CapsuleActionButton(
              label = "Repeat",
              icon = Icons.Default.Repeat,
              isActive = isRepeatActive,
              isNarrow = isNarrow,
              onClick = { onPlayAyahWithMode(AyahPlaybackLoopMode.REPEAT_ONE) },
              testTag = "repeat_ayah_button_${ayah.surahNumber}_${ayah.ayahNumber}"
            )

            CapsuleVerticalDivider(color = noorColors.cardBorder)

            CapsuleActionButton(
              label = "Play All",
              icon = null,
              isActive = isPlayAllActive,
              isNarrow = isNarrow,
              onClick = { onPlayAyahWithMode(AyahPlaybackLoopMode.AUTO_NEXT) },
              testTag = "play_all_ayah_button_${ayah.surahNumber}_${ayah.ayahNumber}"
            )
          }
        }

        // `1.dp` bottom divider under `ayah-head`
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(noorColors.cardBorder)
        )

        // Slim interactive seek bar shown cleanly while this Ayah is active/playing
        AnimatedVisibility(
          visible = isAyahActive || isAyahPlaying || isAyahBuffering,
          enter = expandVertically(tween(180)) + fadeIn(tween(140)),
          exit = shrinkVertically(tween(160)) + fadeOut(tween(120))
        ) {
          Column {
            Spacer(modifier = Modifier.height(6.dp))
            SlimAyahAudioProgressBar(
              progress = if (isAyahActive) audioProgress else 0f,
              isActive = isAyahActive,
              isPlaying = isAyahPlaying,
              positionMs = if (isAyahActive) audioPositionMs else 0L,
              durationMs = if (isAyahActive) audioDurationMs else 0L,
              onSeek = onSeekAyah,
              modifier = Modifier
                .fillMaxWidth()
                .testTag("ayah_audio_progress_${ayah.surahNumber}_${ayah.ayahNumber}")
            )
          }
        }

        // `10.dp` bottom margin after `ayah-head`
        Spacer(modifier = Modifier.height(10.dp))

        // 2. Mushaf Area (`mushaf-area`): `--tint`, `1.dp` `--line`, radius `(7 + 3 * s).dp`,
        // padding `(7 + 10 * s).dp` x `(8 + 5 * s).dp`, Arabic `(25 * s).sp`, `1.9x`, gold ayah `(12 * s).sp`
        val activeQuranFont = if (mushafScript == MushafScript.INDOPAK) {
          LocalIndoPakFontFamily.current
        } else {
          mushafScript.quranFontFamily()
        }
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .clip(mushafShape)
              .background(noorColors.fullAyahBoxBackground)
              .border(1.dp, noorColors.cardBorder, mushafShape)
              .padding(
                vertical = (7f + 10f * s).dp,
                horizontal = (8f + 5f * s).dp
              ),
            contentAlignment = Alignment.Center
          ) {
            if (ayah.words.isNotEmpty()) {
              val heroWordSpacing = if (mushafScript == MushafScript.UTHMANI) 4.dp else 3.5.dp
              FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(heroWordSpacing, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(2.dp)
              ) {
                ayah.words.forEach { word ->
                  if (word.isPause) {
                    if (mushafScript == MushafScript.INDOPAK) {
                      key(word.position) {
                        HeroPauseSignToken(
                          text = word.arabicFor(mushafScript),
                          quranFontFamily = activeQuranFont,
                          arabicFontSize = mushafFontSize,
                          lineHeight = mushafLineHeight,
                          fontWeight = mushafScript.quranFontWeight(),
                          textColor = noorColors.fullAyahArabicText,
                          position = word.position
                        )
                      }
                    }
                  } else {
                    key(word.position) {
                      val isHeroWordActive = activeWordPosition == word.position
                      val onHeroWordClick = remember(word.position, onWordClick) {
                        { onWordClick(word) }
                      }
                      HeroAyahWordToken(
                        word = word,
                        mushafScript = mushafScript,
                        quranFontFamily = activeQuranFont,
                        arabicFontSize = mushafFontSize,
                        lineHeight = mushafLineHeight,
                        isHighlighted = isHeroWordActive,
                        onClick = onHeroWordClick
                      )
                    }
                  }
                }

                // Gold Ayah end `(2)` (`(12 * s).sp`)
                Box(
                  modifier = Modifier
                    .align(Alignment.CenterVertically)
                    .padding(horizontal = 3.dp)
                    .testTag("ayah_end_mark_${ayah.ayahNumber}")
                ) {
                  CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Text(
                      text = verseEndNumber,
                      fontFamily = FontFamily.SansSerif,
                      fontSize = (12f * s).sp,
                      fontWeight = FontWeight.SemiBold,
                      color = goldAccent,
                      lineHeight = mushafLineHeight.sp
                    )
                  }
                }
              }
            } else {
              Text(
                text = "${ayah.arabicTextFor(mushafScript)} $verseEndNumber",
                fontFamily = activeQuranFont,
                fontSize = mushafFontSize.sp,
                fontWeight = mushafScript.quranFontWeight(),
                lineHeight = mushafLineHeight.sp,
                color = noorColors.fullAyahArabicText,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
              )
            }
          }
        }

        // Bottom spacing after Mushaf box: `(5 + 4 * s).dp`
        Spacer(modifier = Modifier.height((5f + 4f * s).dp))

        // 3. Side-aligned hint (`Tap word for audio`) + Word-by-Word Grid (`wbw-grid`)
        if (ayah.words.isNotEmpty()) {
          val hintColor = when {
            !noorColors.isDark -> HintIvoryColor
            noorColors.appTheme == AppTheme.THEME_4_MIDNIGHT_SLATE -> HintNavyColor
            else -> HintDarkColor
          }.copy(alpha = 0.78f)

          CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(start = 2.dp, bottom = (5f + 4f * s).dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Text(
                text = "Tap word for audio",
                fontFamily = FontFamily.SansSerif,
                fontSize = 8.8.sp,
                fontWeight = FontWeight.Normal,
                letterSpacing = 0.2.sp,
                color = hintColor,
                maxLines = 1,
                modifier = Modifier.testTag("tap_word_audio_hint_${ayah.surahNumber}_${ayah.ayahNumber}")
              )
            }
          }

          WordByWordSection(
            words = ayah.words,
            arabicFontSize = wordArabicFontSize,
            translationFontSize = wordEnglishFontSize,
            pageScale = s,
            mushafScript = mushafScript,
            showTransliteration = showTransliteration,
            activeWordPosition = activeWordPosition,
            isPlayingAudio = isWordAudioActive,
            isSpeakingMeaning = isSpeakingMeaning,
            onWordClick = onWordClick
          )
          // WBW grid bottom margin: `(8 + 6 * s).dp`
          Spacer(modifier = Modifier.height((8f + 6f * s).dp))
        }

        // 4. Full Translation directly below `wbw-grid`
        val hasOverride = !translationOverride.isNullOrBlank()
        TranslationSection(
          translation = if (hasOverride) translationOverride!! else ayah.englishTranslation,
          pageScale = s,
          label = translationLabel,
          language = translationLanguage,
          isUsingFallbackEnglish = translationLanguage != ReaderTextLanguage.ENGLISH && !hasOverride,
          isLoading = isLoadingTranslation && !hasOverride,
          offlineErrorMessage = if (!hasOverride) translationErrorMessage else null,
          onRetryTranslation = onRetryTranslation
        )

        // 5. Footer row (`.tr-foot`): top margin `(7 + 4 * s).dp`, `1.dp` top divider (`--line`),
        // top padding `(6 + 4 * s).dp`, `26.dp` Read Tafseer pill on left + `9.5.sp` Regular Ayah key on right
        Spacer(modifier = Modifier.height((7f + 4f * s).dp))
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(noorColors.cardBorder)
        )
        Spacer(modifier = Modifier.height((6f + 4f * s).dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          ReadTafseerTriggerBar(
            tafseerShortName = tafseerShortName,
            tafseerLanguage = tafseerLanguage,
            isExpanded = isTafseerExpanded,
            onClick = onToggleTafseer,
            testTag = "read_tafseer_button_${ayah.surahNumber}_${ayah.ayahNumber}",
            modifier = Modifier.weight(1f, fill = false)
          )

          Text(
            text = verseRefText,
            fontFamily = FontFamily.SansSerif,
            fontSize = 9.5.sp,
            fontWeight = FontWeight.Normal,
            color = noorColors.mutedText,
            maxLines = 1,
            softWrap = false,
            modifier = Modifier
              .padding(start = 8.dp)
              .testTag("ayah_footer_ref_${ayah.surahNumber}_${ayah.ayahNumber}")
          )
        }

        // 6. Expandable Per-Ayah Tafseer Drawer directly below the trigger
        TafseerSection(
          visible = isTafseerExpanded,
          bookName = tafseerLabel,
          bookAuthor = tafseerAuthor,
          tafseerText = tafseerText,
          isLoading = isLoadingTafseer,
          pageScale = s,
          language = tafseerLanguage,
          onClose = onCloseTafseer,
          onRetry = onRetryTafseer,
          verseTag = "${ayah.surahNumber}_${ayah.ayahNumber}"
        )
      }
    }
  }
}

/**
 * Exact Slim `26.dp` Bottom `Read Tafseer` Pill (`.taf-pill`):
 * - Fixed `Modifier.height(26.dp)`, `wrapContentWidth()`, `8.dp` horizontal padding, `6.dp` radius,
 *   `1.dp` `--line` border + `1.2.dp` `--line-s` bottom edge, `--tile-bg` background
 * - When expanded: `--prem-bg` background, `1.dp` `Color(0x73B08538)` border, `--prem-ink` text
 * - Row (`4.5.dp` gap): `9.dp` gold book icon, `"Read Tafseer"`/`"Hide Tafseer"` (`9.2.sp` Regular),
 *   gold `"·"`, short name (`9.2.sp` EN / `9.sp` UR Regular `includeFontPadding=false` lifted `-3.dp` / `9.8.sp` AR),
 *   `9.dp` chevron (`--muted`, turns `--gold` & rotates `180f` when open).
 */
@Composable
private fun ReadTafseerTriggerBar(
  tafseerShortName: String,
  tafseerLanguage: ReaderTextLanguage,
  isExpanded: Boolean,
  onClick: () -> Unit,
  testTag: String,
  modifier: Modifier = Modifier
) {
  val noorColors = LocalNoorColors.current
  val urduFontFamily = LocalUrduFontFamily.current
  val goldAccent = if (noorColors.isDark) noorColors.primaryGold else Style4EGold
  val isUrdu = tafseerLanguage == ReaderTextLanguage.URDU || UrduFontManager.containsUrduCharacters(tafseerShortName)
  val isArabic = !isUrdu && tafseerLanguage == ReaderTextLanguage.ARABIC
  val isRtlBook = isUrdu || isArabic
  val chevronRotation by animateFloatAsState(
    targetValue = if (isExpanded) 180f else 0f,
    animationSpec = tween(180),
    label = "tafseer_chevron_rotation"
  )

  val tileBgBrush = when {
    !noorColors.isDark -> Brush.verticalGradient(listOf(PillIvoryStart, PillIvoryEnd))
    noorColors.appTheme == AppTheme.THEME_4_MIDNIGHT_SLATE -> Brush.verticalGradient(listOf(PillNavyStart, PillNavyEnd))
    else -> Brush.verticalGradient(listOf(PillDarkStart, PillDarkEnd))
  }
  val premBgColor = when {
    !noorColors.isDark -> PillPremBgIvory
    noorColors.appTheme == AppTheme.THEME_4_MIDNIGHT_SLATE -> PillPremBgNavy
    else -> PillPremBgDark
  }
  val lineStrongColor = when {
    !noorColors.isDark -> PillIvoryLineStrong
    noorColors.appTheme == AppTheme.THEME_4_MIDNIGHT_SLATE -> PillNavyLineStrong
    else -> PillDarkLineStrong
  }
  val premInkColor = if (noorColors.isDark) noorColors.lightGold else Style4EGoldInkLight
  val textColor = if (isExpanded) premInkColor else MaterialTheme.colorScheme.onSurface
  val borderColor = if (isExpanded) PillPremBorder else noorColors.cardBorder

  val shortNameFont = when {
    isUrdu -> urduFontFamily
    isArabic -> NotoNaskhArabicFontFamily
    else -> FontFamily.SansSerif
  }
  val shortNameSizeSp = when {
    isUrdu -> 9f
    isArabic -> 9.8f
    else -> 9.2f
  }
  val shortNameLineHeight = when {
    isUrdu -> 9.sp
    isArabic -> 11.sp
    else -> 11.sp
  }
  val compactStyle = LocalTextStyle.current.copy(
    platformStyle = PillCompactPlatformTextStyle,
    lineHeightStyle = PillCompactLineHeightStyle
  )

  val backgroundModifier = if (isExpanded) {
    Modifier.background(premBgColor)
  } else {
    Modifier
      .background(tileBgBrush)
      .drawWithContent {
        drawContent()
        val edgeH = 1.2.dp.toPx()
        drawRect(
          color = lineStrongColor,
          topLeft = Offset(0f, size.height - edgeH),
          size = Size(size.width, edgeH)
        )
      }
  }

  CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
    Row(
      modifier = modifier
        .wrapContentWidth()
        .height(TafseerPillFixedHeight)
        .clip(TafseerTriggerShape)
        .clipToBounds()
        .then(backgroundModifier)
        .border(1.dp, borderColor, TafseerTriggerShape)
        .clickable(onClick = onClick)
        .padding(horizontal = 8.dp)
        .testTag(testTag),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(4.5.dp)
    ) {
      Icon(
        imageVector = Icons.AutoMirrored.Filled.MenuBook,
        contentDescription = null,
        tint = goldAccent,
        modifier = Modifier.size(9.dp)
      )
      Text(
        text = if (isExpanded) "Hide Tafseer" else "Read Tafseer",
        fontFamily = FontFamily.SansSerif,
        fontSize = 9.2.sp,
        lineHeight = 11.sp,
        fontWeight = FontWeight.Normal,
        color = textColor,
        style = compactStyle,
        maxLines = 1,
        softWrap = false
      )
      Text(
        text = "·",
        fontFamily = FontFamily.SansSerif,
        fontSize = 9.2.sp,
        lineHeight = 11.sp,
        fontWeight = FontWeight.Normal,
        color = goldAccent,
        style = compactStyle,
        maxLines = 1,
        softWrap = false
      )
      Box(
        modifier = Modifier
          .weight(1f, fill = false)
          .then(if (isUrdu) Modifier.wrapContentHeight(unbounded = true) else Modifier),
        contentAlignment = Alignment.Center
      ) {
        CompositionLocalProvider(
          LocalLayoutDirection provides if (isRtlBook) LayoutDirection.Rtl else LayoutDirection.Ltr
        ) {
          Text(
            text = tafseerShortName,
            fontFamily = shortNameFont,
            fontSize = shortNameSizeSp.sp,
            lineHeight = shortNameLineHeight,
            fontWeight = FontWeight.Normal,
            color = textColor,
            style = compactStyle,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
            modifier = if (isUrdu) Modifier.offset(y = (-3).dp) else Modifier
          )
        }
      }
      Icon(
        imageVector = Icons.Default.KeyboardArrowDown,
        contentDescription = if (isExpanded) "Collapse Tafseer" else "Expand Tafseer",
        tint = if (isExpanded) goldAccent else noorColors.mutedText,
        modifier = Modifier
          .size(9.dp)
          .rotate(chevronRotation)
      )
    }
  }
}

@Composable
private fun CapsuleVerticalDivider(color: Color) {
  Box(
    modifier = Modifier
      .width(1.dp)
      .height(11.dp)
      .background(color.copy(alpha = 0.85f))
  )
}

/**
 * Exact `act-btn` inside `ayah-audio-capsule`:
 * - height `20.dp`, hPad `6.dp` (`4.5.dp` on `< 375.dp`), radius `4.5.dp`, `10.sp` (`9.5.sp` narrow) Medium, `10.dp` icon
 * - When active (`active-prem`): warm gold gradient, gold border, `4.dp` leading gold status dot, warm gold ink
 */
@Composable
private fun CapsuleActionButton(
  label: String,
  icon: ImageVector?,
  isActive: Boolean,
  isNarrow: Boolean,
  onClick: () -> Unit,
  testTag: String,
  isBuffering: Boolean = false,
  showIconWhenActive: Boolean = false,
  accentIconWhenInactive: Boolean = false
) {
  val noorColors = LocalNoorColors.current
  val goldAccent = if (noorColors.isDark) noorColors.primaryGold else Style4EGold

  val bgBrush = if (isActive) {
    if (noorColors.isDark) {
      Brush.verticalGradient(
        listOf(
          noorColors.primaryGold.copy(alpha = 0.28f),
          noorColors.primaryGold.copy(alpha = 0.14f)
        )
      )
    } else {
      Brush.verticalGradient(listOf(Style4EGoldGradStartLight, Style4EGoldGradEndLight))
    }
  } else {
    Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent))
  }

  val contentColor = when {
    isActive && noorColors.isDark -> noorColors.lightGold
    isActive -> Style4EGoldInkLight
    else -> MaterialTheme.colorScheme.onSurface
  }

  Row(
    modifier = Modifier
      .height(20.dp)
      .clip(ActBtnShape)
      .background(bgBrush)
      .then(
        if (isActive) Modifier.border(1.dp, goldAccent, ActBtnShape) else Modifier
      )
      .clickable(onClick = onClick)
      .padding(horizontal = if (isNarrow) 4.5.dp else 6.dp)
      .testTag(testTag),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(2.5.dp)
  ) {
    if (isBuffering) {
      CircularProgressIndicator(
        strokeWidth = 1.4.dp,
        color = goldAccent,
        modifier = Modifier.size(9.5.dp)
      )
    } else if (isActive && !showIconWhenActive) {
      Box(
        modifier = Modifier
          .size(4.dp)
          .clip(CircleShape)
          .background(goldAccent)
      )
    } else if (icon != null) {
      val iconTint = when {
        isActive -> contentColor
        accentIconWhenInactive -> goldAccent
        else -> contentColor.copy(alpha = 0.85f)
      }
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = iconTint,
        modifier = Modifier.size(10.dp)
      )
    }

    Text(
      text = label,
      fontFamily = FontFamily.SansSerif,
      fontSize = if (isNarrow) 9.5.sp else 10.sp,
      fontWeight = FontWeight.Medium,
      color = contentColor,
      maxLines = 1,
      softWrap = false
    )
  }
}

/**
 * Inline South Asian (Bar-e-Sagheer) Waqf / pause sign token (`char_type_name == "pause"`)
 * inside the Indo-Pak Mushaf box. Non-clickable so word-by-word audio sync stays aligned with spoken words.
 */
@Composable
private fun HeroPauseSignToken(
  text: String,
  quranFontFamily: FontFamily,
  arabicFontSize: Float,
  lineHeight: Float,
  fontWeight: FontWeight,
  textColor: Color,
  position: Int
) {
  Box(
    modifier = Modifier
      .padding(horizontal = 1.dp, vertical = 1.dp)
      .testTag("hero_pause_$position")
  ) {
    Text(
      text = text,
      fontFamily = quranFontFamily,
      fontSize = arabicFontSize.sp,
      fontWeight = fontWeight,
      lineHeight = lineHeight.sp,
      color = textColor
    )
  }
}

/**
 * Individually tappable Arabic word inside `mushaf-area`.
 * Active word highlight: `rgba(182,134,44,0.12)` background + `1.dp` `#B6862C` outline.
 */
@Composable
private fun HeroAyahWordToken(
  word: WordTranslation,
  mushafScript: MushafScript,
  quranFontFamily: FontFamily,
  arabicFontSize: Float,
  lineHeight: Float,
  isHighlighted: Boolean,
  onClick: () -> Unit
) {
  val noorColors = LocalNoorColors.current
  val goldOutline = if (noorColors.isDark) noorColors.primaryGold else Style4EGold
  val activeBg = if (noorColors.isDark) {
    noorColors.primaryGold.copy(alpha = 0.16f)
  } else {
    Style4EGold.copy(alpha = 0.12f)
  }

  val highlightBg = if (isHighlighted) activeBg else Color.Transparent
  val textColor = if (isHighlighted) noorColors.heroWordHighlightText else noorColors.fullAyahArabicText

  Box(
    modifier = Modifier
      .clip(HeroWordHighlightShape)
      .background(highlightBg)
      .then(
        if (isHighlighted) {
          Modifier.border(1.dp, goldOutline, HeroWordHighlightShape)
        } else {
          Modifier
        }
      )
      .clickable(onClick = onClick)
      .padding(horizontal = 3.5.dp, vertical = 1.dp)
      .testTag("hero_word_${word.position}")
  ) {
    Text(
      text = word.arabicFor(mushafScript),
      fontFamily = quranFontFamily,
      fontSize = arabicFontSize.sp,
      fontWeight = mushafScript.quranFontWeight(),
      lineHeight = lineHeight.sp,
      color = textColor
    )
  }
}

/**
 * Slim 3.dp interactive audio progress bar beneath the Ayah card header during playback.
 * Uses a Midnight Navy (#182C4C) to Warm Gold (#B6862C) gradient fill and gold thumb
 * matching the Ivory, Navy, and Dark themes (zero green).
 */
@Composable
private fun SlimAyahAudioProgressBar(
  progress: Float,
  isActive: Boolean,
  isPlaying: Boolean,
  positionMs: Long,
  durationMs: Long,
  onSeek: (Float) -> Unit,
  modifier: Modifier = Modifier
) {
  val noorColors = LocalNoorColors.current
  val clampedProgress = progress.coerceIn(0f, 1f)

  val trackColor = if (noorColors.isDark) {
    AudioSeekBarNavy.copy(alpha = 0.55f)
  } else {
    noorColors.cardBorder.copy(alpha = 0.78f)
  }
  val fillStart = AudioSeekBarNavy
  val fillEnd = AudioSeekBarGold
  val thumbColor = AudioSeekBarGold
  val elapsedTextColor = if (noorColors.isDark) noorColors.primaryGold else AudioSeekBarGold

  Column(modifier = modifier) {
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .height(14.dp)
        .pointerInput(Unit) {
          detectTapGestures { offset ->
            if (size.width > 0) {
              onSeek((offset.x / size.width.toFloat()).coerceIn(0f, 1f))
            }
          }
        }
        .pointerInput(Unit) {
          detectHorizontalDragGestures { change, _ ->
            change.consume()
            if (size.width > 0) {
              onSeek((change.position.x / size.width.toFloat()).coerceIn(0f, 1f))
            }
          }
        },
      contentAlignment = Alignment.Center
    ) {
      Canvas(
        modifier = Modifier
          .fillMaxWidth()
          .height(12.dp)
      ) {
        val barHeight = 3.dp.toPx()
        val barTop = (size.height - barHeight) / 2f
        val cornerRadius = CornerRadius(barHeight / 2f, barHeight / 2f)

        drawRoundRect(
          color = trackColor,
          topLeft = Offset(0f, barTop),
          size = Size(size.width, barHeight),
          cornerRadius = cornerRadius
        )

        val fillWidth = (size.width * clampedProgress).coerceIn(0f, size.width)
        if (fillWidth > 0f) {
          drawRoundRect(
            brush = Brush.horizontalGradient(
              colors = listOf(fillStart, fillEnd),
              startX = 0f,
              endX = fillWidth.coerceAtLeast(1f)
            ),
            topLeft = Offset(0f, barTop),
            size = Size(fillWidth, barHeight),
            cornerRadius = cornerRadius
          )
        }

        if (isActive) {
          val thumbRadius = if (isPlaying) 4.2.dp.toPx() else 3.5.dp.toPx()
          val cx = fillWidth.coerceIn(thumbRadius, (size.width - thumbRadius).coerceAtLeast(thumbRadius))
          drawCircle(
            color = thumbColor,
            radius = thumbRadius,
            center = Offset(cx, size.height / 2f)
          )
        }
      }
    }

    if (isActive && durationMs > 0L) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(top = 1.dp),
        horizontalArrangement = Arrangement.SpaceBetween
      ) {
        Text(
          text = QuranAudioUrls.formatDurationMs(positionMs),
          fontFamily = FontFamily.SansSerif,
          fontSize = 10.sp,
          color = elapsedTextColor
        )
        Text(
          text = QuranAudioUrls.formatDurationMs(durationMs),
          fontFamily = FontFamily.SansSerif,
          fontSize = 10.sp,
          color = noorColors.mutedText
        )
      }
    }
  }
}
