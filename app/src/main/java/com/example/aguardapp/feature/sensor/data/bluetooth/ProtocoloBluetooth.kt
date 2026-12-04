package com.example.aguardapp.feature.sensor.data.bluetooth

import java.util.UUID
import kotlin.time.ExperimentalTime
import kotlin.time.Instant
import com.example.aguardapp.feature.sensor.domain.model.LecturaSensor

object ProtocoloBluetooth {
    const val NOMBRE_SENSOR = "Aguarda-Tanque"
    val SERVICIO: UUID = UUID.fromString("4fafc201-1fb5-459e-8fcc-c5c9c331914b")
    val LECTURA: UUID = UUID.fromString("beb5483e-36e1-4688-b7f5-ea07361b26a8")
    val DESCRIPTOR_AVISOS: UUID = UUID.fromString("00002902-0000-1000-8000-00805f9b34fb")
}

@OptIn(ExperimentalTime::class)
fun interpretarMensaje(texto: String, recibidaEn: Instant): LecturaSensor? {
    val partes = texto.trim().split(";")
    val porcentaje = partes.getOrNull(0)?.trim()?.toDoubleOrNull() ?: return null
    if (porcentaje.isNaN()) return null
    val distancia = partes.getOrNull(1)?.trim()?.toDoubleOrNull()?.takeIf { it >= 0 }
    return LecturaSensor(porcentaje.coerceIn(0.0, 100.0), distancia, recibidaEn)
}
