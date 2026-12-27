package com.atlaslight.app.ui

import android.app.Application
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.AndroidViewModel
import com.atlaslight.app.ble.BleManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class MainViewModel(app: Application) : AndroidViewModel(app) {

    val ble = BleManager(app)

    val devices = ble.devices
    val isScanning = ble.isScanning
    val status = ble.status

    private val _selectedAddress = MutableStateFlow<String?>(null)
    val selectedAddress: StateFlow<String?> = _selectedAddress.asStateFlow()

    // Per-device state
    private val deviceBrightness = mutableMapOf<String, Float>()
    private val deviceIsOn = mutableMapOf<String, Boolean>()
    private val deviceColor = mutableMapOf<String, Color>()

    private val _brightness = MutableStateFlow(100f)
    val brightness: StateFlow<Float> = _brightness.asStateFlow()

    private val _effectSpeed = MutableStateFlow(50f)
    val effectSpeed: StateFlow<Float> = _effectSpeed.asStateFlow()

    private val _isOn = MutableStateFlow(true)
    val isOn: StateFlow<Boolean> = _isOn.asStateFlow()

    fun selectDevice(address: String?) {
        _selectedAddress.value = address
        if (address != null) {
            _brightness.value = deviceBrightness[address] ?: 100f
            _isOn.value = deviceIsOn[address] ?: true
        }
    }

    fun startScan() = ble.startScan()
    fun stopScan() = ble.stopScan()

    fun connect(address: String) = ble.connect(address)
    fun disconnect(address: String) = ble.disconnect(address)

    fun power(on: Boolean) {
        val addr = _selectedAddress.value ?: return
        deviceIsOn[addr] = on
        _isOn.value = on
        ble.power(addr, on)
    }

    private fun sendCurrentColor() {
        val addr = _selectedAddress.value ?: return
        val factor = _brightness.value / 100f
        val base = deviceColor[addr] ?: Color.Red
        val r = (base.red * 255 * factor).toInt().coerceIn(0, 255)
        val g = (base.green * 255 * factor).toInt().coerceIn(0, 255)
        val b = (base.blue * 255 * factor).toInt().coerceIn(0, 255)
        ble.setColor(addr, r, g, b)
        ble.setBrightness(addr, _brightness.value.toInt())
    }

    fun setColor(color: Color) {
        val addr = _selectedAddress.value ?: return
        deviceColor[addr] = color
        sendCurrentColor()
    }

    fun setBrightness(value: Float) {
        val addr = _selectedAddress.value ?: return
        val v = value.coerceIn(1f, 100f)
        deviceBrightness[addr] = v
        _brightness.value = v
        sendCurrentColor()
    }

    fun setEffect(mode: Int) {
        val addr = _selectedAddress.value ?: return
        ble.setEffect(addr, mode)
    }

    fun setEffectSpeed(value: Float) {
        _effectSpeed.value = value
        val addr = _selectedAddress.value ?: return
        ble.setEffectSpeed(addr, value.toInt())
    }

    fun applyPresetColor(r: Int, g: Int, b: Int) {
        setColor(Color(r / 255f, g / 255f, b / 255f))
    }

    override fun onCleared() {
        ble.close()
        super.onCleared()
    }
}