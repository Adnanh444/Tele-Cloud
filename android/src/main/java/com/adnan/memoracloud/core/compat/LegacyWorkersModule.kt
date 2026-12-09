package com.adnan.memoracloud.core.compat

import com.adnan.memoracloud.core.ai.PhotoLabelWorker
import org.koin.androidx.workmanager.dsl.workerOf
import org.koin.dsl.module

/** Koin still has to be able to build the leftover job type, so it is registered here. */
val legacyWorkersModule = module {
    workerOf(::PhotoLabelWorker)
}
