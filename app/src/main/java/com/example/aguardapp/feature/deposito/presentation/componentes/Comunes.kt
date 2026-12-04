package com.example.aguardapp.feature.deposito.presentation.componentes

import com.example.aguardapp.core.ui.componentes.escalaAlPresionar
import androidx.compose.runtime.remember
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.layout.heightIn
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.shadow
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.aguardapp.R
import com.example.aguardapp.core.ui.theme.AguaClara
import com.example.aguardapp.core.ui.theme.AguaMedia
import com.example.aguardapp.core.ui.theme.Blanco
import com.example.aguardapp.core.ui.theme.Coral
import com.example.aguardapp.core.ui.theme.IconosClarosEnBarraDeEstado
import com.example.aguardapp.core.ui.theme.Tinta
import com.example.aguardapp.core.ui.theme.TintaTenue

@Composable
fun BarraSuperior(titulo: String, subtitulo: String, onVolver: (() -> Unit)?) {
    IconosClarosEnBarraDeEstado(claros = true)
    Row(
        Modifier.fillMaxWidth()
            .background(AguaMedia)
            .statusBarsPadding()
            .padding(start = 16.dp, end = 20.dp, top = 8.dp, bottom = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (onVolver != null) {
            val fuente = remember { MutableInteractionSource() }
            Box(
                Modifier.size(48.dp).escalaAlPresionar(fuente).clip(CircleShape).background(Blanco.copy(alpha = 0.14f))
                    .clickable(fuente, LocalIndication.current, role = Role.Button, onClick = onVolver),
                contentAlignment = Alignment.Center
            ) {
                Icon(painterResource(R.drawable.ic_atras), contentDescription = "Volver", modifier = Modifier.size(22.dp), tint = Blanco)
            }
        }
        Column(Modifier.padding(start = if (onVolver == null) 4.dp else 0.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(titulo, style = MaterialTheme.typography.titleLarge, color = Blanco, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(subtitulo, style = MaterialTheme.typography.bodySmall, color = AguaClara, maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
fun BotonPrincipal(
    texto: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    color: Color = AguaMedia,
    habilitado: Boolean = true
) {
    val fuente = remember { MutableInteractionSource() }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .escalaAlPresionar(fuente)
            .clip(CircleShape)
            .background(if (habilitado) color else TintaTenue)
            .clickable(fuente, LocalIndication.current, enabled = habilitado, role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(texto, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Blanco, textAlign = TextAlign.Center)
    }
}

@Composable
fun BotonSecundario(texto: String, onClick: () -> Unit, modifier: Modifier = Modifier, color: Color = Coral) {
    val fuente = remember { MutableInteractionSource() }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .escalaAlPresionar(fuente)
            .clip(CircleShape)
            .background(color.copy(alpha = 0.08f))
            .border(1.5.dp, color.copy(alpha = 0.55f), CircleShape)
            .clickable(fuente, LocalIndication.current, role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(texto, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = color, textAlign = TextAlign.Center)
    }
}

@Composable
fun TarjetaBlanca(modifier: Modifier = Modifier, padding: Int = 18, contenido: @Composable () -> Unit) {
    Column(
        modifier.fillMaxWidth()
            .shadow(10.dp, MaterialTheme.shapes.large, ambientColor = AguaMedia.copy(alpha = 0.10f), spotColor = AguaMedia.copy(alpha = 0.14f))
            .clip(MaterialTheme.shapes.large).background(Blanco).padding(padding.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) { contenido() }
}

@Composable
fun AvisoDeError(mensaje: String, onCerrar: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier.fillMaxWidth().clip(MaterialTheme.shapes.medium).background(Blanco)
            .border(1.5.dp, Coral, MaterialTheme.shapes.medium).padding(start = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(mensaje, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium, color = Tinta)
        TextButton(onClick = onCerrar) { Text("Cerrar", style = MaterialTheme.typography.labelLarge, color = AguaMedia) }
    }
}

@Composable
fun TextoDeError(mensaje: String?) {
    if (mensaje == null) return
    Text(
        mensaje,
        Modifier.padding(start = 4.dp, top = 2.dp),
        style = MaterialTheme.typography.bodySmall, color = Coral
    )
}

@Composable
fun CampoDeHora(digitos: String, onCambiar: (String) -> Unit, error: String?, modifier: Modifier = Modifier) {
    Column(modifier) {
        OutlinedTextField(
            value = digitos,
            onValueChange = { texto -> onCambiar(texto.filter { it.isDigit() }.take(4)) },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Hora (24 h)") },
            singleLine = true,
            isError = error != null,
            visualTransformation = MascaraDeHora,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            shape = MaterialTheme.shapes.medium
        )
        TextoDeError(error)
    }
}

private object MascaraDeHora : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val digitos = text.text
        if (digitos.length <= 2) return TransformedText(text, OffsetMapping.Identity)
        val conPuntos = digitos.take(2) + ":" + digitos.drop(2)
        val mapeo = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int = if (offset <= 2) offset else offset + 1
            override fun transformedToOriginal(offset: Int): Int = if (offset <= 2) offset else offset - 1
        }
        return TransformedText(AnnotatedString(conPuntos), mapeo)
    }
}
