package com.activa.fanremote.ir

import android.content.Context
import android.hardware.ConsumerIrManager

sealed interface TransmitResult {
    data object Success : TransmitResult
    data object NoIrHardware : TransmitResult
    data class Error(val message: String) : TransmitResult
}

/**
 * Thin wrapper around Android's [ConsumerIrManager] for 38kHz IR transmission.
 */
class IrTransmitter(context: Context) {

    private val irManager: ConsumerIrManager? =
        context.getSystemService(Context.CONSUMER_IR_SERVICE) as? ConsumerIrManager

    fun hasIrEmitter(): Boolean {
        return try {
            irManager?.hasIrEmitter() == true
        } catch (_: Throwable) {
            false
        }
    }

    fun transmit(signal: IrSignal): TransmitResult {
        val manager = irManager
        if (manager == null || !hasIrEmitter()) {
            return TransmitResult.NoIrHardware
        }

        return try {
            manager.transmit(signal.frequencyHz, signal.patternMicros)
            TransmitResult.Success
        } catch (t: Throwable) {
            TransmitResult.Error(t.message ?: "Failed to transmit IR signal")
        }
    }
}
