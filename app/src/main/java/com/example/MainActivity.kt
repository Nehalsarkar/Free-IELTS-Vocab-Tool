package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.remember
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.audio.SpeechController
import com.example.data.LexiconDatabase
import com.example.data.LocalVocabRepository
import com.example.data.PreferencesRepository
import com.example.ui.LexiconApp
import com.example.ui.LexiconViewModel

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge(
      statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
      navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
    )

    val appContext = applicationContext
    val database = LexiconDatabase.getInstance(appContext)
    val preferences = PreferencesRepository(appContext)
    val repository = LocalVocabRepository(database.vocabDao(), preferences)

    setContent {
      val speechController = remember { SpeechController(appContext) }
      val viewModel: LexiconViewModel = viewModel(
        factory = LexiconViewModel.factory(
          repository = repository,
          speechController = speechController,
        ),
      )
      LexiconApp(viewModel = viewModel)
    }
  }
}
