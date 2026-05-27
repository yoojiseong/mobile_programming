package com.example.pokedex.ui.list

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.ui.platform.LocalContext
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.material.icons.Icons
import kotlinx.coroutines.launch
import com.example.pokedex.data.local.ThemeDataStore
import com.example.pokedex.ui.theme.LocalIsDark
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pokedex.ui.list.components.PokemonCard
import com.example.pokedex.ui.list.components.SearchBar
import com.example.pokedex.ui.list.components.SkeletonCard
import com.example.pokedex.ui.list.components.TypeFilterRow
import com.example.pokedex.ui.list.components.ComparisonSheet

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PokemonListScreen(
    viewModel: PokemonListViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val listState = rememberLazyGridState()
    
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val themeDataStore = ThemeDataStore(context)
    val isDark = LocalIsDark.current

    LaunchedEffect(listState) {
        snapshotFlow { listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index }
            .collect { lastIndex ->
                val totalItems = uiState.all.size
                if (lastIndex != null && totalItems > 0 && lastIndex >= totalItems - 5) {
                    viewModel.loadMore()
                }
            }
    }

    val startColor by animateColorAsState(
        targetValue = MaterialTheme.colorScheme.background,
        animationSpec = tween(400)
    )
    val endColor by animateColorAsState(
        targetValue = if (isDark) Color(0xFF1E293B) else Color(0xFFE2E8F0),
        animationSpec = tween(400)
    )

    val backgroundBrush = Brush.verticalGradient(
        colors = listOf(startColor, endColor)
    )

    val filteredPokemons = uiState.all.filter { pokemon ->
        val matchesQuery = if (uiState.query.isBlank()) true else {
            pokemon.name.contains(uiState.query, ignoreCase = true) ||
            pokemon.id.toString().contains(uiState.query)
        }
        val matchesType = if (uiState.selectedType == null) true else {
            pokemon.types.contains(uiState.selectedType)
        }
        matchesQuery && matchesType
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("포켓몬 도감", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground) },
                actions = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(if (uiState.isOnline) Color.Green else Color.Red)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (uiState.isOnline) "온라인" else "오프라인 모드",
                            color = MaterialTheme.colorScheme.onBackground,
                            fontSize = 12.sp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        IconButton(onClick = {
                            viewModel.toggleCompareMode()
                        }) {
                            Text(
                                text = "⚖️",
                                fontSize = 18.sp,
                                modifier = Modifier.background(
                                    if (uiState.isCompareMode) MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                                    else Color.Transparent,
                                    shape = CircleShape
                                ).padding(4.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                        IconButton(onClick = {
                            coroutineScope.launch {
                                themeDataStore.setDark(!isDark)
                            }
                        }) {
                            Text(
                                text = if (isDark) "☀️" else "🌙",
                                fontSize = 18.sp
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent
                )
            )
        },
        containerColor = Color.Transparent
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(backgroundBrush)
                .padding(paddingValues)
        ) {
            Column {
                SearchBar(
                    query = uiState.query,
                    onQueryChange = viewModel::onQueryChange
                )

                TypeFilterRow(
                    selectedType = uiState.selectedType,
                    onTypeSelect = viewModel::onTypeSelect
                )

                if (uiState.isLoading) {
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(160.dp),
                        contentPadding = PaddingValues(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        items(10) {
                            SkeletonCard()
                        }
                    }
                } else {
                    LazyVerticalGrid(
                        state = listState,
                        columns = GridCells.Adaptive(160.dp),
                        contentPadding = PaddingValues(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(filteredPokemons, key = { it.id }) { pokemon ->
                            PokemonCard(
                                pokemon = pokemon,
                                isFlipped = uiState.flippedId == pokemon.id,
                                isSelectedForCompare = uiState.compareSlots.contains(pokemon),
                                onClick = {
                                    viewModel.onPokemonClick(pokemon)
                                }
                            )
                        }
                        if (uiState.isPaginating) {
                            items(4) {
                                SkeletonCard()
                            }
                        }
                    }
                }
            }
        }

        if (uiState.isCompareMode && uiState.compareSlots.size == 2) {
            ComparisonSheet(
                pokemon1 = uiState.compareSlots[0],
                pokemon2 = uiState.compareSlots[1],
                onDismiss = { viewModel.clearCompare() },
                onReset = { viewModel.clearCompare() }
            )
        }
    }
}
