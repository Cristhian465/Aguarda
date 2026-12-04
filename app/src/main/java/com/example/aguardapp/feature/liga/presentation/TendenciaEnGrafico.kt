package com.example.aguardapp.feature.liga.presentation

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt
import com.example.aguardapp.core.ui.theme.Agua
import com.example.aguardapp.core.ui.theme.FuenteTexto
import com.example.aguardapp.core.ui.theme.Tinta
import com.example.aguardapp.core.ui.theme.TintaSuave
import com.example.aguardapp.feature.liga.domain.TendenciaLitros

@Composable
internal fun BarraProyectada(litros: Double, maximo: Double, modifier: Modifier) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Bottom) {
        Text("~${litros.roundToInt()}", fontFamily = FuenteTexto, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TintaSuave)
        Box(
            Modifier.fillMaxWidth()
                .height(ALTO_DE_LAS_BARRAS * alturaRelativa(litros, maximo))
                .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                .background(Agua.copy(alpha = 0.35f))
        )
    }
}

@Composable
internal fun LineaDeTendencia(tendencia: TendenciaLitros, maximo: Double, columnas: Int, modifier: Modifier) {
    Canvas(modifier) {
        val separacion = SEPARACION.toPx()
        val ancho = (size.width - separacion * (columnas - 1)) / columnas
        val alto = ALTO_DE_LAS_BARRAS.toPx()
        fun punto(semana: Int): Offset {
            val valor = if (semana == columnas - 1) tendencia.proyeccion else tendencia.valorEn(semana.toDouble())
            return Offset(semana * (ancho + separacion) + ancho / 2, size.height - alto * alturaRelativa(valor, maximo))
        }
        drawLine(
            color = Tinta,
            start = punto(0),
            end = punto(columnas - 1),
            strokeWidth = 2.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(8.dp.toPx(), 6.dp.toPx()))
        )
    }
}
