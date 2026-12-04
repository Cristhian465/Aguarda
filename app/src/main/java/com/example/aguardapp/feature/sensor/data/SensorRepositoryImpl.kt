package com.example.aguardapp.feature.sensor.data

import java.io.IOException
import kotlin.coroutines.cancellation.CancellationException
import kotlin.time.ExperimentalTime
import kotlin.time.Instant
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import com.example.aguardapp.feature.sensor.data.remote.ThingSpeakApi
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.first
import com.example.aguardapp.feature.sensor.domain.model.FuenteSensor
import com.example.aguardapp.feature.sensor.domain.repository.PreferenciaFuenteSensor
import com.example.aguardapp.feature.sensor.data.local.LecturaSensorDao
import com.example.aguardapp.feature.sensor.data.local.LecturaSensorEntity
import com.example.aguardapp.feature.sensor.data.remote.SensorTanqueApi
import com.example.aguardapp.feature.sensor.domain.model.LecturaSensor
import com.example.aguardapp.feature.sensor.domain.repository.SensorRepository

class SensorRepositoryImpl(
    private val firebase: SensorTanqueApi,
    private val thingSpeak: ThingSpeakApi,
    private val canales: CanalHogar,
    private val dao: LecturaSensorDao,
    private val preferencia: PreferenciaFuenteSensor
) : SensorRepository {
    @Volatile private var historialEnCache: Pair<String, List<LecturaSensor>>? = null

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    override fun observarUltimaLectura(): Flow<LecturaSensor?> = canales.canal.flatMapLatest { canal ->
        dao.observar(canal.cacheId()).map { it?.aDominio() }
    }
    private fun CanalSensor?.cacheId() = this?.canal?.toInt() ?: 0

    override suspend fun actualizarDesdeApi(): Result<LecturaSensor> {
        if (preferencia.fuente.value == FuenteSensor.BLUETOOTH) return ultimaPorBluetooth()
        return try {
            canales.refrescarParaLectura()
            val canal = canales.actual()
            val lectura = (if (canal == null) firebase.ultimaLectura() else thingSpeak.ultimaLectura(canal))
                ?: return Result.failure(IllegalStateException(SIN_DATOS))
            check(canales.actual()==canal) { "Cambió el sensor del hogar" }
            dao.guardar(lectura.aEntidad(canal.cacheId()))
            Result.success(lectura)
        } catch (e: CancellationException) {
            throw e
        } catch (e: IOException) {
            Result.failure(IllegalStateException("Sin conexión con el sensor", e))
        } catch (e: IllegalStateException) {
            Result.failure(e)
        } catch (e: Exception) {
            Result.failure(IllegalStateException(SIN_DATOS, e))
        }
    }

    override suspend fun guardarLectura(lectura: LecturaSensor) {
        dao.guardar(lectura.aEntidad(canales.actual().cacheId()))
    }

    private suspend fun ultimaPorBluetooth(): Result<LecturaSensor> {
        val guardada = dao.observar(canales.actual().cacheId()).first()?.aDominio()
        return if (guardada != null) Result.success(guardada)
        else Result.failure(IllegalStateException("Conecta el sensor por Bluetooth"))
    }

    @OptIn(ExperimentalTime::class)
    override suspend fun lecturasEntre(desde: Instant, hasta: Instant): Result<List<LecturaSensor>> {
        if (preferencia.fuente.value == FuenteSensor.BLUETOOTH) {
            return Result.failure(IllegalStateException("El historial del sensor solo llega por internet"))
        }
        val canal = canales.actual()
        val periodo = "${canal?.canal ?: "firebase"}/$desde/$hasta"
        historialEnCache?.takeIf { it.first == periodo }?.let { return Result.success(it.second) }
        return try {
            val lecturas = if (canal == null) firebase.historial(desde.toEpochMilliseconds(), hasta.toEpochMilliseconds())
                else thingSpeak.historial(canal, desde.paraThingSpeak(), hasta.paraThingSpeak())
            historialEnCache = periodo to lecturas
            Result.success(lecturas)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(IllegalStateException("Sin historial del sensor", e))
        }
    }

    private companion object {
        const val SIN_DATOS = "El sensor aún no envió datos"
    }
}

@OptIn(ExperimentalTime::class)
private fun Instant.paraThingSpeak(): String {
    val utc = toLocalDateTime(TimeZone.UTC)
    fun dos(numero: Int) = numero.toString().padStart(2, '0')
    return "${utc.date} ${dos(utc.hour)}:${dos(utc.minute)}:${dos(utc.second)}"
}

@OptIn(ExperimentalTime::class)
private fun LecturaSensor.aEntidad(id: Int) =
    LecturaSensorEntity(id = id, porcentaje = porcentaje, distanciaCm = distanciaCm, medidaEnMillis = medidaEn.toEpochMilliseconds())

@OptIn(ExperimentalTime::class)
private fun LecturaSensorEntity.aDominio() =
    LecturaSensor(porcentaje, distanciaCm, Instant.fromEpochMilliseconds(medidaEnMillis))
