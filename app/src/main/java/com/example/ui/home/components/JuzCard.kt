package com.example.ui.home.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.model.JuzInfo
import com.example.model.MushafScript
import java.util.Locale

@Composable
fun JuzCard(
  juz: JuzInfo,
  mushafScript: MushafScript = MushafScript.UTHMANI,
  onClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  val numberLabel = String.format(Locale.US, "%d", juz.number)
  val rangeLabel = String.format(
    Locale.US,
    "%s %d – %s %d",
    juz.startSurahName,
    juz.startAyah,
    juz.endSurahName,
    juz.endAyah
  )
  val ayahsPillLabel = String.format(Locale.US, "%d Ayahs", juz.totalVerses)

  UnifiedQuranIndexCard(
    numberText = numberLabel,
    title = juz.transliteration,
    metaLeadingText = rangeLabel,
    metaPillText = ayahsPillLabel,
    arabicName = juz.arabicName,
    mushafScript = mushafScript,
    testTag = "juz_card_${juz.number}",
    onClick = onClick,
    modifier = modifier
  )
}
