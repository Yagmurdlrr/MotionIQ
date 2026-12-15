package com.yagmurdlr.motioniq.pose

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Matrix
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.camera.lifecycle.ProcessCameraProvider

data class FrameResult(val pose: PoseResult, val imageAspect: Float, val fps: Float)

class PoseAnalyzer(
    private val context: Context,
    private val onResult: (FrameResult) -> Unit
) : ImageAnalysis.Analyzer {

    private var started = false

    private var lastTime = 0L
    private var fps = 0f

    @Volatile
    var paused = false

    override fun analyze(image: ImageProxy) {
        if (paused) {
            image.close()
            return
        }
        try {
            val est = PoseModel.get(context)
            if (!started) {
                est.reset()
                started = true
            }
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
        paused = true
    }
}

object PoseModel {
    @Volatile
    private var instance: PoseEstimator? = null

    fun get(context: Context): PoseEstimator =
        instance ?: synchronized(this) {
            instance ?: PoseEstimator(context.applicationContext).also { instance = it }
        }

    fun preload(context: Context) {
        val app = context.applicationContext
        Thread { get(app) }.start()
        ProcessCameraProvider.getInstance(app)
    }
}

private fun ImageProxy.toUprightBitmap(): Bitmap {
    val bitmap = toBitmap()
    val rotation = imageInfo.rotationDegrees
    if (rotation == 0) return bitmap
    val m = Matrix().apply { postRotate(rotation.toFloat()) }
    return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, m, true)
}
