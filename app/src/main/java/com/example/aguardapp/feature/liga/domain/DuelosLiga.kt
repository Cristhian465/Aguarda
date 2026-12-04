package com.example.aguardapp.feature.liga.domain

import kotlinx.datetime.LocalDate

data class Duelo(val local: FilaRanking, val visitante: FilaRanking) {
    val ganador: FilaRanking?
        get() {
            val puntosLocal = local.puntaje ?: return null
            val puntosVisitante = visitante.puntaje ?: return null
            return when {
                puntosLocal > puntosVisitante -> local
                puntosVisitante > puntosLocal -> visitante
                else -> null
            }
        }
}

fun duelosDelMes(filas: List<FilaRanking>, mes: LocalDate): List<Duelo> {
    val compiten = filas.filter { it.puntaje != null }.sortedBy { it.ubigeo }
    if (compiten.size < 2) return emptyList()
    val turno = mes.year * MESES_POR_ANIO + mes.monthNumber
    val fijo = compiten.first()
    val resto = compiten.drop(1)
    val giro = Math.floorMod(turno, resto.size)
    val rotados = listOf(fijo) + resto.drop(giro) + resto.take(giro)
    return rotados.chunked(2).filter { it.size == 2 }.map { (local, visitante) -> Duelo(local, visitante) }
}

private const val MESES_POR_ANIO = 12
