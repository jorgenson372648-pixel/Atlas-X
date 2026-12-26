package com.atlaslight.app.ble

object ElkProtocol {

    const val SERVICE_UUID = "0000fff0-0000-1000-8000-00805f9b34fb"
    const val WRITE_UUID   = "0000fff3-0000-1000-8000-00805f9b34fb"

    fun powerOn(): ByteArray = byteArrayOf(
        0x7E, 0x07, 0x04, 0xFF.toByte(), 0x00, 0x01, 0x02, 0x01, 0xEF.toByte()
    )

    fun powerOff(): ByteArray = byteArrayOf(
        0x7E, 0x07, 0x04, 0x00, 0x00, 0x00, 0x02, 0x01, 0xEF.toByte()
    )

    fun setColor(r: Int, g: Int, b: Int): ByteArray = byteArrayOf(
        0x7E, 0x07, 0x05, 0x03,
        r.coerceIn(0, 255).toByte(),
        g.coerceIn(0, 255).toByte(),
        b.coerceIn(0, 255).toByte(),
        0x10, 0xEF.toByte()
    )

    fun setBrightness(level: Int): ByteArray {
        val v = level.coerceIn(0, 100)
        return byteArrayOf(
            0x7E, 0x04, 0x01, v.toByte(),
            0x01, 0xFF.toByte(), 0x02, 0x01, 0xEF.toByte()
        )
    }

    fun setBrightnessAlt(level: Int): ByteArray {
        val v = level.coerceIn(0, 100)
        return byteArrayOf(
            0x7E, 0x07, 0x01, v.toByte(),
            0xFF.toByte(), 0xFF.toByte(), 0xFF.toByte(), 0x00, 0xEF.toByte()
        )
    }

    fun setEffect(mode: Int): ByteArray = byteArrayOf(
        0x7E, 0x07, 0x03, mode.coerceIn(0, 255).toByte(),
        0x03, 0xFF.toByte(), 0xFF.toByte(), 0x00, 0xEF.toByte()
    )

    fun setEffectSpeed(speed: Int): ByteArray {
        val v = speed.coerceIn(0, 100)
        return byteArrayOf(
            0x7E, 0x04, 0x02, v.toByte(),
            0xFF.toByte(), 0xFF.toByte(), 0xFF.toByte(), 0x00, 0xEF.toByte()
        )
    }

    val EFFECT_PRESETS = listOf(
        EffectPreset(0x87, "Переливание"),
        EffectPreset(0x88, "Дыхание"),
        EffectPreset(0x89, "Мигание"),
        EffectPreset(0x8A, "Скачок"),
        EffectPreset(0x8B, "Радуга"),
        EffectPreset(0x8C, "Волна"),
        EffectPreset(0x90, "Строб"),
        EffectPreset(0x93, "Плавный"),
        EffectPreset(0x98, "Динамика"),
    )
}

data class EffectPreset(val mode: Int, val name: String)