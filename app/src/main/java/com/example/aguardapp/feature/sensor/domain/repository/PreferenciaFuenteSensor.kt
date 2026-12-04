package com.example.aguardapp.feature.sensor.domain.repository

import kotlinx.coroutines.flow.StateFlow
import com.example.aguardapp.feature.sensor.domain.model.FuenteSensor

interface PreferenciaFuenteSensor {
    val fuente: StateFlow<FuenteSensor>

    fun elegir(fuente: FuenteSensor)
}
