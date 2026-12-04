package com.example.aguardapp.feature.ahorro.presentation

import com.example.aguardapp.core.ui.componentes.sombraSuave
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.aguardapp.R
import com.example.aguardapp.core.ui.theme.AguaMedia
import com.example.aguardapp.core.ui.theme.Blanco
import com.example.aguardapp.core.ui.theme.Divisor
import com.example.aguardapp.core.ui.theme.Fondo
import com.example.aguardapp.core.ui.theme.Ocre
import com.example.aguardapp.core.ui.theme.Tenue
import com.example.aguardapp.core.ui.theme.Tinta
import com.example.aguardapp.core.ui.theme.TintaSuave
import com.example.aguardapp.feature.ahorro.domain.rangos
import com.example.aguardapp.feature.ahorro.domain.umbral

private class Rango(val desde: Int, val hasta: Int?, val premio: String)

private val tablaRangos =
    listOf(
        Rango(1, 4, "Represa inicial"),
        Rango(5, 9, "Sendero y arboleda"),
        Rango(10, 19, "Infraestructura comunitaria"),
        Rango(20, null, "Comunidad sostenible"),
    )

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun HojaNiveles(nivelActual: Int, cerrar: () -> Unit) {
    ModalBottomSheet(
        onDismissRequest = cerrar,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = Fondo,
    ) {
        Column(
            Modifier.verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = 16.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text("Niveles del Guardián", style = MaterialTheme.typography.titleLarge, color = Tinta)
            tablaRangos.forEachIndexed { indice, rango -> FilaRango(indice, rango, nivelActual) }
        }
    }
}

@Composable
private fun FilaRango(indice: Int, rango: Rango, nivelActual: Int) {
    val actual = nivelActual >= rango.desde && (rango.hasta == null || nivelActual <= rango.hasta)
    val logrado = nivelActual >= rango.desde
    Surface(
        Modifier.fillMaxWidth().sombraSuave(MaterialTheme.shapes.large, 6.dp),
        shape = MaterialTheme.shapes.large,
        color = Blanco,
        border = if (actual) BorderStroke(2.dp, Ocre) else null,
    ) {
        Row(
            Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(Modifier.width(112.dp).height(64.dp).clip(MaterialTheme.shapes.medium)) {
                PaisajeGuardian(
                    umbral(rango.desde),
                    indice,
                    if (actual) "feliz" else "neutral",
                    Modifier.width(112.dp).height(64.dp).alpha(if (logrado) 1f else .45f),
                )
                if (!logrado)
                    Box(
                        Modifier.align(Alignment.Center).size(30.dp).background(Blanco, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(painterResource(R.drawable.ic_ahorro_candado), "Bloqueado", Modifier.size(16.dp), tint = TintaSuave)
                    }
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(rangos[indice], style = MaterialTheme.typography.titleSmall, color = Tinta)
                Text(
                    if (rango.hasta == null) "Nivel ${rango.desde}+" else "Nivel ${rango.desde}–${rango.hasta}",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (logrado) AguaMedia else TintaSuave,
                )
                Text(rango.premio, style = MaterialTheme.typography.bodySmall, color = TintaSuave)
            }
            if (actual)
                Surface(shape = CircleShape, color = Ocre) {
                    Text(
                        "Tú",
                        Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelMedium,
                        color = Blanco,
                    )
                }
            else if (logrado)
                Box(Modifier.size(24.dp).background(Tenue, CircleShape), contentAlignment = Alignment.Center) {
                    Icon(painterResource(R.drawable.ic_check), "Logrado", Modifier.size(14.dp), tint = AguaMedia)
                }
        }
    }
}
