package com.example.audio

import androidx.compose.runtime.Immutable

@Immutable
data class QariInfo(
  val rank: Int,
  val id: String,
  val name: String,
  val quranComId: Int?,
  val everyAyahFolder: String,
  val styleLabel: String
) {
  val hasWordSync: Boolean get() = quranComId != null
  val compactDisplayLabel: String get() = "$rank $name"
}

/**
 * Ranked catalog of the 12 most widely listened Quran reciters (1 to 12, no '#' prefix).
 * Reciters with a [QariInfo.quranComId] support exact word-level timestamp synchronization
 * via Quran.com v4 chapter recitations segments alongside EveryAyah MP3 streaming.
 */
object QariCatalog {
  val ALL: List<QariInfo> = listOf(
    QariInfo(
      rank = 1,
      id = "alafasy",
      name = "Mishary Rashid Alafasy",
      quranComId = 7,
      everyAyahFolder = "Alafasy_128kbps",
      styleLabel = "Murattal • 128 kbps"
    ),
    QariInfo(
      rank = 2,
      id = "abdul_basit",
      name = "Abdul Basit Abdul Samad",
      quranComId = 2,
      everyAyahFolder = "Abdul_Basit_Murattal_192kbps",
      styleLabel = "Murattal • 192 kbps"
    ),
    QariInfo(
      rank = 3,
      id = "sudais",
      name = "Abdur-Rahman as-Sudais",
      quranComId = 3,
      everyAyahFolder = "Abdurrahmaan_As-Sudais_192kbps",
      styleLabel = "Murattal • 192 kbps"
    ),
    QariInfo(
      rank = 4,
      id = "ghamdi",
      name = "Saad Al-Ghamdi",
      quranComId = null,
      everyAyahFolder = "Ghamadi_40kbps",
      styleLabel = "Murattal • 40 kbps"
    ),
    QariInfo(
      rank = 5,
      id = "muaiqly",
      name = "Maher Al-Muaiqly",
      quranComId = null,
      everyAyahFolder = "MaherAlMuaiqly128kbps",
      styleLabel = "Murattal • 128 kbps"
    ),
    QariInfo(
      rank = 6,
      id = "shuraim",
      name = "Saud al-Shuraim",
      quranComId = 10,
      everyAyahFolder = "Saood_ash-Shuraym_128kbps",
      styleLabel = "Murattal • 128 kbps"
    ),
    QariInfo(
      rank = 7,
      id = "husary",
      name = "Mahmoud Khalil Al-Husary",
      quranComId = 6,
      everyAyahFolder = "Husary_128kbps",
      styleLabel = "Murattal • 128 kbps"
    ),
    QariInfo(
      rank = 8,
      id = "minshawi",
      name = "Mohamed Siddiq al-Minshawi",
      quranComId = 9,
      everyAyahFolder = "Minshawy_Murattal_192kbps".let { "Minshawy_Murattal_128kbps" },
      styleLabel = "Murattal • 128 kbps"
    ),
    QariInfo(
      rank = 9,
      id = "dosari",
      name = "Yasser Al-Dosari",
      quranComId = null,
      everyAyahFolder = "Yasser_Ad-Dussary_128kbps",
      styleLabel = "Murattal • 128 kbps"
    ),
    QariInfo(
      rank = 10,
      id = "shatri",
      name = "Abu Bakr al-Shatri",
      quranComId = 4,
      everyAyahFolder = "Abu_Bakr_Ash-Shaatree_128kbps",
      styleLabel = "Murattal • 128 kbps"
    ),
    QariInfo(
      rank = 11,
      id = "rifai",
      name = "Hani ar-Rifai",
      quranComId = 5,
      everyAyahFolder = "Hani_Rifai_192kbps",
      styleLabel = "Murattal • 192 kbps"
    ),
    QariInfo(
      rank = 12,
      id = "husary_muallim",
      name = "Al-Husary (Muallim)",
      quranComId = 12,
      everyAyahFolder = "Husary_Muallim_128kbps",
      styleLabel = "Teaching • 128 kbps"
    )
  )

  val DEFAULT: QariInfo = ALL.first()

  fun byId(id: String?): QariInfo = ALL.firstOrNull { it.id == id } ?: DEFAULT
}
