package com.example.pokedex.ui.list.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.ui.graphics.graphicsLayer
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.pokedex.data.model.Pokemon
import com.example.pokedex.ui.components.TypeChip
import com.example.pokedex.ui.detail.components.StatBar
import com.example.pokedex.ui.theme.LocalIsDark
import com.example.pokedex.ui.list.SortKey

@Composable
fun PokemonCard(
    pokemon: Pokemon,
    onClick: () -> Unit,
    isFlipped: Boolean = false,
    isSelectedForCompare: Boolean = false,
    sortKey: SortKey = SortKey.ID,
    rank: Int? = null,
    modifier: Modifier = Modifier
) {
    var isPressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.95f else 1f,
        animationSpec = tween(durationMillis = 150),
        label = "scale"
    )

    val isDark = LocalIsDark.current

    val surfaceColor by animateColorAsState(
        targetValue = MaterialTheme.colorScheme.surface,
        animationSpec = tween(400),
        label = "surfaceColor"
    )
    val textColor by animateColorAsState(
        targetValue = MaterialTheme.colorScheme.onSurface,
        animationSpec = tween(400),
        label = "textColor"
    )
    val rotation by animateFloatAsState(
        targetValue = if (isFlipped) 180f else 0f,
        animationSpec = tween(durationMillis = 600),
        label = "card-flip"
    )

    val borderColor by animateColorAsState(
        targetValue = when {
            isSelectedForCompare -> Color(0xFFFBBF24)
            isDark -> Color.White.copy(alpha = 0.08f)
            else -> Color.Black.copy(alpha = 0.06f)
        },
        animationSpec = tween(400),
        label = "borderColor"
    )
    
    val borderWidth = if (isSelectedForCompare) 3.dp else 1.dp

    Box(
        modifier = modifier
            .scale(scale)
            .pointerInput(Unit) {
                while (true) {
                    awaitPointerEventScope {
                        awaitFirstDown(requireUnconsumed = false)
                        isPressed = true
                        waitForUpOrCancellation()
                        isPressed = false
                    }
                }
            }
            .clickable(onClick = onClick)
            .graphicsLayer {
                rotationY = rotation
                cameraDistance = 12f * density
            }
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .border(
                    width = borderWidth,
                    color = borderColor,
                    shape = RoundedCornerShape(20.dp)
                ),
            shape = RoundedCornerShape(20.dp),
            color = surfaceColor
        ) {
            if (rotation <= 90f) {
                CardFront(pokemon = pokemon, textColor = textColor, sortKey = sortKey)
            } else {
                Box(Modifier.graphicsLayer { rotationY = 180f }) {
                    CardBack(pokemon = pokemon, textColor = textColor)
                }
            }
        }

        if (rank in 1..3) {
            val emoji = when (rank) {
                1 -> "👑"
                2 -> "🥈"
                3 -> "🥉"
                else -> ""
            }
            Text(
                text = emoji,
                fontSize = 20.sp,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(12.dp)
            )
        }
    }
}

@Composable
fun CardFront(pokemon: Pokemon, textColor: Color, sortKey: SortKey) {
    Column(
        modifier = Modifier.padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            text = "#${pokemon.id.toString().padStart(3, '0')}",
            color = textColor.copy(alpha = 0.4f),
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp
        )
        
        AsyncImage(
            model = ImageRequest.Builder(LocalContext.current)
                .data(pokemon.imageUrl)
                .crossfade(true)
                .memoryCacheKey(pokemon.imageUrl)
                .build(),
            contentDescription = pokemon.name,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .size(100.dp)
                .padding(8.dp)
        )

        Text(
            text = pokemon.name,
            color = textColor,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            pokemon.types.forEach { type ->
                TypeChip(type = type)
            }
        }

        if (sortKey != SortKey.ID) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "${sortKey.label.removeSuffix("순")}: ${sortKey.selector(pokemon)}",
                color = textColor.copy(alpha = 0.8f),
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp
            )
        }
    }
}

@Composable
fun CardBack(pokemon: Pokemon, textColor: Color) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = pokemon.name,
                color = textColor,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
            Text(
                text = "#${pokemon.id.toString().padStart(3, '0')}",
                color = textColor.copy(alpha = 0.4f),
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp
            )
        }
        
        Spacer(modifier = Modifier.height(12.dp))
        
        StatBar(statName = "HP", statValue = pokemon.stats.hp)
        StatBar(statName = "공격", statValue = pokemon.stats.attack)
        StatBar(statName = "방어", statValue = pokemon.stats.defense)
        StatBar(statName = "특수공격", statValue = pokemon.stats.specialAttack)
        StatBar(statName = "특수방어", statValue = pokemon.stats.specialDefense)
        StatBar(statName = "스피드", statValue = pokemon.stats.speed)
        
        Spacer(modifier = Modifier.height(12.dp))
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(text = "${pokemon.weight} KG", color = textColor, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                Text(text = "몸무게", color = textColor.copy(alpha = 0.5f), fontSize = 10.sp)
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(text = "${pokemon.height} M", color = textColor, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                Text(text = "키", color = textColor.copy(alpha = 0.5f), fontSize = 10.sp)
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(text = "${pokemon.stats.total}", color = textColor, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                Text(text = "총합", color = textColor.copy(alpha = 0.5f), fontSize = 10.sp)
            }
        }
    }
}
