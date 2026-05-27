package com.example.pokedex.data.repository

import com.example.pokedex.data.model.Pokemon
import com.example.pokedex.data.model.PokemonType
import com.example.pokedex.data.model.Stats
import com.example.pokedex.data.remote.PokeApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.withContext

class PokemonRepository(private val api: PokeApi) {
    suspend fun getPokemonList(limit: Int, offset: Int): Result<List<Pokemon>> = withContext(Dispatchers.IO) {
        try {
            val response = api.getList(limit, offset)
            val pokemons = response.results.map { item ->
                async {
                    val detail = api.getPokemon(item.id)
                    val species = api.getSpecies(item.id)
                    
                    val koName = species.names.firstOrNull { it.language.name == "ko" }?.name ?: detail.name
                    
                    val types = detail.types.mapNotNull { typeSlot ->
                        val typeName = typeSlot.type.name.uppercase()
                        try {
                            PokemonType.valueOf(typeName)
                        } catch (e: Exception) {
                            null
                        }
                    }
                    
                    val statsMap = detail.stats.associate { it.stat.name to it.baseStat }
                    val stats = Stats(
                        hp = statsMap["hp"] ?: 0,
                        attack = statsMap["attack"] ?: 0,
                        defense = statsMap["defense"] ?: 0,
                        specialAttack = statsMap["special-attack"] ?: 0,
                        specialDefense = statsMap["special-defense"] ?: 0,
                        speed = statsMap["speed"] ?: 0
                    )
                    
                    val imageUrl = detail.sprites.other?.officialArtwork?.frontDefault 
                        ?: "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/${item.id}.png"
                        
                    Pokemon(
                        id = detail.id,
                        name = koName,
                        types = types.ifEmpty { listOf(PokemonType.NORMAL) },
                        imageUrl = imageUrl,
                        height = detail.height / 10.0,
                        weight = detail.weight / 10.0,
                        stats = stats
                    )
                }
            }.awaitAll()
            
            Result.success(pokemons)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
