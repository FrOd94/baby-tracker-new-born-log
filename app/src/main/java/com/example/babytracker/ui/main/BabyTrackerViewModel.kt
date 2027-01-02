package com.example.babytracker.ui.main

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.babytracker.data.BabyRepository
import com.example.babytracker.data.backup.BackupManager
import com.example.babytracker.data.backup.BackupPayload
import com.example.babytracker.data.backup.ImportMode
import com.example.babytracker.data.local.BreastSide
import com.example.babytracker.data.local.DiaperEntry
import com.example.babytracker.data.local.DiaperType
import com.example.babytracker.data.local.FeedEntry
import com.example.babytracker.data.local.FeedType
import com.example.babytracker.data.local.SleepSession
import com.example.babytracker.data.prefs.ActiveBreastTimer
import com.example.babytracker.data.prefs.AppPreferences
import com.example.babytracker.data.prefs.BabyProfile
import com.example.babytracker.data.prefs.ThemeMode
import com.example.babytracker.domain.DayGroup
import com.example.babytracker.domain.DayGrouping
import com.example.babytracker.domain.DaySummary
import com.example.babytracker.domain.HistoryFilter
import com.example.babytracker.domain.SCRUB_DEFAULT_ML
import com.example.babytracker.domain.TrendMetric
import com.example.babytracker.domain.TrendSeries
import com.example.babytracker.domain.TrendsCalculator
import com.example.babytracker.domain.snapScrub
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

enum class Tab { LOG, HISTORY, TRENDS }

sealed interface SheetTarget {
    data class Feed(val entry: FeedEntry) : SheetTarget
    data class Diaper(val entry: DiaperEntry) : SheetTarget
    data class Sleep(val session: SleepSession) : SheetTarget
}

data class PendingImport(
    val payload: BackupPayload,
    val sourceLabel: String,
)

data class UndoSnackbar(
    val message: String,
    val actionLabel: String? = "Undo",
    val onUndo: (suspend () -> Unit)? = null,
)

data class BabyUiState(
    val selectedTab: Tab = Tab.LOG,
    val showSettings: Boolean = false,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val babyProfile: BabyProfile = BabyProfile(),
    val selectedFeedType: FeedType = FeedType.FORMULA,
    val lastBreastSide: BreastSide? = null,
    val scrubValueMl: Int = SCRUB_DEFAULT_ML,
    val activeBreastTimer: ActiveBreastTimer? = null,
    val activeSleepSession: SleepSession? = null,
    val lastFeedTimestamp: Long? = null,
    val lastDiaperTimestamp: Long? = null,
    val lastSleepEndTimestamp: Long? = null,
    val nowMillis: Long = System.currentTimeMillis(),
    val todaySummary: DaySummary = DaySummary.Empty,
    val historyFilter: HistoryFilter = HistoryFilter.ALL,
    val historyDays: List<DayGroup> = emptyList(),
    val selectedTrendMetric: TrendMetric = TrendMetric.MILK_ML,
    val trendSeries: TrendSeries = TrendSeries(
        metric = TrendMetric.MILK_ML,
        points = emptyList(),
        dailyAverage = 0f,
        total = 0f,
        maxValue = 0f,
    ),
    val hasAnyData: Boolean = false,
    val showRestoreBanner: Boolean = false,
    val backupFolderUri: String? = null,
    val backupFolderLabel: String? = null,
    val lastBackupTimestamp: Long? = null,
    val isBackupBusy: Boolean = false,
    val pendingImport: PendingImport? = null,
    val sheetTarget: SheetTarget? = null,
)

@HiltViewModel
class BabyTrackerViewModel @Inject constructor(
    private val repository: BabyRepository,
    private val appPreferences: AppPreferences,
    private val backupManager: BackupManager? = null,
) : ViewModel() {

    private val _uiState = MutableStateFlow(BabyUiState())
    val uiState: StateFlow<BabyUiState> = _uiState.asStateFlow()

    private val undoSnackbars = Channel<UndoSnackbar>(Channel.BUFFERED)
    val undoSnackbarEvents = undoSnackbars.receiveAsFlow()

    private val feeds = MutableStateFlow<List<FeedEntry>>(emptyList())
    private val diapers = MutableStateFlow<List<DiaperEntry>>(emptyList())
    private val sleepSessions = MutableStateFlow<List<SleepSession>>(emptyList())
    private val historyFilter = MutableStateFlow(HistoryFilter.ALL)
    private val trendMetric = MutableStateFlow(TrendMetric.MILK_ML)
    private val nowTicker = MutableStateFlow(System.currentTimeMillis())

    init {
        viewModelScope.launch {
            combine(
                repository.observeFeeds(),
                repository.observeDiapers(),
                repository.observeSleepSessions(),
                appPreferences.state,
                historyFilter,
            ) { f, d, s, prefs, filter ->
                CombinedData(f, d, s, prefs, filter)
            }.combine(trendMetric) { data, metric ->
                data to metric
            }.combine(nowTicker) { (data, metric), now ->
                feeds.value = data.feeds
                diapers.value = data.diapers
                sleepSessions.value = data.sleepSessions
                buildUiState(data, metric, now)
            }.collect { next ->
                _uiState.value = next
            }
        }
    }

    /** Called once per second while the UI is in the foreground (zero background battery drain). */
    fun onTick(nowMillis: Long = System.currentTimeMillis()) {
        nowTicker.value = nowMillis
    }

    private fun buildUiState(
        data: CombinedData,
        metric: TrendMetric,
        nowMillis: Long,
    ): BabyUiState {
        val current = _uiState.value
        val today = LocalDate.now()
        val hasAny = data.feeds.isNotEmpty() ||
            data.diapers.isNotEmpty() ||
            data.sleepSessions.isNotEmpty()
        val activeSleep = data.sleepSessions.firstOrNull { it.isActive }
        val lastCompletedSleep = data.sleepSessions
            .filter { !it.isActive }
            .maxByOrNull { it.endTimestamp ?: 0L }

        return current.copy(
            themeMode = data.prefs.themeMode,
            babyProfile = data.prefs.babyProfile,
            selectedFeedType = data.prefs.lastFeedType,
            lastBreastSide = data.prefs.lastBreastSide,
            scrubValueMl = data.prefs.scrubValueMl,
            activeBreastTimer = data.prefs.activeBreastTimer,
            activeSleepSession = activeSleep,
            lastFeedTimestamp = data.feeds.maxOfOrNull { it.timestamp },
            lastDiaperTimestamp = data.diapers.maxOfOrNull { it.timestamp },
            lastSleepEndTimestamp = lastCompletedSleep?.endTimestamp,
            nowMillis = nowMillis,
            todaySummary = DayGrouping.summarize(
                today,
                data.feeds,
                data.diapers,
                data.sleepSessions,
                nowMillis,
            ),
            historyFilter = data.filter,
            historyDays = DayGrouping.groupByDay(
                data.feeds,
                data.diapers,
                data.sleepSessions,
                data.filter,
                nowMillis,
            ),
            selectedTrendMetric = metric,
            trendSeries = TrendsCalculator.buildSevenDaySeries(
                metric,
                today,
                data.feeds,
                data.diapers,
                data.sleepSessions,
                nowMillis,
            ),
            hasAnyData = hasAny,
            showRestoreBanner = !hasAny && !data.prefs.dismissedRestoreBanner,
            backupFolderUri = data.prefs.backupFolderUri,
            backupFolderLabel = data.prefs.backupFolderLabel,
            lastBackupTimestamp = data.prefs.lastBackupTimestamp,
        )
    }

    // ---- Navigation ----

    fun onTabChange(tab: Tab) = _uiState.update { it.copy(selectedTab = tab, showSettings = false) }
    fun onOpenSettings() = _uiState.update { it.copy(showSettings = true) }
    fun onCloseSettings() = _uiState.update { it.copy(showSettings = false) }
    fun onHistoryFilterChange(filter: HistoryFilter) { historyFilter.value = filter }
    fun onTrendMetricChange(metric: TrendMetric) { trendMetric.value = metric }
    fun onDismissRestoreBanner() = appPreferences.setDismissedRestoreBanner(true)

    // ---- Preferences ----

    fun onThemeModeChange(mode: ThemeMode) = appPreferences.setThemeMode(mode)
    fun onBabyProfileChange(name: String, birthDateEpochDay: Long?) {
        appPreferences.setBabyProfile(BabyProfile(name = name, birthDateEpochDay = birthDateEpochDay))
        backupManager?.scheduleAutoBackup()
    }

    // ---- Bottle / Formula / Pumped logging ----

    fun onSelectFeedType(type: FeedType) = appPreferences.setLastFeedType(type)

    fun onScrubDrag(deltaMl: Float) {
        val next = snapScrub(_uiState.value.scrubValueMl + deltaMl)
        appPreferences.setScrubValueMl(next)
    }

    fun onTapLogMilk(amountMl: Int) {
        val feedType = _uiState.value.selectedFeedType.let {
            if (it.usesVolume) it else FeedType.FORMULA
        }
        viewModelScope.launch {
            val id = repository.logFeed(amountMl, feedType)
            undoSnackbars.send(
                UndoSnackbar("Logged $amountMl ml · ${feedType.label}") {
                    repository.deleteFeed(id)
                },
            )
        }
    }

    // ---- Breastfeeding L/R timer ----

    fun onBreastSidePress(side: BreastSide) {
        val now = System.currentTimeMillis()
        val existing = appPreferences.state.value.activeBreastTimer
        val updated = when {
            existing == null -> ActiveBreastTimer(
                startedAtMillis = now,
                activeSide = side,
                leftBaseSeconds = 0,
                rightBaseSeconds = 0,
                runningSinceMillis = now,
            )
            existing.activeSide == side && existing.isRunning -> {
                // Tapping the active running side pauses it cleanly.
                existing.copy(
                    leftBaseSeconds = existing.currentLeftSeconds(now),
                    rightBaseSeconds = existing.currentRightSeconds(now),
                    runningSinceMillis = null,
                )
            }
            else -> {
                // Switch sides (or resume paused side) without losing accumulated seconds.
                ActiveBreastTimer(
                    startedAtMillis = existing.startedAtMillis,
                    activeSide = side,
                    leftBaseSeconds = existing.currentLeftSeconds(now),
                    rightBaseSeconds = existing.currentRightSeconds(now),
                    runningSinceMillis = now,
                )
            }
        }
        appPreferences.setActiveBreastTimer(updated)
        nowTicker.value = now
    }

    fun onBreastTogglePause() {
        val now = System.currentTimeMillis()
        val existing = appPreferences.state.value.activeBreastTimer ?: return
        val updated = if (existing.isRunning) {
            existing.copy(
                leftBaseSeconds = existing.currentLeftSeconds(now),
                rightBaseSeconds = existing.currentRightSeconds(now),
                runningSinceMillis = null,
            )
        } else {
            existing.copy(runningSinceMillis = now)
        }
        appPreferences.setActiveBreastTimer(updated)
        nowTicker.value = now
    }

    fun onBreastDiscard() = appPreferences.setActiveBreastTimer(null)

    fun onBreastSave() {
        val now = System.currentTimeMillis()
        val timer = appPreferences.state.value.activeBreastTimer ?: return
        val left = timer.currentLeftSeconds(now)
        val right = timer.currentRightSeconds(now)
        val total = left + right
        if (total <= 0) {
            appPreferences.setActiveBreastTimer(null)
            return
        }
        val lastSide = timer.activeSide
        appPreferences.setActiveBreastTimer(null)
        appPreferences.setLastBreastSide(lastSide)
        viewModelScope.launch {
            val id = repository.logBreastFeed(
                startedAtMillis = timer.startedAtMillis,
                leftSeconds = left,
                rightSeconds = right,
                lastSide = lastSide,
            )
            val mins = ((total + 30) / 60).coerceAtLeast(1)
            undoSnackbars.send(
                UndoSnackbar("Logged $mins min nursing (${lastSide.shortLabel})") {
                    repository.deleteFeed(id)
                },
            )
        }
    }

    // ---- Diapers ----

    fun onLogDiaper(type: DiaperType, label: String) {
        viewModelScope.launch {
            val id = repository.logDiaper(type)
            undoSnackbars.send(
                UndoSnackbar("Logged $label diaper") {
                    repository.deleteDiaper(id)
                },
            )
        }
    }

    // ---- Sleep timer ----

    fun onToggleSleep() {
        val now = System.currentTimeMillis()
        val active = _uiState.value.activeSleepSession
        viewModelScope.launch {
            if (active == null) {
                repository.startSleep(now)
                undoSnackbars.send(UndoSnackbar("Sleep timer started", actionLabel = null))
            } else {
                repository.stopSleep(active.id, now)
                undoSnackbars.send(
                    UndoSnackbar("Sleep session saved") {
                        repository.updateSleep(active.copy(endTimestamp = null))
                    },
                )
            }
            nowTicker.value = now
        }
    }

    // ---- Edit / Delete sheet ----

    fun onEntryTap(target: SheetTarget) = _uiState.update { it.copy(sheetTarget = target) }
    fun onDismissSheet() = _uiState.update { it.copy(sheetTarget = null) }

    fun onSaveFeedEdit(updated: FeedEntry) {
        viewModelScope.launch {
            repository.updateFeed(updated)
            _uiState.update { it.copy(sheetTarget = null) }
        }
    }

    fun onSaveDiaperEdit(updated: DiaperEntry) {
        viewModelScope.launch {
            repository.updateDiaper(updated)
            _uiState.update { it.copy(sheetTarget = null) }
        }
    }

    fun onSaveSleepEdit(updated: SleepSession) {
        viewModelScope.launch {
            repository.updateSleep(updated)
            _uiState.update { it.copy(sheetTarget = null) }
        }
    }

    fun onDeleteFromSheet() {
        val target = _uiState.value.sheetTarget ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(sheetTarget = null) }
            when (target) {
                is SheetTarget.Feed -> {
                    val removed = repository.deleteFeed(target.entry.id)
                    if (removed != null) {
                        undoSnackbars.send(
                            UndoSnackbar("Feeding deleted") { repository.restoreFeed(removed) },
                        )
                    }
                }
                is SheetTarget.Diaper -> {
                    val removed = repository.deleteDiaper(target.entry.id)
                    if (removed != null) {
                        undoSnackbars.send(
                            UndoSnackbar("Diaper change deleted") { repository.restoreDiaper(removed) },
                        )
                    }
                }
                is SheetTarget.Sleep -> {
                    val removed = repository.deleteSleep(target.session.id)
                    if (removed != null) {
                        undoSnackbars.send(
                            UndoSnackbar("Sleep session deleted") { repository.restoreSleep(removed) },
                        )
                    }
                }
            }
        }
    }

    // ---- Backup & Restore (SAF + JSON) ----

    fun onBackupFolderSelected(treeUri: Uri) {
        val manager = backupManager ?: return
        val result = manager.persistFolderSelection(treeUri)
        viewModelScope.launch {
            result.onSuccess { label ->
                _uiState.update { it.copy(isBackupBusy = true) }
                val writeResult = manager.backupNowToFolder()
                _uiState.update { it.copy(isBackupBusy = false) }
                val msg = if (writeResult.isSuccess) {
                    "Auto-backup enabled in $label"
                } else {
                    "Folder saved, backup failed: ${writeResult.exceptionOrNull()?.message}"
                }
                undoSnackbars.send(UndoSnackbar(msg, actionLabel = null))
            }.onFailure { err ->
                undoSnackbars.send(
                    UndoSnackbar(err.message ?: "Could not use selected folder", actionLabel = null),
                )
            }
        }
    }

    fun onDisconnectBackupFolder() {
        backupManager?.clearFolderSelection()
        viewModelScope.launch {
            undoSnackbars.send(UndoSnackbar("Auto-backup folder disconnected", actionLabel = null))
        }
    }

    fun onBackupNowToFolder() {
        val manager = backupManager ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isBackupBusy = true) }
            val result = manager.backupNowToFolder()
            _uiState.update { it.copy(isBackupBusy = false) }
            val msg = if (result.isSuccess) "Backup saved to folder"
            else result.exceptionOrNull()?.message ?: "Backup failed"
            undoSnackbars.send(UndoSnackbar(msg, actionLabel = null))
        }
    }

    fun onRestoreFromFolder() {
        val manager = backupManager ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isBackupBusy = true) }
            val result = manager.readPayloadFromFolder()
            _uiState.update { it.copy(isBackupBusy = false) }
            result.onSuccess { payload ->
                _uiState.update {
                    it.copy(
                        pendingImport = PendingImport(
                            payload = payload,
                            sourceLabel = appPreferences.state.value.backupFolderLabel ?: "Backup folder",
                        ),
                    )
                }
            }.onFailure { err ->
                undoSnackbars.send(
                    UndoSnackbar(err.message ?: "Could not read backup folder", actionLabel = null),
                )
            }
        }
    }

    fun onExportToDocument(uri: Uri) {
        val manager = backupManager ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isBackupBusy = true) }
            val result = manager.exportToDocument(uri)
            _uiState.update { it.copy(isBackupBusy = false) }
            val msg = if (result.isSuccess) "Backup exported"
            else result.exceptionOrNull()?.message ?: "Export failed"
            undoSnackbars.send(UndoSnackbar(msg, actionLabel = null))
        }
    }

    fun onImportDocumentSelected(uri: Uri) {
        val manager = backupManager ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isBackupBusy = true) }
            val result = manager.readPayloadFromDocument(uri)
            _uiState.update { it.copy(isBackupBusy = false) }
            result.onSuccess { payload ->
                _uiState.update {
                    it.copy(pendingImport = PendingImport(payload, "Selected JSON file"))
                }
            }.onFailure { err ->
                undoSnackbars.send(
                    UndoSnackbar(err.message ?: "Invalid backup file", actionLabel = null),
                )
            }
        }
    }

    fun onDismissPendingImport() = _uiState.update { it.copy(pendingImport = null) }

    fun onConfirmImport(mode: ImportMode) {
        val manager = backupManager ?: return
        val pending = _uiState.value.pendingImport ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(pendingImport = null, isBackupBusy = true) }
            val result = manager.applyPayload(pending.payload, mode)
            _uiState.update { it.copy(isBackupBusy = false) }
            val message = when (mode) {
                ImportMode.REPLACE -> "Restored ${result.totalAdded} entries"
                ImportMode.MERGE -> "Merged ${result.totalAdded} new entries"
            }
            undoSnackbars.send(UndoSnackbar(message, actionLabel = null))
        }
    }

    fun buildPediatricianSummary(days: Int): String =
        com.example.babytracker.domain.PediatricianSummaryExporter.buildTextSummary(
            days = days,
            today = LocalDate.now(),
            babyProfile = _uiState.value.babyProfile,
            feeds = feeds.value,
            diapers = diapers.value,
            sleepSessions = sleepSessions.value,
        )

    private data class CombinedData(
        val feeds: List<FeedEntry>,
        val diapers: List<DiaperEntry>,
        val sleepSessions: List<SleepSession>,
        val prefs: com.example.babytracker.data.prefs.PrefsSnapshot,
        val filter: HistoryFilter,
    )
}
