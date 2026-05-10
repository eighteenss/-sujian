package com.sujian.app.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(entities = [SentenceEntry::class], version = 2, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun sentenceDao(): SentenceDao

    companion object {
        private val Migration1To2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE sentences ADD COLUMN tagCategories TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE sentences ADD COLUMN sourceCategory TEXT NOT NULL DEFAULT ''")
            }
        }

        fun create(context: Context): AppDatabase {
            return Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                "sujian.db"
            )
                .addMigrations(Migration1To2)
                .build()
        }
    }
}
