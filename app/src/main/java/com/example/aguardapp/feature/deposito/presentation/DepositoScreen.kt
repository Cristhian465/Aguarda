package com.example.aguardapp.feature.deposito.presentation

import androidx.compose.ui.draw.shadow
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.viewmodel.koinViewModel
import com.example.aguardapp.R
import com.example.aguardapp.core.ui.componentes.Acceso
import com.example.aguardapp.core.ui.componentes.FilaAcceso
import com.example.aguardapp.core.ui.componentes.Tono
import com.example.aguardapp.core.ui.componentes.sombraSuave
import com.example.aguardapp.core.ui.theme.AguaSuave
import com.example.aguardapp.core.ui.theme.AguaMedia
import com.example.aguardapp.core.ui.theme.Blanco
import com.example.aguardapp.core.ui.theme.Coral
import com.example.aguardapp.core.ui.theme.Divisor
import com.example.aguardapp.core.ui.theme.IconosClarosEnBarraDeEstado
import com.example.aguardapp.core.ui.theme.Tinta
import com.example.aguardapp.core.ui.theme.TintaSuave
import com.example.aguardapp.core.ui.theme.TintaTenue
import com.example.aguardapp.feature.deposito.presentation.componentes.BotonPrincipal
import com.example.aguardapp.feature.deposito.presentation.componentes.BotonSecundario
import com.example.aguardapp.feature.deposito.presentation.componentes.IndicadorNivelReservorio
import com.example.aguardapp.feature.deposito.presentation.componentes.TarjetaBlanca
import com.example.aguardapp.feature.sensor.presentation.TarjetaFuga
import com.example.aguardapp.feature.sensor.presentation.TarjetaSensor

private val MARGEN = Modifier.padding(horizontal = 24.dp)

@Composable
fun DepositoScreen(
    onVolver: () -> Unit,
    onRegistrarLlenado: (TipoLlenado) -> Unit,
    onQueRecortar: () -> Unit,
    onSinAgua: () -> Unit,
    onEditarHogar: () -> Unit,
    onAvisos: () -> Unit,
    viewModel: DepositoViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    if (uiState.cargando) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        return
    }
    val vista = uiState.vista
    Column(
        Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).verticalScroll(rememberScrollState()).padding(bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (vista == null) {
            SinDatos(onEditarHogar, onVolver)
        } else {
            Encabezado(vista, onEditarHogar, onVolver)
            Proyeccion(vista, MARGEN)
            Consumo(vista, MARGEN)
        }
        TarjetaSensor(MARGEN)
        TarjetaFuga(MARGEN)
        BotonPrincipal("Registrar llenado completo", { onRegistrarLlenado(TipoLlenado.COMPLETO) }, MARGEN)
        BotonSecundario("Registrar llenado parcial", { onRegistrarLlenado(TipoLlenado.PARCIAL) }, MARGEN, color = AguaMedia)
        if (vista != null && vista.deficitLitros > 0) {
            FilaAcceso(
                Acceso(if (vista.faltanConRecortes != null) "Ver mis recortes" else "¿Qué puedo recortar?", "Ideas para que te alcance el agua", R.drawable.ic_ahorro, Tono.OCRE, onQueRecortar),
                MARGEN
            )
        }
        FilaAcceso(Acceso("Ver avisos", "Lo que pasa con tu depósito", R.drawable.ic_campana, Tono.AZUL, onAvisos), MARGEN)
        if (vista != null) {
            FilaAcceso(Acceso("Me quedé sin agua", "Antes de lo previsto: ajusta tu estimación", R.drawable.ic_gota, Tono.CORAL, onSinAgua), MARGEN)
        }
    }
}

@Composable
private fun SinDatos(onEditarHogar: () -> Unit, onVolver: () -> Unit) {
    IconosClarosEnBarraDeEstado(claros = false)
    Column(Modifier.fillMaxWidth().statusBarsPadding().padding(24.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        VolverAlInicio(onVolver, tint = Tinta)
        Text("Mi depósito", style = MaterialTheme.typography.headlineMedium)
        Text("Aún no tenemos datos de tu depósito. Registra tu primer llenado para ver cuánto te queda.", style = MaterialTheme.typography.bodyLarge, color = TintaSuave)
        TextButton(onEditarHogar) { Text("Editar mi hogar", style = MaterialTheme.typography.labelLarge, color = AguaMedia) }
    }
}

@Composable
private fun Encabezado(vista: DepositoVista, onEditarHogar: () -> Unit, onVolver: () -> Unit) {
    CabeceraAzul(
        titulo = vista.subtituloHogar,
        contexto = vista.saludo,
        onVolver = onVolver,
        espacioInferior = 40.dp,
        accion = {
            Box(
                Modifier.size(48.dp).clip(MaterialTheme.shapes.medium).background(AguaSuave).clickable(role = Role.Button, onClick = onEditarHogar),
                contentAlignment = Alignment.Center
            ) {
                Icon(painterResource(R.drawable.ic_ajustes), contentDescription = "Editar mi hogar", modifier = Modifier.size(20.dp), tint = Blanco)
            }
        }
    ) {
        Spacer(Modifier.height(30.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(22.dp), verticalAlignment = Alignment.CenterVertically) {
            IndicadorNivelReservorio(vista.porcentaje / 100f)
            Column {
                Text("${vista.porcentaje} %", style = MaterialTheme.typography.displayLarge, color = Blanco)
                Text("del tanque disponible", style = MaterialTheme.typography.bodyMedium, color = Blanco)
                Spacer(Modifier.height(10.dp))
                Text("${formatearMiles(vista.nivelLitros)} L de ${formatearMiles(vista.capacidadLitros)} L", style = MaterialTheme.typography.bodyMedium, color = Blanco)
            }
        }
        Spacer(Modifier.height(28.dp))
        Text(vista.textoLlenado, style = MaterialTheme.typography.bodySmall, color = Blanco)
    }
}

@Composable
private fun Proyeccion(vista: DepositoVista, modifier: Modifier) {
    TarjetaBlanca(modifier) {
        Text("Proyección de hoy", style = MaterialTheme.typography.titleMedium, color = Tinta)
        HorizontalDivider(Modifier.padding(vertical = 6.dp), color = Divisor)
        FilaDeDato("Nivel actual", "${formatearMiles(vista.nivelLitros)} L", Tinta)
        FilaDeDato("Te alcanza hasta", vista.textoAgotamiento, Tinta)
        FilaDeDato("Próximo llenado", vista.textoProximoLlenado, Tinta)
        FilaDeDato("Déficit", "${formatearMiles(vista.deficitLitros)} L", if (vista.deficitLitros > 0) Coral else Tinta)
        vista.faltanConRecortes?.let { faltan ->
            if (faltan == 0) FilaDeDato("Con tus recortes", "alcanza", AguaMedia)
            else FilaDeDato("Con tus recortes", "faltan ${formatearMiles(faltan)} L", Coral)
        }
    }
}

@Composable
private fun FilaDeDato(etiqueta: String, valor: String, colorValor: Color) {
    Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(etiqueta, style = MaterialTheme.typography.bodyMedium, color = TintaSuave)
        Text(valor, style = MaterialTheme.typography.labelLarge, color = colorValor)
    }
}

@Composable
private fun Consumo(vista: DepositoVista, modifier: Modifier) {
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Cifra("${vista.consumoLitrosPorHora}", "L/h", "consumo estimado")
        Cifra(vista.litrosPorHabitanteDia?.toString() ?: "—", "L/hab·día", "tu promedio")
    }
}

@Composable
private fun RowScope.Cifra(cifra: String, unidad: String, descripcion: String) {
    Column(Modifier.weight(1f).sombraSuave(MaterialTheme.shapes.large).clip(MaterialTheme.shapes.large).background(Blanco).padding(16.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(3.dp), verticalAlignment = Alignment.Bottom) {
            Text(cifra, style = MaterialTheme.typography.headlineSmall, color = AguaMedia)
            Text(unidad, Modifier.padding(bottom = 4.dp), style = MaterialTheme.typography.labelMedium, color = TintaTenue)
        }
        Text(descripcion, style = MaterialTheme.typography.bodySmall, color = TintaSuave)
    }
}

@Composable
internal fun VolverAlInicio(onVolver: () -> Unit, tint: androidx.compose.ui.graphics.Color = Blanco) {
    IconButton(onClick = onVolver) {
        Icon(painterResource(R.drawable.ic_atras), contentDescription = "Volver a Inicio", tint = tint)
    }
}
