package com.activa.fanremote.ir

import android.content.Context
import android.content.SharedPreferences

/**
 * Persists custom IR carrier frequencies and microsecond pulse arrays locally via SharedPreferences.
 * Requires zero network permissions.
 */
class IrCodeRepository(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun getSignal(button: RemoteButton): IrSignal {
        val storedPattern = prefs.getString(patternKey(button), null)
        val storedFreq = prefs.getInt(freqKey(button), IrProtocol.DEFAULT_FREQUENCY_HZ)

        if (!storedPattern.isNullOrBlank()) {
            return runCatching {
                IrProtocol.parseMicrosArray(storedPattern, storedFreq)
            }.getOrElse {
                defaultSignal(button)
            }
        }
        return defaultSignal(button)
    }

    fun getAllSignals(): Map<RemoteButton, IrSignal> {
        return RemoteButton.entries.associateWith { getSignal(it) }
    }

    fun isCustomized(button: RemoteButton): Boolean {
        return prefs.contains(patternKey(button))
    }

    fun saveSignal(button: RemoteButton, signal: IrSignal) {
        prefs.edit()
            .putInt(freqKey(button), signal.frequencyHz)
            .putString(patternKey(button), signal.toMicrosString())
            .apply()
    }

    fun resetButton(button: RemoteButton) {
        prefs.edit()
            .remove(freqKey(button))
            .remove(patternKey(button))
            .apply()
    }

    fun resetAllToDefaults() {
        prefs.edit().clear().apply()
    }

    fun defaultSignal(button: RemoteButton): IrSignal {
        return IrProtocol.necHexToSignal(
            hexCode = button.defaultNecHex,
            frequencyHz = IrProtocol.DEFAULT_FREQUENCY_HZ,
        )
    }

    private fun patternKey(button: RemoteButton) = "ir_pattern_${button.key}"
    private fun freqKey(button: RemoteButton) = "ir_freq_${button.key}"

    private companion object {
        const val PREFS_NAME = "activa_ir_codes_prefs"
    }
}
