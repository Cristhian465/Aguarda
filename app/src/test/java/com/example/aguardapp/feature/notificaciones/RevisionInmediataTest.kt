package com.example.aguardapp.feature.notificaciones

import kotlinx.coroutines.flow.MutableStateFlow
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
import com.example.aguardapp.feature.notificaciones.domain.model.NotificacionRecibida
import com.example.aguardapp.feature.notificaciones.domain.model.TipoNotificacion
import com.example.aguardapp.feature.notificaciones.domain.repository.BandejaNotificaciones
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

    private class BandejaEnMemoria : BandejaNotificaciones {
        val lista = MutableStateFlow(emptyList<NotificacionRecibida>())
        override fun observar() = lista
        override suspend fun guardar(notificacion: Notificacion, recibidaEn: LocalDateTime) {
            lista.value = listOf(
                NotificacionRecibida(lista.value.size + 1L, notificacion.tipo, notificacion.titulo, notificacion.mensaje, recibidaEn, false)
            ) + lista.value
        }
        override suspend fun marcarLeida(id: Long) {
            lista.value = lista.value.map { if (it.id == id) it.copy(leida = true) else it }
        }
        override suspend fun marcarTodasLeidas() {
            lista.value = lista.value.map { it.copy(leida = true) }
        }
    }

    @Test
    fun laRevisionInmediataUsaSoloElNivelDelDepositoSinInternet() = runBlocking {
        val fuentes = FuentesFalsas(nivel = 100.0)
        val notificador = NotificadorFalso()
        val bandeja = BandejaEnMemoria()
        val revisar = RevisarNotificaciones(fuentes, EstadoEnMemoria(EstadoNotificaciones(ultimoPorcentaje = 10.0)), notificador, bandeja) {
            LocalDateTime(2026, 12, 3, 18, 0)
        }

        revisar.soloNivelDelDeposito()

        assertEquals(0, fuentes.consultasPorInternet)
        assertEquals(listOf(TipoNotificacion.AGUA_REGRESO), notificador.enviadas.map { it.tipo })
    }

    @Test
    fun cadaNotificacionRealQuedaEnLaBandejaSinLeerConSuFecha() = runBlocking {
        val momento = LocalDateTime(2026, 12, 3, 18, 0)
        val bandeja = BandejaEnMemoria()
        val revisar = RevisarNotificaciones(
            FuentesFalsas(nivel = 100.0),
            EstadoEnMemoria(EstadoNotificaciones(ultimoPorcentaje = 10.0)),
            NotificadorFalso(),
            bandeja
        ) { momento }

        revisar.soloNivelDelDeposito()

        val guardada = bandeja.lista.value.single()
        assertEquals(TipoNotificacion.AGUA_REGRESO, guardada.tipo)
        assertEquals(momento, guardada.recibidaEn)
        assertEquals(false, guardada.leida)
    }
}
