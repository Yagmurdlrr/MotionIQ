package com.yagmurdlr.motioniq.pose//tekrar sayıcı

enum class SquatPhase {
    UP,    // ayakta
    DOWN   // aşağıda
}

class RepCounter(
    private val downThreshold: Float = 110f, // bunun altı = aşağıda
    private val upThreshold: Float = 160f   // bunun üstü = ayakta
) {
    var phase = SquatPhase.UP
        private set

    fun update(kneeAngle: Float): Boolean {
        when (phase) {
            SquatPhase.UP -> {
                if (kneeAngle < downThreshold) {
                    phase = SquatPhase.DOWN
                }
            }
            SquatPhase.DOWN -> {
                if (kneeAngle > upThreshold) {
                    phase = SquatPhase.UP
                    return true
                }
            }
        }
        return false
    }
}