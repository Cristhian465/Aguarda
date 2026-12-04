package com.example.aguardapp.feature.ahorro.presentation

import com.example.aguardapp.core.ui.componentes.sombraSuave
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.aguardapp.R
import com.example.aguardapp.core.ui.theme.AguaMedia
import com.example.aguardapp.core.ui.theme.Blanco
import com.example.aguardapp.core.ui.theme.Divisor
import com.example.aguardapp.core.ui.theme.Ocre
import com.example.aguardapp.core.ui.theme.Tinta
import com.example.aguardapp.core.ui.theme.TintaSuave
import kotlinx.datetime.LocalDate

@Composable
internal fun CalendarioAhorro(hoy: LocalDate, conRacha: Set<LocalDate>) {
    var anio by rememberSaveable { mutableIntStateOf(hoy.year) }
    var mes by rememberSaveable { mutableIntStateOf(hoy.month.ordinal + 1) }
    Surface(
        Modifier.fillMaxWidth().sombraSuave(MaterialTheme.shapes.large),
        shape = MaterialTheme.shapes.large,
        color = Blanco,
    ) {
        Column(Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "${nombreMes(mes)} $anio",
                    style = MaterialTheme.typography.titleMedium,
                    color = Tinta,
                    modifier = Modifier.padding(start = 4.dp).weight(1f),
                )
                IconButton({ if (mes == 1) { mes = 12; anio-- } else mes-- }) {
                    Icon(painterResource(R.drawable.ic_atras), "Mes anterior", Modifier.size(20.dp), tint = AguaMedia)
                }
                IconButton({ if (mes == 12) { mes = 1; anio++ } else mes++ }) {
                    Icon(painterResource(R.drawable.ic_atras), "Mes siguiente", Modifier.size(20.dp).rotate(180f), tint = AguaMedia)
                }
            }
            Row(Modifier.fillMaxWidth()) {
                listOf("L", "M", "M", "J", "V", "S", "D").forEach { letra ->
                    Text(
                        letra,
                        Modifier.weight(1f).padding(vertical = 4.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = TintaSuave,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    )
                }
            }
            val celdas =
                List(LocalDate(anio, mes, 1).dayOfWeek.ordinal) { 0 } + (1..diasDelMes(anio, mes)).toList()
            celdas.chunked(7).forEach { semana ->
                Row(Modifier.fillMaxWidth()) {
                    repeat(7) { indice ->
                        val dia = semana.getOrElse(indice) { 0 }
                        Box(Modifier.weight(1f).height(42.dp), contentAlignment = Alignment.Center) {
                            if (dia > 0) {
                                val fecha = LocalDate(anio, mes, dia)
                                DiaCalendario(dia, fecha in conRacha, fecha == hoy)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DiaCalendario(dia: Int, racha: Boolean, actual: Boolean) {
    Box(
        Modifier.size(38.dp)
            .then(
                when {
                    racha -> Modifier.background(Ocre, CircleShape)
                    actual -> Modifier.border(2.dp, Ocre, CircleShape)
                    else -> Modifier
                }
            ),
        contentAlignment = Alignment.Center,
    ) {
        if (racha)
            Icon(
                painterResource(R.drawable.ic_ahorro_racha),
                null,
                Modifier.size(12.dp).align(Alignment.TopCenter).padding(top = 1.dp),
                tint = Blanco.copy(alpha = .9f),
            )
        Text(
            "$dia",
            style = MaterialTheme.typography.bodySmall,
            color = if (racha) Blanco else if (actual) Ocre else Tinta,
            fontWeight = if (racha || actual) FontWeight.Bold else FontWeight.Medium,
            modifier = if (racha) Modifier.padding(top = 6.dp) else Modifier,
        )
    }
}

private fun diasDelMes(anio: Int, mes: Int): Int =
    when (mes) {
        2 -> if (anio % 400 == 0 || anio % 4 == 0 && anio % 100 != 0) 29 else 28
        4, 6, 9, 11 -> 30
        else -> 31
    }

private fun nombreMes(mes: Int) =
    listOf(
        "Enero", "Febrero", "Marzo", "Abril", "Mayo", "Junio",
        "Julio", "Agosto", "Septiembre", "Octubre", "Noviembre", "Diciembre",
    )[mes - 1]
