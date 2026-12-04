package com.example.aguardapp.feature.liga

import kotlinx.datetime.LocalDate
import com.example.aguardapp.feature.liga.domain.mesDeLaLiga
import com.example.aguardapp.feature.liga.domain.nombreDelMes
import org.junit.Assert.assertEquals
import org.junit.Test

class PeriodoLigaTest {
    @Test
    fun elMesLoDecideElLunesDeLaSemana() {
        assertEquals(LocalDate(2026, 11, 1), mesDeLaLiga(LocalDate(2026, 12, 1)))
        assertEquals(LocalDate(2026, 11, 1), mesDeLaLiga(LocalDate(2026, 12, 6)))
        assertEquals(LocalDate(2026, 12, 1), mesDeLaLiga(LocalDate(2026, 12, 7)))
    }

    @Test
    fun unDiaCualquieraCaeEnSuMes() {
        assertEquals(LocalDate(2026, 11, 1), mesDeLaLiga(LocalDate(2026, 11, 18)))
        assertEquals(LocalDate(2027, 1, 1), mesDeLaLiga(LocalDate(2027, 1, 6)))
    }

    @Test
    fun nombreDelMesEnEspanol() {
        assertEquals("noviembre", nombreDelMes(LocalDate(2026, 11, 1)))
        assertEquals("enero", nombreDelMes(LocalDate(2027, 1, 1)))
    }
}
