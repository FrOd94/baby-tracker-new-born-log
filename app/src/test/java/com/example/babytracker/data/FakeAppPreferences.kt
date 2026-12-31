package com.example.babytracker.data

import com.example.babytracker.data.local.BreastSide
import com.example.babytracker.data.local.FeedType
import com.example.babytracker.data.prefs.ActiveBreastTimer
import com.example.babytracker.data.prefs.AppPreferences
import com.example.babytracker.data.prefs.BabyProfile
import com.example.babytracker.data.prefs.PrefsSnapshot
import com.example.babytracker.data.prefs.ThemeMode
import com.example.babytracker.domain.snapScrub
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class FakeAppPreferences : AppPreferences {

    private val _state = MutableStateFlow(PrefsSnapshot())
    override val state: StateFlow<PrefsSnapshot> = _state.asStateFlow()

    override fun setThemeMode(mode: ThemeMode) = _state.update { it.copy(themeMode = mode) }
    override fun setBabyProfile(profile: BabyProfile) = _state.update { it.copy(babyProfile = profile) }
    override fun setLastFeedType(type: FeedType) = _state.update { it.copy(lastFeedType = type) }
    override fun setLastBreastSide(side: BreastSide?) = _state.update { it.copy(lastBreastSide = side) }
    override fun setScrubValueMl(ml: Int) = _state.update { it.copy(scrubValueMl = snapScrub(ml.toFloat())) }
    override fun setActiveBreastTimer(timer: ActiveBreastTimer?) = _state.update { it.copy(activeBreastTimer = timer) }
    override fun setBackupFolder(uri: String?, label: String?) = _state.update {
        it.copy(backupFolderUri = uri, backupFolderLabel = label)
    }
    override fun setLastBackupTimestamp(timestamp: Long?) = _state.update { it.copy(lastBackupTimestamp = timestamp) }
    override fun setDismissedRestoreBanner(dismissed: Boolean) = _state.update { it.copy(dismissedRestoreBanner = dismissed) }
}
