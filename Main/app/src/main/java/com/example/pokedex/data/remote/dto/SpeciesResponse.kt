package com.example.pokedex.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class SpeciesResponse(
    val id: Int,
    val names: List<NameItem>
)

@Serializable
data class NameItem(
    val name: String,
    val language: LanguageItem
)

@Serializable
data class LanguageItem(
    val name: String,
    val url: String
)
