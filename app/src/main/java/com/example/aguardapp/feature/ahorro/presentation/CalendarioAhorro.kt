package com.example.aguardapp.feature.ahorro.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.aguardapp.R
import com.example.aguardapp.core.ui.theme.Agua
import com.example.aguardapp.core.ui.theme.Blanco
import com.example.aguardapp.core.ui.theme.Ocre
import com.example.aguardapp.core.ui.theme.Tinta
import com.example.aguardapp.core.ui.theme.TintaSuave
import com.example.aguardapp.feature.ahorro.domain.Ruta
import kotlinx.datetime.LocalDate

@Composable
internal fun CalendarioAhorro(
    hoy: LocalDate,
    cumplidos: Set<LocalDate>,
    rutas: Map<LocalDate, Set<Ruta>>,
    seleccionar: (LocalDate) -> Unit = {},
) {
    var anioVisible by rememberSaveable { mutableIntStateOf(hoy.year) }
    var mesVisible by rememberSaveable { mutableIntStateOf(hoy.month.ordinal + 1) }
    Card(
        Modifier.fillMaxWidth().padding(top = 12.dp),
        shape = RoundedCornerShape(17.dp),
        colors = CardDefaults.cardColors(containerColor = Blanco),
        elevation = CardDefaults.cardElevation(1.dp),
    ) {
        Column(Modifier.padding(14.dp)) {
            SelectorMes(
                anioVisible,
                mesVisible,
                onAnterior = {
                    if (mesVisible == 1) {
                        mesVisible = 12
                        anioVisible--
                    } else mesVisible--
                },
                onSiguiente = {
                    if (mesVisible == 12) {
                        mesVisible = 1
                        anioVisible++
                    } else mesVisible++
                },
            )
            Row(
                Modifier.fillMaxWidth().padding(top = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                listOf("L", "M", "M", "J", "V", "S", "D").forEach { letra ->
                    Box(
                        Modifier.size(width = 27.dp, height = 15.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(letra, color = TintaSuave, fontSize = 10.sp)
                    }
                }
            }
            val celdas =
                List(LocalDate(anioVisible, mesVisible, 1).dayOfWeek.ordinal) { 0 } +
                    (1..diasDelMes(anioVisible, mesVisible)).toList()
            celdas.chunked(7).forEach { semana ->
                Row(
                    Modifier.fillMaxWidth().padding(top = 7.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    repeat(7) { indice ->
                        val dia = semana.getOrElse(indice) { 0 }
                        val fecha = if (dia > 0) LocalDate(anioVisible, mesVisible, dia) else null
                        Column(
                            Modifier.clickable(enabled = fecha != null) { fecha?.let(seleccionar) },
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            DiaCalendario(dia, fecha?.let { it in cumplidos } == true, fecha == hoy)
                            Row(
                                Modifier.size(24.dp, 5.dp),
                                horizontalArrangement = Arrangement.Center,
                            ) {
                                rutas[fecha].orEmpty().forEach { ruta ->
                                    Box(
                                        Modifier.size(5.dp)
                                            .background(
                                                if (ruta == Ruta.VERDE) Color(0xFF24624B) else Agua,
                                                CircleShape,
                                            )
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SelectorMes(anio: Int, mes: Int, onAnterior: () -> Unit, onSiguiente: () -> Unit) {
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onAnterior, modifier = Modifier.size(30.dp)) {
            Icon(painterResource(R.drawable.ic_atras), "Mes anterior", tint = Agua)
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("CALENDARIO", color = TintaSuave, fontSize = 10.sp)
            Text(
                "${nombreMes(mes)} $anio",
                color = Tinta,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
            )
        }
        IconButton(onClick = onSiguiente, modifier = Modifier.size(30.dp)) {
            Icon(
                painterResource(R.drawable.ic_atras),
                "Mes siguiente",
                Modifier.rotate(180f),
                tint = Agua,
            )
        }
    }
}

@Composable
private fun DiaCalendario(dia: Int, cumplido: Boolean, actual: Boolean) {
    Box(
        Modifier.size(27.dp)
            .clip(CircleShape)
            .background(if (cumplido) Agua else Blanco)
            .then(if (actual) Modifier.border(2.dp, Ocre, CircleShape) else Modifier),
        contentAlignment = Alignment.Center,
    ) {
        if (dia > 0)
            Text(
                "$dia",
                color = if (cumplido) Blanco else if (actual) Ocre else Tinta,
                fontSize = 10.sp,
                fontWeight = if (actual) FontWeight.Bold else FontWeight.Normal,
            )
    }
}

private fun diasDelMes(anio: Int, mes: Int): Int =
    when (mes) {
        2 -> if (anio % 400 == 0 || anio % 4 == 0 && anio % 100 != 0) 29 else 28
        4,
        6,
        9,
        11 -> 30
        else -> 31
    }

private fun nombreMes(mes: Int) =
    listOf(
        "ENERO",
        "FEBRERO",
        "MARZO",
        "ABRIL",
        "MAYO",
        "JUNIO",
        "JULIO",
        "AGOSTO",
        "SEPTIEMBRE",
        "OCTUBRE",
        "NOVIEMBRE",
        "DICIEMBRE",
    )[mes - 1]
