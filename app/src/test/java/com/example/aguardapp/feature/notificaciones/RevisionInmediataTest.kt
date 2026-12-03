package com.example.aguardapp.feature.notificaciones

import kotlinx.coroutines.runBlocking
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import org.junit.Assert.assertEquals
import org.junit.Test
import com.example.aguardapp.feature.notificaciones.domain.model.AvisoReciente
import com.example.aguardapp.feature.notificaciones.domain.model.EstadoNotificaciones
import com.example.aguardapp.feature.notificaciones.domain.model.EstadoRacha
import com.example.aguardapp.feature.notificaciones.domain.model.Notificacion
import com.example.aguardapp.feature.notificaciones.domain.model.TipoNotificacion
import com.example.aguardapp.feature.notificaciones.domain.repository.EstadoNotificacionesRepository
import com.example.aguardapp.feature.notificaciones.domain.repository.FuentesNotificaciones
import com.example.aguardapp.feature.notificaciones.domain.repository.Notificador
import com.example.aguardapp.feature.notificaciones.domain.usecase.RevisarNotificaciones

class RevisionInmediataTest {
    private class FuentesFalsas(private val nivel: Double) : FuentesNotificaciones {
        var consultasPorInternet = 0
        override suspend fun nivelActual(): Double? { consultasPorInternet++; return nivel }
        override suspend fun nivelDeposito(): Double? = nivel
        override suspend fun avisoMasReciente(): AvisoReciente? { consultasPorInternet++; return null }
        override fun racha(hoy: LocalDate) = EstadoRacha(0, cumplidaHoy = false)
        override suspend fun horaLlenado() = LocalTime(6, 0)
    }

    private class EstadoEnMemoria(var estado: EstadoNotificaciones) : EstadoNotificacionesRepository {
        override fun leer() = estado
        override fun guardar(estado: EstadoNotificaciones) { this.estado = estado }
    }

    private class NotificadorFalso : Notificador {
        val enviadas = mutableListOf<Notificacion>()
        override fun mostrar(notificacion: Notificacion) { enviadas += notificacion }
    }

    @Test
    fun laRevisionInmediataUsaSoloElNivelDelDepositoSinInternet() = runBlocking {
        val fuentes = FuentesFalsas(nivel = 100.0)
        val notificador = NotificadorFalso()
        val revisar = RevisarNotificaciones(fuentes, EstadoEnMemoria(EstadoNotificaciones(ultimoPorcentaje = 10.0)), notificador) {
            LocalDateTime(2026, 12, 3, 18, 0)
        }

        revisar.soloNivelDelDeposito()

        assertEquals(0, fuentes.consultasPorInternet)
        assertEquals(listOf(TipoNotificacion.AGUA_REGRESO), notificador.enviadas.map { it.tipo })
    }
}
