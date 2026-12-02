package com.example.aguardapp.feature.liga.domain

const val SEMANAS_MINIMAS_TENDENCIA = 3

data class TendenciaLitros(
    val pendiente: Double,
    val intercepto: Double,
    val r2: Double,
    val semanasUsadas: Int,
    val proyeccion: Double
) {
    fun valorEn(semana: Double): Double = intercepto + pendiente * semana
}

fun tendenciaDe(historial: List<LitrosSemana>): TendenciaLitros? {
    val puntos = historial.mapIndexedNotNull { indice, semana -> semana.litrosPorPersonaDia?.let { indice.toDouble() to it } }
    if (puntos.size < SEMANAS_MINIMAS_TENDENCIA) return null
    val mediaX = puntos.sumOf { it.first } / puntos.size
    val mediaY = puntos.sumOf { it.second } / puntos.size
    val sxx = puntos.sumOf { (x, _) -> (x - mediaX) * (x - mediaX) }
    val sxy = puntos.sumOf { (x, y) -> (x - mediaX) * (y - mediaY) }
    val pendiente = sxy / sxx
    val intercepto = mediaY - pendiente * mediaX
    val sct = puntos.sumOf { (_, y) -> (y - mediaY) * (y - mediaY) }
    val sce = puntos.sumOf { (x, y) -> (y - (intercepto + pendiente * x)).let { it * it } }
    val r2 = if (sct == 0.0) 1.0 else (1 - sce / sct).coerceIn(0.0, 1.0)
    val proyeccion = (intercepto + pendiente * historial.size).coerceAtLeast(0.0)
    return TendenciaLitros(pendiente, intercepto, r2, puntos.size, proyeccion)
}
