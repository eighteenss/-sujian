package com.sujian.app.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(entities = [SentenceEntry::class, AlbumEntry::class, AlbumSentenceCrossRef::class], version = 10, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun sentenceDao(): SentenceDao
    abstract fun albumDao(): AlbumDao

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

        private val Migration5To6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS albums (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        name TEXT NOT NULL,
                        createdAt INTEGER NOT NULL,
                        updatedAt INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS album_sentence_refs (
                        albumId INTEGER NOT NULL,
                        sentenceId INTEGER NOT NULL,
                        createdAt INTEGER NOT NULL,
                        PRIMARY KEY(albumId, sentenceId)
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_album_sentence_refs_albumId ON album_sentence_refs(albumId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_album_sentence_refs_sentenceId ON album_sentence_refs(sentenceId)")
            }
        }

        private val Migration6To7 = object : Migration(6, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE albums ADD COLUMN coverUri TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE albums ADD COLUMN description TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE albums ADD COLUMN sortMode TEXT NOT NULL DEFAULT 'updated_desc'")
                db.execSQL("ALTER TABLE albums ADD COLUMN isPrivate INTEGER NOT NULL DEFAULT 0")
            }
        }

        private val Migration7To8 = object : Migration(7, 8) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE sentences ADD COLUMN stableId TEXT NOT NULL DEFAULT ''")
                db.query("SELECT id FROM sentences WHERE stableId = ''").use { cursor ->
                    while (cursor.moveToNext()) {
                        val id = cursor.getLong(0)
                        db.execSQL("UPDATE sentences SET stableId = 'legacy-' || id WHERE id = $id")
                    }
                }
            }
        }

        private val Migration8To9 = object : Migration(8, 9) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE albums ADD COLUMN privatePasswordHash TEXT NOT NULL DEFAULT ''")
            }
        }

        private val Migration9To10 = object : Migration(9, 10) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE sentences ADD COLUMN isAutoDraft INTEGER NOT NULL DEFAULT 0")
            }
        }

        fun create(context: Context): AppDatabase {
            return Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                "sujian.db"
            )
                .addMigrations(Migration1To2, Migration2To3, Migration3To4, Migration4To5, Migration5To6, Migration6To7, Migration7To8, Migration8To9, Migration9To10)
                .build()
        }
    }
}
