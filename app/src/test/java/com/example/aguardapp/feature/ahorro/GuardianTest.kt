package com.example.aguardapp.feature.ahorro

import com.example.aguardapp.feature.ahorro.data.Aporte
import com.example.aguardapp.feature.ahorro.domain.*
import com.example.aguardapp.feature.ahorro.presentation.*
import kotlinx.datetime.LocalDate
import org.junit.Assert.*
import org.junit.Test

class GuardianTest {
    private val hoy = LocalDate.parse("2026-11-23")

    private fun tablero(filas: List<Aporte> = emptyList()) =
        Tablero("individual", hoy, ContextoGuardian(), filas, emptyList(), "ana")

    private fun fila(m: Mision, miembro: String = "ana", fecha: LocalDate = hoy) =
        Aporte(
            "individual",
            "${m.name}/${periodo(fecha,m.frecuencia)}/${if(m.compartida)"hogar" else miembro}",
            m.name,
            fecha.toString(),
            miembro,
            true,
            true,
            1,
            false,
        )

    @Test
    fun rutasSinDatosYDeficit() {
        val basicas = misiones(hoy, ContextoGuardian()).map { it.mision }
        assertFalse(Mision.RECIBO in basicas)
        assertFalse(Mision.RESERVA in basicas)
        assertTrue(
            basicas.filter { it.frecuencia == Frecuencia.DIARIA }.map { it.ruta }.toSet().size == 2
        )
        val recomendadas = misiones(hoy, ContextoGuardian("50 L", 30, alerta = true))
        assertEquals(Mision.RECORTES, recomendadas.first().mision)
        assertTrue(recomendadas.any { it.mision == Mision.FUGA })
    }

    @Test
    fun curvaYDemo() {
        assertEquals(listOf(0L, 550L, 1800L, 6175L), listOf(1, 5, 10, 20).map(::umbral))
        assertEquals(4, nivelGuardian(500))
        assertEquals(1, etapa(nivelGuardian(500L + Mision.GRIFO.xp + Mision.RESERVA.xp)))
    }

    @Test
    fun periodosEnCambioDeAnio() {
        assertEquals("2026-12-28", periodo(LocalDate.parse("2027-01-01"), Frecuencia.SEMANAL))
        assertEquals("2027-01-01", periodo(LocalDate.parse("2027-01-31"), Frecuencia.MENSUAL))
    }

    @Test
    fun hogarYParticipacion() {
        val ana = tablero()
        val otro = ana.copy(miembro = "otro")
        assertNotEquals(ana.clave(Mision.GRIFO), otro.clave(Mision.GRIFO))
        assertEquals(ana.clave(Mision.PLAN), otro.clave(Mision.PLAN))
        assertEquals(50L, tablero(listOf(fila(Mision.GRIFO), fila(Mision.RESERVA, "otro"))).xp)
    }

    @Test
    fun correccionYCalendario() {
        val a = fila(Mision.GRIFO)
        assertEquals(0L, tablero(listOf(a.copy(activo = false))).xp)
        val historial =
            tablero(listOf(a, fila(Mision.DUCHA, fecha = LocalDate.parse("2026-11-22"))))
        assertEquals(2, historial.racha)
        assertEquals(2, mejorRacha(historial.dias))
        assertEquals("2026-11-22", logros(historial).first().obtenido)
    }

    @Test
    fun metaFamiliarCuentaSoloDiarias() {
        val t = tablero(listOf(fila(Mision.GRIFO), fila(Mision.GRIFO, "otro"), fila(Mision.PLAN)))
        assertEquals(2 to 10, t.progreso(Mision.FAMILIA))
    }
}
