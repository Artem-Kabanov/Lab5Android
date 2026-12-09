package com.example.charactercatalog.domain

data class Character(
    val id: Int,
    val name: String,
    val status: String,
    val species: String,
    val gender: String,
    val origin: String,
    val location: String,
    val episodes: Int,
    val description: String,
    val emoji: String
)
