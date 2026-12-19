package com.example.ui.theme

import android.content.Context
import android.graphics.Typeface as AndroidTypeface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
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
 * Reliable, commercial-safe **Noto Nastaliq Urdu** (SIL OFL 1.1) loader:
 * - Starts immediately with the verified full-glyph bundled `NotoNastaliqUrduFontFamily`
 *   (`res/font/noto_nastaliq_urdu.ttf`, 1.17 MB static Regular TTF covering all Urdu glyphs & Nastaliq ligatures).
 * - Downloads and permanently caches the official `NotoNastaliqUrdu-Regular.ttf` into
 *   `context.filesDir/fonts/noto_nastaliq_urdu.ttf` on `Dispatchers.IO`.
 * - Exposes a reactive Compose [State]<[FontFamily]> ([urduFontFamily]) that immediately switches to
 *   `FontFamily(Typeface.createFromFile(cachedFile))` as soon as the cached TTF is verified ready,
 *   triggering seamless Compose recomposition across the entire app.
 */
object UrduFontLoader {
  internal const val CACHE_DIR_NAME = "fonts"
  internal const val CACHE_FILE_NAME = "noto_nastaliq_urdu.ttf"

  /**
   * Minimum valid file size (150 KB) for full-glyph Noto Nastaliq Urdu so a Latin-only subset
   * (~25 KB) or HTML error page can never overwrite or satisfy the cache.
   */
  internal const val MIN_VALID_URDU_TTF_BYTES = 150_000L

  val OFFICIAL_TTF_URLS: List<String> = listOf(
    "https://github.com/notofonts/noto-fonts/raw/main/hinted/ttf/NotoNastaliqUrdu/NotoNastaliqUrdu-Regular.ttf",
    "https://github.com/google/fonts/raw/main/ofl/notonastaliqurdu/NotoNastaliqUrdu%5Bwght%5D.ttf"
  )

  private val loadMutex = Mutex()

  @Volatile
  private var loadedFromDiskFile = false

  private val _urduFontFamily = mutableStateOf<FontFamily>(NotoNastaliqUrduFontFamily)

  /**
   * Reactive Compose state exposing the active Noto Nastaliq Urdu [FontFamily].
   * Updates immediately to `FontFamily(Typeface.createFromFile(cachedFile))` once ready.
   */
  val urduFontFamily: State<FontFamily>
    get() = _urduFontFamily

  /**
   * Observes the reactive Noto Nastaliq Urdu [FontFamily] and kicks off background disk caching
   * on `Dispatchers.IO` once per app session.
   */
  @Composable
  fun rememberUrduFontFamily(): State<FontFamily> {
    val context = LocalContext.current
    LaunchedEffect(context.applicationContext) {
      ensureLoaded(context.applicationContext)
    }
    return urduFontFamily
  }

  /**
   * Resolves the permanent cache target: `context.filesDir/fonts/noto_nastaliq_urdu.ttf`.
   */
  fun cacheFile(context: Context): File =
    File(File(context.filesDir, CACHE_DIR_NAME), CACHE_FILE_NAME)

  /**
   * Loads `context.filesDir/fonts/noto_nastaliq_urdu.ttf` if already cached and valid; otherwise
   * downloads and permanently caches the official Noto Nastaliq Urdu TTF on `Dispatchers.IO`,
   * then switches [urduFontFamily] to `FontFamily(Typeface.createFromFile(cachedFile))`.
   */
  suspend fun ensureLoaded(context: Context) {
    if (loadedFromDiskFile) return
    loadMutex.withLock {
      if (loadedFromDiskFile) return
      val loadedFamily = withContext(Dispatchers.IO) {
        val targetFile = cacheFile(context)
        if (!isValidCachedUrduTtf(targetFile)) {
          downloadAndCacheOfficialTtf(targetFile)
        }
        if (isValidCachedUrduTtf(targetFile)) {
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
          _urduFontFamily.value = loadedFamily
          UrduFontManager.updateFontFamily(loadedFamily)
          loadedFromDiskFile = true
        }
      }
    }
  }

  /**
   * Validates that a TTF header begins with TrueType (`0x00 0x01 0x00 0x00`) or OpenType (`OTTO`)
   * magic bytes and is never an HTML/JSON error payload.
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
    return isTrueType || isOpenType
  }

  /**
   * Validates that a cached font file exists, exceeds [MIN_VALID_URDU_TTF_BYTES],
   * and starts with a valid TrueType/OpenType header.
   */
  fun isValidCachedUrduTtf(file: File): Boolean {
    if (!file.exists() || !file.isFile || file.length() < MIN_VALID_URDU_TTF_BYTES) {
      return false
    }
    return runCatching {
      val header = ByteArray(4)
      file.inputStream().use { input ->
        if (input.read(header) != 4) return@use false
        isValidFontHeader(header)
      }
    }.getOrDefault(false)
  }

  private fun downloadAndCacheOfficialTtf(targetFile: File): Boolean {
    val parent = targetFile.parentFile ?: return false
    if (!parent.exists() && !parent.mkdirs()) return false
    val tempFile = File(parent, "$CACHE_FILE_NAME.tmp")

    for (urlString in OFFICIAL_TTF_URLS) {
      var connection: HttpURLConnection? = null
      try {
        if (tempFile.exists()) tempFile.delete()
        connection = (URL(urlString).openConnection() as HttpURLConnection).apply {
          instanceFollowRedirects = true
          connectTimeout = 12_000
          readTimeout = 20_000
          requestMethod = "GET"
          setRequestProperty("User-Agent", "QuranWordByWord-Android/1.0")
        }
        val status = connection.responseCode
        if (status !in 200..299) continue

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

        if (isValidCachedUrduTtf(tempFile)) {
          if (targetFile.exists()) targetFile.delete()
          if (tempFile.renameTo(targetFile)) {
            return true
          }
          tempFile.copyTo(targetFile, overwrite = true)
          tempFile.delete()
          return isValidCachedUrduTtf(targetFile)
        }
      } catch (_: Throwable) {
        // Fall through to next official URL or bundled full-glyph Noto Nastaliq Urdu TTF
      } finally {
        connection?.disconnect()
        if (tempFile.exists()) tempFile.delete()
      }
    }
    return false
  }
}

/**
 * Top-level reactive [State]<[FontFamily]> alias for universal Noto Nastaliq Urdu rendering.
 */
val UrduFontFamily: State<FontFamily>
  get() = UrduFontLoader.urduFontFamily
