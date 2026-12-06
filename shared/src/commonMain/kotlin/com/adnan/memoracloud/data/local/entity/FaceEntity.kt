package com.adnan.memoracloud.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/** One face per photo: the largest one, which is what a person list is built from. */
@Entity(
    tableName = "faces",
    indices = [Index("personId"), Index(value = ["fileId"], unique = true)]
)
data class FaceEntity(
    @PrimaryKey val id: String,
    val personId: String?,
    val fileId: String,
    val left: Float,
    val top: Float,
    val right: Float,
    val bottom: Float,
    val score: Float,
    val embedding: ByteArray,
    val createdAt: Long
)

/** Marks a photo as looked at, so a scan can resume instead of starting over. */
@Entity(tableName = "face_scans")
data class FaceScanEntity(
    @PrimaryKey val fileId: String,
    val scannedAt: Long,
    val facesFound: Int
)
