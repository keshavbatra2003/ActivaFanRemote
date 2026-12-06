package com.activa.fanremote.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Radar
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.activa.fanremote.ir.IrProtocol
import com.activa.fanremote.ir.IrSignal
import com.activa.fanremote.ir.PowerCodeScanner
import com.activa.fanremote.ir.RemoteButton
import com.activa.fanremote.ui.theme.RemoteColors

@Composable
fun IrCodeManagerScreen(
    signals: Map<RemoteButton, IrSignal>,
    customizedButtons: Set<RemoteButton>,
    onSaveSignal: (RemoteButton, IrSignal) -> Unit,
    onResetButton: (RemoteButton) -> Unit,
    onResetAll: () -> Unit,
    onTestSignal: (RemoteButton, IrSignal) -> String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var editingButton by remember { mutableStateOf<RemoteButton?>(null) }
    var showPowerScanner by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(RemoteColors.Background)
            .statusBarsPadding(),
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                    tint = RemoteColors.TextPrimary,
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "IR Code Manager",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = RemoteColors.TextPrimary,
                )
                Text(
                    text = "Tap any button to edit Pronto Hex, NEC, or µs array",
                    style = MaterialTheme.typography.bodySmall,
                    color = RemoteColors.TextSecondary,
                )
            }
            TextButton(onClick = onResetAll) {
                Icon(
                    imageVector = Icons.Rounded.RestartAlt,
                    contentDescription = "Reset All",
                    tint = RemoteColors.BoostOrange,
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text("Reset All", color = RemoteColors.BoostOrange)
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { showPowerScanner = true },
                    shape = RoundedCornerShape(16.dp),
                    color = RemoteColors.AccentCyan.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, RemoteColors.AccentCyan.copy(alpha = 0.6f)),
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Radar,
                            contentDescription = null,
                            tint = RemoteColors.AccentCyan,
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Scan Power Codes (${PowerCodeScanner.candidates.size} presets)",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = RemoteColors.TextPrimary,
                            )
                            Text(
                                text = "Step through common BLDC fan codes until your fan responds",
                                style = MaterialTheme.typography.bodySmall,
                                color = RemoteColors.TextSecondary,
                            )
                        }
                    }
                }
            }

            items(RemoteButton.entries) { button ->
                val signal = signals[button] ?: IrProtocol.necHexToSignal(button.defaultNecHex)
                val isCustom = customizedButtons.contains(button)

                IrCodeListItem(
                    button = button,
                    signal = signal,
                    isCustom = isCustom,
                    onClick = { editingButton = button },
                )
            }
        }
    }

    if (showPowerScanner) {
        PowerScannerDialog(
            onDismiss = { showPowerScanner = false },
            onTestSignal = { signal -> onTestSignal(RemoteButton.POWER, signal) },
            onSavePower = { signal ->
                onSaveSignal(RemoteButton.POWER, signal)
                showPowerScanner = false
            },
        )
    }

    editingButton?.let { button ->
        val currentSignal = signals[button] ?: IrProtocol.necHexToSignal(button.defaultNecHex)
        EditIrCodeDialog(
            button = button,
            currentSignal = currentSignal,
            onDismiss = { editingButton = null },
            onSave = { updated ->
                onSaveSignal(button, updated)
                editingButton = null
            },
            onReset = {
                onResetButton(button)
                editingButton = null
            },
            onTest = { testSignal ->
                onTestSignal(button, testSignal)
            },
        )
    }
}

@Composable
private fun IrCodeListItem(
    button: RemoteButton,
    signal: IrSignal,
    isCustom: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = RemoteColors.Surface,
        border = BorderStroke(
            1.dp,
            if (isCustom) RemoteColors.AccentCyan.copy(alpha = 0.6f) else RemoteColors.Border,
        ),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = button.label,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = RemoteColors.TextPrimary,
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (isCustom) {
                        RemoteColors.AccentCyan.copy(alpha = 0.18f)
                    } else {
                        RemoteColors.SurfaceElevated
                    },
                ) {
                    Text(
                        text = if (isCustom) "Custom" else "Default (${button.defaultNecHex})",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isCustom) RemoteColors.AccentCyan else RemoteColors.TextSecondary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "${signal.frequencyHz} Hz • ${signal.patternMicros.size} pulses • ${signal.toMicrosString()}",
                style = MaterialTheme.typography.bodySmall,
                fontFamily = FontFamily.Monospace,
                color = RemoteColors.TextSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun EditIrCodeDialog(
    button: RemoteButton,
    currentSignal: IrSignal,
    onDismiss: () -> Unit,
    onSave: (IrSignal) -> Unit,
    onReset: () -> Unit,
    onTest: (IrSignal) -> String,
) {
    var freqText by remember(button) { mutableStateOf(currentSignal.frequencyHz.toString()) }
    var codeText by remember(button) { mutableStateOf(currentSignal.toMicrosString()) }
    var statusMessage by remember(button) { mutableStateOf<String?>(null) }
    var isError by remember(button) { mutableStateOf(false) }
    val keyPool = PowerCodeScanner.standard00FFKeys
    var keyIndex by remember(button) {
        mutableIntStateOf(keyPool.indexOf(button.defaultNecHex).coerceAtLeast(0))
    }

    fun parseCurrent(): IrSignal? {
        val freq = freqText.trim().toIntOrNull()
        if (freq == null || freq !in 15_000..100_000) {
            isError = true
            statusMessage = "Carrier frequency must be between 15000 and 100000 Hz"
            return null
        }
        val parsed = IrProtocol.parseUserInput(codeText, freq)
        return parsed.fold(
            onSuccess = {
                isError = false
                it
            },
            onFailure = { err ->
                isError = true
                statusMessage = err.message ?: "Invalid IR code format"
                null
            },
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = RemoteColors.Surface,
        title = {
            Text(
                text = "Edit ${button.label}",
                color = RemoteColors.TextPrimary,
                fontWeight = FontWeight.Bold,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Paste Pronto Hex (0000 ...), NEC Hex (e.g. ${button.defaultNecHex}), or comma-separated microsecond pulses.",
                    style = MaterialTheme.typography.bodySmall,
                    color = RemoteColors.TextSecondary,
                )

                OutlinedTextField(
                    value = freqText,
                    onValueChange = { freqText = it },
                    label = { Text("Carrier Frequency (Hz)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                )

                OutlinedTextField(
                    value = codeText,
                    onValueChange = { codeText = it },
                    label = { Text("Pronto Hex / NEC / Microseconds") },
                    minLines = 4,
                    maxLines = 7,
                    modifier = Modifier.fillMaxWidth(),
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedButton(
                        onClick = {
                            val signal = parseCurrent() ?: return@OutlinedButton
                            statusMessage = onTest(signal)
                        },
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = null,
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Test Signal")
                    }

                    TextButton(onClick = onReset) {
                        Text("Reset", color = RemoteColors.BoostOrange)
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    OutlinedButton(
                        onClick = {
                            keyIndex = (keyIndex - 1 + keyPool.size) % keyPool.size
                            val hex = keyPool[keyIndex]
                            codeText = hex
                            val freq = freqText.trim().toIntOrNull() ?: IrProtocol.DEFAULT_FREQUENCY_HZ
                            val sig = IrProtocol.necHexToSignal(hex, freq)
                            isError = false
                            statusMessage = "$hex: ${onTest(sig)}"
                        },
                        modifier = Modifier.weight(1f),
                    ) {
                        Text("Prev 0x00FF")
                    }
                    OutlinedButton(
                        onClick = {
                            keyIndex = (keyIndex + 1) % keyPool.size
                            val hex = keyPool[keyIndex]
                            codeText = hex
                            val freq = freqText.trim().toIntOrNull() ?: IrProtocol.DEFAULT_FREQUENCY_HZ
                            val sig = IrProtocol.necHexToSignal(hex, freq)
                            isError = false
                            statusMessage = "$hex: ${onTest(sig)}"
                        },
                        modifier = Modifier.weight(1f),
                    ) {
                        Text("Next 0x00FF")
                    }
                }

                statusMessage?.let { msg ->
                    Text(
                        text = msg,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isError) RemoteColors.PowerOff else RemoteColors.PowerOn,
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val signal = parseCurrent() ?: return@Button
                    onSave(signal)
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = RemoteColors.AccentCyan,
                    contentColor = RemoteColors.Background,
                ),
            ) {
                Text("Save", fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = RemoteColors.TextSecondary)
            }
        },
    )
}

@Composable
private fun PowerScannerDialog(
    onDismiss: () -> Unit,
    onTestSignal: (IrSignal) -> String,
    onSavePower: (IrSignal) -> Unit,
) {
    val candidates = PowerCodeScanner.candidates
    var index by remember { mutableIntStateOf(0) }
    var status by remember { mutableStateOf<String?>(null) }
    val current = candidates[index]

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = RemoteColors.Surface,
        title = {
            Text(
                text = "Power Code Scanner",
                color = RemoteColors.TextPrimary,
                fontWeight = FontWeight.Bold,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Point your phone at the fan and tap Test. If the fan doesn't respond, tap Next.",
                    style = MaterialTheme.typography.bodySmall,
                    color = RemoteColors.TextSecondary,
                )
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = RemoteColors.Background,
                    border = BorderStroke(1.dp, RemoteColors.Border),
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "Code ${index + 1} of ${candidates.size}",
                            style = MaterialTheme.typography.labelSmall,
                            color = RemoteColors.AccentCyan,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = current.label,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = RemoteColors.TextPrimary,
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedButton(
                        onClick = {
                            index = (index - 1 + candidates.size) % candidates.size
                            status = onTestSignal(candidates[index].toSignal())
                        },
                        modifier = Modifier.weight(1f),
                    ) {
                        Text("Prev & Test")
                    }
                    Button(
                        onClick = {
                            status = onTestSignal(current.toSignal())
                        },
                        modifier = Modifier.weight(1f),
                    ) {
                        Text("Test")
                    }
                    OutlinedButton(
                        onClick = {
                            index = (index + 1) % candidates.size
                            status = onTestSignal(candidates[index].toSignal())
                        },
                        modifier = Modifier.weight(1f),
                    ) {
                        Text("Next & Test")
                    }
                }
                status?.let { msg ->
                    Text(
                        text = msg,
                        style = MaterialTheme.typography.bodySmall,
                        color = RemoteColors.PowerOn,
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSavePower(current.toSignal()) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = RemoteColors.AccentCyan,
                    contentColor = RemoteColors.Background,
                ),
            ) {
                Text("Use This Code", fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = RemoteColors.TextSecondary)
            }
        },
    )
}
