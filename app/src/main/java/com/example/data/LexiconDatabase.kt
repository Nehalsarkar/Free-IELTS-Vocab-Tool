package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [VocabWord::class], version = 1, exportSchema = false)
abstract class LexiconDatabase : RoomDatabase() {
  abstract fun vocabDao(): VocabDao

  companion object {
    @Volatile
    private var INSTANCE: LexiconDatabase? = null

    fun getInstance(context: Context): LexiconDatabase =
      INSTANCE ?: synchronized(this) {
        INSTANCE ?: Room.databaseBuilder(
          context.applicationContext,
          LexiconDatabase::class.java,
          "lexicon_os.db",
        )
          .fallbackToDestructiveMigration(dropAllTables = true)
          .build()
          .also { INSTANCE = it }
      }
  }
}
