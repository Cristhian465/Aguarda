package com.example.aguardapp.feature.liga.presentation

import androidx.compose.ui.graphics.Color
import com.example.aguardapp.core.ui.theme.AguaClara
import com.example.aguardapp.core.ui.theme.AguaOla
import com.example.aguardapp.core.ui.theme.Ocre
import com.example.aguardapp.core.ui.theme.Tenue

val Oro = Ocre
val Plata = AguaOla
val Bronce = AguaClara
val GrisLiga = Tenue

fun colorDeMedalla(puesto: Int?): Color = when (puesto) {
    1 -> Oro
    2 -> Plata
    3 -> Bronce
    else -> GrisLiga
}
