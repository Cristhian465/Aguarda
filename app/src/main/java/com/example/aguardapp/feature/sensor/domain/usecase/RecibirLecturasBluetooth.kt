package com.example.aguardapp.feature.sensor.domain.usecase

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.onEach
import com.example.aguardapp.feature.sensor.domain.model.LecturaSensor
import com.example.aguardapp.feature.sensor.domain.repository.SensorBluetooth
import com.example.aguardapp.feature.sensor.domain.repository.SensorRepository

class RecibirLecturasBluetooth(
    private val bluetooth: SensorBluetooth,
    private val sensor: SensorRepository
) {
    operator fun invoke(): Flow<LecturaSensor> =
        bluetooth.lecturas.onEach { lectura -> sensor.guardarLectura(lectura) }
}
