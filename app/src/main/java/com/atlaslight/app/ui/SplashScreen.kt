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
    val offsets = remember { letters.map { Animatable(100f) } }
    val alphas = remember { letters.map { Animatable(0f) } }
    var animationDone by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        letters.indices.forEach { i ->
            launch {
                delay(i * 90L)
                offsets[i].animateTo(0f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow))
            }
            launch {
                delay(i * 90L)
                alphas[i].animateTo(1f, tween(450))
            }
        }
        delay(1800)
        animationDone = true
        // Держим статичное название ещё немного
        delay(800)
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0D0D12)),
        contentAlignment = Alignment.Center
    ) {
        Row {
            letters.forEachIndexed { index, char ->
                Text(
                    text = char.toString(),
                    color = Color(0xFFE8D0D6),
                    fontSize = 46.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 3.sp,
                    modifier = Modifier
                        .offset(y = if (animationDone) 0.dp else offsets[index].value.dp)
                        .alpha(if (animationDone) 1f else alphas[index].value)
                )
            }
        }
    }
}