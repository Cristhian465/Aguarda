package com.example.aguardapp.feature.notificaciones.domain.usecase

import kotlin.coroutines.cancellation.CancellationException
import kotlinx.datetime.LocalDateTime
import com.example.aguardapp.feature.notificaciones.domain.model.AvisoReciente
import com.example.aguardapp.feature.notificaciones.domain.model.Revision
import com.example.aguardapp.feature.notificaciones.domain.repository.BandejaNotificaciones
import com.example.aguardapp.feature.notificaciones.domain.repository.EstadoNotificacionesRepository
import com.example.aguardapp.feature.notificaciones.domain.repository.FuentesNotificaciones
import com.example.aguardapp.feature.notificaciones.domain.repository.Notificador

class RevisarNotificaciones(
    private val fuentes: FuentesNotificaciones,
    private val estados: EstadoNotificacionesRepository,
    private val notificador: Notificador,
    private val bandeja: BandejaNotificaciones,
    private val ahora: () -> LocalDateTime
) {
    suspend operator fun invoke() = revisar(obtener { fuentes.nivelActual() }, obtener { fuentes.avisoMasReciente() })

    suspend fun soloNivelDelDeposito() = revisar(obtener { fuentes.nivelDeposito() }, aviso = null)

    private suspend fun revisar(porcentaje: Double?, aviso: AvisoReciente?) {
        val momento = ahora()
        val revision = Revision(
            porcentaje = porcentaje,
            aviso = aviso,
            racha = fuentes.racha(momento.date),
            horaLlenado = obtener { fuentes.horaLlenado() },
            ahora = momento
        )
        val resultado = evaluarNotificaciones(revision, estados.leer())
        resultado.notificaciones.forEach { notificacion ->
            notificador.mostrar(notificacion)
            obtener { bandeja.guardar(notificacion, momento) }
        }
        estados.guardar(resultado.estado)
    }

    private suspend fun <T> obtener(consulta: suspend () -> T?): T? =
        try {
            consulta()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            null
        }
}
