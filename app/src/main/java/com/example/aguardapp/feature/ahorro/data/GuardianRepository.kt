package com.example.aguardapp.feature.ahorro.data

import androidx.room.withTransaction
import com.example.aguardapp.core.db.AguardAppDatabase
import com.example.aguardapp.feature.ahorro.domain.*
import com.example.aguardapp.feature.familia.data.PreferenciasFamilia
import com.example.aguardapp.feature.familia.data.remote.FamiliaApi
import com.example.aguardapp.feature.liga.data.remote.CLAVE_SUPABASE
import java.security.MessageDigest
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.datetime.LocalDate

data class EnvioGuardian(
    val p_secreto: String,
    val p_miembro: String,
    val p_aportes: List<CambioGuardian>,
)

data class CambioGuardian(
    val mision: String,
    val fecha: String,
    val activo: Boolean,
    val revision: Int,
)

data class TableroRemoto(val aportes: List<RemotoGuardian>, val etapa: Int)

data class RemotoGuardian(
    val clave: String,
    val mision: String,
    val fecha: String,
    val autor: String,
    val mio: Boolean,
    val activo: Boolean,
    val revision: Int,
)

class GuardianRepository(
    val base: AguardAppDatabase,
    val familia: PreferenciasFamilia,
    private val anterior: AhorroLocal,
    private val api: FamiliaApi,
) {
    val dao = base.guardianDao()
    val miembro =
        MessageDigest.getInstance("MD5").digest(familia.miembroId().toByteArray()).joinToString(
            ""
        ) {
            "%02x".format(it)
        }
    private val red = Mutex()
    val hogares = familia.secretoActual.map { familia.hogarGuardian }.distinctUntilChanged()
    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val diasDeHabitos =
        hogares.flatMapLatest { hogar ->
            preparar(hogar)
            dao.observar(hogar).map { filas ->
                filas
                    .filter {
                        it.activo &&
                            Mision.valueOf(it.mision).let { m ->
                                m.ruta == Ruta.VERDE && m.evidencia == Evidencia.DECLARADA
                            }
                    }
                    .map { LocalDate.parse(it.fecha) }
                    .toSet()
            }
        }

    fun clave(m: Mision, fecha: LocalDate) =
        "${m.name}/${periodo(fecha, m.frecuencia)}/${if (m.compartida) "hogar" else miembro}"

    suspend fun preparar(hogar: String) =
        base.withTransaction {
            if (!dao.existe("individual", "importado")) {
                anterior.historial().forEach { (fecha, ids) ->
                    ids.forEach { id ->
                        retosHeredados[id]?.let { m ->
                            dao.guardar(
                                Aporte(
                                    "individual",
                                    clave(m, fecha),
                                    m.name,
                                    fecha.toString(),
                                    "Yo",
                                    true,
                                    true,
                                    1,
                                    false,
                                )
                            )
                        }
                    }
                }
                dao.iniciar(Memoria("individual", "importado", "1"))
            }
            if (
                hogar != "individual" &&
                    hogar == familia.hogarGuardian &&
                    familia.adoptarGuardian &&
                    !dao.existe(hogar, "adoptado")
            ) {
                dao.transferir(hogar)
                dao.transferirMemoria(hogar)
                dao.iniciar(Memoria(hogar, "adoptado", "1"))
            }
        }

    suspend fun cambiar(
        hogar: String,
        m: Mision,
        fecha: LocalDate,
        activo: Boolean,
        evidencia: String,
    ) =
        base.withTransaction {
            if (hogar != familia.hogarGuardian) return@withTransaction
            val id = clave(m, fecha)
            val antes = dao.buscar(hogar, id)
            if (antes?.activo == activo || (!activo && antes?.mio != true)) return@withTransaction
            val revision = (antes?.revision ?: 0) + 1
            dao.iniciar(
                Memoria(
                    hogar,
                    "movimiento/$id/$revision",
                    "${System.currentTimeMillis()}|${if (activo) m.xp else -m.xp}|${m.evidencia.etiqueta}|$evidencia",
                )
            )
            dao.guardar(
                Aporte(
                    hogar,
                    id,
                    m.name,
                    fecha.toString(),
                    familia.apodo ?: "Yo",
                    true,
                    activo,
                    revision,
                    hogar != "individual",
                )
            )
        }

    suspend fun sincronizar(hogar: String) =
        red.withLock {
            val secreto = familia.secreto ?: return@withLock
            if (hogar != familia.hogarGuardian) return@withLock
            do {
                val lote = dao.pendientes(hogar)
                val envio =
                    EnvioGuardian(
                        secreto,
                        familia.miembroId(),
                        lote.map { CambioGuardian(it.mision, it.fecha, it.activo, it.revision) },
                    )
                val remotos = api.guardian(CLAVE_SUPABASE, "Bearer $CLAVE_SUPABASE", envio)
                if (familia.secreto != secreto) return@withLock
                val enviados = lote.associateBy { it.clave }
                base.withTransaction {
                    if (remotos.etapa in 1..3)
                        dao.iniciar(
                            Memoria(hogar, "etapa/${remotos.etapa}", remotos.etapa.toString())
                        )
                    for (r in remotos.aportes) {
                        val local = dao.buscar(hogar, r.clave)
                        if (
                            local?.pendiente == true &&
                                enviados[r.clave]?.revision != local.revision
                        )
                            continue
                        val confirmado =
                            Aporte(
                                hogar,
                                r.clave,
                                r.mision,
                                r.fecha,
                                r.autor,
                                r.mio,
                                r.activo,
                                r.revision,
                                false,
                            )
                        if (confirmado != local) dao.guardar(confirmado)
                    }
                }
            } while (lote.size == 100)
        }
}
