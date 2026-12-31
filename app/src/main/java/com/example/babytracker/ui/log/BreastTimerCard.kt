package com.example.babytracker.ui.log

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.babytracker.data.local.BreastSide
import com.example.babytracker.data.prefs.ActiveBreastTimer
import com.example.babytracker.domain.TimeFormatting
import com.example.babytracker.ui.icons.NurseryIcons

/**
 * Persisted Left / Right breastfeeding timer with pause/resume, side switching,
 * and a gentle "Next" suggestion opposite to the last saved side.
 */
@Composable
fun BreastTimerCard(
    activeTimer: ActiveBreastTimer?,
    lastBreastSide: BreastSide?,
    nowMillis: Long,
    onSidePress: (BreastSide) -> Unit,
    onTogglePause: () -> Unit,
    onDiscard: () -> Unit,
    onSave: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = LocalHapticFeedback.current
    val colorScheme = MaterialTheme.colorScheme
    val suggestedSide = lastBreastSide?.opposite

    val leftSeconds = activeTimer?.currentLeftSeconds(nowMillis) ?: 0
    val rightSeconds = activeTimer?.currentRightSeconds(nowMillis) ?: 0
    val totalSeconds = leftSeconds + rightSeconds

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(colorScheme.secondaryContainer),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = NurseryIcons.Heart,
                            contentDescription = null,
                            tint = colorScheme.secondary,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = if (activeTimer == null) "Nursing timer" else if (activeTimer.isRunning) "Nursing · ${activeTimer.activeSide.label}" else "Paused",
                        style = MaterialTheme.typography.titleMedium,
                        color = colorScheme.onSurface,
                    )
                }

                Text(
                    text = TimeFormatting.formatChronometer(totalSeconds.toLong()),
                    style = MaterialTheme.typography.headlineSmall.copy(fontFeatureSettings = "tnum"),
                    color = if (activeTimer?.isRunning == true) colorScheme.secondary else colorScheme.onSurfaceVariant,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                SideTimerButton(
                    side = BreastSide.LEFT,
                    elapsedSeconds = leftSeconds,
                    isActive = activeTimer?.activeSide == BreastSide.LEFT,
                    isRunning = activeTimer?.activeSide == BreastSide.LEFT && activeTimer.isRunning,
                    isSuggested = activeTimer == null && suggestedSide == BreastSide.LEFT,
                    onClick = {
                        runCatching { haptics.performHapticFeedback(HapticFeedbackType.LongPress) }
                        onSidePress(BreastSide.LEFT)
                    },
                    modifier = Modifier.weight(1f),
                )
                SideTimerButton(
                    side = BreastSide.RIGHT,
                    elapsedSeconds = rightSeconds,
                    isActive = activeTimer?.activeSide == BreastSide.RIGHT,
                    isRunning = activeTimer?.activeSide == BreastSide.RIGHT && activeTimer.isRunning,
                    isSuggested = activeTimer == null && suggestedSide == BreastSide.RIGHT,
                    onClick = {
                        runCatching { haptics.performHapticFeedback(HapticFeedbackType.LongPress) }
                        onSidePress(BreastSide.RIGHT)
                    },
                    modifier = Modifier.weight(1f),
                )
            }

            AnimatedVisibility(visible = activeTimer != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    OutlinedButton(
                        onClick = onDiscard,
                        shape = RoundedCornerShape(14.dp),
                    ) {
                        Text("Discard")
                    }
                    OutlinedButton(
                        onClick = onTogglePause,
                        shape = RoundedCornerShape(14.dp),
                    ) {
                        Icon(
                            imageVector = if (activeTimer?.isRunning == true) NurseryIcons.Pause else NurseryIcons.Play,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(if (activeTimer?.isRunning == true) "Pause" else "Resume")
                    }
                    Button(
                        onClick = {
                            runCatching { haptics.performHapticFeedback(HapticFeedbackType.LongPress) }
                            onSave()
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = colorScheme.secondary),
                        modifier = Modifier.weight(1f),
                    ) {
                        Text("Save")
                    }
                }
            }
        }
    }
}

@Composable
private fun SideTimerButton(
    side: BreastSide,
    elapsedSeconds: Int,
    isActive: Boolean,
    isRunning: Boolean,
    isSuggested: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme
    val containerColor = when {
        isRunning -> colorScheme.secondary
        isActive -> colorScheme.secondaryContainer
        else -> colorScheme.surfaceContainerLow
    }
    val contentColor = when {
        isRunning -> colorScheme.onSecondary
        isActive -> colorScheme.onSecondaryContainer
        else -> colorScheme.onSurface
    }
    val borderColor = when {
        isRunning -> colorScheme.secondary
        isSuggested -> colorScheme.secondary.copy(alpha = 0.6f)
        else -> colorScheme.outlineVariant
    }

    Column(
        modifier = modifier
            .heightIn(min = 84.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(containerColor)
            .border(width = if (isRunning || isSuggested) 1.5.dp else 1.dp, color = borderColor, shape = RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(
                imageVector = if (isRunning) NurseryIcons.Pause else NurseryIcons.Play,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(14.dp),
            )
            Text(
                text = side.label,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = contentColor,
            )
            if (isSuggested) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(colorScheme.secondaryContainer)
                        .padding(horizontal = 5.dp, vertical = 1.dp),
                ) {
                    Text(
                        text = "Next",
                        style = MaterialTheme.typography.labelSmall,
                        color = colorScheme.onSecondaryContainer,
                    )
                }
            }
        }
        Spacer(Modifier.size(4.dp))
        Text(
            text = TimeFormatting.formatChronometer(elapsedSeconds.toLong()),
            style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
            color = contentColor.copy(alpha = if (elapsedSeconds > 0 || isRunning) 1f else 0.7f),
        )
    }
}
