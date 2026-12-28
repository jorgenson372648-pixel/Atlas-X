package com.atlaslight.app.ui

import android.app.Application
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.atlaslight.app.ble.BleManager
import com.atlaslight.app.ui.theme.AppTheme
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.sin

class MainViewModel(app: Application) : AndroidViewModel(app) {

    val ble = BleManager(app)

    val devices = ble.devices
    val isScanning = ble.isScanning
    val status = ble.status

    private val _selectedAddress = MutableStateFlow<String?>(null)
    val selectedAddress: StateFlow<String?> = _selectedAddress.asStateFlow()

    private val _groups = MutableStateFlow<Map<String, List<String>>>(emptyMap())
    val groups: StateFlow<Map<String, List<String>>> = _groups.asStateFlow()

    private val _activeGroup = MutableStateFlow<String?>(null)
    val activeGroup: StateFlow<String?> = _activeGroup.asStateFlow()

    private val _theme = MutableStateFlow(AppTheme.Black)
    val theme: StateFlow<AppTheme> = _theme.asStateFlow()

    private val deviceBrightness = mutableMapOf<String, Float>()
    private val deviceIsOn = mutableMapOf<String, Boolean>()
    private val deviceColor = mutableMapOf<String, Color>()

    private val _brightness = MutableStateFlow(100f)
    val brightness: StateFlow<Float> = _brightness.asStateFlow()

    private val _effectSpeed = MutableStateFlow(50f)
    val effectSpeed: StateFlow<Float> = _effectSpeed.asStateFlow()

    private val _isOn = MutableStateFlow(true)
    val isOn: StateFlow<Boolean> = _isOn.asStateFlow()

    private var effectJob: Job? = null
    private var currentEffectMode: Int? = null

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
        stopEffect()
        _activeGroup.value = name
        if (name != null) _selectedAddress.value = null
    }

    fun selectDevice(address: String?) {
        stopEffect()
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
        if (!on) stopEffect()
        val targets = targetAddresses()
        if (targets.isEmpty()) return
        targets.forEach { addr ->
            deviceIsOn[addr] = on
            ble.power(addr, on)
        }
        _isOn.value = on
    }

    private fun sendColorToTargets(color: Color) {
        val targets = targetAddresses()
        if (targets.isEmpty()) return
        val factor = _brightness.value / 100f
        targets.forEach { addr ->
            val r = (color.red * 255 * factor).toInt().coerceIn(0, 255)
            val g = (color.green * 255 * factor).toInt().coerceIn(0, 255)
            val b = (color.blue * 255 * factor).toInt().coerceIn(0, 255)
            ble.setColor(addr, r, g, b)
        }
    }

    fun setColor(color: Color) {
        stopEffect()
        val targets = targetAddresses()
        if (targets.isEmpty()) return
        targets.forEach { deviceColor[it] = color }
        sendColorToTargets(color)
    }

    fun setBrightness(value: Float) {
        val v = value.coerceIn(5f, 100f)
        val targets = targetAddresses()
        if (targets.isEmpty()) return
        targets.forEach { deviceBrightness[it] = v }
        _brightness.value = v
        // Если эффект не идёт — просто обновляем текущий цвет
        if (effectJob == null || effectJob?.isActive != true) {
            val base = targets.firstOrNull()?.let { deviceColor[it] } ?: Color.White
            sendColorToTargets(base)
        }
    }

    fun setEffect(mode: Int) {
        stopEffect()
        val targets = targetAddresses()
        if (targets.isEmpty()) return
        currentEffectMode = mode
        effectJob = viewModelScope.launch {
            runSoftwareEffect(mode)
        }
    }

    fun setEffectSpeed(value: Float) {
        _effectSpeed.value = value.coerceIn(0f, 100f)
    }

    fun applyPresetColor(r: Int, g: Int, b: Int) {
        setColor(Color(r / 255f, g / 255f, b / 255f))
    }

    private fun stopEffect() {
        effectJob?.cancel()
        effectJob = null
        currentEffectMode = null
    }

    private suspend fun runSoftwareEffect(mode: Int) {
        val colors = listOf(
            Color.Red, Color(1f, 0.5f, 0f), Color.Yellow, Color.Green,
            Color.Cyan, Color.Blue, Color(0.5f, 0f, 1f), Color.Magenta
        )
        var step = 0f
        var colorIndex = 0

        while (true) {
            if (!kotlinx.coroutines.currentCoroutineContext().isActive) break

            val speed = _effectSpeed.value
            // Скорость: 0 = медленно (~800 мс), 100 = быстро (~80 мс)
            val delayMs = (800 - (speed / 100f) * 720).toLong().coerceAtLeast(50)

            when (mode) {
                0 -> { // Плавный (радуга)
                    val hue = (step % 360f)
                    val color = hsvToColor(hue, 1f, 1f)
                    sendColorToTargets(color)
                    step += 8f
                }
                1 -> { // Скачок
                    sendColorToTargets(colors[colorIndex % colors.size])
                    colorIndex++
                }
                2 -> { // Мигание (белый / чёрный)
                    val on = (step.toInt() % 2 == 0)
                    sendColorToTargets(if (on) Color.White else Color.Black)
                    step++
                }
                3 -> { // Градиент (два цвета туда-сюда)
                    val t = (sin(step * 0.05f) + 1f) / 2f
                    val c1 = Color.Red
                    val c2 = Color.Blue
                    val color = Color(
                        c1.red + (c2.red - c1.red) * t,
                        c1.green + (c2.green - c1.green) * t,
                        c1.blue + (c2.blue - c1.blue) * t
                    )
                    sendColorToTargets(color)
                    step++
                }
                4 -> { // Дыхание
                    val t = (sin(step * 0.08f) + 1f) / 2f
                    val brightnessFactor = 0.15f + t * 0.85f
                    val base = Color.White
                    val color = Color(
                        base.red * brightnessFactor,
                        base.green * brightnessFactor,
                        base.blue * brightnessFactor
                    )
                    sendColorToTargets(color)
                    step++
                }
                5 -> { // Волна (по кругу цветов)
                    sendColorToTargets(colors[colorIndex % colors.size])
                    colorIndex++
                }
                else -> sendColorToTargets(Color.White)
            }

            delay(delayMs)
        }
    }

    private fun hsvToColor(h: Float, s: Float, v: Float): Color {
        val c = v * s
        val x = c * (1 - kotlin.math.abs((h / 60f) % 2 - 1))
        val m = v - c
        val (r, g, b) = when {
            h < 60 -> Triple(c, x, 0f)
            h < 120 -> Triple(x, c, 0f)
            h < 180 -> Triple(0f, c, x)
            h < 240 -> Triple(0f, x, c)
            h < 300 -> Triple(x, 0f, c)
            else -> Triple(c, 0f, x)
        }
        return Color(r + m, g + m, b + m)
    }

    override fun onCleared() {
        stopEffect()
        ble.close()
        super.onCleared()
    }
}