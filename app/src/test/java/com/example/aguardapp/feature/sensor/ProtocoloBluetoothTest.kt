package com.example.aguardapp.feature.sensor

import kotlin.time.ExperimentalTime
import kotlin.time.Instant
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import com.example.aguardapp.feature.sensor.data.bluetooth.interpretarMensaje

@OptIn(ExperimentalTime::class)
class ProtocoloBluetoothTest {
    private val ahora = Instant.fromEpochMilliseconds(1_000)

    @Test
    fun leePorcentajeYDistanciaSeparadosPorPuntoYComa() {
        val lectura = interpretarMensaje("43.2;51.3", ahora)!!
        assertEquals(43.2, lectura.porcentaje, 0.001)
        assertEquals(51.3, lectura.distanciaCm!!, 0.001)
        assertEquals(ahora, lectura.medidaEn)
    }

    @Test
    fun aceptaSoloElPorcentaje() {
        val lectura = interpretarMensaje(" 80 \n", ahora)!!
        assertEquals(80.0, lectura.porcentaje, 0.001)
        assertNull(lectura.distanciaCm)
    }

    @Test
    fun limitaElPorcentajeEntreCeroYCien() {
        assertEquals(100.0, interpretarMensaje("104.5;10", ahora)!!.porcentaje, 0.001)
        assertEquals(0.0, interpretarMensaje("-3;90", ahora)!!.porcentaje, 0.001)
    }

    @Test
    fun ignoraMensajesQueNoSonLecturas() {
        assertNull(interpretarMensaje("", ahora))
        assertNull(interpretarMensaje("hola", ahora))
        assertNull(interpretarMensaje("NaN;20", ahora))
    }
}
