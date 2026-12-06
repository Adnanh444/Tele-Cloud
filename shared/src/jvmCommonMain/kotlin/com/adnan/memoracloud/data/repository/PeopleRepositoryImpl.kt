package com.adnan.memoracloud.data.repository

import com.adnan.memoracloud.core.common.SafeLog
import com.adnan.memoracloud.data.local.dao.FileDao
import com.adnan.memoracloud.data.local.dao.PeopleDao
import com.adnan.memoracloud.data.local.entity.FaceEntity
import com.adnan.memoracloud.data.local.entity.FaceScanEntity
import com.adnan.memoracloud.data.local.entity.PersonEntity
import com.adnan.memoracloud.data.mapper.toDomain
import com.adnan.memoracloud.domain.model.DriveFile
import com.adnan.memoracloud.domain.model.Person
import com.adnan.memoracloud.domain.repository.PeopleRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.UUID
import kotlin.math.sqrt

/**
 * Grouping is a cosine comparison against each person's mean embedding. The threshold comes from the
 * measured separation of the bundled models: the same face scored 0.97 under jitter, different people
 * 0.54 to 0.57, so 0.72 sits well inside the gap.
 */
class PeopleRepositoryImpl(
    private val peopleDao: PeopleDao,
    private val fileDao: FileDao,
    private val activeChannel: ActiveChannel
) : PeopleRepository {

    override fun observePeople(): Flow<List<Person>> = peopleDao.observePeople().map { rows ->
        rows.mapNotNull { row ->
            val faces = runCatching { peopleDao.facesOf(row.id) }.getOrDefault(emptyList())
            if (faces.isEmpty()) return@mapNotNull null
            val cover = row.coverFaceId
                ?.let { id -> faces.firstOrNull { it.id == id } }
                ?: faces.maxByOrNull { it.score }
                ?: return@mapNotNull null
            Person(
                id = row.id,
                name = row.name,
                coverFaceId = cover.id,
                cover = runCatching { fileDao.byId(cover.fileId) }.getOrNull()?.toDomain(),
                photoCount = faces.size
            )
        }.sortedByDescending { it.photoCount }
    }

    override suspend fun personPhotos(personId: String): List<DriveFile> {
        val ids = peopleDao.fileIdsOf(personId)
        if (ids.isEmpty()) return emptyList()
        return ids.chunked(SQL_BATCH)
            .flatMap { chunk -> fileDao.byIds(chunk) }
            .filter { it.trashedAt == null }
            .map { it.toDomain() }
    }

    override suspend fun useBestCover(personId: String) {
        val faces = peopleDao.facesOf(personId)
        val best = faces.maxByOrNull { it.score } ?: return
        peopleDao.setCover(personId, best.id, System.currentTimeMillis())
    }

    override suspend fun setCoverFromFile(personId: String, fileId: String) {
        val face = peopleDao.faceOfFile(fileId) ?: return
        peopleDao.setCover(personId, face.id, System.currentTimeMillis())
    }

    override suspend fun addFace(
        fileId: String,
        left: Float,
        top: Float,
        right: Float,
        bottom: Float,
        score: Float,
        embedding: FloatArray
    ): String? {
        val vector = normalize(embedding)
        if (vector.isEmpty()) return null
        val now = System.currentTimeMillis()
        val people = runCatching { peopleDao.allPeople() }.getOrDefault(emptyList())
        val match = people
            .map { person -> person to cosine(vector, fromBytes(person.centroid)) }
            .filter { (_, similarity) -> similarity >= MATCH_THRESHOLD }
            .maxByOrNull { (_, similarity) -> similarity }
            ?.first

        val personId = if (match != null) {
            val previous = fromBytes(match.centroid)
            peopleDao.updateCentroid(match.id, toBytes(normalize(mean(previous, vector))), now)
            match.id
        } else {
            val id = UUID.randomUUID().toString()
            peopleDao.upsertPerson(
                PersonEntity(
                    id = id,
                    name = null,
                    coverFaceId = null,
                    centroid = toBytes(vector),
                    createdAt = now,
                    updatedAt = now
                )
            )
            id
        }

        val faceId = UUID.randomUUID().toString()
        peopleDao.upsertFace(
            FaceEntity(
                id = faceId,
                personId = personId,
                fileId = fileId,
                left = left,
                top = top,
                right = right,
                bottom = bottom,
                score = score,
                embedding = toBytes(vector),
                createdAt = now
            )
        )
        val best = peopleDao.facesOf(personId).maxByOrNull { it.score }
        if (best != null) peopleDao.setCover(personId, best.id, now)
        return personId
    }

    override suspend fun markScanned(fileId: String, facesFound: Int) {
        peopleDao.markScanned(FaceScanEntity(fileId, System.currentTimeMillis(), facesFound))
    }

    override suspend fun photosToScan(limit: Int): List<DriveFile> =
        peopleDao.photosToScan(activeChannel.id(), limit).map { it.toDomain() }

    override suspend fun scannedCount(): Int = peopleDao.scannedCount()

    override suspend fun totalPhotos(): Int = peopleDao.totalPhotos(activeChannel.id())

    override suspend fun pruneEmptyPeople() {
        runCatching { peopleDao.allPeople() }.getOrDefault(emptyList()).forEach { person ->
            if (peopleDao.faceCount(person.id) == 0) peopleDao.deletePerson(person.id)
        }
    }

    override suspend fun facesForFile(fileId: String): Pair<Float, Float>? {
        val face = peopleDao.faceOfFile(fileId) ?: return null
        // The face box is stored relative to the analysed bitmap; the UI only needs a hint here.
        return face.left to face.top
    }

    override suspend fun reset() {
        peopleDao.resetScans()
        peopleDao.resetFaces()
        peopleDao.resetPeople()
        SafeLog.d(TAG, "Face groups reset")
    }

    private fun normalize(vector: FloatArray): FloatArray {
        var sum = 0.0
        for (value in vector) sum += value.toDouble() * value
        val length = sqrt(sum)
        if (length <= 0.0) return FloatArray(0)
        return FloatArray(vector.size) { index -> (vector[index] / length).toFloat() }
    }

    private fun mean(a: FloatArray, b: FloatArray): FloatArray {
        if (a.size != b.size) return b
        return FloatArray(a.size) { index -> (a[index] + b[index]) / 2f }
    }

    private fun cosine(a: FloatArray, b: FloatArray): Double {
        if (a.isEmpty() || b.isEmpty() || a.size != b.size) return 0.0
        var dot = 0.0
        for (index in a.indices) dot += a[index].toDouble() * b[index]
        return dot
    }

    private fun toBytes(vector: FloatArray): ByteArray {
        val buffer = ByteBuffer.allocate(vector.size * 4).order(ByteOrder.LITTLE_ENDIAN)
        for (value in vector) buffer.putFloat(value)
        return buffer.array()
    }

    private fun fromBytes(bytes: ByteArray): FloatArray {
        if (bytes.isEmpty()) return FloatArray(0)
        val buffer = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)
        return FloatArray(bytes.size / 4) { buffer.float }
    }

    private companion object {
        const val TAG = "PeopleRepository"
        const val SQL_BATCH = 500
        const val MATCH_THRESHOLD = 0.72
    }
}
