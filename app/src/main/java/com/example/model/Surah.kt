package com.example.model

import androidx.compose.runtime.Immutable

/**
 * Metadata for a Surah (Chapter) of the Holy Quran.
 */
@Immutable
data class SurahInfo(
  val number: Int,
  val nameSimple: String,
  val nameArabic: String,
  val nameComplex: String,
  val versesCount: Int,
  val revelationPlace: String
)
