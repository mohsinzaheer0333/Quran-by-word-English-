package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.rememberNavController
import com.example.audio.QuranAudioPlayer
import com.example.data.local.AppDatabase
import com.example.data.repository.BookmarkRepository
import com.example.data.repository.MushafRepository
import com.example.data.repository.NoteRepository
import com.example.data.repository.PreferencesRepository
import com.example.data.repository.QuranRepositoryImpl
import com.example.model.ThemeMode
import com.example.ui.home.HomeViewModel
import com.example.ui.navigation.AppNavGraph
import com.example.ui.reader.ReaderViewModel
import com.example.ui.theme.NoorQuranTheme

class MainActivity : ComponentActivity() {
  private var quranAudioPlayer: QuranAudioPlayer? = null

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()

    val database = AppDatabase.getDatabase(applicationContext)
    val quranCacheDao = database.quranCacheDao()
    com.example.ui.reader.ReaderTextRepository.initCache(applicationContext.cacheDir, quranCacheDao)
    val bookmarkRepository = BookmarkRepository(database.bookmarkDao())
    val noteRepository = NoteRepository(database.noteDao())
    val preferencesRepository = PreferencesRepository(applicationContext)
    val quranRepository = QuranRepositoryImpl(applicationContext, quranCacheDao)
    val mushafRepository = MushafRepository(applicationContext)

    val homeViewModel = HomeViewModel(
      quranRepository,
      mushafRepository,
      preferencesRepository,
      bookmarkRepository,
      noteRepository
    )
    val audioPlayer = QuranAudioPlayer(
      context = applicationContext,
      initialSpeed = preferencesRepository.audioPlaybackSpeed.value
    ).also { quranAudioPlayer = it }

    val readerViewModel = ReaderViewModel(
      quranRepository = quranRepository,
      bookmarkRepository = bookmarkRepository,
      preferencesRepository = preferencesRepository,
      audioPlayer = audioPlayer
    )

    setContent {
      val appTheme by preferencesRepository.appTheme.collectAsStateWithLifecycle()
      val isDark = appTheme.isDark
      val view = LocalView.current
      if (!view.isInEditMode) {
        SideEffect {
          val controller = WindowCompat.getInsetsController(window, view)
          controller.isAppearanceLightStatusBars = !isDark
          controller.isAppearanceLightNavigationBars = !isDark
        }
      }

      NoorQuranTheme(appTheme = appTheme) {
        Surface(
          modifier = Modifier.fillMaxSize(),
          color = MaterialTheme.colorScheme.background
        ) {
          val navController = rememberNavController()
          AppNavGraph(
            navController = navController,
            homeViewModel = homeViewModel,
            readerViewModel = readerViewModel,
            bookmarkRepository = bookmarkRepository,
            preferencesRepository = preferencesRepository
          )
        }
      }
    }
  }

  override fun onDestroy() {
    quranAudioPlayer?.release()
    quranAudioPlayer = null
    super.onDestroy()
  }
}
