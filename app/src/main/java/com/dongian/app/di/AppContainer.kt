package com.dongian.app.di

import android.content.Context
import com.dongian.app.data.local.DonGianDatabase
import com.dongian.app.data.local.UserPreferencesStore
import com.dongian.app.data.repository.AssetContentRepository
import com.dongian.app.data.repository.ContentRepository
import com.dongian.app.data.repository.JournalRepository
import com.dongian.app.data.repository.RoomJournalRepository

class AppContainer(context: Context) {
    private val appContext = context.applicationContext
    private val database: DonGianDatabase = DonGianDatabase.build(appContext)

    val contentRepository: ContentRepository = AssetContentRepository(appContext)
    val journalRepository: JournalRepository = RoomJournalRepository(
        unknotDao = database.unknotDao(),
        drillCompletionDao = database.drillCompletionDao(),
        bookmarkDao = database.bookmarkDao()
    )
    val preferencesStore: UserPreferencesStore = UserPreferencesStore(appContext)
}
