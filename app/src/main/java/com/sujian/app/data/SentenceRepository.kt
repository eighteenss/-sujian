package com.sujian.app.data

import android.content.Context
import android.net.Uri
import android.os.Environment
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream
import org.json.JSONArray
import org.json.JSONObject

class SentenceRepository(
    private val dao: SentenceDao,
    private val albumDao: AlbumDao,
    private val context: Context
) {
    val entries = dao.observeAll()
    val drafts = dao.observeDrafts()
    val trash = dao.observeTrash()
    val albums = albumDao.observeAlbums()
    val albumRefs = albumDao.observeAlbumRefs()
    private val prefs = context.getSharedPreferences("sujian_backup", Context.MODE_PRIVATE)
    private val profilePrefs = context.getSharedPreferences("sujian_profile", Context.MODE_PRIVATE)
    private val reminderPrefs = context.getSharedPreferences("sujian_reminders", Context.MODE_PRIVATE)
    private val displayPrefs = context.getSharedPreferences("sujian_display", Context.MODE_PRIVATE)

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

    fun getLastBackupAt(): Long = prefs.getLong("last_backup_at", 0L)

    fun markBackupCreated(timeMillis: Long = System.currentTimeMillis()) {
        prefs.edit()
            .putLong("last_backup_at", timeMillis)
            .putLong("backup_reminder_snoozed_until", 0L)
            .apply()
    }

    fun isBackupReminderEnabled(): Boolean = prefs.getBoolean("backup_reminder_enabled", true)

    fun setBackupReminderEnabled(enabled: Boolean) {
        prefs.edit().putBoolean("backup_reminder_enabled", enabled).apply()
    }

    fun getBackupReminderDays(): Int = prefs.getInt("backup_reminder_days", 30).coerceIn(1, 365)

    fun setBackupReminderDays(days: Int) {
        prefs.edit().putInt("backup_reminder_days", days.coerceIn(1, 365)).apply()
    }

    fun getBackupReminderSnoozedUntil(): Long = prefs.getLong("backup_reminder_snoozed_until", 0L)

    fun snoozeBackupReminder(days: Int = 7) {
        prefs.edit()
            .putLong("backup_reminder_snoozed_until", System.currentTimeMillis() + days.coerceAtLeast(1) * DayMillis)
            .apply()
    }

    fun getProfile(): UserProfile {
        return UserProfile(
            avatarUri = profilePrefs.getString("avatar_uri", null).orEmpty(),
            username = profilePrefs.getString("username", null).orEmpty().normalizeUsername(),
            tagline = profilePrefs.getString("tagline", null).orEmpty().normalizeTagline(),
            gender = profilePrefs.getString("gender", null).orEmpty().ifBlank { DefaultGender },
            birthdayMillis = profilePrefs.getLong("birthday_millis", 0L).takeIf { it > 0L } ?: todayStartMillis()
        )
    }

    fun isInitialSetupComplete(): Boolean {
        return profilePrefs.getBoolean("initial_setup_complete", false) || profilePrefs.contains("username")
    }

    fun markInitialSetupComplete() {
        profilePrefs.edit().putBoolean("initial_setup_complete", true).apply()
    }

    fun getHomeCarouselSettings(): HomeCarouselSettings {
        val ids = displayPrefs.getString("custom_carousel_ids", null)
            .orEmpty()
            .split(",")
            .mapNotNull { it.toLongOrNull() }
        return HomeCarouselSettings(
            customEnabled = displayPrefs.getBoolean("custom_carousel_enabled", false),
            customTitle = displayPrefs.getString("custom_carousel_title", null).orEmpty().ifBlank { "我的轮播" },
            autoIntervalSeconds = displayPrefs.getInt("carousel_auto_interval_seconds", 5).coerceIn(3, 60),
            customSentenceIds = ids
        )
    }

    fun setCustomCarouselEnabled(enabled: Boolean) {
        displayPrefs.edit().putBoolean("custom_carousel_enabled", enabled).apply()
    }

    fun setCustomCarouselSentenceIds(ids: List<Long>) {
        displayPrefs.edit()
            .putString("custom_carousel_ids", ids.distinct().joinToString(","))
            .apply()
    }

    fun setCustomCarouselTitle(title: String) {
        displayPrefs.edit()
            .putString("custom_carousel_title", title.trim().ifBlank { "我的轮播" })
            .apply()
    }

    fun setCarouselAutoIntervalSeconds(seconds: Int) {
        displayPrefs.edit()
            .putInt("carousel_auto_interval_seconds", seconds.coerceIn(3, 60))
            .apply()
    }

    fun getPersonalizationSettings(): PersonalizationSettings {
        return PersonalizationSettings(
            detailFontId = displayPrefs.getString("detail_font_id", null).orEmpty().ifBlank { "wenkai" },
            selectedThemeId = displayPrefs.getString("selected_theme_id", null).orEmpty().ifBlank { "mint" },
            selectedSentenceTemplateId = displayPrefs.getString("selected_sentence_template_id", null).orEmpty().ifBlank { "classic" },
            themeSaturation = displayPrefs.getFloat("theme_saturation", 1f).coerceIn(0.4f, 1.6f),
            themeTransparency = displayPrefs.getFloat("theme_transparency", 0.18f).coerceIn(0f, 0.6f)
        )
    }

    fun setDetailFontId(fontId: String) {
        displayPrefs.edit().putString("detail_font_id", fontId.ifBlank { "wenkai" }).apply()
    }

    fun setSelectedThemeId(themeId: String) {
        displayPrefs.edit().putString("selected_theme_id", themeId.ifBlank { "mint" }).apply()
    }

    fun setSelectedSentenceTemplateId(templateId: String) {
        displayPrefs.edit().putString("selected_sentence_template_id", templateId.ifBlank { "classic" }).apply()
    }

    fun setThemeSaturation(value: Float) {
        displayPrefs.edit().putFloat("theme_saturation", value.coerceIn(0.4f, 1.6f)).apply()
    }

    fun setThemeTransparency(value: Float) {
        displayPrefs.edit().putFloat("theme_transparency", value.coerceIn(0f, 0.6f)).apply()
    }

    fun getSearchPreferences(): SearchPreferences {
        return SearchPreferences(
            recentSearches = displayPrefs.getString("recent_searches", null)
                .orEmpty()
                .split("\n")
                .map { it.trim() }
                .filter { it.isNotEmpty() }
                .distinct()
                .take(8),
            savedFilters = displayPrefs.getString("saved_search_filters", null)
                .orEmpty()
                .takeIf { it.isNotBlank() }
                ?.let { raw ->
                    runCatching {
                        val array = JSONArray(raw)
                        List(array.length()) { index ->
                            val item = array.getJSONObject(index)
                            SavedSearchFilter(
                                name = item.optString("name"),
                                query = item.optString("query"),
                                scope = item.optString("scope"),
                                favoritesOnly = item.optBoolean("favoritesOnly", false),
                                sort = item.optString("sort")
                            )
                        }.filter { it.name.isNotBlank() }
                    }.getOrDefault(emptyList())
                }
                .orEmpty()
        )
    }

    fun addRecentSearch(query: String) {
        val normalized = query.trim()
        if (normalized.isBlank()) return
        val current = getSearchPreferences().recentSearches
        displayPrefs.edit()
            .putString("recent_searches", (listOf(normalized) + current).distinct().take(8).joinToString("\n"))
            .apply()
    }

    fun saveSearchFilter(filter: SavedSearchFilter) {
        val cleaned = filter.copy(name = filter.name.trim(), query = filter.query.trim())
        if (cleaned.name.isBlank()) return
        val current = getSearchPreferences().savedFilters.filterNot { it.name == cleaned.name }
        val array = JSONArray()
        (listOf(cleaned) + current).take(8).forEach { item ->
            array.put(
                JSONObject()
                    .put("name", item.name)
                    .put("query", item.query)
                    .put("scope", item.scope)
                    .put("favoritesOnly", item.favoritesOnly)
                    .put("sort", item.sort)
            )
        }
        displayPrefs.edit().putString("saved_search_filters", array.toString()).apply()
    }

    fun setProfile(profile: UserProfile) {
        profilePrefs.edit()
            .putString("avatar_uri", profile.avatarUri.trim())
            .putString("username", profile.username.normalizeUsername())
            .putString("tagline", profile.tagline.normalizeTagline())
            .putString("gender", profile.gender.ifBlank { DefaultGender })
            .putLong("birthday_millis", profile.birthdayMillis.takeIf { it > 0L } ?: todayStartMillis())
            .apply()
    }

    fun getFirstUseAt(): Long {
        val stored = reminderPrefs.getLong("first_use_at", 0L)
        if (stored > 0L) return stored
        val now = todayStartMillis()
        reminderPrefs.edit().putLong("first_use_at", now).apply()
        return now
    }

    fun getReminderSettings(): ReminderSettings {
        return ReminderSettings(
            anniversaryEnabled = reminderPrefs.getBoolean("anniversary_enabled", true),
            festivalEnabled = reminderPrefs.getBoolean("festival_enabled", true),
            birthdayEnabled = reminderPrefs.getBoolean("birthday_enabled", true),
            lastReminderRecord = reminderPrefs.getString("last_reminder_record", null).orEmpty()
        )
    }

    fun setAnniversaryReminderEnabled(enabled: Boolean) {
        reminderPrefs.edit().putBoolean("anniversary_enabled", enabled).apply()
    }

    fun setFestivalReminderEnabled(enabled: Boolean) {
        reminderPrefs.edit().putBoolean("festival_enabled", enabled).apply()
    }

    fun setBirthdayReminderEnabled(enabled: Boolean) {
        reminderPrefs.edit().putBoolean("birthday_enabled", enabled).apply()
    }

    fun wasReminderDismissed(dismissKey: String): Boolean {
        return reminderPrefs.getBoolean("dismissed_$dismissKey", false)
    }

    fun markReminderDismissed(dismissKey: String, record: String) {
        reminderPrefs.edit()
            .putBoolean("dismissed_$dismissKey", true)
            .putString("last_reminder_record", record)
            .apply()
    }

    suspend fun save(
        current: SentenceEntry?,
        body: String,
        tags: String,
        tagCategories: String,
        source: String,
        sourceCategory: String,
        note: String,
        isFavorite: Boolean,
        isDraft: Boolean = false,
        isAutoDraft: Boolean = false,
        imageUri: String = "",
        textAlign: String = "start",
        textIndent: Int = 0,
        textColor: String = "#24211E",
        textSize: Int = 18,
        isBold: Boolean = false,
        isItalic: Boolean = false,
        isUnderline: Boolean = false
    ): Long {
        val now = System.currentTimeMillis()
        return if (current == null) {
            dao.insert(
                SentenceEntry(
                    body = body.trim(),
                    tags = tags.trim(),
                    tagCategories = tagCategories.trim(),
                    source = source.trim(),
                    sourceCategory = sourceCategory.trim(),
                    note = note.trim(),
                    isFavorite = isFavorite,
                    isDraft = isDraft,
                    isAutoDraft = isAutoDraft,
                    imageUri = imageUri.trim(),
                    textAlign = textAlign,
                    textIndent = textIndent,
                    textColor = textColor,
                    textSize = textSize,
                    isBold = isBold,
                    isItalic = isItalic,
                    isUnderline = isUnderline,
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
                    isDraft = isDraft,
                    isAutoDraft = isAutoDraft,
                    imageUri = imageUri.trim(),
                    textAlign = textAlign,
                    textIndent = textIndent,
                    textColor = textColor,
                    textSize = textSize,
                    isBold = isBold,
                    isItalic = isItalic,
                    isUnderline = isUnderline,
                    updatedAt = now
                )
            )
            current.id
        }
    }

    suspend fun importBackup(path: String): Result<Int> {
        return runCatching {
            val file = File(path.trim())
            require(file.exists()) { "找不到导入文件：${file.absolutePath}" }

            val isZip = file.extension.equals("zip", ignoreCase = true)
            val json = if (isZip) {
                readSentencesJsonFromZip(file)
            } else {
                file.readText(Charsets.UTF_8)
            }
            val array = JSONObject(json).optJSONArray("sentences") ?: JSONArray()
            var count = 0
            for (index in 0 until array.length()) {
                val item = array.getJSONObject(index)
                val body = item.optString("body").trim()
                if (body.isBlank()) continue
                val stableId = item.optString("stableId").trim().ifBlank { java.util.UUID.randomUUID().toString() }
                if (dao.countByStableId(stableId) > 0) continue
                val restoredImageUri = if (isZip) {
                    restoreImageFromBackup(context, file, item.optString("imageBackupPath"), stableId)
                } else {
                    null
                }
                dao.insert(
                    SentenceEntry(
                        body = body,
                        stableId = stableId,
                        tags = item.optString("tags").trim(),
                        tagCategories = item.optString("tagCategories").trim(),
                        source = item.optString("source").trim(),
                        sourceCategory = item.optString("sourceCategory").trim(),
                        note = item.optString("note").trim(),
                        isFavorite = item.optBoolean("isFavorite", false),
                        isDraft = item.optBoolean("isDraft", false),
                        isAutoDraft = item.optBoolean("isAutoDraft", false),
                        isDeleted = item.optBoolean("isDeleted", false),
                        deletedAt = item.optLong("deletedAt", 0L),
                        imageUri = restoredImageUri ?: item.optString("imageUri").trim(),
                        textAlign = item.optString("textAlign", "start"),
                        textIndent = item.optInt("textIndent", 0),
                        textColor = item.optString("textColor", "#24211E"),
                        textSize = item.optInt("textSize", 18),
                        isBold = item.optBoolean("isBold", false),
                        isItalic = item.optBoolean("isItalic", false),
                        isUnderline = item.optBoolean("isUnderline", false),
                        createdAt = item.optLong("createdAt", System.currentTimeMillis()),
                        updatedAt = item.optLong("updatedAt", System.currentTimeMillis())
                    )
                )
                count += 1
            }
            count
        }
    }

    suspend fun toggleFavorite(entry: SentenceEntry) {
        dao.update(entry.copy(isFavorite = !entry.isFavorite, updatedAt = System.currentTimeMillis()))
    }

    suspend fun updateEntry(entry: SentenceEntry) {
        dao.update(entry.copy(updatedAt = System.currentTimeMillis()))
    }

    suspend fun delete(entry: SentenceEntry) {
        val now = System.currentTimeMillis()
        dao.update(entry.copy(isDeleted = true, deletedAt = now, updatedAt = now))
    }

    suspend fun deletePermanently(entry: SentenceEntry) {
        albumDao.removeSentenceFromAllAlbums(entry.id)
        dao.delete(entry)
    }

    suspend fun deletePermanentlyById(id: Long) {
        albumDao.removeSentenceFromAllAlbums(id)
        dao.deleteById(id)
    }

    suspend fun emptyTrash(entries: List<SentenceEntry>) {
        entries.forEach {
            albumDao.removeSentenceFromAllAlbums(it.id)
            dao.delete(it)
        }
    }

    suspend fun createAlbum(name: String) {
        val value = name.trim()
        if (value.isBlank()) return
        val now = System.currentTimeMillis()
        albumDao.insertAlbum(AlbumEntry(name = value, createdAt = now, updatedAt = now))
    }

    suspend fun renameAlbum(album: AlbumEntry, name: String) {
        val value = name.trim()
        if (value.isBlank()) return
        albumDao.updateAlbum(album.copy(name = value, updatedAt = System.currentTimeMillis()))
    }

    suspend fun updateAlbum(album: AlbumEntry) {
        albumDao.updateAlbum(album.copy(updatedAt = System.currentTimeMillis()))
    }

    suspend fun deleteAlbum(album: AlbumEntry) {
        albumDao.deleteRefsForAlbum(album.id)
        albumDao.deleteAlbum(album.id)
    }

    suspend fun addSentenceToAlbum(albumId: Long, sentenceId: Long) {
        if (albumId <= 0L || sentenceId <= 0L) return
        albumDao.addSentenceToAlbum(AlbumSentenceCrossRef(albumId = albumId, sentenceId = sentenceId))
    }

    suspend fun removeSentenceFromAlbum(albumId: Long, sentenceId: Long) {
        if (albumId <= 0L || sentenceId <= 0L) return
        albumDao.removeSentenceFromAlbum(albumId, sentenceId)
    }

    suspend fun moveSentenceToAlbum(fromAlbumId: Long, toAlbumId: Long, sentenceId: Long) {
        if (fromAlbumId <= 0L || toAlbumId <= 0L || sentenceId <= 0L || fromAlbumId == toAlbumId) return
        albumDao.removeSentenceFromAlbum(fromAlbumId, sentenceId)
        albumDao.addSentenceToAlbum(AlbumSentenceCrossRef(albumId = toAlbumId, sentenceId = sentenceId))
    }

    suspend fun cleanupExpiredTrash() {
        dao.deleteTrashOlderThan(System.currentTimeMillis() - TrashRetentionMillis)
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
            val imageBackups = entries.mapNotNull { entry -> backupImageFor(entry) }
            val imagePathByStableId = imageBackups.associate { it.stableId to it.zipPath }
            ZipOutputStream(FileOutputStream(file)).use { zip ->
                zip.putNextEntry(ZipEntry("sentences.json"))
                zip.write(entries.toBackupJson(imagePathByStableId).toByteArray(Charsets.UTF_8))
                zip.closeEntry()
                imageBackups.forEach { image ->
                    zip.putNextEntry(ZipEntry(image.zipPath))
                    FileInputStream(image.file).use { input -> input.copyTo(zip) }
                    zip.closeEntry()
                }
            }
            validateBackupFile(file, entries.size)
            file
        }
    }
}

data class UserProfile(
    val avatarUri: String = "",
    val username: String = DefaultUsername,
    val tagline: String = DefaultTagline,
    val gender: String = DefaultGender,
    val birthdayMillis: Long = 0L
) {
    fun isBirthdayToday(now: Long = System.currentTimeMillis()): Boolean {
        if (birthdayMillis <= 0L) return false
        val birthday = Calendar.getInstance(Locale.CHINA).apply { timeInMillis = birthdayMillis }
        val today = Calendar.getInstance(Locale.CHINA).apply { timeInMillis = now }
        return birthday.get(Calendar.MONTH) == today.get(Calendar.MONTH) &&
            birthday.get(Calendar.DAY_OF_MONTH) == today.get(Calendar.DAY_OF_MONTH)
    }

    fun isYearEndDay(now: Long = System.currentTimeMillis()): Boolean {
        val today = Calendar.getInstance(Locale.CHINA).apply { timeInMillis = now }
        return today.get(Calendar.MONTH) == Calendar.DECEMBER &&
            today.get(Calendar.DAY_OF_MONTH) == 31
    }
}

data class ReminderSettings(
    val anniversaryEnabled: Boolean = true,
    val festivalEnabled: Boolean = true,
    val birthdayEnabled: Boolean = true,
    val lastReminderRecord: String = ""
)

data class HomeCarouselSettings(
    val customEnabled: Boolean = false,
    val customTitle: String = "我的轮播",
    val autoIntervalSeconds: Int = 5,
    val customSentenceIds: List<Long> = emptyList()
)

data class PersonalizationSettings(
    val detailFontId: String = "wenkai",
    val selectedThemeId: String = "mint",
    val selectedSentenceTemplateId: String = "classic",
    val themeSaturation: Float = 1f,
    val themeTransparency: Float = 0.18f
)

data class SearchPreferences(
    val recentSearches: List<String> = emptyList(),
    val savedFilters: List<SavedSearchFilter> = emptyList()
)

data class SavedSearchFilter(
    val name: String,
    val query: String,
    val scope: String,
    val favoritesOnly: Boolean,
    val sort: String
)

const val DefaultUsername = "采风人_001"
const val DefaultTagline = "唯爱此清洁，开言点素笺。"
const val DefaultGender = "保密"
const val DayMillis = 24L * 60L * 60L * 1000L
const val TrashRetentionMillis = 30L * DayMillis

private fun todayStartMillis(): Long {
    return Calendar.getInstance(Locale.CHINA).apply {
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis
}

private fun String.normalizeUsername(): String {
    val value = trim()
    return if (value.isBlank() || value == "十八") DefaultUsername else value
}

private fun String.normalizeTagline(): String {
    val value = trim()
    return if (value.isBlank() || value == "留下一部分自己，剩下的继续向前") DefaultTagline else value
}

private data class BackupImage(
    val stableId: String,
    val file: File,
    val zipPath: String
)

private fun backupImageFor(entry: SentenceEntry): BackupImage? {
    val file = entry.imageUri.toLocalFileOrNull() ?: return null
    if (!file.exists() || !file.isFile) return null
    val stableId = entry.stableId.sanitizeBackupName().ifBlank { entry.id.toString() }
    val extension = file.extension.sanitizeBackupName().ifBlank { "jpg" }
    return BackupImage(
        stableId = entry.stableId,
        file = file,
        zipPath = "images/${stableId}.${extension}"
    )
}

private fun String.toLocalFileOrNull(): File? {
    if (isBlank()) return null
    return runCatching {
        val uri = Uri.parse(this)
        when (uri.scheme) {
            "file" -> uri.path?.let(::File)
            null -> File(this)
            else -> null
        }
    }.getOrNull()
}

private fun String.sanitizeBackupName(): String {
    return filter { it.isLetterOrDigit() || it == '-' || it == '_' }.take(80)
}

private fun List<SentenceEntry>.toBackupJson(imagePathByStableId: Map<String, String> = emptyMap()): String {
    return joinToString(
        prefix = "{\n  \"version\": 2,\n  \"exportedAt\": ${System.currentTimeMillis()},\n  \"sentences\": [\n",
        postfix = "\n  ]\n}",
        separator = ",\n"
    ) { entry ->
        """
    {
      "id": ${entry.id},
      "stableId": "${entry.stableId.jsonEscape()}",
      "body": "${entry.body.jsonEscape()}",
      "tags": "${entry.tags.jsonEscape()}",
      "tagCategories": "${entry.tagCategories.jsonEscape()}",
      "source": "${entry.source.jsonEscape()}",
      "sourceCategory": "${entry.sourceCategory.jsonEscape()}",
      "note": "${entry.note.jsonEscape()}",
      "isFavorite": ${entry.isFavorite},
      "isDraft": ${entry.isDraft},
      "isAutoDraft": ${entry.isAutoDraft},
      "isDeleted": ${entry.isDeleted},
      "deletedAt": ${entry.deletedAt},
      "imageUri": "${entry.imageUri.jsonEscape()}",
      "imageBackupPath": "${imagePathByStableId[entry.stableId].orEmpty().jsonEscape()}",
      "textAlign": "${entry.textAlign.jsonEscape()}",
      "textIndent": ${entry.textIndent},
      "textColor": "${entry.textColor.jsonEscape()}",
      "textSize": ${entry.textSize},
      "isBold": ${entry.isBold},
      "isItalic": ${entry.isItalic},
      "isUnderline": ${entry.isUnderline},
      "createdAt": ${entry.createdAt},
      "updatedAt": ${entry.updatedAt}
    }""".trimEnd()
    }
}

private fun readSentencesJsonFromZip(file: File): String {
    ZipInputStream(FileInputStream(file)).use { zip ->
        var entry: ZipEntry? = zip.nextEntry
        while (entry != null) {
            if (!entry.isDirectory && entry.name == "sentences.json") {
                return zip.readBytes().toString(Charsets.UTF_8)
            }
            zip.closeEntry()
            entry = zip.nextEntry
        }
    }
    error("压缩包中没有 sentences.json")
}

private fun restoreImageFromBackup(context: Context, file: File, imageBackupPath: String, stableId: String): String? {
    val safePath = imageBackupPath.trim()
    if (!safePath.startsWith("images/") || safePath.contains("..")) return null
    return runCatching {
        ZipInputStream(FileInputStream(file)).use { zip ->
            var entry: ZipEntry? = zip.nextEntry
            while (entry != null) {
                if (!entry.isDirectory && entry.name == safePath) {
                    val directory = File(context.filesDir, "sentence_images")
                    if (!directory.exists()) directory.mkdirs()
                    val extension = File(safePath).extension.sanitizeBackupName().ifBlank { "jpg" }
                    val restoredName = "imported_${stableId.sanitizeBackupName().ifBlank { System.currentTimeMillis().toString() }}_${System.currentTimeMillis()}.$extension"
                    val restoredFile = File(directory, restoredName)
                    FileOutputStream(restoredFile).use { output -> zip.copyTo(output) }
                    return@runCatching Uri.fromFile(restoredFile).toString()
                }
                zip.closeEntry()
                entry = zip.nextEntry
            }
        }
        null
    }.getOrNull()
}

private fun validateBackupFile(file: File, expectedCount: Int) {
    require(file.exists()) { "Backup file was not created: ${file.absolutePath}" }
    require(file.length() > 0L) { "Backup file is empty: ${file.absolutePath}" }
    val json = readSentencesJsonFromZip(file)
    val root = JSONObject(json)
    require(root.optInt("version", 0) >= 1) { "Backup version is invalid" }
    val array = root.optJSONArray("sentences")
    require(array != null) { "Backup is missing sentences data" }
    require(array.length() == expectedCount) {
        "Backup count mismatch: expected $expectedCount, actual ${array.length()}"
    }
    for (index in 0 until array.length()) {
        val item = array.getJSONObject(index)
        require(item.optString("body").isNotBlank()) { "Backup sentence ${index + 1} has empty body" }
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
