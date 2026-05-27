package com.example.pokedex.ui.detail.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pokedex.ui.theme.LocalIsDark

@Composable
fun StatBar(
    statName: String,
    statValue: Int,
    maxStat: Int = 255,
    modifier: Modifier = Modifier
) {
    val progress = (statValue.toFloat() / maxStat.toFloat()).coerceIn(0f, 1f)
    val color = when {
        statValue >= 130 -> Color(0xFF4CAF50) // 초록
        statValue >= 90 -> Color(0xFF8BC34A)  // 연두
        statValue >= 60 -> Color(0xFFFFEB3B)  // 노랑
        else -> Color(0xFFF44336)             // 빨강
    }

    val isDark = LocalIsDark.current
    val textColor = MaterialTheme.colorScheme.onSurface

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = statName,
            color = textColor.copy(alpha = 0.7f),
            fontSize = 12.sp,
            modifier = Modifier.width(60.dp)
        )
        Text(
            text = statValue.toString().padStart(3, '0'),
            color = textColor,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            modifier = Modifier.width(40.dp)
        )
        LinearProgressIndicator(
            progress = progress,
            modifier = Modifier
                .weight(1f)
                .height(8.dp)
                .clip(RoundedCornerShape(50)),
            color = color,
            trackColor = if (isDark) Color.White.copy(alpha = 0.1f) else Color.Black.copy(alpha = 0.05f)
        )
    }
}
