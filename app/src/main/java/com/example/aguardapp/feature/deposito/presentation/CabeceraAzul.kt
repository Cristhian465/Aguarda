package com.example.aguardapp.feature.deposito.presentation

import com.example.aguardapp.core.ui.componentes.escalaAlPresionar
import androidx.compose.runtime.remember
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.LocalIndication
import com.example.aguardapp.core.ui.theme.AguaClara
import com.example.aguardapp.R
import androidx.compose.ui.res.painterResource
import androidx.compose.material3.Icon
import androidx.compose.ui.semantics.Role
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.aguardapp.core.ui.theme.AguaMedia
import com.example.aguardapp.core.ui.theme.Blanco
import com.example.aguardapp.core.ui.theme.IconosClarosEnBarraDeEstado

@Composable
internal fun CabeceraAzul(
    titulo: String,
    contexto: String,
    onVolver: () -> Unit,
    espacioInferior: Dp = 24.dp,
    accion: @Composable () -> Unit = {},
    contenido: @Composable ColumnScope.() -> Unit = {}
) {
    IconosClarosEnBarraDeEstado(claros = true)
    Column(
        Modifier.fillMaxWidth()
            .background(AguaMedia)
            .statusBarsPadding()
            .padding(start = 16.dp, end = 20.dp, top = 8.dp, bottom = espacioInferior)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            val fuente = remember { MutableInteractionSource() }
            Box(
                Modifier.size(48.dp).escalaAlPresionar(fuente).clip(CircleShape).background(Blanco.copy(alpha = 0.14f))
                    .clickable(fuente, LocalIndication.current, role = Role.Button, onClick = onVolver),
                contentAlignment = Alignment.Center
            ) {
                Icon(painterResource(R.drawable.ic_atras), contentDescription = "Volver a Inicio", modifier = Modifier.size(22.dp), tint = Blanco)
            }
            Column(Modifier.weight(1f).padding(end = 12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(contexto, style = MaterialTheme.typography.labelMedium, color = AguaClara, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    titulo,
                    style = MaterialTheme.typography.titleLarge,
                    color = Blanco,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            accion()
        }
        contenido()
    }
}
