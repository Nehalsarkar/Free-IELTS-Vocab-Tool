package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.audio.SpeechController
import com.example.data.FirestoreVocabRepository
import com.example.ui.LexiconApp
import com.example.ui.LexiconViewModel
import com.example.ui.screens.AuthScreen
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge(
      statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
      navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
    )

    val appContext = applicationContext
    val databaseId = appContext.getString(R.string.firestore_database_id)
    val firestore = FirebaseFirestore.getInstance(databaseId)
    val repository = FirestoreVocabRepository(firestore)

    setContent {
      var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

      DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
          currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
      }

      val user = currentUser
      if (user == null) {
        AuthScreen(onAuthSuccess = { currentUser = Firebase.auth.currentUser })
      } else {
        val uid = user.uid
        key(uid) {
          val speechController = remember(uid) { SpeechController(appContext) }
          val viewModel: LexiconViewModel = viewModel(
            key = uid,
            factory = LexiconViewModel.factory(
              repository = repository,
              speechController = speechController,
            ),
          )
          LexiconApp(
            viewModel = viewModel,
            userEmail = user.email,
            onSignedOut = { currentUser = null },
          )
        }
      }
    }
  }
}
