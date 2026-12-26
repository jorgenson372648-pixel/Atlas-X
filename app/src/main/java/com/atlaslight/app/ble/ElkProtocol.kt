package com.atlaslight.app.ble

object ElkProtocol {
    const val SERVICE_UUID = "0000fff0-0000-1000-8000-00805f9b34fb"
    const val WRITE_UUID = "0000fff3-0000-1000-8000-00805f9b34fb"

    // ========== POWER ON варианты ==========
    fun powerOnVariants(): List<ByteArray> = listOf(
        byteArrayOf(0x7E.toByte(), 0x04.toByte(), 0x04.toByte(), 0x01.toByte(), 0x00.toByte(), 0x01.toByte(), 0xFF.toByte(), 0x00.toByte(), 0xEF.toByte()),
        byteArrayOf(0x7E.toByte(), 0x04.toByte(), 0x04.toByte(), 0xF0.toByte(), 0x00.toByte(), 0x01.toByte(), 0xFF.toByte(), 0x00.toByte(), 0xEF.toByte()),
        byteArrayOf(0x7E.toByte(), 0x07.toByte(), 0x04.toByte(), 0xFF.toByte(), 0x00.toByte(), 0x01.toByte(), 0x02.toByte(), 0x01.toByte(), 0xEF.toByte()),
        byteArrayOf(0x7E.toByte(), 0x00.toByte(), 0x04.toByte(), 0xF0.toByte(), 0x00.toByte(), 0x01.toByte(), 0xFF.toByte(), 0x00.toByte(), 0xEF.toByte()),
        byteArrayOf(0x7E.toByte(), 0x07.toByte(), 0x04.toByte(), 0x01.toByte(), 0x00.toByte(), 0x01.toByte(), 0xFF.toByte(), 0x00.toByte(), 0xEF.toByte())
    )

    // ========== POWER OFF варианты ==========
    fun powerOffVariants(): List<ByteArray> = listOf(
        byteArrayOf(0x7E.toByte(), 0x04.toByte(), 0x04.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0xFF.toByte(), 0x00.toByte(), 0xEF.toByte()),
        byteArrayOf(0x7E.toByte(), 0x07.toByte(), 0x04.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0x02.toByte(), 0x01.toByte(), 0xEF.toByte()),
        byteArrayOf(0x7E.toByte(), 0x00.toByte(), 0x04.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0xFF.toByte(), 0x00.toByte(), 0xEF.toByte())
    )

    // ========== Цвет варианты ==========
    fun setColorVariants(r: Int, g: Int, b: Int): List<ByteArray> = listOf(
        byteArrayOf(0x7E.toByte(), 0x07.toByte(), 0x05.toByte(), 0x03.toByte(), r.toByte(), g.toByte(), b.toByte(), 0x10.toByte(), 0xEF.toByte()),
        byteArrayOf(0x7E.toByte(), 0x00.toByte(), 0x05.toByte(), 0x03.toByte(), r.toByte(), g.toByte(), b.toByte(), 0x00.toByte(), 0xEF.toByte()),
        byteArrayOf(0x7E.toByte(), 0x04.toByte(), 0x05.toByte(), 0x03.toByte(), r.toByte(), g.toByte(), b.toByte(), 0x10.toByte(), 0xEF.toByte()),
        byteArrayOf(0x7E.toByte(), 0x07.toByte(), 0x05.toByte(), 0x03.toByte(), r.toByte(), g.toByte(), b.toByte(), 0x00.toByte(), 0xEF.toByte())
    )

    // ========== Яркость варианты ==========
    fun setBrightnessVariants(value: Int): List<ByteArray> {
    val v = value.coerceIn(1, 100).toByte()
    return listOf(
        // Самый частый рабочий (Lotus Lantern / ELK-BLEDOM)
        byteArrayOf(0x7E.toByte(), 0x04.toByte(), 0x01.toByte(), v, 0xFF.toByte(), 0xFF.toByte(), 0xFF.toByte(), 0x00.toByte(), 0xEF.toByte()),
        // Вариант с 0x00 в начале
        byteArrayOf(0x7E.toByte(), 0x00.toByte(), 0x01.toByte(), v, 0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0xEF.toByte()),
        // Вариант 0x07
        byteArrayOf(0x7E.toByte(), 0x07.toByte(), 0x01.toByte(), v, 0xFF.toByte(), 0xFF.toByte(), 0xFF.toByte(), 0x00.toByte(), 0xEF.toByte()),
        // BLEDOB-стиль
        byteArrayOf(0x7E.toByte(), 0x04.toByte(), 0x01.toByte(), v, 0x01.toByte(), 0xFF.toByte(), 0x02.toByte(), 0x01.toByte(), 0xEF.toByte()),
        // Ещё один запасной
        byteArrayOf(0x7E.toByte(), 0x04.toByte(), 0x01.toByte(), v, 0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0xEF.toByte())
    )
}

    // ========== Эффекты ==========
    fun setEffect(mode: Int): ByteArray {
        val m = (mode.coerceIn(0, 28) + 128).toByte()
        return byteArrayOf(
            0x7E.toByte(), 0x05.toByte(), 0x03.toByte(), m,
            0x03.toByte(), 0xFF.toByte(), 0xFF.toByte(), 0x00.toByte(), 0xEF.toByte()
        )
    }

    fun setEffectSpeed(speed: Int): ByteArray {
        val s = speed.coerceIn(0, 100).toByte()
        return byteArrayOf(
            0x7E.toByte(), 0x04.toByte(), 0x02.toByte(), s,
            0xFF.toByte(), 0xFF.toByte(), 0xFF.toByte(), 0x00.toByte(), 0xEF.toByte()
        )
    }

    // Синхронизация времени
    fun syncTime(): ByteArray {
        val cal = java.util.Calendar.getInstance()
        return byteArrayOf(
            0x7E.toByte(), 0x07.toByte(), 0x83.toByte(),
            cal.get(java.util.Calendar.HOUR_OF_DAY).toByte(),
            cal.get(java.util.Calendar.MINUTE).toByte(),
            cal.get(java.util.Calendar.SECOND).toByte(),
            (cal.get(java.util.Calendar.DAY_OF_WEEK) - 1).toByte(),
            0xFF.toByte(), 0xEF.toByte()
        )
    }

    val EFFECT_PRESETS = listOf(
        EffectPreset("Плавный", 0),
        EffectPreset("Скачок", 1),
        EffectPreset("Мигание", 2),
        EffectPreset("Градиент", 3),
        EffectPreset("Дыхание", 4),
        EffectPreset("Волна", 5)
    )
}

data class EffectPreset(val name: String, val mode: Int)