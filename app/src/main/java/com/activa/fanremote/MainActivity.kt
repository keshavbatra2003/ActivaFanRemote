package com.activa.fanremote

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import com.activa.fanremote.ir.IrCodeRepository
import com.activa.fanremote.ir.IrTransmitter
import com.activa.fanremote.ir.RemoteButton
import com.activa.fanremote.ir.TransmitResult
import com.activa.fanremote.ui.IrCodeManagerScreen
import com.activa.fanremote.ui.RemoteScreen
import com.activa.fanremote.ui.RemoteUiState
import com.activa.fanremote.ui.theme.ActivaFanRemoteTheme

class MainActivity : ComponentActivity() {

    private lateinit var repository: IrCodeRepository
    private lateinit var transmitter: IrTransmitter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        repository = IrCodeRepository(applicationContext)
        transmitter = IrTransmitter(applicationContext)

        setContent {
            ActivaFanRemoteTheme {
                val haptics = LocalHapticFeedback.current
                val hasIr = remember { transmitter.hasIrEmitter() }

                var showSettings by remember { mutableStateOf(false) }
                var signals by remember { mutableStateOf(repository.getAllSignals()) }
                var customized by remember {
                    mutableStateOf(
                        RemoteButton.entries.filter { repository.isCustomized(it) }.toSet()
                    )
                }
                var uiState by remember {
                    mutableStateOf(RemoteUiState(hasIrEmitter = hasIr))
                }

                fun refreshStoredCodes() {
                    signals = repository.getAllSignals()
                    customized = RemoteButton.entries.filter { repository.isCustomized(it) }.toSet()
                }

                fun applyButtonState(current: RemoteUiState, button: RemoteButton): RemoteUiState {
                    return when (button) {
                        RemoteButton.POWER -> {
                            val nextPower = !current.isPowerOn
                            current.copy(
                                isPowerOn = nextPower,
                                isBoostActive = if (!nextPower) false else current.isBoostActive,
                                activeSpeed = if (!nextPower) null else current.activeSpeed,
                            )
                        }
                        RemoteButton.BOOST -> current.copy(
                            isPowerOn = true,
                            isBoostActive = !current.isBoostActive,
                        )
                        RemoteButton.SPEED_1 -> current.copy(isPowerOn = true, isBoostActive = false, activeSpeed = 1)
                        RemoteButton.SPEED_2 -> current.copy(isPowerOn = true, isBoostActive = false, activeSpeed = 2)
                        RemoteButton.SPEED_3 -> current.copy(isPowerOn = true, isBoostActive = false, activeSpeed = 3)
                        RemoteButton.SPEED_4 -> current.copy(isPowerOn = true, isBoostActive = false, activeSpeed = 4)
                        RemoteButton.SPEED_5 -> current.copy(isPowerOn = true, isBoostActive = false, activeSpeed = 5)
                        RemoteButton.SPEED_6 -> current.copy(isPowerOn = true, isBoostActive = false, activeSpeed = 6)
                        RemoteButton.TIMER_2H -> current.copy(
                            activeTimerHours = if (current.activeTimerHours == 2) null else 2
                        )
                        RemoteButton.TIMER_4H -> current.copy(
                            activeTimerHours = if (current.activeTimerHours == 4) null else 4
                        )
                        RemoteButton.TIMER_8H -> current.copy(
                            activeTimerHours = if (current.activeTimerHours == 8) null else 8
                        )
                        RemoteButton.TIMER_OFF -> current.copy(activeTimerHours = null)
                        RemoteButton.LED_LIGHT -> current.copy(isLedOn = !current.isLedOn)
                        RemoteButton.BREEZE -> current.copy(isBreezeOn = !current.isBreezeOn)
                        RemoteButton.SMART -> current.copy(isSmartOn = !current.isSmartOn)
                        RemoteButton.REVERSE -> current.copy(isReverseOn = !current.isReverseOn)
                    }
                }

                if (showSettings) {
                    BackHandler { showSettings = false }
                    IrCodeManagerScreen(
                        signals = signals,
                        customizedButtons = customized,
                        onSaveSignal = { button, signal ->
                            repository.saveSignal(button, signal)
                            refreshStoredCodes()
                        },
                        onResetButton = { button ->
                            repository.resetButton(button)
                            refreshStoredCodes()
                        },
                        onResetAll = {
                            repository.resetAllToDefaults()
                            refreshStoredCodes()
                        },
                        onTestSignal = { button, signal ->
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            when (val result = transmitter.transmit(signal)) {
                                is TransmitResult.Success ->
                                    "Sent ${button.label} (${signal.frequencyHz} Hz)"
                                is TransmitResult.NoIrHardware ->
                                    "Valid signal (${signal.patternMicros.size} pulses), but no IR blaster on device"
                                is TransmitResult.Error ->
                                    "Error: ${result.message}"
                            }
                        },
                        onBack = { showSettings = false },
                    )
                } else {
                    RemoteScreen(
                        state = uiState,
                        onButtonPress = { button ->
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            val signal = signals[button] ?: repository.getSignal(button)
                            val feedback = when (val result = transmitter.transmit(signal)) {
                                is TransmitResult.Success ->
                                    "Sent ${button.label} • ${signal.frequencyHz} Hz"
                                is TransmitResult.NoIrHardware ->
                                    "Pressed ${button.label} (no IR blaster)"
                                is TransmitResult.Error ->
                                    "IR Error: ${result.message}"
                            }
                            uiState = applyButtonState(uiState, button).copy(lastFeedback = feedback)
                        },
                        onOpenSettings = { showSettings = true },
                    )
                }
            }
        }
    }
}
