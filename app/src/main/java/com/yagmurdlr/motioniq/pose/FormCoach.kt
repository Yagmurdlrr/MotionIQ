package com.yagmurdlr.motioniq.pose

import kotlin.math.abs
import kotlin.math.atan2

enum class FormIssue(val message: String) {
    TOO_SHALLOW("Biraz daha aşağı in"),
    LEAN_FORWARD("Gövdeni dik tut"),
    TOO_FAST("Biraz daha yavaş")
}

class FormCoach(
    private val downThreshold: Float,
    private val upThreshold: Float,
    private val maxLean: Float,
    private val shallowLimit: Float = 82f,
    private val minAttemptMillis: Long = 500,
    private val minRepMillis: Long = 450
) {
    private var inRep = false
    private var waiting = false
    private var repStart = 0L
    private var deepest = 0f
    private var maxLeanInRep = 0f

    fun update(value: Float?, lean: Float?, repFinished: Boolean, reliable: Boolean, timeMillis: Long): FormIssue? {
        if (repFinished && inRep) {
            val issue = when {
                maxLeanInRep > maxLean -> FormIssue.LEAN_FORWARD
                timeMillis - repStart < minRepMillis -> FormIssue.TOO_FAST
                else -> null
            }
            inRep = false
            waiting = false
            return issue
        }
        if (!reliable || value == null) {
            inRep = false
            waiting = false
            return null
        }
        if (!inRep || (waiting && value < upThreshold)) {
            if (value < upThreshold) {
                inRep = true
                waiting = false
                repStart = timeMillis
                deepest = value
                maxLeanInRep = lean ?: 0f
            } else {
                inRep = false
            }
            return null
        }
        deepest = minOf(deepest, value)
        if (lean != null) maxLeanInRep = maxOf(maxLeanInRep, lean)
        if (value > upThreshold) {
            if (deepest >= downThreshold) {
                inRep = false
                val attempted = deepest <= shallowLimit && timeMillis - repStart >= minAttemptMillis
                return if (attempted) FormIssue.TOO_SHALLOW else null
            }
            waiting = true
        }
        return null
    }
}

fun PoseResult.torsoLean(imageAspect: Float, minConfidence: Float = 0.5f): Float? {
    fun side(shoulder: Int, hip: Int): Float? {
        val s = keypoints[shoulder]
        val h = keypoints[hip]
        if (minOf(s.score, h.score) < minConfidence) return null
        val dx = abs(s.x - h.x) * imageAspect
        val dy = abs(h.y - s.y)
        return Math.toDegrees(atan2(dx, dy).toDouble()).toFloat()
    }
    return listOfNotNull(side(5, 11), side(6, 12)).minOrNull()
}
