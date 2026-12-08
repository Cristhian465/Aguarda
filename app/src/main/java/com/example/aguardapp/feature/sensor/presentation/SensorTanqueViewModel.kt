package com.example.aguardapp.feature.sensor.presentation

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.StateFlow
import com.example.aguardapp.feature.sensor.domain.model.EstadoSensorTanque
import com.example.aguardapp.feature.sensor.domain.model.PuntoCalibracion
import com.example.aguardapp.feature.sensor.domain.repository.SensorTanque

class SensorTanqueViewModel(private val sensor: SensorTanque) : ViewModel() {
    val estado: StateFlow<EstadoSensorTanque> = sensor.estado

    fun onConectar() = sensor.conectar()

    fun onDesconectar() = sensor.desconectar()

    fun onCalibrar(punto: PuntoCalibracion) = sensor.calibrar(punto)

    fun onBorrarCalibracion() = sensor.borrarCalibracion()
}
