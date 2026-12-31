package com.example.babytracker.ui.log

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.babytracker.data.local.SleepSession
import com.example.babytracker.domain.TimeFormatting
import com.example.babytracker.ui.icons.NurseryIcons

/**
 * Compact one-tap sleep timer card that blooms into an active sleeping banner
 * while the baby naps — persisted in Room across app kills and reboots.
 */
@Composable
fun SleepTimerCard(
    activeSession: SleepSession?,
    todaySleepSeconds: Long,
    nowMillis: Long,
    onToggleSleep: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = LocalHapticFeedback.current
    val colorScheme = MaterialTheme.colorScheme
    val isSleeping = activeSession != null

    val containerColor by animateColorAsState(
        targetValue = if (isSleeping) colorScheme.tertiaryContainer else colorScheme.surface,
        animationSpec = tween(250),
        label = "sleepCardBg",
    )
    val borderColor = if (isSleeping) colorScheme.tertiary.copy(alpha = 0.55f) else colorScheme.outlineVariant

    val pulse = rememberInfiniteTransition(label = "sleepPulse")
    val pulseAlpha by pulse.animateFloat(
        initialValue = 0.55f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1100), RepeatMode.Reverse),
        label = "sleepAlpha",
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(containerColor)
            .border(1.dp, borderColor, RoundedCornerShape(22.dp))
            .clickable {
                runCatching { haptics.performHapticFeedback(HapticFeedbackType.LongPress) }
                onToggleSleep()
            }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f),
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(
                        if (isSleeping) colorScheme.tertiary.copy(alpha = 0.2f)
                        else colorScheme.tertiaryContainer,
                    )
                    .alpha(if (isSleeping) pulseAlpha else 1f),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = NurseryIcons.Moon,
                    contentDescription = null,
                    tint = colorScheme.tertiary,
                    modifier = Modifier.size(22.dp),
                )
            }
            Spacer(Modifier.width(12.dp))
            Column {
                Text(
                    text = if (isSleeping) "Sleeping now" else "Sleep timer",
                    style = MaterialTheme.typography.titleMedium,
                    color = if (isSleeping) colorScheme.onTertiaryContainer else colorScheme.onSurface,
                )
                val subtitle = if (isSleeping) {
                    val elapsedSec = activeSession!!.durationMillis(nowMillis) / 1000L
                    "${TimeFormatting.formatChronometer(elapsedSec)} · Tap to wake up"
                } else {
                    "Today: ${TimeFormatting.formatDurationSeconds(todaySleepSeconds)}"
                }
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"),
                    color = if (isSleeping) {
                        colorScheme.onTertiaryContainer.copy(alpha = 0.85f)
                    } else {
                        colorScheme.onSurfaceVariant
                    },
                )
            }
        }

        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(14.dp))
                .background(if (isSleeping) colorScheme.tertiary else colorScheme.tertiaryContainer)
                .padding(horizontal = 14.dp, vertical = 8.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (isSleeping) NurseryIcons.Stop else NurseryIcons.Play,
                    contentDescription = null,
                    tint = if (isSleeping) colorScheme.onTertiary else colorScheme.onTertiaryContainer,
                    modifier = Modifier.size(14.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = if (isSleeping) "Wake" else "Start",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = if (isSleeping) colorScheme.onTertiary else colorScheme.onTertiaryContainer,
                )
            }
        }
    }
}
