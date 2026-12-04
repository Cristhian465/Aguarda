package com.example.aguardapp.feature.mapa

import com.example.aguardapp.feature.mapa.presentation.textoDelBotonColores
import org.junit.Assert.assertEquals
import org.junit.Test

class BotonColoresTest {
    @Test
    fun elBotonDiceQueHaraAlTocarlo() {
        assertEquals("Colores", textoDelBotonColores(conColores = false))
        assertEquals("Ocultar colores", textoDelBotonColores(conColores = true))
    }
}
