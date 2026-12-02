package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        ExamProgressEntity::class,
        WrongAnswerEntity::class,
        VocabEntryEntity::class,
        TrackAudioSourceEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class CetorDatabase : RoomDatabase() {
    abstract fun cetorDao(): CetorDao

    companion object {
        @Volatile
        private var INSTANCE: CetorDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE exam_progress ADD COLUMN lastTrackId TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE exam_progress ADD COLUMN lastTrackTitle TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE wrong_answers ADD COLUMN trackId TEXT NOT NULL DEFAULT ''")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS track_audio_sources (
                        trackId TEXT NOT NULL PRIMARY KEY,
                        paperId TEXT NOT NULL,
                        sourceUri TEXT NOT NULL,
                        sourceType TEXT NOT NULL,
                        displayName TEXT NOT NULL,
                        updatedAtMillis INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        fun getInstance(context: Context): CetorDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    CetorDatabase::class.java,
                    "cetor_local.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .fallbackToDestructiveMigration(true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
