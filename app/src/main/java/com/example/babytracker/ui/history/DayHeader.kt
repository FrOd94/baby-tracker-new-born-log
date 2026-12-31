package com.example.babytracker.ui.history

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.babytracker.domain.DayGroup
import com.example.babytracker.domain.TimeFormatting
import com.example.babytracker.ui.icons.NurseryIcons
import com.example.babytracker.ui.theme.LocalNurseryColors

@Composable
fun DayHeader(
    group: DayGroup,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme
    val nursery = LocalNurseryColors.current
    val rotation by animateFloatAsState(
        targetValue = if (isExpanded) 180f else 0f,
        label = "dayChevron",
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(colorScheme.surfaceContainer)
            .border(1.dp, colorScheme.outlineVariant, RoundedCornerShape(18.dp))
            .clickable(onClick = onToggleExpand)
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = TimeFormatting.formatDayLabel(group.date),
                style = MaterialTheme.typography.titleMedium,
                color = colorScheme.onSurface,
            )
            Icon(
                imageVector = NurseryIcons.ChevronDown,
                contentDescription = if (isExpanded) "Collapse day" else "Expand day",
                tint = colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .size(20.dp)
                    .rotate(rotation),
            )
        }
        Spacer(Modifier.height(6.dp))
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (group.summary.totalMl > 0 || group.summary.bottleFeedCount > 0) {
                MiniStat(NurseryIcons.Bottle, colorScheme.primary, "${group.summary.totalMl} ml")
            }
            if (group.summary.nursingSeconds > 0 || group.summary.nursingFeedCount > 0) {
                MiniStat(NurseryIcons.Heart, colorScheme.secondary, "${group.summary.nursingMinutes}m")
            }
            if (group.summary.diaperCount > 0) {
                MiniStat(NurseryIcons.Droplet, nursery.wetTint, "${group.summary.diaperCount}")
            }
            if (group.summary.sleepSeconds > 0) {
                MiniStat(
                    NurseryIcons.Moon,
                    colorScheme.tertiary,
                    TimeFormatting.formatDurationSeconds(group.summary.sleepSeconds),
                )
            }
        }
    }
}

@Composable
private fun MiniStat(icon: ImageVector, tint: Color, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(14.dp),
        )
        Spacer(Modifier.width(4.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = FontWeight.SemiBold,
                fontFeatureSettings = "tnum",
            ),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
fun HistoryPlaceholder(modifier: Modifier = Modifier) {
    val colorScheme = MaterialTheme.colorScheme
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 32.dp, vertical = 56.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(colorScheme.surfaceContainerHigh),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = NurseryIcons.HistoryTab,
                contentDescription = null,
                tint = colorScheme.onSurfaceVariant,
                modifier = Modifier.size(30.dp),
            )
        }
        Text(
            text = "No entries yet",
            style = MaterialTheme.typography.titleMedium,
            color = colorScheme.onSurface,
        )
        Text(
            text = "Logged feeds, diapers, and sleep sessions will appear here grouped by day.",
            style = MaterialTheme.typography.bodyMedium,
            color = colorScheme.onSurfaceVariant,
        )
    }
}
