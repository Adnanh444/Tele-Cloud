package com.adnan.memoracloud.domain.model

/** One face group as the UI sees it. [photoCount] is how many photos in the library show them. */
data class Person(
    val id: String,
    val name: String?,
    val coverFaceId: String?,
    val cover: DriveFile?,
    val photoCount: Int
) {
    val displayName: String get() = name ?: "Person"
    val isEmpty: Boolean get() = photoCount == 0
}
