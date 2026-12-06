package com.adnan.memoracloud.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.adnan.memoracloud.data.local.entity.FaceEntity
import com.adnan.memoracloud.data.local.entity.FaceScanEntity
import com.adnan.memoracloud.data.local.entity.FileEntity
import com.adnan.memoracloud.data.local.entity.PersonEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PeopleDao {

    @Query("SELECT * FROM people WHERE name IS NOT NULL OR id IN (SELECT personId FROM faces) ORDER BY updatedAt DESC")
    fun observePeople(): Flow<List<PersonEntity>>

    @Query("SELECT * FROM people")
    suspend fun allPeople(): List<PersonEntity>

    @Query("SELECT * FROM people WHERE id = :id")
    suspend fun person(id: String): PersonEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPerson(person: PersonEntity)

    @Query("UPDATE people SET centroid = :centroid, updatedAt = :now WHERE id = :id")
    suspend fun updateCentroid(id: String, centroid: ByteArray, now: Long)

    @Query("UPDATE people SET coverFaceId = :faceId, updatedAt = :now WHERE id = :id")
    suspend fun setCover(id: String, faceId: String, now: Long)

    @Query("UPDATE people SET name = :name, updatedAt = :now WHERE id = :id")
    suspend fun rename(id: String, name: String?, now: Long)

    @Query("DELETE FROM people WHERE id = :id")
    suspend fun deletePerson(id: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFace(face: FaceEntity)

    @Query("SELECT * FROM faces WHERE personId = :personId ORDER BY score DESC")
    suspend fun facesOf(personId: String): List<FaceEntity>

    @Query("SELECT * FROM faces WHERE fileId = :fileId")
    suspend fun faceOfFile(fileId: String): FaceEntity?

    @Query("SELECT COUNT(*) FROM faces WHERE personId = :personId")
    suspend fun faceCount(personId: String): Int

    @Query("SELECT fileId FROM faces WHERE personId = :personId")
    suspend fun fileIdsOf(personId: String): List<String>

    @Query("DELETE FROM faces WHERE fileId IN (:fileIds)")
    suspend fun deleteFacesForFiles(fileIds: List<String>)

    /** A restored photo is allowed to be looked at again. */
    @Query("DELETE FROM face_scans WHERE fileId IN (:fileIds)")
    suspend fun resetScansFor(fileIds: List<String>)

    @Query("DELETE FROM faces WHERE personId = :personId")
    suspend fun detachFaces(personId: String)

    /** Photos that have a local copy and have not been looked at yet. */
    @Query(
        """SELECT * FROM files
           WHERE trashedAt IS NULL AND localPath IS NOT NULL AND chatId IS :chatId
             AND mimeType LIKE 'image/%'
             AND id NOT IN (SELECT fileId FROM face_scans)
           ORDER BY addedAt DESC
           LIMIT :limit"""
    )
    suspend fun photosToScan(chatId: Long?, limit: Int): List<FileEntity>

    @Query("SELECT COUNT(*) FROM files WHERE trashedAt IS NULL AND chatId IS :chatId AND mimeType LIKE 'image/%'")
    suspend fun totalPhotos(chatId: Long?): Int

    @Query("SELECT COUNT(*) FROM face_scans")
    suspend fun scannedCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun markScanned(scan: FaceScanEntity)

    @Query("DELETE FROM face_scans")
    suspend fun resetScans()

    @Query("DELETE FROM faces")
    suspend fun resetFaces()

    @Query("DELETE FROM people")
    suspend fun resetPeople()
}
