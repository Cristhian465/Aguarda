package com.example.aguardapp.core.navigation

import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.PaddingValues
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.aguardapp.R
import com.example.aguardapp.core.ui.theme.AguaOla
import com.example.aguardapp.core.ui.theme.AguaSuave
import com.example.aguardapp.core.ui.theme.AguaClara
import com.example.aguardapp.core.ui.theme.AguaMedia
import com.example.aguardapp.core.ui.theme.AguaProfunda
import com.example.aguardapp.core.ui.theme.Blanco
import com.example.aguardapp.core.ui.theme.Fondo
import com.example.aguardapp.core.ui.theme.IconosClarosEnBarraDeEstado
import com.example.aguardapp.core.ui.theme.TintaSuave
import com.example.aguardapp.feature.deposito.presentation.DepositoViewModel
import com.example.aguardapp.feature.deposito.presentation.TipoLlenado
import com.example.aguardapp.feature.deposito.presentation.formatearMiles
import com.example.aguardapp.feature.notificaciones.presentation.BandejaViewModel
import com.example.aguardapp.core.ui.theme.Ocre
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import org.koin.compose.viewmodel.koinViewModel
import com.example.aguardapp.core.ui.componentes.Acceso
import com.example.aguardapp.core.ui.componentes.CuadriculaAccesos
import com.example.aguardapp.core.ui.componentes.Tono
import com.example.aguardapp.core.ui.theme.Tinta
import com.example.aguardapp.core.util.Reloj
import org.koin.compose.koinInject
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.Spacer
import androidx.compose.material3.Surface
import androidx.compose.ui.draw.shadow
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape

private data class Destino(val ruta: String, val titulo: String, val detalle: String, @param:DrawableRes val icono: Int, val tono: Tono)

private val destinos = listOf(
    Destino(Rutas.MAPA, "Mapa", "Puntos de agua cercanos", R.drawable.ic_mapa, Tono.AZUL),
    Destino(Rutas.REPRESAS, "Represas", "Nivel de los embalses", R.drawable.ic_represa, Tono.AZUL),
    Destino(Rutas.AHORRO, "Ahorro", "Guardián del Agua", R.drawable.ic_ahorro, Tono.VERDE),
    Destino(Rutas.LIGA, "Liga del Agua", "Puntaje, ranking y duelos", R.drawable.ic_ahorro_trofeo, Tono.OCRE),
    Destino(Rutas.RECIBOS_EPS, "Recibos EPS", "Consulta tu recibo de agua", R.drawable.ic_recibo, Tono.LILA),
    Destino(Rutas.FAMILIA, "Mi familia", "Comparte el tanque con tu casa", R.drawable.ic_familia, Tono.VERDE),
    Destino(Rutas.CORTES, "Avisos EPS", "Cortes y comunicados de agua", R.drawable.ic_avisos_eps, Tono.CORAL)
)

@Composable
fun InicioScreen(
    onAbrir: (String) -> Unit,
    onLlenado: (TipoLlenado) -> Unit,
    viewModel: DepositoViewModel = koinViewModel(),
    bandeja: BandejaViewModel = koinViewModel(),
    reloj: Reloj = koinInject()
) {
    val estado by viewModel.uiState.collectAsStateWithLifecycle()
    val sinLeer by bandeja.sinLeer.collectAsStateWithLifecycle()
    val deposito = estado.vista
    var elegirLlenado by rememberSaveable { mutableStateOf(false) }
    IconosClarosEnBarraDeEstado(claros = true)

    Column(Modifier.fillMaxSize().background(Fondo), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
                .background(AguaMedia)
                .statusBarsPadding(),
            contentAlignment = Alignment.Center
        ) {
            Row(
                Modifier.widthIn(max = 620.dp).fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(Modifier.size(40.dp).clip(MaterialTheme.shapes.small).background(AguaSuave), contentAlignment = Alignment.Center) {
                    Icon(painterResource(R.drawable.ic_gota), null, tint = Blanco)
                }
                Text(
                    "Aguarda",
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = Blanco
                )
                IconButton(onClick = { onAbrir(Rutas.NOTIFICACIONES) }) {
                    BadgedBox(badge = {
                        if (sinLeer > 0) Badge(containerColor = Ocre, contentColor = Blanco) {
                            Text(if (sinLeer > 9) "9+" else "$sinLeer")
                        }
                    }) {
                        Icon(
                            painterResource(R.drawable.ic_campana),
                            contentDescription = if (sinLeer > 0) "Notificaciones, $sinLeer sin leer" else "Notificaciones",
                            tint = Blanco
                        )
                    }
                }
            }
        }
        Column(
            Modifier.widthIn(max = 620.dp).fillMaxWidth().weight(1f)
                .verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(saludo(reloj.ahora().hour), style = MaterialTheme.typography.headlineMedium, color = Tinta)
                Text("Así va el agua en tu casa", style = MaterialTheme.typography.bodyLarge, color = TintaSuave)
            }
            Box(Modifier.fillMaxWidth().clip(MaterialTheme.shapes.extraLarge).background(AguaProfunda)) {
                Canvas(Modifier.matchParentSize()) {
                    val x = size.width / 300f
                    val y = size.height / 150f
                    drawPath(Path().apply {
                        moveTo(300 * x, 55 * y); cubicTo(262 * x, 62 * y, 250 * x, 118 * y, 170 * x, 150 * y)
                        lineTo(300 * x, 150 * y); close()
                    }, AguaOla.copy(alpha = 0.25f))
                    drawPath(Path().apply {
                        moveTo(300 * x, 100 * y); cubicTo(272 * x, 104 * y, 250 * x, 138 * y, 215 * x, 150 * y)
                        lineTo(300 * x, 150 * y); close()
                    }, AguaOla.copy(alpha = 0.19f))
                }
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Mi depósito", style = MaterialTheme.typography.titleMedium, color = Blanco, fontWeight = FontWeight.Bold)
                    if (deposito != null) {
                        Text("${deposito.porcentaje} %", style = MaterialTheme.typography.displayMedium, color = Blanco, fontWeight = FontWeight.ExtraBold)
                        Text("${formatearMiles(deposito.nivelLitros)} L disponibles de ${formatearMiles(deposito.capacidadLitros)} L", style = MaterialTheme.typography.bodyLarge, color = AguaClara)
                    } else {
                        Text(if (estado.cargando) "Consultando nivel…" else "Registra un llenado para ver la reserva.", style = MaterialTheme.typography.bodyLarge, color = AguaClara)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth().padding(top = 4.dp)) {
                        Button(
                            onClick = { onAbrir(Rutas.MI_DEPOSITO) },
                            shape = CircleShape,
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = AguaClara, contentColor = AguaProfunda)
                        ) { Text("Ver depósito", maxLines = 1, overflow = TextOverflow.Ellipsis) }
                        OutlinedButton(
                            onClick = { elegirLlenado = true },
                            shape = CircleShape,
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp),
                            colors = ButtonDefaults.outlinedButtonColors(containerColor = AguaProfunda, contentColor = Blanco),
                            border = androidx.compose.foundation.BorderStroke(1.dp, AguaClara)
                        ) { Text("Registrar llenado", maxLines = 1, overflow = TextOverflow.Ellipsis) }
                    }
                }
            }
            Text("¿Qué quieres revisar?", Modifier.padding(top = 4.dp), style = MaterialTheme.typography.titleLarge, color = Tinta)
            CuadriculaAccesos(destinos.map { Acceso(it.titulo, it.detalle, it.icono, it.tono) { onAbrir(it.ruta) } })
        }
    }

    if (elegirLlenado) {
        fun registrar(tipo: TipoLlenado) {
            elegirLlenado = false
            onLlenado(tipo)
        }
        AlertDialog(
            onDismissRequest = { elegirLlenado = false },
            title = { Text("Registrar llenado") },
            confirmButton = { TextButton(onClick = { registrar(TipoLlenado.COMPLETO) }) { Text("Completo") } },
            dismissButton = { TextButton(onClick = { registrar(TipoLlenado.PARCIAL) }) { Text("Parcial") } }
        )
    }
}

private fun saludo(hora: Int) = when (hora) {
    in 5..11 -> "Buenos días"
    in 12..18 -> "Buenas tardes"
    else -> "Buenas noches"
}
