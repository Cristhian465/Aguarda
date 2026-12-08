package com.example.aguardapp.feature.sensor.presentation

import android.Manifest
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import java.util.Locale
import org.koin.compose.viewmodel.koinViewModel
import com.example.aguardapp.core.ui.theme.AguaMedia
import com.example.aguardapp.core.ui.theme.Coral
import com.example.aguardapp.core.ui.theme.Divisor
import com.example.aguardapp.core.ui.theme.Tinta
import com.example.aguardapp.core.ui.theme.TintaSuave
import com.example.aguardapp.feature.deposito.presentation.componentes.BotonPrincipal
import com.example.aguardapp.feature.deposito.presentation.componentes.BotonSecundario
import com.example.aguardapp.feature.deposito.presentation.componentes.TarjetaBlanca
import com.example.aguardapp.feature.sensor.domain.model.CAPACIDAD_TANQUE_LITROS
import com.example.aguardapp.feature.sensor.domain.model.EstadoSensorTanque
import com.example.aguardapp.feature.sensor.domain.model.PuntoCalibracion

@Composable
fun TarjetaSensor(modifier: Modifier = Modifier, viewModel: SensorTanqueViewModel = koinViewModel()) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    var calibrando by rememberSaveable { mutableStateOf(false) }
    val context = LocalContext.current
    var permisoDenegado by rememberSaveable { mutableStateOf(false) }
    val pedirPermiso = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { concedido ->
        permisoDenegado = !concedido
        if (concedido) viewModel.onConectar()
    }

    TarjetaBlanca(modifier) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(
                if (calibrando) "Calibrar sensor" else "Sensor del tanque",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.ExtraBold,
                color = Tinta
            )
            if (calibrando) {
                TextButton({ calibrando = false }) { Text("Volver", color = AguaMedia, fontWeight = FontWeight.Bold) }
            }
        }
        if (calibrando) {
            PasosCalibracion(estado, viewModel::onCalibrar, viewModel::onBorrarCalibracion)
        } else {
            NivelDelTanque(estado)
            Separador()
            ConexionBluetooth(
                estado = estado,
                permisoDenegado = permisoDenegado,
                onVincular = { context.startActivity(Intent(Settings.ACTION_BLUETOOTH_SETTINGS)) },
                onConectar = {
                    permisoDenegado = false
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) pedirPermiso.launch(Manifest.permission.BLUETOOTH_CONNECT)
                    else viewModel.onConectar()
                },
                onDesconectar = viewModel::onDesconectar
            )
            BotonSecundario("Calibrar sensor", { calibrando = true }, Modifier.padding(top = 8.dp), color = AguaMedia)
            estado.aviso?.let { TextoSecundario(it) }
        }
    }
}

@Composable
private fun NivelDelTanque(estado: EstadoSensorTanque) {
    Text(
        estado.litros?.let { "${formato(it)} L" } ?: "— L",
        Modifier.padding(top = 4.dp),
        style = MaterialTheme.typography.headlineMedium,
        fontWeight = FontWeight.ExtraBold,
        color = AguaMedia
    )
    TextoSecundario("de ${formato(CAPACIDAD_TANQUE_LITROS)} L")
    TextoSecundario(estado.distanciaCm?.let { "Distancia: ${formato(it)} cm" } ?: "Esperando datos del sensor")
    if (estado.conectado && estado.distanciaCm != null && estado.litros == null) {
        TextoSecundario("Calibra el sensor para ver los litros.")
    }
}

@Composable
private fun ConexionBluetooth(
    estado: EstadoSensorTanque,
    permisoDenegado: Boolean,
    onVincular: () -> Unit,
    onConectar: () -> Unit,
    onDesconectar: () -> Unit
) {
    Text("Bluetooth", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = Tinta)
    TextoSecundario(estado.estado)
    TextoSecundario("Primero vincula Aguarda-Tanque en los ajustes Bluetooth del teléfono.")
    if (permisoDenegado) TextoSecundario("Permite dispositivos cercanos en los ajustes de la app.", Coral)
    Column(Modifier.padding(top = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        BotonSecundario("1. Vincular Bluetooth", onVincular, color = AguaMedia)
        if (estado.conectado || estado.conectando) {
            BotonSecundario(if (estado.conectando) "Cancelar conexión" else "Desconectar", onDesconectar, color = Coral)
        } else {
            BotonPrincipal("2. Conectar sensor", onConectar)
        }
    }
}

@Composable
private fun PasosCalibracion(
    estado: EstadoSensorTanque,
    onCalibrar: (PuntoCalibracion) -> Unit,
    onBorrar: () -> Unit
) {
    TextoSecundario("Haz los tres pasos en orden. Mantén el agua quieta mientras se toman 10 lecturas.")
    TextoSecundario(estado.estado)
    estado.distanciaCm?.let { TextoSecundario("Distancia actual: ${formato(it)} cm") }
    val habilitado = estado.conectado && estado.distanciaCm != null && estado.progreso == null
    PuntoCalibracion.entries.forEach { punto ->
        Separador()
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Column(Modifier.weight(1f)) {
                Text(punto.paso, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = Tinta)
                TextoSecundario(estado.puntos.distancia(punto)?.let { "${formato(it)} cm guardados" } ?: "Pendiente")
            }
            TextButton({ onCalibrar(punto) }, enabled = habilitado) {
                Text("Calibrar", fontWeight = FontWeight.Bold)
            }
        }
    }
    estado.progreso?.let { TextoSecundario("Midiendo ${it.punto}: ${it.muestras}/10", AguaMedia) }
    estado.aviso?.let { TextoSecundario(it) }
    BotonSecundario(
        "Borrar calibración y empezar de nuevo",
        onBorrar,
        Modifier.padding(top = 8.dp),
        color = Coral
    )
}

@Composable
private fun Separador() {
    HorizontalDivider(Modifier.padding(vertical = 8.dp), color = Divisor)
}

@Composable
private fun TextoSecundario(texto: String, color: Color = TintaSuave) {
    Text(texto, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium, color = color)
}

private fun formato(valor: Double): String = String.format(Locale.getDefault(), "%.2f", valor)
