package com.atlaslight.app.ui

import android.app.Application
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.AndroidViewModel
import com.atlaslight.app.ble.BleManager
import com.atlaslight.app.ui.theme.AppTheme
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

    // Groups: name -> list of device addresses
    private val _groups = MutableStateFlow<Map<String, List<String>>>(emptyMap())
    val groups: StateFlow<Map<String, List<String>>> = _groups.asStateFlow()

    private val _activeGroup = MutableStateFlow<String?>(null)
    val activeGroup: StateFlow<String?> = _activeGroup.asStateFlow()

    private val _theme = MutableStateFlow(AppTheme.Black)
    val theme: StateFlow<AppTheme> = _theme.asStateFlow()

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

    fun setTheme(theme: AppTheme) {
        _theme.value = theme
    }

    fun createGroup(name: String, addresses: List<String>) {
        if (name.isBlank() || addresses.isEmpty()) return
        _groups.update { it + (name to addresses) }
    }

    fun deleteGroup(name: String) {
        _groups.update { it - name }
        if (_activeGroup.value == name) _activeGroup.value = null
    }

    fun selectGroup(name: String?) {
        _activeGroup.value = name
        if (name != null) _selectedAddress.value = null
    }

    fun selectDevice(address: String?) {
        _selectedAddress.value = address
        _activeGroup.value = null
        if (address != null) {
            _brightness.value = deviceBrightness[address] ?: 100f
            _isOn.value = deviceIsOn[address] ?: true
        }
    }

    private fun targetAddresses(): List<String> {
        val group = _activeGroup.value
        return if (group != null) {
            _groups.value[group] ?: emptyList()
        } else {
            _selectedAddress.value?.let { listOf(it) } ?: emptyList()
        }
    }

    fun startScan() = ble.startScan()
    fun stopScan() = ble.stopScan()

    fun connect(address: String) = ble.connect(address)
    fun disconnect(address: String) = ble.disconnect(address)

    fun power(on: Boolean) {
        val targets = targetAddresses()
        if (targets.isEmpty()) return
        targets.forEach { addr ->
            deviceIsOn[addr] = on
            ble.power(addr, on)
        }
        _isOn.value = on
    }

    private fun sendCurrentColor() {
        val targets = targetAddresses()
        if (targets.isEmpty()) return
        val factor = _brightness.value / 100f
        targets.forEach { addr ->
            val base = deviceColor[addr] ?: Color.White
            val r = (base.red * 255 * factor).toInt().coerceIn(0, 255)
            val g = (base.green * 255 * factor).toInt().coerceIn(0, 255)
            val b = (base.blue * 255 * factor).toInt().coerceIn(0, 255)
            ble.setColor(addr, r, g, b)
        }
    }

    fun setColor(color: Color) {
        val targets = targetAddresses()
        if (targets.isEmpty()) return
        targets.forEach { deviceColor[it] = color }
        sendCurrentColor()
    }

    fun setBrightness(value: Float) {
        val v = value.coerceIn(5f, 100f)
        val targets = targetAddresses()
        if (targets.isEmpty()) return
        targets.forEach { deviceBrightness[it] = v }
        _brightness.value = v
        sendCurrentColor()
    }

    fun setEffect(mode: Int) {
        val targets = targetAddresses()
        if (targets.isEmpty()) return
        targets.forEach { ble.setEffect(it, mode) }
    }

    fun setEffectSpeed(value: Float) {
        _effectSpeed.value = value
        val targets = targetAddresses()
        if (targets.isEmpty()) return
        targets.forEach { ble.setEffectSpeed(it, value.toInt()) }
    }

    fun applyPresetColor(r: Int, g: Int, b: Int) {
        setColor(Color(r / 255f, g / 255f, b / 255f))
    }

    override fun onCleared() {
        ble.close()
        super.onCleared()
    }
}