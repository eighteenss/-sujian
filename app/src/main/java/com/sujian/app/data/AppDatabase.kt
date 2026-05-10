package com.sujian.app.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(entities = [SentenceEntry::class], version = 5, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun sentenceDao(): SentenceDao

    companion object {
        private val Migration1To2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE sentences ADD COLUMN tagCategories TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE sentences ADD COLUMN sourceCategory TEXT NOT NULL DEFAULT ''")
            }
        }

        private val Migration2To3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // 草稿保留在同一张表中，避免后续从草稿发布时复制标签、来源等字段。
                db.execSQL("ALTER TABLE sentences ADD COLUMN isDraft INTEGER NOT NULL DEFAULT 0")
            }
        }

        private val Migration3To4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE sentences ADD COLUMN imageUri TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE sentences ADD COLUMN textAlign TEXT NOT NULL DEFAULT 'start'")
                db.execSQL("ALTER TABLE sentences ADD COLUMN textIndent INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE sentences ADD COLUMN textColor TEXT NOT NULL DEFAULT '#24211E'")
                db.execSQL("ALTER TABLE sentences ADD COLUMN textSize INTEGER NOT NULL DEFAULT 18")
                db.execSQL("ALTER TABLE sentences ADD COLUMN isBold INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE sentences ADD COLUMN isItalic INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE sentences ADD COLUMN isUnderline INTEGER NOT NULL DEFAULT 0")
            }
        }

        private val Migration4To5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE sentences ADD COLUMN isDeleted INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE sentences ADD COLUMN deletedAt INTEGER NOT NULL DEFAULT 0")
            }
        }

        fun create(context: Context): AppDatabase {
            return Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                "sujian.db"
            )
                .addMigrations(Migration1To2, Migration2To3, Migration3To4, Migration4To5)
                .build()
        }
    }
}
