package com.example.data

import kotlinx.coroutines.flow.Flow

class LocalVocabRepository(
  private val vocabDao: VocabDao,
  private val preferences: PreferencesRepository,
) {
  fun observeWords(): Flow<List<VocabWord>> = vocabDao.observeAllWords()

  fun observeSettings(): Flow<LocalStudioSettings> = preferences.settings

  suspend fun ensureSeeded() {
    if (vocabDao.countWords() == 0) {
      val seed = SeedVocabulary.initialWords().mapIndexed { idx, item ->
        item.copy(id = "seed_${(idx + 1).toString().padStart(2, '0')}")
      }
      vocabDao.insertAll(seed)
    }
  }

  suspend fun setFinished(wordId: String, finished: Boolean) {
    vocabDao.setFinished(wordId, finished, System.currentTimeMillis())
  }

  suspend fun addWord(word: VocabWord) {
    vocabDao.insertWord(word)
  }

  suspend fun addWords(words: List<VocabWord>) {
    if (words.isEmpty()) return
    vocabDao.insertAll(words)
  }

  suspend fun deleteWord(wordId: String) {
    vocabDao.deleteById(wordId)
  }

  suspend fun resetAllProgress() {
    vocabDao.resetAllFinished(System.currentTimeMillis())
    preferences.updateStreaks(spellStreak = 0)
  }

  suspend fun setAccentCode(code: String) = preferences.setAccentCode(code)

  suspend fun setSpeechSpeed(speed: Float) = preferences.setSpeechSpeed(speed)

  suspend fun setGlassThemeMode(key: String) = preferences.setGlassThemeMode(key)

  suspend fun updateStreaks(spellStreak: Int, bestStreak: Int? = null) =
    preferences.updateStreaks(spellStreak, bestStreak)
}
