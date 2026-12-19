package com.example.audio

import androidx.compose.runtime.Immutable

@Immutable
data class QariInfo(
  val rank: Int,
  val id: String,
  val name: String,
  val quranComId: Int?,
  val everyAyahFolder: String,
  val styleLabel: String,
  val shortName: String = name.substringAfterLast(' ').ifBlank { name }
) {
  val hasWordSync: Boolean get() = quranComId != null
  val compactDisplayLabel: String get() = "$rank $name"
}

/**
 * Built-in catalog of 12 EveryAyah.com Quran reciters (`https://everyayah.com/data/{folder}/{sss}{aaa}.mp3`).
 * Reciters with a [QariInfo.quranComId] also support exact word-level timestamp synchronization
 * via Quran Foundation v4 chapter recitation segments.
 */
object QariCatalog {
  val ALL: List<QariInfo> = listOf(
    QariInfo(
      rank = 1,
      id = "alafasy",
      name = "Mishary Rashid Alafasy",
      quranComId = 7,
      everyAyahFolder = "Alafasy_128kbps",
      styleLabel = "Murattal",
      shortName = "Alafasy"
    ),
    QariInfo(
      rank = 2,
      id = "husary",
      name = "Mahmoud Khalil Al-Husary",
      quranComId = 6,
      everyAyahFolder = "Husary_128kbps",
      styleLabel = "Clear Tajweed",
      shortName = "Husary"
    ),
    QariInfo(
      rank = 3,
      id = "sudais",
      name = "Abdur-Rahman As-Sudais",
      quranComId = 3,
      everyAyahFolder = "Abdurrahmaan_As-Sudais_192kbps",
      styleLabel = "Masjid al-Haram",
      shortName = "Sudais"
    ),
    QariInfo(
      rank = 4,
      id = "shuraim",
      name = "Saud Al-Shuraim",
      quranComId = 10,
      everyAyahFolder = "Saood_ash-Shuraym_192kbps",
      styleLabel = "Masjid al-Haram",
      shortName = "Shuraim"
    ),
    QariInfo(
      rank = 5,
      id = "muaiqly",
      name = "Maher Al-Muaiqly",
      quranComId = null,
      everyAyahFolder = "MaherAlMuaiqly128kbps",
      styleLabel = "Masjid al-Haram",
      shortName = "Muaiqly"
    ),
    QariInfo(
      rank = 6,
      id = "dosari",
      name = "Yasser Al-Dosari",
      quranComId = null,
      everyAyahFolder = "Yasser_Ad-Dussary_128kbps",
      styleLabel = "Masjid al-Haram",
      shortName = "Dosari"
    ),
    QariInfo(
      rank = 7,
      id = "ghamdi",
      name = "Saad Al-Ghamdi",
      quranComId = null,
      everyAyahFolder = "Ghamadi_40kbps",
      styleLabel = "Smooth Murattal",
      shortName = "Ghamdi"
    ),
    QariInfo(
      rank = 8,
      id = "abdul_basit",
      name = "Abdul Basit Samad",
      quranComId = 2,
      everyAyahFolder = "Abdul_Basit_Murattal_192kbps",
      styleLabel = "Classic Murattal",
      shortName = "Abdul Basit"
    ),
    QariInfo(
      rank = 9,
      id = "minshawi",
      name = "Siddiq Al-Minshawi",
      quranComId = 9,
      everyAyahFolder = "Minshawy_Murattal_128kbps",
      styleLabel = "Soulful Murattal",
      shortName = "Minshawi"
    ),
    QariInfo(
      rank = 10,
      id = "hudhaify",
      name = "Ali Al-Hudhaify",
      quranComId = null,
      everyAyahFolder = "Hudhaify_128kbps",
      styleLabel = "Masjid an-Nabawi",
      shortName = "Hudhaify"
    ),
    QariInfo(
      rank = 11,
      id = "shatri",
      name = "Abu Bakr Al-Shatri",
      quranComId = 4,
      everyAyahFolder = "Abu_Bakr_Ash-Shaatree_128kbps",
      styleLabel = "Calm Murattal",
      shortName = "Shatri"
    ),
    QariInfo(
      rank = 12,
      id = "ayman_suwaid",
      name = "Ayman Suwaid",
      quranComId = null,
      everyAyahFolder = "Ayman_Sowaid_64kbps",
      styleLabel = "Tajweed Master",
      shortName = "Ayman Suwaid"
    )
  )

  val DEFAULT: QariInfo = ALL.first()

  fun byId(id: String?): QariInfo = ALL.firstOrNull { it.id == id } ?: DEFAULT
}
