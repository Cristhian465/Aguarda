package com.example.aguardapp.feature.sensor

import com.example.aguardapp.feature.sensor.data.bluetooth.MensajeTanque
import com.example.aguardapp.feature.sensor.data.bluetooth.interpretarLineaTanque
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ProtocoloTanqueClasicoTest {
    @Test
    fun interpretaLitrosYDistancia() {
        assertEquals(MensajeTanque.Lectura(15.2, 1.25), interpretarLineaTanque("DATOS,15.2,1.25"))
        assertEquals(MensajeTanque.Lectura(30.0, null), interpretarLineaTanque("DATOS,30.0,-"))
    }

    @Test
    fun rechazaLecturasInvalidas() {
        assertNull(interpretarLineaTanque("DATOS,0,1.0"))
        assertNull(interpretarLineaTanque("DATOS,15,2.1"))
        assertNull(interpretarLineaTanque("DATOS,NaN,1.0"))
    }

    @Test
    fun interpretaCalibracionYProgreso() {
        assertEquals(MensajeTanque.Puntos(30.0, 20.0, null), interpretarLineaTanque("PUNTOS,30.0,20.0,-"))
        assertEquals(MensajeTanque.Progreso("1L", 5), interpretarLineaTanque("PROGRESO,1L,5"))
        assertNull(interpretarLineaTanque("PROGRESO,1L,11"))
    }
}
