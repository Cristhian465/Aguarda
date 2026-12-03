package com.example.aguardapp.feature.notificaciones.presentation

import androidx.lifecycle.ViewModel
import com.example.aguardapp.feature.notificaciones.data.PreferenciasNotificaciones
import com.example.aguardapp.feature.notificaciones.domain.model.Notificacion
import com.example.aguardapp.feature.notificaciones.domain.model.TipoNotificacion
import com.example.aguardapp.feature.notificaciones.domain.repository.Notificador

class NotificacionesViewModel(
    private val preferencias: PreferenciasNotificaciones,
    private val notificador: Notificador
) : ViewModel() {
    val permisoSolicitado: Boolean get() = preferencias.permisoSolicitado

    fun onPermisoSolicitado() {
        preferencias.permisoSolicitado = true
    }

    fun onProbar() {
        notificador.mostrar(
            Notificacion(
                TipoNotificacion.AGUA_REGRESO,
                "Así te avisará Aguarda",
                "Recibirás avisos cuando vuelva el agua, cuando tu tanque se llene o baje al 20 %, cuando salga un aviso nuevo y para continuar tu racha."
            )
        )
    }

    fun onProbar(tipo: TipoNotificacion) {
        notificador.mostrar(notificacionDePrueba(tipo))
    }
}

fun notificacionDePrueba(tipo: TipoNotificacion): Notificacion = when (tipo) {
    TipoNotificacion.AGUA_REGRESO -> Notificacion(tipo, "Volvió el agua", "Tu tanque se está llenando: va en 35 %.")
    TipoNotificacion.TANQUE_LLENO -> Notificacion(tipo, "Tanque lleno", "Tu tanque llegó al 97 %. Ya puedes cerrar la llave.")
    TipoNotificacion.TANQUE_BAJO -> Notificacion(tipo, "Tu tanque está al 20 %", "Queda poca agua: cuida el consumo hasta el próximo llenado.")
    TipoNotificacion.NUEVO_AVISO -> Notificacion(tipo, "Nuevo aviso · EPS Tacna", "Corte de agua programado por mantenimiento en tu sector.")
    TipoNotificacion.RACHA -> Notificacion(tipo, "No pierdas tu racha de 4 días", "Marca hoy al menos un reto de ahorro para continuarla.")
}
