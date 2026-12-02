package com.example.aguardapp.feature.sensor

import org.junit.Assert.assertEquals
import org.junit.Test
import com.example.aguardapp.feature.sensor.data.remote.urlHistorial
import com.example.aguardapp.feature.sensor.data.remote.urlUltimaLectura

class SensorTanqueApiTest {
    private val base = "https://aguarda-default-rtdb.firebaseio.com"

    @Test
    fun laUltimaLecturaSeLeeDeTanqueUltima() {
        assertEquals("$base/tanque/ultima.json", urlUltimaLectura(base))
        assertEquals("$base/tanque/ultima.json", urlUltimaLectura("$base/"))
    }

    @Test
    fun elHistorialSePideOrdenadoPorFechaEntreDosMomentos() {
        assertEquals(
            "$base/tanque/lecturas.json?orderBy=%22medidoEn%22&startAt=1000&endAt=2000",
            urlHistorial(base, 1000, 2000)
        )
    }
}
