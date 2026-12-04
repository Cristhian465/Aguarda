package com.example.aguardapp.feature.notificaciones.data

import android.content.SharedPreferences
import androidx.core.content.edit
import kotlinx.datetime.LocalDate
import com.example.aguardapp.feature.notificaciones.domain.model.EstadoNotificaciones
import com.example.aguardapp.feature.notificaciones.domain.repository.EstadoNotificacionesRepository

class PreferenciasNotificaciones(private val preferencias: SharedPreferences) : EstadoNotificacionesRepository {
    var permisoSolicitado: Boolean
        get() = preferencias.getBoolean(PERMISO_SOLICITADO, false)
        set(valor) { preferencias.edit { putBoolean(PERMISO_SOLICITADO, valor) } }

    override fun leer() = EstadoNotificaciones(
        ultimoPorcentaje = preferencias.getString(ULTIMO_PORCENTAJE, null)?.toDoubleOrNull(),
        bajoAvisado = preferencias.getBoolean(BAJO_AVISADO, false),
        subiendo = preferencias.getBoolean(SUBIENDO, false),
        ultimoAvisoId = preferencias.getString(ULTIMO_AVISO, null),
        rachaRecordadaEl = fecha(RACHA_RECORDADA)
    )

    private fun fecha(clave: String): LocalDate? =
        preferencias.getString(clave, null)?.let { runCatching { LocalDate.parse(it) }.getOrNull() }

    override fun guardar(estado: EstadoNotificaciones) {
        preferencias.edit {
            putString(ULTIMO_PORCENTAJE, estado.ultimoPorcentaje?.toString())
            putBoolean(BAJO_AVISADO, estado.bajoAvisado)
            putBoolean(SUBIENDO, estado.subiendo)
            putString(ULTIMO_AVISO, estado.ultimoAvisoId)
            putString(RACHA_RECORDADA, estado.rachaRecordadaEl?.toString())
        }
    }

    private companion object {
        const val PERMISO_SOLICITADO = "permiso_solicitado"
        const val ULTIMO_PORCENTAJE = "ultimo_porcentaje"
        const val BAJO_AVISADO = "bajo_avisado"
        const val SUBIENDO = "subiendo"
        const val ULTIMO_AVISO = "ultimo_aviso"
        const val RACHA_RECORDADA = "racha_recordada"
    }
}
