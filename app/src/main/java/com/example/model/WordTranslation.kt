package com.example.model

import androidx.compose.runtime.Immutable

/**
 * Represents a single word of a Quranic Ayah with its Arabic text and translation.
 * Marked as @Immutable to enable Compose skipping optimizations.
 */
@Immutable
data class WordTranslation(
  val id: Int,
  val position: Int,
  val arabic: String,
  val english: String,
  val transliteration: String? = null,
  val arabicIndopak: String = arabic,
  val charTypeName: String = CHAR_TYPE_WORD
) {
  val isPause: Boolean
    get() = charTypeName == CHAR_TYPE_PAUSE ||
      charTypeName == CHAR_TYPE_SAJDAH ||
      charTypeName == CHAR_TYPE_RUB_EL_HIZB
  val isWord: Boolean get() = charTypeName == CHAR_TYPE_WORD

  fun arabicFor(script: MushafScript): String = when (script) {
    MushafScript.UTHMANI -> arabic
    MushafScript.INDOPAK -> arabicIndopak.ifEmpty { arabic }
  }

  companion object {
    const val CHAR_TYPE_WORD = "word"
    const val CHAR_TYPE_PAUSE = "pause"
    const val CHAR_TYPE_SAJDAH = "sajdah"
    const val CHAR_TYPE_RUB_EL_HIZB = "rub-el-hizb"
    const val CHAR_TYPE_END = "end"
  }
}
