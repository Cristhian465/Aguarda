package com.example.aguardapp.feature.sensor.data.bluetooth

import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothSocket
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.core.content.ContextCompat
import java.io.IOException
import java.util.UUID
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import com.example.aguardapp.feature.sensor.domain.model.EstadoSensorTanque
import com.example.aguardapp.feature.sensor.domain.model.ProgresoCalibracion
import com.example.aguardapp.feature.sensor.domain.model.PuntoCalibracion
import com.example.aguardapp.feature.sensor.domain.model.PuntosCalibracion
import com.example.aguardapp.feature.sensor.domain.repository.SensorTanque
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

@SuppressLint("MissingPermission")
class SensorTanqueClasico(private val context: Context) : SensorTanque {
    private val alcance = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val bloqueo = Any()
    private val bloqueoEscritura = Mutex()
    private val mutable = MutableStateFlow(EstadoSensorTanque())
    override val estado: StateFlow<EstadoSensorTanque> = mutable.asStateFlow()
    private var trabajo: Job? = null
    private var socket: BluetoothSocket? = null

    override fun conectar() {
        synchronized(bloqueo) {
            if (trabajo?.isActive == true) return
            mutable.value = EstadoSensorTanque(estado = "Conectando…", conectando = true)
            trabajo = alcance.launch {
                var conexion: BluetoothSocket? = null
                try {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
                        ContextCompat.checkSelfPermission(context, Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED
                    ) {
                        mutable.value = EstadoSensorTanque(estado = "Permite dispositivos cercanos para conectar")
                        return@launch
                    }
                    val adaptador = (context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager)?.adapter
                    if (adaptador == null || !adaptador.isEnabled) {
                        mutable.value = EstadoSensorTanque(estado = "Activa Bluetooth en el teléfono")
                        return@launch
                    }
                    val dispositivo = adaptador.bondedDevices.firstOrNull { it.name == NOMBRE }
                    if (dispositivo == null) {
                        mutable.value = EstadoSensorTanque(estado = "Vincula Aguarda-Tanque en Bluetooth del teléfono")
                        return@launch
                    }
                    conexion = dispositivo.createRfcommSocketToServiceRecord(SPP_UUID)
                    synchronized(bloqueo) {
                        if (!isActive) return@launch
                        socket = conexion
                    }
                    conexion.connect()
                    if (!isActive) return@launch
                    mutable.value = EstadoSensorTanque(estado = "Conectado a Aguarda-Tanque", conectado = true)
                    escribir(conexion, "ESTADO")
                    val entrada = conexion.inputStream.bufferedReader(Charsets.UTF_8)
                    while (isActive) {
                        val linea = entrada.readLine() ?: throw IOException("El sensor cerró la conexión")
                        if (!isActive) break
                        val mensaje = interpretarLineaTanque(linea)
                        if (mensaje == null) {
                            Log.w(TAG, "Mensaje del sensor no reconocido")
                        } else {
                            aplicar(mensaje)
                        }
                    }
                } catch (error: SecurityException) {
                    if (isActive) mutable.value = EstadoSensorTanque(estado = "Permiso Bluetooth denegado")
                    Log.w(TAG, "Permiso Bluetooth denegado", error)
                } catch (error: IOException) {
                    if (isActive) mutable.value = EstadoSensorTanque(estado = "Conexión perdida. Revisa el sensor y vuelve a conectar")
                    Log.w(TAG, "Conexión Bluetooth interrumpida", error)
                } finally {
                    synchronized(bloqueo) {
                        if (socket === conexion) socket = null
                    }
                    cerrar(conexion)
                }
            }
        }
    }

    override fun desconectar() {
        synchronized(bloqueo) {
            trabajo?.cancel()
            trabajo = null
            cerrar(socket)
            socket = null
            mutable.value = EstadoSensorTanque()
        }
    }

    override fun calibrar(punto: PuntoCalibracion) = enviarCalibracion(punto.codigo)

    override fun borrarCalibracion() = enviarCalibracion("BORRAR")

    private fun enviarCalibracion(punto: String) {
        require(punto in listOf("VACIO", "1L", "2L", "BORRAR"))
        val conexion = synchronized(bloqueo) { socket }
        if (conexion == null || !estado.value.conectado) {
            mutable.update { it.copy(aviso = "Conecta el sensor antes de calibrar") }
            return
        }
        if (punto != "BORRAR") {
            mutable.update { it.copy(progreso = ProgresoCalibracion(punto, 0), aviso = null) }
        }
        alcance.launch {
            try {
                escribir(conexion, "CAL,$punto")
            } catch (error: IOException) {
                Log.w(TAG, "No se pudo enviar la calibración", error)
                synchronized(bloqueo) {
                    if (socket === conexion) {
                        cerrar(conexion)
                        mutable.value = EstadoSensorTanque(estado = "No se pudo enviar la calibración; vuelve a conectar")
                    }
                }
            } catch (error: SecurityException) {
                Log.w(TAG, "Permiso Bluetooth denegado al enviar", error)
                synchronized(bloqueo) {
                    if (socket === conexion) {
                        cerrar(conexion)
                        mutable.value = EstadoSensorTanque(estado = "Permiso Bluetooth denegado")
                    }
                }
            }
        }
    }

    private suspend fun escribir(conexion: BluetoothSocket, linea: String) = bloqueoEscritura.withLock {
        conexion.outputStream.write("$linea\n".toByteArray(Charsets.US_ASCII))
        conexion.outputStream.flush()
    }

    private fun aplicar(mensaje: MensajeTanque) {
        mutable.update { actual ->
            when (mensaje) {
                is MensajeTanque.Lectura -> actual.copy(distanciaCm = mensaje.distanciaCm, litros = mensaje.litros)
                is MensajeTanque.Puntos -> actual.copy(puntos = PuntosCalibracion(mensaje.vacio, mensaje.uno, mensaje.dos))
                is MensajeTanque.Progreso -> actual.copy(progreso = ProgresoCalibracion(mensaje.punto, mensaje.muestras), aviso = null)
                is MensajeTanque.Aviso -> actual.copy(
                    progreso = null,
                    aviso = mensaje.texto,
                    distanciaCm = if (mensaje.error && mensaje.texto == "Sin eco del sensor") null else actual.distanciaCm,
                    litros = if (mensaje.error && mensaje.texto == "Sin eco del sensor") null else actual.litros
                )
            }
        }
    }

    private fun cerrar(conexion: BluetoothSocket?) {
        try {
            conexion?.close()
        } catch (error: IOException) {
            Log.w(TAG, "No se pudo cerrar el socket Bluetooth", error)
        } catch (error: SecurityException) {
            Log.w(TAG, "Permiso Bluetooth denegado al cerrar", error)
        }
    }

    private companion object {
        const val TAG = "SensorTanqueClasico"
        const val NOMBRE = "Aguarda-Tanque"
        val SPP_UUID: UUID = UUID.fromString("00001101-0000-1000-8000-00805f9b34fb")
    }
}
