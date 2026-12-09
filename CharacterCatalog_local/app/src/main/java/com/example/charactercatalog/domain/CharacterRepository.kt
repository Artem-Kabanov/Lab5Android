package com.example.charactercatalog.domain

data class CharacterPage(val characters: List<Character>, val total: Int, val pages: Int)
interface CharacterRepository {
    suspend fun getCharacters(page: Int, filters: CharacterFilters): CharacterPage
}
class GetCharactersUseCase(private val repository: CharacterRepository) {
    suspend operator fun invoke(page: Int, filters: CharacterFilters): CharacterPage = repository.getCharacters(page, filters)
}
