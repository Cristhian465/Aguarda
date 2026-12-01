package com.example.aguardapp.feature.liga.presentation

import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt
import com.example.aguardapp.feature.liga.domain.LitrosSemana
import com.example.aguardapp.feature.liga.domain.SEMANAS_MINIMAS_TENDENCIA
import com.example.aguardapp.feature.liga.domain.TendenciaLitros

private const val CAMBIO_ESTABLE = 1.0
private const val R2_CLARA = 0.7
private const val R2_MODERADA = 0.4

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
