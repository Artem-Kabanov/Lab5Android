package com.example.charactercatalog.domain

data class CharacterFilters(val name: String = "", val status: String = "", val gender: String = "") {
    val active: Boolean get() = name.isNotBlank() || status.isNotEmpty() || gender.isNotEmpty()
}
