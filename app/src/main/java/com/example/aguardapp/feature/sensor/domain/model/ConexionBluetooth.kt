package com.example.aguardapp.feature.sensor.domain.model

sealed interface ConexionBluetooth {
    data object Desconectado : ConexionBluetooth
    data object Buscando : ConexionBluetooth
    data object Conectando : ConexionBluetooth
    data class Conectado(val nombre: String) : ConexionBluetooth
    data class Fallo(val motivo: String) : ConexionBluetooth
}
