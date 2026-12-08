package com.example.aguardapp.core.navigation

import com.example.aguardapp.feature.notificaciones.domain.model.TipoNotificacion

fun rutaDeNotificacion(tipo: TipoNotificacion, mensaje: String): String? = when (tipo) {
    TipoNotificacion.AGUA_REGRESO, TipoNotificacion.TANQUE_BAJO -> Rutas.MI_DEPOSITO
    TipoNotificacion.NUEVO_AVISO -> Rutas.cortesEnAviso(mensaje)
    TipoNotificacion.RACHA -> null
}
