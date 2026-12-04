package com.example.aguardapp.feature.ahorro.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "guardian_aporte", primaryKeys = ["hogar", "clave"])
data class Aporte(
    val hogar: String,
    val clave: String,
    val mision: String,
    val fecha: String,
    val autor: String,
    val mio: Boolean,
    val activo: Boolean,
    val revision: Int,
    val pendiente: Boolean,
)

@Entity(tableName = "guardian_memoria", primaryKeys = ["hogar", "clave"])
data class Memoria(val hogar: String, val clave: String, val valor: String)

@Dao
interface GuardianDao {
    @Query("SELECT * FROM guardian_aporte WHERE hogar = :hogar ORDER BY fecha, clave")
    fun observar(hogar: String): Flow<List<Aporte>>

    @Query(
        "SELECT * FROM guardian_aporte WHERE hogar = :hogar AND pendiente = 1 ORDER BY mision IN ('MES','FAMILIA'), fecha LIMIT 100"
    )
    suspend fun pendientes(hogar: String): List<Aporte>

    @Query("SELECT * FROM guardian_aporte WHERE hogar = :hogar AND clave = :clave")
    suspend fun buscar(hogar: String, clave: String): Aporte?

    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun guardar(aporte: Aporte)

    @Insert(onConflict = OnConflictStrategy.IGNORE) suspend fun iniciar(memoria: Memoria)

    @Query("SELECT * FROM guardian_memoria WHERE hogar = :hogar AND clave NOT LIKE 'movimiento/%'")
    fun memoria(hogar: String): Flow<List<Memoria>>

    @Query("SELECT EXISTS(SELECT 1 FROM guardian_memoria WHERE hogar = :hogar AND clave = :clave)")
    suspend fun existe(hogar: String, clave: String): Boolean

    @Query("UPDATE guardian_aporte SET hogar = :destino, pendiente = 1 WHERE hogar = 'individual'")
    suspend fun transferir(destino: String)

    @Query(
        "UPDATE OR IGNORE guardian_memoria SET hogar = :destino WHERE hogar = 'individual' AND clave != 'importado'"
    )
    suspend fun transferirMemoria(destino: String)
}
