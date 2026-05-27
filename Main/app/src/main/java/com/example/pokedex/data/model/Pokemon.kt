package com.example.pokedex.data.model

data class Pokemon(
    val id: Int,
    val name: String,             // 한국어 이름
    val types: List<PokemonType>,
    val imageUrl: String,
    val height: Double,           // m
    val weight: Double,           // kg
    val stats: Stats
)
