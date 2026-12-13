package com.yagmurdlr.motioniq.pose

enum class Reliability { HIGH, LOW }

class ReliableRepCounter(
    private val downThreshold: Float = 100f,
    private val upThreshold: Float = 160f,
    private val minConfidence: Float = 0.5f,
    private val maxJump: Float = 40f,
    private val maxJumpPerSecond: Float = 1200f,
    private val smoothWindow: Int = 3,
    private val startMillis: Long = 330,
    private val confirmMillis: Long = 100,
    private val reliabilityWindow: Int = 30
) {
    private enum class State { WAITING, UP, DOWN }

    private var state = State.WAITING
    private var streakSince: Long? = null
    private var lastAcceptedTime: Long = 0L
    private var rejectedInRow = 0
    private val recentAngles = ArrayDeque<Float>()
    private val recentValid = ArrayDeque<Boolean>()

    var smoothedAngle: Float? = null
        private set

    val reliability: Reliability
        get() {
            if (recentValid.isEmpty()) return Reliability.HIGH
            val ratio = recentValid.count { it }.toFloat() / recentValid.size
            return if (ratio >= 0.7f) Reliability.HIGH else Reliability.LOW
        }

    fun update(angle: Float, confidence: Float, timeMillis: Long = System.currentTimeMillis()): Boolean {
        val valid = isValid(angle, confidence, timeMillis)
        recordValidity(valid)

        if (!valid) {
            streakSince = null
            return false
        }

        recentAngles.addLast(angle)
        if (recentAngles.size > smoothWindow) recentAngles.removeFirst()
        val smooth = median(recentAngles)
        smoothedAngle = smooth

        fun held(condition: Boolean, needed: Long): Boolean {
            if (!condition) { streakSince = null; return false }
            val since = streakSince ?: timeMillis.also { streakSince = it }
            return timeMillis - since >= needed
        }

        when (state) {
            State.WAITING -> if (held(smooth > upThreshold, startMillis)) {
                state = State.UP; streakSince = null
            }
            State.UP -> if (held(smooth < downThreshold, confirmMillis)) {
                state = State.DOWN; streakSince = null
            }
            State.DOWN -> if (held(smooth > upThreshold, confirmMillis)) {
                state = State.UP; streakSince = null
                return true
            }
        }
        return false
    }

    private fun isValid(angle: Float, confidence: Float, timeMillis: Long): Boolean {
        if (angle.isNaN() || confidence < minConfidence) return false
        if (recentAngles.size >= 3) {
            val elapsed = (timeMillis - lastAcceptedTime).coerceAtLeast(0L)
            val allowed = maxOf(maxJump, maxJumpPerSecond * elapsed / 1000f)
            if (kotlin.math.abs(angle - median(recentAngles)) > allowed) {
                rejectedInRow++
                if (rejectedInRow < 3) return false
                recentAngles.clear()
            }
        }
        rejectedInRow = 0
        lastAcceptedTime = timeMillis
        return true
    }

    private fun recordValidity(valid: Boolean) {
        recentValid.addLast(valid)
        if (recentValid.size > reliabilityWindow) recentValid.removeFirst()
    }

    private fun median(values: Collection<Float>): Float {
        val sorted = values.sorted()
        val mid = sorted.size / 2
        return if (sorted.size % 2 == 1) sorted[mid] else (sorted[mid - 1] + sorted[mid]) / 2f
    }
}

fun legConfidence(pose: Pose): Float =
    minOf(pose.hip.score, pose.knee.score, pose.ankle.score)
