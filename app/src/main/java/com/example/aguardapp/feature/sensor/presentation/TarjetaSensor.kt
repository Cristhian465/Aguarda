package com.example.aguardapp.feature.sensor.presentation

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.viewmodel.koinViewModel
import com.example.aguardapp.core.ui.theme.AguaMedia
import com.example.aguardapp.core.ui.theme.Coral
import com.example.aguardapp.core.ui.theme.Tinta
import com.example.aguardapp.core.ui.theme.TintaSuave
import com.example.aguardapp.core.ui.theme.TintaTenue
import com.example.aguardapp.feature.deposito.presentation.componentes.TarjetaBlanca
import com.example.aguardapp.feature.deposito.presentation.formatearMiles
import com.example.aguardapp.feature.sensor.data.bluetooth.permisosBluetooth
import com.example.aguardapp.feature.sensor.data.bluetooth.tienePermisosBluetooth
import com.example.aguardapp.feature.sensor.domain.model.ConexionBluetooth
import com.example.aguardapp.feature.sensor.domain.model.FuenteSensor

@Composable
fun TarjetaSensor(modifier: Modifier = Modifier, viewModel: SensorViewModel = koinViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    TarjetaBlanca(modifier) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Sensor del tanque", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.ExtraBold, color = Tinta)
            uiState.antiguedad?.let { Text(it, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium, color = TintaTenue) }
        }
        if (uiState.fuente == FuenteSensor.BLUETOOTH) {
            ControlBluetooth(uiState.conexion, viewModel::onConectarBluetooth, viewModel::onDesconectarBluetooth)
        }
        val porcentaje = uiState.porcentaje
        when {
            uiState.cargando -> TextoSecundario("Consultando el sensor…", TintaSuave)
            porcentaje == null -> {
                if (uiState.fuente == FuenteSensor.INTERNET) TextoSecundario(uiState.error ?: "Sin lecturas del sensor", Coral)
            }
            else -> {
                val litros = uiState.litros?.let { " · ${formatearMiles(it)} L" } ?: ""
                Text("$porcentaje %$litros", Modifier.padding(top = 4.dp), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = AguaMedia)
                if (uiState.fuente == FuenteSensor.INTERNET) {
                    uiState.error?.let { TextoSecundario("Última lectura conocida · $it", Coral) }
                }
                if (uiState.litros != null) {
                    TextButton(viewModel::onUsarMedicion, enabled = !uiState.guardando) {
                        Text(
                            if (uiState.guardando) "Actualizando…" else "Usar esta medición como nivel actual",
                            style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, color = AguaMedia
                        )
                    }
                }
            }
        }
        uiState.mensaje?.let { TextoSecundario(it, TintaSuave) }
    }
}

@Composable
private fun ControlBluetooth(conexion: ConexionBluetooth, onConectar: () -> Unit, onDesconectar: () -> Unit) {
    val context = LocalContext.current
    val pedirPermisos = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { respuesta ->
        if (respuesta.values.all { it }) onConectar()
    }
    val conectarConPermiso = {
        if (tienePermisosBluetooth(context)) onConectar() else pedirPermisos.launch(permisosBluetooth())
    }
    val (texto, color) = when (conexion) {
        ConexionBluetooth.Desconectado -> "Sin conectar" to TintaSuave
        ConexionBluetooth.Buscando -> "Buscando el sensor…" to TintaSuave
        ConexionBluetooth.Conectando -> "Conectando…" to TintaSuave
        is ConexionBluetooth.Conectado -> "Conectado a ${conexion.nombre}" to AguaMedia
        is ConexionBluetooth.Fallo -> conexion.motivo to Coral
    }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(texto, Modifier.weight(1f), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, color = color)
        when (conexion) {
            is ConexionBluetooth.Conectado -> BotonTexto("Desconectar", onDesconectar)
            ConexionBluetooth.Buscando, ConexionBluetooth.Conectando -> BotonTexto("Cancelar", onDesconectar)
            else -> BotonTexto("Conectar", conectarConPermiso)
        }
    }
}

@Composable
private fun BotonTexto(texto: String, onClick: () -> Unit) {
    TextButton(onClick) {
        Text(texto, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = AguaMedia)
    }
}

@Composable
private fun TextoSecundario(texto: String, color: Color) {
    Text(texto, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium, color = color)
}
