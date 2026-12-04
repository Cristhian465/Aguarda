package com.example.aguardapp.feature.notificaciones.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.datetime.LocalDateTime
import com.example.aguardapp.feature.notificaciones.data.local.NotificacionDao
import com.example.aguardapp.feature.notificaciones.data.local.NotificacionEntity
import com.example.aguardapp.feature.notificaciones.domain.model.Notificacion
import com.example.aguardapp.feature.notificaciones.domain.model.NotificacionRecibida
import com.example.aguardapp.feature.notificaciones.domain.model.TipoNotificacion
import com.example.aguardapp.feature.notificaciones.domain.repository.BandejaNotificaciones

class BandejaNotificacionesRoom(private val dao: NotificacionDao) : BandejaNotificaciones {
    override fun observar(): Flow<List<NotificacionRecibida>> = dao.observar().map { filas ->
        filas.mapNotNull { fila ->
            val tipo = TipoNotificacion.entries.firstOrNull { it.name == fila.tipo } ?: return@mapNotNull null
            val fecha = runCatching { LocalDateTime.parse(fila.recibidaEn) }.getOrNull() ?: return@mapNotNull null
            NotificacionRecibida(fila.id, tipo, fila.titulo, fila.mensaje, fecha, fila.leida)
        }
    }

    override suspend fun guardar(notificacion: Notificacion, recibidaEn: LocalDateTime) {
        dao.insertar(
            NotificacionEntity(
                tipo = notificacion.tipo.name,
                titulo = notificacion.titulo,
                mensaje = notificacion.mensaje,
                recibidaEn = recibidaEn.toString()
            )
        )
    }

    override suspend fun marcarLeida(id: Long) = dao.marcarLeida(id)

    override suspend fun marcarTodasLeidas() = dao.marcarTodasLeidas()
}
