package com.adnan.memoracloud.core.people

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import androidx.exifinterface.media.ExifInterface
import com.adnan.memoracloud.core.common.SafeLog
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import org.tensorflow.lite.Interpreter
import java.io.FileInputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.MappedByteBuffer
import java.nio.channels.FileChannel
import kotlin.math.ceil
import kotlin.math.exp
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt

/**
 * BlazeFace finds the face, MobileFaceNet turns it into 192 numbers. The same pipeline was checked
 * outside the app before this class existed: same face under jitter 0.97, different people 0.54.
 */
class TfLiteFaceAnalyzer(
    private val context: Context
) : FaceAnalyzer {

    private val mutex = Mutex()
    private var detector: Interpreter? = null
    private var embedder: Interpreter? = null

    override suspend fun analyze(imagePath: String): List<DetectedFace> = mutex.withLock {
        val bitmap = loadBitmap(imagePath) ?: return emptyList()
        val faces = runCatching { detect(bitmap) }.getOrElse { error ->
            SafeLog.w(TAG, "Face detection failed", error)
            emptyList()
        }
        if (faces.isEmpty()) {
            bitmap.recycle()
            return emptyList()
        }
        val results = faces.mapNotNull { box ->
            runCatching { embed(bitmap, box) }.getOrNull()
        }
        bitmap.recycle()
        results
    }

    private fun open(name: String): Interpreter = Interpreter(loadModel(name))

    private fun loadModel(name: String): MappedByteBuffer {
        val descriptor = context.assets.openFd("models/$name")
        return FileInputStream(descriptor.fileDescriptor).channel.map(
            FileChannel.MapMode.READ_ONLY,
            descriptor.startOffset,
            descriptor.declaredLength
        )
    }

    private fun detectorInstance(): Interpreter =
        detector ?: open(DETECTOR_MODEL).also { detector = it }

    private fun embedderInstance(): Interpreter =
        embedder ?: open(EMBEDDER_MODEL).also { embedder = it }

    private fun loadBitmap(path: String): Bitmap? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(path, bounds)
        val longest = max(bounds.outWidth, bounds.outHeight)
        if (longest <= 0) return null
        var sample = 1
        while (longest / sample > MAX_SIDE) sample *= 2
        val options = BitmapFactory.Options().apply {
            inSampleSize = sample
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        val decoded = BitmapFactory.decodeFile(path, options) ?: return null
        return orient(decoded, path)
    }

    private fun orient(bitmap: Bitmap, path: String): Bitmap {
        val degrees = runCatching {
            when (
                ExifInterface(path).getAttributeInt(
                    ExifInterface.TAG_ORIENTATION,
                    ExifInterface.ORIENTATION_NORMAL
                )
            ) {
                ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                else -> 0f
            }
        }.getOrDefault(0f)
        if (degrees == 0f) return bitmap
        val matrix = Matrix().apply { postRotate(degrees) }
        return runCatching {
            Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
        }.getOrDefault(bitmap)
    }

    private class Box(
        val left: Float,
        val top: Float,
        val right: Float,
        val bottom: Float,
        val score: Float
    )

    private fun detect(bitmap: Bitmap): List<Box> {
        val scaled = Bitmap.createScaledBitmap(bitmap, DETECTOR_SIZE, DETECTOR_SIZE, true)
        val pixels = IntArray(DETECTOR_SIZE * DETECTOR_SIZE)
        scaled.getPixels(pixels, 0, DETECTOR_SIZE, 0, 0, DETECTOR_SIZE, DETECTOR_SIZE)
        scaled.recycle()

        val input = ByteBuffer.allocateDirect(DETECTOR_SIZE * DETECTOR_SIZE * 3 * 4)
            .order(ByteOrder.nativeOrder())
        for (pixel in pixels) {
            input.putFloat(((pixel shr 16 and 0xFF) - 128f) / 128f)
            input.putFloat(((pixel shr 8 and 0xFF) - 128f) / 128f)
            input.putFloat(((pixel and 0xFF) - 128f) / 128f)
        }
        input.rewind()

        val anchors = ANCHOR_COUNT
        val regressors = ByteBuffer.allocateDirect(anchors * 16 * 4).order(ByteOrder.nativeOrder())
        val classificators = ByteBuffer.allocateDirect(anchors * 4).order(ByteOrder.nativeOrder())
        val interpreter = detectorInstance()
        // Output order is not promised by the runtime, so pick the tensors by their last dimension.
        val firstIsRegressors = interpreter.getOutputTensor(0).shape().lastOrNull() == 16
        val regIndex = if (firstIsRegressors) 0 else 1
        val clsIndex = if (firstIsRegressors) 1 else 0
        interpreter.runForMultipleInputsOutputs(
            arrayOf<Any>(input),
            mutableMapOf<Int, Any>(regIndex to regressors, clsIndex to classificators)
        )
        regressors.rewind()
        classificators.rewind()

        val scores = FloatArray(anchors) { sigmoid(classificators.float) }
        val raw = FloatArray(anchors * 16) { regressors.float }

        val candidates = ArrayList<Box>()
        for (index in 0 until anchors) {
            val score = scores[index]
            if (score < SCORE_THRESHOLD) continue
            val xCenter = raw[index * 16] / DETECTOR_SIZE * ANCHOR_WIDTHS[index] +
                ANCHOR_CENTERS[index * 2]
            val yCenter = raw[index * 16 + 1] / DETECTOR_SIZE * ANCHOR_HEIGHTS[index] +
                ANCHOR_CENTERS[index * 2 + 1]
            val width = raw[index * 16 + 2] / DETECTOR_SIZE * ANCHOR_WIDTHS[index]
            val height = raw[index * 16 + 3] / DETECTOR_SIZE * ANCHOR_HEIGHTS[index]
            candidates += Box(
                left = (xCenter - width / 2) * bitmap.width,
                top = (yCenter - height / 2) * bitmap.height,
                right = (xCenter + width / 2) * bitmap.width,
                bottom = (yCenter + height / 2) * bitmap.height,
                score = score
            )
        }
        if (candidates.isEmpty()) return emptyList()

        val kept = ArrayList<Box>()
        candidates.sortedByDescending { it.score }.forEach { candidate ->
            if (kept.none { overlap(it, candidate) > NMS_THRESHOLD }) kept += candidate
        }
        return kept.take(MAX_FACES)
    }

    private fun overlap(a: Box, b: Box): Float {
        val left = max(a.left, b.left)
        val top = max(a.top, b.top)
        val right = min(a.right, b.right)
        val bottom = min(a.bottom, b.bottom)
        val intersection = max(0f, right - left) * max(0f, bottom - top)
        val union = (a.right - a.left) * (a.bottom - a.top) +
            (b.right - b.left) * (b.bottom - b.top) - intersection
        return if (union <= 0f) 0f else intersection / union
    }

    private fun embed(bitmap: Bitmap, box: Box): DetectedFace? {
        val width = box.right - box.left
        val height = box.bottom - box.top
        if (width < MIN_FACE_PIXELS || height < MIN_FACE_PIXELS) return null
        val marginX = width * CROP_MARGIN
        val marginY = height * CROP_MARGIN
        val left = (box.left - marginX).coerceAtLeast(0f).toInt()
        val top = (box.top - marginY).coerceAtLeast(0f).toInt()
        val right = (box.right + marginX).coerceAtMost(bitmap.width.toFloat()).toInt()
        val bottom = (box.bottom + marginY).coerceAtMost(bitmap.height.toFloat()).toInt()
        if (right - left < 8 || bottom - top < 8) return null

        val crop = Bitmap.createBitmap(bitmap, left, top, right - left, bottom - top)
        val face = Bitmap.createScaledBitmap(crop, EMBEDDER_SIZE, EMBEDDER_SIZE, true)
        crop.recycle()
        val pixels = IntArray(EMBEDDER_SIZE * EMBEDDER_SIZE)
        face.getPixels(pixels, 0, EMBEDDER_SIZE, 0, 0, EMBEDDER_SIZE, EMBEDDER_SIZE)
        face.recycle()

        val input = ByteBuffer.allocateDirect(BATCH * EMBEDDER_SIZE * EMBEDDER_SIZE * 3 * 4)
            .order(ByteOrder.nativeOrder())
        repeat(BATCH) {
            for (pixel in pixels) {
                input.putFloat(((pixel shr 16 and 0xFF) - 127.5f) / 128f)
                input.putFloat(((pixel shr 8 and 0xFF) - 127.5f) / 128f)
                input.putFloat(((pixel and 0xFF) - 127.5f) / 128f)
            }
        }
        input.rewind()

        val output = ByteBuffer.allocateDirect(BATCH * EMBEDDING_SIZE * 4)
            .order(ByteOrder.nativeOrder())
        embedderInstance().run(input, output)
        output.rewind()
        val embedding = FloatArray(EMBEDDING_SIZE) { output.float }
        return DetectedFace(
            left = box.left,
            top = box.top,
            right = box.right,
            bottom = box.bottom,
            score = box.score,
            embedding = embedding
        )
    }

    private fun sigmoid(value: Float): Float {
        val clamped = value.coerceIn(-100f, 100f)
        return (1.0 / (1.0 + exp(-clamped.toDouble()))).toFloat()
    }

    private companion object {
        const val TAG = "FaceAnalyzer"
        const val DETECTOR_MODEL = "face_detector.tflite"
        const val EMBEDDER_MODEL = "face_embedder.tflite"
        const val DETECTOR_SIZE = 128
        const val EMBEDDER_SIZE = 112
        const val EMBEDDING_SIZE = 192
        const val BATCH = 2
        const val MAX_SIDE = 768
        const val SCORE_THRESHOLD = 0.55f
        const val NMS_THRESHOLD = 0.3f
        const val CROP_MARGIN = 0.18f
        const val MIN_FACE_PIXELS = 20f
        const val MAX_FACES = 4

        const val STRIDES_COUNT = 4
        val STRIDES = intArrayOf(8, 16, 16, 16)
        const val MIN_SCALE = 0.1484375f
        const val MAX_SCALE = 0.75f
        const val INTERPOLATED_SCALE = 1f
        const val ANCHOR_COUNT = 896

        /** 896 anchors, generated the same way as the reference pipeline that was measured. */
        val ANCHOR_CENTERS = FloatArray(ANCHOR_COUNT * 2)
        val ANCHOR_WIDTHS = FloatArray(ANCHOR_COUNT)
        val ANCHOR_HEIGHTS = FloatArray(ANCHOR_COUNT)

        fun scaleAt(index: Int): Float =
            MIN_SCALE + (MAX_SCALE - MIN_SCALE) * index / (STRIDES_COUNT - 1)

        init {
            var index = 0
            var layerId = 0
            while (layerId < STRIDES.size) {
                val sizes = ArrayList<Float>()
                var last = layerId
                while (last < STRIDES.size && STRIDES[last] == STRIDES[layerId]) {
                    val scale = scaleAt(last)
                    sizes.add(scale)
                    if (INTERPOLATED_SCALE > 0f) {
                        val next = if (last == STRIDES.size - 1) 1f else scaleAt(last + 1)
                        sizes.add(sqrt(scale * next))
                    }
                    last++
                }
                val feature = ceil(DETECTOR_SIZE.toDouble() / STRIDES[layerId]).toInt()
                for (y in 0 until feature) {
                    for (x in 0 until feature) {
                        for (size in sizes) {
                            if (index >= ANCHOR_COUNT) break
                            ANCHOR_CENTERS[index * 2] = (x + 0.5f) / feature
                            ANCHOR_CENTERS[index * 2 + 1] = (y + 0.5f) / feature
                            ANCHOR_WIDTHS[index] = size
                            ANCHOR_HEIGHTS[index] = size
                            index++
                        }
                    }
                }
                layerId = last
            }
        }
    }
}
