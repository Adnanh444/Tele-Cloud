package com.adnan.memoracloud.domain.repository

import com.adnan.memoracloud.domain.model.DriveFile
import com.adnan.memoracloud.domain.model.Person
import kotlinx.coroutines.flow.Flow

/** Face groups, built fully on the device. */
interface PeopleRepository {

    fun observePeople(): Flow<List<Person>>

    suspend fun personPhotos(personId: String): List<DriveFile>

    /** Cover: the highest scoring face of that person. */
    suspend fun useBestCover(personId: String)

    /** Cover: a specific photo of that person. */
    suspend fun setCoverFromFile(personId: String, fileId: String)

    /**
     * Adds a face to the group it belongs to, creating a group when nothing is close enough.
     * Returns the person id.
     */
    suspend fun addFace(
        fileId: String,
        left: Float,
        top: Float,
        right: Float,
        bottom: Float,
        score: Float,
        embedding: FloatArray
    ): String?

    suspend fun markScanned(fileId: String, facesFound: Int)

    suspend fun photosToScan(limit: Int): List<DriveFile>

    suspend fun scannedCount(): Int

    suspend fun totalPhotos(): Int

    /** Drops groups that no longer have any photo, which is what removes a round picture. */
    suspend fun pruneEmptyPeople()

    suspend fun facesForFile(fileId: String): Pair<Float, Float>?

    suspend fun reset()
}
