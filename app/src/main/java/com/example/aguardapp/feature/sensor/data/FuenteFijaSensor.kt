package com.example.aguardapp.feature.sensor.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import com.example.aguardapp.feature.sensor.domain.model.FuenteSensor
import com.example.aguardapp.feature.sensor.domain.repository.PreferenciaFuenteSensor

val FUENTE_DEL_SENSOR = FuenteSensor.BLUETOOTH

class FuenteFijaSensor(fuenteInicial: FuenteSensor = FUENTE_DEL_SENSOR) : PreferenciaFuenteSensor {
    private val elegida = MutableStateFlow(fuenteInicial)
    override val fuente: StateFlow<FuenteSensor> = elegida.asStateFlow()

    override fun elegir(fuente: FuenteSensor) {
        elegida.value = fuente
    }
}
