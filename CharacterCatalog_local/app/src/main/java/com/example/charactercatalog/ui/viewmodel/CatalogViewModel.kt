package com.example.charactercatalog.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.charactercatalog.domain.*
import com.example.charactercatalog.data.*
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.*
import java.io.IOException
import retrofit2.HttpException

sealed interface LoadState {
    data object Loading : LoadState
    data object Ready : LoadState
    data class Error(val message: String) : LoadState
}
class CatalogViewModel(private val getCharacters: GetCharactersUseCase, private val preferences: FilterPreferences, private val dao: FavoriteDao, val badgeCache: FilterBadgeCache) : ViewModel() {
    private val _filters = MutableStateFlow(preferences.read())
    val filters = _filters.asStateFlow()
    fun applyFilters(value: CharacterFilters) {
        val clean = value.copy(name = value.name.trim())
        preferences.save(clean)
        _filters.value = clean
        badgeCache.update(clean)
        _pages.value = 1
        _query.value = ""
        loadPage(1)
    }
    private val allCharacters = MutableStateFlow<List<Character>>(emptyList())
    private val knownCharacters = MutableStateFlow<Map<Int, Character>>(emptyMap())
    private val _query = MutableStateFlow("")
    val query = _query.asStateFlow()
    val favorites = dao.observeAll().map { rows -> rows.map { it.toCharacter() } }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val favoriteIds = favorites.map { rows -> rows.map { it.id }.toSet() }.stateIn(viewModelScope, SharingStarted.Eagerly, emptySet())
    private val _state = MutableStateFlow<LoadState>(LoadState.Loading)
    val state = _state.asStateFlow()
    private val _page = MutableStateFlow(1)
    val page = _page.asStateFlow()
    private val _pages = MutableStateFlow(1)
    val pages = _pages.asStateFlow()
    private val _total = MutableStateFlow(0)
    val total = _total.asStateFlow()
    private var request: Job? = null

    val filteredCharacters = combine(allCharacters, _query) { characters, query ->
        characters.filter { it.name.contains(query.trim(), true) || it.species.contains(query.trim(), true) }
    }
    init { badgeCache.update(_filters.value); loadPage(1) }

    fun loadPage(number: Int) {
        if (number !in 1.._pages.value) return
        request?.cancel()
        _page.value = number
        _state.value = LoadState.Loading
        allCharacters.value = emptyList()
        request = viewModelScope.launch {
            try {
                // Brief minimum loading time makes the state visible even on fast connections.
                val result = getCharacters(number, _filters.value)
                delay(500)
                knownCharacters.update { it + result.characters.associateBy { character -> character.id } }
                allCharacters.value = result.characters
                _total.value = result.total
                _pages.value = result.pages
                _state.value = LoadState.Ready
            } catch (e: CancellationException) {
                throw e
            } catch (e: IOException) {
                _state.value = LoadState.Error("Не удалось подключиться. Проверь интернет.")
            } catch (e: HttpException) {
                if (e.code() == 404) {
                    _total.value = 0
                    _pages.value = 1
                    _state.value = LoadState.Ready
                } else _state.value = LoadState.Error("Ошибка сервера: ${e.code()}")
            } catch (e: Exception) {
                _state.value = LoadState.Error("Не удалось загрузить данные.")
            }
        }
    }
    fun retry() = loadPage(_page.value)
    fun updateQuery(query: String) { _query.value = query }
    fun getCharacter(id: Int): Character? = knownCharacters.value[id] ?: favorites.value.firstOrNull { it.id == id }
    fun toggleFavorite(id: Int) {
        val character = getCharacter(id) ?: return
        viewModelScope.launch { dao.toggle(FavoriteEntity.from(character)) }
    }
}
