package com.activa.fanremote.ir

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class IrProtocolTest {

    @Test
    fun `necHexToSignal encodes 24-bit NEC code with header and stop bit`() {
        val signal = IrProtocol.necHexToSignal("0xCF8976")
        assertEquals(38_000, signal.frequencyHz)
        // 2 header + (24 * 2) data + 1 stop = 51 pulses
        assertEquals(51, signal.patternMicros.size)
        assertEquals(9000, signal.patternMicros[0])
        assertEquals(4500, signal.patternMicros[1])
        assertEquals(560, signal.patternMicros.last())
    }

    @Test
    fun `parseProntoHex parses 38kHz Pronto Hex accurately`() {
        // 006D = 109 -> ~38028 Hz
        val pronto = "0000 006D 0002 0000 0155 00AA 0016 0015"
        val signal = IrProtocol.parseProntoHex(pronto)
        assertTrue(signal.frequencyHz in 37_900..38_100)
        assertEquals(4, signal.patternMicros.size)
        assertTrue(signal.patternMicros[0] in 8900..9100)
        assertTrue(signal.patternMicros[1] in 4400..4600)
    }

    @Test
    fun `parseUserInput handles microsecond array with brackets`() {
        val result = IrProtocol.parseUserInput("[9000, 4500, 560, 1690, 560]", 38_000)
        assertTrue(result.isSuccess)
        val signal = result.getOrThrow()
        assertEquals(38_000, signal.frequencyHz)
        assertEquals(listOf(9000, 4500, 560, 1690, 560), signal.patternMicros.toList())
    }

    @Test
    fun `parseUserInput rejects invalid non-numeric input`() {
        val result = IrProtocol.parseUserInput("not a valid ir code", 38_000)
        assertTrue(result.isFailure)
    }
}
