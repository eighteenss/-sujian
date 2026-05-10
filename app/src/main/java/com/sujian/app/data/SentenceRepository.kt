package com.sujian.app.data

import android.content.Context
import android.os.Environment
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

class SentenceRepository(
    private val dao: SentenceDao,
    private val context: Context
) {
    val entries = dao.observeAll()
    private val prefs = context.getSharedPreferences("sujian_backup", Context.MODE_PRIVATE)

    val defaultBackupPath: String
        get() = File(
            context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS) ?: context.filesDir,
            "backups"
        ).absolutePath

    fun getBackupPath(): String {
        return prefs.getString("backup_path", null).orEmpty().ifBlank { defaultBackupPath }
    }

    fun setBackupPath(path: String) {
        prefs.edit().putString("backup_path", path.trim().ifBlank { defaultBackupPath }).apply()
    }

    suspend fun save(
        current: SentenceEntry?,
        body: String,
        tags: String,
        tagCategories: String,
        source: String,
        sourceCategory: String,
        note: String,
        isFavorite: Boolean
    ) {
        val now = System.currentTimeMillis()
        if (current == null) {
            dao.insert(
                SentenceEntry(
                    body = body.trim(),
                    tags = tags.trim(),
                    tagCategories = tagCategories.trim(),
                    source = source.trim(),
                    sourceCategory = sourceCategory.trim(),
                    note = note.trim(),
                    isFavorite = isFavorite,
                    createdAt = now,
                    updatedAt = now
                )
            )
        } else {
            dao.update(
                current.copy(
                    body = body.trim(),
                    tags = tags.trim(),
                    tagCategories = tagCategories.trim(),
                    source = source.trim(),
                    sourceCategory = sourceCategory.trim(),
                    note = note.trim(),
                    isFavorite = isFavorite,
                    createdAt = now,
                    updatedAt = now
                )
            )
        }
    }

    suspend fun toggleFavorite(entry: SentenceEntry) {
        dao.update(entry.copy(isFavorite = !entry.isFavorite, updatedAt = System.currentTimeMillis()))
    }

    suspend fun delete(entry: SentenceEntry) {
        dao.delete(entry)
    }

    fun createBackup(entries: List<SentenceEntry>, targetPath: String): Result<File> {
        if (entries.isEmpty()) {
            return Result.failure(IllegalArgumentException("没有可备份的句子卡片"))
        }

        return runCatching {
            val directory = File(targetPath.ifBlank { defaultBackupPath })
            if (!directory.exists() && !directory.mkdirs()) {
                error("无法创建备份目录：${directory.absolutePath}")
            }
            if (!directory.canWrite()) {
                error("备份目录不可写：${directory.absolutePath}")
            }

            val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.CHINA).format(Date())
            val monthFormatter = SimpleDateFormat("yyyy-MM", Locale.CHINA)
            val months = entries.map { monthFormatter.format(Date(it.createdAt)) }.sorted()
            val monthRange = if (months.first() == months.last()) months.first() else "${months.first()}_to_${months.last()}"
            val file = File(directory, "sujian_backup_${monthRange}_$timestamp.zip")
            ZipOutputStream(FileOutputStream(file)).use { zip ->
                zip.putNextEntry(ZipEntry("sentences.json"))
                zip.write(entries.toBackupJson().toByteArray(Charsets.UTF_8))
                zip.closeEntry()
            }
            file
        }
    }
}

private fun List<SentenceEntry>.toBackupJson(): String {
    return joinToString(
        prefix = "{\n  \"version\": 1,\n  \"exportedAt\": ${System.currentTimeMillis()},\n  \"sentences\": [\n",
        postfix = "\n  ]\n}",
        separator = ",\n"
    ) { entry ->
        """
    {
      "id": ${entry.id},
      "body": "${entry.body.jsonEscape()}",
      "tags": "${entry.tags.jsonEscape()}",
      "tagCategories": "${entry.tagCategories.jsonEscape()}",
      "source": "${entry.source.jsonEscape()}",
      "sourceCategory": "${entry.sourceCategory.jsonEscape()}",
      "note": "${entry.note.jsonEscape()}",
      "isFavorite": ${entry.isFavorite},
      "createdAt": ${entry.createdAt},
      "updatedAt": ${entry.updatedAt}
    }""".trimEnd()
    }
}

private fun String.jsonEscape(): String {
    return buildString {
        this@jsonEscape.forEach { char ->
            when (char) {
                '\\' -> append("\\\\")
                '"' -> append("\\\"")
                '\n' -> append("\\n")
                '\r' -> append("\\r")
                '\t' -> append("\\t")
                else -> append(char)
            }
        }
    }
}
