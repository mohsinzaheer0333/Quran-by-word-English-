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
 * Official Quran Foundation Uthmani Hafs v18 (`UthmanicHafs1Ver18.ttf`) font loader:
 * - Starts immediately with the bundled [KfgqpcUthmanicFontFamily] (`res/font/kfgqpc_uthmanic_hafs.ttf`)
 *   so there is zero flash of unstyled Arabic while offline or during initial load.
 * - Downloads and permanently caches Quran Foundation's official matched Uthmani Hafs TTF:
 *   `https://verses.quran.foundation/fonts/quran/hafs/uthmanic_hafs/UthmanicHafs1Ver18.ttf`
 *   strictly inside internal app storage (`context.filesDir/fonts/uthmanic_hafs_v18.ttf`) on `Dispatchers.IO`.
 * - Exposes a reactive Compose [State]<[FontFamily]> ([uthmaniFontFamily]) that immediately switches
 *   to `FontFamily(Typeface.createFromFile(cachedFile))` as soon as the TTF is verified ready,
 *   triggering seamless Compose recomposition across both the Uthmani Mushaf box and Word-by-Word cards
 *   so silent Alif Sifr Mustadeer (`U+06DF`) renders as a crisp hollow circle with zero dotted circles.
 */
object UthmaniFontLoader {
  internal const val CACHE_DIR_NAME = "fonts"
  internal const val CACHE_FILE_NAME = "uthmanic_hafs_v18.ttf"

  /**
   * Minimum valid file size (100 KB) for the full-glyph Uthmani Hafs v18 TTF so an HTML error
   * response or truncated download can never overwrite or satisfy the cache.
   */
  internal const val MIN_VALID_UTHMANI_TTF_BYTES = 100_000L

  const val OFFICIAL_UTHMANI_TTF_URL: String =
    "https://verses.quran.foundation/fonts/quran/hafs/uthmanic_hafs/UthmanicHafs1Ver18.ttf"

  private val loadMutex = Mutex()

  @Volatile
  private var loadedFromDiskFile = false

  private val _uthmaniFontFamily = mutableStateOf<FontFamily>(KfgqpcUthmanicFontFamily)

  /**
   * Reactive Compose state exposing the active official Uthmani Hafs v18 [FontFamily].
   * Updates immediately to `FontFamily(Typeface.createFromFile(cachedFile))` once ready.
   */
  val uthmaniFontFamily: State<FontFamily>
    get() = _uthmaniFontFamily

  /**
   * Observes the reactive Uthmani Hafs v18 [FontFamily] and kicks off background disk caching
   * on `Dispatchers.IO` once per app session.
   */
  @Composable
  fun rememberUthmaniFontFamily(): State<FontFamily> {
    val context = LocalContext.current
    LaunchedEffect(context.applicationContext) {
      ensureLoaded(context.applicationContext)
    }
    return uthmaniFontFamily
  }

  /**
   * Resolves the permanent internal storage cache target:
   * `context.filesDir/fonts/uthmanic_hafs_v18.ttf`.
   */
  fun cacheFile(context: Context): File =
    File(File(context.filesDir, CACHE_DIR_NAME), CACHE_FILE_NAME)

  /**
   * Loads `context.filesDir/fonts/uthmanic_hafs_v18.ttf` if already cached and valid;
   * otherwise downloads and permanently caches Quran Foundation's official `UthmanicHafs1Ver18.ttf`
   * on `Dispatchers.IO`, then switches [uthmaniFontFamily] to
   * `FontFamily(Typeface.createFromFile(cachedFile))`.
   */
  suspend fun ensureLoaded(context: Context) {
    if (loadedFromDiskFile) return
    loadMutex.withLock {
      if (loadedFromDiskFile) return
      val loadedFamily = withContext(Dispatchers.IO) {
        val targetFile = cacheFile(context)
        if (!isValidCachedUthmaniTtf(targetFile)) {
          downloadAndCacheOfficialTtf(targetFile)
        }
        if (isValidCachedUthmaniTtf(targetFile)) {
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
          _uthmaniFontFamily.value = loadedFamily
          loadedFromDiskFile = true
        }
      }
    }
  }

  /**
   * Validates that a cached font file exists, exceeds [MIN_VALID_UTHMANI_TTF_BYTES],
   * and starts with a valid TrueType (`0x00 0x01 0x00 0x00`) or OpenType (`OTTO`) header.
   */
  fun isValidCachedUthmaniTtf(file: File): Boolean {
    if (!file.exists() || !file.isFile || file.length() < MIN_VALID_UTHMANI_TTF_BYTES) {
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
      connection = (URL(OFFICIAL_UTHMANI_TTF_URL).openConnection() as HttpURLConnection).apply {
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

      if (isValidCachedUthmaniTtf(tempFile)) {
        if (targetFile.exists()) targetFile.delete()
        if (tempFile.renameTo(targetFile)) {
          true
        } else {
          tempFile.copyTo(targetFile, overwrite = true)
          tempFile.delete()
          isValidCachedUthmaniTtf(targetFile)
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
 * Top-level reactive [State]<[FontFamily]> alias for official Uthmani Hafs v18 rendering.
 */
val UthmaniFontFamily: State<FontFamily>
  get() = UthmaniFontLoader.uthmaniFontFamily

/**
 * CompositionLocal providing the reactive official Uthmani Hafs v18 [FontFamily].
 */
val LocalUthmaniFontFamily = compositionLocalOf<FontFamily> { KfgqpcUthmanicFontFamily }
