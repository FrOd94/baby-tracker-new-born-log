package com.example.babytracker.data.prefs

import android.content.Context
import android.content.SharedPreferences
import com.example.babytracker.data.local.BreastSide
import com.example.babytracker.data.local.FeedType
import com.example.babytracker.domain.SCRUB_DEFAULT_ML
import com.example.babytracker.domain.snapScrub
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject
import javax.inject.Singleton

enum class ThemeMode(val label: String) {
    SYSTEM("System"),
    LIGHT("Light"),
    DARK("Dark");

    companion object {
        fun fromStored(value: String?): ThemeMode =
            entries.firstOrNull { it.name.equals(value, ignoreCase = true) } ?: SYSTEM
    }
}

data class BabyProfile(
    val name: String = "",
    val birthDateEpochDay: Long? = null,
)

/**
 * Persisted state of an active breastfeeding timer so closing the app or
 * rebooting the phone mid-feed never loses elapsed L/R nursing seconds.
 */
data class ActiveBreastTimer(
    val startedAtMillis: Long,
    val activeSide: BreastSide,
    val leftBaseSeconds: Int,
    val rightBaseSeconds: Int,
    /** Epoch millis when the current side started ticking; null when paused. */
    val runningSinceMillis: Long?,
) {
    val isRunning: Boolean get() = runningSinceMillis != null

    fun currentLeftSeconds(nowMillis: Long = System.currentTimeMillis()): Int {
        val extra = if (runningSinceMillis != null && activeSide == BreastSide.LEFT) {
            ((nowMillis - runningSinceMillis) / 1000L).toInt().coerceAtLeast(0)
        } else 0
        return leftBaseSeconds + extra
    }

    fun currentRightSeconds(nowMillis: Long = System.currentTimeMillis()): Int {
        val extra = if (runningSinceMillis != null && activeSide == BreastSide.RIGHT) {
            ((nowMillis - runningSinceMillis) / 1000L).toInt().coerceAtLeast(0)
        } else 0
        return rightBaseSeconds + extra
    }

    fun totalSeconds(nowMillis: Long = System.currentTimeMillis()): Int =
        currentLeftSeconds(nowMillis) + currentRightSeconds(nowMillis)
}

data class PrefsSnapshot(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val babyProfile: BabyProfile = BabyProfile(),
    val lastFeedType: FeedType = FeedType.FORMULA,
    val lastBreastSide: BreastSide? = null,
    val scrubValueMl: Int = SCRUB_DEFAULT_ML,
    val activeBreastTimer: ActiveBreastTimer? = null,
    val backupFolderUri: String? = null,
    val backupFolderLabel: String? = null,
    val lastBackupTimestamp: Long? = null,
    val dismissedRestoreBanner: Boolean = false,
)

interface AppPreferences {
    val state: StateFlow<PrefsSnapshot>

    fun setThemeMode(mode: ThemeMode)
    fun setBabyProfile(profile: BabyProfile)
    fun setLastFeedType(type: FeedType)
    fun setLastBreastSide(side: BreastSide?)
    fun setScrubValueMl(ml: Int)
    fun setActiveBreastTimer(timer: ActiveBreastTimer?)
    fun setBackupFolder(uri: String?, label: String?)
    fun setLastBackupTimestamp(timestamp: Long?)
    fun setDismissedRestoreBanner(dismissed: Boolean)
}

@Singleton
class SharedPrefsAppPreferences @Inject constructor(
    @ApplicationContext context: Context,
) : AppPreferences {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _state = MutableStateFlow(loadSnapshot())
    override val state: StateFlow<PrefsSnapshot> = _state.asStateFlow()

    private fun loadSnapshot(): PrefsSnapshot {
        val birthDay = if (prefs.contains(KEY_BIRTH_EPOCH_DAY)) {
            prefs.getLong(KEY_BIRTH_EPOCH_DAY, 0L)
        } else null

        val lastBackup = if (prefs.contains(KEY_LAST_BACKUP_TS)) {
            prefs.getLong(KEY_LAST_BACKUP_TS, 0L)
        } else null

        val activeTimer = if (prefs.getBoolean(KEY_BREAST_ACTIVE, false)) {
            val runningSince = if (prefs.contains(KEY_BREAST_RUNNING_SINCE)) {
                prefs.getLong(KEY_BREAST_RUNNING_SINCE, 0L)
            } else null
            ActiveBreastTimer(
                startedAtMillis = prefs.getLong(KEY_BREAST_STARTED_AT, System.currentTimeMillis()),
                activeSide = BreastSide.fromStored(prefs.getString(KEY_BREAST_ACTIVE_SIDE, null))
                    ?: BreastSide.LEFT,
                leftBaseSeconds = prefs.getInt(KEY_BREAST_LEFT_SEC, 0).coerceAtLeast(0),
                rightBaseSeconds = prefs.getInt(KEY_BREAST_RIGHT_SEC, 0).coerceAtLeast(0),
                runningSinceMillis = runningSince,
            )
        } else null

        return PrefsSnapshot(
            themeMode = ThemeMode.fromStored(prefs.getString(KEY_THEME_MODE, null)),
            babyProfile = BabyProfile(
                name = prefs.getString(KEY_BABY_NAME, "").orEmpty(),
                birthDateEpochDay = birthDay,
            ),
            lastFeedType = FeedType.fromStored(prefs.getString(KEY_LAST_FEED_TYPE, null)),
            lastBreastSide = BreastSide.fromStored(prefs.getString(KEY_LAST_BREAST_SIDE, null)),
            scrubValueMl = snapScrub(prefs.getInt(KEY_SCRUB_ML, SCRUB_DEFAULT_ML).toFloat()),
            activeBreastTimer = activeTimer,
            backupFolderUri = prefs.getString(KEY_BACKUP_URI, null),
            backupFolderLabel = prefs.getString(KEY_BACKUP_LABEL, null),
            lastBackupTimestamp = lastBackup,
            dismissedRestoreBanner = prefs.getBoolean(KEY_DISMISSED_RESTORE, false),
        )
    }

    override fun setThemeMode(mode: ThemeMode) {
        prefs.edit().putString(KEY_THEME_MODE, mode.name).apply()
        _state.update { it.copy(themeMode = mode) }
    }

    override fun setBabyProfile(profile: BabyProfile) {
        prefs.edit().apply {
            putString(KEY_BABY_NAME, profile.name.trim())
            if (profile.birthDateEpochDay != null) {
                putLong(KEY_BIRTH_EPOCH_DAY, profile.birthDateEpochDay)
            } else {
                remove(KEY_BIRTH_EPOCH_DAY)
            }
        }.apply()
        _state.update { it.copy(babyProfile = profile.copy(name = profile.name.trim())) }
    }

    override fun setLastFeedType(type: FeedType) {
        prefs.edit().putString(KEY_LAST_FEED_TYPE, type.name).apply()
        _state.update { it.copy(lastFeedType = type) }
    }

    override fun setLastBreastSide(side: BreastSide?) {
        prefs.edit().apply {
            if (side != null) putString(KEY_LAST_BREAST_SIDE, side.name)
            else remove(KEY_LAST_BREAST_SIDE)
        }.apply()
        _state.update { it.copy(lastBreastSide = side) }
    }

    override fun setScrubValueMl(ml: Int) {
        val snapped = snapScrub(ml.toFloat())
        prefs.edit().putInt(KEY_SCRUB_ML, snapped).apply()
        _state.update { it.copy(scrubValueMl = snapped) }
    }

    override fun setActiveBreastTimer(timer: ActiveBreastTimer?) {
        prefs.edit().apply {
            if (timer == null) {
                putBoolean(KEY_BREAST_ACTIVE, false)
                remove(KEY_BREAST_STARTED_AT)
                remove(KEY_BREAST_ACTIVE_SIDE)
                remove(KEY_BREAST_LEFT_SEC)
                remove(KEY_BREAST_RIGHT_SEC)
                remove(KEY_BREAST_RUNNING_SINCE)
            } else {
                putBoolean(KEY_BREAST_ACTIVE, true)
                putLong(KEY_BREAST_STARTED_AT, timer.startedAtMillis)
                putString(KEY_BREAST_ACTIVE_SIDE, timer.activeSide.name)
                putInt(KEY_BREAST_LEFT_SEC, timer.leftBaseSeconds)
                putInt(KEY_BREAST_RIGHT_SEC, timer.rightBaseSeconds)
                if (timer.runningSinceMillis != null) {
                    putLong(KEY_BREAST_RUNNING_SINCE, timer.runningSinceMillis)
                } else {
                    remove(KEY_BREAST_RUNNING_SINCE)
                }
            }
        }.apply()
        _state.update { it.copy(activeBreastTimer = timer) }
    }

    override fun setBackupFolder(uri: String?, label: String?) {
        prefs.edit().apply {
            if (uri != null) putString(KEY_BACKUP_URI, uri) else remove(KEY_BACKUP_URI)
            if (label != null) putString(KEY_BACKUP_LABEL, label) else remove(KEY_BACKUP_LABEL)
        }.apply()
        _state.update { it.copy(backupFolderUri = uri, backupFolderLabel = label) }
    }

    override fun setLastBackupTimestamp(timestamp: Long?) {
        prefs.edit().apply {
            if (timestamp != null) putLong(KEY_LAST_BACKUP_TS, timestamp)
            else remove(KEY_LAST_BACKUP_TS)
        }.apply()
        _state.update { it.copy(lastBackupTimestamp = timestamp) }
    }

    override fun setDismissedRestoreBanner(dismissed: Boolean) {
        prefs.edit().putBoolean(KEY_DISMISSED_RESTORE, dismissed).apply()
        _state.update { it.copy(dismissedRestoreBanner = dismissed) }
    }

    companion object {
        const val PREFS_NAME = "newborn_log_prefs"

        private const val KEY_THEME_MODE = "theme_mode"
        private const val KEY_BABY_NAME = "baby_name"
        private const val KEY_BIRTH_EPOCH_DAY = "baby_birth_epoch_day"
        private const val KEY_LAST_FEED_TYPE = "last_feed_type"
        private const val KEY_LAST_BREAST_SIDE = "last_breast_side"
        private const val KEY_SCRUB_ML = "scrub_value_ml"
        private const val KEY_BREAST_ACTIVE = "breast_active"
        private const val KEY_BREAST_STARTED_AT = "breast_started_at"
        private const val KEY_BREAST_ACTIVE_SIDE = "breast_active_side"
        private const val KEY_BREAST_LEFT_SEC = "breast_left_sec"
        private const val KEY_BREAST_RIGHT_SEC = "breast_right_sec"
        private const val KEY_BREAST_RUNNING_SINCE = "breast_running_since"
        private const val KEY_BACKUP_URI = "backup_folder_uri"
        private const val KEY_BACKUP_LABEL = "backup_folder_label"
        private const val KEY_LAST_BACKUP_TS = "last_backup_ts"
        private const val KEY_DISMISSED_RESTORE = "dismissed_restore_banner"
    }
}
