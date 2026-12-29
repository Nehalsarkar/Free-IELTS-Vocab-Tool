package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "vocab_words")
data class VocabWord(
  @PrimaryKey val id: String = UUID.randomUUID().toString(),
  val word: String = "",
  val pos: String = "n.",
  val ipa: String = "",
  val definition: String = "",
  val example: String = "",
  val collocations: String = "",
  val categoryIndex: Long = 1L,
  val categoryName: String = "",
  val finished: Boolean = false,
  val custom: Boolean = false,
  val createdAt: Long = System.currentTimeMillis(),
  val updatedAt: Long = System.currentTimeMillis(),
)
