package com.sujian.app.data

class SentenceRepository(private val dao: SentenceDao) {
    val entries = dao.observeAll()

    suspend fun save(
        current: SentenceEntry?,
        body: String,
        tags: String,
        source: String,
        note: String,
        isFavorite: Boolean
    ) {
        val now = System.currentTimeMillis()
        if (current == null) {
            dao.insert(
                SentenceEntry(
                    body = body.trim(),
                    tags = tags.trim(),
                    source = source.trim(),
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
                    source = source.trim(),
                    note = note.trim(),
                    isFavorite = isFavorite,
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
}
