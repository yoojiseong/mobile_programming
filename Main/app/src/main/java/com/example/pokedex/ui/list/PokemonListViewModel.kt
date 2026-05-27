package com.example.pokedex.ui.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pokedex.data.local.BuiltInPokemonData
import com.example.pokedex.data.model.Pokemon
import com.example.pokedex.data.model.PokemonType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Retrofit
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory

data class ListUiState(
    val all: List<Pokemon> = emptyList(),
    val query: String = "",
    val selectedType: PokemonType? = null,
    val selectedPokemon: Pokemon? = null,
    val isLoading: Boolean = false,
    val isOnline: Boolean = true,
    val isPaginating: Boolean = false,
    val flippedId: Int? = null,
    val isCompareMode: Boolean = false,
    val compareSlots: List<Pokemon> = emptyList()
)

class PokemonListViewModel : ViewModel() {
    private val json = Json { ignoreUnknownKeys = true; coerceInputValues = true }
    private val retrofit = Retrofit.Builder()
        .baseUrl("https://pokeapi.co/api/v2/")
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()
    private val repository = com.example.pokedex.data.repository.PokemonRepository(retrofit.create(com.example.pokedex.data.remote.PokeApi::class.java))

    private val _allPokemons = MutableStateFlow<List<Pokemon>>(emptyList())
    private val _query = MutableStateFlow("")
    private val _selectedType = MutableStateFlow<PokemonType?>(null)
    private val _selectedPokemon = MutableStateFlow<Pokemon?>(null)
    private val _isLoading = MutableStateFlow(true)
    private val _isOnline = MutableStateFlow(true)
    private val _isPaginating = MutableStateFlow(false)
    private val _flippedId = MutableStateFlow<Int?>(null)
    private val _isCompareMode = MutableStateFlow(false)
    private val _compareSlots = MutableStateFlow<List<Pokemon>>(emptyList())
    
    private var currentOffset = 0
    private val limit = 20
    private var isLastPage = false

    val uiState: StateFlow<ListUiState> = combine(
        combine(_allPokemons, _query, _selectedType) { all, query, selectedType ->
            Triple(all, query, selectedType)
        },
        combine(_selectedPokemon, _isLoading, _isOnline, _isPaginating) { selectedPokemon, isLoading, isOnline, isPaginating ->
            listOf(selectedPokemon, isLoading, isOnline, isPaginating)
        },
        combine(_flippedId, _isCompareMode, _compareSlots) { flippedId, isCompareMode, compareSlots ->
            Triple(flippedId, isCompareMode, compareSlots)
        }
    ) { triple1, list, triple2 ->
        val (all, query, selectedType) = triple1
        val selectedPokemon = list[0] as Pokemon?
        val isLoading = list[1] as Boolean
        val isOnline = list[2] as Boolean
        val isPaginating = list[3] as Boolean
        val (flippedId, isCompareMode, compareSlots) = triple2
        
        ListUiState(
            all = all,
            query = query,
            selectedType = selectedType,
            selectedPokemon = selectedPokemon,
            isLoading = isLoading,
            isOnline = isOnline,
            isPaginating = isPaginating,
            flippedId = flippedId,
            isCompareMode = isCompareMode,
            compareSlots = compareSlots
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ListUiState(isLoading = true)
    )

    init {
        loadMore()
    }

    fun loadMore() {
        if (_isLoading.value && currentOffset > 0) return
        if (_isPaginating.value || isLastPage) return

        if (currentOffset == 0) {
            _isLoading.value = true
        } else {
            _isPaginating.value = true
        }

        viewModelScope.launch {
            val result = repository.getPokemonList(limit, currentOffset)
            result.onSuccess { newPokemons ->
                _isOnline.value = true
                if (newPokemons.isEmpty()) {
                    isLastPage = true
                } else {
                    _allPokemons.update { it + newPokemons }
                    currentOffset += limit
                }
            }.onFailure {
                _isOnline.value = false
                val fallbackPokemons = BuiltInPokemonData.pokemons.drop(currentOffset).take(limit)
                if (fallbackPokemons.isEmpty()) {
                    isLastPage = true
                } else {
                    _allPokemons.update { it + fallbackPokemons }
                    currentOffset += limit
                }
            }
            _isLoading.value = false
            _isPaginating.value = false
        }
    }

    fun onQueryChange(newQuery: String) {
        _query.value = newQuery
    }

    fun onTypeSelect(type: PokemonType?) {
        // Toggle if the same type is clicked
        if (_selectedType.value == type) {
            _selectedType.value = null
        } else {
            _selectedType.value = type
        }
    }

    fun onPokemonSelect(pokemon: Pokemon?) {
        _selectedPokemon.value = pokemon
    }

    fun onPokemonClick(pokemon: Pokemon) {
        if (_isCompareMode.value) {
            val current = _compareSlots.value
            _compareSlots.value = when {
                pokemon in current -> current - pokemon
                current.size >= 2 -> current
                else -> current + pokemon
            }
        } else {
            _flippedId.value = if (_flippedId.value == pokemon.id) null else pokemon.id
        }
    }

    fun toggleCompareMode() {
        _isCompareMode.value = !_isCompareMode.value
        if (!_isCompareMode.value) {
            _compareSlots.value = emptyList()
            _flippedId.value = null
        }
    }

    fun clearCompare() {
        _compareSlots.value = emptyList()
    }
}
