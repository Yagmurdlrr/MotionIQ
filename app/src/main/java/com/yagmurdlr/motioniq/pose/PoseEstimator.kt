package com.yagmurdlr.motioniq.pose

import ai.onnxruntime.OnnxTensor
import ai.onnxruntime.OrtEnvironment
import ai.onnxruntime.OrtSession
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.Paint
import java.nio.FloatBuffer

data class PoseResult(val keypoints: List<Keypoint>)

class PoseEstimator(context: Context) : AutoCloseable {

    private val env = OrtEnvironment.getEnvironment()
    private val session: OrtSession
    private val inputName: String

    private val inW = 192
    private val inH = 256

    private val mean = floatArrayOf(123.675f, 116.28f, 103.53f)
    private val std = floatArrayOf(58.395f, 57.12f, 57.375f)

    private val crop = Bitmap.createBitmap(inW, inH, Bitmap.Config.ARGB_8888)
    private val canvas = Canvas(crop)
    private val paint = Paint(Paint.FILTER_BITMAP_FLAG)
    private val pixels = IntArray(inW * inH)
    private val input = FloatBuffer.allocate(3 * inW * inH)

    private var box: FloatArray? = null

    init {
        val modelBytes = context.assets.open("rtmpose_s.onnx").use { it.readBytes() }
        val options = OrtSession.SessionOptions().apply { setIntraOpNumThreads(4) }
        session = env.createSession(modelBytes, options)
        inputName = session.inputNames.first()
    }

    @Synchronized
    fun reset() {
        box = null
    }

    @Synchronized
    fun estimate(frame: Bitmap): PoseResult {
        val w = frame.width.toFloat()
        val h = frame.height.toFloat()
        val b = box ?: floatArrayOf(0f, 0f, w, h)

        val cx = (b[0] + b[2]) / 2f
        val cy = (b[1] + b[3]) / 2f
        var bw = (b[2] - b[0]) * 1.25f
        var bh = (b[3] - b[1]) * 1.25f
        val ratio = inW.toFloat() / inH
        if (bw > bh * ratio) bh = bw / ratio else bw = bh * ratio
        val scale = inW / bw

        val m = Matrix().apply {
            setScale(scale, scale)
            postTranslate(inW / 2f - cx * scale, inH / 2f - cy * scale)
        }
        canvas.drawColor(Color.BLACK)
        canvas.drawBitmap(frame, m, paint)

        crop.getPixels(pixels, 0, inW, 0, 0, inW, inH)
        input.rewind()
        val plane = inW * inH
        for (i in 0 until plane) {
            val p = pixels[i]
            val r = ((p shr 16) and 0xFF).toFloat()
            val g = ((p shr 8) and 0xFF).toFloat()
            val bl = (p and 0xFF).toFloat()
            input.put(i, (bl - mean[0]) / std[0])
            input.put(plane + i, (g - mean[1]) / std[1])
            input.put(2 * plane + i, (r - mean[2]) / std[2])
        }
        input.rewind()

        val keypoints = ArrayList<Keypoint>(17)
        OnnxTensor.createTensor(env, input, longArrayOf(1, 3, inH.toLong(), inW.toLong())).use { tensor ->
            session.run(mapOf(inputName to tensor)).use { result ->
                @Suppress("UNCHECKED_CAST")
                val simccX = (result.get(0).value as Array<Array<FloatArray>>)[0]
                @Suppress("UNCHECKED_CAST")
                val simccY = (result.get(1).value as Array<Array<FloatArray>>)[0]

                for (k in 0 until 17) {
                    val (ix, vx) = argMax(simccX[k])
                    val (iy, vy) = argMax(simccY[k])
                    val px = (ix / 2f - inW / 2f) / scale + cx
                    val py = (iy / 2f - inH / 2f) / scale + cy
                    val score = 0.5f * (vx + vy)
                    keypoints.add(Keypoint(px / w, py / h, score))
                }
            }
        }

        updateBox(keypoints, w, h)
        return PoseResult(keypoints)
    }

    private fun updateBox(kps: List<Keypoint>, w: Float, h: Float) {
        val meanScore = kps.map { it.score }.average()
        if (meanScore < 0.3) {
            box = null
            return
        }
        val good = kps.filter { it.score > 0.3f }
        val x1 = good.minOf { it.x } * w
        val x2 = good.maxOf { it.x } * w
        val y1 = good.minOf { it.y } * h
        val y2 = good.maxOf { it.y } * h
        val mx = (x2 - x1) * 0.1f
        val my = (y2 - y1) * 0.1f
        box = floatArrayOf(
            (x1 - mx).coerceAtLeast(0f), (y1 - my).coerceAtLeast(0f),
            (x2 + mx).coerceAtMost(w), (y2 + my).coerceAtMost(h)
        )
    }

    private fun argMax(values: FloatArray): Pair<Int, Float> {
        var best = 0
        for (i in 1 until values.size) if (values[i] > values[best]) best = i
        return best to values[best]
    }

    override fun close() {
        session.close()
    }
}

fun PoseResult.toPose(mirror: Boolean): Pose {
    val k = keypoints
    fun pt(i: Int): Keypoint = if (mirror) k[i].copy(x = 1f - k[i].x) else k[i]

    val leftLeg = minOf(k[11].score, k[13].score, k[15].score)
    val rightLeg = minOf(k[12].score, k[14].score, k[16].score)
    val s = if (leftLeg >= rightLeg) 0 else 1
    return Pose(
        head = pt(0),
        shoulder = pt(5 + s),
        elbow = pt(7 + s),
        wrist = pt(9 + s),
        hip = pt(11 + s),
        knee = pt(13 + s),
        ankle = pt(15 + s),
        toe = pt(15 + s)
    )
}
