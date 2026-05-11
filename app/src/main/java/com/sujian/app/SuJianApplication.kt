package com.sujian.app

import android.app.Application
import com.sujian.app.data.AppDatabase
import com.sujian.app.data.SentenceRepository

class SuJianApplication : Application() {
    val database: AppDatabase by lazy { AppDatabase.create(this) }
    val repository: SentenceRepository by lazy { SentenceRepository(database.sentenceDao(), database.albumDao(), this) }
}
