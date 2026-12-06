package com.activa.fanremote.ir

import kotlin.math.roundToInt

/**
 * Utilities for encoding NEC IR codes and parsing Pronto Hex or raw microsecond pulse arrays.
 */
object IrProtocol {
    const val DEFAULT_FREQUENCY_HZ = 38_000

    private const val NEC_HEADER_MARK_US = 9000
    private const val NEC_HEADER_SPACE_US = 4500
    private const val NEC_BIT_MARK_US = 560
    private const val NEC_ONE_SPACE_US = 1690
    private const val NEC_ZERO_SPACE_US = 560
    private const val PRONTO_TIMEBASE_US = 0.241246

    /**
     * Converts a 24-bit or 32-bit NEC hex code (e.g., 0xCF8976) into a 38kHz microsecond pulse array.
     */
    fun necHexToSignal(
        hexCode: String,
        frequencyHz: Int = DEFAULT_FREQUENCY_HZ,
        lsbFirstPerByte: Boolean = false,
    ): IrSignal {
        val cleaned = hexCode.trim().removePrefix("0x").removePrefix("0X")
        require(cleaned.isNotEmpty() && cleaned.length <= 8) {
            "NEC hex code must be 1 to 8 hex digits"
        }
        val rawValue = cleaned.toLong(16)
        val bitCount = if (cleaned.length <= 6) 24 else 32
        val value = if (lsbFirstPerByte) reverseBitsPerByte(rawValue, bitCount / 8) else rawValue
        return IrSignal(
            frequencyHz = frequencyHz,
            patternMicros = necValueToMicros(value, bitCount),
        )
    }

    private fun reverseBitsPerByte(value: Long, byteCount: Int): Long {
        var result = 0L
        for (byteIndex in 0 until byteCount) {
            val shift = byteIndex * 8
            val b = ((value ushr shift) and 0xFFL).toInt()
            var rev = 0
            for (bit in 0 until 8) {
                if (((b ushr bit) and 1) == 1) {
                    rev = rev or (1 shl (7 - bit))
                }
            }
            result = result or (rev.toLong() shl shift)
        }
        return result
    }

    /**
     * Encodes an integer NEC payload MSB-first into alternating mark/space microsecond durations.
     */
    fun necValueToMicros(value: Long, bitCount: Int = 24): IntArray {
        val pulses = IntArray(2 + bitCount * 2 + 1)
        var idx = 0
        pulses[idx++] = NEC_HEADER_MARK_US
        pulses[idx++] = NEC_HEADER_SPACE_US

        for (bit in (bitCount - 1) downTo 0) {
            val isOne = ((value ushr bit) and 1L) == 1L
            pulses[idx++] = NEC_BIT_MARK_US
            pulses[idx++] = if (isOne) NEC_ONE_SPACE_US else NEC_ZERO_SPACE_US
        }

        // Trailing stop pulse
        pulses[idx] = NEC_BIT_MARK_US
        return pulses
    }

    /**
     * Parses a Pronto Hex string (starting with 0000) into an [IrSignal].
     */
    fun parseProntoHex(prontoHex: String): IrSignal {
        val tokens = prontoHex.trim()
            .split(Regex("\\s+"))
            .filter { it.isNotEmpty() }

        require(tokens.size >= 6) {
            "Pronto Hex is too short"
        }

        val words = tokens.map { token ->
            token.toIntOrNull(16)
                ?: throw IllegalArgumentException("Invalid Pronto Hex token: $token")
        }

        require(words[0] == 0x0000) {
            "Only raw Pronto Hex format (starting with 0000) is supported"
        }
        val divider = words[1]
        require(divider > 0) {
            "Pronto frequency divider must be > 0"
        }

        val unitMicros = divider * PRONTO_TIMEBASE_US
        val frequencyHz = (1_000_000.0 / unitMicros).roundToInt()

        val oncePairs = words[2]
        val repeatPairs = words[3]
        val expectedDataWords = (oncePairs + repeatPairs) * 2
        val dataWords = words.drop(4)

        val usableWords = if (expectedDataWords > 0 && dataWords.size >= expectedDataWords) {
            dataWords.take(expectedDataWords)
        } else {
            dataWords
        }

        require(usableWords.isNotEmpty() && usableWords.size % 2 == 0) {
            "Pronto Hex must contain an even number of pulse/space values"
        }

        val pattern = usableWords.map { count ->
            (count * unitMicros).roundToInt().coerceAtLeast(1)
        }.toIntArray()

        return IrSignal(
            frequencyHz = frequencyHz,
            patternMicros = pattern,
        )
    }

    /**
     * Parses a comma, space, or bracket-separated list of microsecond integers into an [IrSignal].
     */
    fun parseMicrosArray(
        raw: String,
        frequencyHz: Int = DEFAULT_FREQUENCY_HZ,
    ): IrSignal {
        require(frequencyHz in 15_000..100_000) {
            "Carrier frequency must be between 15000 and 100000 Hz"
        }

        val cleaned = raw.trim().removePrefix("[").removeSuffix("]")
        val tokens = cleaned.split(Regex("[,;\\s]+")).filter { it.isNotEmpty() }
        require(tokens.size >= 2) {
            "Enter at least 2 microsecond pulse values"
        }

        val pattern = tokens.map { token ->
            val value = token.toIntOrNull()
                ?: throw IllegalArgumentException("Invalid integer value: $token")
            require(value > 0) {
                "All pulse durations must be positive integers (found $value)"
            }
            value
        }.toIntArray()

        return IrSignal(
            frequencyHz = frequencyHz,
            patternMicros = pattern,
        )
    }

    /**
     * Auto-detects Pronto Hex, NEC hex (0x...), or a raw microsecond integer array.
     */
    fun parseUserInput(
        rawInput: String,
        frequencyHz: Int = DEFAULT_FREQUENCY_HZ,
    ): Result<IrSignal> = runCatching {
        val trimmed = rawInput.trim()
        require(trimmed.isNotEmpty()) { "IR code cannot be empty" }

        when {
            trimmed.startsWith("0000") && trimmed.contains(Regex("\\s+")) -> {
                parseProntoHex(trimmed)
            }
            trimmed.startsWith("0x", ignoreCase = true) && !trimmed.contains(Regex("[,;\\s]")) -> {
                necHexToSignal(trimmed, frequencyHz)
            }
            else -> {
                parseMicrosArray(trimmed, frequencyHz)
            }
        }
    }
}
