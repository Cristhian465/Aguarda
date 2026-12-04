package com.example.aguardapp.feature.sensor.domain.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import com.example.aguardapp.feature.sensor.domain.model.ConexionBluetooth
import com.example.aguardapp.feature.sensor.domain.model.LecturaSensor

interface SensorBluetooth {
    val conexion: StateFlow<ConexionBluetooth>
    val lecturas: Flow<LecturaSensor>

    fun conectar()

    fun desconectar()
}
