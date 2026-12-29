package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.lexiconPrefs by preferencesDataStore(name = "lexicon_settings")

data class LocalStudioSettings(
  val glassThemeMode: String = "aurora",
  val accentCode: String = "US",
  val speechSpeed: Float = 1.0f,
  val spellStreak: Int = 0,
  val bestStreak: Int = 0,
)

class PreferencesRepository(private val context: Context) {
  private object Keys {
    val GLASS_THEME = stringPreferencesKey("glass_theme_mode")
    val ACCENT_CODE = stringPreferencesKey("accent_code")
    val SPEECH_SPEED = doublePreferencesKey("speech_speed")
    val SPELL_STREAK = intPreferencesKey("spell_streak")
    val BEST_STREAK = intPreferencesKey("best_streak")
  }

  val settings: Flow<LocalStudioSettings> = context.lexiconPrefs.data.map { prefs ->
    LocalStudioSettings(
      glassThemeMode = prefs[Keys.GLASS_THEME] ?: "aurora",
      accentCode = prefs[Keys.ACCENT_CODE] ?: "US",
      speechSpeed = (prefs[Keys.SPEECH_SPEED] ?: 1.0).toFloat(),
      spellStreak = prefs[Keys.SPELL_STREAK] ?: 0,
      bestStreak = prefs[Keys.BEST_STREAK] ?: 0,
    )
  }

  suspend fun setGlassThemeMode(key: String) {
    context.lexiconPrefs.edit { it[Keys.GLASS_THEME] = key }
  }

  suspend fun setAccentCode(code: String) {
    context.lexiconPrefs.edit { it[Keys.ACCENT_CODE] = if (code == "UK") "UK" else "US" }
  }

  suspend fun setSpeechSpeed(speed: Float) {
    context.lexiconPrefs.edit { it[Keys.SPEECH_SPEED] = speed.toDouble() }
  }

  suspend fun updateStreaks(spellStreak: Int, bestStreak: Int? = null) {
    context.lexiconPrefs.edit {
      it[Keys.SPELL_STREAK] = spellStreak
      if (bestStreak != null) it[Keys.BEST_STREAK] = bestStreak
    }
  }
}
