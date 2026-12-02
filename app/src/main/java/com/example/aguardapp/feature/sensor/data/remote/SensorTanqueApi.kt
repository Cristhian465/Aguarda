package com.example.aguardapp.feature.sensor.data.remote

import java.net.HttpURLConnection
import java.net.URL
import kotlin.time.ExperimentalTime
import kotlin.time.Instant
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import com.example.aguardapp.feature.sensor.domain.model.LecturaSensor

const val URL_BASE_DATOS_SENSOR = ""
private const val TIEMPO_ESPERA_MS = 10_000

class SensorTanqueApi(private val urlBaseDatos: String = URL_BASE_DATOS_SENSOR) {

    suspend fun ultimaLectura(): LecturaSensor? {
        val texto = leer(urlUltimaLectura(urlBaseDatos))
        return runCatching { JSONObject(texto) }.getOrNull()?.aLectura()
    }

    suspend fun historial(desdeMillis: Long, hastaMillis: Long): List<LecturaSensor> {
        val texto = leer(urlHistorial(urlBaseDatos, desdeMillis, hastaMillis))
        val lecturas = runCatching { JSONObject(texto) }.getOrNull() ?: return emptyList()
        return lecturas.keys().asSequence()
            .mapNotNull { lecturas.optJSONObject(it)?.aLectura() }
            .sortedBy { it.medidaEn }
            .toList()
    }

    private suspend fun leer(direccion: String): String = withContext(Dispatchers.IO) {
        check(urlBaseDatos.isNotBlank()) { "El sensor del tanque aún no está configurado" }
        val conexion = URL(direccion).openConnection() as HttpURLConnection
        conexion.connectTimeout = TIEMPO_ESPERA_MS
        conexion.readTimeout = TIEMPO_ESPERA_MS
        try {
            check(conexion.responseCode == HttpURLConnection.HTTP_OK) {
                "El servidor del sensor respondió con error ${conexion.responseCode}"
            }
            conexion.inputStream.bufferedReader().use { it.readText() }
        } finally {
            conexion.disconnect()
        }
    }
}

fun urlUltimaLectura(urlBaseDatos: String) = "${urlBaseDatos.trimEnd('/')}/tanque/ultima.json"

fun urlHistorial(urlBaseDatos: String, desdeMillis: Long, hastaMillis: Long) =
    "${urlBaseDatos.trimEnd('/')}/tanque/lecturas.json?orderBy=%22medidoEn%22&startAt=$desdeMillis&endAt=$hastaMillis"

@OptIn(ExperimentalTime::class)
private fun JSONObject.aLectura(): LecturaSensor? {
    val porcentaje = optDouble("porcentaje").takeUnless { it.isNaN() }?.coerceIn(0.0, 100.0) ?: return null
    val medidoEn = optLong("medidoEn").takeIf { it > 0 } ?: return null
    val distancia = optDouble("distanciaCm").takeUnless { it.isNaN() }
    return LecturaSensor(porcentaje, distancia, Instant.fromEpochMilliseconds(medidoEn))
}
