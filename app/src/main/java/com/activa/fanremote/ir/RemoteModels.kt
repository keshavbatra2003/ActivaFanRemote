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
    POWER("power", "Power ON / OFF", "POWER", "0x00FFA25D"),
    BOOST("boost", "Boost Mode", "BOOST", "0x00FF02FD"),
    SPEED_1("speed_1", "Speed 1", "1", "0x00FF30CF"),
    SPEED_2("speed_2", "Speed 2", "2", "0x00FF18E7"),
    SPEED_3("speed_3", "Speed 3", "3", "0x00FF7A85"),
    SPEED_4("speed_4", "Speed 4", "4", "0x00FF10EF"),
    SPEED_5("speed_5", "Speed 5", "5", "0x00FF38C7"),
    SPEED_6("speed_6", "Speed 6", "6", "0x00FF5AA5"),
    TIMER_2H("timer_2h", "Timer 2 Hours", "2H", "0x00FFE01F"),
    TIMER_4H("timer_4h", "Timer 4 Hours", "4H", "0x00FF906F"),
    TIMER_8H("timer_8h", "Timer 8 Hours", "8H", "0x00FF9867"),
    TIMER_OFF("timer_off", "Timer Off", "TIMER OFF", "0x00FFC23D"),
    LED_LIGHT("led_light", "LED Light On-Off", "LED", "0x00FF22DD"),
    BREEZE("breeze", "Nature Mode", "NATURE", "0x00FF629D"),
    SMART("smart", "Smart Mode", "SMART", "0x00FFE21D"),
    REVERSE("reverse", "Reverse Rotation", "REVERSE", "0x00FFA857"),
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
