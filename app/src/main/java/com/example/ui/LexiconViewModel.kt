package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.audio.SpeechController
import com.example.data.FirestoreVocabRepository
import com.example.data.ImportParser
import com.example.data.VocabWord
import com.example.ui.theme.GlassThemeMode
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class LexiconViewModel(
  private val repository: FirestoreVocabRepository,
  private val speechController: SpeechController,
) : ViewModel() {

  private val _uiState = MutableStateFlow(LexiconUiState())
  val uiState: StateFlow<LexiconUiState> = _uiState.asStateFlow()

  private val speedSteps = listOf(0.75f, 1.0f, 1.25f)

  init {
    viewModelScope.launch {
      repository.ensureSeeded()
        .onFailure { error ->
          _uiState.update { it.copy(errorMessage = error.localizedMessage ?: "Failed to initialize cloud studio") }
        }
    }

    viewModelScope.launch {
      combine(
        repository.observeWords(),
        repository.observeSettings(),
        speechController.speakingKey,
      ) { words, settings, speaking ->
        Triple(words, settings, speaking)
      }
        .catch { error ->
          val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
          if (firestoreError == null && error is CancellationException) throw error
          val rootError = firestoreError ?: error
          _uiState.update {
            it.copy(
              isLoading = false,
              errorMessage = rootError.localizedMessage ?: "Cloud sync unavailable",
            )
          }
        }
        .collect { (words, settings, speaking) ->
          _uiState.update { current ->
            val categories = buildCategorySummaries(words)
            val filtered = applyFilters(
              words = words,
              query = current.searchQuery,
              categoryIndex = current.selectedCategoryIndex,
              posFilter = current.posFilter,
              statusFilter = current.statusFilter,
            )
            val updatedDeck = syncDeck(
              existingDeck = current.flashcardDeck,
              allWords = words,
              categoryIndex = current.flashcardCategoryIndex,
              onlyPending = current.flashcardOnlyPending,
            )
            val updatedPool = syncDeck(
              existingDeck = current.spellingPool,
              allWords = words,
              categoryIndex = current.spellingCategoryIndex,
              onlyPending = current.spellingOnlyPending,
            )

            current.copy(
              isLoading = false,
              errorMessage = null,
              allWords = words,
              filteredWords = filtered,
              categories = categories,
              glassThemeMode = GlassThemeMode.fromKey(settings?.glassThemeMode),
              accentCode = settings?.accentCode ?: current.accentCode,
              speechSpeed = (settings?.speechSpeed?.toFloat()) ?: current.speechSpeed,
              spellStreak = (settings?.spellStreak?.toInt()) ?: current.spellStreak,
              bestStreak = (settings?.bestStreak?.toInt()) ?: current.bestStreak,
              speakingKey = speaking,
              flashcardDeck = updatedDeck,
              flashcardIndex = if (updatedDeck.isEmpty()) 0 else current.flashcardIndex.coerceIn(0, updatedDeck.lastIndex),
              spellingPool = updatedPool,
              spellingIndex = if (updatedPool.isEmpty()) 0 else current.spellingIndex.coerceIn(0, updatedPool.lastIndex),
            )
          }
        }
    }
  }

  private fun buildCategorySummaries(words: List<VocabWord>): List<CategorySummary> =
    words
      .groupBy { it.categoryIndex.toInt() }
      .entries
      .sortedBy { it.key }
      .map { (idx, group) ->
        CategorySummary(
          index = idx,
          name = group.first().categoryName,
          total = group.size,
          finished = group.count { it.finished },
        )
      }

  private fun applyFilters(
    words: List<VocabWord>,
    query: String,
    categoryIndex: Int?,
    posFilter: PosFilter,
    statusFilter: StatusFilter,
  ): List<VocabWord> {
    val q = query.trim().lowercase()
    return words.filter { item ->
      val matchesCat = categoryIndex == null || item.categoryIndex.toInt() == categoryIndex
      val matchesPos = posFilter.code == null || item.pos.equals(posFilter.code, ignoreCase = true)
      val matchesStatus = when (statusFilter) {
        StatusFilter.ALL -> true
        StatusFilter.REMAINING -> !item.finished
        StatusFilter.FINISHED -> item.finished
      }
      val matchesQuery = q.isEmpty() ||
        item.word.lowercase().contains(q) ||
        item.definition.lowercase().contains(q) ||
        item.example.lowercase().contains(q) ||
        item.collocations.lowercase().contains(q) ||
        item.categoryName.lowercase().contains(q)
      matchesCat && matchesPos && matchesStatus && matchesQuery
    }
  }

  private fun syncDeck(
    existingDeck: List<VocabWord>,
    allWords: List<VocabWord>,
    categoryIndex: Int?,
    onlyPending: Boolean,
  ): List<VocabWord> {
    val byId = allWords.associateBy { it.id }
    val eligible = allWords.filter { word ->
      val catOk = categoryIndex == null || word.categoryIndex.toInt() == categoryIndex
      val pendingOk = !onlyPending || !word.finished
      catOk && pendingOk
    }
    if (existingDeck.isEmpty()) return eligible
    val eligibleIds = eligible.map { it.id }.toSet()
    val refreshed = existingDeck.mapNotNull { prev ->
      val latest = byId[prev.id] ?: return@mapNotNull null
      if (latest.id in eligibleIds) latest else null
    }
    val existingIds = refreshed.map { it.id }.toSet()
    val newlyAdded = eligible.filter { it.id !in existingIds }
    return refreshed + newlyAdded
  }

  fun selectTab(tab: StudioTab) {
    _uiState.update { it.copy(activeTab = tab) }
  }

  fun updateSearch(query: String) {
    _uiState.update { current ->
      current.copy(
        searchQuery = query,
        filteredWords = applyFilters(current.allWords, query, current.selectedCategoryIndex, current.posFilter, current.statusFilter),
      )
    }
  }

  fun selectCategoryFilter(categoryIndex: Int?) {
    _uiState.update { current ->
      current.copy(
        selectedCategoryIndex = categoryIndex,
        filteredWords = applyFilters(current.allWords, current.searchQuery, categoryIndex, current.posFilter, current.statusFilter),
      )
    }
  }

  fun selectPosFilter(posFilter: PosFilter) {
    _uiState.update { current ->
      current.copy(
        posFilter = posFilter,
        filteredWords = applyFilters(current.allWords, current.searchQuery, current.selectedCategoryIndex, posFilter, current.statusFilter),
      )
    }
  }

  fun selectStatusFilter(statusFilter: StatusFilter) {
    _uiState.update { current ->
      current.copy(
        statusFilter = statusFilter,
        filteredWords = applyFilters(current.allWords, current.searchQuery, current.selectedCategoryIndex, current.posFilter, statusFilter),
      )
    }
  }

  fun clearFilters() {
    _uiState.update { current ->
      current.copy(
        searchQuery = "",
        selectedCategoryIndex = null,
        posFilter = PosFilter.ALL,
        statusFilter = StatusFilter.ALL,
        filteredWords = current.allWords,
      )
    }
  }

  fun toggleFinished(word: VocabWord) {
    val next = !word.finished
    viewModelScope.launch {
      repository.setFinished(word.id, next)
        .onSuccess {
          showToast(if (next) "Marked \"${word.word}\" finished" else "Returned \"${word.word}\" to pending")
        }
        .onFailure {
          showToast("Couldn't sync update — please retry")
        }
    }
  }

  fun deleteWord(word: VocabWord) {
    viewModelScope.launch {
      repository.deleteWord(word.id)
        .onSuccess { showToast("Removed \"${word.word}\"") }
        .onFailure { showToast("Couldn't remove word — please retry") }
    }
  }

  fun setAccent(code: String) {
    val safeCode = if (code == "UK") "UK" else "US"
    viewModelScope.launch {
      repository.updateSettingsFields(mapOf("accentCode" to safeCode))
    }
  }

  fun cycleSpeed() {
    val current = _uiState.value.speechSpeed
    val nextIdx = (speedSteps.indexOfFirst { it == current }.takeIf { it >= 0 } ?: 1) + 1
    val nextSpeed = speedSteps[nextIdx % speedSteps.size].toDouble()
    viewModelScope.launch {
      repository.updateSettingsFields(mapOf("speechSpeed" to nextSpeed))
    }
  }

  fun setGlassTheme(mode: GlassThemeMode) {
    viewModelScope.launch {
      repository.updateSettingsFields(mapOf("glassThemeMode" to mode.key))
    }
  }

  fun speakText(text: String, key: String, slowOverride: Boolean = false) {
    val state = _uiState.value
    val speed = if (slowOverride) 0.68f else state.speechSpeed
    speechController.speak(
      text = text,
      utteranceKey = key,
      accentCode = state.accentCode,
      speed = speed,
    )
  }

  // Flashcard Controls
  fun flipFlashcard() {
    _uiState.update { it.copy(flashcardFlipped = !it.flashcardFlipped) }
  }

  fun nextFlashcard() {
    _uiState.update { current ->
      if (current.flashcardDeck.isEmpty()) current
      else current.copy(
        flashcardIndex = (current.flashcardIndex + 1) % current.flashcardDeck.size,
        flashcardFlipped = false,
      )
    }
  }

  fun prevFlashcard() {
    _uiState.update { current ->
      if (current.flashcardDeck.isEmpty()) current
      else current.copy(
        flashcardIndex = if (current.flashcardIndex == 0) current.flashcardDeck.lastIndex else current.flashcardIndex - 1,
        flashcardFlipped = false,
      )
    }
  }

  fun shuffleFlashcards() {
    _uiState.update { current ->
      if (current.flashcardDeck.size <= 1) current
      else current.copy(
        flashcardDeck = current.flashcardDeck.shuffled(),
        flashcardIndex = 0,
        flashcardFlipped = false,
      )
    }
    showToast("Flashcard deck shuffled")
  }

  fun setFlashcardCategory(categoryIndex: Int?) {
    _uiState.update { current ->
      val deck = current.allWords.filter { word ->
        (categoryIndex == null || word.categoryIndex.toInt() == categoryIndex) &&
          (!current.flashcardOnlyPending || !word.finished)
      }
      current.copy(
        flashcardCategoryIndex = categoryIndex,
        flashcardDeck = deck,
        flashcardIndex = 0,
        flashcardFlipped = false,
      )
    }
  }

  fun toggleFlashcardOnlyPending() {
    _uiState.update { current ->
      val nextOnly = !current.flashcardOnlyPending
      val deck = current.allWords.filter { word ->
        (current.flashcardCategoryIndex == null || word.categoryIndex.toInt() == current.flashcardCategoryIndex) &&
          (!nextOnly || !word.finished)
      }
      current.copy(
        flashcardOnlyPending = nextOnly,
        flashcardDeck = deck,
        flashcardIndex = 0,
        flashcardFlipped = false,
      )
    }
  }

  // Spelling Lab Controls
  fun setSpellingMode(mode: SpellingMode) {
    _uiState.update {
      it.copy(
        spellingMode = mode,
        spellingFeedback = SpellingFeedback.IDLE,
        spellingInput = "",
        spellingRevealedCount = 0,
      )
    }
  }

  fun setSpellingCategory(categoryIndex: Int?) {
    _uiState.update { current ->
      val pool = current.allWords.filter { word ->
        (categoryIndex == null || word.categoryIndex.toInt() == categoryIndex) &&
          (!current.spellingOnlyPending || !word.finished)
      }
      current.copy(
        spellingCategoryIndex = categoryIndex,
        spellingPool = pool,
        spellingIndex = 0,
        spellingInput = "",
        spellingFeedback = SpellingFeedback.IDLE,
        spellingRevealedCount = 0,
      )
    }
  }

  fun toggleSpellingOnlyPending() {
    _uiState.update { current ->
      val nextOnly = !current.spellingOnlyPending
      val pool = current.allWords.filter { word ->
        (current.spellingCategoryIndex == null || word.categoryIndex.toInt() == current.spellingCategoryIndex) &&
          (!nextOnly || !word.finished)
      }
      current.copy(
        spellingOnlyPending = nextOnly,
        spellingPool = pool,
        spellingIndex = 0,
        spellingInput = "",
        spellingFeedback = SpellingFeedback.IDLE,
        spellingRevealedCount = 0,
      )
    }
  }

  fun updateSpellingInput(input: String) {
    _uiState.update {
      it.copy(
        spellingInput = input,
        spellingFeedback = if (it.spellingFeedback == SpellingFeedback.INCORRECT) SpellingFeedback.IDLE else it.spellingFeedback,
      )
    }
  }

  fun revealHintLetter() {
    _uiState.update { current ->
      val target = current.currentSpellingWord?.word ?: return@update current
      val nextCount = (current.spellingRevealedCount + 1).coerceAtMost(target.length)
      current.copy(spellingRevealedCount = nextCount)
    }
  }

  fun checkSpelling() {
    val current = _uiState.value
    val targetWord = current.currentSpellingWord ?: return
    val attempt = current.spellingInput.trim()
    if (attempt.isEmpty()) return

    val isCorrect = attempt.equals(targetWord.word, ignoreCase = true)
    viewModelScope.launch {
      if (isCorrect) {
        val newStreak = (current.spellStreak + 1).toLong()
        val newBest = maxOf(current.bestStreak.toLong(), newStreak)
        _uiState.update {
          it.copy(
            spellingFeedback = SpellingFeedback.CORRECT,
            spellingLastAttempt = attempt,
            spellStreak = newStreak.toInt(),
            bestStreak = newBest.toInt(),
          )
        }
        repository.updateSettingsFields(
          mapOf("spellStreak" to newStreak, "bestStreak" to newBest)
        )
      } else {
        _uiState.update {
          it.copy(
            spellingFeedback = SpellingFeedback.INCORRECT,
            spellingLastAttempt = attempt,
            spellStreak = 0,
          )
        }
        repository.updateSettingsFields(mapOf("spellStreak" to 0L))
      }
    }
  }

  fun nextSpellingWord() {
    _uiState.update { current ->
      if (current.spellingPool.isEmpty()) current
      else current.copy(
        spellingIndex = (current.spellingIndex + 1) % current.spellingPool.size,
        spellingInput = "",
        spellingFeedback = SpellingFeedback.IDLE,
        spellingRevealedCount = 0,
        spellingLastAttempt = "",
      )
    }
  }

  fun shuffleSpellingPool() {
    _uiState.update { current ->
      if (current.spellingPool.size <= 1) current
      else current.copy(
        spellingPool = current.spellingPool.shuffled(),
        spellingIndex = 0,
        spellingInput = "",
        spellingFeedback = SpellingFeedback.IDLE,
        spellingRevealedCount = 0,
      )
    }
    showToast("Spelling queue shuffled")
  }

  fun openCategoryInTab(categoryIndex: Int, tab: StudioTab) {
    when (tab) {
      StudioTab.VOCABULARY -> {
        selectCategoryFilter(categoryIndex)
        selectTab(StudioTab.VOCABULARY)
      }
      StudioTab.FLASHCARDS -> {
        setFlashcardCategory(categoryIndex)
        selectTab(StudioTab.FLASHCARDS)
      }
      StudioTab.SPELLING -> {
        setSpellingCategory(categoryIndex)
        selectTab(StudioTab.SPELLING)
      }
      StudioTab.CATEGORIES -> selectTab(StudioTab.CATEGORIES)
    }
  }

  fun openImportSheet() {
    _uiState.update { it.copy(showImportSheet = true) }
  }

  fun closeImportSheet() {
    _uiState.update { it.copy(showImportSheet = false) }
  }

  fun importBulkWords(rawText: String, defaultCategoryName: String) {
    val nextCatIndex = (_uiState.value.categories.maxOfOrNull { it.index } ?: 0) + 1
    val parsed = ImportParser.parse(rawText, defaultCategoryName, nextCatIndex)
    if (parsed.isEmpty()) {
      showToast("No valid words detected in pasted text")
      return
    }
    viewModelScope.launch {
      repository.addWords(parsed)
        .onSuccess {
          _uiState.update { it.copy(showImportSheet = false) }
          showToast("Synced ${parsed.size} imported term${if (parsed.size == 1) "" else "s"} to cloud")
        }
        .onFailure {
          showToast("Import sync failed — please retry")
        }
    }
  }

  fun addSingleWord(
    word: String,
    pos: String,
    ipa: String,
    definition: String,
    example: String,
    collocations: String,
    categoryName: String,
  ) {
    val cleanWord = word.trim()
    val cleanDef = definition.trim()
    if (cleanWord.isEmpty() || cleanDef.isEmpty()) return

    val existingCat = _uiState.value.categories.firstOrNull {
      it.name.equals(categoryName.trim(), ignoreCase = true)
    }
    val catIndex = (existingCat?.index ?: ((_uiState.value.categories.maxOfOrNull { it.index } ?: 0) + 1)).toLong()
    val finalCatName = existingCat?.name ?: categoryName.trim().ifBlank { "Custom Pack" }

    val item = VocabWord(
      word = cleanWord,
      pos = ImportParser.normalizePos(pos),
      ipa = ipa.trim(),
      definition = cleanDef,
      example = example.trim().ifBlank { "Using \"$cleanWord\" accurately strengthens academic expression." },
      collocations = collocations.trim(),
      categoryIndex = catIndex,
      categoryName = finalCatName,
      custom = true,
    )
    viewModelScope.launch {
      repository.addWord(item)
        .onSuccess {
          _uiState.update { it.copy(showImportSheet = false) }
          showToast("Added \"$cleanWord\" to $finalCatName")
        }
        .onFailure {
          showToast("Couldn't save word — please retry")
        }
    }
  }

  fun buildExportText(): String {
    val grouped = _uiState.value.allWords.groupBy { it.categoryIndex.toInt() }.toSortedMap()
    return buildString {
      grouped.forEach { (catIdx, words) ->
        val name = words.first().categoryName
        appendLine("Category $catIdx: $name")
        words.forEach { w ->
          val status = if (w.finished) "[DONE]" else "[PENDING]"
          appendLine("${w.word} | ${w.pos} | ${w.definition} | ${w.example} $status")
        }
        appendLine()
      }
    }.trim()
  }

  fun requestResetProgress() {
    _uiState.update { it.copy(showResetDialog = true) }
  }

  fun dismissResetDialog() {
    _uiState.update { it.copy(showResetDialog = false) }
  }

  fun confirmResetProgress() {
    val currentWords = _uiState.value.allWords
    viewModelScope.launch {
      repository.resetAllProgress(currentWords)
        .onSuccess {
          _uiState.update { it.copy(showResetDialog = false) }
          showToast("Mastery progress and current streak reset")
        }
        .onFailure {
          _uiState.update { it.copy(showResetDialog = false) }
          showToast("Couldn't reset progress — please retry")
        }
    }
  }

  fun showToast(message: String) {
    _uiState.update { it.copy(toastMessage = message) }
  }

  fun consumeToast() {
    _uiState.update { it.copy(toastMessage = null) }
  }

  override fun onCleared() {
    super.onCleared()
    speechController.release()
  }

  companion object {
    fun factory(
      repository: FirestoreVocabRepository,
      speechController: SpeechController,
    ): ViewModelProvider.Factory =
      object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
          LexiconViewModel(repository, speechController) as T
      }
  }
}
