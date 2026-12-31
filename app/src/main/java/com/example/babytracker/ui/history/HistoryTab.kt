package com.example.babytracker.ui.history

import android.text.format.DateFormat
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.babytracker.data.local.DiaperType
import com.example.babytracker.data.local.FeedType
import com.example.babytracker.domain.DayEvent
import com.example.babytracker.domain.DayGroup
import com.example.babytracker.domain.HistoryFilter
import com.example.babytracker.domain.TimeFormatting
import com.example.babytracker.ui.icons.NurseryIcons
import com.example.babytracker.ui.shared.BothDiaperIcon
import com.example.babytracker.ui.shared.DirtyIcon
import com.example.babytracker.ui.shared.WetIcon
import com.example.babytracker.ui.theme.LocalNurseryColors
import java.time.LocalDate

@Composable
fun HistoryTab(
    days: List<DayGroup>,
    filter: HistoryFilter,
    nowMillis: Long,
    onFilterChange: (HistoryFilter) -> Unit,
    onEntryTap: (DayEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val is24Hour = DateFormat.is24HourFormat(context)
    val today = LocalDate.now()

    var collapsedOverride by rememberSaveable { mutableStateOf<List<Long>?>(null) }
    val collapsedDays = collapsedOverride?.mapTo(mutableSetOf()) { LocalDate.ofEpochDay(it) }
        ?: days.filter { it.date != today }.mapTo(mutableSetOf()) { it.date }

    Column(modifier = modifier.fillMaxSize()) {
        // Filter chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            HistoryFilter.entries.forEach { option ->
                val selected = option == filter
                val bg = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh
                val fg = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(bg)
                        .clickable { onFilterChange(option) }
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                ) {
                    Text(
                        text = option.label,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        ),
                        color = fg,
                    )
                }
            }
        }

        if (days.isEmpty()) {
            HistoryPlaceholder()
            return@Column
        }

        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            days.forEach { group ->
                val isExpanded = group.date !in collapsedDays
                item(key = "header-${group.date}") {
                    DayHeader(
                        group = group,
                        isExpanded = isExpanded,
                        onToggleExpand = {
                            val next = if (isExpanded) collapsedDays + group.date else collapsedDays - group.date
                            collapsedOverride = next.map { it.toEpochDay() }
                        },
                        modifier = Modifier.padding(top = 6.dp),
                    )
                }
                if (isExpanded) {
                    items(
                        items = group.events,
                        key = { event ->
                            when (event) {
                                is DayEvent.Feed -> "feed-${event.entry.id}"
                                is DayEvent.Diaper -> "diaper-${event.entry.id}"
                                is DayEvent.Sleep -> "sleep-${event.session.id}"
                            }
                        },
                    ) { event ->
                        EntryRow(
                            event = event,
                            is24Hour = is24Hour,
                            nowMillis = nowMillis,
                            onClick = { onEntryTap(event) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EntryRow(
    event: DayEvent,
    is24Hour: Boolean,
    nowMillis: Long,
    onClick: () -> Unit,
) {
    val colorScheme = MaterialTheme.colorScheme
    val nursery = LocalNurseryColors.current

    val icon: ImageVector
    val iconTint: Color
    val badgeBg: Color
    val title: String
    val badgeText: String?
    val detail: String?
    val note: String?
    val timeLabel: String

    when (event) {
        is DayEvent.Feed -> {
            val e = event.entry
            note = e.note
            timeLabel = TimeFormatting.formatTime(e.timestamp, is24Hour)
            when (e.feedType) {
                FeedType.FORMULA -> {
                    icon = NurseryIcons.Bottle
                    iconTint = colorScheme.primary
                    badgeBg = colorScheme.primaryContainer
                    title = "${e.amountMl} ml"
                    badgeText = "Formula"
                    detail = null
                }
                FeedType.PUMPED -> {
                    icon = NurseryIcons.Pump
                    iconTint = colorScheme.tertiary
                    badgeBg = colorScheme.tertiaryContainer
                    title = "${e.amountMl} ml"
                    badgeText = "Pumped"
                    detail = null
                }
                FeedType.BREAST -> {
                    icon = NurseryIcons.Heart
                    iconTint = colorScheme.secondary
                    badgeBg = colorScheme.secondaryContainer
                    val totalSec = if (e.durationSeconds > 0) e.durationSeconds else e.leftSeconds + e.rightSeconds
                    title = TimeFormatting.formatDurationSeconds(totalSec.toLong())
                    badgeText = "Breast"
                    val parts = buildList {
                        if (e.leftSeconds > 0) add("L ${TimeFormatting.formatDurationSeconds(e.leftSeconds.toLong())}")
                        if (e.rightSeconds > 0) add("R ${TimeFormatting.formatDurationSeconds(e.rightSeconds.toLong())}")
                    }
                    detail = parts.joinToString(" · ").takeIf { it.isNotEmpty() }
                }
            }
        }

        is DayEvent.Diaper -> {
            val e = event.entry
            note = e.note
            badgeText = null
            detail = null
            timeLabel = TimeFormatting.formatTime(e.timestamp, is24Hour)
            when (e.type) {
                DiaperType.WET -> {
                    icon = NurseryIcons.Droplet
                    iconTint = nursery.wetTint
                    badgeBg = nursery.wetContainer
                    title = "Wet diaper"
                }
                DiaperType.DIRTY -> {
                    icon = NurseryIcons.DiaperDirty
                    iconTint = nursery.dirtyTint
                    badgeBg = nursery.dirtyContainer
                    title = "Dirty diaper"
                }
                DiaperType.BOTH -> {
                    icon = NurseryIcons.SparkleBoth
                    iconTint = nursery.bothTint
                    badgeBg = nursery.bothContainer
                    title = "Wet & dirty diaper"
                }
            }
        }

        is DayEvent.Sleep -> {
            val s = event.session
            note = s.note
            icon = NurseryIcons.Moon
            iconTint = colorScheme.tertiary
            badgeBg = colorScheme.tertiaryContainer
            val durationSec = s.durationMillis(nowMillis) / 1000L
            title = if (s.isActive) "Sleeping · ${TimeFormatting.formatDurationSeconds(durationSec)}"
            else "Sleep · ${TimeFormatting.formatDurationSeconds(durationSec)}"
            badgeText = if (s.isActive) "Active" else null
            detail = if (s.endTimestamp != null) {
                "${TimeFormatting.formatTime(s.startTimestamp, is24Hour)} – ${TimeFormatting.formatTime(s.endTimestamp, is24Hour)}"
            } else {
                "Started ${TimeFormatting.formatTime(s.startTimestamp, is24Hour)}"
            }
            timeLabel = TimeFormatting.formatTime(s.startTimestamp, is24Hour)
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(colorScheme.surface)
            .border(1.dp, colorScheme.outlineVariant.copy(alpha = 0.7f), RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(badgeBg),
            contentAlignment = Alignment.Center,
        ) {
            if (event is DayEvent.Diaper) {
                when (event.entry.type) {
                    DiaperType.WET -> WetIcon(modifier = Modifier.size(26.dp))
                    DiaperType.DIRTY -> DirtyIcon(modifier = Modifier.size(26.dp))
                    DiaperType.BOTH -> BothDiaperIcon(modifier = Modifier.size(30.dp))
                }
            } else {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
                    color = colorScheme.onSurface,
                    maxLines = 1,
                )
                if (badgeText != null) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(badgeBg.copy(alpha = 0.85f))
                            .padding(horizontal = 7.dp, vertical = 2.dp),
                    ) {
                        Text(
                            text = badgeText,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = iconTint,
                        )
                    }
                }
            }
            if (detail != null) {
                Text(
                    text = detail,
                    style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"),
                    color = colorScheme.onSurfaceVariant,
                    maxLines = 1,
                )
            }
            if (!note.isNullOrBlank()) {
                Text(
                    text = note,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colorScheme.onSurfaceVariant.copy(alpha = 0.9f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Spacer(Modifier.width(8.dp))
        Text(
            text = timeLabel,
            style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
            color = colorScheme.onSurfaceVariant,
        )
    }
}
