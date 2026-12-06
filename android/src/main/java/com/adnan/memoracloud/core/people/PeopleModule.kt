package com.adnan.memoracloud.core.people

import org.koin.android.ext.koin.androidContext
import org.koin.androidx.workmanager.dsl.workerOf
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

val peopleModule = module {
    single { TfLiteFaceAnalyzer(androidContext()) } bind FaceAnalyzer::class
    singleOf(::AndroidPeopleScanner) bind PeopleScanner::class
    workerOf(::FaceScanWorker)
}
