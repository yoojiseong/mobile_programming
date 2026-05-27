package com.example.pokedex

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import com.example.pokedex.data.local.ThemeDataStore
import com.example.pokedex.data.model.Pokemon
import com.example.pokedex.ui.detail.PokemonDetailSheet
import com.example.pokedex.ui.list.PokemonListScreen
import com.example.pokedex.ui.theme.PokeDexTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val themeDataStore = ThemeDataStore(this)
        
        enableEdgeToEdge()
        setContent {
            val isDark by themeDataStore.isDark.collectAsState(initial = true)
            
            PokeDexTheme(darkTheme = isDark) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    PokemonListScreen()
                }
            }
        }
    }
}