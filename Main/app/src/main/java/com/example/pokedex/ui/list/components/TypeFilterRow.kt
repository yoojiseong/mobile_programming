package com.example.pokedex.ui.list.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import com.example.pokedex.data.model.PokemonType
import com.example.pokedex.ui.theme.LocalIsDark

@Composable
fun TypeFilterRow(
    selectedType: PokemonType?,
    onTypeSelect: (PokemonType?) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyRow(
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(PokemonType.entries) { type ->
            val isSelected = selectedType == type
            val isDark = LocalIsDark.current
            
            val backgroundColor by animateColorAsState(
                targetValue = if (isSelected) Color(type.color) 
                              else if (isDark) Color.White.copy(alpha = 0.1f) 
                              else Color.Black.copy(alpha = 0.05f),
                animationSpec = tween(400),
                label = "backgroundColor"
            )
            
            val textColor by animateColorAsState(
                targetValue = if (isSelected || isDark) Color.White 
                              else MaterialTheme.colorScheme.onSurface,
                animationSpec = tween(400),
                label = "textColor"
            )

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(backgroundColor)
                    .clickable { onTypeSelect(type) }
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Text(
                    text = type.koName,
                    color = textColor,
                    fontSize = 14.sp
                )
            }
        }
    }
}
