package com.example.aguardapp.feature.notificaciones.domain.model

import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime

enum class TipoNotificacion { AGUA_REGRESO, TANQUE_BAJO, NUEVO_AVISO, RACHA }

data class Notificacion(val tipo: TipoNotificacion, val titulo: String, val mensaje: String)

data class AvisoReciente(val id: String, val titulo: String, val fuente: String)

data class EstadoRacha(val dias: Int, val cumplidaHoy: Boolean)

data class Revision(
    val porcentaje: Double?,
    val aviso: AvisoReciente?,
    val racha: EstadoRacha,
    val horaLlenado: LocalTime?,
    val ahora: LocalDateTime
)

data class EstadoNotificaciones(
    val ultimoPorcentaje: Double? = null,
    val bajoAvisado: Boolean = false,
    val subiendo: Boolean = false,
    val ultimoAvisoId: String? = null,
    val rachaRecordadaEl: LocalDate? = null
)

data class ResultadoRevision(val notificaciones: List<Notificacion>, val estado: EstadoNotificaciones)

data class NotificacionRecibida(
    val id: Long,
    val tipo: TipoNotificacion,
    val titulo: String,
    val mensaje: String,
    val recibidaEn: LocalDateTime,
    val leida: Boolean
)
