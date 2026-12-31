package com.example.babytracker.ui.log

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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.babytracker.data.local.DiaperType
import com.example.babytracker.ui.shared.BothDiaperIcon
import com.example.babytracker.ui.shared.DirtyIcon
import com.example.babytracker.ui.shared.WetIcon
import com.example.babytracker.ui.theme.LocalNurseryColors

private data class DiaperCardSpec(
    val type: DiaperType,
    val label: String,
    val container: Color,
    val borderAccent: Color,
)

/**
 * Three tactile one-tap diaper cards with expressive, instantly recognizable
 * filled icons (glossy blue droplets / smooth brown swirl / both side-by-side).
 */
@Composable
fun DiaperRow(
    onLogDiaper: (DiaperType, String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = LocalHapticFeedback.current
    val nursery = LocalNurseryColors.current
    val colorScheme = MaterialTheme.colorScheme

    val cards = listOf(
        DiaperCardSpec(DiaperType.WET, "Wet", nursery.wetContainer, nursery.wetTint),
        DiaperCardSpec(DiaperType.DIRTY, "Dirty", nursery.dirtyContainer, nursery.dirtyTint),
        DiaperCardSpec(DiaperType.BOTH, "Both", nursery.bothContainer, nursery.bothTint),
    )

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "Quick diaper log",
            style = MaterialTheme.typography.labelMedium,
            color = colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 4.dp),
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            cards.forEach { card ->
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 104.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(colorScheme.surface)
                        .border(
                            width = 1.dp,
                            color = card.borderAccent.copy(alpha = 0.30f),
                            shape = RoundedCornerShape(22.dp),
                        )
                        .clickable {
                            runCatching { haptics.performHapticFeedback(HapticFeedbackType.LongPress) }
                            onLogDiaper(card.type, card.label)
                        }
                        .padding(horizontal = 8.dp, vertical = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(card.container),
                        contentAlignment = Alignment.Center,
                    ) {
                        when (card.type) {
                            DiaperType.WET -> WetIcon(modifier = Modifier.size(34.dp))
                            DiaperType.DIRTY -> DirtyIcon(modifier = Modifier.size(34.dp))
                            DiaperType.BOTH -> BothDiaperIcon(modifier = Modifier.size(38.dp))
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = card.label,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = colorScheme.onSurface,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}
