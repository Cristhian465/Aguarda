package com.example.aguardapp.feature.sensor.data

import android.content.SharedPreferences
import com.example.aguardapp.feature.familia.data.PreferenciasFamilia
import com.example.aguardapp.feature.familia.data.remote.FamiliaApi
import com.example.aguardapp.feature.liga.data.remote.CLAVE_SUPABASE
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

data class CanalSensor(val canal: String, val lectura: String) {
    fun valido() =
        canal.matches(Regex("[1-9][0-9]{0,8}")) && lectura.matches(Regex("[A-Za-z0-9]{0,32}"))
}

data class CanalRemoto(val canal: String?, val lectura: String?)

data class EnvioCanal(
    val p_secreto: String,
    val p_miembro: String,
    val p_canal: String?,
    val p_lectura: String?,
)

class CanalHogar(
    private val prefs: SharedPreferences,
    private val familia: PreferenciasFamilia,
    private val api: FamiliaApi,
) {
    private val cambios = MutableStateFlow(0L)
    private val mutex = Mutex()
    private var ultimaConsulta: Pair<String, Long>? = null

    suspend fun refrescarParaLectura() {
        if (familia.secreto == null) return
        val hogar = familia.hogarGuardian
        val ahora = android.os.SystemClock.elapsedRealtime()
        val previa = ultimaConsulta
        if (previa?.first == hogar && ahora - previa.second < 60_000) return
        ultimaConsulta = hogar to ahora
        try {
            actualizar()
        } catch (_: java.io.IOException) {
            /* La configuración local permite usar el canal sin Supabase. */
        } catch (_: retrofit2.HttpException) {
            /* El modo familia gestiona la membresía. */
        }
    }

    val canal = combine(familia.secretoActual, cambios) { _, _ -> actual() }.distinctUntilChanged()

    fun actual(): CanalSensor? {
        val hogar = familia.hogarGuardian
        val id = prefs.getString("canal/$hogar", null)
        return if (id != null) CanalSensor(id, prefs.getString("lectura/$hogar", "").orEmpty())
        else if (hogar == "individual")
            com.example.aguardapp.feature.sensor.data.remote.SENSOR_ORIGINAL
        else null
    }

    suspend fun actualizar(nuevo: CanalSensor? = null) =
        mutex.withLock {
            require(nuevo == null || nuevo.valido())
            val secreto = familia.secreto
            val hogar = familia.hogarGuardian
            val recibido =
                if (secreto == null) nuevo
                else {
                    var dto =
                        api.canal(
                            CLAVE_SUPABASE,
                            "Bearer $CLAVE_SUPABASE",
                            EnvioCanal(secreto, familia.miembroId(), nuevo?.canal, nuevo?.lectura),
                        )
                    if (dto.canal == null && nuevo == null && familia.adoptarGuardian) {
                        val propio =
                            prefs.getString("canal/individual", null)?.let {
                                CanalSensor(it, prefs.getString("lectura/individual", "").orEmpty())
                            } ?: com.example.aguardapp.feature.sensor.data.remote.SENSOR_ORIGINAL
                        dto =
                            api.canal(
                                CLAVE_SUPABASE,
                                "Bearer $CLAVE_SUPABASE",
                                EnvioCanal(
                                    secreto,
                                    familia.miembroId(),
                                    propio.canal,
                                    propio.lectura,
                                ),
                            )
                    }
                    dto.canal?.let { CanalSensor(it, dto.lectura.orEmpty()) }
                }
            if (recibido != null && hogar == familia.hogarGuardian && recibido != actual()) {
                prefs
                    .edit()
                    .putString("canal/$hogar", recibido.canal)
                    .putString("lectura/$hogar", recibido.lectura)
                    .apply()
                cambios.value++
            }
        }
}
