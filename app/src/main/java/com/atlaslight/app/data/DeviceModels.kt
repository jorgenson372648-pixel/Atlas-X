package com.atlaslight.app.data

enum class ControllerType {
    BLEDOB,
    BLEDDM,
    BLEDOM,
    CCT,
    RGB,
    RGBCCT,
    UNKNOWN
}

data class DeviceCapabilities(
    val supportsPower: Boolean = true,
    val supportsBrightness: Boolean = true,
    val supportsRGB: Boolean = false,
    val supportsCCT: Boolean = false,
    val supportsEffects: Boolean = false,
    val supportsSpeed: Boolean = false
)

data class LedDevice(
    val address: String,
    val name: String,
    val type: ControllerType = ControllerType.UNKNOWN,
    val capabilities: DeviceCapabilities = DeviceCapabilities(),
    val isConnected: Boolean = false,
    val isOn: Boolean = false,
    val red: Int = 255,
    val green: Int = 0,
    val blue: Int = 0,
    val brightness: Int = 100,
    val lastEffect: Int = -1
) {
    val displayName: String
        get() = name.ifBlank { address }

    val typeLabel: String
        get() = when (type) {
            ControllerType.BLEDOB -> "BLEDOB"
            ControllerType.BLEDDM -> "BLEDDM"
            ControllerType.BLEDOM -> "BLEDOM"
            ControllerType.CCT -> "CCT"
            ControllerType.RGB -> "RGB"
            ControllerType.RGBCCT -> "RGB+CCT"
            ControllerType.UNKNOWN -> "Unknown"
        }
}

fun detectType(name: String): ControllerType {
    val n = name.uppercase()
    return when {
        n.contains("BLEDOB") -> ControllerType.BLEDOB
        n.contains("BLEDDM") -> ControllerType.BLEDDM
        n.contains("BLEDOM") || n.startsWith("ELK") || n.startsWith("MELK") -> ControllerType.BLEDOM
        n.contains("CCT") || n.contains("WW") || n.contains("CW") || n.contains("TEMP") -> ControllerType.CCT
        n.contains("RGB") -> ControllerType.RGB
        else -> ControllerType.UNKNOWN
    }
}

fun detectCapabilities(name: String, type: ControllerType): DeviceCapabilities {
    val n = name.uppercase()

    return when (type) {
        ControllerType.CCT -> DeviceCapabilities(
            supportsRGB = false,
            supportsCCT = true,
            supportsEffects = false,
            supportsSpeed = false
        )
        ControllerType.RGB -> DeviceCapabilities(
            supportsRGB = true,
            supportsCCT = false,
            supportsEffects = true,
            supportsSpeed = true
        )
        ControllerType.RGBCCT -> DeviceCapabilities(
            supportsRGB = true,
            supportsCCT = true,
            supportsEffects = true,
            supportsSpeed = true
        )
        ControllerType.BLEDOM, ControllerType.BLEDOB, ControllerType.BLEDDM -> DeviceCapabilities(
            supportsRGB = true,
            supportsCCT = n.contains("CCT") || n.contains("WW"),
            supportsEffects = true,
            supportsSpeed = true
        )
        else -> {
            val hasRGB = n.contains("RGB") || n.contains("COLOR") || n.contains("COLOUR")
            val hasCCT = n.contains("CCT") || n.contains("WW") || n.contains("CW") || n.contains("TEMP") || n.contains("WHITE")
            DeviceCapabilities(
                supportsRGB = hasRGB || (!hasCCT && !n.contains("LAMP") && !n.contains("LIGHT")),
                supportsCCT = hasCCT,
                supportsEffects = hasRGB,
                supportsSpeed = hasRGB
            )
        }
    }
}