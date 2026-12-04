package com.example.aguardapp.feature.notificaciones

import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import com.example.aguardapp.feature.notificaciones.domain.model.AvisoReciente
import com.example.aguardapp.feature.notificaciones.domain.model.EstadoNotificaciones
import com.example.aguardapp.feature.notificaciones.domain.model.EstadoRacha
import com.example.aguardapp.feature.notificaciones.domain.model.Revision
import com.example.aguardapp.feature.notificaciones.domain.model.TipoNotificacion
import com.example.aguardapp.feature.notificaciones.domain.usecase.evaluarNotificaciones

class EvaluarNotificacionesTest {
    private val manana = LocalDateTime(2026, 11, 22, 9, 0)
    private val noche = LocalDateTime(2026, 11, 22, 20, 0)
    private val antesDelLlenado = LocalDateTime(2026, 11, 22, 18, 30)
    private val trasElLlenado = LocalDateTime(2026, 11, 22, 19, 30)
    private val sinRacha = EstadoRacha(0, cumplidaHoy = false)

    private fun revision(
        porcentaje: Double? = null,
        aviso: AvisoReciente? = null,
        racha: EstadoRacha = sinRacha,
        ahora: LocalDateTime = manana,
        horaLlenado: LocalTime? = LocalTime(19, 0)
    ) = Revision(porcentaje, aviso, racha, horaLlenado, ahora)

    private fun tipos(revision: Revision, estado: EstadoNotificaciones) =
        evaluarNotificaciones(revision, estado).notificaciones.map { it.tipo }

    @Test
    fun laPrimeraRevisionSoloGuardaElEstado() {
        val resultado = evaluarNotificaciones(revision(60.0, AvisoReciente("a1", "Corte", "EPS")), EstadoNotificaciones())
        assertTrue(resultado.notificaciones.isEmpty())
        assertEquals(60.0, resultado.estado.ultimoPorcentaje!!, 0.0)
        assertEquals("a1", resultado.estado.ultimoAvisoId)
    }

    @Test
    fun avisaQueVolvioElAguaSiElNivelSubeTrasLaHoraHabitual() {
        val antes = EstadoNotificaciones(ultimoPorcentaje = 30.0)
        val resultado = evaluarNotificaciones(revision(32.0, ahora = trasElLlenado), antes)
        assertEquals(listOf(TipoNotificacion.AGUA_REGRESO), resultado.notificaciones.map { it.tipo })
        assertEquals("Tu tanque está subiendo: va en 32 %.", resultado.notificaciones.single().mensaje)
    }

    @Test
    fun noAvisaRegresoSiElNivelNoSubeOEsAntesDeLaHora() {
        val antes = EstadoNotificaciones(ultimoPorcentaje = 30.0)
        assertTrue(tipos(revision(28.0, ahora = trasElLlenado), antes).isEmpty())
        assertTrue(tipos(revision(50.0, ahora = antesDelLlenado), antes).isEmpty())
        assertTrue(tipos(revision(50.0, ahora = trasElLlenado, horaLlenado = null), antes).isEmpty())
    }

    @Test
    fun avisaUnaVezPorLlenadoAunqueSigaSubiendo() {
        val primera = evaluarNotificaciones(revision(40.0, ahora = trasElLlenado), EstadoNotificaciones(ultimoPorcentaje = 30.0))
        assertTrue(tipos(revision(60.0, ahora = trasElLlenado), primera.estado).isEmpty())
    }

    @Test
    fun vuelveAAvisarEnElSiguienteLlenado() {
        val llenado = evaluarNotificaciones(revision(100.0, ahora = trasElLlenado), EstadoNotificaciones(ultimoPorcentaje = 30.0))
        val bajando = evaluarNotificaciones(revision(90.0, ahora = trasElLlenado), llenado.estado)
        assertEquals(listOf(TipoNotificacion.AGUA_REGRESO), tipos(revision(100.0, ahora = trasElLlenado), bajando.estado))
    }

    @Test
    fun avisaUnaVezCuandoElTanqueEstaAlVeinteOMenos() {
        val primera = evaluarNotificaciones(revision(20.0), EstadoNotificaciones())
        assertEquals(listOf(TipoNotificacion.TANQUE_BAJO), primera.notificaciones.map { it.tipo })
        assertTrue(tipos(revision(15.0), primera.estado).isEmpty())
    }

    @Test
    fun vuelveAAvisarTanqueBajoSoloSiAntesSubioDelVeinte() {
        val lleno = evaluarNotificaciones(revision(80.0), EstadoNotificaciones(ultimoPorcentaje = 15.0, bajoAvisado = true))
        assertEquals(listOf(TipoNotificacion.TANQUE_BAJO), tipos(revision(18.0), lleno.estado))
    }

    @Test
    fun avisaSoloLosAvisosNuevos() {
        val antes = EstadoNotificaciones(ultimoAvisoId = "a1")
        assertTrue(tipos(revision(aviso = AvisoReciente("a1", "Corte", "EPS")), antes).isEmpty())
        val nuevo = evaluarNotificaciones(revision(aviso = AvisoReciente("a2", "Mantenimiento", "EPS Tacna")), antes)
        assertEquals(listOf(TipoNotificacion.NUEVO_AVISO), nuevo.notificaciones.map { it.tipo })
        assertEquals("a2", nuevo.estado.ultimoAvisoId)
    }

    @Test
    fun recuerdaLaRachaUnaVezPorNocheSiNoSeCumplioHoy() {
        val enRiesgo = EstadoRacha(4, cumplidaHoy = false)
        val primera = evaluarNotificaciones(revision(racha = enRiesgo, ahora = noche), EstadoNotificaciones())
        assertEquals(listOf(TipoNotificacion.RACHA), primera.notificaciones.map { it.tipo })
        assertEquals(LocalDate(2026, 11, 22), primera.estado.rachaRecordadaEl)
        assertTrue(tipos(revision(racha = enRiesgo, ahora = noche), primera.estado).isEmpty())
    }

    @Test
    fun noRecuerdaLaRachaDeDiaNiSiYaSeCumplio() {
        assertTrue(tipos(revision(racha = EstadoRacha(4, false), ahora = manana), EstadoNotificaciones()).isEmpty())
        assertTrue(tipos(revision(racha = EstadoRacha(4, true), ahora = noche), EstadoNotificaciones()).isEmpty())
        assertTrue(tipos(revision(racha = EstadoRacha(0, false), ahora = noche), EstadoNotificaciones()).isEmpty())
    }
}
