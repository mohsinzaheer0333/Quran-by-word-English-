package com.example.ui.theme

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.font.FontFamily
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Generous Urdu Nastaliq line-height multiplier (`2.1x`) so upper/lower dots (nuqtay)
 * and stacked ligatures in `Noto Nastaliq Urdu` never clip vertically in headers,
 * cascading menus, translations, tafsirs, or toasts.
 */
const val URDU_LINE_HEIGHT_MULTIPLIER: Float = 2.1f

/**
 * Enforces `includeFontPadding = true` so full Android Nastaliq ascent/descent bounds
 * are preserved and Urdu dots (nuqtay) never clip.
 */
val UrduPlatformTextStyle: PlatformTextStyle = PlatformTextStyle(includeFontPadding = true)

/**
 * CompositionLocal providing the universal commercial-safe Urdu FontFamily across the entire app:
 * bundled `Noto Nastaliq Urdu` (SIL OFL 1.1, `R.font.noto_nastaliq_urdu`).
 */
val LocalUrduFontFamily = staticCompositionLocalOf<FontFamily> { NotoNastaliqUrduFontFamily }

/**
 * Universal Urdu typography utilities backed exclusively by locally bundled
 * `Noto Nastaliq Urdu` (SIL OFL 1.1) — zero runtime font downloads, 100% offline & commercial-safe.
 */
object UrduFontManager {
  private val _urduFontFamily = MutableStateFlow<FontFamily>(NotoNastaliqUrduFontFamily)
  val urduFontFamily: StateFlow<FontFamily> = _urduFontFamily.asStateFlow()

  /**
   * Computes generous `2.1x` line-height in sp for `Noto Nastaliq Urdu` text.
   */
  fun urduLineHeightSp(fontSizeSp: Float): Float = fontSizeSp * URDU_LINE_HEIGHT_MULTIPLIER

  /**
   * Detects Urdu-specific characters (`ٹ ڈ ڑ ں ے ہ ھ پ چ ژ گ ک ی` and Urdu punctuation)
   * so mixed toasts/labels automatically adopt `Noto Nastaliq Urdu` and RTL layout.
   */
  fun containsUrduCharacters(text: String): Boolean {
    if (text.contains("اردو")) return true
    for (ch in text) {
      val code = ch.code
      val isUrduSpecific = code == 0x0679 || // ٹ
        code == 0x0688 || // ڈ
        code == 0x0691 || // ڑ
        code == 0x06BA || // ں
        code == 0x06D2 || // ے
        code == 0x06D3 || // ۓ
        code == 0x06C1 || // ہ
        code == 0x06BE || // ھ
        code == 0x067E || // پ
        code == 0x0686 || // چ
        code == 0x0698 || // ژ
        code == 0x06AF || // گ
        code == 0x06A9 || // ک
        code == 0x06CC || // ی
        code == 0x06C2 || // ۂ
        code == 0x06C3 || // ۃ
        code == 0x06D4    // ۔
      if (isUrduSpecific) return true
    }
    return false
  }
}
