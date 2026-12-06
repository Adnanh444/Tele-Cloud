package com.adnan.memoracloud.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/** A group of faces that look like the same person. [centroid] is the running mean embedding. */
@Entity(tableName = "people")
data class PersonEntity(
    @PrimaryKey val id: String,
    val name: String?,
    val coverFaceId: String?,
    val centroid: ByteArray,
    val createdAt: Long,
    val updatedAt: Long
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is PersonEntity) return false
        return id == other.id
    }

    override fun hashCode(): Int = id.hashCode()
}
