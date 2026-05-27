package com.example.pokedex.data.model

data class Stats(
    val hp: Int, val attack: Int, val defense: Int,
    val specialAttack: Int, val specialDefense: Int, val speed: Int
) {
    val total: Int get() = hp + attack + defense + specialAttack + specialDefense + speed
}
