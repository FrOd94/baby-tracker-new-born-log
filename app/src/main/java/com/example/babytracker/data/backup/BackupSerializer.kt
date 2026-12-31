package com.example.babytracker.data.backup

import com.example.babytracker.data.local.BreastSide
import com.example.babytracker.data.local.DiaperEntry
import com.example.babytracker.data.local.DiaperType
import com.example.babytracker.data.local.FeedEntry
import com.example.babytracker.data.local.FeedType
import com.example.babytracker.data.local.SleepSession
import com.example.babytracker.data.prefs.BabyProfile
import com.example.babytracker.data.prefs.ThemeMode
import com.example.babytracker.domain.SCRUB_DEFAULT_ML
import org.json.JSONArray
import org.json.JSONObject

data class BackupPreferencesData(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val lastFeedType: FeedType = FeedType.FORMULA,
    val lastBreastSide: BreastSide? = null,
    val scrubValueMl: Int = SCRUB_DEFAULT_ML,
)

data class BackupPayload(
    val formatVersion: Int = CURRENT_FORMAT_VERSION,
    val exportedAt: Long = System.currentTimeMillis(),
    val babyProfile: BabyProfile = BabyProfile(),
    val preferences: BackupPreferencesData = BackupPreferencesData(),
    val feeds: List<FeedEntry> = emptyList(),
    val diapers: List<DiaperEntry> = emptyList(),
    val sleepSessions: List<SleepSession> = emptyList(),
) {
    val totalEntries: Int get() = feeds.size + diapers.size + sleepSessions.size

    companion object {
        const val CURRENT_FORMAT_VERSION = 1
        const val BACKUP_FILENAME = "baby-tracker-backup.json"
    }
}

enum class ImportMode { MERGE, REPLACE }

data class MergeResult(
    val addedFeeds: Int,
    val addedDiapers: Int,
    val addedSleep: Int,
) {
    val totalAdded: Int get() = addedFeeds + addedDiapers + addedSleep
}

/**
 * Dependency-free JSON serializer using Android's built-in `org.json`.
 * Deduplication keys make Merge imports idempotent across repeated restores.
 */
object BackupSerializer {

    fun encode(payload: BackupPayload): String {
        val root = JSONObject().apply {
            put("app", "Newborn Log")
            put("formatVersion", payload.formatVersion)
            put("exportedAt", payload.exportedAt)

            put(
                "babyProfile",
                JSONObject().apply {
                    put("name", payload.babyProfile.name)
                    if (payload.babyProfile.birthDateEpochDay != null) {
                        put("birthDateEpochDay", payload.babyProfile.birthDateEpochDay)
                    } else {
                        put("birthDateEpochDay", JSONObject.NULL)
                    }
                },
            )

            put(
                "preferences",
                JSONObject().apply {
                    put("themeMode", payload.preferences.themeMode.name)
                    put("lastFeedType", payload.preferences.lastFeedType.name)
                    if (payload.preferences.lastBreastSide != null) {
                        put("lastBreastSide", payload.preferences.lastBreastSide.name)
                    } else {
                        put("lastBreastSide", JSONObject.NULL)
                    }
                    put("scrubValueMl", payload.preferences.scrubValueMl)
                },
            )

            put(
                "feeds",
                JSONArray().apply {
                    payload.feeds.forEach { feed ->
                        put(
                            JSONObject().apply {
                                put("timestamp", feed.timestamp)
                                put("amountMl", feed.amountMl)
                                put("feedType", feed.feedType.name)
                                put("leftSeconds", feed.leftSeconds)
                                put("rightSeconds", feed.rightSeconds)
                                put("durationSeconds", feed.durationSeconds)
                                put("lastSide", feed.lastSide ?: JSONObject.NULL)
                                put("note", feed.note ?: JSONObject.NULL)
                            },
                        )
                    }
                },
            )

            put(
                "diapers",
                JSONArray().apply {
                    payload.diapers.forEach { diaper ->
                        put(
                            JSONObject().apply {
                                put("timestamp", diaper.timestamp)
                                put("type", diaper.type.name)
                                put("note", diaper.note ?: JSONObject.NULL)
                            },
                        )
                    }
                },
            )

            put(
                "sleepSessions",
                JSONArray().apply {
                    payload.sleepSessions.forEach { sleep ->
                        put(
                            JSONObject().apply {
                                put("startTimestamp", sleep.startTimestamp)
                                put("endTimestamp", sleep.endTimestamp ?: JSONObject.NULL)
                                put("note", sleep.note ?: JSONObject.NULL)
                            },
                        )
                    }
                },
            )
        }
        return root.toString(2)
    }

    fun decode(json: String): BackupPayload {
        val root = JSONObject(json)
        val version = root.optInt("formatVersion", 1)
        val exportedAt = root.optLong("exportedAt", System.currentTimeMillis())

        val profileObj = root.optJSONObject("babyProfile")
        val babyProfile = if (profileObj != null) {
            BabyProfile(
                name = profileObj.optString("name", ""),
                birthDateEpochDay = if (profileObj.isNull("birthDateEpochDay")) null
                else profileObj.optLong("birthDateEpochDay"),
            )
        } else BabyProfile()

        val prefsObj = root.optJSONObject("preferences")
        val preferences = if (prefsObj != null) {
            BackupPreferencesData(
                themeMode = ThemeMode.fromStored(prefsObj.optString("themeMode", null)),
                lastFeedType = FeedType.fromStored(prefsObj.optString("lastFeedType", null)),
                lastBreastSide = BreastSide.fromStored(
                    if (prefsObj.isNull("lastBreastSide")) null
                    else prefsObj.optString("lastBreastSide", null),
                ),
                scrubValueMl = prefsObj.optInt("scrubValueMl", SCRUB_DEFAULT_ML),
            )
        } else BackupPreferencesData()

        val feedsArray = root.optJSONArray("feeds") ?: JSONArray()
        val feeds = buildList(feedsArray.length()) {
            for (i in 0 until feedsArray.length()) {
                val obj = feedsArray.optJSONObject(i) ?: continue
                add(
                    FeedEntry(
                        id = 0L,
                        timestamp = obj.getLong("timestamp"),
                        amountMl = obj.optInt("amountMl", 0),
                        feedType = FeedType.fromStored(obj.optString("feedType", null)),
                        leftSeconds = obj.optInt("leftSeconds", 0),
                        rightSeconds = obj.optInt("rightSeconds", 0),
                        durationSeconds = obj.optInt("durationSeconds", 0),
                        lastSide = obj.optNullableString("lastSide"),
                        note = obj.optNullableString("note"),
                    ),
                )
            }
        }

        val diapersArray = root.optJSONArray("diapers") ?: JSONArray()
        val diapers = buildList(diapersArray.length()) {
            for (i in 0 until diapersArray.length()) {
                val obj = diapersArray.optJSONObject(i) ?: continue
                add(
                    DiaperEntry(
                        id = 0L,
                        timestamp = obj.getLong("timestamp"),
                        type = DiaperType.fromStored(obj.optString("type", null)),
                        note = obj.optNullableString("note"),
                    ),
                )
            }
        }

        val sleepArray = root.optJSONArray("sleepSessions") ?: JSONArray()
        val sleepSessions = buildList(sleepArray.length()) {
            for (i in 0 until sleepArray.length()) {
                val obj = sleepArray.optJSONObject(i) ?: continue
                add(
                    SleepSession(
                        id = 0L,
                        startTimestamp = obj.getLong("startTimestamp"),
                        endTimestamp = if (obj.isNull("endTimestamp")) null
                        else obj.optLong("endTimestamp"),
                        note = obj.optNullableString("note"),
                    ),
                )
            }
        }

        return BackupPayload(
            formatVersion = version,
            exportedAt = exportedAt,
            babyProfile = babyProfile,
            preferences = preferences,
            feeds = feeds,
            diapers = diapers,
            sleepSessions = sleepSessions,
        )
    }

    fun feedDedupKey(entry: FeedEntry): String =
        "${entry.timestamp}|${entry.feedType.name}|${entry.amountMl}|${entry.leftSeconds}|${entry.rightSeconds}|${entry.note.orEmpty()}"

    fun diaperDedupKey(entry: DiaperEntry): String =
        "${entry.timestamp}|${entry.type.name}|${entry.note.orEmpty()}"

    fun sleepDedupKey(session: SleepSession): String =
        "${session.startTimestamp}|${session.endTimestamp ?: -1L}|${session.note.orEmpty()}"

    private fun JSONObject.optNullableString(key: String): String? =
        if (!has(key) || isNull(key)) null else optString(key).takeIf { it.isNotBlank() }
}
