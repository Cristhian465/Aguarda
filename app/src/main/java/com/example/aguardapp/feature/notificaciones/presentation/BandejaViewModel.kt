package com.example.aguardapp.feature.notificaciones.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import com.example.aguardapp.feature.notificaciones.domain.model.NotificacionRecibida
import com.example.aguardapp.feature.notificaciones.domain.repository.BandejaNotificaciones

class BandejaViewModel(private val bandeja: BandejaNotificaciones) : ViewModel() {
    val notificaciones: StateFlow<List<NotificacionRecibida>?> =
        bandeja.observar().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val sinLeer: StateFlow<Int> =
        bandeja.observar().map { lista -> lista.count { !it.leida } }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

    fun marcarLeida(id: Long) {
        viewModelScope.launch { bandeja.marcarLeida(id) }
    }

    fun marcarTodasLeidas() {
        viewModelScope.launch { bandeja.marcarTodasLeidas() }
    }
}
