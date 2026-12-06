package com.adnan.memoracloud.desktop.people

import com.adnan.memoracloud.core.people.DetectedFace
import com.adnan.memoracloud.core.people.FaceAnalyzer
import com.adnan.memoracloud.core.people.FaceScanState
import com.adnan.memoracloud.core.people.PeopleScanner
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/** The face models are Android only; the desktop build shows the same screens without groups. */
class DesktopFaceAnalyzer : FaceAnalyzer {
    override suspend fun analyze(imagePath: String): List<DetectedFace> = emptyList()
}

class DesktopPeopleScanner : PeopleScanner {
    override val state: StateFlow<FaceScanState> = MutableStateFlow(FaceScanState())
    override fun requestScan() = Unit
}
