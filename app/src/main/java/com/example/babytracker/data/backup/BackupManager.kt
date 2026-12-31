package com.example.babytracker.data.backup

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.DocumentsContract
import com.example.babytracker.data.local.DiaperDao
import com.example.babytracker.data.local.FeedDao
import com.example.babytracker.data.local.SleepDao
import com.example.babytracker.data.prefs.AppPreferences
import com.example.babytracker.data.prefs.BabyProfile
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Storage Access Framework (SAF) backup & restore manager.
 * Works uniformly across Android 8–16+ and all OEM skins without requesting
 * legacy storage permissions or relying on hardcoded filesystem paths.
 */
@Singleton
class BackupManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val feedDao: FeedDao,
    private val diaperDao: DiaperDao,
    private val sleepDao: SleepDao,
    private val appPreferences: AppPreferences,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var debouncedBackupJob: Job? = null

    fun scheduleAutoBackup() {
        val uriString = appPreferences.state.value.backupFolderUri ?: return
        debouncedBackupJob?.cancel()
        debouncedBackupJob = scope.launch {
            delay(AUTO_BACKUP_DEBOUNCE_MS)
            writeToTreeUri(Uri.parse(uriString))
        }
    }

    suspend fun buildPayload(): BackupPayload = withContext(Dispatchers.IO) {
        val prefs = appPreferences.state.value
        BackupPayload(
            formatVersion = BackupPayload.CURRENT_FORMAT_VERSION,
            exportedAt = System.currentTimeMillis(),
            babyProfile = prefs.babyProfile,
            preferences = BackupPreferencesData(
                themeMode = prefs.themeMode,
                lastFeedType = prefs.lastFeedType,
                lastBreastSide = prefs.lastBreastSide,
                scrubValueMl = prefs.scrubValueMl,
            ),
            feeds = feedDao.getAll(),
            diapers = diaperDao.getAll(),
            sleepSessions = sleepDao.getAll(),
        )
    }

    fun persistFolderSelection(treeUri: Uri): Result<String> {
        return try {
            val flags = Intent.FLAG_GRANT_READ_URI_PERMISSION or
                Intent.FLAG_GRANT_WRITE_URI_PERMISSION
            context.contentResolver.takePersistableUriPermission(treeUri, flags)
            val label = friendlyFolderName(treeUri)
            appPreferences.setBackupFolder(treeUri.toString(), label)
            Result.success(label)
        } catch (e: SecurityException) {
            Result.failure(IOException("Folder permission was denied by the system.", e))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun clearFolderSelection() {
        val existing = appPreferences.state.value.backupFolderUri
        if (existing != null) {
            try {
                val flags = Intent.FLAG_GRANT_READ_URI_PERMISSION or
                    Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                context.contentResolver.releasePersistableUriPermission(Uri.parse(existing), flags)
            } catch (_: Exception) {
                // Ignore if already revoked by the system.
            }
        }
        appPreferences.setBackupFolder(null, null)
    }

    suspend fun backupNowToFolder(): Result<Long> {
        val uriString = appPreferences.state.value.backupFolderUri
            ?: return Result.failure(IllegalStateException("No backup folder selected."))
        return writeToTreeUri(Uri.parse(uriString))
    }

    suspend fun exportToDocument(documentUri: Uri): Result<Long> = withContext(Dispatchers.IO) {
        try {
            val payload = buildPayload()
            val json = BackupSerializer.encode(payload)
            context.contentResolver.openOutputStream(documentUri, "wt")?.use { out ->
                out.write(json.toByteArray(Charsets.UTF_8))
                out.flush()
            } ?: return@withContext Result.failure(IOException("Could not open file for writing."))
            val now = payload.exportedAt
            appPreferences.setLastBackupTimestamp(now)
            Result.success(now)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun readPayloadFromDocument(documentUri: Uri): Result<BackupPayload> =
        withContext(Dispatchers.IO) {
            try {
                val raw = context.contentResolver.openInputStream(documentUri)?.use { input ->
                    input.bufferedReader(Charsets.UTF_8).readText()
                } ?: return@withContext Result.failure(IOException("Could not open backup file."))
                Result.success(BackupSerializer.decode(raw))
            } catch (e: Exception) {
                Result.failure(IOException("This file does not look like a valid Newborn Log backup.", e))
            }
        }

    suspend fun readPayloadFromFolder(): Result<BackupPayload> = withContext(Dispatchers.IO) {
        val uriString = appPreferences.state.value.backupFolderUri
            ?: return@withContext Result.failure(IllegalStateException("No backup folder selected."))
        val treeUri = Uri.parse(uriString)
        val fileUri = findBackupFileInTree(treeUri)
            ?: return@withContext Result.failure(
                IOException("No ${BackupPayload.BACKUP_FILENAME} found in the selected folder."),
            )
        readPayloadFromDocument(fileUri)
    }

    suspend fun applyPayload(payload: BackupPayload, mode: ImportMode): MergeResult =
        withContext(Dispatchers.IO) {
            val result = when (mode) {
                ImportMode.REPLACE -> {
                    feedDao.deleteAll()
                    diaperDao.deleteAll()
                    sleepDao.deleteAll()
                    feedDao.insertAll(payload.feeds.map { it.copy(id = 0L) })
                    diaperDao.insertAll(payload.diapers.map { it.copy(id = 0L) })
                    sleepDao.insertAll(payload.sleepSessions.map { it.copy(id = 0L) })
                    MergeResult(payload.feeds.size, payload.diapers.size, payload.sleepSessions.size)
                }

                ImportMode.MERGE -> {
                    val existingFeeds = feedDao.getAll()
                        .mapTo(mutableSetOf()) { BackupSerializer.feedDedupKey(it) }
                    val newFeeds = payload.feeds
                        .filter { existingFeeds.add(BackupSerializer.feedDedupKey(it)) }
                        .map { it.copy(id = 0L) }

                    val existingDiapers = diaperDao.getAll()
                        .mapTo(mutableSetOf()) { BackupSerializer.diaperDedupKey(it) }
                    val newDiapers = payload.diapers
                        .filter { existingDiapers.add(BackupSerializer.diaperDedupKey(it)) }
                        .map { it.copy(id = 0L) }

                    val existingSleep = sleepDao.getAll()
                        .mapTo(mutableSetOf()) { BackupSerializer.sleepDedupKey(it) }
                    val newSleep = payload.sleepSessions
                        .filter { existingSleep.add(BackupSerializer.sleepDedupKey(it)) }
                        .map { it.copy(id = 0L) }

                    if (newFeeds.isNotEmpty()) feedDao.insertAll(newFeeds)
                    if (newDiapers.isNotEmpty()) diaperDao.insertAll(newDiapers)
                    if (newSleep.isNotEmpty()) sleepDao.insertAll(newSleep)
                    MergeResult(newFeeds.size, newDiapers.size, newSleep.size)
                }
            }

            // Restore profile & preferences thoughtfully.
            val currentProfile = appPreferences.state.value.babyProfile
            if (mode == ImportMode.REPLACE ||
                (currentProfile.name.isBlank() && payload.babyProfile.name.isNotBlank()) ||
                (currentProfile.birthDateEpochDay == null && payload.babyProfile.birthDateEpochDay != null)
            ) {
                appPreferences.setBabyProfile(
                    BabyProfile(
                        name = payload.babyProfile.name.ifBlank { currentProfile.name },
                        birthDateEpochDay = payload.babyProfile.birthDateEpochDay
                            ?: currentProfile.birthDateEpochDay,
                    ),
                )
            }
            if (mode == ImportMode.REPLACE) {
                appPreferences.setThemeMode(payload.preferences.themeMode)
                appPreferences.setLastFeedType(payload.preferences.lastFeedType)
                appPreferences.setLastBreastSide(payload.preferences.lastBreastSide)
                appPreferences.setScrubValueMl(payload.preferences.scrubValueMl)
            }
            appPreferences.setDismissedRestoreBanner(true)
            result
        }

    private suspend fun writeToTreeUri(treeUri: Uri): Result<Long> = withContext(Dispatchers.IO) {
        try {
            val payload = buildPayload()
            val json = BackupSerializer.encode(payload)
            val targetUri = findBackupFileInTree(treeUri) ?: createBackupFileInTree(treeUri)
                ?: return@withContext Result.failure(
                    IOException("Unable to create backup file in the selected folder."),
                )
            context.contentResolver.openOutputStream(targetUri, "wt")?.use { out ->
                out.write(json.toByteArray(Charsets.UTF_8))
                out.flush()
            } ?: return@withContext Result.failure(IOException("Unable to write to backup file."))
            appPreferences.setLastBackupTimestamp(payload.exportedAt)
            Result.success(payload.exportedAt)
        } catch (e: SecurityException) {
            Result.failure(
                IOException("Access to the backup folder was revoked. Please re-select it.", e),
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun findBackupFileInTree(treeUri: Uri): Uri? {
        return try {
            val treeDocId = DocumentsContract.getTreeDocumentId(treeUri)
            val childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, treeDocId)
            val projection = arrayOf(
                DocumentsContract.Document.COLUMN_DOCUMENT_ID,
                DocumentsContract.Document.COLUMN_DISPLAY_NAME,
            )
            context.contentResolver.query(childrenUri, projection, null, null, null)?.use { cursor ->
                val idIdx = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_DOCUMENT_ID)
                val nameIdx = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_DISPLAY_NAME)
                while (cursor.moveToNext()) {
                    if (idIdx >= 0 && nameIdx >= 0 &&
                        cursor.getString(nameIdx) == BackupPayload.BACKUP_FILENAME
                    ) {
                        return DocumentsContract.buildDocumentUriUsingTree(
                            treeUri,
                            cursor.getString(idIdx),
                        )
                    }
                }
            }
            null
        } catch (_: Exception) {
            null
        }
    }

    private fun createBackupFileInTree(treeUri: Uri): Uri? {
        val treeDocId = DocumentsContract.getTreeDocumentId(treeUri)
        val parentDocUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, treeDocId)
        return DocumentsContract.createDocument(
            context.contentResolver,
            parentDocUri,
            "application/json",
            BackupPayload.BACKUP_FILENAME,
        )
    }

    private fun friendlyFolderName(treeUri: Uri): String {
        val docId = runCatching { DocumentsContract.getTreeDocumentId(treeUri) }.getOrNull()
            ?: return "Selected folder"
        return docId.substringAfter(':', docId).ifBlank { "Selected folder" }
    }

    companion object {
        private const val AUTO_BACKUP_DEBOUNCE_MS = 1_500L
    }
}
