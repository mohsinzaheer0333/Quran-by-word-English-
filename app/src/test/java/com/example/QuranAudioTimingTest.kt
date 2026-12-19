package com.example

import com.example.audio.AyahPlaybackLoopMode
import com.example.audio.QariCatalog
import com.example.audio.QuranAudioUrls
import com.example.audio.WordTimingCalculator
import com.example.model.WordTranslation
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class QuranAudioTimingTest {

  @Test
  fun wordAndAyahAudioUrls_formatWithThreeDigitZeroPadding() {
    assertEquals(
      "https://audio.qurancdn.com/wbw/001_001_001.mp3",
      QuranAudioUrls.wordAudioUrl(1, 1, 1)
    )
    assertEquals(
      "https://audio.qurancdn.com/wbw/002_255_012.mp3",
      QuranAudioUrls.wordAudioUrl(2, 255, 12)
    )
    assertEquals(
      "https://everyayah.com/data/Alafasy_128kbps/001001.mp3",
      QuranAudioUrls.everyAyahUrl(QariCatalog.DEFAULT, 1, 1)
    )
    assertEquals(
      "https://everyayah.com/data/Husary_Muallim_128kbps/114006.mp3",
      QuranAudioUrls.everyAyahUrl(QariCatalog.byId("husary_muallim"), 114, 6)
    )
  }

  @Test
  fun qariCatalog_containsAll12RankedRecitersWithExpectedWordSyncFlags() {
    assertEquals(12, QariCatalog.ALL.size)
    QariCatalog.ALL.forEachIndexed { idx, qari ->
      assertEquals(idx + 1, qari.rank)
      assertFalse(qari.compactDisplayLabel.contains("#"))
    }
    assertEquals(7, QariCatalog.byId("alafasy").quranComId)
    assertEquals(2, QariCatalog.byId("abdul_basit").quranComId)
    assertEquals(3, QariCatalog.byId("sudais").quranComId)
    assertEquals(null, QariCatalog.byId("ghamdi").quranComId)
    assertEquals(null, QariCatalog.byId("muaiqly").quranComId)
    assertEquals(10, QariCatalog.byId("shuraim").quranComId)
    assertEquals(6, QariCatalog.byId("husary").quranComId)
    assertEquals(9, QariCatalog.byId("minshawi").quranComId)
    assertEquals(null, QariCatalog.byId("dosari").quranComId)
    assertEquals(4, QariCatalog.byId("shatri").quranComId)
    assertEquals(5, QariCatalog.byId("rifai").quranComId)
    assertEquals(12, QariCatalog.byId("husary_muallim").quranComId)
  }

  @Test
  fun playbackSpeed_cyclesThrough075_100_125_150() {
    assertEquals(1.0f, QuranAudioUrls.nextSpeed(0.75f), 0.001f)
    assertEquals(1.25f, QuranAudioUrls.nextSpeed(1.0f), 0.001f)
    assertEquals(1.5f, QuranAudioUrls.nextSpeed(1.25f), 0.001f)
    assertEquals(0.75f, QuranAudioUrls.nextSpeed(1.5f), 0.001f)
    assertEquals("0.75x", QuranAudioUrls.formatSpeed(0.75f))
    assertEquals("1.0x", QuranAudioUrls.formatSpeed(1.0f))
    assertEquals("1.25x", QuranAudioUrls.formatSpeed(1.25f))
    assertEquals("1.5x", QuranAudioUrls.formatSpeed(1.5f))
  }

  @Test
  fun playbackLoopModes_matchExpectedLabelsAndStatusDescriptions() {
    val modes = AyahPlaybackLoopMode.values()
    assertEquals(3, modes.size)
    assertEquals("Once", modes[0].label)
    assertEquals("• Plays 1 ayah", modes[0].description)
    assertEquals("Repeat", modes[1].label)
    assertEquals("• Repeats same ayah", modes[1].description)
    assertEquals("Auto-Next", modes[2].label)
    assertEquals("• Auto plays next ayah", modes[2].description)
  }

  @Test
  fun readerTextCatalog_containsExpectedTafsirAndTranslationBooks() {
    assertEquals(20, com.example.ui.reader.ReaderTextCatalog.TAFSIR_BOOKS.size)
    assertEquals(11, com.example.ui.reader.ReaderTextCatalog.tafsirsForLanguage(com.example.ui.reader.ReaderTextLanguage.ARABIC).size)
    assertEquals(6, com.example.ui.reader.ReaderTextCatalog.tafsirsForLanguage(com.example.ui.reader.ReaderTextLanguage.ENGLISH).size)
    assertEquals(3, com.example.ui.reader.ReaderTextCatalog.tafsirsForLanguage(com.example.ui.reader.ReaderTextLanguage.URDU).size)

    assertEquals(25, com.example.ui.reader.ReaderTextCatalog.TRANSLATION_BOOKS.size)
    assertEquals(13, com.example.ui.reader.ReaderTextCatalog.translationsForLanguage(com.example.ui.reader.ReaderTextLanguage.ENGLISH).size)
    assertEquals(8, com.example.ui.reader.ReaderTextCatalog.translationsForLanguage(com.example.ui.reader.ReaderTextLanguage.URDU).size)
    assertEquals(4, com.example.ui.reader.ReaderTextCatalog.translationsForLanguage(com.example.ui.reader.ReaderTextLanguage.ARABIC).size)

    assertEquals(6, com.example.ui.reader.ReaderTextCatalog.QARI_DROPDOWN_ENTRIES.size)
    assertEquals("Ibn Kathir", com.example.ui.reader.ReaderTextCatalog.DEFAULT_TAFSIR.shortName)
    assertEquals("Saheeh Int.", com.example.ui.reader.ReaderTextCatalog.DEFAULT_TRANSLATION.shortName)
    assertEquals(
      "In the name of Allah.",
      com.example.ui.reader.ReaderTextRepository.cleanHtmlText("<p>In the name of Allah.<sup foot_note=1>1</sup></p>")
    )
  }

  @Test
  fun cleanEnglishForTts_stripsParenthesesAndBrackets() {
    assertEquals("In the name", QuranAudioUrls.cleanEnglishForTts("In (the) name"))
    assertEquals("All praise", QuranAudioUrls.cleanEnglishForTts("[All]   praise"))
  }

  @Test
  fun parseChapterTimestampsJson_normalizesRelativeToTimestampFrom() {
    val sampleJson = """
      {
        "audio_file": {
          "timestamps": [
            {
              "verse_key": "1:2",
              "timestamp_from": 5000,
              "timestamp_to": 9000,
              "segments": [
                [1, 5000, 6000],
                [2, 6000, 7000],
                [3, 7000, 8000],
                [4, 8000, 9000]
              ]
            }
          ]
        }
      }
    """.trimIndent()

    val parsed = WordTimingCalculator.parseChapterTimestampsJson(sampleJson)
    val segments = parsed["1:2"]
    assertNotNull(segments)
    assertEquals(4, segments!!.size)
    assertEquals(0L, segments[0].startMs)
    assertEquals(1000L, segments[0].endMs)
    assertEquals(4000L, segments[0].verseDurationMs)
    assertEquals(1, WordTimingCalculator.findActiveWordPositionByMs(segments, 400L, 4000L))
    assertEquals(2, WordTimingCalculator.findActiveWordPositionByMs(segments, 1400L, 4000L))
    assertEquals(3, WordTimingCalculator.findActiveWordPositionByMs(segments, 2400L, 4000L))
    assertEquals(4, WordTimingCalculator.findActiveWordPositionByMs(segments, 3500L, 4000L))
  }

  @Test
  fun phoneticFallbackSegments_coverFullDurationMonotonically() {
    val words = listOf(
      WordTranslation(1, 1, "بِسْمِ", "In the name"),
      WordTranslation(2, 2, "ٱللَّهِ", "of Allah"),
      WordTranslation(3, 3, "ٱلرَّحْمَـٰنِ", "the Most Gracious"),
      WordTranslation(4, 4, "ٱلرَّحِيمِ", "the Most Merciful")
    )
    val segments = WordTimingCalculator.buildPhoneticFallbackSegments(words)
    assertEquals(4, segments.size)
    for (i in 0 until segments.lastIndex) {
      assertTrue(segments[i].endFraction <= segments[i + 1].startFraction + 0.0001f)
    }
    assertEquals(1, WordTimingCalculator.findActiveWordPosition(segments, 0.0f))
    assertEquals(4, WordTimingCalculator.findActiveWordPosition(segments, 0.99f))
  }

  @Test
  fun audioPlaybackState_pausedPreservesTimestampWordAndLoopMode() {
    for (mode in AyahPlaybackLoopMode.values()) {
      val pausedState = com.example.audio.AudioPlaybackState(
        mode = com.example.audio.AudioPlaybackMode.FULL_AYAH,
        activeVerseKey = "2:255",
        activeWordPosition = 7,
        isPlaying = false,
        isBuffering = false,
        isPaused = true,
        progress = 0.42f,
        currentPositionMs = 5240L,
        durationMs = 12480L,
        loopMode = mode
      )
      assertTrue(pausedState.isAyahActive("2:255"))
      assertFalse(pausedState.isAyahPlaying("2:255"))
      assertTrue(pausedState.isAyahPaused("2:255"))
      assertEquals(7, pausedState.activeWordForVerse("2:255"))
      assertEquals(5240L, pausedState.currentPositionMs)
      assertEquals(mode, pausedState.loopMode)
    }
  }
}
