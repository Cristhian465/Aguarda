package com.example.aguardapp.core.ui.componentes

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

val SalidaSuave = CubicBezierEasing(0.23f, 1f, 0.32f, 1f)

fun Modifier.escalaAlPresionar(fuente: InteractionSource): Modifier = composed {
    val presionado by fuente.collectIsPressedAsState()
    val escala by animateFloatAsState(
        if (presionado) 0.97f else 1f,
        tween(if (presionado) 120 else 200, easing = SalidaSuave),
        label = "presion"
    )
    graphicsLayer { scaleX = escala; scaleY = escala }
}

fun Modifier.entradaEscalonada(indice: Int, animar: Boolean): Modifier = composed {
    val avance = remember { Animatable(if (animar) 0f else 1f) }
    LaunchedEffect(Unit) {
        if (avance.value < 1f) {
            delay(PAUSAS.getOrElse(indice) { PAUSAS.last() + (indice - PAUSAS.lastIndex) * 30L })
            avance.animateTo(1f, tween(320, easing = SalidaSuave))
        }
    }
    graphicsLayer {
        alpha = avance.value
        translationY = (1f - avance.value) * 14.dp.toPx()
    }
}

private val PAUSAS = listOf(0L, 45L, 85L, 120L, 150L, 175L, 195L, 215L)
