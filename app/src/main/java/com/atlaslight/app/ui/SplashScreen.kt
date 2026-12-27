package com.atlaslight.app.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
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
    val offsets = remember { letters.map { Animatable(80f) } }
    val alphas = remember { letters.map { Animatable(0f) } }

    LaunchedEffect(Unit) {
        letters.indices.forEach { i ->
            launch {
                delay(i * 80L)
                offsets[i].animateTo(
                    targetValue = 0f,
                    animationSpec = spring(
                        dampingRatio = 0.6f,
                        stiffness = 200f
                    )
                )
            }
            launch {
                delay(i * 80L)
                alphas[i].animateTo(
                    targetValue = 1f,
                    animationSpec = tween(400)
                )
            }
        }
        delay(2000)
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
                    fontSize = 42.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 2.sp,
                    modifier = Modifier
                        .offset(y = offsets[index].value.dp)
                        .alpha(alphas[index].value)
                )
            }
        }
    }
}