package com.adnan.memoracloud.presentation.transfers

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adnan.memoracloud.core.network.NetworkMonitor
import com.adnan.memoracloud.core.network.NetworkStatus
import com.adnan.memoracloud.core.power.PowerMonitor
import com.adnan.memoracloud.domain.model.TransferSection
import com.adnan.memoracloud.domain.model.TransferState
import com.adnan.memoracloud.domain.model.TransferTask
import com.adnan.memoracloud.domain.repository.SettingsRepository
import com.adnan.memoracloud.domain.repository.TransferRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class TransfersViewModel(
    private val transferRepository: TransferRepository,
    private val settingsRepository: SettingsRepository,
    private val networkMonitor: NetworkMonitor,
    private val powerMonitor: PowerMonitor
) : ViewModel() {

    init {
        // Anything left RUNNING by a killed process would otherwise sit in the list forever.
        viewModelScope.launch { runCatching { transferRepository.recoverStale() } }
    }

    private val rows = combine(
        transferRepository.observeSection(TransferSection.ACTIVE, SECTION_LIMIT),
        transferRepository.observeSection(TransferSection.PAUSED, SECTION_LIMIT),
        transferRepository.observeSection(TransferSection.FAILED, SECTION_LIMIT),
        transferRepository.observeSection(TransferSection.COMPLETED, SECTION_LIMIT)
    ) { active, paused, failed, completed ->
        val seen = mutableSetOf<String>()
        listOf(
            active.sortedWith(TRANSFER_ORDER).filterUnseen(seen),
            paused.sortedWith(TRANSFER_ORDER).filterUnseen(seen),
            failed.sortedWith(TRANSFER_ORDER).filterUnseen(seen),
            completed.sortedWith(FINISHED_ORDER).filterUnseen(seen)
        )
    }

    private fun List<TransferTask>.filterUnseen(seen: MutableSet<String>): List<TransferTask> =
        filter { seen.add(it.id) }

    private val totals = combine(
        transferRepository.observeSectionCount(TransferSection.ACTIVE),
        transferRepository.observeSectionCount(TransferSection.PAUSED),
        transferRepository.observeSectionCount(TransferSection.FAILED),
        transferRepository.observeSectionCount(TransferSection.COMPLETED)
    ) { counts -> counts.toList() }

    /**
     * The queue claims nothing while it is paused, while the connection cannot carry it, or while a
     * backup gate holds it. All three used to be silent, which reads as "stuck".
     */
    private val wait = combine(
        settingsRepository.preferences,
        networkMonitor.status,
        powerMonitor.charging
    ) { prefs, network, charging ->
        when {
            prefs.queuePaused -> QueueWait.PAUSED
            network == NetworkStatus.UNAVAILABLE -> QueueWait.OFFLINE
            !prefs.allowMeteredTransfers && network == NetworkStatus.METERED -> QueueWait.WIFI
            prefs.backupWifiOnly && network != NetworkStatus.UNMETERED -> QueueWait.WIFI
            prefs.backupChargingOnly && !charging -> QueueWait.CHARGER
            else -> null
        }
    }

    private val queue = combine(totals, wait) { counts, wait ->
        QueueStatus(active = counts[0], wait = wait)
    }

    val uiState: StateFlow<TransfersUiState> = combine(rows, totals, queue) { sections, counts, queue ->
        TransfersUiState(
            active = sections[0],
            paused = sections[1],
            failed = sections[2],
            completed = sections[3],
            activeTotal = counts[0],
            pausedTotal = counts[1],
            failedTotal = counts[2],
            completedTotal = counts[3],
            loading = false,
            // A moving transfer is never "waiting", whatever the restrictions say.
            wait = queue.wait?.takeIf { queue.active > 0 && sections[0].none { it.state == TransferState.RUNNING } }
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), TransfersUiState())

    fun pause(id: String) = launch { transferRepository.pause(id) }

    fun resume(id: String) = launch { transferRepository.resume(id) }

    fun cancel(id: String) = launch { transferRepository.cancel(id) }

    fun retry(id: String) = launch { transferRepository.retry(id) }

    /** Finishes the file that is uploading, then stops. */
    fun pauseAfterCurrent() = launch { transferRepository.pauseAll(immediate = false) }

    /** Stops right away, aborting the running transfer — for metered data emergencies. */
    fun pauseNow() = launch { transferRepository.pauseAll(immediate = true) }

    fun resumeAll() = launch { transferRepository.resumeAll() }

    fun cancelAll() = launch { transferRepository.cancelAll() }

    fun clearFinished() = launch { transferRepository.clearFinished() }

    fun clearFailed() = launch { transferRepository.clearFailed() }

    private fun launch(block: suspend () -> Unit) {
        viewModelScope.launch { block() }
    }

    private data class QueueStatus(val active: Int, val wait: QueueWait?)

    private companion object {
        /**
         * Capped: reading tens of thousands of rows into one cursor overflows it while workers
         * write progress to the table.
         */
        const val SECTION_LIMIT = 200

        /**
         * One order for every section, so bulk actions move rows between sections without
         * reshuffling them.
         */
        val TRANSFER_ORDER: Comparator<TransferTask> =
            compareByDescending<TransferTask> { it.progress }.thenBy { it.createdAt }

        val FINISHED_ORDER: Comparator<TransferTask> =
            compareByDescending<TransferTask> { it.completedAt ?: it.updatedAt }
    }
}
