package com.example.aguardapp.core.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val SuperficieBaja = Color(0xFFFAFCFE)
private val SuperficieMedia = Color(0xFFEEF4F9)
private val SuperficieMasAlta = Color(0xFFDCE7F1)
private val Contorno = Color(0xFF8AA2B8)
private val OcreClaro = Color(0xFFFCEBD6)
private val CoralClaro = Color(0xFFFCE3DB)

private val esquemaClaro = lightColorScheme(
    primary = AguaMedia,
    onPrimary = Blanco,
    primaryContainer = AguaClara,
    onPrimaryContainer = AguaMedia,
    inversePrimary = AguaClara,
    secondary = Agua,
    onSecondary = Blanco,
    secondaryContainer = Tenue,
    onSecondaryContainer = AguaMedia,
    tertiary = Ocre,
    onTertiary = Blanco,
    tertiaryContainer = OcreClaro,
    onTertiaryContainer = Tinta,
    error = Coral,
    onError = Blanco,
    errorContainer = CoralClaro,
    onErrorContainer = CoralOscuro,
    background = Fondo,
    onBackground = Tinta,
    surface = Blanco,
    onSurface = Tinta,
    surfaceVariant = Tenue,
    onSurfaceVariant = TintaSuave,
    surfaceTint = AguaMedia,
    inverseSurface = AguaMedia,
    inverseOnSurface = Blanco,
    outline = Contorno,
    outlineVariant = Divisor,
    surfaceBright = Blanco,
    surfaceDim = SuperficieMasAlta,
    surfaceContainerLowest = Blanco,
    surfaceContainerLow = SuperficieBaja,
    surfaceContainer = SuperficieMedia,
    surfaceContainerHigh = Tenue,
    surfaceContainerHighest = SuperficieMasAlta
)

private val formas = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun AguardAppTheme(content: @Composable () -> Unit) {
    val fuente = FuenteTexto
    val tipografia = remember(fuente) { tipografiaCon(fuente) }
    MaterialTheme(colorScheme = esquemaClaro, typography = tipografia, shapes = formas, content = content)
}

private fun tipografiaCon(fuente: FontFamily): Typography {
    fun estilo(tamano: Int, alto: Int, peso: FontWeight, espaciado: Double = 0.0) = TextStyle(
        fontFamily = fuente,
        fontSize = tamano.sp,
        lineHeight = alto.sp,
        fontWeight = peso,
        letterSpacing = espaciado.sp
    )
    return Typography(
        displayLarge = estilo(57, 64, FontWeight.ExtraBold, -0.5),
        displayMedium = estilo(45, 52, FontWeight.ExtraBold, -0.5),
        displaySmall = estilo(36, 44, FontWeight.ExtraBold, -0.25),
        headlineLarge = estilo(32, 40, FontWeight.ExtraBold, -0.25),
        headlineMedium = estilo(28, 36, FontWeight.Bold),
        headlineSmall = estilo(24, 32, FontWeight.Bold),
        titleLarge = estilo(22, 28, FontWeight.Bold),
        titleMedium = estilo(16, 24, FontWeight.Bold, 0.1),
        titleSmall = estilo(14, 20, FontWeight.SemiBold, 0.1),
        bodyLarge = estilo(16, 24, FontWeight.Medium, 0.15),
        bodyMedium = estilo(14, 20, FontWeight.Medium, 0.15),
        bodySmall = estilo(12, 16, FontWeight.Medium, 0.2),
        labelLarge = estilo(14, 20, FontWeight.SemiBold, 0.1),
        labelMedium = estilo(12, 16, FontWeight.SemiBold, 0.4),
        labelSmall = estilo(11, 16, FontWeight.SemiBold, 0.4)
    )
}
