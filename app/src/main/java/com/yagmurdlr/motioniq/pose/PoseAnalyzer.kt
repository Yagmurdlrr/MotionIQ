package com.yagmurdlr.motioniq.pose

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Matrix
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy

data class FrameResult(val pose: PoseResult, val imageAspect: Float, val fps: Float)

class PoseAnalyzer(
    private val context: Context,
    private val onResult: (FrameResult) -> Unit
) : ImageAnalysis.Analyzer {

    private var estimator: PoseEstimator? = null

    private var lastTime = 0L
    private var fps = 0f

    override fun analyze(image: ImageProxy) {
        try {
            val est = estimator ?: PoseEstimator(context).also { estimator = it }
            val frame = image.toUprightBitmap()
            val result = est.estimate(frame)

            val now = System.currentTimeMillis()
            if (lastTime != 0L) {
                val instant = 1000f / (now - lastTime).coerceAtLeast(1)
                fps = if (fps == 0f) instant else fps * 0.9f + instant * 0.1f
            }
            lastTime = now

            onResult(FrameResult(result, frame.width.toFloat() / frame.height, fps))
        } finally {
            image.close()
        }
    }

    fun close() {
        estimator?.close()
        estimator = null
    }
}

private fun ImageProxy.toUprightBitmap(): Bitmap {
    val bitmap = toBitmap()
    val rotation = imageInfo.rotationDegrees
    if (rotation == 0) return bitmap
    val m = Matrix().apply { postRotate(rotation.toFloat()) }
    return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, m, true)
}
