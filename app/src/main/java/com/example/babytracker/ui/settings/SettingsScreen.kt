package com.example.babytracker.ui.settings

import android.app.DatePickerDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.babytracker.data.backup.ImportMode
import com.example.babytracker.data.prefs.BabyProfile
import com.example.babytracker.data.prefs.ThemeMode
import com.example.babytracker.domain.TimeFormatting
import com.example.babytracker.ui.icons.NurseryIcons
import com.example.babytracker.ui.main.PendingImport
import java.time.LocalDate
import java.util.Calendar

@Composable
fun SettingsScreen(
    babyProfile: BabyProfile,
    themeMode: ThemeMode,
    backupFolderUri: String?,
    backupFolderLabel: String?,
    lastBackupTimestamp: Long?,
    isBackupBusy: Boolean,
    onSaveProfile: (String, Long?) -> Unit,
    onThemeModeChange: (ThemeMode) -> Unit,
    onPickBackupFolder: () -> Unit,
    onBackupNow: () -> Unit,
    onRestoreFromFolder: () -> Unit,
    onDisconnectFolder: () -> Unit,
    onExportJson: () -> Unit,
    onImportJson: () -> Unit,
    onBuildShareSummary: (Int) -> String = { "" },
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val colorScheme = MaterialTheme.colorScheme

    var draftName by remember(babyProfile.name) { mutableStateOf(babyProfile.name) }
    var draftBirthDay by remember(babyProfile.birthDateEpochDay) {
        mutableStateOf(babyProfile.birthDateEpochDay)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // ---- Baby Profile ----
        SettingsSectionCard(title = "Baby profile") {
            OutlinedTextField(
                value = draftName,
                onValueChange = { draftName = it.take(40) },
                label = { Text("Baby's name (optional)") },
                placeholder = { Text("e.g. Maya") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedButton(
                    onClick = {
                        val initialDate = draftBirthDay?.let { LocalDate.ofEpochDay(it) } ?: LocalDate.now()
                        DatePickerDialog(
                            context,
                            { _, y, m, d ->
                                val picked = LocalDate.of(y, m + 1, d)
                                draftBirthDay = picked.toEpochDay()
                            },
                            initialDate.year,
                            initialDate.monthValue - 1,
                            initialDate.dayOfMonth,
                        ).apply {
                            datePicker.maxDate = Calendar.getInstance().timeInMillis
                        }.show()
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(NurseryIcons.Calendar, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    val ageText = TimeFormatting.formatBabyAge(draftBirthDay)
                    Text(
                        if (draftBirthDay != null) {
                            "${LocalDate.ofEpochDay(draftBirthDay!!)} ${if (ageText != null) "· $ageText" else ""}"
                        } else "Set birth date",
                        maxLines = 1,
                    )
                }
                if (draftBirthDay != null) {
                    TextButton(onClick = { draftBirthDay = null }) { Text("Clear") }
                }
            }
            Button(
                onClick = { onSaveProfile(draftName, draftBirthDay) },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Save profile")
            }
        }

        // ---- Appearance ----
        SettingsSectionCard(title = "Appearance") {
            Text(
                text = "Dark mode uses warm low-glare tones designed for late-night feeds.",
                style = MaterialTheme.typography.bodyMedium,
                color = colorScheme.onSurfaceVariant,
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(colorScheme.surfaceContainerHigh)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                ThemeMode.entries.forEach { mode ->
                    val selected = mode == themeMode
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(11.dp))
                            .background(if (selected) colorScheme.surface else colorScheme.surfaceContainerHigh)
                            .clickable { onThemeModeChange(mode) }
                            .padding(vertical = 10.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = mode.label,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            ),
                            color = if (selected) colorScheme.onSurface else colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }

        // ---- Backup & Restore (Uninstall/Reinstall Safe) ----
        SettingsSectionCard(title = "Backup & restore") {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = NurseryIcons.Shield,
                        contentDescription = null,
                        tint = colorScheme.primary,
                        modifier = Modifier.size(18.dp),
                    )
                }
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (backupFolderUri != null) "Auto-backup active" else "3-layer reinstall protection",
                        style = MaterialTheme.typography.titleMedium,
                        color = colorScheme.onSurface,
                    )
                    Text(
                        text = if (backupFolderUri != null) {
                            "Folder: ${backupFolderLabel ?: "Selected"}" +
                                (lastBackupTimestamp?.let {
                                    " · Last saved ${TimeFormatting.formatElapsedSince(it)}"
                                } ?: "")
                        } else {
                            "Android Auto Backup is enabled. Link a folder below so data survives even local reinstalls."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = colorScheme.onSurfaceVariant,
                    )
                }
                if (isBackupBusy) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                }
            }

            if (backupFolderUri == null) {
                Button(
                    onClick = onPickBackupFolder,
                    enabled = !isBackupBusy,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Icon(NurseryIcons.Folder, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Choose auto-backup folder")
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Button(
                        onClick = onBackupNow,
                        enabled = !isBackupBusy,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Text("Back up now")
                    }
                    OutlinedButton(
                        onClick = onRestoreFromFolder,
                        enabled = !isBackupBusy,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Text("Restore")
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    TextButton(onClick = onPickBackupFolder, enabled = !isBackupBusy) {
                        Text("Change folder")
                    }
                    TextButton(onClick = onDisconnectFolder, enabled = !isBackupBusy) {
                        Text("Disconnect", color = colorScheme.error)
                    }
                }
            }

            Spacer(Modifier.height(2.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = onExportJson,
                    enabled = !isBackupBusy,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(NurseryIcons.Export, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Export JSON")
                }
                OutlinedButton(
                    onClick = onImportJson,
                    enabled = !isBackupBusy,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(NurseryIcons.Import, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Import JSON")
                }
            }
        }

        // ---- Share Summary (Pediatrician / Partner) ----
        SettingsSectionCard(title = "Share summary") {
            Text(
                text = "Share a clean plain-text overview of feeds, milk totals, nursing, sleep, and diapers via Android's share sheet — 100% offline.",
                style = MaterialTheme.typography.bodyMedium,
                color = colorScheme.onSurfaceVariant,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = {
                        val text = onBuildShareSummary(7)
                        val intent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(android.content.Intent.EXTRA_SUBJECT, "7-Day Baby Summary")
                            putExtra(android.content.Intent.EXTRA_TEXT, text)
                        }
                        runCatching { context.startActivity(android.content.Intent.createChooser(intent, "Share 7-day summary")) }
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f),
                ) { Text("Share 7 days") }
                OutlinedButton(
                    onClick = {
                        val text = onBuildShareSummary(30)
                        val intent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(android.content.Intent.EXTRA_SUBJECT, "30-Day Baby Summary")
                            putExtra(android.content.Intent.EXTRA_TEXT, text)
                        }
                        runCatching { context.startActivity(android.content.Intent.createChooser(intent, "Share 30-day summary")) }
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f),
                ) { Text("Share 30 days") }
            }
        }

        // ---- Privacy & Compatibility Footer ----
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(colorScheme.surfaceContainerLow)
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = "100% private & offline",
                style = MaterialTheme.typography.labelLarge,
                color = colorScheme.onSurface,
            )
            Text(
                text = "All logs stay on your device or in the backup folder you choose. No account, no ads, and no Play Services required — works across Android 8.0+ phones, foldables, and tablets.",
                style = MaterialTheme.typography.bodyMedium,
                color = colorScheme.onSurfaceVariant,
            )
            TextButton(
                onClick = {
                    val intent = android.content.Intent(
                        android.content.Intent.ACTION_VIEW,
                        android.net.Uri.parse("https://github.com/FrOd94/baby-tracker-new-born-log/releases/latest"),
                    )
                    runCatching { context.startActivity(intent) }
                },
            ) {
                Text("Check releases on GitHub (opens browser)")
            }
        }

        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun SettingsSectionCard(
    title: String,
    content: @Composable () -> Unit,
) {
    val colorScheme = MaterialTheme.colorScheme
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(colorScheme.surface)
            .border(1.dp, colorScheme.outlineVariant, RoundedCornerShape(22.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            color = colorScheme.primary,
        )
        content()
    }
}

@Composable
fun ImportBackupDialog(
    pending: PendingImport,
    onConfirm: (ImportMode) -> Unit,
    onDismiss: () -> Unit,
) {
    val p = pending.payload
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Restore backup?") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Source: ${pending.sourceLabel}", style = MaterialTheme.typography.bodyMedium)
                Text(
                    "Found ${p.feeds.size} feeds, ${p.diapers.size} diapers, and ${p.sleepSessions.size} sleep sessions.",
                    style = MaterialTheme.typography.bodyLarge,
                )
                Text(
                    "Merge keeps your current entries and skips duplicates. Replace clears existing logs first.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
        confirmButton = {
            Button(onClick = { onConfirm(ImportMode.MERGE) }) {
                Text("Merge")
            }
        },
        dismissButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                TextButton(onClick = onDismiss) { Text("Cancel") }
                TextButton(onClick = { onConfirm(ImportMode.REPLACE) }) {
                    Text("Replace", color = MaterialTheme.colorScheme.error)
                }
            }
        },
    )
}
