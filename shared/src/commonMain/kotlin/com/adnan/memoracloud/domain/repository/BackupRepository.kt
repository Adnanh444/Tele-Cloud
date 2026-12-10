package com.adnan.memoracloud.domain.repository

import com.adnan.memoracloud.core.common.AppResult
import com.adnan.memoracloud.domain.model.BackupSession
import com.adnan.memoracloud.domain.model.BackupTrigger
import kotlinx.coroutines.flow.Flow

interface BackupRepository {

    fun observeActiveSession(): Flow<BackupSession?>

    fun observeLastBackupAt(): Flow<Long?>

    /** Returns the session id, or null when there is nothing to back up. */
    suspend fun startBackup(trigger: BackupTrigger): AppResult<String?>

    /**
     * How many files from one device folder are already in the channel. Compared with what the phone
     * holds, this is what makes the count answerable per folder instead of only in total.
     */
    suspend fun uploadedCountUnder(folderPath: String): Int

    suspend fun pauseBackup(sessionId: String)

    suspend fun resumeBackup(sessionId: String)

    suspend fun cancelBackup(sessionId: String)

    suspend fun syncActiveSessionWithSelection()

    /** Called at startup so a session whose transfers finished while the app was dead settles. */
    suspend fun refreshActiveSession()
}
