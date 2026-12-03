package com.example.aguardapp.feature.notificaciones.domain.repository

import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import com.example.aguardapp.feature.notificaciones.domain.model.AvisoReciente
import com.example.aguardapp.feature.notificaciones.domain.model.EstadoNotificaciones
import com.example.aguardapp.feature.notificaciones.domain.model.EstadoRacha
import com.example.aguardapp.feature.notificaciones.domain.model.Notificacion

interface FuentesNotificaciones {
    suspend fun nivelActual(): Double?

    suspend fun nivelDeposito(): Double?

    suspend fun avisoMasReciente(): AvisoReciente?

    fun racha(hoy: LocalDate): EstadoRacha

    suspend fun horaLlenado(): LocalTime?
}

interface EstadoNotificacionesRepository {
    fun leer(): EstadoNotificaciones

    fun guardar(estado: EstadoNotificaciones)
}

interface Notificador {
    fun mostrar(notificacion: Notificacion)
}
