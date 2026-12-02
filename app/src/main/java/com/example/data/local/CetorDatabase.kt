package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        ExamProgressEntity::class,
        WrongAnswerEntity::class,
        VocabEntryEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class CetorDatabase : RoomDatabase() {
    abstract fun cetorDao(): CetorDao

    companion object {
        @Volatile
        private var INSTANCE: CetorDatabase? = null

        fun getInstance(context: Context): CetorDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    CetorDatabase::class.java,
                    "cetor_local.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
