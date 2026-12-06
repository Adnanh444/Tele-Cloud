package com.adnan.memoracloud.core.files

/** One file that exists more than once in the channel; [keeperId] is the copy that stays. */
data class DuplicateGroup(
    val name: String,
    val sizeBytes: Long,
    val keeperId: String,
    val extraIds: List<String>
)
