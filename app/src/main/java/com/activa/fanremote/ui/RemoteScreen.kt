package com.activa.fanremote.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.TimerOff
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.activa.fanremote.ir.RemoteButton
import com.activa.fanremote.ui.theme.ActivaFanRemoteTheme
import com.activa.fanremote.ui.theme.RemoteColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

data class RemoteUiState(
    val hasIrEmitter: Boolean = true,
    val isPowerOn: Boolean = false,
    val isBoostActive: Boolean = false,
    val activeSpeed: Int? = null,
    val activeTimerHours: Int? = null,
    val isLedOn: Boolean = false,
    val isBreezeOn: Boolean = false,
    val isSmartOn: Boolean = false,
    val isReverseOn: Boolean = false,
    val lastFeedback: String? = null,
)

@Composable
fun RemoteScreen(
    state: RemoteUiState,
    onButtonPress: (RemoteButton) -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(RemoteColors.Background)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        TopBar(
            hasIrEmitter = state.hasIrEmitter,
            onOpenSettings = onOpenSettings,
        )

        if (!state.hasIrEmitter) {
            NoIrWarningBanner()
        }

        // Top Control Row: Power, Nature, Smart
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            LargeCircleActionButton(
                label = if (state.isPowerOn) "POWER ON" else "POWER OFF",
                icon = Icons.Rounded.PowerSettingsNew,
                accentColor = if (state.isPowerOn) RemoteColors.PowerOn else RemoteColors.PowerOff,
                isActive = state.isPowerOn,
                onClick = { onButtonPress(RemoteButton.POWER) },
            )
            CompactCircleModeButton(
                label = "NATURE",
                icon = Icons.Rounded.Air,
                isActive = state.isBreezeOn,
                onClick = { onButtonPress(RemoteButton.BREEZE) },
            )
            CompactCircleModeButton(
                label = "SMART",
                icon = Icons.Rounded.AutoAwesome,
                isActive = state.isSmartOn,
                onClick = { onButtonPress(RemoteButton.SMART) },
            )
        }

        // Circular Speed Dial (1-6) with Boost in the Center
        SectionCard(title = "SPEED & BOOST DIAL") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(248.dp),
                contentAlignment = Alignment.Center,
            ) {
                val dialSpeeds = listOf(
                    6 to RemoteButton.SPEED_6,
                    1 to RemoteButton.SPEED_1,
                    2 to RemoteButton.SPEED_2,
                    3 to RemoteButton.SPEED_3,
                    4 to RemoteButton.SPEED_4,
                    5 to RemoteButton.SPEED_5,
                )

                dialSpeeds.forEachIndexed { index, (speed, button) ->
                    val angleRad = (-90.0 + index * 60.0) * (PI / 180.0)
                    val radiusDp = 88.dp
                    val xDp = (radiusDp.value * cos(angleRad)).dp
                    val yDp = (radiusDp.value * sin(angleRad)).dp

                    DialSpeedButton(
                        speed = speed,
                        isSelected = state.activeSpeed == speed && !state.isBoostActive,
                        onClick = { onButtonPress(button) },
                        modifier = Modifier.offset(x = xDp, y = yDp),
                    )
                }

                // Center Boost Button
                val boostBg by animateColorAsState(
                    targetValue = if (state.isBoostActive) {
                        RemoteColors.BoostOrange.copy(alpha = 0.25f)
                    } else {
                        RemoteColors.SurfaceElevated
                    },
                    label = "boostBg",
                )
                Surface(
                    modifier = Modifier
                        .size(92.dp)
                        .clip(CircleShape)
                        .clickable { onButtonPress(RemoteButton.BOOST) },
                    shape = CircleShape,
                    color = boostBg,
                    border = BorderStroke(
                        2.dp,
                        if (state.isBoostActive) RemoteColors.BoostOrange else RemoteColors.BoostOrange.copy(alpha = 0.6f),
                    ),
                    shadowElevation = 6.dp,
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Bolt,
                            contentDescription = "Boost",
                            tint = RemoteColors.BoostOrange,
                            modifier = Modifier.size(28.dp),
                        )
                        Text(
                            text = "BOOST",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = RemoteColors.BoostOrange,
                        )
                    }
                }
            }
        }

        // Light On-Off / Timer-Off / Reverse Bar
        SectionCard(title = "LIGHT & CONTROLS") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                ModeToggleButton(
                    label = "On-Off",
                    icon = Icons.Rounded.Lightbulb,
                    isActive = state.isLedOn,
                    onClick = { onButtonPress(RemoteButton.LED_LIGHT) },
                    modifier = Modifier.weight(1f),
                )
                ModeToggleButton(
                    label = "Timer-Off",
                    icon = Icons.Rounded.TimerOff,
                    isActive = false,
                    onClick = { onButtonPress(RemoteButton.TIMER_OFF) },
                    modifier = Modifier.weight(1f),
                )
                ModeToggleButton(
                    label = "Reverse",
                    icon = Icons.Rounded.Sync,
                    isActive = state.isReverseOn,
                    onClick = { onButtonPress(RemoteButton.REVERSE) },
                    modifier = Modifier.weight(1f),
                )
            }
        }

        // Sleep Timer Pills (2H, 4H, 8H)
        SectionCard(title = "SLEEP TIMER", icon = Icons.Rounded.Timer) {
            val timerButtons = listOf(
                2 to RemoteButton.TIMER_2H,
                4 to RemoteButton.TIMER_4H,
                8 to RemoteButton.TIMER_8H,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                timerButtons.forEach { (hours, button) ->
                    TimerPillButton(
                        label = "$hours Hours",
                        isSelected = state.activeTimerHours == hours,
                        onClick = { onButtonPress(button) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        state.lastFeedback?.let { feedback ->
            Text(
                text = feedback,
                style = MaterialTheme.typography.bodySmall,
                color = RemoteColors.TextSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 2.dp),
            )
        }
    }
}

@Composable
private fun TopBar(
    hasIrEmitter: Boolean,
    onOpenSettings: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Activa BLDC Remote",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = RemoteColors.TextPrimary,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(
                            if (hasIrEmitter) RemoteColors.PowerOn else RemoteColors.WarningAmber
                        ),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (hasIrEmitter) "IR Ready • 38 kHz" else "No IR Blaster",
                    style = MaterialTheme.typography.labelMedium,
                    color = RemoteColors.TextSecondary,
                )
            }
        }

        Surface(
            shape = CircleShape,
            color = RemoteColors.SurfaceElevated,
            border = BorderStroke(1.dp, RemoteColors.Border),
        ) {
            IconButton(onClick = onOpenSettings) {
                Icon(
                    imageVector = Icons.Rounded.Settings,
                    contentDescription = "IR Code Settings",
                    tint = RemoteColors.TextPrimary,
                )
            }
        }
    }
}

@Composable
private fun NoIrWarningBanner() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = RemoteColors.WarningContainer,
        border = BorderStroke(1.dp, RemoteColors.WarningAmber.copy(alpha = 0.5f)),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Rounded.WarningAmber,
                contentDescription = null,
                tint = RemoteColors.WarningAmber,
                modifier = Modifier.size(24.dp),
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = "No built-in IR blaster detected on this device. You can still configure and test IR codes, but hardware transmission is unavailable.",
                style = MaterialTheme.typography.bodySmall,
                color = RemoteColors.TextPrimary,
            )
        }
    }
}

@Composable
private fun LargeCircleActionButton(
    label: String,
    icon: ImageVector,
    accentColor: Color,
    isActive: Boolean,
    onClick: () -> Unit,
) {
    val containerColor by animateColorAsState(
        targetValue = if (isActive) accentColor.copy(alpha = 0.22f) else RemoteColors.SurfaceElevated,
        label = "circleContainer",
    )
    val borderColor by animateColorAsState(
        targetValue = if (isActive) accentColor else accentColor.copy(alpha = 0.55f),
        label = "circleBorder",
    )

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Surface(
            modifier = Modifier
                .size(84.dp)
                .clip(CircleShape)
                .clickable(onClick = onClick),
            shape = CircleShape,
            color = containerColor,
            border = BorderStroke(2.dp, borderColor),
            shadowElevation = 6.dp,
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = accentColor,
                    modifier = Modifier.size(38.dp),
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = RemoteColors.TextPrimary,
            letterSpacing = 0.6.sp,
        )
    }
}

@Composable
private fun CompactCircleModeButton(
    label: String,
    icon: ImageVector,
    isActive: Boolean,
    onClick: () -> Unit,
) {
    val bgColor by animateColorAsState(
        targetValue = if (isActive) RemoteColors.AccentCyan.copy(alpha = 0.2f) else RemoteColors.SurfaceElevated,
        label = "compactModeBg",
    )
    val borderColor by animateColorAsState(
        targetValue = if (isActive) RemoteColors.AccentCyan else RemoteColors.Border,
        label = "compactModeBorder",
    )
    val tint = if (isActive) RemoteColors.AccentCyan else RemoteColors.TextPrimary

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Surface(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .clickable(onClick = onClick),
            shape = CircleShape,
            color = bgColor,
            border = BorderStroke(1.5.dp, borderColor),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = tint,
                    modifier = Modifier.size(26.dp),
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = tint,
            letterSpacing = 0.6.sp,
        )
    }
}

@Composable
private fun DialSpeedButton(
    speed: Int,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bgColor by animateColorAsState(
        targetValue = if (isSelected) RemoteColors.AccentCyan.copy(alpha = 0.24f) else RemoteColors.SurfaceElevated,
        label = "dialSpeedBg",
    )
    val borderColor by animateColorAsState(
        targetValue = if (isSelected) RemoteColors.AccentCyan else RemoteColors.Border,
        label = "dialSpeedBorder",
    )

    Surface(
        modifier = modifier
            .size(56.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick),
        shape = CircleShape,
        color = bgColor,
        border = BorderStroke(1.5.dp, borderColor),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = speed.toString(),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = if (isSelected) RemoteColors.AccentCyan else RemoteColors.TextPrimary,
            )
        }
    }
}

@Composable
private fun SectionCard(
    title: String,
    icon: ImageVector? = null,
    content: @Composable () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = RemoteColors.Surface,
        border = BorderStroke(1.dp, RemoteColors.Border),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(bottom = 12.dp),
            ) {
                if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = RemoteColors.TextSecondary,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = RemoteColors.TextSecondary,
                    letterSpacing = 1.2.sp,
                )
            }
            content()
        }
    }
}

@Composable
private fun TimerPillButton(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bgColor by animateColorAsState(
        targetValue = if (isSelected) RemoteColors.AccentCyan.copy(alpha = 0.2f) else RemoteColors.SurfaceElevated,
        label = "timerBg",
    )
    val borderColor by animateColorAsState(
        targetValue = if (isSelected) RemoteColors.AccentCyan else RemoteColors.Border,
        label = "timerBorder",
    )

    Surface(
        modifier = modifier
            .height(44.dp)
            .clip(RoundedCornerShape(50))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(50),
        color = bgColor,
        border = BorderStroke(1.5.dp, borderColor),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = if (isSelected) RemoteColors.AccentCyan else RemoteColors.TextPrimary,
            )
        }
    }
}

@Composable
private fun ModeToggleButton(
    label: String,
    icon: ImageVector,
    isActive: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bgColor by animateColorAsState(
        targetValue = if (isActive) RemoteColors.AccentCyan.copy(alpha = 0.2f) else RemoteColors.SurfaceElevated,
        label = "modeBg",
    )
    val borderColor by animateColorAsState(
        targetValue = if (isActive) RemoteColors.AccentCyan else RemoteColors.Border,
        label = "modeBorder",
    )
    val tint = if (isActive) RemoteColors.AccentCyan else RemoteColors.TextPrimary

    Surface(
        modifier = modifier
            .height(74.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = bgColor,
        border = BorderStroke(1.5.dp, borderColor),
    ) {
        Column(
            modifier = Modifier.padding(PaddingValues(horizontal = 8.dp, vertical = 10.dp)),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = tint,
                modifier = Modifier.size(22.dp),
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = tint,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0B0E14)
@Composable
private fun RemoteScreenPreview() {
    ActivaFanRemoteTheme {
        RemoteScreen(
            state = RemoteUiState(
                hasIrEmitter = true,
                isPowerOn = true,
                activeSpeed = 3,
                activeTimerHours = 2,
                isLedOn = true,
            ),
            onButtonPress = {},
            onOpenSettings = {},
        )
    }
}
