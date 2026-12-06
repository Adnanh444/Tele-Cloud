package com.adnan.memoracloud.core.people

import kotlinx.coroutines.flow.StateFlow

data class FaceScanState(
    val running: Boolean = false,
    val scanned: Int = 0,
    val total: Int = 0
) {
    val progress: Float
        get() = when {
            total <= 0 -> 0f
            else -> (scanned.toFloat() / total).coerceIn(0f, 1f)
        }
}

/** The background job that walks the library and groups what it finds. */
interface PeopleScanner {

    val state: StateFlow<FaceScanState>

    /** Queues a scan; it only runs while charging so it never eats a battery in someone's pocket. */
    fun requestScan()
}
