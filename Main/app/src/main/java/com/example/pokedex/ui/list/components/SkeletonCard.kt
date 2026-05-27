package com.example.pokedex.ui.list.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.pokedex.ui.theme.LocalIsDark

@Composable
fun SkeletonCard(modifier: Modifier = Modifier) {
    val infiniteTransition = rememberInfiniteTransition(label = "shimmer")
    val isDark = LocalIsDark.current
    val translateAnim by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = 1000,
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer"
    )

    val shimmerColors = if (isDark) {
        listOf(
            Color.White.copy(alpha = 0.05f),
            Color.White.copy(alpha = 0.15f),
            Color.White.copy(alpha = 0.05f),
        )
    } else {
        listOf(
            Color.Black.copy(alpha = 0.05f),
            Color.Black.copy(alpha = 0.15f),
            Color.Black.copy(alpha = 0.05f),
        )
    }

    val brush = Brush.linearGradient(
        colors = shimmerColors,
        start = Offset.Zero,
        end = Offset(x = translateAnim, y = translateAnim)
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                color = if (isDark) Color.White.copy(alpha = 0.08f) else Color.Black.copy(alpha = 0.06f),
                shape = RoundedCornerShape(20.dp)
            ),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.End)
                    .width(30.dp)
                    .height(14.dp)
                    .background(brush, RoundedCornerShape(4.dp))
            )
            
            Box(
                modifier = Modifier
                    .padding(8.dp)
                    .size(100.dp)
                    .background(brush, RoundedCornerShape(50.dp))
            )

            Box(
                modifier = Modifier
                    .padding(bottom = 8.dp)
                    .width(80.dp)
                    .height(20.dp)
                    .background(brush, RoundedCornerShape(4.dp))
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Spacer(modifier = Modifier.weight(1f))
                Box(
                    modifier = Modifier
                        .width(40.dp)
                        .height(24.dp)
                        .background(brush, RoundedCornerShape(50))
                )
                Box(
                    modifier = Modifier
                        .width(40.dp)
                        .height(24.dp)
                        .background(brush, RoundedCornerShape(50))
                )
                Spacer(modifier = Modifier.weight(1f))
            }
        }
    }
}
