package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface VocabDao {
  @Query("SELECT * FROM vocab_words ORDER BY categoryIndex ASC, LOWER(word) ASC")
  fun observeAllWords(): Flow<List<VocabWord>>

  @Query("SELECT COUNT(*) FROM vocab_words")
  suspend fun countWords(): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertAll(words: List<VocabWord>)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertWord(word: VocabWord)

  @Query("UPDATE vocab_words SET finished = :finished, updatedAt = :updatedAt WHERE id = :wordId")
  suspend fun setFinished(wordId: String, finished: Boolean, updatedAt: Long)

  @Query("DELETE FROM vocab_words WHERE id = :wordId")
  suspend fun deleteById(wordId: String)

  @Query("UPDATE vocab_words SET finished = 0, updatedAt = :updatedAt WHERE finished = 1")
  suspend fun resetAllFinished(updatedAt: Long)
}
