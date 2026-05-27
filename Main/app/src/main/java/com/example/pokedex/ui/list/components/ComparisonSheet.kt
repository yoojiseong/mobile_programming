package com.example.pokedex.ui.list.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.pokedex.data.model.Pokemon
import com.example.pokedex.ui.theme.LocalIsDark

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ComparisonSheet(
    pokemon1: Pokemon,
    pokemon2: Pokemon,
    onDismiss: () -> Unit,
    onReset: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val isDark = LocalIsDark.current
    val backgroundColor by animateColorAsState(
        targetValue = MaterialTheme.colorScheme.surface,
        animationSpec = tween(400)
    )
    val textColor by animateColorAsState(
        targetValue = MaterialTheme.colorScheme.onSurface,
        animationSpec = tween(400)
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = backgroundColor,
        dragHandle = { BottomSheetDefaults.DragHandle(color = textColor.copy(alpha = 0.5f)) }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 헤더 영역
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 포켓몬 1
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    AsyncImage(
                        model = ImageRequest.Builder(LocalContext.current)
                            .data(pokemon1.imageUrl)
                            .crossfade(true)
                            .build(),
                        contentDescription = pokemon1.name,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(80.dp)
                    )
                    Text(
                        text = pokemon1.name,
                        color = textColor,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }

                Text(
                    text = "VS",
                    color = textColor.copy(alpha = 0.5f),
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp
                )

                // 포켓몬 2
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    AsyncImage(
                        model = ImageRequest.Builder(LocalContext.current)
                            .data(pokemon2.imageUrl)
                            .crossfade(true)
                            .build(),
                        contentDescription = pokemon2.name,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(80.dp)
                    )
                    Text(
                        text = pokemon2.name,
                        color = textColor,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }
            }

            // 스탯 비교 영역
            MirroredStatBar("HP", pokemon1.stats.hp, pokemon2.stats.hp)
            MirroredStatBar("공격", pokemon1.stats.attack, pokemon2.stats.attack)
            MirroredStatBar("방어", pokemon1.stats.defense, pokemon2.stats.defense)
            MirroredStatBar("특공", pokemon1.stats.specialAttack, pokemon2.stats.specialAttack)
            MirroredStatBar("특방", pokemon1.stats.specialDefense, pokemon2.stats.specialDefense)
            MirroredStatBar("스피드", pokemon1.stats.speed, pokemon2.stats.speed)

            Spacer(modifier = Modifier.height(16.dp))

            // 총합 비교
            val total1 = pokemon1.stats.total
            val total2 = pokemon2.stats.total
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = total1.toString(),
                    color = if (total1 >= total2) Color(0xFFFBBF24) else textColor,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp
                )
                Text(
                    text = "총합",
                    color = textColor.copy(alpha = 0.7f),
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
                Text(
                    text = total2.toString(),
                    color = if (total2 >= total1) Color(0xFFFBBF24) else textColor,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            // 하단 버튼
            TextButton(onClick = onReset) {
                Text("다시 선택", color = MaterialTheme.colorScheme.primary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
