package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class UserSettingsDoc(
  val userId: String = "",
  val glassThemeMode: String = "aurora",
  val accentCode: String = "US",
  val speechSpeed: Double = 1.0,
  val spellStreak: Long = 0L,
  val bestStreak: Long = 0L,
  val seeded: Boolean = false,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
)
