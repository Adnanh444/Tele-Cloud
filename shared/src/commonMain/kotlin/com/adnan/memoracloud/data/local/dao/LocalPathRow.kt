package com.adnan.memoracloud.data.local.dao

/** Just enough of a row to check whether the copy on the phone is still there. */
data class LocalPathRow(
    val id: String,
    val localPath: String
)
