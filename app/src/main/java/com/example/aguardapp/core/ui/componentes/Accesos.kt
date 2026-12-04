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
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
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
fun IconoTono(@DrawableRes icono: Int, tono: Tono, tamano: Dp = 48.dp, fondo: Color = tono.fondo) {
    Box(Modifier.size(tamano).background(fondo, RoundedCornerShape(32)), contentAlignment = Alignment.Center) {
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
fun TarjetaAcceso(acceso: Acceso, modifier: Modifier = Modifier, ancha: Boolean = false) {
    val forma = MaterialTheme.shapes.large
    val fuente = remember { MutableInteractionSource() }
    Surface(
        onClick = acceso.alTocar,
        modifier = modifier.heightIn(min = if (ancha) 96.dp else 148.dp).escalaAlPresionar(fuente),
        shape = forma,
        color = acceso.tono.fondo,
        interactionSource = fuente
    ) {
        Box {
            Icon(
                painterResource(acceso.icono),
                null,
                Modifier.align(Alignment.BottomEnd).offset(x = 18.dp, y = 18.dp).size(92.dp),
                tint = acceso.tono.tinta.copy(alpha = 0.08f)
            )
            if (ancha) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    IconoTono(acceso.icono, acceso.tono, 44.dp, fondo = Blanco)
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(acceso.titulo, style = MaterialTheme.typography.titleMedium, color = acceso.tono.tinta)
                        Text(acceso.detalle, style = MaterialTheme.typography.bodySmall, color = Tinta.copy(alpha = 0.62f))
                    }
                }
            } else {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    IconoTono(acceso.icono, acceso.tono, 44.dp, fondo = Blanco)
                    Spacer(Modifier.height(10.dp))
                    Text(acceso.titulo, style = MaterialTheme.typography.titleMedium, color = acceso.tono.tinta)
                    Text(acceso.detalle, style = MaterialTheme.typography.bodySmall, color = Tinta.copy(alpha = 0.62f))
                }
            }
        }
    }
}

@Composable
fun CuadriculaAccesos(accesos: List<Acceso>, modifier: Modifier = Modifier) {
    var animar by rememberSaveable { mutableStateOf(true) }
    LaunchedEffect(Unit) { animar = false }
    val primeraVez = remember { animar }
    Column(modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        accesos.chunked(2).forEachIndexed { f, fila ->
            Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                fila.forEachIndexed { c, acceso ->
                    TarjetaAcceso(acceso, Modifier.weight(1f).fillMaxHeight().entradaEscalonada(f * 2 + c, primeraVez), ancha = fila.size == 1)
                }
            }
        }
    }
}

@Composable
fun FilaAcceso(acceso: Acceso, modifier: Modifier = Modifier) {
    val forma = MaterialTheme.shapes.large
    val fuente = remember { MutableInteractionSource() }
    Surface(
        onClick = acceso.alTocar,
        modifier = modifier.fillMaxWidth().escalaAlPresionar(fuente).sombraSuave(forma, 6.dp),
        shape = forma,
        color = Blanco,
        interactionSource = fuente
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
            Box(Modifier.size(32.dp).background(acceso.tono.fondo, CircleShape), contentAlignment = Alignment.Center) {
                Icon(painterResource(R.drawable.ic_atras), null, Modifier.size(16.dp).rotate(180f), tint = acceso.tono.tinta)
            }
        }
    }
}
