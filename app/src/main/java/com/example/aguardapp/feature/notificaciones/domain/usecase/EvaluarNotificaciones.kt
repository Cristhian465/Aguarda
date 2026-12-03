package com.example.aguardapp.feature.notificaciones.domain.usecase

import kotlin.math.roundToInt
import com.example.aguardapp.feature.notificaciones.domain.model.EstadoNotificaciones
import com.example.aguardapp.feature.notificaciones.domain.model.Notificacion
import com.example.aguardapp.feature.notificaciones.domain.model.ResultadoRevision
import com.example.aguardapp.feature.notificaciones.domain.model.Revision
import com.example.aguardapp.feature.notificaciones.domain.model.TipoNotificacion

const val NIVEL_BAJO = 20.0
const val HORA_RECORDAR_RACHA = 19

fun evaluarNotificaciones(revision: Revision, estado: EstadoNotificaciones): ResultadoRevision {
    val avisos = mutableListOf<Notificacion>()
    var nuevo = estado
    val hoy = revision.ahora.date
    val porcentaje = revision.porcentaje

    if (porcentaje != null) {
        val anterior = estado.ultimoPorcentaje
        val yaPasoLaHora = revision.horaLlenado != null && revision.ahora.time >= revision.horaLlenado
        val subiendo = anterior != null && porcentaje > anterior
        if (subiendo && !estado.subiendo && yaPasoLaHora) {
            avisos += Notificacion(TipoNotificacion.AGUA_REGRESO, "Volvió el agua", "Tu tanque está subiendo: va en ${porcentaje.roundToInt()} %.")
        }
        val estaBajo = porcentaje <= NIVEL_BAJO
        if (estaBajo && !estado.bajoAvisado) {
            avisos += Notificacion(TipoNotificacion.TANQUE_BAJO, "Tu tanque está al ${porcentaje.roundToInt()} %", "Queda poca agua: cuida el consumo hasta el próximo llenado.")
        }
        nuevo = nuevo.copy(ultimoPorcentaje = porcentaje, bajoAvisado = estaBajo, subiendo = subiendo)
    }

    revision.aviso?.let { aviso ->
        if (estado.ultimoAvisoId != null && aviso.id != estado.ultimoAvisoId) {
            avisos += Notificacion(TipoNotificacion.NUEVO_AVISO, "Nuevo aviso · ${aviso.fuente}", aviso.titulo)
        }
        nuevo = nuevo.copy(ultimoAvisoId = aviso.id)
    }

    val racha = revision.racha
    if (racha.dias > 0 && !racha.cumplidaHoy && revision.ahora.hour >= HORA_RECORDAR_RACHA && estado.rachaRecordadaEl != hoy) {
        val dias = if (racha.dias == 1) "1 día" else "${racha.dias} días"
        avisos += Notificacion(TipoNotificacion.RACHA, "No pierdas tu racha de $dias", "Marca hoy al menos un reto de ahorro para continuarla.")
        nuevo = nuevo.copy(rachaRecordadaEl = hoy)
    }

    return ResultadoRevision(avisos, nuevo)
}
