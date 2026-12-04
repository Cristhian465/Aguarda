package com.example.aguardapp.core.ui.componentes

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.aguardapp.R
import com.example.aguardapp.core.ui.theme.AguaMedia
import com.example.aguardapp.core.ui.theme.Blanco
import com.example.aguardapp.core.ui.theme.Tinta
import com.example.aguardapp.core.ui.theme.TintaSuave

enum class Tono(val fondo: Color, val tinta: Color) {
    AZUL(Color(0xFFDDF0FC), Color(0xFF1B3554)),
    VERDE(Color(0xFFE1F1E8), Color(0xFF24624B)),
    OCRE(Color(0xFFFCEBD6), Color(0xFFB8661C)),
    LILA(Color(0xFFE9E7F8), Color(0xFF4B4796)),
    CORAL(Color(0xFFFCE3DB), Color(0xFFB8401F))
}

fun Modifier.sombraSuave(forma: Shape, elevacion: Dp = 8.dp): Modifier =
    shadow(elevacion, forma, ambientColor = AguaMedia.copy(alpha = 0.08f), spotColor = AguaMedia.copy(alpha = 0.12f))

@Composable
fun IconoTono(@DrawableRes icono: Int, tono: Tono, tamano: Dp = 48.dp) {
    Box(Modifier.size(tamano).background(tono.fondo, CircleShape), contentAlignment = Alignment.Center) {
        Icon(painterResource(icono), null, Modifier.size(tamano / 2), tint = tono.tinta)
    }
}

data class Acceso(
    val titulo: String,
    val detalle: String,
    @param:DrawableRes val icono: Int,
    val tono: Tono,
    val alTocar: () -> Unit
)

@Composable
fun TarjetaAcceso(acceso: Acceso, modifier: Modifier = Modifier) {
    val forma = MaterialTheme.shapes.large
    Surface(
        onClick = acceso.alTocar,
        modifier = modifier.heightIn(min = 150.dp).sombraSuave(forma),
        shape = forma,
        color = Blanco
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            IconoTono(acceso.icono, acceso.tono)
            Spacer(Modifier.height(8.dp))
            Text(acceso.titulo, style = MaterialTheme.typography.titleMedium, color = Tinta)
            Text(acceso.detalle, style = MaterialTheme.typography.bodySmall, color = TintaSuave)
        }
    }
}

@Composable
fun CuadriculaAccesos(accesos: List<Acceso>, modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        accesos.chunked(2).forEach { fila ->
            Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                fila.forEach { TarjetaAcceso(it, Modifier.weight(1f).fillMaxHeight()) }
                if (fila.size == 1) Box(Modifier.weight(1f))
            }
        }
    }
}

@Composable
fun FilaAcceso(acceso: Acceso, modifier: Modifier = Modifier) {
    val forma = MaterialTheme.shapes.large
    Surface(
        onClick = acceso.alTocar,
        modifier = modifier.fillMaxWidth().sombraSuave(forma, 6.dp),
        shape = forma,
        color = Blanco
    ) {
        Row(
            Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            IconoTono(acceso.icono, acceso.tono, 44.dp)
            Column(Modifier.weight(1f)) {
                Text(acceso.titulo, style = MaterialTheme.typography.titleSmall, color = Tinta, maxLines = 1, overflow = TextOverflow.Ellipsis)
                if (acceso.detalle.isNotEmpty()) {
                    Text(acceso.detalle, style = MaterialTheme.typography.bodySmall, color = TintaSuave, maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
            }
            Icon(painterResource(R.drawable.ic_atras), null, Modifier.size(18.dp).rotate(180f), tint = acceso.tono.tinta)
        }
    }
}
