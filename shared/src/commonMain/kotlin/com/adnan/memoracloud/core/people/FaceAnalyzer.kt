package com.adnan.memoracloud.core.people

/** One face found in a photo, with the box in image pixels and a 192 value embedding. */
class DetectedFace(
    val left: Float,
    val top: Float,
    val right: Float,
    val bottom: Float,
    val score: Float,
    val embedding: FloatArray
)

/** Runs the bundled models on a photo. Everything happens on the device. */
fun interface FaceAnalyzer {

    suspend fun analyze(imagePath: String): List<DetectedFace>
}
