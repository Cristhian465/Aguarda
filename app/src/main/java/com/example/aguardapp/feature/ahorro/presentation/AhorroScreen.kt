package com.example.aguardapp.feature.ahorro.presentation

import com.example.aguardapp.core.ui.componentes.sombraSuave
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.aguardapp.core.ui.theme.*
import com.example.aguardapp.feature.ahorro.domain.*
import com.example.aguardapp.feature.deposito.presentation.VolverAlInicio
import kotlinx.coroutines.delay
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun AhorroScreen(
    onVolver: () -> Unit,
    abrir: (String) -> Unit,
    viewModel: AhorroViewModel = koinViewModel(),
) {
    val tablero by viewModel.tablero.collectAsStateWithLifecycle()
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.actualizar() }
    val t = tablero
    if (t == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }
    key(t.hogar) { ContenidoGuardian(t, viewModel, onVolver) }
}

@Composable
private fun ContenidoGuardian(
    t: Tablero,
    vm: AhorroViewModel,
    volver: () -> Unit,
) {
    var detalle by rememberSaveable { mutableStateOf<Mision?>(null) }
    var info by rememberSaveable { mutableStateOf(false) }
    var anterior by remember { mutableLongStateOf(t.xp) }
    var celebrar by remember { mutableStateOf("") }
    LaunchedEffect(t.xp) {
        val antes = anterior
        anterior = t.xp
        if (t.xp > antes) {
            celebrar =
                if (nivelGuardian(antes) < t.nivel) "¡Nivel ${t.nivel}!"
                else "+${t.xp-antes} XP"
            delay(3200)
        }
        celebrar = ""
    }
    val diarias = t.propuestas.filter { it.mision.frecuencia == Frecuencia.DIARIA }
    val hechas = diarias.count { t.aporte(it.mision)?.activo == true }
    val gesto =
        when {
            celebrar.isNotEmpty() -> "celebrando"
            detalle != null -> "pensativa"
            t.contexto.deficit > 0 || t.contexto.alerta -> "orientando"
            hechas == diarias.size -> "feliz"
            hechas > 0 -> "motivando"
            else -> "neutral"
        }
    IconosClarosEnBarraDeEstado(claros = true)
    Column(Modifier.fillMaxSize().background(Fondo)) {
        Column(
            Modifier.fillMaxWidth().background(AguaProfunda).statusBarsPadding().padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                VolverAlInicio(volver)
                Spacer(Modifier.weight(1f))
                TextButton({ info = true }) { Text("Cómo funciona", color = Blanco) }
            }
            Text(
                "Guardián del Agua",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = Blanco,
            )
            Text(
                if (t.demo) "Demostración · hogar ficticio de 4 personas"
                else if (t.contexto.familia) "La represa de tu familia"
                else "Tu represa crece con tus hábitos",
                color = AguaClara,
            )
        }
        Box {
            PaisajeGuardian(t.xp, t.etapaActual, gesto)
            androidx.compose.animation.AnimatedVisibility(
                celebrar.isNotEmpty(),
                Modifier.align(Alignment.TopCenter).padding(top = 12.dp),
            ) {
                Surface(shape = CircleShape, color = Ocre) {
                    Text(
                        celebrar,
                        Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                        style = MaterialTheme.typography.titleSmall,
                        color = Blanco,
                    )
                }
            }
        }
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                TarjetaRacha(t.racha, t.dias.contains(t.hoy), Modifier.weight(1f).fillMaxHeight())
                TarjetaNivel(t, Modifier.weight(1f).fillMaxHeight())
            }
            if (t.demo) {
                Row {
                    TextButton({ vm.demo(true) }) { Text("Reiniciar demo") }
                    TextButton({ vm.demo(false) }) { Text("Salir de demo") }
                }
            }
            CalendarioAhorro(t.hoy, t.dias)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "Misiones de hoy",
                    style = MaterialTheme.typography.titleLarge,
                    color = Tinta,
                    modifier = Modifier.weight(1f),
                )
                Surface(shape = CircleShape, color = if (hechas == diarias.size) Ocre else Tenue) {
                    Text(
                        "$hechas/${diarias.size}",
                        Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelLarge,
                        color = if (hechas == diarias.size) Blanco else AguaMedia,
                    )
                }
            }
            LinearProgressIndicator(
                progress = { hechas.toFloat() / diarias.size.coerceAtLeast(1) },
                modifier = Modifier.fillMaxWidth().height(8.dp),
                color = Ocre,
                trackColor = Tenue,
                strokeCap = androidx.compose.ui.graphics.StrokeCap.Round,
                gapSize = 0.dp,
                drawStopIndicator = {},
            )
            for (p in diarias) FilaMision(t, p) {
                vm.iniciar(t, p)
                detalle = p.mision
            }
        }
    }
    if (info)
        AlertDialog(
            onDismissRequest = { info = false },
            title = { Text("Tu represa virtual") },
            text = {
                Text(
                    "La ruta verde ayuda a cuidar el consumo y la azul a planificar tu reserva. Ambas suman XP a una represa. Consulta los litros reales o estimados en Mi depósito."
                )
            },
            confirmButton = { TextButton({ info = false }) { Text("Entendido") } },
        )
    val m = detalle
    if (m != null) {
        val fila = t.aporte(m)
        val hecho = fila?.activo == true
        val (cantidad, meta) = t.progreso(m)
        val lectura = t.lectura(m)
        val habilitado =
            if (hecho) fila.mio
            else
                when (m.evidencia) {
                    Evidencia.REGISTRADA -> lectura != null
                    Evidencia.VERIFICADA -> cantidad >= meta
                    else -> true
                }
        AlertDialog(
            onDismissRequest = { detalle = null },
            title = { Text(m.titulo) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(m.instruccion)
                    Text(t.propuestas.find { it.mision == m }?.motivo.orEmpty())
                    lectura?.let { Text(it, fontWeight = FontWeight.Bold) }
                    Text("${m.evidencia.etiqueta} · ${m.xp} XP")
                    if (meta > 1) Text("$cantidad de $meta")
                    if (hecho) Text("Completada por ${fila.autor}")
                }
            },
            dismissButton = { TextButton({ detalle = null }) { Text("Cerrar") } },
            confirmButton = {
                TextButton(
                    {
                        vm.registrar(t, m, !hecho)
                        detalle = null
                    },
                    enabled = habilitado,
                ) {
                    Text(
                        if (hecho) "Corregir registro"
                        else if (m.evidencia == Evidencia.REGISTRADA) "Registrar consulta"
                        else "Completar misión"
                    )
                }
            },
        )
    }
}

private val VerdeRuta = Color(0xFF24624B)

@Composable
private fun TarjetaRacha(dias: Int, hoyHecho: Boolean, modifier: Modifier) {
    val prendida = dias > 0
    Surface(
        modifier.sombraSuave(MaterialTheme.shapes.large),
        shape = MaterialTheme.shapes.large,
        color = if (prendida) Ocre else Blanco,
    ) {
        Row(
            Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                Modifier.size(44.dp)
                    .background(if (prendida) Blanco.copy(alpha = .22f) else Tenue, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    androidx.compose.ui.res.painterResource(com.example.aguardapp.R.drawable.ic_ahorro_racha),
                    "Racha",
                    Modifier.size(28.dp),
                    tint = if (prendida) Blanco else TintaSuave.copy(alpha = .5f),
                )
            }
            Column {
                Text(
                    "$dias",
                    style = MaterialTheme.typography.headlineMedium,
                    color = if (prendida) Blanco else Tinta,
                )
                Text(
                    if (!prendida) "Sin racha" else if (hoyHecho) if (dias == 1) "día de racha" else "días de racha" else "¡No la pierdas!",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (prendida) Blanco else TintaSuave,
                )
            }
        }
    }
}

@Composable
private fun TarjetaNivel(t: Tablero, modifier: Modifier) {
    var verNiveles by rememberSaveable { mutableStateOf(false) }
    if (verNiveles) HojaNiveles(t.nivel) { verNiveles = false }
    val avance by
        animateFloatAsState(
            ((t.xp - umbral(t.nivel)).toFloat() / (umbral(t.nivel + 1) - umbral(t.nivel))),
            label = "XP",
        )
    Surface(
        onClick = { verNiveles = true },
        modifier = modifier.sombraSuave(MaterialTheme.shapes.large),
        shape = MaterialTheme.shapes.large,
        color = Blanco,
    ) {
        Box {
        Row(
            Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(Modifier.size(44.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(
                    progress = { avance },
                    modifier = Modifier.fillMaxSize(),
                    color = AguaMedia,
                    trackColor = Tenue,
                    strokeWidth = 5.dp,
                    gapSize = 0.dp,
                )
                Text("${t.nivel}", style = MaterialTheme.typography.titleMedium, color = AguaMedia)
            }
            Column(Modifier.weight(1f)) {
                Text("Nivel ${t.nivel}", style = MaterialTheme.typography.titleMedium, color = Tinta)
                Text(
                    "${t.xp}/${umbral(t.nivel + 1)} XP",
                    style = MaterialTheme.typography.labelMedium,
                    color = TintaSuave,
                    maxLines = 1,
                )
            }
        }
            Box(
                Modifier.align(Alignment.TopEnd).padding(8.dp).size(28.dp).background(Ocre.copy(alpha = .14f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    androidx.compose.ui.res.painterResource(com.example.aguardapp.R.drawable.ic_ahorro_trofeo),
                    "Ver niveles",
                    Modifier.size(16.dp),
                    tint = Ocre,
                )
            }
        }
    }
}

@Composable
private fun FilaMision(t: Tablero, p: Propuesta, abrir: () -> Unit) {
    val m = p.mision
    val hecha = t.aporte(m)?.activo == true
    val color = if (m.ruta == Ruta.VERDE) VerdeRuta else AguaMedia
    Surface(
        onClick = abrir,
        shape = MaterialTheme.shapes.large,
        color = Blanco,
        border = if (hecha) BorderStroke(1.5.dp, color.copy(alpha = .35f)) else null,
        modifier = Modifier.fillMaxWidth().sombraSuave(MaterialTheme.shapes.large, 6.dp),
    ) {
        Row(
            Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            val icono =
                when (m) {
                    Mision.RECIBO -> com.example.aguardapp.R.drawable.ic_recibo
                    Mision.FAMILIA -> com.example.aguardapp.R.drawable.ic_familia
                    else ->
                        if (m.ruta == Ruta.VERDE) com.example.aguardapp.R.drawable.ic_ahorro
                        else com.example.aguardapp.R.drawable.ic_represa
                }
            com.example.aguardapp.core.ui.componentes.IconoTono(
                icono,
                if (m.ruta == Ruta.VERDE) com.example.aguardapp.core.ui.componentes.Tono.VERDE
                else com.example.aguardapp.core.ui.componentes.Tono.AZUL,
                44.dp,
            )
            Column(Modifier.weight(1f)) {
                Text(
                    m.titulo,
                    style = MaterialTheme.typography.titleSmall,
                    color = Tinta,
                    maxLines = 1,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                )
                Text(
                    "${m.ruta.titulo} · +${m.xp} XP",
                    style = MaterialTheme.typography.labelMedium,
                    color = color,
                )
            }
            Box(
                Modifier.size(28.dp)
                    .then(
                        if (hecha) Modifier.background(color, CircleShape)
                        else Modifier.border(2.dp, Divisor, CircleShape)
                    ),
                contentAlignment = Alignment.Center,
            ) {
                if (hecha)
                    Icon(
                        androidx.compose.ui.res.painterResource(com.example.aguardapp.R.drawable.ic_check),
                        "Completada",
                        Modifier.size(16.dp),
                        tint = Blanco,
                    )
            }
        }
    }
}
