package com.example.ui

import com.example.data.VocabWord
import com.example.ui.theme.GlassThemeMode

enum class StudioTab(val label: String) {
  VOCABULARY("Vocabulary"),
  FLASHCARDS("Flashcards"),
  SPELLING("Spelling Lab"),
  CATEGORIES("Categories"),
}

enum class StatusFilter(val label: String) {
  ALL("All"),
  REMAINING("Pending"),
  FINISHED("Finished"),
}

enum class PosFilter(val label: String, val code: String?) {
  ALL("All Types", null),
  VERB("Verb (v.)", "v."),
  NOUN("Noun (n.)", "n."),
  ADJ("Adj (adj.)", "adj."),
  ADV("Adv (adv.)", "adv."),
}

enum class SpellingMode(val label: String) {
  LISTEN("Listen & Spell"),
  DEFINITION("Definition Sprint"),
}

enum class SpellingFeedback {
  IDLE,
  CORRECT,
  INCORRECT,
}

data class CategorySummary(
  val index: Int,
  val name: String,
  val total: Int,
  val finished: Int,
) {
  val percent: Int get() = if (total == 0) 0 else (finished * 100) / total
  val progress: Float get() = if (total == 0) 0f else finished.toFloat() / total.toFloat()
}

data class LexiconUiState(
  val isLoading: Boolean = true,
  val errorMessage: String? = null,
  val activeTab: StudioTab = StudioTab.VOCABULARY,
  val allWords: List<VocabWord> = emptyList(),
  val filteredWords: List<VocabWord> = emptyList(),
  val categories: List<CategorySummary> = emptyList(),
  // Filters
  val searchQuery: String = "",
  val selectedCategoryIndex: Int? = null,
  val posFilter: PosFilter = PosFilter.ALL,
  val statusFilter: StatusFilter = StatusFilter.ALL,
  // Preferences & Audio
  val glassThemeMode: GlassThemeMode = GlassThemeMode.AURORA,
  val accentCode: String = "US",
  val speechSpeed: Float = 1.0f,
  val speakingKey: String? = null,
  // Streaks
  val spellStreak: Int = 0,
  val bestStreak: Int = 0,
  // Flashcards
  val flashcardDeck: List<VocabWord> = emptyList(),
  val flashcardIndex: Int = 0,
  val flashcardFlipped: Boolean = false,
  val flashcardOnlyPending: Boolean = false,
  val flashcardCategoryIndex: Int? = null,
  // Spelling Lab
  val spellingMode: SpellingMode = SpellingMode.LISTEN,
  val spellingPool: List<VocabWord> = emptyList(),
  val spellingIndex: Int = 0,
  val spellingInput: String = "",
  val spellingRevealedCount: Int = 0,
  val spellingFeedback: SpellingFeedback = SpellingFeedback.IDLE,
  val spellingLastAttempt: String = "",
  val spellingOnlyPending: Boolean = false,
  val spellingCategoryIndex: Int? = null,
  // Import & Dialogs
  val showImportSheet: Boolean = false,
  val showResetDialog: Boolean = false,
  val toastMessage: String? = null,
) {
  val totalCount: Int get() = allWords.size
  val finishedCount: Int get() = allWords.count { it.finished }
  val remainingCount: Int get() = totalCount - finishedCount
  val masteryPercent: Int get() = if (totalCount == 0) 0 else (finishedCount * 100) / totalCount
  val masteryProgress: Float get() = if (totalCount == 0) 0f else finishedCount.toFloat() / totalCount.toFloat()

  val currentFlashcard: VocabWord? get() = flashcardDeck.getOrNull(flashcardIndex)
  val currentSpellingWord: VocabWord? get() = spellingPool.getOrNull(spellingIndex)
}
