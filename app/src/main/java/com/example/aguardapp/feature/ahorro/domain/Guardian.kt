package com.example.aguardapp.feature.ahorro.domain

import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.minus

enum class Ruta(val titulo: String) {
    VERDE("Consumo"),
    AZUL("Reserva"),
}

enum class Frecuencia {
    DIARIA,
    SEMANAL,
    MENSUAL,
}

enum class Evidencia(val etiqueta: String) {
    DECLARADA("Autodeclarada"),
    REGISTRADA("Registrada"),
    MEDIDA("Medida"),
    VERIFICADA("Verificada"),
}

enum class Mision(
    val titulo: String,
    val instruccion: String,
    val xp: Int,
    val ruta: Ruta,
    val frecuencia: Frecuencia = Frecuencia.DIARIA,
    val evidencia: Evidencia = Evidencia.DECLARADA,
    val compartida: Boolean = false,
) {
    LEGADO_CARGA(
        retosDeAhorro[0].titulo,
        "Reto de Ahorro conservado en el historial.",
        40,
        Ruta.VERDE,
    ),
    LEGADO_DUCHA(
        retosDeAhorro[1].titulo,
        "Reto de Ahorro conservado en el historial.",
        30,
        Ruta.VERDE,
    ),
    LEGADO_REUSO(
        retosDeAhorro[2].titulo,
        "Reto de Ahorro conservado en el historial.",
        30,
        Ruta.VERDE,
    ),
    GRIFO("Grifo responsable", "Cierra el grifo mientras te enjabonas las manos.", 30, Ruta.VERDE),
    DUCHA("Ducha consciente", "Prepara lo necesario antes de abrir la ducha.", 30, Ruta.VERDE),
    CARGA("Lavado eficiente", "Aprovecha una carga completa cuando toque lavar.", 40, Ruta.VERDE),
    REUSO("Reúsa el agua", "Usa agua de enjuague para limpiar el patio.", 30, Ruta.VERDE),
    TAPA(
        "Cuida el depósito",
        "Comprueba que la tapa del reservorio esté bien colocada.",
        20,
        Ruta.AZUL,
    ),
    RESERVA(
        "Protege tu reserva",
        "Consulta la estimación de agua disponible.",
        20,
        Ruta.AZUL,
        evidencia = Evidencia.REGISTRADA,
    ),
    RECORTES(
        "Anticípate al déficit",
        "Revisa el plan de recortes de tu hogar.",
        50,
        Ruta.AZUL,
        evidencia = Evidencia.REGISTRADA,
    ),
    FUGA(
        "Detective de fugas",
        "Revisa grifos y conexiones tras la alerta nocturna.",
        50,
        Ruta.VERDE,
    ),
    RECIBO(
        "Conoce tu consumo",
        "Consulta el consumo del recibo guardado.",
        30,
        Ruta.VERDE,
        evidencia = Evidencia.REGISTRADA,
    ),
    PLAN(
        "Plan de abastecimiento",
        "Acuerden cuándo revisar la reserva esta semana.",
        40,
        Ruta.AZUL,
        Frecuencia.SEMANAL,
        compartida = true,
    ),
    INSPECCION(
        "Inspección semanal",
        "Revisa el cierre del tanque y la zona de conexiones.",
        50,
        Ruta.AZUL,
        Frecuencia.SEMANAL,
        compartida = true,
    ),
    FAMILIA(
        "Familia preparada",
        "Completen diez misiones diarias del hogar esta semana.",
        100,
        Ruta.AZUL,
        Frecuencia.SEMANAL,
        Evidencia.VERIFICADA,
        true,
    ),
    MES(
        "Constancia del mes",
        "Registra hábitos de consumo en ocho días distintos del mes.",
        150,
        Ruta.VERDE,
        Frecuencia.MENSUAL,
        Evidencia.VERIFICADA,
        true,
    ),
}

data class ContextoGuardian(
    val reserva: String? = null,
    val deficit: Int = 0,
    val recibo: String? = null,
    val lavadora: Boolean = false,
    val alerta: Boolean = false,
    val familia: Boolean = false,
    val aumento: Boolean = false,
    val lecturaSensor: String? = null,
    val sugerencia: String? = null,
)

data class Propuesta(val mision: Mision, val motivo: String)

fun misiones(hoy: LocalDate, c: ContextoGuardian): List<Propuesta> = buildList {
    if (c.deficit > 0)
        add(
            Propuesta(
                Mision.RECORTES,
                "Según tu consumo, podrían faltar ${c.deficit} L hasta el próximo llenado.",
            )
        )
    if (c.alerta)
        add(
            Propuesta(
                Mision.FUGA,
                "El sensor registró un descenso gradual en la madrugada. Puede tener varias causas.",
            )
        )
    if (c.reserva != null)
        add(Propuesta(Mision.RESERVA, "Hay una estimación disponible para tu depósito."))
    if (c.reserva == null)
        add(
            Propuesta(
                Mision.TAPA,
                "Puedes proteger la reserva aunque todavía no haya una estimación.",
            )
        )
    add(
        Propuesta(
            Mision.GRIFO,
            if (c.aumento) "Tu último recibo muestra más consumo diario que el anterior."
            else "Puedes practicar este hábito en cualquier hogar.",
        )
    )
    if (c.recibo != null) add(Propuesta(Mision.RECIBO, "Tienes un recibo guardado para consultar."))
    val rotacion =
        listOf(Mision.DUCHA, Mision.REUSO) + if (c.lavadora) listOf(Mision.CARGA) else emptyList()
    add(
        Propuesta(
            rotacion[Math.floorMod(hoy.toEpochDays().toInt(), rotacion.size)],
            "Hábito sugerido para hoy según tu perfil.",
        )
    )
    add(Propuesta(Mision.PLAN, "Organiza con tu hogar el próximo abastecimiento."))
    if (none { it.mision == Mision.INSPECCION })
        add(Propuesta(Mision.INSPECCION, "Una revisión semanal ayuda a proteger la reserva."))
    if (c.familia) add(Propuesta(Mision.FAMILIA, "Los aportes diarios de toda la familia cuentan."))
    add(Propuesta(Mision.MES, "La constancia se comprueba con tus días de actividad."))
}

fun periodo(fecha: LocalDate, frecuencia: Frecuencia): String =
    when (frecuencia) {
        Frecuencia.DIARIA -> fecha
        Frecuencia.SEMANAL -> fecha.minus(fecha.dayOfWeek.ordinal, DateTimeUnit.DAY)
        Frecuencia.MENSUAL -> LocalDate(fecha.year, fecha.month.ordinal + 1, 1)
    }.toString()

fun umbral(nivel: Int): Long = (nivel - 1L) * 100 + (nivel - 1L) * (nivel - 2L) * 25 / 2

fun nivelGuardian(xp: Long): Int {
    var nivel = 1
    while (umbral(nivel + 1) <= xp) nivel++
    return nivel
}

val rangos =
    listOf("Explorador del Agua", "Protector del Agua", "Guardián Hídrico", "Maestro del Agua")

fun etapa(nivel: Int) = listOf(5, 10, 20).count { nivel >= it }

val retosHeredados =
    mapOf(
        "carga-completa" to Mision.LEGADO_CARGA,
        "ducha-corta" to Mision.LEGADO_DUCHA,
        "reusar-agua" to Mision.LEGADO_REUSO,
    )
