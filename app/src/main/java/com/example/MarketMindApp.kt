package com.example

import android.app.Application
import com.example.data.db.MarketMindDatabase
import com.example.data.repository.AiRepository
import com.example.data.repository.MarketMindRepository
import com.example.data.repository.PlaceholderAiRepository

class AppContainer(application: Application) {
    private val database by lazy { MarketMindDatabase.getInstance(application) }

    val marketMindRepository: MarketMindRepository by lazy {
        MarketMindRepository(
            context = application,
            projectDao = database.projectDao(),
            savedAssetDao = database.savedAssetDao()
        )
    }

    val aiRepository: AiRepository by lazy {
        PlaceholderAiRepository()
    }
}

class MarketMindApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
