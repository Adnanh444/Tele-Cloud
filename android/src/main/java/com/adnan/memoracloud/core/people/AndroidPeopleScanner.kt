package com.adnan.memoracloud.core.people

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class AndroidPeopleScanner(
    private val context: Context
) : PeopleScanner {

    private val _state = MutableStateFlow(FaceScanState())
    override val state: StateFlow<FaceScanState> = _state.asStateFlow()

    internal fun publish(state: FaceScanState) {
        _state.value = state
    }

    override fun requestScan() {
        _state.value = _state.value.copy(running = true)
        val request = OneTimeWorkRequestBuilder<FaceScanWorker>()
            .setConstraints(
                Constraints.Builder()
                    .setRequiresCharging(true)
                    .setRequiresBatteryNotLow(true)
                    .build()
            )
            .build()
        WorkManager.getInstance(context)
            .enqueueUniqueWork(UNIQUE_NAME, ExistingWorkPolicy.KEEP, request)
    }

    companion object {
        const val UNIQUE_NAME = "face_scan"
    }
}
