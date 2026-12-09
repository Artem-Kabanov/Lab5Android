package com.example.charactercatalog.data

import retrofit2.http.GET
import retrofit2.http.Query

internal interface CharacterApi {
    @GET("character")
    suspend fun getCharacters(@Query("page") page: Int, @Query("name") name: String?, @Query("status") status: String?, @Query("gender") gender: String?): PageDto
}
internal data class PageDto(val info: InfoDto, val results: List<CharacterDto>)
internal data class InfoDto(val count: Int, val pages: Int)
internal data class PlaceDto(val name: String)
internal data class CharacterDto(
    val id: Int, val name: String, val status: String, val species: String,
    val gender: String, val origin: PlaceDto, val location: PlaceDto,
    val episode: List<String>
)
