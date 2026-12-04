package com.example.aguardapp.feature.ahorro.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.aguardapp.core.util.Reloj
import com.example.aguardapp.feature.ahorro.data.*
import com.example.aguardapp.feature.ahorro.domain.*
import com.example.aguardapp.feature.deposito.domain.model.horasEntre
import com.example.aguardapp.feature.deposito.domain.repository.DepositoRepository
import com.example.aguardapp.feature.deposito.domain.usecase.CalcularRecortes
import com.example.aguardapp.feature.eps.data.RecibosLocales
import com.example.aguardapp.feature.sensor.data.CanalHogar
import com.example.aguardapp.feature.sensor.data.CanalSensor
import com.example.aguardapp.feature.sensor.data.PreferenciasFuga
import com.example.aguardapp.feature.sensor.domain.repository.SensorRepository
import com.example.aguardapp.feature.sensor.domain.usecase.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import kotlinx.datetime.*

data class Tablero(
    val hogar: String,
    val hoy: LocalDate,
    val contexto: ContextoGuardian,
    val aportes: List<Aporte>,
    val memoria: List<Memoria>,
    val miembro: String,
) {
    val activos = aportes.filter { it.activo && it.fecha <= hoy.toString() }
    val xp = activos.sumOf { Mision.valueOf(it.mision).xp.toLong() }
    val nivel = nivelGuardian(xp)
    val dias = activos.map { LocalDate.parse(it.fecha) }.toSet()
    val racha = calcularRacha(dias, hoy)
    val etapaActual =
        maxOf(
            etapa(nivel),
            memoria.filter { it.clave.startsWith("etapa/") }.maxOfOrNull { it.valor.toInt() } ?: 0,
        )
    val demo = hogar == "demo"

    fun clave(m: Mision) =
        "${m.name}/${periodo(hoy,m.frecuencia)}/${if (m.compartida) "hogar" else miembro}"

    fun aporte(m: Mision) = aportes.find { it.clave == clave(m) }

    val propuestas =
        (misiones(hoy, contexto) +
                memoria
                    .filter { it.clave.startsWith("inicio/") }
                    .mapNotNull { dato ->
                        val m = Mision.entries.find { dato.clave == "inicio/" + clave(it) }
                        m?.let { Propuesta(it, dato.valor) }
                    } +
                Mision.entries
                    .filter { aporte(it) != null }
                    .map { Propuesta(it, "Registrada en este periodo.") })
            .distinctBy { it.mision }

    fun progreso(m: Mision): Pair<Int, Int> {
        val registros =
            activos.filter {
                periodo(LocalDate.parse(it.fecha), m.frecuencia) == periodo(hoy, m.frecuencia)
            }
        return when (m) {
            Mision.FAMILIA ->
                registros.count { Mision.valueOf(it.mision).frecuencia == Frecuencia.DIARIA } to 10
            Mision.MES ->
                registros
                    .filter { Mision.valueOf(it.mision).ruta == Ruta.VERDE && it.mision != m.name }
                    .distinctBy { it.fecha }
                    .size to 8
            else -> (if (aporte(m)?.activo == true) 1 else 0) to 1
        }
    }

    fun lectura(m: Mision): String? =
        when (m) {
            Mision.RESERVA -> contexto.reserva
            Mision.RECORTES ->
                contexto.deficit
                    .takeIf { it > 0 }
                    ?.let { "Déficit estimado de $it L. ${contexto.sugerencia.orEmpty()}" }
            Mision.RECIBO -> contexto.recibo
            else -> null
        }
}

@OptIn(ExperimentalCoroutinesApi::class, kotlin.time.ExperimentalTime::class)
class AhorroViewModel(
    private val repo: GuardianRepository,
    private val reloj: Reloj,
    deposito: DepositoRepository,
    eps: RecibosLocales,
    sensor: SensorRepository,
    fugas: PreferenciasFuga,
    private val canales: CanalHogar,
) : ViewModel() {
    private val ahora = MutableStateFlow(reloj.ahora())
    private val ficticio = MutableStateFlow<Tablero?>(null)
    val aviso = MutableStateFlow("")
    private val perfil = deposito.observarPerfil()
    private val alerta =
        combine(perfil, ahora.map { ultimaMadrugada(it) }.distinctUntilChanged(), canales.canal) {
                p,
                noche,
                _ ->
                p to noche
            }
            .mapLatest { (p, noche) ->
                if (p == null || fugas.nocheDescartada() == noche.first.date.toString()) false
                else {
                    val zona = TimeZone.currentSystemDefault()
                    val datos =
                        sensor
                            .lecturasEntre(
                                noche.first.toInstant(zona),
                                noche.second.toInstant(zona),
                            )
                            .getOrNull()
                            .orEmpty()
                    detectarFuga(datos, p.capacidad.litros.valor).estado == EstadoFuga.POSIBLE_FUGA
                }
            }
            .onStart { emit(false) }
    private val contextoBase =
        combine(perfil, deposito.observarDeposito(), eps.historial, ahora, alerta) {
            p,
            d,
            recibos,
            t,
            fuga ->
            val r = recibos.firstOrNull()
            val previo = recibos.getOrNull(1)
            val aumento =
                r != null &&
                    previo != null &&
                    r.leidoDeEps &&
                    previo.leidoDeEps &&
                    previo.mes.mesesHasta(t.date) == r.mes.mesesHasta(t.date) + 1 &&
                    r.litrosPorDia != null &&
                    previo.litrosPorDia != null &&
                    r.litrosPorDia!! > previo.litrosPorDia!!
            val recortes =
                if (p != null && d != null) CalcularRecortes().evaluar(p, d, null, t) else null
            ContextoGuardian(
                reserva =
                    d?.let {
                        "${it.nivelEn(t).litros.valor.toInt()} L disponibles · ${horasEntre(t,it.agotamientoProyectado()).coerceAtLeast(0.0).toInt()} h de autonomía estimada"
                    },
                deficit = recortes?.deficitLitros ?: 0,
                sugerencia = recortes?.sugeridos?.firstOrNull()?.recomendacion?.descripcion,
                recibo =
                    r?.let {
                        val diario =
                            if (p != null) it.litrosPorDia?.div(p.habitantes.cantidad) else null
                        "${it.mes} · ${it.metrosCubicos} m³ de consumo facturado" +
                            (diario?.let { l ->
                                " · ${l.toInt()} L por persona al día con la composición actual del hogar"
                            } ?: "")
                    },
                aumento = aumento,
                lavadora = p?.configuracion?.habitos?.usaLavadora == true,
                alerta = fuga && fugas.nocheDescartada() != ultimaMadrugada(t).first.date.toString(),
            )
        }
    private val contexto =
        combine(contextoBase, sensor.observarUltimaLectura()) { c, lectura ->
            c.copy(
                lecturaSensor =
                    lectura?.let {
                        "${it.porcentaje.toInt()} % · ${it.medidaEn.toLocalDateTime(TimeZone.currentSystemDefault()).date}"
                    }
            )
        }
    private val real =
        repo.hogares.flatMapLatest { hogar ->
            repo.preparar(hogar)
            combine(repo.dao.observar(hogar), repo.dao.memoria(hogar), contexto, ahora) {
                    a,
                    mem,
                    c,
                    t ->
                    Tablero(
                        hogar,
                        t.date,
                        c.copy(familia = hogar != "individual"),
                        a,
                        mem,
                        repo.miembro,
                    )
                }
                .onEach { t ->
                    for (p in t.propuestas) {
                        val asignacion = "asignada/" + t.clave(p.mision)
                        if (t.memoria.none { it.clave == asignacion })
                            repo.dao.iniciar(Memoria(hogar, asignacion, p.motivo))
                    }
                    logros(t).forEach { logro ->
                        val clave = "logro/" + logro.nombre
                        if (t.memoria.none { it.clave == clave })
                            logro.obtenido?.let { repo.dao.iniciar(Memoria(hogar, clave, it)) }
                    }
                    val etapa = etapa(t.nivel)
                    if (etapa > 0 && t.memoria.none { it.clave == "etapa/$etapa" })
                        repo.dao.iniciar(Memoria(hogar, "etapa/$etapa", etapa.toString()))
                }
        }
    val tablero =
        combine(real, ficticio) { t, demo -> demo ?: t }
            .stateIn(viewModelScope, SharingStarted.Eagerly, null)
    private var sync: Job? = null

    init {
        viewModelScope.launch { repo.familia.secretoActual.collectLatest { actualizar() } }
        viewModelScope.launch {
            while (true) {
                delay(60_000)
                actualizar()
            }
        }
    }

    fun actualizar() {
        ahora.value = reloj.ahora()
        if (ficticio.value != null || sync?.isActive == true) return
        val hogar = repo.familia.hogarGuardian
        sync =
            viewModelScope.launch {
                try {
                    repo.preparar(hogar)
                    repo.sincronizar(hogar)
                    canales.actualizar()
                    aviso.value = ""
                } catch (e: CancellationException) {
                    throw e
                } catch (_: Exception) {
                    aviso.value =
                        "Sin sincronizar. Tus aportes siguen en este teléfono. Reintentaremos al actualizar."
                }
            }
    }

    val canal =
        canales.canal.map { it?.canal }.stateIn(viewModelScope, SharingStarted.Eagerly, null)

    fun guardarCanal(id: String, clave: String) {
        viewModelScope.launch {
            try {
                canales.actualizar(CanalSensor(id.trim(), clave.trim()))
                aviso.value = "Canal de lectura guardado"
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                aviso.value = "No se pudo guardar el canal. Comprueba los datos y la conexión."
            }
        }
    }

    fun iniciar(t: Tablero, p: Propuesta) {
        if (!t.demo)
            viewModelScope.launch {
                repo.dao.iniciar(Memoria(t.hogar, "inicio/" + t.clave(p.mision), p.motivo))
            }
    }

    fun registrar(t: Tablero, m: Mision, activo: Boolean) {
        val actual = tablero.value ?: return
        if (
            actual.hogar != t.hogar ||
                actual.hoy != t.hoy ||
                actual.propuestas.none { it.mision == m }
        )
            return
        if (activo && m.evidencia == Evidencia.REGISTRADA && actual.lectura(m) == null) return
        val (avance, meta) = actual.progreso(m)
        if (activo && m.evidencia == Evidencia.VERIFICADA && avance < meta) return
        if (actual.demo) {
            val previo = actual.aporte(m)
            val fila =
                Aporte(
                    "demo",
                    actual.clave(m),
                    m.name,
                    t.hoy.toString(),
                    "Tú",
                    true,
                    activo,
                    1,
                    false,
                )
            val nuevo = actual.copy(aportes = actual.aportes.filterNot { it == previo } + fila)
            ficticio.value =
                if (nuevo.etapaActual > actual.etapaActual)
                    nuevo.copy(
                        memoria =
                            nuevo.memoria +
                                Memoria(
                                    "demo",
                                    "etapa/${nuevo.etapaActual}",
                                    nuevo.etapaActual.toString(),
                                )
                    )
                else nuevo
        } else
            viewModelScope.launch {
                repo.cambiar(t.hogar, m, t.hoy, activo, actual.lectura(m) ?: m.instruccion)
                actualizar()
            }
    }

    fun demo(activar: Boolean) {
        if (!activar) {
            ficticio.value = null
            actualizar()
            return
        }
        val hoy = reloj.ahora().date
        val historial =
            (1..10).flatMap {
                val dia = hoy.minus(it, DateTimeUnit.DAY).toString()
                listOf(Mision.GRIFO, Mision.RESERVA).map { m ->
                    Aporte(
                        "demo",
                        "${m.name}/$dia/demo",
                        m.name,
                        dia,
                        "Familia demo",
                        true,
                        true,
                        1,
                        false,
                    )
                }
            }
        ficticio.value =
            Tablero(
                "demo",
                hoy,
                ContextoGuardian(
                    "180 L disponibles · 9 h de autonomía estimada",
                    40,
                    "Noviembre · 9 m³",
                    true,
                    familia = true,
                ),
                historial,
                emptyList(),
                "demo",
            )
    }
}
