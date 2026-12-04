package com.example.aguardapp.feature.sensor.data.bluetooth

import android.annotation.SuppressLint
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothGatt
import android.bluetooth.BluetoothGattCallback
import android.bluetooth.BluetoothGattCharacteristic
import android.bluetooth.BluetoothGattDescriptor
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothProfile
import android.bluetooth.le.ScanCallback
import android.bluetooth.le.ScanFilter
import android.bluetooth.le.ScanResult
import android.bluetooth.le.ScanSettings
import android.content.Context
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.ParcelUuid
import kotlin.time.Clock
import kotlin.time.ExperimentalTime
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import com.example.aguardapp.feature.sensor.domain.model.ConexionBluetooth
import com.example.aguardapp.feature.sensor.domain.model.LecturaSensor
import com.example.aguardapp.feature.sensor.domain.repository.SensorBluetooth

private const val TIEMPO_DE_BUSQUEDA_MS = 15_000L

@SuppressLint("MissingPermission")
class SensorBluetoothBle(private val context: Context) : SensorBluetooth {
    private val adaptador = (context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager)?.adapter
    private val principal = Handler(Looper.getMainLooper())
    private var gatt: BluetoothGatt? = null

    private val estado = MutableStateFlow<ConexionBluetooth>(ConexionBluetooth.Desconectado)
    override val conexion: StateFlow<ConexionBluetooth> = estado.asStateFlow()

    private val recibidas = MutableSharedFlow<LecturaSensor>(extraBufferCapacity = 16)
    override val lecturas: SharedFlow<LecturaSensor> = recibidas.asSharedFlow()

    override fun conectar() {
        if (estado.value == ConexionBluetooth.Buscando || estado.value == ConexionBluetooth.Conectando) return
        if (estado.value is ConexionBluetooth.Conectado) return
        val adaptador = adaptador ?: return fallar("Este teléfono no tiene Bluetooth")
        if (!adaptador.isEnabled) return fallar("Activa el Bluetooth del teléfono")
        if (!tienePermisosBluetooth(context)) return fallar("Falta el permiso de Bluetooth")
        val escaner = adaptador.bluetoothLeScanner ?: return fallar("Activa el Bluetooth del teléfono")

        estado.value = ConexionBluetooth.Buscando
        val filtro = ScanFilter.Builder().setServiceUuid(ParcelUuid(ProtocoloBluetooth.SERVICIO)).build()
        val ajustes = ScanSettings.Builder().setScanMode(ScanSettings.SCAN_MODE_LOW_LATENCY).build()
        escaner.startScan(listOf(filtro), ajustes, busqueda)
        principal.postDelayed(finDeLaBusqueda, TIEMPO_DE_BUSQUEDA_MS)
    }

    override fun desconectar() {
        detenerBusqueda()
        gatt?.disconnect()
        gatt?.close()
        gatt = null
        estado.value = ConexionBluetooth.Desconectado
    }

    private val finDeLaBusqueda = Runnable {
        if (estado.value == ConexionBluetooth.Buscando) {
            detenerBusqueda()
            fallar("No se encontró el sensor. Acércate y revisa que esté encendido")
        }
    }

    private fun detenerBusqueda() {
        principal.removeCallbacks(finDeLaBusqueda)
        if (adaptador?.isEnabled == true) adaptador.bluetoothLeScanner?.stopScan(busqueda)
    }

    private fun fallar(motivo: String) {
        estado.value = ConexionBluetooth.Fallo(motivo)
    }

    private val busqueda = object : ScanCallback() {
        override fun onScanResult(tipo: Int, resultado: ScanResult) {
            if (estado.value != ConexionBluetooth.Buscando) return
            detenerBusqueda()
            estado.value = ConexionBluetooth.Conectando
            gatt = resultado.device.connectGatt(context, false, eventos, BluetoothDevice.TRANSPORT_LE)
        }

        override fun onScanFailed(codigo: Int) {
            principal.removeCallbacks(finDeLaBusqueda)
            fallar("No se pudo buscar el sensor (código $codigo)")
        }
    }

    private val eventos = object : BluetoothGattCallback() {
        override fun onConnectionStateChange(gatt: BluetoothGatt, resultado: Int, nuevoEstado: Int) {
            if (resultado == BluetoothGatt.GATT_SUCCESS && nuevoEstado == BluetoothProfile.STATE_CONNECTED) {
                gatt.discoverServices()
                return
            }
            gatt.close()
            this@SensorBluetoothBle.gatt = null
            if (estado.value != ConexionBluetooth.Desconectado) fallar("Se perdió la conexión con el sensor")
        }

        override fun onServicesDiscovered(gatt: BluetoothGatt, resultado: Int) {
            val caracteristica = gatt.getService(ProtocoloBluetooth.SERVICIO)?.getCharacteristic(ProtocoloBluetooth.LECTURA)
            if (resultado != BluetoothGatt.GATT_SUCCESS || caracteristica == null) {
                fallar("Ese dispositivo no es un sensor Aguarda")
                gatt.disconnect()
                return
            }
            activarAvisos(gatt, caracteristica)
            estado.value = ConexionBluetooth.Conectado(gatt.device.name ?: ProtocoloBluetooth.NOMBRE_SENSOR)
        }

        override fun onCharacteristicChanged(gatt: BluetoothGatt, caracteristica: BluetoothGattCharacteristic, valor: ByteArray) {
            recibir(valor)
        }

        @Deprecated("Se usa solo en Android 12 o anterior")
        @Suppress("DEPRECATION")
        override fun onCharacteristicChanged(gatt: BluetoothGatt, caracteristica: BluetoothGattCharacteristic) {
            recibir(caracteristica.value ?: return)
        }
    }

    @Suppress("DEPRECATION")
    private fun activarAvisos(gatt: BluetoothGatt, caracteristica: BluetoothGattCharacteristic) {
        gatt.setCharacteristicNotification(caracteristica, true)
        val descriptor = caracteristica.getDescriptor(ProtocoloBluetooth.DESCRIPTOR_AVISOS) ?: return
        val activar = BluetoothGattDescriptor.ENABLE_NOTIFICATION_VALUE
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            gatt.writeDescriptor(descriptor, activar)
        } else {
            descriptor.value = activar
            gatt.writeDescriptor(descriptor)
        }
    }

    @OptIn(ExperimentalTime::class)
    private fun recibir(valor: ByteArray) {
        val lectura = interpretarMensaje(valor.decodeToString(), Clock.System.now()) ?: return
        recibidas.tryEmit(lectura)
    }
}
