package com.example.data

import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class FirestoreVocabRepository(private val db: FirebaseFirestore) {
  private val auth = Firebase.auth

  private fun requireUserId(): String =
    auth.currentUser?.uid
      ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

  fun observeWords(): Flow<List<VocabWord>> = flow {
    val uid = requireUserId()
    val path = "users/$uid/vocab"
    emitAll(
      db.collection("users").document(uid).collection("vocab")
        .snapshots()
        .map { snapshot ->
          snapshot.toObjects(VocabWord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            .sortedWith(compareBy<VocabWord> { it.categoryIndex }.thenBy { it.word.lowercase() })
        }
        .catch { error ->
          val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
          if (firestoreError == null && error is CancellationException) throw error
          val exceptionToLog = firestoreError ?: (error as? Exception)
          if (exceptionToLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(exceptionToLog, OperationType.LIST, path)
          }
          throw error
        }
    )
  }

  fun observeSettings(): Flow<UserSettingsDoc?> = flow {
    val uid = requireUserId()
    val path = "users/$uid/settings/$SETTINGS_DOC_ID"
    emitAll(
      db.collection("users").document(uid).collection("settings").document(SETTINGS_DOC_ID)
        .snapshots()
        .map { snapshot ->
          if (!snapshot.exists()) null
          else snapshot.toObject(UserSettingsDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        }
        .catch { error ->
          val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
          if (firestoreError == null && error is CancellationException) throw error
          val exceptionToLog = firestoreError ?: (error as? Exception)
          if (exceptionToLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(exceptionToLog, OperationType.GET, path)
          }
          throw error
        }
    )
  }

  suspend fun ensureSeeded(): Result<Unit> {
    var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/settings/$SETTINGS_DOC_ID"
    return try {
      val uid = requireUserId()
      val settingsRef = db.collection("users").document(uid).collection("settings").document(SETTINGS_DOC_ID)
      path = settingsRef.path
      val settingsSnap = settingsRef.get().await()
      val alreadySeeded = settingsSnap.exists() && settingsSnap.getBoolean("seeded") == true
      if (alreadySeeded) return Result.success(Unit)

      val batch = db.batch()
      val seedList = SeedVocabulary.initialWords(uid)
      seedList.forEachIndexed { idx, word ->
        val docId = "seed_${(idx + 1).toString().padStart(2, '0')}"
        val ref = db.collection("users").document(uid).collection("vocab").document(docId)
        batch.set(ref, toCreateVocabMap(uid, word))
      }

      if (!settingsSnap.exists()) {
        batch.set(
          settingsRef,
          mapOf(
            "userId" to uid,
            "glassThemeMode" to "aurora",
            "accentCode" to "US",
            "speechSpeed" to 1.0,
            "spellStreak" to 0L,
            "bestStreak" to 0L,
            "seeded" to true,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        )
      } else {
        batch.update(
          settingsRef,
          mapOf(
            "seeded" to true,
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        )
      }

      batch.commit().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, path)
      Result.failure(e)
    }
  }

  suspend fun setFinished(wordId: String, finished: Boolean): Result<Unit> {
    var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/vocab/$wordId"
    return try {
      val uid = requireUserId()
      require(wordId.isNotBlank()) { "Word ID must not be blank" }
      val docRef = db.collection("users").document(uid).collection("vocab").document(wordId)
      path = docRef.path
      docRef.update(
        mapOf(
          "finished" to finished,
          "updatedAt" to FieldValue.serverTimestamp(),
        )
      ).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, path)
      Result.failure(e)
    }
  }

  suspend fun addWord(word: VocabWord): Result<Unit> = addWords(listOf(word))

  suspend fun addWords(words: List<VocabWord>): Result<Unit> {
    var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/vocab"
    return try {
      val uid = requireUserId()
      if (words.isEmpty()) return Result.success(Unit)
      val colRef = db.collection("users").document(uid).collection("vocab")
      path = colRef.path

      // Firestore batches cap at 500 writes
      words.chunked(400).forEach { chunk ->
        val batch = db.batch()
        chunk.forEach { item ->
          val docRef = colRef.document()
          batch.set(docRef, toCreateVocabMap(uid, item))
        }
        batch.commit().await()
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, path)
      Result.failure(e)
    }
  }

  suspend fun deleteWord(wordId: String): Result<Unit> {
    var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/vocab/$wordId"
    return try {
      val uid = requireUserId()
      require(wordId.isNotBlank()) { "Word ID must not be blank" }
      val docRef = db.collection("users").document(uid).collection("vocab").document(wordId)
      path = docRef.path
      docRef.delete().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.DELETE, path)
      Result.failure(e)
    }
  }

  suspend fun resetAllProgress(words: List<VocabWord>): Result<Unit> {
    var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/vocab"
    return try {
      val uid = requireUserId()
      val finishedWords = words.filter { it.finished && it.id.isNotBlank() }
      finishedWords.chunked(400).forEach { chunk ->
        val batch = db.batch()
        chunk.forEach { w ->
          val ref = db.collection("users").document(uid).collection("vocab").document(w.id)
          batch.update(ref, mapOf("finished" to false, "updatedAt" to FieldValue.serverTimestamp()))
        }
        batch.commit().await()
      }
      updateSettingsFields(mapOf("spellStreak" to 0L))
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, path)
      Result.failure(e)
    }
  }

  suspend fun updateSettingsFields(fields: Map<String, Any>): Result<Unit> {
    var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/settings/$SETTINGS_DOC_ID"
    return try {
      val uid = requireUserId()
      val docRef = db.collection("users").document(uid).collection("settings").document(SETTINGS_DOC_ID)
      path = docRef.path
      val payload = fields.toMutableMap().apply {
        put("updatedAt", FieldValue.serverTimestamp())
      }
      docRef.update(payload).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, path)
      Result.failure(e)
    }
  }

  private fun toCreateVocabMap(uid: String, item: VocabWord): Map<String, Any> =
    mapOf(
      "userId" to uid,
      "word" to item.word.trim().take(80).ifEmpty { "term" },
      "pos" to item.pos.trim().take(16).ifEmpty { "n." },
      "ipa" to item.ipa.trim().take(120),
      "definition" to item.definition.trim().take(500).ifEmpty { "Academic vocabulary term." },
      "example" to item.example.trim().take(600),
      "collocations" to item.collocations.trim().take(300),
      "categoryIndex" to item.categoryIndex.coerceIn(1L, 1000L),
      "categoryName" to item.categoryName.trim().take(100).ifEmpty { "Custom Pack" },
      "finished" to item.finished,
      "custom" to item.custom,
      "createdAt" to FieldValue.serverTimestamp(),
      "updatedAt" to FieldValue.serverTimestamp(),
    )

  companion object {
    const val SETTINGS_DOC_ID = "studio"
  }
}
