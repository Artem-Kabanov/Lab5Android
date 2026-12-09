package com.example.charactercatalog

import android.app.Application
import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.room.Room
import com.example.charactercatalog.data.*
import com.example.charactercatalog.domain.GetCharactersUseCase
import com.example.charactercatalog.ui.viewmodel.CatalogViewModel

class CatalogApplication : Application() {
    val container by lazy { AppContainer(this) }
}
// Manual dependency injection: one application-scoped database and badge cache.
class AppContainer(context: Context) {
    private val preferences = FilterPreferences(context)
    private val badgeCache = FilterBadgeCache()
    private val database = Room.databaseBuilder(context, CatalogDatabase::class.java, "catalog.db").build()
    private val useCase = GetCharactersUseCase(NetworkCharacterRepository())
    val factory = object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            require(modelClass == CatalogViewModel::class.java)
            return CatalogViewModel(useCase, preferences, database.favorites(), badgeCache) as T
        }
    }
}
