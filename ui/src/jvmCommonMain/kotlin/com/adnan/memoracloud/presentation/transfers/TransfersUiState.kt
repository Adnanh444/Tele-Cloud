package com.adnan.memoracloud.presentation.transfers

import com.adnan.memoracloud.domain.model.TransferTask

data class TransfersUiState(
    val active: List<TransferTask> = emptyList(),
    val paused: List<TransferTask> = emptyList(),
    val failed: List<TransferTask> = emptyList(),
    val completed: List<TransferTask> = emptyList(),
    val activeTotal: Int = 0,
    val pausedTotal: Int = 0,
    val failedTotal: Int = 0,
    val completedTotal: Int = 0,
    val loading: Boolean = true,
    /** Why queued work is not moving, or null when something is running or nothing is queued. */
    val wait: QueueWait? = null
)

/** The one reason the queue is standing still, in the order the queue itself checks them. */
enum class QueueWait { PAUSED, OFFLINE, WIFI, CHARGER }
