package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class VocabWord(
  @DocumentId val id: String = "",
  val userId: String = "",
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
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
)
