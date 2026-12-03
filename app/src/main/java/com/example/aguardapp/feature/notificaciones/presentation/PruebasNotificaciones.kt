package com.example.aguardapp.feature.notificaciones.presentation

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import org.koin.compose.viewmodel.koinViewModel
import com.example.aguardapp.core.ui.theme.TintaSuave
import com.example.aguardapp.feature.notificaciones.domain.model.TipoNotificacion

private val PRUEBAS = listOf(
    TipoNotificacion.AGUA_REGRESO to "Volvió el agua",
    TipoNotificacion.TANQUE_LLENO to "Tanque lleno",
    TipoNotificacion.TANQUE_BAJO to "Tanque al 20 %",
    TipoNotificacion.NUEVO_AVISO to "Nuevo aviso",
    TipoNotificacion.RACHA to "Racha"
)

@Composable
fun PruebasNotificaciones(viewModel: NotificacionesViewModel = koinViewModel()) {
    val context = LocalContext.current
    var pendiente by remember { mutableStateOf<TipoNotificacion?>(null) }
    val solicitar = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        viewModel.onPermisoSolicitado()
        pendiente?.let(viewModel::onProbar)
        pendiente = null
    }
    fun probar(tipo: TipoNotificacion) {
        val falta = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        if (falta) {
            pendiente = tipo
            solicitar.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            viewModel.onProbar(tipo)
        }
    }

    OutlinedCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Pruebas de notificaciones", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(
                "Toca un botón para enviar una notificación de ejemplo y comprobar que llega.",
                style = MaterialTheme.typography.bodyMedium,
                color = TintaSuave
            )
            PRUEBAS.chunked(2).forEach { fila ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    fila.forEach { (tipo, etiqueta) ->
                        OutlinedButton(onClick = { probar(tipo) }, modifier = Modifier.weight(1f)) {
                            Text(etiqueta, textAlign = TextAlign.Center, maxLines = 1)
                        }
                    }
                    if (fila.size == 1) Box(Modifier.weight(1f))
                }
            }
        }
    }
}
