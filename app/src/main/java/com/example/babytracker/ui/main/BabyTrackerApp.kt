package com.example.babytracker.ui.main

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.babytracker.data.backup.BackupPayload
import com.example.babytracker.domain.DayEvent
import com.example.babytracker.domain.TimeFormatting
import com.example.babytracker.ui.history.HistoryTab
import com.example.babytracker.ui.icons.NurseryIcons
import com.example.babytracker.ui.log.LogTab
import com.example.babytracker.ui.settings.ImportBackupDialog
import com.example.babytracker.ui.settings.SettingsScreen
import com.example.babytracker.ui.shared.EntryActionsSheet
import com.example.babytracker.ui.trends.TrendsTab

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BabyTrackerApp(viewModel: BabyTrackerViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val colorScheme = MaterialTheme.colorScheme

    // Universal Storage Access Framework (SAF) launchers — work on every Android 8.0+ OEM.
    val folderPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree(),
    ) { uri ->
        if (uri != null) viewModel.onBackupFolderSelected(uri)
    }

    val exportJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json"),
    ) { uri ->
        if (uri != null) viewModel.onExportToDocument(uri)
    }

    val importJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) viewModel.onImportDocumentSelected(uri)
    }

    LaunchedEffect(Unit) {
        while (true) {
            viewModel.onTick()
            kotlinx.coroutines.delay(1_000L)
        }
    }

    LaunchedEffect(Unit) {
        viewModel.undoSnackbarEvents.collect { event ->
            val result = snackbarHostState.showSnackbar(
                message = event.message,
                actionLabel = event.actionLabel,
                duration = if (event.onUndo != null) SnackbarDuration.Long else SnackbarDuration.Short,
            )
            if (result == SnackbarResult.ActionPerformed) event.onUndo?.invoke()
        }
    }

    BackHandler(enabled = uiState.showSettings) {
        viewModel.onCloseSettings()
    }

    Scaffold(
        containerColor = colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = colorScheme.background,
                    titleContentColor = colorScheme.onBackground,
                ),
                navigationIcon = {
                    if (uiState.showSettings) {
                        IconButton(onClick = viewModel::onCloseSettings) {
                            Icon(NurseryIcons.ArrowBack, contentDescription = "Back")
                        }
                    }
                },
                title = {
                    if (uiState.showSettings) {
                        Text(
                            text = "Settings",
                            style = MaterialTheme.typography.titleLarge,
                        )
                    } else {
                        val ageLabel = TimeFormatting.formatBabyAge(uiState.babyProfile.birthDateEpochDay)
                        val titleText = uiState.babyProfile.name.ifBlank { "Newborn Log" }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = NurseryIcons.Baby,
                                    contentDescription = null,
                                    tint = colorScheme.primary,
                                    modifier = Modifier.size(19.dp),
                                )
                            }
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = titleText,
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                    maxLines = 1,
                                )
                                if (ageLabel != null) {
                                    Text(
                                        text = ageLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                },
                actions = {
                    if (!uiState.showSettings) {
                        IconButton(onClick = viewModel::onOpenSettings) {
                            Icon(
                                imageVector = NurseryIcons.Settings,
                                contentDescription = "Settings",
                                tint = colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                },
            )
        },
        bottomBar = {
            if (!uiState.showSettings) {
                NavigationBar(
                    containerColor = colorScheme.surfaceContainerLow,
                    tonalElevation = 0.dp,
                ) {
                    val itemColors = NavigationBarItemDefaults.colors(
                        selectedIconColor = colorScheme.onPrimaryContainer,
                        selectedTextColor = colorScheme.onSurface,
                        indicatorColor = colorScheme.primaryContainer,
                        unselectedIconColor = colorScheme.onSurfaceVariant,
                        unselectedTextColor = colorScheme.onSurfaceVariant,
                    )
                    NavigationBarItem(
                        selected = uiState.selectedTab == Tab.LOG,
                        onClick = { viewModel.onTabChange(Tab.LOG) },
                        icon = { Icon(NurseryIcons.LogTab, contentDescription = null, modifier = Modifier.size(22.dp)) },
                        label = { Text("Log") },
                        colors = itemColors,
                    )
                    NavigationBarItem(
                        selected = uiState.selectedTab == Tab.HISTORY,
                        onClick = { viewModel.onTabChange(Tab.HISTORY) },
                        icon = { Icon(NurseryIcons.HistoryTab, contentDescription = null, modifier = Modifier.size(21.dp)) },
                        label = { Text("History") },
                        colors = itemColors,
                    )
                    NavigationBarItem(
                        selected = uiState.selectedTab == Tab.TRENDS,
                        onClick = { viewModel.onTabChange(Tab.TRENDS) },
                        icon = { Icon(NurseryIcons.TrendsTab, contentDescription = null, modifier = Modifier.size(22.dp)) },
                        label = { Text("Trends") },
                        colors = itemColors,
                    )
                }
            }
        },
    ) { innerPadding ->
        // Responsive centered container so tablets, foldables, and landscape phones look crisp.
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 640.dp),
            ) {
                if (uiState.showSettings) {
                    SettingsScreen(
                        babyProfile = uiState.babyProfile,
                        themeMode = uiState.themeMode,
                        backupFolderUri = uiState.backupFolderUri,
                        backupFolderLabel = uiState.backupFolderLabel,
                        lastBackupTimestamp = uiState.lastBackupTimestamp,
                        isBackupBusy = uiState.isBackupBusy,
                        onSaveProfile = viewModel::onBabyProfileChange,
                        onThemeModeChange = viewModel::onThemeModeChange,
                        onPickBackupFolder = { folderPickerLauncher.launch(null) },
                        onBackupNow = viewModel::onBackupNowToFolder,
                        onRestoreFromFolder = viewModel::onRestoreFromFolder,
                        onDisconnectFolder = viewModel::onDisconnectBackupFolder,
                        onExportJson = { exportJsonLauncher.launch(BackupPayload.BACKUP_FILENAME) },
                        onImportJson = {
                            importJsonLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
                        },
                        onBuildShareSummary = viewModel::buildPediatricianSummary,
                    )
                } else {
                    when (uiState.selectedTab) {
                        Tab.LOG -> LogTab(
                            todaySummary = uiState.todaySummary,
                            selectedFeedType = uiState.selectedFeedType,
                            scrubValueMl = uiState.scrubValueMl,
                            lastBreastSide = uiState.lastBreastSide,
                            activeBreastTimer = uiState.activeBreastTimer,
                            activeSleepSession = uiState.activeSleepSession,
                            lastFeedTimestamp = uiState.lastFeedTimestamp,
                            lastDiaperTimestamp = uiState.lastDiaperTimestamp,
                            lastSleepEndTimestamp = uiState.lastSleepEndTimestamp,
                            nowMillis = uiState.nowMillis,
                            showRestoreBanner = uiState.showRestoreBanner,
                            onOpenRestore = {
                                importJsonLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
                            },
                            onDismissRestoreBanner = viewModel::onDismissRestoreBanner,
                            onSelectFeedType = viewModel::onSelectFeedType,
                            onScrubDrag = viewModel::onScrubDrag,
                            onTapLogMilk = { viewModel.onTapLogMilk(uiState.scrubValueMl) },
                            onBreastSidePress = viewModel::onBreastSidePress,
                            onBreastTogglePause = viewModel::onBreastTogglePause,
                            onBreastDiscard = viewModel::onBreastDiscard,
                            onBreastSave = viewModel::onBreastSave,
                            onToggleSleep = viewModel::onToggleSleep,
                            onLogDiaper = viewModel::onLogDiaper,
                        )
                        Tab.HISTORY -> HistoryTab(
                            days = uiState.historyDays,
                            filter = uiState.historyFilter,
                            nowMillis = uiState.nowMillis,
                            onFilterChange = viewModel::onHistoryFilterChange,
                            onEntryTap = { event ->
                                viewModel.onEntryTap(
                                    when (event) {
                                        is DayEvent.Feed -> SheetTarget.Feed(event.entry)
                                        is DayEvent.Diaper -> SheetTarget.Diaper(event.entry)
                                        is DayEvent.Sleep -> SheetTarget.Sleep(event.session)
                                    },
                                )
                            },
                        )
                        Tab.TRENDS -> TrendsTab(
                            selectedMetric = uiState.selectedTrendMetric,
                            series = uiState.trendSeries,
                            onMetricChange = viewModel::onTrendMetricChange,
                        )
                    }
                }
            }
        }
    }

    uiState.sheetTarget?.let { target ->
        EntryActionsSheet(
            target = target,
            onSaveFeed = viewModel::onSaveFeedEdit,
            onSaveDiaper = viewModel::onSaveDiaperEdit,
            onSaveSleep = viewModel::onSaveSleepEdit,
            onDelete = viewModel::onDeleteFromSheet,
            onDismiss = viewModel::onDismissSheet,
        )
    }

    uiState.pendingImport?.let { pending ->
        ImportBackupDialog(
            pending = pending,
            onConfirm = viewModel::onConfirmImport,
            onDismiss = viewModel::onDismissPendingImport,
        )
    }
}
