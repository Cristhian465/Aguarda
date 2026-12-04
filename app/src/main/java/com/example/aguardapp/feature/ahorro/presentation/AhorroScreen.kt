package com.example.aguardapp.feature.ahorro.presentation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.example.aguardapp.core.navigation.Rutas
import com.example.aguardapp.core.ui.theme.*
import com.example.aguardapp.feature.ahorro.domain.*
import com.example.aguardapp.feature.deposito.presentation.VolverAlInicio
import kotlinx.coroutines.delay
import kotlinx.datetime.LocalDate
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun AhorroScreen(
    onVolver: () -> Unit,
    abrir: (String) -> Unit,
    viewModel: AhorroViewModel = koinViewModel(),
) {
    val tablero by viewModel.tablero.collectAsStateWithLifecycle()
    val aviso by viewModel.aviso.collectAsStateWithLifecycle()
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.actualizar() }
    val t = tablero
    if (t == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }
    key(t.hogar) { ContenidoGuardian(t, aviso, viewModel, onVolver, abrir) }
}

@Composable
private fun ContenidoGuardian(
    t: Tablero,
    aviso: String,
    vm: AhorroViewModel,
    volver: () -> Unit,
    abrir: (String) -> Unit,
) {
    var filtro by rememberSaveable { mutableStateOf<Ruta?>(null) }
    var detalle by rememberSaveable { mutableStateOf<Mision?>(null) }
    var seccion by rememberSaveable { mutableStateOf("") }
    var dia by remember { mutableStateOf(t.hoy) }
    var editarSensor by remember { mutableStateOf(false) }
    val canal by vm.canal.collectAsStateWithLifecycle()
    var info by rememberSaveable { mutableStateOf(false) }
    var anterior by remember { mutableLongStateOf(t.xp) }
    var celebrar by remember { mutableStateOf("") }
    LaunchedEffect(t.xp) {
        val antes = anterior
        anterior = t.xp
        if (t.xp > antes) {
            celebrar =
                if (nivelGuardian(antes) < t.nivel) "¡Nivel ${t.nivel}! ${rangos[t.etapaActual]}"
                else "+${t.xp-antes} XP para tu represa"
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
    val siguiente = listOf(5, 10, 20).getOrNull(t.etapaActual)
    IconosClarosEnBarraDeEstado(claros = true)
    Column(Modifier.fillMaxSize().background(Fondo).verticalScroll(rememberScrollState())) {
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
        PaisajeGuardian(t.xp, t.etapaActual, gesto)
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Represa virtual · progreso en misiones", color = TintaSuave)
            val pendientes = t.aportes.count { it.pendiente }
            if (t.contexto.familia && pendientes > 0)
                Text("$pendientes aportes por sincronizar", color = TintaSuave)
            Titulo("Nivel ${t.nivel} · ${rangos[etapa(t.nivel)]}")
            val avance =
                animateFloatAsState(
                    ((t.xp - umbral(t.nivel)).toFloat() / (umbral(t.nivel + 1) - umbral(t.nivel))),
                    label = "XP",
                )
            LinearProgressIndicator(progress = { avance.value }, modifier = Modifier.fillMaxWidth())
            Text("${t.xp} / ${umbral(t.nivel+1)} XP   ·   Racha de ${t.racha} días")
            Text(
                siguiente?.let {
                    "Próxima mejora al nivel $it · ${listOf("Sendero y arboleda","Infraestructura comunitaria","Comunidad sostenible")[t.etapaActual]}"
                } ?: "Comunidad sostenible desbloqueada",
                color = TintaSuave,
            )
            AnimatedVisibility(celebrar.isNotEmpty()) {
                Text(celebrar, color = AguaProfunda, fontWeight = FontWeight.Bold)
            }
            if (t.demo) {
                Text("Reserva ficticia · ${t.contexto.reserva}")
                Row {
                    TextButton({ vm.demo(true) }) { Text("Reiniciar demo") }
                    TextButton({ vm.demo(false) }) { Text("Salir de demo") }
                }
            }
            Text(t.propuestas.first().motivo, color = TintaSuave)
            Titulo("Misiones de hoy")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Ruta.entries.forEach { ruta ->
                    val lista = diarias.filter { it.mision.ruta == ruta }
                    val color = if (ruta == Ruta.VERDE) Color(0xFF24624B) else AguaProfunda
                    Surface(
                        onClick = { filtro = if (filtro == ruta) null else ruta },
                        modifier = Modifier.weight(1f),
                        color = if (filtro == ruta) color else color.copy(alpha = .09f),
                        shape = RoundedCornerShape(16.dp),
                    ) {
                        Column(Modifier.padding(12.dp)) {
                            val tinta = if (filtro == ruta) Blanco else color
                            Text(
                                if (ruta == Ruta.VERDE) "Ruta verde" else "Ruta azul",
                                color = tinta,
                            )
                            Text(ruta.titulo, fontWeight = FontWeight.Bold, color = tinta)
                            Text(
                                "${lista.count { t.aporte(it.mision)?.activo==true }}/${lista.size} hoy",
                                color = tinta,
                            )
                        }
                    }
                }
            }
            if (filtro != null) TextButton({ filtro = null }) { Text("Ver todas") }
            fun seleccionar(p: Propuesta) {
                vm.iniciar(t, p)
                detalle = p.mision
            }
            for (p in diarias.filter { filtro == null || it.mision.ruta == filtro }) FilaMision(
                t,
                p,
            ) {
                seleccionar(p)
            }
            Text(
                "$hechas de ${diarias.size} misiones · ${t.activos.filter { it.fecha==t.hoy.toString() }.sumOf { Mision.valueOf(it.mision).xp }} XP hoy"
            )
            LinearProgressIndicator(
                progress = { hechas.toFloat() / diarias.size.coerceAtLeast(1) },
                modifier = Modifier.fillMaxWidth(),
            )
            listOf("Semana y mes", "Calendario e insignias", "Mi familia").forEach { nombre ->
                OutlinedButton(
                    { seccion = if (seccion == nombre) "" else nombre },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(nombre)
                }
                if (seccion == nombre)
                    when (nombre) {
                        "Semana y mes" ->
                            t.propuestas
                                .filter { it.mision.frecuencia != Frecuencia.DIARIA }
                                .forEach { p -> FilaMision(t, p) { seleccionar(p) } }
                        "Calendario e insignias" -> {
                            RachaSemanal(t.racha, t.hoy, t.dias)
                            Text(
                                "Mejor racha: ${mejorRacha(t.dias)} días · ${t.dias.size} días con actividad"
                            )
                            val rutasDia =
                                t.activos
                                    .groupBy { LocalDate.parse(it.fecha) }
                                    .mapValues { (_, filas) ->
                                        filas.map { Mision.valueOf(it.mision).ruta }.toSet()
                                    }
                            CalendarioAhorro(t.hoy, t.dias, rutasDia) { dia = it }
                            Text("Actividad · $dia", fontWeight = FontWeight.Bold)
                            val filas = t.activos.filter { it.fecha == dia.toString() }
                            if (filas.isEmpty()) Text("Sin actividad registrada")
                            filas.forEach {
                                val m = Mision.valueOf(it.mision)
                                Text("${m.ruta.titulo} · ${m.titulo} · ${it.autor} · ${m.xp} XP")
                            }
                            InsigniasGuardian(t)
                        }
                        else -> {
                            if (t.contexto.familia)
                                Text(
                                    "Una sola represa para el hogar. Cada hábito personal cuenta y cada misión compartida se premia una vez."
                                )
                            if (!t.demo) {
                                TextButton({ editarSensor = true }) {
                                    Text(
                                        canal?.let { "Sensor · canal $it" } ?: "Vincular sensor IoT"
                                    )
                                }
                                t.contexto.lecturaSensor?.let {
                                    Text("Última lectura del sensor: $it")
                                }
                                TextButton({ abrir(Rutas.MI_DEPOSITO) }) {
                                    Text("Ver mi depósito y sensor")
                                }
                                TextButton({ abrir(Rutas.FAMILIA) }) {
                                    Text(
                                        if (t.contexto.familia) "Gestionar familia"
                                        else "Vincular mi familia"
                                    )
                                }
                                if (t.contexto.familia)
                                    TextButton(vm::actualizar) { Text("Sincronizar aportes") }
                                if (aviso.isNotEmpty()) Text(aviso)
                            }
                        }
                    }
            }
            if (!t.demo) {
                TextButton({ abrir(Rutas.LIGA) }) { Text("Ir a Liga del Agua") }
                TextButton({ vm.demo(true) }) { Text("Probar demostración") }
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
    if (editarSensor) {
        var id by remember { mutableStateOf(canal.orEmpty()) }
        var clave by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { editarSensor = false },
            title = { Text("Canal del depósito") },
            text = {
                Column {
                    Text(
                        "Usa el canal ThingSpeak de tu sensor. En modo familia se comparte con sus integrantes."
                    )
                    OutlinedTextField(
                        id,
                        { id = it },
                        singleLine = true,
                        label = { Text("Número de canal") },
                    )
                    OutlinedTextField(
                        clave,
                        { clave = it },
                        singleLine = true,
                        label = { Text("Clave de lectura (canal privado)") },
                        visualTransformation =
                            androidx.compose.ui.text.input.PasswordVisualTransformation(),
                    )
                }
            },
            confirmButton = {
                TextButton(
                    {
                        vm.guardarCanal(id, clave)
                        editarSensor = false
                    },
                    enabled =
                        com.example.aguardapp.feature.sensor.data.CanalSensor(id, clave).valido(),
                ) {
                    Text("Guardar canal")
                }
            },
            dismissButton = { TextButton({ editarSensor = false }) { Text("Cancelar") } },
        )
    }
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

@Composable
private fun Titulo(texto: String) =
    Text(texto, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Tinta)

@Composable
private fun FilaMision(t: Tablero, p: Propuesta, abrir: () -> Unit) {
    val m = p.mision
    Surface(
        onClick = abrir,
        shape = RoundedCornerShape(16.dp),
        color = Blanco,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(
                "${m.ruta.titulo} · ${m.frecuencia.name.lowercase()} · ${m.xp} XP",
                color = TintaSuave,
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                val icono =
                    when (m) {
                        Mision.RECIBO -> com.example.aguardapp.R.drawable.ic_recibo
                        Mision.FAMILIA -> com.example.aguardapp.R.drawable.ic_familia
                        else ->
                            if (m.ruta == Ruta.VERDE) com.example.aguardapp.R.drawable.ic_ahorro
                            else com.example.aguardapp.R.drawable.ic_represa
                    }
                Icon(
                    androidx.compose.ui.res.painterResource(icono),
                    null,
                    Modifier.size(22.dp),
                    tint = AguaProfunda,
                )
                Text(m.titulo, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Tinta)
            }
            Text(
                if (t.aporte(m)?.activo == true) "Completada · ${t.aporte(m)?.autor}"
                else m.instruccion,
                color = TintaSuave,
            )
        }
    }
}
