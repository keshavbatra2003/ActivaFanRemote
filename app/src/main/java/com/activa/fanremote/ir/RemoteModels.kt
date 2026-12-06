package com.activa.fanremote.ir

/**
 * All remote buttons supported by the Activa BLDC ceiling fan controller.
 */
enum class RemoteButton(
    val key: String,
    val label: String,
    val shortLabel: String,
    val defaultNecHex: String,
) {
    POWER("power", "Power ON / OFF", "POWER", "0xCF8976"),
    BOOST("boost", "Boost Mode", "BOOST", "0xCFF10E"),
    SPEED_1("speed_1", "Speed 1", "1", "0xCFD12E"),
    SPEED_2("speed_2", "Speed 2", "2", "0xCF09F6"),
    SPEED_3("speed_3", "Speed 3", "3", "0xCF51AE"),
    SPEED_4("speed_4", "Speed 4", "4", "0xCFC936"),
    SPEED_5("speed_5", "Speed 5", "5", "0xCF11EE"),
    SPEED_6("speed_6", "Speed 6", "6", "0xCF31CE"),
    TIMER_2H("timer_2h", "Timer 2 Hours", "2H", "0xCF619E"),
    TIMER_4H("timer_4h", "Timer 4 Hours", "4H", "0xCFE11E"),
    TIMER_8H("timer_8h", "Timer 8 Hours", "8H", "0xCF916E"),
    TIMER_OFF("timer_off", "Timer Off", "TIMER OFF", "0xCFA15E"),
    LED_LIGHT("led_light", "LED Light On-Off", "LED", "0xCF49B6"),
    BREEZE("breeze", "Nature Mode", "NATURE", "0xCFB14E"),
    SMART("smart", "Smart Mode", "SMART", "0xCF718E"),
    REVERSE("reverse", "Reverse Rotation", "REVERSE", "0xCF29D6"),
}

/**
 * Represents a modulated infrared transmission pattern.
 */
data class IrSignal(
    val frequencyHz: Int = IrProtocol.DEFAULT_FREQUENCY_HZ,
    val patternMicros: IntArray,
) {
    fun toMicrosString(): String = patternMicros.joinToString(", ")

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is IrSignal) return false
        return frequencyHz == other.frequencyHz && patternMicros.contentEquals(other.patternMicros)
    }

    override fun hashCode(): Int {
        var result = frequencyHz
        result = 31 * result + patternMicros.contentHashCode()
        return result
    }
}
