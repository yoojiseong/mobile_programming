package com.example.pokedex.ui.list.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pokedex.ui.theme.LocalIsDark

@Composable
fun MirroredStatBar(
    statName: String,
    statValue1: Int,
    statValue2: Int,
    maxStat: Int = 255,
    modifier: Modifier = Modifier
) {
    val progress1 = (statValue1.toFloat() / maxStat.toFloat()).coerceIn(0f, 1f)
    val progress2 = (statValue2.toFloat() / maxStat.toFloat()).coerceIn(0f, 1f)

    val color1 = if (statValue1 > statValue2) Color(0xFFFBBF24) else Color(0xFF8BC34A)
    val color2 = if (statValue2 > statValue1) Color(0xFFFBBF24) else Color(0xFF8BC34A)
    val tieColor = Color(0xFF4CAF50)

    val finalColor1 = if (statValue1 == statValue2) tieColor else color1
    val finalColor2 = if (statValue1 == statValue2) tieColor else color2

    val isDark = LocalIsDark.current
    val textColor = MaterialTheme.colorScheme.onSurface
    val trackColor = if (isDark) Color.White.copy(alpha = 0.1f) else Color.Black.copy(alpha = 0.05f)

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // 좌측 게이지 (반전)
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.End
        ) {
            Text(
                text = statValue1.toString().padStart(3, '0'),
                color = textColor,
                fontWeight = if (statValue1 >= statValue2) FontWeight.Bold else FontWeight.Normal,
                fontSize = 12.sp,
                modifier = Modifier.padding(end = 8.dp)
            )
            LinearProgressIndicator(
                progress = progress1,
                modifier = Modifier
                    .weight(1f)
                    .height(8.dp)
                    .scale(scaleX = -1f, scaleY = 1f) // 반전
                    .clip(RoundedCornerShape(50)),
                color = finalColor1,
                trackColor = trackColor
            )
        }

        // 중앙 텍스트
        Text(
            text = statName,
            color = textColor.copy(alpha = 0.7f),
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 12.dp)
        )

        // 우측 게이지 (정방향)
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Start
        ) {
            LinearProgressIndicator(
                progress = progress2,
                modifier = Modifier
                    .weight(1f)
                    .height(8.dp)
                    .clip(RoundedCornerShape(50)),
                color = finalColor2,
                trackColor = trackColor
            )
            Text(
                text = statValue2.toString().padStart(3, '0'),
                color = textColor,
                fontWeight = if (statValue2 >= statValue1) FontWeight.Bold else FontWeight.Normal,
                fontSize = 12.sp,
                modifier = Modifier.padding(start = 8.dp)
            )
        }
    }
}
