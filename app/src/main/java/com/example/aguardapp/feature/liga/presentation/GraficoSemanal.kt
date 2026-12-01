package com.example.aguardapp.feature.liga.presentation

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlinx.datetime.LocalDate
import com.example.aguardapp.core.ui.theme.Agua
import com.example.aguardapp.core.ui.theme.AguaMedia
import com.example.aguardapp.core.ui.theme.Coral
import com.example.aguardapp.core.ui.theme.FuenteTexto
import com.example.aguardapp.core.ui.theme.Tinta
import com.example.aguardapp.core.ui.theme.TintaSuave
import com.example.aguardapp.feature.deposito.presentation.componentes.TarjetaBlanca
import com.example.aguardapp.feature.liga.domain.LitrosSemana
import com.example.aguardapp.feature.liga.domain.SEMANAS_MINIMAS_TENDENCIA
import com.example.aguardapp.feature.liga.domain.TendenciaLitros
import com.example.aguardapp.feature.liga.domain.tendenciaDe

private val ALTO_DE_LAS_BARRAS = 120.dp
private val ALTO_DE_LA_CIFRA = 20.dp
private val SEPARACION = 8.dp
private const val CAMBIO_ESTABLE = 1.0
private const val R2_CLARA = 0.7
private const val R2_MODERADA = 0.4
private val MESES = listOf("ene", "feb", "mar", "abr", "may", "jun", "jul", "ago", "sep", "oct", "nov", "dic")

@Composable
fun TarjetaHistorial(historial: List<LitrosSemana>, lineaBase: Double?) {
    TarjetaBlanca {
        Titulo("Tus litros por semana")
        if (historial.none { it.litrosPorPersonaDia != null }) {
            Detalle("Aquí verás cuántos litros por persona gastas cada semana, apenas tengas tu primera medición.")
        } else {
            val tendencia = remember(historial) { tendenciaDe(historial) }
            Detalle(
                if (lineaBase != null) "Litros por persona al día. La línea roja es tu consumo habitual."
                else "Litros por persona al día."
            )
            BarrasSemanales(historial, lineaBase, tendencia)
            Detalle(tendencia?.let { textoDeTendencia(it) } ?: textoSinTendencia(historial))
            tendencia?.let { Detalle(textoDelAjuste(it)) }
        }
    }
}

@Composable
private fun BarrasSemanales(historial: List<LitrosSemana>, lineaBase: Double?, tendencia: TendenciaLitros?) {
    val extremos = tendencia?.let { listOf(it.valorEn(0.0), it.proyeccion) }.orEmpty()
    val maximo = maximoDelGrafico(historial, lineaBase, extremos)
    val columnas = historial.size + if (tendencia != null) 1 else 0
    Column(Modifier.padding(top = 8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Box(Modifier.fillMaxWidth().height(ALTO_DE_LAS_BARRAS + ALTO_DE_LA_CIFRA)) {
            Row(
                Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(SEPARACION),
                verticalAlignment = Alignment.Bottom
            ) {
                historial.forEachIndexed { indice, semana ->
                    BarraDeLaSemana(semana.litrosPorPersonaDia, maximo, indice == historial.lastIndex, Modifier.weight(1f))
                }
                tendencia?.let { BarraProyectada(it.proyeccion, maximo, Modifier.weight(1f)) }
            }
            tendencia?.let { LineaDeTendencia(it, maximo, columnas, Modifier.matchParentSize()) }
            lineaBase?.let {
                Box(
                    Modifier.align(Alignment.BottomStart)
                        .padding(bottom = ALTO_DE_LAS_BARRAS * alturaRelativa(it, maximo))
                        .fillMaxWidth()
                        .height(2.dp)
                        .background(Coral)
                )
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(SEPARACION)) {
            historial.forEachIndexed { indice, semana ->
                Etiqueta(etiquetaDeSemana(semana.lunes, indice == historial.lastIndex), Modifier.weight(1f))
            }
            if (tendencia != null) Etiqueta("Próx.", Modifier.weight(1f))
        }
    }
}

@Composable
private fun BarraDeLaSemana(litros: Double?, maximo: Double, esActual: Boolean, modifier: Modifier) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Bottom) {
        Text(
            litros?.let { "${it.roundToInt()}" } ?: "–",
            fontFamily = FuenteTexto, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = if (esActual) Tinta else TintaSuave
        )
        if (litros != null) {
            Box(
                Modifier.fillMaxWidth()
                    .height(ALTO_DE_LAS_BARRAS * alturaRelativa(litros, maximo))
                    .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                    .background(if (esActual) AguaMedia else Agua)
            )
        }
    }
}

@Composable
private fun Etiqueta(texto: String, modifier: Modifier) {
    Text(texto, modifier, fontFamily = FuenteTexto, fontSize = 11.sp, color = TintaSuave, textAlign = TextAlign.Center)
}

@Composable
private fun BarraProyectada(litros: Double, maximo: Double, modifier: Modifier) {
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
private fun LineaDeTendencia(tendencia: TendenciaLitros, maximo: Double, columnas: Int, modifier: Modifier) {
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

internal fun textoDeTendencia(tendencia: TendenciaLitros): String {
    val cambio = abs(tendencia.pendiente).roundToInt()
    val rumbo = when {
        abs(tendencia.pendiente) < CAMBIO_ESTABLE -> "Tu consumo se mantiene estable."
        tendencia.pendiente < 0 -> "Vas bajando unos $cambio L por semana."
        else -> "Vas subiendo unos $cambio L por semana."
    }
    return "$rumbo La línea punteada es tu tendencia: si sigues así, la próxima semana usarías unos " +
        "${tendencia.proyeccion.roundToInt()} L por persona al día."
}

internal fun textoDelAjuste(tendencia: TendenciaLitros): String {
    val confianza = when {
        tendencia.r2 >= R2_CLARA -> "la tendencia es clara"
        tendencia.r2 >= R2_MODERADA -> "la tendencia es moderada"
        else -> "la tendencia es débil, tus semanas varían mucho"
    }
    val r2 = String.format(Locale.ROOT, "%.2f", tendencia.r2)
    return "Regresión lineal con ${tendencia.semanasUsadas} semanas, R² = $r2: $confianza."
}

internal fun textoSinTendencia(historial: List<LitrosSemana>): String {
    val faltan = SEMANAS_MINIMAS_TENDENCIA - historial.count { it.litrosPorPersonaDia != null }
    return if (faltan == 1) "Con 1 semana medida más verás tu tendencia y la proyección de la próxima semana."
    else "Con $faltan semanas medidas más verás tu tendencia y la proyección de la próxima semana."
}

internal fun maximoDelGrafico(historial: List<LitrosSemana>, lineaBase: Double?, extras: List<Double> = emptyList()): Double =
    (historial.mapNotNull { it.litrosPorPersonaDia } + listOfNotNull(lineaBase) + extras).maxOrNull()?.coerceAtLeast(1.0) ?: 1.0

internal fun alturaRelativa(litros: Double, maximo: Double): Float =
    (litros / maximo).coerceIn(0.0, 1.0).toFloat()

internal fun etiquetaDeSemana(lunes: LocalDate, esActual: Boolean): String =
    if (esActual) "Esta" else "${lunes.dayOfMonth} ${MESES[lunes.monthNumber - 1]}"
