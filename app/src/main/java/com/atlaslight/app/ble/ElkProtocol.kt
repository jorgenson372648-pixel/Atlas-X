package com.atlaslight.app.ble

object ElkProtocol {
    const val SERVICE_UUID = "0000fff0-0000-1000-8000-00805f9b34fb"
    const val WRITE_UUID = "0000fff3-0000-1000-8000-00805f9b34fb"

    fun powerOnVariants(): List<ByteArray> = listOf(
        byteArrayOf(0x7E.toByte(), 0x04.toByte(), 0x04.toByte(), 0x01.toByte(), 0x00.toByte(), 0x01.toByte(), 0xFF.toByte(), 0x00.toByte(), 0xEF.toByte()),
        byteArrayOf(0x7E.toByte(), 0x04.toByte(), 0x04.toByte(), 0xF0.toByte(), 0x00.toByte(), 0x01.toByte(), 0xFF.toByte(), 0x00.toByte(), 0xEF.toByte()),
        byteArrayOf(0x7E.toByte(), 0x07.toByte(), 0x04.toByte(), 0xFF.toByte(), 0x00.toByte(), 0x01.toByte(), 0x02.toByte(), 0x01.toByte(), 0xEF.toByte()),
        byteArrayOf(0x7E.toByte(), 0x00.toByte(), 0x04.toByte(), 0xF0.toByte(), 0x00.toByte(), 0x01.toByte(), 0xFF.toByte(), 0x00.toByte(), 0xEF.toByte())
    )

    fun powerOffVariants(): List<ByteArray> = listOf(
        byteArrayOf(0x7E.toByte(), 0x04.toByte(), 0x04.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0xFF.toByte(), 0x00.toByte(), 0xEF.toByte()),
        byteArrayOf(0x7E.toByte(), 0x07.toByte(), 0x04.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0x02.toByte(), 0x01.toByte(), 0xEF.toByte()),
        byteArrayOf(0x7E.toByte(), 0x00.toByte(), 0x04.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0xFF.toByte(), 0x00.toByte(), 0xEF.toByte())
    )

    fun setColorVariants(r: Int, g: Int, b: Int): List<ByteArray> = listOf(
        byteArrayOf(0x7E.toByte(), 0x07.toByte(), 0x05.toByte(), 0x03.toByte(), r.toByte(), g.toByte(), b.toByte(), 0x10.toByte(), 0xEF.toByte()),
        byteArrayOf(0x7E.toByte(), 0x00.toByte(), 0x05.toByte(), 0x03.toByte(), r.toByte(), g.toByte(), b.toByte(), 0x00.toByte(), 0xEF.toByte()),
        byteArrayOf(0x7E.toByte(), 0x04.toByte(), 0x05.toByte(), 0x03.toByte(), r.toByte(), g.toByte(), b.toByte(), 0x10.toByte(), 0xEF.toByte())
    )

    fun setBrightnessVariants(value: Int): List<ByteArray> {
        val v = value.coerceIn(1, 100).toByte()
        return listOf(
            byteArrayOf(0x7E.toByte(), 0x04.toByte(), 0x01.toByte(), v, 0xFF.toByte(), 0xFF.toByte(), 0xFF.toByte(), 0x00.toByte(), 0xEF.toByte()),
            byteArrayOf(0x7E.toByte(), 0x07.toByte(), 0x01.toByte(), v, 0xFF.toByte(), 0xFF.toByte(), 0xFF.toByte(), 0x00.toByte(), 0xEF.toByte()),
            byteArrayOf(0x7E.toByte(), 0x00.toByte(), 0x01.toByte(), v, 0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0xEF.toByte())
        )
    }

    // Расширенные варианты эффектов
    fun setEffectVariants(mode: Int): List<ByteArray> {
        val m = mode.coerceIn(0, 28)
        val m128 = (m + 128).toByte()
        val mPlain = m.toByte()

        return listOf(
            // Классические с +128
            byteArrayOf(0x7E.toByte(), 0x05.toByte(), 0x03.toByte(), m128, 0x03.toByte(), 0xFF.toByte(), 0xFF.toByte(), 0x00.toByte(), 0xEF.toByte()),
            byteArrayOf(0x7E.toByte(), 0x07.toByte(), 0x03.toByte(), m128, 0x03.toByte(), 0xFF.toByte(), 0xFF.toByte(), 0x00.toByte(), 0xEF.toByte()),
            byteArrayOf(0x7E.toByte(), 0x00.toByte(), 0x03.toByte(), m128, 0x03.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0xEF.toByte()),
            byteArrayOf(0x7E.toByte(), 0x04.toByte(), 0x03.toByte(), m128, 0x03.toByte(), 0xFF.toByte(), 0xFF.toByte(), 0x00.toByte(), 0xEF.toByte()),

            // Без +128
            byteArrayOf(0x7E.toByte(), 0x05.toByte(), 0x03.toByte(), mPlain, 0x03.toByte(), 0xFF.toByte(), 0xFF.toByte(), 0x00.toByte(), 0xEF.toByte()),
            byteArrayOf(0x7E.toByte(), 0x07.toByte(), 0x03.toByte(), mPlain, 0x03.toByte(), 0xFF.toByte(), 0xFF.toByte(), 0x00.toByte(), 0xEF.toByte()),
            byteArrayOf(0x7E.toByte(), 0x00.toByte(), 0x03.toByte(), mPlain, 0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0xEF.toByte()),

            // Альтернативные заголовки
            byteArrayOf(0x7E.toByte(), 0x07.toByte(), 0x04.toByte(), 0x03.toByte(), m128, 0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0xEF.toByte()),
            byteArrayOf(0x7E.toByte(), 0x05.toByte(), 0x03.toByte(), m128, 0x00.toByte(), 0xFF.toByte(), 0xFF.toByte(), 0x00.toByte(), 0xEF.toByte())
        )
    }

    fun setEffectSpeedVariants(speed: Int): List<ByteArray> {
        val s = speed.coerceIn(0, 100).toByte()
        return listOf(
            byteArrayOf(0x7E.toByte(), 0x04.toByte(), 0x02.toByte(), s, 0xFF.toByte(), 0xFF.toByte(), 0xFF.toByte(), 0x00.toByte(), 0xEF.toByte()),
            byteArrayOf(0x7E.toByte(), 0x07.toByte(), 0x02.toByte(), s, 0xFF.toByte(), 0xFF.toByte(), 0xFF.toByte(), 0x00.toByte(), 0xEF.toByte()),
            byteArrayOf(0x7E.toByte(), 0x00.toByte(), 0x02.toByte(), s, 0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0xEF.toByte()),
            byteArrayOf(0x7E.toByte(), 0x05.toByte(), 0x02.toByte(), s, 0xFF.toByte(), 0xFF.toByte(), 0xFF.toByte(), 0x00.toByte(), 0xEF.toByte()),
            byteArrayOf(0x7E.toByte(), 0x07.toByte(), 0x02.toByte(), s, 0x00.toByte(), 0xFF.toByte(), 0xFF.toByte(), 0x00.toByte(), 0xEF.toByte())
        )
    }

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