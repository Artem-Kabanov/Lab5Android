package com.example.charactercatalog.data

import com.example.charactercatalog.domain.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class NetworkCharacterRepository : CharacterRepository {
    private val api = Retrofit.Builder()
        .baseUrl("https://rickandmortyapi.com/api/")
        .addConverterFactory(GsonConverterFactory.create())
        .build().create(CharacterApi::class.java)

    override suspend fun getCharacters(page: Int, filters: CharacterFilters): CharacterPage = withContext(Dispatchers.IO) {
        val response = api.getCharacters(page, filters.name.ifBlank { null }, filters.status.ifBlank { null }, filters.gender.ifBlank { null })
        CharacterPage(response.results.map { dto ->
            val local = editorial[dto.name.lowercase()]
            Character(dto.id, local?.name ?: dto.name, dto.status, dto.species,
                dto.gender, dto.origin.name, dto.location.name, dto.episode.size,
                local?.description ?: "Вид: ${dto.species}. Место происхождения: ${dto.origin.name}.",
                local?.emoji ?: "🌌")
        }, response.info.count, response.info.pages)
    }
}
