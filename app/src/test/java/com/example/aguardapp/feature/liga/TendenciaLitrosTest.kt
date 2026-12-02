package com.example.aguardapp.feature.liga

import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus
import com.example.aguardapp.feature.liga.domain.LitrosSemana
import com.example.aguardapp.feature.liga.domain.tendenciaDe
import com.example.aguardapp.feature.liga.presentation.maximoDelGrafico
import com.example.aguardapp.feature.liga.presentation.textoDeTendencia
import com.example.aguardapp.feature.liga.presentation.textoDelAjuste
import com.example.aguardapp.feature.liga.presentation.textoSinTendencia
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TendenciaLitrosTest {
    private val primerLunes = LocalDate(2026, 10, 19)

    private fun historial(vararg litros: Double?) =
        litros.mapIndexed { indice, valor -> LitrosSemana(primerLunes.plus(indice * 7, DateTimeUnit.DAY), valor) }

    @Test
    fun rectaPerfectaDaRCuadradoUnoYProyectaLaSiguienteSemana() {
        val tendencia = tendenciaDe(historial(100.0, 95.0, 90.0, 85.0, 80.0, 75.0))!!
        assertEquals(-5.0, tendencia.pendiente, 1e-9)
        assertEquals(100.0, tendencia.intercepto, 1e-9)
        assertEquals(1.0, tendencia.r2, 1e-9)
        assertEquals(70.0, tendencia.proyeccion, 1e-9)
        assertEquals(6, tendencia.semanasUsadas)
    }

    @Test
    fun calculaPendienteInterceptoYRCuadradoPorMinimosCuadrados() {
        val tendencia = tendenciaDe(historial(2.0, 4.0, 5.0, 4.0, 5.0))!!
        assertEquals(0.6, tendencia.pendiente, 1e-9)
        assertEquals(2.8, tendencia.intercepto, 1e-9)
        assertEquals(0.6, tendencia.r2, 1e-9)
        assertEquals(5.8, tendencia.proyeccion, 1e-9)
    }

    @Test
    fun ignoraLasSemanasSinMedicionPeroRespetaSuPosicion() {
        val tendencia = tendenciaDe(historial(null, 100.0, null, 90.0, 80.0, null))!!
        assertEquals(3, tendencia.semanasUsadas)
        assertEquals(-270.0 / 42.0, tendencia.pendiente, 1e-9)
        assertEquals(90.0 + 270.0 / 42.0 * 8.0 / 3.0, tendencia.intercepto, 1e-9)
        assertEquals(tendencia.intercepto + tendencia.pendiente * 6, tendencia.proyeccion, 1e-9)
    }

    @Test
    fun conMenosDeTresSemanasNoHayTendencia() {
        assertNull(tendenciaDe(historial(null, null, null, null, 90.0, 80.0)))
        assertNull(tendenciaDe(emptyList()))
    }

    @Test
    fun laProyeccionNuncaEsNegativa() {
        assertEquals(0.0, tendenciaDe(historial(50.0, 25.0, 5.0))!!.proyeccion, 0.0)
    }

    @Test
    fun consumoConstanteEsEstableConAjustePerfecto() {
        val tendencia = tendenciaDe(historial(80.0, 80.0, 80.0))!!
        assertEquals(0.0, tendencia.pendiente, 1e-9)
        assertEquals(1.0, tendencia.r2, 1e-9)
        assertTrue(textoDeTendencia(tendencia).startsWith("Tu consumo se mantiene estable."))
    }

    @Test
    fun textosDeLaTendencia() {
        val bajando = tendenciaDe(historial(100.0, 95.0, 90.0, 85.0, 80.0, 75.0))!!
        assertEquals(
            "Vas bajando unos 5 L por semana. La línea punteada es tu tendencia: si sigues así, " +
                "la próxima semana usarías unos 70 L por persona al día.",
            textoDeTendencia(bajando)
        )
        assertTrue(textoDeTendencia(tendenciaDe(historial(60.0, 70.0, 80.0))!!).startsWith("Vas subiendo unos 10 L"))
        assertEquals(
            "Regresión lineal con 5 semanas, R² = 0.60: la tendencia es moderada.",
            textoDelAjuste(tendenciaDe(historial(2.0, 4.0, 5.0, 4.0, 5.0))!!)
        )
        assertTrue(textoDelAjuste(bajando).endsWith("la tendencia es clara."))
    }

    @Test
    fun avisaCuantasSemanasFaltanParaVerLaTendencia() {
        assertEquals(
            "Con 1 semana medida más verás tu tendencia y la proyección de la próxima semana.",
            textoSinTendencia(historial(null, null, null, null, 90.0, 80.0))
        )
        assertTrue(textoSinTendencia(historial(null, null, null, null, null, 80.0)).startsWith("Con 2 semanas"))
    }

    @Test
    fun elMaximoDelGraficoIncluyeLaProyeccion() {
        assertEquals(120.0, maximoDelGrafico(historial(80.0, 90.0), null, listOf(70.0, 120.0)), 0.0)
        assertNotNull(tendenciaDe(historial(1.0, 2.0, 3.0)))
    }
}
