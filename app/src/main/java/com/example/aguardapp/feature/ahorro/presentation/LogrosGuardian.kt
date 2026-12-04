package com.example.aguardapp.feature.ahorro.presentation

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.example.aguardapp.feature.ahorro.domain.*
import kotlinx.datetime.LocalDate

internal fun mejorRacha(dias: Set<LocalDate>): Int {
    var mejor = 0
    var longitud = 0
    var previo = Long.MIN_VALUE
    for (dia in dias.sorted()) {
        val actual = dia.toEpochDays()
        longitud = if (actual == previo + 1) longitud + 1 else 1
        mejor = maxOf(mejor, longitud)
        previo = actual
    }
    return mejor
}

internal data class Logro(
    val nombre: String,
    val descripcion: String,
    val meta: Int,
    val fechas: List<String>,
) {
    val obtenido = fechas.sorted().getOrNull(meta - 1)
}

internal fun logros(t: Tablero): List<Logro> {
    val dias = t.dias.sorted().map { it.toString() }
    fun fechas(vararg misiones: Mision) =
        t.activos.filter { Mision.valueOf(it.mision) in misiones }.map { it.fecha }
    return listOf(
        Logro("Primer ahorro", "Completa tu primera misión", 1, dias),
        Logro("Semana azul", "Registra actividad en siete días", 7, dias),
        Logro(
            "Protector de la reserva",
            "Consulta tres veces tu reserva en días distintos",
            3,
            fechas(Mision.RESERVA).distinct(),
        ),
        Logro("Detective de fugas", "Investiga una alerta del sensor", 1, fechas(Mision.FUGA)),
        Logro("Familia unida", "Completa un desafío cooperativo", 1, fechas(Mision.FAMILIA)),
        Logro("Guardián del mes", "Cumple la meta de constancia", 1, fechas(Mision.MES)),
    )
}

@Composable
internal fun InsigniasGuardian(t: Tablero) {
    Column {
        val litros =
            t.activos.sumOf { a ->
                retosDeAhorro.find { retosHeredados[it.id]?.name == a.mision }?.litrosEstimados ?: 0
            }
        if (litros > 0) Text("Ahorro histórico estimado: $litros L")
        if (litros >= 500) Text("Insignia histórica · Guardián del agua · 500 L estimados")
        logros(t).forEach { l ->
            val fecha = t.memoria.find { it.clave == "logro/" + l.nombre }?.valor ?: l.obtenido
            Insignia(
                l.nombre,
                l.descripcion + (fecha?.let { " · $it" } ?: ""),
                fecha != null,
                (l.fechas.size.toFloat() / l.meta).coerceAtMost(1f),
                "${l.fechas.size}/${l.meta}",
            )
        }
    }
}
