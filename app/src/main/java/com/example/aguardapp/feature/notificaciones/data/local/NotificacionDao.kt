package com.example.aguardapp.feature.notificaciones.data.local

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "notificacion_recibida")
data class NotificacionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val tipo: String,
    val titulo: String,
    val mensaje: String,
    val recibidaEn: String,
    val leida: Boolean = false
)

@Dao
interface NotificacionDao {
    @Query("SELECT * FROM notificacion_recibida ORDER BY recibidaEn DESC, id DESC LIMIT 100")
    fun observar(): Flow<List<NotificacionEntity>>

    @Insert
    suspend fun insertar(notificacion: NotificacionEntity)

    @Query("UPDATE notificacion_recibida SET leida = 1 WHERE id = :id")
    suspend fun marcarLeida(id: Long)

    @Query("UPDATE notificacion_recibida SET leida = 1 WHERE leida = 0")
    suspend fun marcarTodasLeidas()
}
