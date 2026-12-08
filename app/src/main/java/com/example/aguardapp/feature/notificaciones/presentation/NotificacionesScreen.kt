package com.example.aguardapp.feature.notificaciones.presentation

import com.example.aguardapp.core.navigation.rutaDeNotificacion
import com.example.aguardapp.core.ui.componentes.sombraSuave
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.minus
import kotlinx.datetime.number
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import com.example.aguardapp.R
import com.example.aguardapp.core.ui.theme.AguaMedia
import com.example.aguardapp.core.ui.theme.Blanco
import com.example.aguardapp.core.ui.theme.Coral
import com.example.aguardapp.core.ui.theme.Divisor
import com.example.aguardapp.core.ui.theme.Fondo
import com.example.aguardapp.core.ui.theme.Ocre
import com.example.aguardapp.core.ui.theme.Tenue
import com.example.aguardapp.core.ui.theme.Tinta
import com.example.aguardapp.core.ui.theme.TintaSuave
import com.example.aguardapp.core.util.Reloj
import com.example.aguardapp.feature.deposito.presentation.componentes.BarraSuperior
import com.example.aguardapp.feature.notificaciones.domain.model.NotificacionRecibida
import com.example.aguardapp.feature.notificaciones.domain.model.TipoNotificacion

@Composable
fun NotificacionesScreen(
    onVolver: () -> Unit,
    onAbrir: (String) -> Unit,
    viewModel: BandejaViewModel = koinViewModel(),
    reloj: Reloj = koinInject()
) {
    val lista by viewModel.notificaciones.collectAsStateWithLifecycle()
    val sinLeer by viewModel.sinLeer.collectAsStateWithLifecycle()
    val hoy = reloj.ahora().date
    Column(Modifier.fillMaxSize().background(Fondo)) {
        BarraSuperior(
            "Notificaciones",
            when (sinLeer) {
                0 -> "Estás al día"
                1 -> "1 sin leer"
                else -> "$sinLeer sin leer"
            },
            onVolver = onVolver
        )
        val notificaciones = lista
        when {
            notificaciones == null -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            notificaciones.isEmpty() -> BandejaVacia()
            else -> LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (sinLeer > 0) item {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        TextButton(viewModel::marcarTodasLeidas) { Text("Marcar todas como leídas") }
                    }
                }
                notificaciones.groupBy { it.recibidaEn.date }.forEach { (fecha, delDia) ->
                    item(key = "dia-$fecha") {
                        Text(
                            nombreDia(fecha, hoy),
                            Modifier.padding(top = 8.dp, bottom = 2.dp),
                            style = MaterialTheme.typography.titleSmall,
                            color = TintaSuave
                        )
                    }
                    items(delDia, key = { it.id }) { notificacion ->
                        FilaNotificacion(notificacion) {
                            viewModel.marcarLeida(notificacion.id)
                            rutaDeNotificacion(notificacion.tipo, notificacion.mensaje)?.let(onAbrir)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BandejaVacia() {
    Column(
        Modifier.fillMaxSize().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(Modifier.size(72.dp).background(Tenue, CircleShape), contentAlignment = Alignment.Center) {
            Icon(painterResource(R.drawable.ic_campana), null, Modifier.size(32.dp), tint = AguaMedia)
        }
        Spacer(Modifier.height(16.dp))
        Text("Aún no tienes notificaciones", style = MaterialTheme.typography.titleMedium, color = Tinta)
        Text(
            "Aquí verás cuando vuelva el agua, cuando tu tanque baje al 20 %, los avisos nuevos y tu racha.",
            Modifier.padding(top = 6.dp),
            style = MaterialTheme.typography.bodyMedium,
            color = TintaSuave,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun FilaNotificacion(notificacion: NotificacionRecibida, abrir: () -> Unit) {
    val (icono, color) = aspecto(notificacion.tipo)
    val nueva = !notificacion.leida
    Surface(
        onClick = abrir,
        shape = MaterialTheme.shapes.large,
        color = if (nueva) Tenue else Blanco,
        border = if (nueva) BorderStroke(1.dp, AguaMedia.copy(alpha = .18f)) else null,
        modifier = Modifier.fillMaxWidth().sombraSuave(MaterialTheme.shapes.large, 6.dp)
    ) {
        Row(
            Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(Modifier.size(42.dp).background(color.copy(alpha = .14f), CircleShape), contentAlignment = Alignment.Center) {
                Icon(painterResource(icono), null, Modifier.size(22.dp), tint = color)
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        notificacion.titulo,
                        Modifier.weight(1f),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = if (nueva) FontWeight.Bold else FontWeight.SemiBold,
                        color = Tinta
                    )
                    Text(hora(notificacion.recibidaEn), style = MaterialTheme.typography.labelSmall, color = TintaSuave)
                }
                Text(notificacion.mensaje, style = MaterialTheme.typography.bodySmall, color = TintaSuave)
            }
            if (nueva) Box(Modifier.padding(top = 6.dp).size(10.dp).background(Ocre, CircleShape))
        }
    }
}

private fun aspecto(tipo: TipoNotificacion): Pair<Int, Color> = when (tipo) {
    TipoNotificacion.AGUA_REGRESO -> R.drawable.ic_gota to AguaMedia
    TipoNotificacion.TANQUE_BAJO -> R.drawable.ic_tanque_elevado to Coral
    TipoNotificacion.NUEVO_AVISO -> R.drawable.ic_avisos_eps to AguaMedia
    TipoNotificacion.RACHA -> R.drawable.ic_ahorro_racha to Ocre
}

private fun nombreDia(fecha: LocalDate, hoy: LocalDate): String = when (fecha) {
    hoy -> "Hoy"
    hoy.minus(1, DateTimeUnit.DAY) -> "Ayer"
    else -> "${fecha.day.toString().padStart(2, '0')}/${fecha.month.number.toString().padStart(2, '0')}/${fecha.year}"
}

private fun hora(momento: LocalDateTime): String =
    "${momento.hour.toString().padStart(2, '0')}:${momento.minute.toString().padStart(2, '0')}"
