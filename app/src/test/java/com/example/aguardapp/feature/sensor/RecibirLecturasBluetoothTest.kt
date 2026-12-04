package com.example.aguardapp.feature.sensor

import kotlin.time.ExperimentalTime
import kotlin.time.Instant
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import com.example.aguardapp.feature.sensor.domain.model.ConexionBluetooth
import com.example.aguardapp.feature.sensor.domain.model.LecturaSensor
import com.example.aguardapp.feature.sensor.domain.repository.SensorBluetooth
import com.example.aguardapp.feature.sensor.domain.repository.SensorRepository
import com.example.aguardapp.feature.sensor.domain.usecase.RecibirLecturasBluetooth

@OptIn(ExperimentalTime::class)
class RecibirLecturasBluetoothTest {
    private val lecturas = listOf(
        LecturaSensor(40.0, 60.0, Instant.fromEpochMilliseconds(1_000)),
        LecturaSensor(41.5, 58.5, Instant.fromEpochMilliseconds(2_000))
    )

    private class BluetoothFalso(enviadas: List<LecturaSensor>) : SensorBluetooth {
        override val conexion = MutableStateFlow<ConexionBluetooth>(ConexionBluetooth.Conectado("Aguarda-Tanque"))
        override val lecturas = flowOf(*enviadas.toTypedArray())
        override fun conectar() {}
        override fun desconectar() {}
    }

    private class SensorEnMemoria : SensorRepository {
        val guardadas = mutableListOf<LecturaSensor>()
        override fun observarUltimaLectura() = MutableStateFlow(guardadas.lastOrNull())
        override suspend fun actualizarDesdeApi() = Result.failure<LecturaSensor>(IllegalStateException())
        override suspend fun lecturasEntre(desde: Instant, hasta: Instant) = Result.success(emptyList<LecturaSensor>())
        override suspend fun guardarLectura(lectura: LecturaSensor) { guardadas += lectura }
    }

    @Test
    fun cadaLecturaQueLlegaPorBluetoothSeGuarda() = runBlocking {
        val sensor = SensorEnMemoria()
        val recibidas = RecibirLecturasBluetooth(BluetoothFalso(lecturas), sensor)().toList()

        assertEquals(lecturas, recibidas)
        assertEquals(lecturas, sensor.guardadas)
    }
}
