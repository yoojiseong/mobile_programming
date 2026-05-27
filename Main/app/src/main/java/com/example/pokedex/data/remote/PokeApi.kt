package com.example.pokedex.data.remote

import com.example.pokedex.data.remote.dto.PokemonDetailResponse
import com.example.pokedex.data.remote.dto.PokemonListResponse
import com.example.pokedex.data.remote.dto.SpeciesResponse
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface PokeApi {
    @GET("pokemon")
    suspend fun getList(
        @Query("limit") limit: Int = 20,
        @Query("offset") offset: Int = 0
    ): PokemonListResponse

    @GET("pokemon/{id}")
    suspend fun getPokemon(@Path("id") id: Int): PokemonDetailResponse

    @GET("pokemon-species/{id}")
    suspend fun getSpecies(@Path("id") id: Int): SpeciesResponse
}
