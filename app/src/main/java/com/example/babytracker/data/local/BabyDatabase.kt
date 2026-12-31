package com.example.babytracker.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [FeedEntry::class, DiaperEntry::class, SleepSession::class],
    version = 2,
    exportSchema = true,
)
@TypeConverters(Converters::class)
abstract class BabyDatabase : RoomDatabase() {
    abstract fun feedDao(): FeedDao
    abstract fun diaperDao(): DiaperDao
    abstract fun sleepDao(): SleepDao

    companion object {
        const val DATABASE_NAME = "baby-tracker.db"

        /**
         * Preserves all v1 feeds and diapers when upgrading from baby-app:
         * existing feeds become [FeedType.FORMULA] with zeroed timer columns.
         */
        val MIGRATION_1_2: Migration = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE feeds ADD COLUMN feedType TEXT NOT NULL DEFAULT 'FORMULA'")
                db.execSQL("ALTER TABLE feeds ADD COLUMN leftSeconds INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE feeds ADD COLUMN rightSeconds INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE feeds ADD COLUMN durationSeconds INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE feeds ADD COLUMN lastSide TEXT")
                db.execSQL("ALTER TABLE feeds ADD COLUMN note TEXT")
                db.execSQL("ALTER TABLE diapers ADD COLUMN note TEXT")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS sleep_sessions (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        startTimestamp INTEGER NOT NULL,
                        endTimestamp INTEGER,
                        note TEXT
                    )
                    """.trimIndent(),
                )
            }
        }
    }
}
