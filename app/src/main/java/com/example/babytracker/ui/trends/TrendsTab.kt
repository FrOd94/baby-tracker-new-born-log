package com.example.babytracker.ui.trends

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.babytracker.domain.TrendMetric
import com.example.babytracker.domain.TrendSeries
import com.example.babytracker.domain.TrendsCalculator
import com.example.babytracker.ui.theme.LocalNurseryColors
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun TrendsTab(
    selectedMetric: TrendMetric,
    series: TrendSeries,
    onMetricChange: (TrendMetric) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme
    val nursery = LocalNurseryColors.current
    var selectedBarIndex by remember(selectedMetric) { mutableStateOf<Int?>(null) }

    val accentColor = when (selectedMetric) {
        TrendMetric.MILK_ML -> colorScheme.primary
        TrendMetric.NURSING_MIN -> colorScheme.secondary
        TrendMetric.SLEEP_HOURS -> colorScheme.tertiary
        TrendMetric.DIAPERS -> nursery.wetTint
    }
    val accentContainer = when (selectedMetric) {
        TrendMetric.MILK_ML -> colorScheme.primaryContainer
        TrendMetric.NURSING_MIN -> colorScheme.secondaryContainer
        TrendMetric.SLEEP_HOURS -> colorScheme.tertiaryContainer
        TrendMetric.DIAPERS -> nursery.wetContainer
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = "Last 7 days",
            style = MaterialTheme.typography.headlineSmall,
            color = colorScheme.onBackground,
        )

        // 4-pill metric switcher
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            TrendMetric.entries.forEach { metric ->
                val isSelected = metric == selectedMetric
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (isSelected) accentColor else colorScheme.surfaceContainerHigh)
                        .clickable { onMetricChange(metric) }
                        .padding(horizontal = 16.dp, vertical = 9.dp),
                ) {
                    Text(
                        text = metric.label,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        ),
                        color = if (isSelected) colorScheme.onPrimary else colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        // Daily average + 7-day total cards
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            StatCard(
                label = "Daily average",
                value = TrendsCalculator.formatMetricValue(selectedMetric, series.dailyAverage),
                container = accentContainer.copy(alpha = 0.65f),
                modifier = Modifier.weight(1f),
            )
            StatCard(
                label = "7-day total",
                value = TrendsCalculator.formatMetricValue(selectedMetric, series.total),
                container = colorScheme.surface,
                modifier = Modifier.weight(1f),
            )
        }

        // Animated Compose Canvas bar chart
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, colorScheme.outlineVariant, RoundedCornerShape(24.dp)),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                val activePoint = selectedBarIndex?.let { series.points.getOrNull(it) }
                    ?: series.points.lastOrNull()

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = activePoint?.let {
                            val dayName = it.date.dayOfWeek.getDisplayName(TextStyle.FULL, Locale.getDefault())
                            "$dayName · ${it.date.dayOfMonth}"
                        } ?: "Daily breakdown",
                        style = MaterialTheme.typography.labelLarge,
                        color = colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = activePoint?.formattedValue ?: "—",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontFeatureSettings = "tnum",
                        ),
                        color = accentColor,
                    )
                }

                Spacer(Modifier.height(20.dp))

                val safeMax = series.maxValue.coerceAtLeast(1f)
                val animatedRatios = series.points.mapIndexed { idx, point ->
                    val target = (point.value / safeMax).coerceIn(0f, 1f)
                    val anim by animateFloatAsState(
                        targetValue = target,
                        animationSpec = spring(dampingRatio = 0.8f, stiffness = 280f),
                        label = "bar-$idx",
                    )
                    anim
                }

                val gridColor = colorScheme.outlineVariant.copy(alpha = 0.7f)
                val trackColor = colorScheme.surfaceContainerLow

                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .pointerInput(series.points.size) {
                            detectTapGestures { offset ->
                                if (series.points.isNotEmpty()) {
                                    val slotWidth = size.width.toFloat() / series.points.size
                                    val index = (offset.x / slotWidth).toInt()
                                        .coerceIn(0, series.points.lastIndex)
                                    selectedBarIndex = index
                                }
                            }
                        },
                ) {
                    val h = size.height
                    val w = size.width
                    val count = series.points.size.coerceAtLeast(1)

                    // Subtle horizontal guide lines
                    for (line in 0..2) {
                        val y = h * (line / 3f)
                        drawLine(
                            color = gridColor,
                            start = Offset(0f, y),
                            end = Offset(w, y),
                            strokeWidth = 1.dp.toPx(),
                        )
                    }

                    val slotWidth = w / count
                    val barWidth = (slotWidth * 0.56f).coerceAtMost(38.dp.toPx())
                    val radius = CornerRadius(10.dp.toPx(), 10.dp.toPx())

                    series.points.forEachIndexed { idx, _ ->
                        val left = slotWidth * idx + (slotWidth - barWidth) / 2f
                        // Background track capsule
                        drawRoundRect(
                            color = trackColor,
                            topLeft = Offset(left, 0f),
                            size = Size(barWidth, h),
                            cornerRadius = radius,
                        )
                        val ratio = animatedRatios.getOrNull(idx) ?: 0f
                        val barHeight = (h * ratio).coerceAtLeast(if (ratio > 0f) 6.dp.toPx() else 0f)
                        if (barHeight > 0f) {
                            val isActive = selectedBarIndex == idx ||
                                (selectedBarIndex == null && idx == series.points.lastIndex)
                            drawRoundRect(
                                color = if (isActive) accentColor else accentColor.copy(alpha = 0.55f),
                                topLeft = Offset(left, h - barHeight),
                                size = Size(barWidth, barHeight),
                                cornerRadius = radius,
                            )
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))

                Row(modifier = Modifier.fillMaxWidth()) {
                    series.points.forEachIndexed { idx, point ->
                        val isActive = selectedBarIndex == idx ||
                            (selectedBarIndex == null && idx == series.points.lastIndex)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { selectedBarIndex = idx },
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = point.date.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault())
                                    .take(2),
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
                                ),
                                color = if (isActive) accentColor else colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }

        if (series.total == 0f) {
            Text(
                text = "Tap any day bar once you start logging ${selectedMetric.label.lowercase()} to inspect daily totals.",
                style = MaterialTheme.typography.bodyMedium,
                color = colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 4.dp),
            )
        }
    }
}

@Composable
private fun StatCard(
    label: String,
    value: String,
    container: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(container)
            .border(1.dp, colorScheme.outlineVariant, RoundedCornerShape(20.dp))
            .padding(16.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.headlineSmall.copy(fontFeatureSettings = "tnum"),
            color = colorScheme.onSurface,
            maxLines = 1,
        )
    }
}
