package com.yagmurdlr.motioniq.pose

import kotlin.math.abs
import kotlin.math.atan2

fun angleAt(
    a: Keypoint,
    b: Keypoint,
    c: Keypoint,
    aspectRatio: Float = 1f
): Float {

    val line1X = (a.x - b.x) * aspectRatio
    val line1Y = a.y - b.y

    val line2X = (c.x - b.x) * aspectRatio
    val line2Y = c.y - b.y

    val direction1 = atan2(line1Y, line1X)
    val direction2 = atan2(line2Y, line2X)

    var degrees = Math.toDegrees((direction1 - direction2).toDouble()).toFloat()//derece çevirme

    degrees = abs(degrees)
    if (degrees > 180f) {
        degrees = 360f - degrees
    }
    return degrees
}

fun kneeAngle(pose: Pose, aspectRatio: Float = 1f): Float {
    return angleAt(pose.hip, pose.knee, pose.ankle, aspectRatio)
}