package com.example.aguardapp.feature.ahorro.presentation

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.dp
import com.example.aguardapp.feature.ahorro.domain.rangos
import kotlin.math.exp
import kotlin.math.sin

@Composable
internal fun PaisajeGuardian(
    xp: Long,
    etapa: Int,
    gesto: String,
    modifier: Modifier = Modifier.fillMaxWidth().height(200.dp),
) {
    val altura =
        animateFloatAsState(
            (18 + 46 * (1 - exp(-xp / 1150.0))).toFloat(),
            tween(1100),
            label = "Agua virtual",
        )
    val ola =
        rememberInfiniteTransition(label = "Superficie")
            .animateFloat(
                0f,
                6.283f,
                infiniteRepeatable(tween(4800, easing = LinearEasing)),
                label = "Onda",
            )
    val vegetacion = animateFloatAsState(etapa.toFloat(), tween(900), label = "Vegetación")
    Canvas(
        modifier.semantics {
            contentDescription = "Represa virtual de Tacna. ${rangos[etapa]}. Gota $gesto."
        }
    ) {
        withTransform({ scale(size.width / 400f, size.height / 190f, Offset.Zero) }) {
            fun punto(x: Int, y: Int) = Offset(x.toFloat(), y.toFloat())
            fun silueta(color: Color, vararg puntos: Pair<Int, Int>) {
                val path =
                    Path().apply {
                        moveTo(puntos[0].first.toFloat(), puntos[0].second.toFloat())
                        puntos.drop(1).forEach { lineTo(it.first.toFloat(), it.second.toFloat()) }
                        close()
                    }
                drawPath(path, color)
            }
            drawRect(
                Brush.verticalGradient(listOf(Color(0xFF8FC7D6), Color(0xFFFFE5B8)), 0f, 145f),
                size = Size(400f, 190f),
            )
            drawCircle(Color(0xFFFFE4AD), 19f, punto(287, 33))
            silueta(
                Color(0xFF9CAFAE),
                0 to 88,
                65 to 47,
                101 to 64,
                165 to 19,
                202 to 52,
                239 to 34,
                296 to 72,
                350 to 48,
                400 to 75,
                400 to 150,
                0 to 150,
            )
            silueta(
                Color(0xFFE0D4BB),
                126 to 48,
                165 to 19,
                183 to 35,
                167 to 30,
                156 to 35,
                151 to 34,
            )
            silueta(
                Color(0xFFC39879),
                0 to 65,
                39 to 82,
                77 to 69,
                139 to 106,
                215 to 79,
                239 to 80,
                316 to 55,
                400 to 89,
                400 to 158,
                0 to 158,
            )
            silueta(
                Color(0xFFA9775C),
                0 to 89,
                69 to 96,
                118 to 116,
                190 to 102,
                235 to 105,
                324 to 78,
                400 to 99,
                400 to 190,
                0 to 190,
            )
            val y = 170f - altura.value
            val agua =
                Path().apply {
                    moveTo(0f, y)
                    for (x in 0..400 step 5) lineTo(
                        x.toFloat(),
                        y + sin(x * .055f + ola.value) * 1.2f,
                    )
                    lineTo(400f, 190f)
                    lineTo(0f, 190f)
                    close()
                }
            drawPath(
                agua,
                Brush.verticalGradient(listOf(Color(0xFF64C2CA), Color(0xFF1D5F82)), y, 190f),
            )
            repeat(12) { i ->
                val x = (i * 59 % 325).toFloat() + sin(ola.value + i) * 3
                val h = y + 6 + i * 4
                drawLine(
                    Color.White.copy(alpha = .35f),
                    Offset(x, h),
                    Offset(x + 12 + i % 4 * 3, h),
                    1f,
                )
            }
            silueta(Color(0xFFCEAB7E), 0 to 113, 43 to 126, 79 to 145, 57 to 161, 0 to 174)
            silueta(
                Color(0xFF816952),
                400 to 108,
                350 to 117,
                329 to 135,
                339 to 147,
                280 to 175,
                255 to 190,
                400 to 190,
            )
            silueta(
                Color(0xFF526C70),
                40 to 152,
                122 to 161,
                224 to 161,
                331 to 140,
                343 to 148,
                230 to 177,
                120 to 180,
                33 to 165,
            )
            silueta(
                Color(0xFFDFCEAA),
                40 to 149,
                124 to 158,
                225 to 158,
                331 to 137,
                335 to 141,
                227 to 164,
                123 to 165,
                37 to 155,
            )
            for (i in 0..6) {
                val x = 74 + i * 34
                val top = if (x < 155) 157 + (x - 74) / 18 else 163 - (x - 155) / 7
                drawLine(Color(0xFF91A09A), punto(x, top), punto(x - 3, top + 13), 3f)
            }
            repeat(1 + etapa * 5) { i ->
                val x = if (i % 2 == 0) 13 + i * 3 else 388 - i * 2
                val h = if (i % 2 == 0) 128 + i % 4 * 5 else 119 + i % 4 * 5
                val r = if (i == 0) 4f else (vegetacion.value - (i - 1) / 5).coerceIn(0f, 1f) * 6
                drawLine(Color(0xFF68533E), punto(x, h), Offset(x.toFloat(), h - r * 2), 2f)
                drawCircle(Color(0xFF417859), r, Offset(x.toFloat(), h - r * 2))
            }
            repeat(etapa) { i ->
                val x = 244 + i * 20
                val h = 100 - i * 4
                drawRect(Color(0xFFE7CFA3), punto(x, h), Size(13f, 9f))
                silueta(Color(0xFF576F73), x - 2 to h, x + 6 to h - 6, x + 15 to h)
            }
            val salto = if (gesto == "celebrando") 4f * sin(ola.value * 2) else sin(ola.value)
            translate(72f, 99f + salto) {
                val gota =
                    Path().apply {
                        moveTo(2f, -31f)
                        cubicTo(5f, -16f, 22f, -9f, 21f, 5f)
                        cubicTo(21f, 30f, -21f, 31f, -21f, 5f)
                        cubicTo(-21f, -8f, -7f, -17f, 2f, -31f)
                        close()
                    }
                drawOval(Color(0x44344958), Offset(-18f, 21f), Size(38f, 6f))
                drawPath(
                    gota,
                    Brush.linearGradient(
                        listOf(Color(0xFFA3F0EB), Color(0xFF178AA6)),
                        Offset(-12f, -18f),
                        Offset(16f, 16f),
                    ),
                )
                drawPath(gota, Color(0xFF205C71), style = Stroke(1.7f))
                for (x in listOf(-7, 7)) drawCircle(Color(0xFF17394E), 2f, punto(x, 2))
                if (gesto == "pensativa")
                    drawLine(Color(0xFF17394E), punto(4, -3), punto(10, -5), 1.5f)
                drawArc(
                    Color(0xFF17394E),
                    0f,
                    180f,
                    false,
                    Offset(-5f, 6f),
                    Size(10f, if (gesto == "celebrando" || gesto == "feliz") 9f else 4f),
                    style = Stroke(1.8f),
                )
                if (gesto == "orientando" || gesto == "motivando")
                    drawLine(Color(0xFF205C71), punto(18, 8), punto(29, -1), 3f)
                if (etapa >= 1) {
                    drawOval(Color(0xFF917044), Offset(-15f, -15f), Size(32f, 5f))
                    drawRect(Color(0xFFD8AD68), Offset(-9f, -21f), Size(18f, 8f))
                }
                if (etapa >= 2) drawCircle(Color(0xFFFFDE8D), 3f, punto(10, 15))
                if (etapa >= 3) drawLine(Color(0xFF1A536E), punto(-16, 11), punto(10, 19), 3f)
            }
        }
    }
}
