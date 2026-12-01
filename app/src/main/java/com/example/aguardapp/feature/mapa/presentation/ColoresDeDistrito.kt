package com.example.aguardapp.feature.mapa.presentation

import androidx.compose.ui.graphics.Color
import com.example.aguardapp.core.ui.theme.Agua
import com.example.aguardapp.core.ui.theme.AguaOla
import com.example.aguardapp.core.ui.theme.AguaProfunda
import com.example.aguardapp.core.ui.theme.Coral
import com.example.aguardapp.core.ui.theme.Divisor
import com.example.aguardapp.core.ui.theme.Ocre

private val COLORES = mapOf(
    "230101" to AguaProfunda,
    "230102" to AguaOla,
    "230104" to Ocre,
    "230108" to Agua,
    "230110" to Coral
)

private val COLOR_DESCONOCIDO = Divisor

fun colorDelDistrito(ubigeo: String): Color = COLORES[ubigeo] ?: COLOR_DESCONOCIDO

internal fun nombreCorto(nombre: String): String =
    if (nombre.startsWith("Coronel Gregorio Albarracín")) "Gregorio Albarracín" else nombre
