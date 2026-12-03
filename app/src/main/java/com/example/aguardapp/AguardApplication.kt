package com.example.aguardapp

import android.app.Application
import com.example.aguardapp.core.di.iniciarAplicacion
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import com.example.aguardapp.feature.notificaciones.data.programarRevisionDeNotificaciones
import com.example.aguardapp.feature.notificaciones.data.revisarAlCambiarElDeposito

class AguardApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        iniciarAplicacion(this)
        programarRevisionDeNotificaciones(this)
        revisarAlCambiarElDeposito(CoroutineScope(SupervisorJob() + Dispatchers.IO))
    }
}
