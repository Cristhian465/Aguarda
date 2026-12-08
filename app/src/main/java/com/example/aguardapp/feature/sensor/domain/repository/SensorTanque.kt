package com.example.aguardapp.feature.sensor.domain.repository

import kotlinx.coroutines.flow.StateFlow
import com.example.aguardapp.feature.sensor.domain.model.EstadoSensorTanque
import com.example.aguardapp.feature.sensor.domain.model.PuntoCalibracion

interface SensorTanque {
    val estado: StateFlow<EstadoSensorTanque>

    fun conectar()

    fun desconectar()

    fun calibrar(punto: PuntoCalibracion)

    fun borrarCalibracion()
}
