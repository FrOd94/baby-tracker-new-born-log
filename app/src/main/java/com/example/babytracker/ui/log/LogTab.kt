package com.example.babytracker.ui.log

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.babytracker.data.local.BreastSide
import com.example.babytracker.data.local.DiaperType
import com.example.babytracker.data.local.FeedType
import com.example.babytracker.data.local.SleepSession
import com.example.babytracker.data.prefs.ActiveBreastTimer
import com.example.babytracker.domain.DaySummary
import com.example.babytracker.domain.TimeFormatting
import com.example.babytracker.ui.icons.NurseryIcons
import com.example.babytracker.ui.theme.LocalNurseryColors

@Composable
fun LogTab(
    todaySummary: DaySummary,
    selectedFeedType: FeedType,
    scrubValueMl: Int,
    lastBreastSide: BreastSide?,
    activeBreastTimer: ActiveBreastTimer?,
    activeSleepSession: SleepSession?,
    lastFeedTimestamp: Long?,
    lastDiaperTimestamp: Long?,
    lastSleepEndTimestamp: Long?,
    nowMillis: Long,
    showRestoreBanner: Boolean,
    onOpenRestore: () -> Unit,
    onDismissRestoreBanner: () -> Unit,
    onSelectFeedType: (FeedType) -> Unit,
    onScrubDrag: (Float) -> Unit,
    onTapLogMilk: () -> Unit,
    onBreastSidePress: (BreastSide) -> Unit,
    onBreastTogglePause: () -> Unit,
    onBreastDiscard: () -> Unit,
    onBreastSave: () -> Unit,
    onToggleSleep: () -> Unit,
    onLogDiaper: (DiaperType, String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme
    val nursery = LocalNurseryColors.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        AnimatedVisibility(visible = showRestoreBanner) {
            RestoreBannerCard(
                onRestoreClick = onOpenRestore,
                onDismissClick = onDismissRestoreBanner,
            )
        }

        // Live elapsed status chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            StatusChip(
                icon = NurseryIcons.Bottle,
                tint = colorScheme.primary,
                container = colorScheme.primaryContainer.copy(alpha = 0.6f),
                label = "Feed",
                value = TimeFormatting.formatElapsedSince(lastFeedTimestamp, nowMillis),
            )
            StatusChip(
                icon = NurseryIcons.Droplet,
                tint = nursery.wetTint,
                container = nursery.wetContainer.copy(alpha = 0.7f),
                label = "Diaper",
                value = TimeFormatting.formatElapsedSince(lastDiaperTimestamp, nowMillis),
            )
            StatusChip(
                icon = NurseryIcons.Moon,
                tint = colorScheme.tertiary,
                container = colorScheme.tertiaryContainer.copy(alpha = 0.7f),
                label = "Sleep",
                value = if (activeSleepSession != null) "Sleeping"
                else TimeFormatting.formatElapsedSince(lastSleepEndTimestamp, nowMillis),
            )
        }

        TodaySummaryCard(summary = todaySummary)

        // Feed type selector + adaptive hero control
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            FeedTypeSelector(
                selected = selectedFeedType,
                onSelect = onSelectFeedType,
            )
            AnimatedContent(
                targetState = selectedFeedType.usesVolume,
                label = "feedHeroSwitcher",
            ) { usesVolume ->
                if (usesVolume) {
                    MilkScrubButton(
                        valueMl = scrubValueMl,
                        onValueDelta = onScrubDrag,
                        onTapLog = onTapLogMilk,
                        accentColor = if (selectedFeedType == FeedType.PUMPED) {
                            colorScheme.tertiary
                        } else {
                            colorScheme.primary
                        },
                        onAccentColor = if (selectedFeedType == FeedType.PUMPED) {
                            colorScheme.onTertiary
                        } else {
                            colorScheme.onPrimary
                        },
                    )
                } else {
                    BreastTimerCard(
                        activeTimer = activeBreastTimer,
                        lastBreastSide = lastBreastSide,
                        nowMillis = nowMillis,
                        onSidePress = onBreastSidePress,
                        onTogglePause = onBreastTogglePause,
                        onDiscard = onBreastDiscard,
                        onSave = onBreastSave,
                    )
                }
            }
        }

        // Sleep timer card
        SleepTimerCard(
            activeSession = activeSleepSession,
            todaySleepSeconds = todaySummary.sleepSeconds,
            nowMillis = nowMillis,
            onToggleSleep = onToggleSleep,
        )

        // Diaper row
        DiaperRow(onLogDiaper = onLogDiaper)

        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun StatusChip(
    icon: ImageVector,
    tint: Color,
    container: Color,
    label: String,
    value: String,
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .background(container)
            .padding(horizontal = 12.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(15.dp),
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = "$label · ",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = FontWeight.SemiBold,
                fontFeatureSettings = "tnum",
            ),
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
private fun FeedTypeSelector(
    selected: FeedType,
    onSelect: (FeedType) -> Unit,
) {
    val colorScheme = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(colorScheme.surfaceContainerHigh)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        FeedType.entries.forEach { type ->
            val isSelected = type == selected
            val icon = when (type) {
                FeedType.FORMULA -> NurseryIcons.Bottle
                FeedType.BREAST -> NurseryIcons.Heart
                FeedType.PUMPED -> NurseryIcons.Pump
            }
            val bg = if (isSelected) colorScheme.surface else Color.Transparent
            val fg = if (isSelected) colorScheme.onSurface else colorScheme.onSurfaceVariant
            Row(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(bg)
                    .clickable { onSelect(type) }
                    .padding(vertical = 9.dp, horizontal = 6.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (isSelected) {
                        when (type) {
                            FeedType.FORMULA -> colorScheme.primary
                            FeedType.BREAST -> colorScheme.secondary
                            FeedType.PUMPED -> colorScheme.tertiary
                        }
                    } else fg,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(Modifier.width(5.dp))
                Text(
                    text = type.label,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    ),
                    color = fg,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun RestoreBannerCard(
    onRestoreClick: () -> Unit,
    onDismissClick: () -> Unit,
) {
    val colorScheme = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(colorScheme.primaryContainer.copy(alpha = 0.7f))
            .border(1.dp, colorScheme.primary.copy(alpha = 0.25f), RoundedCornerShape(18.dp))
            .padding(start = 14.dp, top = 10.dp, bottom = 10.dp, end = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(colorScheme.surface),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = NurseryIcons.Import,
                contentDescription = null,
                tint = colorScheme.primary,
                modifier = Modifier.size(18.dp),
            )
        }
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Have a backup?",
                style = MaterialTheme.typography.labelLarge,
                color = colorScheme.onPrimaryContainer,
            )
            Text(
                text = "Restore entries from a folder or JSON file.",
                style = MaterialTheme.typography.bodyMedium,
                color = colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
            )
        }
        TextButton(onClick = onRestoreClick) {
            Text("Restore")
        }
        IconButton(onClick = onDismissClick, modifier = Modifier.size(32.dp)) {
            Icon(
                imageVector = NurseryIcons.Close,
                contentDescription = "Dismiss",
                tint = colorScheme.onPrimaryContainer.copy(alpha = 0.7f),
                modifier = Modifier.size(16.dp),
            )
        }
    }
}
