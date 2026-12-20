package com.yagmurdlr.motioniq.pose

import kotlin.math.abs
import kotlin.math.atan2

enum class Measure { ANGLE, DEPTH }

enum class Joint(
    val label: String,
    val left: Triple<Int, Int, Int>,
    val right: Triple<Int, Int, Int>,
    val measure: Measure = Measure.ANGLE,
    val unit: String = "°"
) {
    KNEE("Diz açısı", Triple(11, 13, 15), Triple(12, 14, 16)),
    HIP("Kalça açısı", Triple(5, 11, 13), Triple(6, 12, 14)),
    ELBOW("Dirsek açısı", Triple(5, 7, 9), Triple(6, 8, 10)),
    SHOULDER("Omuz açısı", Triple(11, 5, 7), Triple(12, 6, 8)),
    THIGH_DEPTH("Derinlik", Triple(11, 13, 15), Triple(12, 14, 16), Measure.DEPTH, "")
}

data class ExerciseConfig(
    val id: String,
    val joint: Joint,
    val downThreshold: Float,
    val upThreshold: Float,
    val inverted: Boolean = false,
    val maxLean: Float = 45f
) {
    fun toCounterAngle(angle: Float): Float = if (inverted) 180f - angle else angle
    fun fromCounterAngle(angle: Float): Float = if (inverted) 180f - angle else angle

    fun newCounter(): ReliableRepCounter =
        if (inverted) ReliableRepCounter(downThreshold = 180f - upThreshold, upThreshold = 180f - downThreshold)
        else ReliableRepCounter(downThreshold = downThreshold, upThreshold = upThreshold)

    fun newFormCoach(): FormCoach? =
        if (joint.measure == Measure.DEPTH) FormCoach(downThreshold, upThreshold, maxLean) else null
}

val exerciseConfigs = listOf(
    ExerciseConfig("squat", Joint.THIGH_DEPTH, downThreshold = 60f, upThreshold = 85f),
    ExerciseConfig("lunge", Joint.THIGH_DEPTH, downThreshold = 60f, upThreshold = 85f, maxLean = 25f)
)

fun configFor(exerciseId: String): ExerciseConfig =
    exerciseConfigs.find { it.id == exerciseId } ?: exerciseConfigs.first()

fun PoseResult.jointAngle(joint: Joint, imageAspect: Float, minConfidence: Float = 0.5f): Pair<Float, Float> {
    fun side(t: Triple<Int, Int, Int>): Pair<Float, Float> {
        val a = keypoints[t.first]
        val b = keypoints[t.second]
        val c = keypoints[t.third]
        val conf = minOf(a.score, b.score, c.score)
        if (joint.measure == Measure.DEPTH) {
            return (b.y - a.y) / maxOf(c.y - b.y, 0.001f) * 100f to conf
        }
        val d1 = atan2(a.y - b.y, (a.x - b.x) * imageAspect)
        val d2 = atan2(c.y - b.y, (c.x - b.x) * imageAspect)
        var deg = abs(Math.toDegrees((d1 - d2).toDouble()).toFloat())
        if (deg > 180f) deg = 360f - deg
        return deg to conf
    }
    val l = side(joint.left)
    val r = side(joint.right)
    val good = listOf(l, r).filter { it.second >= minConfidence }
    return if (good.isNotEmpty()) good.minOf { it.first } to good.maxOf { it.second }
    else (if (l.second >= r.second) l else r)
}
