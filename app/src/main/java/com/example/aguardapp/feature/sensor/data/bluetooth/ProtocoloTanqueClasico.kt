package com.example.aguardapp.feature.sensor.data.bluetooth

sealed interface MensajeTanque {
    data class Lectura(val distanciaCm: Double, val litros: Double?) : MensajeTanque
    data class Puntos(val vacio: Double?, val uno: Double?, val dos: Double?) : MensajeTanque
    data class Progreso(val punto: String, val muestras: Int) : MensajeTanque
    data class Aviso(val texto: String, val error: Boolean) : MensajeTanque
}

fun interpretarLineaTanque(linea: String): MensajeTanque? {
    val partes = linea.trim().split(",")
    fun distancia(indice: Int): Double? =
        partes.getOrNull(indice)?.toDoubleOrNull()?.takeIf { it.isFinite() && it > 0.0 }
    return when (partes.firstOrNull()) {
        "DATOS" -> {
            if (partes.size != 3) return null
            val cm = distancia(1) ?: return null
            val litros = if (partes[2] == "-") null else {
                partes[2].toDoubleOrNull()?.takeIf { it.isFinite() && it in 0.0..2.0 } ?: return null
            }
            MensajeTanque.Lectura(cm, litros)
        }
        "PUNTOS" -> {
            if (partes.size != 4) return null
            val valores = (1..3).map { if (partes[it] == "-") null else distancia(it) ?: return null }
            MensajeTanque.Puntos(valores[0], valores[1], valores[2])
        }
        "PROGRESO" -> {
            if (partes.size != 3 || partes[1] !in listOf("VACIO", "1L", "2L")) return null
            val muestras = partes[2].toIntOrNull()?.takeIf { it in 0..10 } ?: return null
            MensajeTanque.Progreso(partes[1], muestras)
        }
        "OK", "ERROR" -> {
            if (partes.size != 2 || partes[1].isBlank()) return null
            MensajeTanque.Aviso(partes[1], partes[0] == "ERROR")
        }
        else -> null
    }
}
