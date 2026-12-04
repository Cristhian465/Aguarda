package com.example.aguardapp.feature.notificaciones

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import com.example.aguardapp.feature.notificaciones.domain.model.TipoNotificacion
import com.example.aguardapp.feature.notificaciones.presentation.notificacionDePrueba

class NotificacionDePruebaTest {
    @Test
    fun cadaTipoTieneSuNotificacionDeEjemplo() {
        TipoNotificacion.entries.forEach { tipo ->
            val notificacion = notificacionDePrueba(tipo)
            assertEquals(tipo, notificacion.tipo)
            assertTrue(notificacion.titulo.isNotBlank())
            assertTrue(notificacion.mensaje.isNotBlank())
        }
    }
}
