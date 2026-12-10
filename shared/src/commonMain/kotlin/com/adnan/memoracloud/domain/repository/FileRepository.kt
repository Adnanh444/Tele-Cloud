package com.adnan.memoracloud.domain.repository

import androidx.paging.PagingData
import com.adnan.memoracloud.core.common.AppResult
import com.adnan.memoracloud.core.files.DeleteOutcome
import com.adnan.memoracloud.core.files.DuplicateGroup
import com.adnan.memoracloud.core.files.LocalCleanup
import com.adnan.memoracloud.domain.model.DeleteScope
import com.adnan.memoracloud.domain.model.DriveFile
import com.adnan.memoracloud.domain.model.DriveFolder
import com.adnan.memoracloud.domain.model.FileQuerySpec
import com.adnan.memoracloud.domain.model.FileSortField
import com.adnan.memoracloud.domain.model.LinkMetadata
import com.adnan.memoracloud.domain.model.MediaAlbum
import com.adnan.memoracloud.domain.model.SortDirection
import com.adnan.memoracloud.domain.model.StorageSlice
import kotlinx.coroutines.flow.Flow

interface FileRepository {

    fun pagedFiles(spec: FileQuerySpec): Flow<PagingData<DriveFile>>

    fun observeFiles(spec: FileQuerySpec): Flow<List<DriveFile>>

    suspend fun fileIdsInTree(folderId: String): List<String>

    /** Ids of every file matching [spec], including pages not loaded yet. */
    suspend fun fileIds(spec: FileQuerySpec): List<String>

    fun observeFile(id: String): Flow<DriveFile?>

    suspend fun getFile(id: String): DriveFile?

    suspend fun getFiles(ids: List<String>): List<DriveFile>

    fun observeRecent(limit: Int): Flow<List<DriveFile>>

    fun observeAlbums(showHidden: Boolean, showArchived: Boolean): Flow<List<MediaAlbum>>

    fun observeFolders(
        parentId: String?,
        showHidden: Boolean,
        showArchived: Boolean,
        sortField: FileSortField = FileSortField.NAME,
        sortDirection: SortDirection = SortDirection.ASCENDING
    ): Flow<List<DriveFolder>>

    fun searchFolders(
        nameQuery: String,
        showHidden: Boolean = false,
        showArchived: Boolean = false
    ): Flow<List<DriveFolder>>

    fun observeStorageByCategory(): Flow<List<StorageSlice>>

    /**
     * Checks the copies the database believes are on the phone against the phone itself and forgets
     * the ones that are gone. Without this, a photo deleted from the gallery keeps being treated as
     * present, which is why Download stayed hidden until "Free up space" was pressed.
     * Returns how many stale copies were forgotten.
     */
    suspend fun reconcileLocalCopies(): Int

    fun observeFolder(id: String): Flow<DriveFolder?>

    suspend fun getFolder(id: String): DriveFolder?

    fun observeFavoriteFolders(): Flow<List<DriveFolder>>

    fun observeAvailableOfflineFolders(): Flow<List<DriveFolder>>

    /** Files available offline, directly or through a folder, with no copy on this device. */
    fun observeAvailableOfflineMissingIds(): Flow<List<String>>

    fun observeArchivedFolders(): Flow<List<DriveFolder>>

    fun observeHiddenFolders(): Flow<List<DriveFolder>>

    suspend fun createFolder(parentId: String?, name: String): AppResult<DriveFolder>

    suspend fun folderNamesIn(parentId: String?): List<String>

    suspend fun renameFile(id: String, newName: String): AppResult<Unit>

    suspend fun renameFolder(id: String, newName: String): AppResult<Unit>

    suspend fun moveFiles(ids: List<String>, targetFolderId: String?): AppResult<Unit>

    /**
     * Backed-up files are copied server side without uploading again; returns how many copies were
     * made.
     */
    suspend fun copyFiles(ids: List<String>, targetFolderId: String?): AppResult<Int>

    suspend fun moveFolder(id: String, targetParentId: String?): AppResult<Unit>

    suspend fun setFilesFavorite(ids: List<String>, favorite: Boolean)

    /** Stars files the phone's gallery already marks as favourite. Returns how many changed. */
    suspend fun importDeviceFavorites(): Int

    suspend fun setFilesAvailableOffline(ids: List<String>, available: Boolean)

    suspend fun setFilesHidden(ids: List<String>, hidden: Boolean)

    suspend fun setFilesArchived(ids: List<String>, archived: Boolean)

    suspend fun setFolderFavorite(id: String, favorite: Boolean)

    suspend fun setFolderHidden(id: String, hidden: Boolean)

    suspend fun setFolderArchived(id: String, archived: Boolean)

    suspend fun setFolderAvailableOffline(id: String, available: Boolean)

    suspend fun importLocalFile(
        localPath: String,
        folderId: String?,
        displayName: String? = null
    ): AppResult<DriveFile>

    fun observeFilesByIds(ids: List<String>): Flow<List<DriveFile>>

    suspend fun filesByIds(ids: List<String>): List<DriveFile>

    /** So a copy deleted outside the app stops looking downloaded. */
    suspend fun reconcileLocalCopies(ids: List<String>)

    /**
     * Editing replaces the stored copy and its message, so the upload path keeps owning encryption
     * and manifests.
     */
    suspend fun saveNote(
        fileId: String?,
        folderId: String?,
        title: String,
        body: String
    ): AppResult<String>

    suspend fun readNote(fileId: String): AppResult<String>

    suspend fun linkPreview(url: String): LinkMetadata?

    suspend fun findDuplicate(localPath: String): DriveFile?

    suspend fun sweepImportOrphans()

    suspend fun resolveImportFolder(relativePath: String, parentId: String?): String?

    suspend fun reviveTrashedCopy(localPath: String, folderId: suspend () -> String?): DriveFile?

    /** Removes only the local copy; remote copy must be verified first. */
    suspend fun deleteLocalCopy(ids: List<String>): AppResult<LocalCleanup>

    /**
     * One entry point for every delete choice. A file with no copy in the channel is never removed
     * from the phone and never trashed, because that would be the only copy.
     */
    suspend fun deleteFiles(ids: List<String>, scope: DeleteScope): AppResult<DeleteOutcome>

    /** Files that exist more than once in the channel, grouped by name and size. */
    suspend fun findDuplicateGroups(): List<DuplicateGroup>

    fun observeReclaimableBytes(): Flow<Long>

    suspend fun freeUpSpace(): AppResult<LocalCleanup>
}
