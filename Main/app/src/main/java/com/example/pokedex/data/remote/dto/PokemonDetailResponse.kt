package com.example.pokedex.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PokemonDetailResponse(
    val id: Int,
    val name: String,
    val height: Int,
    val weight: Int,
    val types: List<TypeSlot>,
    val stats: List<StatSlot>,
    val sprites: Sprites
)

@Serializable
data class TypeSlot(
    val slot: Int,
    val type: TypeItem
)

@Serializable
data class TypeItem(
    val name: String,
    val url: String
)

@Serializable
data class StatSlot(
    @SerialName("base_stat")
    val baseStat: Int,
    val effort: Int,
    val stat: StatItem
)

@Serializable
data class StatItem(
    val name: String,
    val url: String
)

@Serializable
data class Sprites(
    val other: OtherSprites? = null
)

@Serializable
data class OtherSprites(
    @SerialName("official-artwork")
    val officialArtwork: OfficialArtwork? = null
)

@Serializable
data class OfficialArtwork(
    @SerialName("front_default")
    val frontDefault: String? = null
)
