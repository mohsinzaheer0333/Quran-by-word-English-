package com.example.ui.theme

import android.content.Context
import android.graphics.Typeface
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Generous Urdu Nastaleeq line-height multiplier (`1.9x`) so upper/lower dots (nuqtay)
 * and stacked ligatures never clip vertically in headers, menus, cards, or toasts.
 */
const val URDU_LINE_HEIGHT_MULTIPLIER: Float = 1.9f

/**
 * Preserves full Android Nastaleeq ascent/descent bounds so dots/nuqtay never clip.
 */
val UrduPlatformTextStyle: PlatformTextStyle = PlatformTextStyle(includeFontPadding = true)

/**
 * CompositionLocal providing the universal Urdu FontFamily across the entire app:
 * resolves to cached `Jameel Noori Nastaleeq` TTF once loaded, with bundled
 * `Noto Nastaliq Urdu` (`R.font.noto_nastaliq_urdu`) as the instant offline fallback.
 */
val LocalUrduFontFamily = staticCompositionLocalOf<FontFamily> { NotoNastaliqUrduFontFamily }

/**
 * Loads and caches the `Jameel Noori Nastaleeq` TTF locally in app storage (`filesDir/fonts/`)
 * with atomic download validation and seamless fallback to bundled `Noto Nastaliq Urdu`.
 */
object UrduFontManager {
  private const val CACHE_DIR_NAME = "fonts"
  private const val CACHE_FILE_NAME = "jameel_noori_nastaleeq.ttf"
  private const val MIN_VALID_TTF_BYTES = 50_000L

  val JAMEEL_NOORI_TTF_MIRRORS: List<String> = listOf(
    "https://cdn.jsdelivr.net/npm/jameel-noori@1.1.2/Jameel%20Noori%20Nastaleeq.ttf",
    "https://cdn.jsdelivr.net/gh/mrafsarnoori/Urdu-Nastaleeq-Font@main/Jameel-Noori-Nastaleeq-Regular.ttf",
    "https://raw.githubusercontent.com/mrafsarnoori/Urdu-Nastaleeq-Font/main/Jameel-Noori-Nastaleeq-Regular.ttf",
    "https://raw.githubusercontent.com/abid-mujtaba/ttf-jameel-noori-nastaleeq/master/Jameel%20Noori%20Nastaleeq.ttf"
  )

  private val _urduFontFamily = MutableStateFlow<FontFamily>(NotoNastaliqUrduFontFamily)
  val urduFontFamily: StateFlow<FontFamily> = _urduFontFamily.asStateFlow()

  private val _isJameelNooriLoaded = MutableStateFlow(false)
  val isJameelNooriLoaded: StateFlow<Boolean> = _isJameelNooriLoaded.asStateFlow()

  private val loadInProgress = AtomicBoolean(false)

  /**
   * Ensures `Jameel Noori Nastaleeq` TTF is loaded from local disk cache or fetched & cached
   * from verified mirrors on `Dispatchers.IO`. Safe to call repeatedly across recompositions.
   */
  suspend fun ensureLoaded(context: Context) {
    if (_isJameelNooriLoaded.value) return
    if (!loadInProgress.compareAndSet(false, true)) return

    try {
      val appContext = context.applicationContext
      val fontFile = withContext(Dispatchers.IO) {
        val dir = File(appContext.filesDir, CACHE_DIR_NAME)
        if (!dir.exists()) {
          dir.mkdirs()
        }
        val target = File(dir, CACHE_FILE_NAME)
        if (isValidCachedTtf(target)) {
          target
        } else {
          if (target.exists()) {
            target.delete()
          }
          downloadAndValidateTtf(target)
        }
      }

      if (fontFile != null) {
        val family = FontFamily(
          Font(file = fontFile, weight = FontWeight.Normal),
          Font(file = fontFile, weight = FontWeight.Medium),
          Font(file = fontFile, weight = FontWeight.SemiBold),
          Font(file = fontFile, weight = FontWeight.Bold)
        )
        _urduFontFamily.value = family
        _isJameelNooriLoaded.value = true
      }
    } catch (_: Exception) {
      // Keep bundled NotoNastaliqUrduFontFamily seamlessly on any error
    } finally {
      loadInProgress.set(false)
    }
  }

  private fun downloadAndValidateTtf(targetFile: File): File? {
    val tmpFile = File(targetFile.parentFile, "$CACHE_FILE_NAME.tmp")
    for (mirrorUrl in JAMEEL_NOORI_TTF_MIRRORS) {
      try {
        if (tmpFile.exists()) tmpFile.delete()
        val conn = (URL(mirrorUrl).openConnection() as HttpURLConnection).apply {
          requestMethod = "GET"
          connectTimeout = 12_000
          readTimeout = 25_000
          instanceFollowRedirects = true
          setRequestProperty("User-Agent", "QuranWordByWord-Android/1.0")
        }
        try {
          if (conn.responseCode !in 200..299) continue
          conn.inputStream.use { input ->
            FileOutputStream(tmpFile).use { output ->
              val buffer = ByteArray(16 * 1024)
              while (true) {
                val read = input.read(buffer)
                if (read <= 0) break
                output.write(buffer, 0, read)
              }
              output.flush()
            }
          }
        } finally {
          conn.disconnect()
        }

        if (isValidCachedTtf(tmpFile)) {
          if (targetFile.exists()) targetFile.delete()
          if (tmpFile.renameTo(targetFile)) {
            return targetFile
          }
          // Fallback copy if rename fails across storage boundaries
          tmpFile.copyTo(targetFile, overwrite = true)
          tmpFile.delete()
          if (isValidCachedTtf(targetFile)) return targetFile
        } else {
          tmpFile.delete()
        }
      } catch (_: Exception) {
        try {
          if (tmpFile.exists()) tmpFile.delete()
        } catch (_: Exception) {
        }
      }
    }
    return null
  }

  private fun isValidCachedTtf(file: File): Boolean {
    if (!file.exists() || !file.isFile || file.length() < MIN_VALID_TTF_BYTES) {
      return false
    }
    val header = ByteArray(4)
    val bytesRead = try {
      FileInputStream(file).use { it.read(header) }
    } catch (_: Exception) {
      -1
    }
    if (bytesRead < 4 || !isValidFontHeader(header)) {
      return false
    }
    return try {
      Typeface.createFromFile(file) != null
    } catch (_: Exception) {
      false
    }
  }

  /**
   * Checks TrueType (`00 01 00 00` or `true`) and OpenType (`OTTO`) binary sfnt magic headers.
   */
  fun isValidFontHeader(headerBytes: ByteArray): Boolean {
    if (headerBytes.size < 4) return false
    val isTrueType = headerBytes[0] == 0x00.toByte() &&
      headerBytes[1] == 0x01.toByte() &&
      headerBytes[2] == 0x00.toByte() &&
      headerBytes[3] == 0x00.toByte()
    val isOpenType = headerBytes[0] == 'O'.code.toByte() &&
      headerBytes[1] == 'T'.code.toByte() &&
      headerBytes[2] == 'T'.code.toByte() &&
      headerBytes[3] == 'O'.code.toByte()
    val isAppleTrue = headerBytes[0] == 't'.code.toByte() &&
      headerBytes[1] == 'r'.code.toByte() &&
      headerBytes[2] == 'u'.code.toByte() &&
      headerBytes[3] == 'e'.code.toByte()
    return isTrueType || isOpenType || isAppleTrue
  }

  /**
   * Computes generous `1.9x` line-height in sp for Urdu Nastaleeq text.
   */
  fun urduLineHeightSp(fontSizeSp: Float): Float = fontSizeSp * URDU_LINE_HEIGHT_MULTIPLIER

  /**
   * Detects Urdu-specific characters (`ٹ ڈ ڑ ں ے ہ ھ پ چ ژ گ ک ی` and Urdu punctuation)
   * so mixed toasts/labels automatically adopt Jameel Noori Nastaleeq and RTL layout.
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
