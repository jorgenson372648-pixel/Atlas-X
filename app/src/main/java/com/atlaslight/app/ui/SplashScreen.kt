package com.atlaslight.app.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun SplashScreen(onFinished: () -> Unit) {
    val letters = "Atlas X".toList()

    val offsets = remember { letters.map { Animatable(120f) } }
    val alphas = remember { letters.map { Animatable(0f) } }

    LaunchedEffect(Unit) {
        letters.indices.forEach { i ->
            launch {
                delay(i * 100L)
                offsets[i].animateTo(
                    targetValue = 0f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessLow
                    )
                )
            }
            launch {
                delay(i * 100L)
                alphas[i].animateTo(
                    targetValue = 1f,
                    animationSpec = tween(500)
                )
            }
        }
        delay(2200)
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0D0D12)),
        contentAlignment = Alignment.Center
    ) {
        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            letters.forEachIndexed { index, char ->
                Text(
                    text = char.toString(),
                    color = Color(0xFFE8D0D6),
                    fontSize = 48.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 3.sp,
                    modifier = Modifier
                        .offset(y = offsets[index].value.dp)
                        .alpha(alphas[index].value)
                )
            }
        }
    }
}