package com.example.ui.reader

import androidx.compose.runtime.Immutable
import com.example.audio.QariCatalog
import com.example.audio.QariInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedReader
import java.io.File
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.ConcurrentHashMap

enum class ReaderTextLanguage(
  val displayName: String,
  val fly1Label: String,
  val badge: String,
  val isRtl: Boolean
) {
  ARABIC("Arabic", "Arabic", "AR", isRtl = true),
  ENGLISH("English", "English", "EN", isRtl = false),
  URDU("Urdu", "اردو", "UR", isRtl = true)
}

@Immutable
data class TafsirBook(
  val id: String,
  val name: String,
  val shortName: String,
  val author: String,
  val sourceBadge: String,
  val language: ReaderTextLanguage,
  val quranComId: Int? = null,
  val alQuranEdition: String? = null,
  val spa5kSlug: String? = null,
  val quranEncKey: String? = null
) {
  val subtitle: String get() = author
}

@Immutable
data class TranslationBook(
  val id: String,
  val name: String,
  val shortName: String,
  val author: String,
  val sourceBadge: String,
  val language: ReaderTextLanguage,
  val isBundledOffline: Boolean = false,
  val quranComId: Int? = null,
  val alQuranEdition: String? = null,
  val fawazEdition: String? = null,
  val quranEncKey: String? = null,
  val spa5kSlug: String? = null,
  val isTafsirResource: Boolean = false
) {
  val subtitle: String get() = author
}

@Immutable
data class QariDropdownEntry(
  val qariId: String,
  val shortName: String,
  val displayTitle: String,
  val subtitle: String
)

object ReaderTextCatalog {
  // Exact fly1 language order: Arabic, English, اردو
  val FLY1_LANGUAGE_ORDER = listOf(
    ReaderTextLanguage.ARABIC,
    ReaderTextLanguage.ENGLISH,
    ReaderTextLanguage.URDU
  )

  val TAFSIR_LANGUAGE_ORDER = FLY1_LANGUAGE_ORDER
  val TRANSLATION_LANGUAGE_ORDER = FLY1_LANGUAGE_ORDER

  fun tafsirFly2Header(language: ReaderTextLanguage): String = when (language) {
    ReaderTextLanguage.ARABIC -> "التفاسير العربية (${tafsirsForLanguage(language).size})"
    ReaderTextLanguage.ENGLISH -> "English Tafsirs (${tafsirsForLanguage(language).size})"
    ReaderTextLanguage.URDU -> "اردو تفاسیر (${tafsirsForLanguage(language).size})"
  }

  fun translationFly2Header(language: ReaderTextLanguage): String = when (language) {
    ReaderTextLanguage.ENGLISH -> "English Translations (${translationsForLanguage(language).size})"
    ReaderTextLanguage.URDU -> "اردو تراجم (${translationsForLanguage(language).size})"
    ReaderTextLanguage.ARABIC -> "المعاني العربية (${translationsForLanguage(language).size})"
  }

  /**
   * COMPLETE Strictly Ahle Sunnat Tafseer Catalog — 20 Books Total (11 Arabic, 6 English, 3 Urdu).
   */
  val TAFSIR_BOOKS: List<TafsirBook> = listOf(
    // ================= ARABIC TAFSIRS (11) =================
    TafsirBook(
      id = "ar_ibn_kathir",
      name = "تفسير ابن كثير",
      shortName = "ابن كثير",
      author = "الحافظ عماد الدين ابن كثير",
      sourceBadge = "Quran.com • QUL",
      language = ReaderTextLanguage.ARABIC,
      quranComId = 14,
      spa5kSlug = "ar-tafsir-ibn-kathir"
    ),
    TafsirBook(
      id = "ar_tabari",
      name = "تفسير الطبري (جامع البيان)",
      shortName = "الطبري",
      author = "الإمام محمد بن جرير الطبري",
      sourceBadge = "Quran.com • QUL",
      language = ReaderTextLanguage.ARABIC,
      quranComId = 15,
      spa5kSlug = "ar-tafsir-al-tabari"
    ),
    TafsirBook(
      id = "ar_qurtubi",
      name = "تفسير القرطبي (الجامع لأحكام القرآن)",
      shortName = "القرطبي",
      author = "الإمام أبو عبد الله القرطبي",
      sourceBadge = "Quran.com • QUL",
      language = ReaderTextLanguage.ARABIC,
      quranComId = 90,
      spa5kSlug = "ar-tafseer-al-qurtubi"
    ),
    TafsirBook(
      id = "ar_saadi",
      name = "تفسير السعدي (تيسير الكريم الرحمن)",
      shortName = "السعدي",
      author = "الشيخ عبد الرحمن بن ناصر السعدي",
      sourceBadge = "Quran.com • QUL",
      language = ReaderTextLanguage.ARABIC,
      quranComId = 91,
      spa5kSlug = "ar-tafseer-al-saddi"
    ),
    TafsirBook(
      id = "ar_baghawi",
      name = "تفسير البغوي (معالم التنزيل)",
      shortName = "البغوي",
      author = "الإمام الحسين بن مسعود البغوي",
      sourceBadge = "Quran.com • QUL",
      language = ReaderTextLanguage.ARABIC,
      quranComId = 94,
      spa5kSlug = "ar-tafsir-al-baghawi"
    ),
    TafsirBook(
      id = "ar_muyassar",
      name = "التفسير الميسر",
      shortName = "الميسر",
      author = "مجمع الملك فهد لطباعة المصحف",
      sourceBadge = "Quran.com • AlQuran.cloud",
      language = ReaderTextLanguage.ARABIC,
      quranComId = 16,
      alQuranEdition = "ar.muyassar",
      spa5kSlug = "ar-tafsir-muyassar"
    ),
    TafsirBook(
      id = "ar_jalalayn",
      name = "تفسير الجلالين",
      shortName = "الجلالين",
      author = "الإمامان المحلي والسيوطي",
      sourceBadge = "AlQuran.cloud",
      language = ReaderTextLanguage.ARABIC,
      alQuranEdition = "ar.jalalayn",
      spa5kSlug = "ar-tafseer-al-jalalayn"
    ),
    TafsirBook(
      id = "ar_wasit",
      name = "التفسير الوسيط للقرآن الكريم",
      shortName = "الوسيط",
      author = "الشيخ محمد سيد طنطاوي (الأزهر)",
      sourceBadge = "Quran.com • QUL",
      language = ReaderTextLanguage.ARABIC,
      quranComId = 93,
      spa5kSlug = "ar-tafsir-al-wasit"
    ),
    TafsirBook(
      id = "ar_ibn_abbas",
      name = "تنوير المقباس من تفسير ابن عباس",
      shortName = "ابن عباس",
      author = "المنسوب لابن عباس (الفيروزآبادي)",
      sourceBadge = "Quran.com • spa5k",
      language = ReaderTextLanguage.ARABIC,
      spa5kSlug = "ar-tafseer-tanwir-al-miqbas"
    ),
    TafsirBook(
      id = "ar_mukhtasar",
      name = "المختصر في تفسير القرآن الكريم",
      shortName = "المختصر",
      author = "مركز تفسير للدراسات القرآنية",
      sourceBadge = "QUL / spa5k",
      language = ReaderTextLanguage.ARABIC,
      quranEncKey = "arabic_mokhtasar",
      spa5kSlug = "ar-tafsir-al-mukhtasar",
      quranComId = 16
    ),
    TafsirBook(
      id = "ar_siraj",
      name = "السراج في بيان غريب القرآن",
      shortName = "السراج",
      author = "د. محمد بن عبد العزيز الخضيري",
      sourceBadge = "QUL / spa5k",
      language = ReaderTextLanguage.ARABIC,
      quranEncKey = "arabic_seraj",
      spa5kSlug = "ar-tafsir-al-siraj",
      alQuranEdition = "ar.muyassar"
    ),

    // ================= ENGLISH TAFSIRS (6) =================
    TafsirBook(
      id = "en_ibn_kathir",
      name = "Tafsir Ibn Kathir (Abridged)",
      shortName = "Ibn Kathir",
      author = "Hafiz Imad al-Din Ibn Kathir",
      sourceBadge = "Quran.com • QUL",
      language = ReaderTextLanguage.ENGLISH,
      quranComId = 169,
      spa5kSlug = "en-tafisr-ibn-kathir"
    ),
    TafsirBook(
      id = "en_maarif",
      name = "Ma'arif al-Qur'an",
      shortName = "Ma'arif",
      author = "Mufti Muhammad Shafi Usmani",
      sourceBadge = "Quran.com • QUL",
      language = ReaderTextLanguage.ENGLISH,
      quranComId = 168,
      spa5kSlug = "en-tafsir-maarif-ul-quran"
    ),
    TafsirBook(
      id = "en_mukhtasar",
      name = "Al-Mukhtasar (Abridged Explanation)",
      shortName = "Al-Mukhtasar",
      author = "Tafsir Center for Quranic Studies",
      sourceBadge = "QUL / spa5k",
      language = ReaderTextLanguage.ENGLISH,
      quranComId = 171,
      quranEncKey = "english_mokhtasar",
      spa5kSlug = "en-al-mukhtasar"
    ),
    TafsirBook(
      id = "en_jalalayn",
      name = "Tafsir al-Jalalayn",
      shortName = "Al-Jalalayn",
      author = "Imam al-Mahalli & Imam al-Suyuti",
      sourceBadge = "AlTafsir / spa5k",
      language = ReaderTextLanguage.ENGLISH,
      spa5kSlug = "en-al-jalalayn"
    ),
    TafsirBook(
      id = "en_asbab_nuzul",
      name = "Asbab al-Nuzul",
      shortName = "Asbab Nuzul",
      author = "Imam Ali ibn Ahmad al-Wahidi",
      sourceBadge = "AlTafsir / spa5k",
      language = ReaderTextLanguage.ENGLISH,
      spa5kSlug = "en-asbab-al-nuzul-by-al-wahidi"
    ),
    TafsirBook(
      id = "en_ibn_abbas",
      name = "Tanwir al-Miqbas min Tafsir Ibn Abbas",
      shortName = "Ibn Abbas",
      author = "Al-Fayruzabadi",
      sourceBadge = "AlTafsir / spa5k",
      language = ReaderTextLanguage.ENGLISH,
      spa5kSlug = "en-tafsir-ibn-abbas"
    ),

    // ================= URDU TAFSIRS (3) =================
    TafsirBook(
      id = "ur_ibn_kathir",
      name = "تفسیر ابنِ کثیر (اردو)",
      shortName = "ابنِ کثیر",
      author = "حافظ ابنِ کثیرؒ (مترجم: مولانا محمد جوناگڑھیؒ)",
      sourceBadge = "Quran.com • QUL",
      language = ReaderTextLanguage.URDU,
      quranComId = 160,
      spa5kSlug = "ur-tafseer-ibn-e-kaseer"
    ),
    TafsirBook(
      id = "ur_saadi",
      name = "تفسیر السعدی (اردو)",
      shortName = "تفسیر السعدی",
      author = "شیخ عبدالرحمن بن ناصر السعدیؒ",
      sourceBadge = "QUL / spa5k",
      language = ReaderTextLanguage.URDU,
      spa5kSlug = "ur-tafseer-al-saddi",
      quranEncKey = "urdu_mokhtasar"
    ),
    TafsirBook(
      id = "ur_bayan_ul_quran",
      name = "تفسیر بیان القرآن",
      shortName = "بیان القرآن",
      author = "ڈاکٹر اسرار احمدؒ",
      sourceBadge = "Quran.com • spa5k",
      language = ReaderTextLanguage.URDU,
      quranComId = 159,
      spa5kSlug = "ur-tafsir-bayan-ul-quran"
    )
  )

  /**
   * COMPLETE Strictly Ahle Sunnat Translation Catalog — 25 Books Total (13 English, 8 Urdu, 4 Arabic).
   */
  val TRANSLATION_BOOKS: List<TranslationBook> = listOf(
    // ================= ENGLISH TRANSLATIONS (13) =================
    TranslationBook(
      id = "en_saheeh",
      name = "Saheeh International",
      shortName = "Saheeh Int.",
      author = "Umm Muhammad",
      sourceBadge = "Quran.com • AlQuran.cloud • Tanzil",
      language = ReaderTextLanguage.ENGLISH,
      isBundledOffline = true,
      quranComId = 20,
      alQuranEdition = "en.sahih",
      fawazEdition = "eng-ummmuhammad"
    ),
    TranslationBook(
      id = "en_clear_quran",
      name = "The Clear Quran",
      shortName = "Clear Quran",
      author = "Dr. Mustafa Khattab",
      sourceBadge = "Quran.com",
      language = ReaderTextLanguage.ENGLISH,
      quranComId = 131,
      fawazEdition = "eng-mustafakhattab"
    ),
    TranslationBook(
      id = "en_taqi_usmani",
      name = "Mufti Taqi Usmani",
      shortName = "Taqi Usmani",
      author = "Mufti Muhammad Taqi Usmani",
      sourceBadge = "Quran.com",
      language = ReaderTextLanguage.ENGLISH,
      quranComId = 84,
      fawazEdition = "eng-muhammadtaqiusm"
    ),
    TranslationBook(
      id = "en_hilali_khan",
      name = "The Noble Quran (Hilali & Khan)",
      shortName = "Hilali & Khan",
      author = "Dr. Taqi-ud-Din al-Hilali & Dr. Muhsin Khan",
      sourceBadge = "Quran.com • AlQuran.cloud • Tanzil",
      language = ReaderTextLanguage.ENGLISH,
      quranComId = 203,
      alQuranEdition = "en.hilali",
      fawazEdition = "eng-muhammadtaqiudd"
    ),
    TranslationBook(
      id = "en_mubarakpuri",
      name = "Safi-ur-Rahman al-Mubarakpuri",
      shortName = "Mubarakpuri",
      author = "Sheikh Safi-ur-Rahman al-Mubarakpuri",
      sourceBadge = "AlQuran.cloud • Tanzil",
      language = ReaderTextLanguage.ENGLISH,
      alQuranEdition = "en.mubarakpuri",
      fawazEdition = "eng-safiurrahmanalm"
    ),
    TranslationBook(
      id = "en_kanzul_iman",
      name = "Kanzul Iman (English)",
      shortName = "Kanzul Iman",
      author = "Imam Ahmed Raza Khan",
      sourceBadge = "AlQuran.cloud • Tanzil",
      language = ReaderTextLanguage.ENGLISH,
      alQuranEdition = "en.ahmedraza",
      fawazEdition = "eng-ahmedrazakhan"
    ),
    TranslationBook(
      id = "en_abdel_haleem",
      name = "M.A.S. Abdel Haleem",
      shortName = "Abdel Haleem",
      author = "Prof. M.A.S. Abdel Haleem",
      sourceBadge = "Quran.com • fawazahmed0",
      language = ReaderTextLanguage.ENGLISH,
      quranComId = 85,
      fawazEdition = "eng-abdelhaleem"
    ),
    TranslationBook(
      id = "en_rowwad",
      name = "Rowwad Translation Center",
      shortName = "Rowwad",
      author = "Rowwad / IslamHouse Team",
      sourceBadge = "QuranEnc.com",
      language = ReaderTextLanguage.ENGLISH,
      quranEncKey = "english_rwwad"
    ),
    TranslationBook(
      id = "en_yusuf_ali",
      name = "Abdullah Yusuf Ali",
      shortName = "Yusuf Ali",
      author = "Abdullah Yusuf Ali",
      sourceBadge = "Quran.com • AlQuran.cloud • Tanzil",
      language = ReaderTextLanguage.ENGLISH,
      quranComId = 22,
      alQuranEdition = "en.yusufali",
      fawazEdition = "eng-abdullahyusufal"
    ),
    TranslationBook(
      id = "en_pickthall",
      name = "M. Marmaduke Pickthall",
      shortName = "Pickthall",
      author = "Muhammad Marmaduke Pickthall",
      sourceBadge = "Quran.com • AlQuran.cloud • Tanzil",
      language = ReaderTextLanguage.ENGLISH,
      quranComId = 19,
      alQuranEdition = "en.pickthall",
      fawazEdition = "eng-mohammedmarmadu"
    ),
    TranslationBook(
      id = "en_daryabadi",
      name = "Abdul Majid Daryabadi",
      shortName = "Daryabadi",
      author = "Maulana Abdul Majid Daryabadi",
      sourceBadge = "AlQuran.cloud • Tanzil",
      language = ReaderTextLanguage.ENGLISH,
      alQuranEdition = "en.daryabadi",
      fawazEdition = "eng-abdulmajiddarya"
    ),
    TranslationBook(
      id = "en_talal_itani",
      name = "Clear English (Talal Itani)",
      shortName = "Talal Itani",
      author = "Talal Itani",
      sourceBadge = "AlQuran.cloud • Tanzil",
      language = ReaderTextLanguage.ENGLISH,
      alQuranEdition = "en.itani",
      fawazEdition = "eng-talalitani"
    ),
    TranslationBook(
      id = "en_qaribullah",
      name = "Qaribullah & Darwish",
      shortName = "Qaribullah",
      author = "Hasan al-Fatih Qaribullah & A. Darwish",
      sourceBadge = "AlQuran.cloud • Tanzil",
      language = ReaderTextLanguage.ENGLISH,
      alQuranEdition = "en.qaribullah",
      fawazEdition = "eng-hasanalfatihqar"
    ),

    // ================= URDU TRANSLATIONS (8) =================
    TranslationBook(
      id = "ur_junagarhi",
      name = "ترجمہ جوناگڑھی",
      shortName = "جوناگڑھی",
      author = "مولانا محمد جوناگڑھیؒ",
      sourceBadge = "Quran.com • AlQuran.cloud • Tanzil",
      language = ReaderTextLanguage.URDU,
      quranComId = 54,
      alQuranEdition = "ur.junagarhi",
      fawazEdition = "urd-muhammadjunagar"
    ),
    TranslationBook(
      id = "ur_jalandhri",
      name = "ترجمہ فتح محمد جالندھری",
      shortName = "جالندھری",
      author = "مولانا فتح محمد جالندھریؒ",
      sourceBadge = "Quran.com • AlQuran.cloud • Tanzil",
      language = ReaderTextLanguage.URDU,
      quranComId = 234,
      alQuranEdition = "ur.jalandhry",
      fawazEdition = "urd-fatehmuhammadja"
    ),
    TranslationBook(
      id = "ur_taqi_usmani",
      name = "آسان ترجمہ قرآن",
      shortName = "تقی عثمانی",
      author = "مفتی محمد تقی عثمانی",
      sourceBadge = "Quran.com • fawazahmed0",
      language = ReaderTextLanguage.URDU,
      quranComId = 151,
      fawazEdition = "urd-muhammadtaqiusm"
    ),
    TranslationBook(
      id = "ur_sheikh_ul_hind",
      name = "ترجمہ شیخ الہند",
      shortName = "شیخ الہند",
      author = "مولانا محمود الحسنؒ",
      sourceBadge = "Quran.com • fawazahmed0",
      language = ReaderTextLanguage.URDU,
      quranComId = 158,
      fawazEdition = "urd-mahmoodulhassan"
    ),
    TranslationBook(
      id = "ur_kanzul_iman",
      name = "کنز الایمان",
      shortName = "کنز الایمان",
      author = "امام احمد رضا خانؒ",
      sourceBadge = "AlQuran.cloud • Tanzil",
      language = ReaderTextLanguage.URDU,
      alQuranEdition = "ur.kanzuliman",
      fawazEdition = "urd-ahmedrazakhan"
    ),
    TranslationBook(
      id = "ur_ahmad_ali",
      name = "ترجمہ مولانا احمد علی لاہوریؒ",
      shortName = "احمد علی",
      author = "مولانا احمد علی لاہوریؒ",
      sourceBadge = "AlQuran.cloud • Tanzil",
      language = ReaderTextLanguage.URDU,
      alQuranEdition = "ur.ahmedali",
      fawazEdition = "urd-ahmedali"
    ),
    TranslationBook(
      id = "ur_irfan_ul_quran",
      name = "عرفان القرآن",
      shortName = "عرفان القرآن",
      author = "ڈاکٹر محمد طاہر القادری",
      sourceBadge = "AlQuran.cloud • Tanzil",
      language = ReaderTextLanguage.URDU,
      alQuranEdition = "ur.qadri",
      fawazEdition = "urd-muhammadtahiruq"
    ),
    TranslationBook(
      id = "ur_bayan_ul_quran",
      name = "ترجمہ بیان القرآن",
      shortName = "ڈاکٹر اسرار",
      author = "ڈاکٹر اسرار احمدؒ",
      sourceBadge = "Quran.com",
      language = ReaderTextLanguage.URDU,
      quranComId = 159,
      fawazEdition = "urd-israrahmad"
    ),

    // ================= ARABIC MEANINGS (4) =================
    TranslationBook(
      id = "ar_muyassar",
      name = "التفسير الميسر (معاني)",
      shortName = "الميسر",
      author = "مجمع الملك فهد لطباعة المصحف",
      sourceBadge = "Quran.com • AlQuran.cloud",
      language = ReaderTextLanguage.ARABIC,
      quranComId = 16,
      alQuranEdition = "ar.muyassar",
      spa5kSlug = "ar-tafsir-muyassar",
      isTafsirResource = true
    ),
    TranslationBook(
      id = "ar_jalalayn",
      name = "المعنى الوجيز (الجلالين)",
      shortName = "الجلالين",
      author = "الإمامان المحلي والسيوطي",
      sourceBadge = "AlQuran.cloud",
      language = ReaderTextLanguage.ARABIC,
      alQuranEdition = "ar.jalalayn",
      spa5kSlug = "ar-tafseer-al-jalalayn",
      isTafsirResource = true
    ),
    TranslationBook(
      id = "ar_mukhtasar",
      name = "المختصر في تفسير القرآن",
      shortName = "المختصر",
      author = "مركز تفسير للدراسات القرآنية",
      sourceBadge = "QUL / spa5k",
      language = ReaderTextLanguage.ARABIC,
      quranEncKey = "arabic_mokhtasar",
      spa5kSlug = "ar-tafsir-al-mukhtasar",
      quranComId = 16,
      isTafsirResource = true
    ),
    TranslationBook(
      id = "ar_siraj",
      name = "السراج في بيان غريب القرآن",
      shortName = "السراج",
      author = "د. محمد بن عبد العزيز الخضيري",
      sourceBadge = "QUL / spa5k",
      language = ReaderTextLanguage.ARABIC,
      quranEncKey = "arabic_seraj",
      spa5kSlug = "ar-tafsir-al-siraj",
      alQuranEdition = "ar.muyassar",
      isTafsirResource = true
    )
  )

  /**
   * Exact 6-Qari dropdown entries for Style 4E (`Select Qari`, width `202.dp`).
   */
  val QARI_DROPDOWN_ENTRIES: List<QariDropdownEntry> = listOf(
    QariDropdownEntry("alafasy", "Alafasy", "1. Mishary Rashid Alafasy", "Murattal • Word Sync"),
    QariDropdownEntry("husary", "Husary", "2. Mahmoud Al-Husary", "Clear Tajweed"),
    QariDropdownEntry("abdul_basit", "Abdul Basit", "3. Abdul Basit Samad", "Classic Murattal"),
    QariDropdownEntry("sudais", "Sudais", "4. Abdur-Rahman Sudais", "Masjid al-Haram"),
    QariDropdownEntry("minshawi", "Minshawi", "5. Siddiq Al-Minshawi", "Soulful Murattal"),
    QariDropdownEntry("ghamdi", "Ghamdi", "6. Saad Al-Ghamdi", "Smooth Recitation")
  )

  val DEFAULT_TAFSIR: TafsirBook = TAFSIR_BOOKS.first { it.id == "en_ibn_kathir" }
  val DEFAULT_TRANSLATION: TranslationBook = TRANSLATION_BOOKS.first { it.id == "en_saheeh" }

  fun tafsirById(id: String?): TafsirBook =
    TAFSIR_BOOKS.firstOrNull { it.id == id } ?: DEFAULT_TAFSIR

  fun translationById(id: String?): TranslationBook =
    TRANSLATION_BOOKS.firstOrNull { it.id == id } ?: DEFAULT_TRANSLATION

  fun tafsirsForLanguage(language: ReaderTextLanguage): List<TafsirBook> =
    TAFSIR_BOOKS.filter { it.language == language }

  fun translationsForLanguage(language: ReaderTextLanguage): List<TranslationBook> =
    TRANSLATION_BOOKS.filter { it.language == language }

  fun qariShortName(qari: QariInfo): String =
    QARI_DROPDOWN_ENTRIES.firstOrNull { it.qariId == qari.id }?.shortName
      ?: qari.name.substringAfterLast(' ').ifBlank { qari.name }

  fun qariInfoForDropdownEntry(entry: QariDropdownEntry): QariInfo =
    QariCatalog.byId(entry.qariId)
}

/**
 * Multi-platform public REST API router & local/memory cache for all 25 Ahle Sunnat Translations
 * and 20 Ahle Sunnat Tafsirs across:
 * 1. Quran.com API v4
 * 2. AlQuran.cloud API
 * 3. cdn.jsdelivr.net/gh/spa5k/tafsir_api
 * 4. cdn.jsdelivr.net/gh/fawazahmed0/quran-api
 * 5. QuranEnc.com API
 */
object ReaderTextRepository {
  private val translationCache = ConcurrentHashMap<String, Map<String, String>>()
  private val tafsirCache = ConcurrentHashMap<String, Map<String, String>>()

  @Volatile
  private var diskCacheDir: File? = null

  private val supRegex = Regex("<sup[^>]*>.*?</sup>", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL))
  private val htmlTagRegex = Regex("<[^>]+>")
  private val whitespaceRegex = Regex("\\s+")

  fun initDiskCache(cacheRoot: File) {
    if (diskCacheDir == null) {
      val dir = File(cacheRoot, "quran_text_api_cache")
      if (!dir.exists()) {
        dir.mkdirs()
      }
      diskCacheDir = dir
    }
  }

  suspend fun getTranslationsForSurah(
    book: TranslationBook,
    surahNumber: Int
  ): Map<String, String> = withContext(Dispatchers.IO) {
    if (book.isBundledOffline) return@withContext emptyMap()
    val cacheKey = "tr_${book.id}_$surahNumber"
    translationCache[cacheKey]?.let { return@withContext it }
    readDiskCache(cacheKey)?.let { cached ->
      translationCache[cacheKey] = cached
      return@withContext cached
    }

    val loaded = fetchTranslationWithFallbacks(book, surahNumber)
    if (loaded.isNotEmpty()) {
      translationCache[cacheKey] = loaded
      writeDiskCache(cacheKey, loaded)
    }
    loaded
  }

  suspend fun getTafsirForSurah(
    book: TafsirBook,
    surahNumber: Int
  ): Map<String, String> = withContext(Dispatchers.IO) {
    val cacheKey = "taf_${book.id}_$surahNumber"
    tafsirCache[cacheKey]?.let { return@withContext it }
    readDiskCache(cacheKey)?.let { cached ->
      tafsirCache[cacheKey] = cached
      return@withContext cached
    }

    val loaded = fetchTafsirWithFallbacks(book, surahNumber)
    if (loaded.isNotEmpty()) {
      tafsirCache[cacheKey] = loaded
      writeDiskCache(cacheKey, loaded)
    }
    loaded
  }

  private fun fetchTranslationWithFallbacks(book: TranslationBook, surahNumber: Int): Map<String, String> {
    if (book.isTafsirResource) {
      book.quranEncKey?.let { key ->
        val res = fetchQuranEncChapter(key, surahNumber)
        if (res.isNotEmpty()) return res
      }
      book.quranComId?.let { id ->
        val res = fetchQuranComTafsirChapter(id, surahNumber)
        if (res.isNotEmpty()) return res
      }
      book.alQuranEdition?.let { ed ->
        val res = fetchAlQuranCloudChapter(ed, surahNumber)
        if (res.isNotEmpty()) return res
      }
      book.spa5kSlug?.let { slug ->
        val res = fetchSpa5kTafsirChapter(slug, surahNumber)
        if (res.isNotEmpty()) return res
      }
      return emptyMap()
    }

    // Standard translation fallback order: QuranEnc (when primary) -> Quran.com -> AlQuran.cloud -> fawazahmed0
    book.quranEncKey?.let { key ->
      val res = fetchQuranEncChapter(key, surahNumber)
      if (res.isNotEmpty()) return res
    }
    book.quranComId?.let { id ->
      val res = fetchQuranComTranslationChapter(id, surahNumber)
      if (res.isNotEmpty()) return res
    }
    book.alQuranEdition?.let { ed ->
      val res = fetchAlQuranCloudChapter(ed, surahNumber)
      if (res.isNotEmpty()) return res
    }
    book.fawazEdition?.let { ed ->
      val res = fetchFawazAhmedChapter(ed, surahNumber)
      if (res.isNotEmpty()) return res
    }
    return emptyMap()
  }

  private fun fetchTafsirWithFallbacks(book: TafsirBook, surahNumber: Int): Map<String, String> {
    book.quranEncKey?.let { key ->
      val res = fetchQuranEncChapter(key, surahNumber)
      if (res.isNotEmpty()) return res
    }
    book.quranComId?.let { id ->
      val res = fetchQuranComTafsirChapter(id, surahNumber)
      if (res.isNotEmpty()) return res
    }
    book.spa5kSlug?.let { slug ->
      val res = fetchSpa5kTafsirChapter(slug, surahNumber)
      if (res.isNotEmpty()) return res
    }
    book.alQuranEdition?.let { ed ->
      val res = fetchAlQuranCloudChapter(ed, surahNumber)
      if (res.isNotEmpty()) return res
    }
    return emptyMap()
  }

  // 1. Quran.com API v4 — Translations
  private fun fetchQuranComTranslationChapter(resourceId: Int, surahNumber: Int): Map<String, String> {
    val raw = httpGet("https://api.quran.com/api/v4/quran/translations/$resourceId?chapter_number=$surahNumber")
      ?: return emptyMap()
    return try {
      val root = JSONObject(raw)
      val arr = root.optJSONArray("translations") ?: return emptyMap()
      val map = LinkedHashMap<String, String>(arr.length())
      for (i in 0 until arr.length()) {
        val item = arr.optJSONObject(i) ?: continue
        val verseKey = item.optString("verse_key").ifBlank { "$surahNumber:${i + 1}" }
        val text = cleanHtmlText(item.optString("text"))
        if (text.isNotEmpty()) {
          map[verseKey] = text
        }
      }
      map
    } catch (_: Exception) {
      emptyMap()
    }
  }

  // 2. Quran.com API v4 — Tafsirs
  private fun fetchQuranComTafsirChapter(tafsirId: Int, surahNumber: Int): Map<String, String> {
    val raw = httpGet("https://api.quran.com/api/v4/tafsirs/$tafsirId/by_chapter/$surahNumber?per_page=300")
      ?: return emptyMap()
    return try {
      val root = JSONObject(raw)
      val arr = root.optJSONArray("tafsirs") ?: return emptyMap()
      val map = LinkedHashMap<String, String>(arr.length())
      for (i in 0 until arr.length()) {
        val item = arr.optJSONObject(i) ?: continue
        val verseKey = item.optString("verse_key").ifBlank { "$surahNumber:${i + 1}" }
        val text = cleanHtmlText(item.optString("text"))
        if (text.isNotEmpty()) {
          map[verseKey] = text
        }
      }
      map
    } catch (_: Exception) {
      emptyMap()
    }
  }

  // 3. AlQuran.cloud API
  private fun fetchAlQuranCloudChapter(edition: String, surahNumber: Int): Map<String, String> {
    val raw = httpGet("https://api.alquran.cloud/v1/surah/$surahNumber/$edition")
      ?: return emptyMap()
    return try {
      val root = JSONObject(raw)
      val data = root.optJSONObject("data") ?: return emptyMap()
      val ayahs = data.optJSONArray("ayahs") ?: return emptyMap()
      val map = LinkedHashMap<String, String>(ayahs.length())
      for (i in 0 until ayahs.length()) {
        val item = ayahs.optJSONObject(i) ?: continue
        val ayahNum = item.optInt("numberInSurah", i + 1)
        val text = cleanHtmlText(item.optString("text"))
        if (text.isNotEmpty()) {
          map["$surahNumber:$ayahNum"] = text
        }
      }
      map
    } catch (_: Exception) {
      emptyMap()
    }
  }

  // 4. spa5k Tafsir API CDN (cdn.jsdelivr.net/gh/spa5k/tafsir_api)
  private fun fetchSpa5kTafsirChapter(slug: String, surahNumber: Int): Map<String, String> {
    val raw = httpGet("https://cdn.jsdelivr.net/gh/spa5k/tafsir_api@main/tafsir/$slug/$surahNumber.json")
      ?: return emptyMap()
    return try {
      val root = JSONObject(raw)
      val ayahs = root.optJSONArray("ayahs") ?: return emptyMap()
      val map = LinkedHashMap<String, String>(ayahs.length())
      for (i in 0 until ayahs.length()) {
        val item = ayahs.optJSONObject(i) ?: continue
        val ayahNum = item.optInt("ayah", i + 1)
        val text = cleanHtmlText(item.optString("text"))
        if (text.isNotEmpty()) {
          map["$surahNumber:$ayahNum"] = text
        }
      }
      map
    } catch (_: Exception) {
      emptyMap()
    }
  }

  // 5. fawazahmed0 Quran API CDN (cdn.jsdelivr.net/gh/fawazahmed0/quran-api)
  private fun fetchFawazAhmedChapter(edition: String, surahNumber: Int): Map<String, String> {
    val raw = httpGet("https://cdn.jsdelivr.net/gh/fawazahmed0/quran-api@1/editions/$edition/$surahNumber.json")
      ?: return emptyMap()
    return try {
      val root = JSONObject(raw)
      val chapter = root.optJSONArray("chapter") ?: return emptyMap()
      val map = LinkedHashMap<String, String>(chapter.length())
      for (i in 0 until chapter.length()) {
        val item = chapter.optJSONObject(i) ?: continue
        val verseNum = item.optInt("verse", i + 1)
        val text = cleanHtmlText(item.optString("text"))
        if (text.isNotEmpty()) {
          map["$surahNumber:$verseNum"] = text
        }
      }
      map
    } catch (_: Exception) {
      emptyMap()
    }
  }

  // 6. QuranEnc.com API
  private fun fetchQuranEncChapter(translationKey: String, surahNumber: Int): Map<String, String> {
    val raw = httpGet("https://quranenc.com/api/v1/translation/sura/$translationKey/$surahNumber")
      ?: return emptyMap()
    return try {
      val root = JSONObject(raw)
      val arr = root.optJSONArray("result") ?: return emptyMap()
      val map = LinkedHashMap<String, String>(arr.length())
      for (i in 0 until arr.length()) {
        val item = arr.optJSONObject(i) ?: continue
        val ayaStr = item.optString("aya").ifBlank { (i + 1).toString() }
        val text = cleanHtmlText(item.optString("translation"))
        if (text.isNotEmpty()) {
          map["$surahNumber:$ayaStr"] = text
        }
      }
      map
    } catch (_: Exception) {
      emptyMap()
    }
  }

  private fun readDiskCache(cacheKey: String): Map<String, String>? {
    val dir = diskCacheDir ?: return null
    val file = File(dir, "$cacheKey.json")
    if (!file.exists()) return null
    return try {
      val json = JSONObject(file.readText())
      val map = LinkedHashMap<String, String>(json.length())
      val keys = json.keys()
      while (keys.hasNext()) {
        val k = keys.next()
        map[k] = json.optString(k)
      }
      map.takeIf { it.isNotEmpty() }
    } catch (_: Exception) {
      null
    }
  }

  private fun writeDiskCache(cacheKey: String, data: Map<String, String>) {
    val dir = diskCacheDir ?: return
    try {
      val json = JSONObject()
      data.forEach { (k, v) -> json.put(k, v) }
      File(dir, "$cacheKey.json").writeText(json.toString())
    } catch (_: Exception) {
    }
  }

  private fun httpGet(urlString: String): String? {
    var conn: HttpURLConnection? = null
    return try {
      conn = (URL(urlString).openConnection() as HttpURLConnection).apply {
        requestMethod = "GET"
        connectTimeout = 8000
        readTimeout = 10000
        setRequestProperty("Accept", "application/json")
      }
      if (conn.responseCode in 200..299) {
        BufferedReader(InputStreamReader(conn.inputStream)).use { it.readText() }
      } else {
        null
      }
    } catch (_: Exception) {
      null
    } finally {
      conn?.disconnect()
    }
  }

  fun cleanHtmlText(raw: String): String {
    if (raw.isBlank()) return ""
    return raw
      .replace(supRegex, "")
      .replace("<br>", "\n", ignoreCase = true)
      .replace("<br/>", "\n", ignoreCase = true)
      .replace("<br />", "\n", ignoreCase = true)
      .replace("</p>", "\n", ignoreCase = true)
      .replace(htmlTagRegex, "")
      .replace("&nbsp;", " ")
      .replace("&quot;", "\"")
      .replace("&amp;", "&")
      .replace("&#39;", "'")
      .replace("&apos;", "'")
      .replace(whitespaceRegex, " ")
      .trim()
  }
}
