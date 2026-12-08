package com.example.aguardapp.feature.sensor.domain.model

const val CAPACIDAD_TANQUE_LITROS = 2.0

enum class PuntoCalibracion(val codigo: String, val paso: String) {
    VACIO("VACIO", "1. Recipiente vacío"),
    UN_LITRO("1L", "2. Agrega 1 litro"),
    DOS_LITROS("2L", "3. Agrega hasta 2 litros")
}

data class PuntosCalibracion(val vacio: Double?, val uno: Double?, val dos: Double?) {
    fun distancia(punto: PuntoCalibracion): Double? = when (punto) {
        PuntoCalibracion.VACIO -> vacio
        PuntoCalibracion.UN_LITRO -> uno
        PuntoCalibracion.DOS_LITROS -> dos
    }
}

data class ProgresoCalibracion(val punto: String, val muestras: Int)

data class EstadoSensorTanque(
    val estado: String = "Sin conectar",
    val conectado: Boolean = false,
    val conectando: Boolean = false,
    val distanciaCm: Double? = null,
    val litros: Double? = null,
    val puntos: PuntosCalibracion = PuntosCalibracion(null, null, null),
    val progreso: ProgresoCalibracion? = null,
    val aviso: String? = null
)
