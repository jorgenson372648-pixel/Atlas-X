package com.atlaslight.app.ble

import android.annotation.SuppressLint
import android.bluetooth.*
import android.bluetooth.le.*
import android.content.Context
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.util.Log
import com.atlaslight.app.data.LedDevice
import com.atlaslight.app.data.detectCapabilities
import com.atlaslight.app.data.detectType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

@SuppressLint("MissingPermission")
class BleManager(private val context: Context) {

    private val tag = "AtlasBle"

    private val bluetoothManager =
        context.getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager
    private val adapter: BluetoothAdapter? = bluetoothManager.adapter
    private val scanner: BluetoothLeScanner? = adapter?.bluetoothLeScanner

    private val _devices = MutableStateFlow<List<LedDevice>>(emptyList())
    val devices: StateFlow<List<LedDevice>> = _devices.asStateFlow()

    private val _isScanning = MutableStateFlow(false)
    val isScanning: StateFlow<Boolean> = _isScanning.asStateFlow()

    private val _status = MutableStateFlow("Готов")
    val status: StateFlow<String> = _status.asStateFlow()

    private val gattMap = ConcurrentHashMap<String, BluetoothGatt>()
    private val writeCharMap = ConcurrentHashMap<String, BluetoothGattCharacteristic>()
    private val writeTypeMap = ConcurrentHashMap<String, Int>()

    private val mainHandler = Handler(Looper.getMainLooper())

    private val scanCallback = object : ScanCallback() {
        override fun onScanResult(callbackType: Int, result: ScanResult) {
            val device = result.device ?: return
            val address = device.address
            val name = result.scanRecord?.deviceName ?: device.name ?: "Unknown"

            if (name.isBlank() || name == "Unknown") return

            Log.d(tag, "Found: $name ($address) RSSI=${result.rssi}")

            _devices.update { list ->
                if (list.any { it.address == address }) list
                else list + LedDevice(
                    address = address,
                    name = name.trim(),
                    type = detectType(name)
                )
            }
        }

        override fun onScanFailed(errorCode: Int) {
            Log.e(tag, "Scan failed: $errorCode")
            _isScanning.value = false
            _status.value = "Ошибка сканирования: $errorCode"
        }
    }

    fun startScan() {
        if (adapter == null || !adapter.isEnabled) {
            _status.value = "Bluetooth выключен"
            return
        }
        if (_isScanning.value) return

        _devices.value = emptyList()
        _isScanning.value = true
        _status.value = "Сканирование всех устройств…"

        val settings = ScanSettings.Builder()
            .setScanMode(ScanSettings.SCAN_MODE_LOW_LATENCY)
            .setReportDelay(0)
            .build()

        scanner?.startScan(null, settings, scanCallback)

        mainHandler.postDelayed({ stopScan() }, 20_000)
    }

    fun stopScan() {
        if (!_isScanning.value) return
        try {
            scanner?.stopScan(scanCallback)
        } catch (e: Exception) {
            Log.w(tag, "stopScan error", e)
        }
        _isScanning.value = false
        _status.value = "Найдено устройств: ${_devices.value.size}"
    }

    fun connect(address: String) {
        val device = adapter?.getRemoteDevice(address) ?: run {
            _status.value = "Устройство не найдено"
            return
        }
        _status.value = "Подключение к $address…"
        stopScan()

        val gatt = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            device.connectGatt(context, false, gattCallback, BluetoothDevice.TRANSPORT_LE)
        } else {
            device.connectGatt(context, false, gattCallback)
        }
        gattMap[address] = gatt
    }

    fun disconnect(address: String) {
        gattMap[address]?.let {
            it.disconnect()
            it.close()
        }
        gattMap.remove(address)
        writeCharMap.remove(address)
        writeTypeMap.remove(address)
        updateDevice(address) { it.copy(isConnected = false) }
        _status.value = "Отключено"
    }

    fun disconnectAll() {
        gattMap.keys.toList().forEach { disconnect(it) }
    }

    fun power(address: String, on: Boolean) {
        val variants = if (on) ElkProtocol.powerOnVariants() else ElkProtocol.powerOffVariants()
        val action = if (on) "Power ON" else "Power OFF"

        variants.forEachIndexed { index, cmd ->
            mainHandler.postDelayed({
                Log.i(tag, "$action variant ${index + 1}/${variants.size} → ${cmd.toHex()}")
                write(address, cmd)
            }, index * 600L)
        }
        updateDevice(address) { it.copy(isOn = on) }
    }

    fun setColor(address: String, r: Int, g: Int, b: Int) {
        val variants = ElkProtocol.setColorVariants(r, g, b)
        variants.forEachIndexed { index, cmd ->
            mainHandler.postDelayed({
                Log.i(tag, "Color RGB($r,$g,$b) variant ${index + 1}/${variants.size} → ${cmd.toHex()}")
                write(address, cmd)
            }, index * 500L)
        }
        updateDevice(address) { it.copy(red = r, green = g, blue = b, isOn = true) }
    }

    fun setBrightness(address: String, level: Int) {
        val variants = ElkProtocol.setBrightnessVariants(level)
        variants.forEachIndexed { index, cmd ->
            mainHandler.postDelayed({
                Log.i(tag, "Brightness $level variant ${index + 1}/${variants.size} → ${cmd.toHex()}")
                write(address, cmd)
            }, index * 500L)
        }
        updateDevice(address) { it.copy(brightness = level) }
    }

    fun setEffect(address: String, mode: Int) {
        power(address, true)

        mainHandler.postDelayed({
            val variants = ElkProtocol.setEffectVariants(mode)
            variants.forEachIndexed { index, cmd ->
                mainHandler.postDelayed({
                    Log.i(tag, "Effect mode=$mode variant ${index + 1}/${variants.size} → ${cmd.toHex()}")
                    write(address, cmd)
                }, index * 800L)
            }
        }, 800)

        updateDevice(address) { it.copy(lastEffect = mode, isOn = true) }
    }

    fun setEffectSpeed(address: String, speed: Int) {
        val variants = ElkProtocol.setEffectSpeedVariants(speed)
        variants.forEachIndexed { index, cmd ->
            mainHandler.postDelayed({
                Log.i(tag, "Effect speed=$speed variant ${index + 1}/${variants.size} → ${cmd.toHex()}")
                write(address, cmd)
            }, index * 600L)
        }
    }

    fun sendRaw(address: String, bytes: ByteArray) {
        Log.i(tag, "RAW → ${bytes.toHex()}")
        write(address, bytes)
    }

    private fun write(address: String, data: ByteArray) {
        val gatt = gattMap[address]
        val char = writeCharMap[address]
        if (gatt == null || char == null) {
            Log.w(tag, "No write characteristic for $address")
            _status.value = "Нет характеристики записи"
            return
        }

        val preferredType = writeTypeMap[address] ?: BluetoothGattCharacteristic.WRITE_TYPE_NO_RESPONSE
        char.value = data
        char.writeType = preferredType

        val ok = gatt.writeCharacteristic(char)
        Log.d(tag, "Write ${data.toHex()} type=$preferredType → $ok")

        if (!ok) {
            val fallback = if (preferredType == BluetoothGattCharacteristic.WRITE_TYPE_NO_RESPONSE)
                BluetoothGattCharacteristic.WRITE_TYPE_DEFAULT
            else
                BluetoothGattCharacteristic.WRITE_TYPE_NO_RESPONSE

            char.writeType = fallback
            val ok2 = gatt.writeCharacteristic(char)
            Log.d(tag, "Fallback write type=$fallback → $ok2")
            if (ok2) {
                writeTypeMap[address] = fallback
            } else {
                _status.value = "Ошибка записи"
            }
        }
    }

    private fun updateDevice(address: String, transform: (LedDevice) -> LedDevice) {
        _devices.update { list ->
            list.map { if (it.address == address) transform(it) else it }
        }
    }

    private val gattCallback = object : BluetoothGattCallback() {
        override fun onConnectionStateChange(gatt: BluetoothGatt, status: Int, newState: Int) {
            val address = gatt.device.address
            if (status != BluetoothGatt.GATT_SUCCESS) {
                Log.e(tag, "Connection error $status for $address")
                _status.value = "Ошибка подключения: $status"
                gatt.close()
                gattMap.remove(address)
                return
            }
            when (newState) {
                BluetoothProfile.STATE_CONNECTED -> {
                    Log.i(tag, "Connected $address")
                    _status.value = "Подключено, ищем сервисы…"
                    updateDevice(address) { it.copy(isConnected = true) }
                    mainHandler.postDelayed({
                        gatt.discoverServices()
                    }, 600)
                }
                BluetoothProfile.STATE_DISCONNECTED -> {
                    Log.i(tag, "Disconnected $address")
                    updateDevice(address) { it.copy(isConnected = false) }
                    gatt.close()
                    gattMap.remove(address)
                    writeCharMap.remove(address)
                    writeTypeMap.remove(address)
                    _status.value = "Отключено"
                }
            }
        }

        override fun onServicesDiscovered(gatt: BluetoothGatt, status: Int) {
            if (status != BluetoothGatt.GATT_SUCCESS) {
                _status.value = "Ошибка discovery: $status"
                return
            }

            val address = gatt.device.address
            Log.i(tag, "Services discovered for $address, total services: ${gatt.services.size}")

            var writeChar: BluetoothGattCharacteristic? = null

            val elkService = gatt.getService(UUID.fromString(ElkProtocol.SERVICE_UUID))
            writeChar = elkService?.getCharacteristic(UUID.fromString(ElkProtocol.WRITE_UUID))

            if (writeChar == null) {
                for (service in gatt.services) {
                    for (char in service.characteristics) {
                        val props = char.properties
                        if (props and BluetoothGattCharacteristic.PROPERTY_WRITE != 0 ||
                            props and BluetoothGattCharacteristic.PROPERTY_WRITE_NO_RESPONSE != 0
                        ) {
                            writeChar = char
                            Log.i(tag, "Found write char: ${char.uuid}")
                            break
                        }
                    }
                    if (writeChar != null) break
                }
            }

            if (writeChar == null) {
                _status.value = "Характеристика записи не найдена"
                Log.w(tag, "No writable characteristic found for $address")
                return
            }

            writeCharMap[address] = writeChar

            val props = writeChar.properties
            val preferred = if (props and BluetoothGattCharacteristic.PROPERTY_WRITE_NO_RESPONSE != 0) {
                BluetoothGattCharacteristic.WRITE_TYPE_NO_RESPONSE
            } else {
                BluetoothGattCharacteristic.WRITE_TYPE_DEFAULT
            }
            writeTypeMap[address] = preferred
            Log.i(tag, "Using write char ${writeChar.uuid} type=$preferred")

            // Автоопределение возможностей
            updateDevice(address) { device ->
                val caps = detectCapabilities(device.name, device.type)
                Log.i(tag, "Capabilities for ${device.name}: RGB=${caps.supportsRGB}, CCT=${caps.supportsCCT}, Effects=${caps.supportsEffects}")
                device.copy(capabilities = caps)
            }

            _status.value = "Готово к управлению"
        }

        override fun onCharacteristicWrite(
            gatt: BluetoothGatt,
            characteristic: BluetoothGattCharacteristic,
            status: Int
        ) {
            if (status != BluetoothGatt.GATT_SUCCESS) {
                Log.w(tag, "Write failed status=$status")
            }
        }
    }

    fun close() {
        stopScan()
        disconnectAll()
    }

    private fun ByteArray.toHex(): String =
        joinToString(" ") { "%02X".format(it) }
}