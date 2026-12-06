package com.adnan.memoracloud.core.people

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.adnan.memoracloud.core.common.SafeLog
import com.adnan.memoracloud.domain.repository.PeopleRepository

/**
 * Walks the photos that have a local copy, finds one face per photo and files it under a person.
 * Resumable: every photo is marked as looked at, so an interrupted run continues where it stopped.
 */
class FaceScanWorker(
    appContext: Context,
    params: WorkerParameters,
    private val peopleRepository: PeopleRepository,
    private val analyzer: FaceAnalyzer,
    private val scanner: AndroidPeopleScanner
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val total = runCatching { peopleRepository.totalPhotos() }.getOrDefault(0)
        var scanned = runCatching { peopleRepository.scannedCount() }.getOrDefault(0)
        scanner.publish(FaceScanState(running = true, scanned = scanned, total = total))
        return try {
            while (!isStopped) {
                val batch = peopleRepository.photosToScan(BATCH_SIZE)
                if (batch.isEmpty()) break
                for (file in batch) {
                    if (isStopped) break
                    val path = file.localPath
                    if (path == null) {
                        peopleRepository.markScanned(file.id, 0)
                        continue
                    }
                    val faces = runCatching { analyzer.analyze(path) }.getOrElse { error ->
                        SafeLog.w(TAG, "Could not analyse a photo, skipping it", error)
                        emptyList()
                    }
                    val best = faces.maxByOrNull { it.score }
                    if (best != null) {
                        runCatching {
                            peopleRepository.addFace(
                                fileId = file.id,
                                left = best.left,
                                top = best.top,
                                right = best.right,
                                bottom = best.bottom,
                                score = best.score,
                                embedding = best.embedding
                            )
                        }
                    }
                    peopleRepository.markScanned(file.id, faces.size)
                    scanned++
                }
                scanner.publish(FaceScanState(running = true, scanned = scanned, total = total))
            }
            peopleRepository.pruneEmptyPeople()
            Result.success()
        } catch (error: Throwable) {
            SafeLog.w(TAG, "Face scan stopped early", error)
            Result.retry()
        } finally {
            scanner.publish(FaceScanState(running = false, scanned = scanned, total = total))
        }
    }

    companion object {
        private const val TAG = "FaceScanWorker"
        private const val BATCH_SIZE = 24
    }
}
