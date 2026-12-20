package com.example.ui.theme

import android.content.Context
import android.graphics.Typeface as AndroidTypeface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.Typeface as ComposeTypeface
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/**
 * Official Quran Foundation Indo-Pak Nastaleeq Waqf Lazim font loader:
 * - Starts immediately with the bundled [IndoPakMushafFontFamily] (`res/font/indopak_mushaf.ttf`)
 *   so there is zero flash of unstyled Arabic while offline or during initial load.
 * - Downloads and permanently caches Quran Foundation's official compatible TTF font:
 *   `https://verses.quran.foundation/fonts/quran/hafs/nastaleeq/indopak/indopak-nastaleeq-waqf-lazim-v4.2.1.ttf`
 *   into `context.filesDir/fonts/indopak_nastaleeq_waqf_lazim.ttf` on `Dispatchers.IO`.
 * - Exposes a reactive Compose [State]<[FontFamily]> ([indoPakFontFamily]) that immediately switches
 *   to `FontFamily(Typeface.createFromFile(cachedFile))` as soon as the TTF is verified ready,
 *   triggering seamless Compose recomposition across both the Mushaf box and Word-by-Word cards.
 */
object IndoPakFontLoader {
  internal const val CACHE_DIR_NAME = "fonts"
  internal const val CACHE_FILE_NAME = "indopak_nastaleeq_waqf_lazim.ttf"

  /**
   * Minimum valid file size (150 KB) for the full-glyph Indo-Pak Waqf Lazim TTF so an HTML error
   * response or truncated download can never overwrite or satisfy the cache.
   */
  internal const val MIN_VALID_INDOPAK_TTF_BYTES = 150_000L

  const val OFFICIAL_INDOPAK_TTF_URL: String =
    "https://verses.quran.foundation/fonts/quran/hafs/nastaleeq/indopak/indopak-nastaleeq-waqf-lazim-v4.2.1.ttf"

  private val loadMutex = Mutex()

  @Volatile
  private var loadedFromDiskFile = false

  private val _indoPakFontFamily = mutableStateOf<FontFamily>(IndoPakMushafFontFamily)

  /**
   * Reactive Compose state exposing the active Indo-Pak Nastaleeq Waqf Lazim [FontFamily].
   * Updates immediately to `FontFamily(Typeface.createFromFile(cachedFile))` once ready.
   */
  val indoPakFontFamily: State<FontFamily>
    get() = _indoPakFontFamily

  /**
   * Observes the reactive Indo-Pak Nastaleeq [FontFamily] and kicks off background disk caching
   * on `Dispatchers.IO` once per app session.
   */
  @Composable
  fun rememberIndoPakFontFamily(): State<FontFamily> {
    val context = LocalContext.current
    LaunchedEffect(context.applicationContext) {
      ensureLoaded(context.applicationContext)
    }
    return indoPakFontFamily
  }

  /**
   * Resolves the permanent cache target: `context.filesDir/fonts/indopak_nastaleeq_waqf_lazim.ttf`.
   */
  fun cacheFile(context: Context): File =
    File(File(context.filesDir, CACHE_DIR_NAME), CACHE_FILE_NAME)

  /**
   * Loads `context.filesDir/fonts/indopak_nastaleeq_waqf_lazim.ttf` if already cached and valid;
   * otherwise downloads and permanently caches Quran Foundation's official TTF on `Dispatchers.IO`,
   * then switches [indoPakFontFamily] to `FontFamily(Typeface.createFromFile(cachedFile))`.
   */
  suspend fun ensureLoaded(context: Context) {
    if (loadedFromDiskFile) return
    loadMutex.withLock {
      if (loadedFromDiskFile) return
      val loadedFamily = withContext(Dispatchers.IO) {
        val targetFile = cacheFile(context)
        if (!isValidCachedIndoPakTtf(targetFile)) {
          downloadAndCacheOfficialTtf(targetFile)
        }
        if (isValidCachedIndoPakTtf(targetFile)) {
          runCatching {
            val androidTypeface = AndroidTypeface.createFromFile(targetFile)
            FontFamily(ComposeTypeface(androidTypeface))
          }.getOrNull()
        } else {
          null
        }
      }

      if (loadedFamily != null) {
        withContext(Dispatchers.Main.immediate) {
          _indoPakFontFamily.value = loadedFamily
          loadedFromDiskFile = true
        }
      }
    }
  }

  /**
   * Validates that a cached font file exists, exceeds [MIN_VALID_INDOPAK_TTF_BYTES],
   * and starts with a valid TrueType (`0x00 0x01 0x00 0x00`) or OpenType (`OTTO`) header.
   */
  fun isValidCachedIndoPakTtf(file: File): Boolean {
    if (!file.exists() || !file.isFile || file.length() < MIN_VALID_INDOPAK_TTF_BYTES) {
      return false
    }
    return runCatching {
      val header = ByteArray(4)
      file.inputStream().use { input ->
        if (input.read(header) != 4) return@use false
        UrduFontLoader.isValidFontHeader(header)
      }
    }.getOrDefault(false)
  }

  private fun downloadAndCacheOfficialTtf(targetFile: File): Boolean {
    val parent = targetFile.parentFile ?: return false
    if (!parent.exists() && !parent.mkdirs()) return false
    val tempFile = File(parent, "$CACHE_FILE_NAME.tmp")

    var connection: HttpURLConnection? = null
    return try {
      if (tempFile.exists()) tempFile.delete()
      connection = (URL(OFFICIAL_INDOPAK_TTF_URL).openConnection() as HttpURLConnection).apply {
        instanceFollowRedirects = true
        connectTimeout = 12_000
        readTimeout = 20_000
        requestMethod = "GET"
        setRequestProperty("User-Agent", "QuranWordByWord-Android/1.0")
      }
      if (connection.responseCode !in 200..299) return false

      connection.inputStream.use { input ->
        FileOutputStream(tempFile).use { output ->
          val buffer = ByteArray(16 * 1024)
          while (true) {
            val read = input.read(buffer)
            if (read <= 0) break
            output.write(buffer, 0, read)
          }
          output.flush()
        }
      }

      if (isValidCachedIndoPakTtf(tempFile)) {
        if (targetFile.exists()) targetFile.delete()
        if (tempFile.renameTo(targetFile)) {
          true
        } else {
          tempFile.copyTo(targetFile, overwrite = true)
          tempFile.delete()
          isValidCachedIndoPakTtf(targetFile)
        }
      } else {
        false
      }
    } catch (_: Throwable) {
      false
    } finally {
      connection?.disconnect()
      if (tempFile.exists()) tempFile.delete()
    }
  }
}

/**
 * Top-level reactive [State]<[FontFamily]> alias for Indo-Pak Nastaleeq Waqf Lazim rendering.
 */
val IndoPakFontFamily: State<FontFamily>
  get() = IndoPakFontLoader.indoPakFontFamily

/**
 * CompositionLocal providing the reactive official Indo-Pak Nastaleeq Waqf Lazim [FontFamily].
 */
val LocalIndoPakFontFamily = compositionLocalOf<FontFamily> { IndoPakMushafFontFamily }
