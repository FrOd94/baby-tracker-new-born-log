package com.example.babytracker.ui.shared

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Context
import android.text.format.DateFormat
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.babytracker.data.local.DiaperEntry
import com.example.babytracker.data.local.DiaperType
import com.example.babytracker.data.local.FeedEntry
import com.example.babytracker.data.local.FeedType
import com.example.babytracker.data.local.SleepSession
import com.example.babytracker.domain.TimeFormatting
import com.example.babytracker.domain.snapScrub
import com.example.babytracker.ui.icons.NurseryIcons
import com.example.babytracker.ui.log.MilkScrubButton
import com.example.babytracker.ui.main.SheetTarget
import java.util.Calendar

/**
 * Unified modern edit/delete bottom sheet for Feeds, Diapers, and Sleep sessions.
 * Supports full Date + Time editing across midnight boundaries, feed type/duration,
 * optional notes, and Delete with Undo snackbar.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EntryActionsSheet(
    target: SheetTarget,
    onSaveFeed: (FeedEntry) -> Unit,
    onSaveDiaper: (DiaperEntry) -> Unit,
    onSaveSleep: (SleepSession) -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val context = LocalContext.current
    val colorScheme = MaterialTheme.colorScheme

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            when (target) {
                is SheetTarget.Feed -> FeedEditorContent(
                    entry = target.entry,
                    context = context,
                    onSave = onSaveFeed,
                    onDelete = onDelete,
                )
                is SheetTarget.Diaper -> DiaperEditorContent(
                    entry = target.entry,
                    context = context,
                    onSave = onSaveDiaper,
                    onDelete = onDelete,
                )
                is SheetTarget.Sleep -> SleepEditorContent(
                    session = target.session,
                    context = context,
                    onSave = onSaveSleep,
                    onDelete = onDelete,
                )
            }
            Spacer(Modifier.height(4.dp))
        }
    }
}

@Composable
private fun FeedEditorContent(
    entry: FeedEntry,
    context: Context,
    onSave: (FeedEntry) -> Unit,
    onDelete: () -> Unit,
) {
    val colorScheme = MaterialTheme.colorScheme
    var feedType by remember(entry.id) { mutableStateOf(entry.feedType) }
    var amountMl by remember(entry.id) { mutableIntStateOf(if (entry.amountMl > 0) entry.amountMl else 60) }
    var leftMin by remember(entry.id) { mutableStateOf(((entry.leftSeconds + 30) / 60).takeIf { it > 0 }?.toString() ?: "") }
    var rightMin by remember(entry.id) { mutableStateOf(((entry.rightSeconds + 30) / 60).takeIf { it > 0 }?.toString() ?: "") }
    var timestamp by remember(entry.id) { mutableLongStateOf(entry.timestamp) }
    var note by remember(entry.id) { mutableStateOf(entry.note.orEmpty()) }

    Text("Edit feeding", style = MaterialTheme.typography.titleLarge, color = colorScheme.onSurface)

    // Feed type pills
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FeedType.entries.forEach { option ->
            val selected = option == feedType
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (selected) colorScheme.primaryContainer else colorScheme.surfaceContainerHigh)
                    .border(
                        width = if (selected) 1.5.dp else 0.dp,
                        color = if (selected) colorScheme.primary else colorScheme.surfaceContainerHigh,
                        shape = RoundedCornerShape(12.dp),
                    )
                    .clickable { feedType = option }
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = option.label,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    ),
                    color = if (selected) colorScheme.onPrimaryContainer else colorScheme.onSurfaceVariant,
                )
            }
        }
    }

    if (feedType.usesVolume) {
        MilkScrubButton(
            valueMl = amountMl,
            onValueDelta = { delta -> amountMl = snapScrub(amountMl + delta) },
            onTapLog = {},
            showHint = false,
            accentColor = if (feedType == FeedType.PUMPED) colorScheme.tertiary else colorScheme.primary,
            onAccentColor = if (feedType == FeedType.PUMPED) colorScheme.onTertiary else colorScheme.onPrimary,
        )
    } else {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedTextField(
                value = leftMin,
                onValueChange = { leftMin = it.filter(Char::isDigit).take(3) },
                label = { Text("Left (min)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.weight(1f),
            )
            OutlinedTextField(
                value = rightMin,
                onValueChange = { rightMin = it.filter(Char::isDigit).take(3) },
                label = { Text("Right (min)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.weight(1f),
            )
        }
    }

    DateTimePickerRow(
        label = "Time",
        epochMillis = timestamp,
        context = context,
        onChange = { timestamp = it },
    )

    OutlinedTextField(
        value = note,
        onValueChange = { note = it },
        label = { Text("Note (optional)") },
        placeholder = { Text("e.g. Burped well, sleepy...") },
        singleLine = false,
        maxLines = 3,
        modifier = Modifier.fillMaxWidth(),
    )

    EditorActionButtons(
        saveLabel = "Save changes",
        onSave = {
            val leftSec = (leftMin.toIntOrNull() ?: 0) * 60
            val rightSec = (rightMin.toIntOrNull() ?: 0) * 60
            onSave(
                entry.copy(
                    timestamp = timestamp,
                    feedType = feedType,
                    amountMl = if (feedType.usesVolume) amountMl else 0,
                    leftSeconds = if (feedType == FeedType.BREAST) leftSec else 0,
                    rightSeconds = if (feedType == FeedType.BREAST) rightSec else 0,
                    durationSeconds = if (feedType == FeedType.BREAST) leftSec + rightSec else 0,
                    note = note.trim().takeIf { it.isNotEmpty() },
                ),
            )
        },
        onDelete = onDelete,
    )
}

@Composable
private fun DiaperEditorContent(
    entry: DiaperEntry,
    context: Context,
    onSave: (DiaperEntry) -> Unit,
    onDelete: () -> Unit,
) {
    val colorScheme = MaterialTheme.colorScheme
    var type by remember(entry.id) { mutableStateOf(entry.type) }
    var timestamp by remember(entry.id) { mutableLongStateOf(entry.timestamp) }
    var note by remember(entry.id) { mutableStateOf(entry.note.orEmpty()) }

    Text("Edit diaper", style = MaterialTheme.typography.titleLarge, color = colorScheme.onSurface)

    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        DiaperType.entries.forEach { option ->
            val selected = option == type
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (selected) colorScheme.primaryContainer else colorScheme.surfaceContainerHigh)
                    .clickable { type = option }
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = option.label,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    ),
                    color = if (selected) colorScheme.onPrimaryContainer else colorScheme.onSurfaceVariant,
                )
            }
        }
    }

    DateTimePickerRow(
        label = "Time",
        epochMillis = timestamp,
        context = context,
        onChange = { timestamp = it },
    )

    OutlinedTextField(
        value = note,
        onValueChange = { note = it },
        label = { Text("Note (optional)") },
        singleLine = false,
        maxLines = 3,
        modifier = Modifier.fillMaxWidth(),
    )

    EditorActionButtons(
        saveLabel = "Save changes",
        onSave = {
            onSave(
                entry.copy(
                    type = type,
                    timestamp = timestamp,
                    note = note.trim().takeIf { it.isNotEmpty() },
                ),
            )
        },
        onDelete = onDelete,
    )
}

@Composable
private fun SleepEditorContent(
    session: SleepSession,
    context: Context,
    onSave: (SleepSession) -> Unit,
    onDelete: () -> Unit,
) {
    val colorScheme = MaterialTheme.colorScheme
    var startTs by remember(session.id) { mutableLongStateOf(session.startTimestamp) }
    var endTs by remember(session.id) { mutableStateOf(session.endTimestamp) }
    var note by remember(session.id) { mutableStateOf(session.note.orEmpty()) }

    Text("Edit sleep", style = MaterialTheme.typography.titleLarge, color = colorScheme.onSurface)

    DateTimePickerRow(
        label = "Start",
        epochMillis = startTs,
        context = context,
        onChange = { startTs = it },
    )

    if (endTs != null) {
        DateTimePickerRow(
            label = "End",
            epochMillis = endTs!!,
            context = context,
            onChange = { picked -> endTs = maxOf(picked, startTs) },
        )
    } else {
        OutlinedButton(
            onClick = { endTs = maxOf(System.currentTimeMillis(), startTs) },
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Mark wake-up time")
        }
    }

    OutlinedTextField(
        value = note,
        onValueChange = { note = it },
        label = { Text("Note (optional)") },
        singleLine = false,
        maxLines = 3,
        modifier = Modifier.fillMaxWidth(),
    )

    EditorActionButtons(
        saveLabel = "Save changes",
        onSave = {
            onSave(
                session.copy(
                    startTimestamp = startTs,
                    endTimestamp = endTs?.let { maxOf(it, startTs) },
                    note = note.trim().takeIf { it.isNotEmpty() },
                ),
            )
        },
        onDelete = onDelete,
    )
}

@Composable
private fun DateTimePickerRow(
    label: String,
    epochMillis: Long,
    context: Context,
    onChange: (Long) -> Unit,
) {
    val is24Hour = DateFormat.is24HourFormat(context)
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        OutlinedButton(
            onClick = {
                val cal = Calendar.getInstance().apply { timeInMillis = epochMillis }
                DatePickerDialog(
                    context,
                    { _, year, month, day ->
                        val updated = Calendar.getInstance().apply {
                            timeInMillis = epochMillis
                            set(Calendar.YEAR, year)
                            set(Calendar.MONTH, month)
                            set(Calendar.DAY_OF_MONTH, day)
                        }
                        onChange(updated.timeInMillis)
                    },
                    cal.get(Calendar.YEAR),
                    cal.get(Calendar.MONTH),
                    cal.get(Calendar.DAY_OF_MONTH),
                ).show()
            },
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.weight(1.2f),
        ) {
            Icon(NurseryIcons.Calendar, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text("$label: ${TimeFormatting.formatDateTimeCompact(epochMillis).substringBefore(',')}")
        }

        OutlinedButton(
            onClick = {
                val cal = Calendar.getInstance().apply { timeInMillis = epochMillis }
                TimePickerDialog(
                    context,
                    { _, hour, minute ->
                        val updated = Calendar.getInstance().apply {
                            timeInMillis = epochMillis
                            set(Calendar.HOUR_OF_DAY, hour)
                            set(Calendar.MINUTE, minute)
                            set(Calendar.SECOND, 0)
                            set(Calendar.MILLISECOND, 0)
                        }
                        onChange(updated.timeInMillis)
                    },
                    cal.get(Calendar.HOUR_OF_DAY),
                    cal.get(Calendar.MINUTE),
                    is24Hour,
                ).show()
            },
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.weight(0.9f),
        ) {
            Text(TimeFormatting.formatTime(epochMillis, is24Hour))
        }
    }
}

@Composable
private fun EditorActionButtons(
    saveLabel: String,
    onSave: () -> Unit,
    onDelete: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        OutlinedButton(
            onClick = onDelete,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = MaterialTheme.colorScheme.error,
            ),
        ) {
            Icon(NurseryIcons.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
            Text("Delete")
        }
        Button(
            onClick = onSave,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.weight(1f),
        ) {
            Text(saveLabel)
        }
    }
}
