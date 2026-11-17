package com.yagmurdlr.motioniq.pose

data class Keypoint(
    val x: Float,
    val y: Float,
    val score: Float = 1f
)

data class Pose(
    val head: Keypoint,      // baş
    val shoulder: Keypoint,  // omuz
    val elbow: Keypoint,     // dirsek
    val wrist: Keypoint,     // bilek
    val hip: Keypoint,       // kalça
    val knee: Keypoint,      // diz
    val ankle: Keypoint,     // ayak bileği
    val toe: Keypoint        // ayak ucu
) {
    val bones: List<Pair<Keypoint, Keypoint>>
        get() = listOf(
            head to shoulder,   //boyun
            shoulder to hip,    // gövde
            hip to knee,        // uyluk
            knee to ankle,      // baldır
            ankle to toe,       // ayak
            shoulder to elbow,  // üst kol
            elbow to wrist      // ön kol
        )

    val allPoints: List<Keypoint>
        get() = listOf(head, shoulder, elbow, wrist, hip, knee, ankle, toe)
}

val fakeSquatPose = Pose(
    head = Keypoint(0.56f, 0.31f),
    shoulder = Keypoint(0.54f, 0.38f),
    elbow = Keypoint(0.67f, 0.43f),
    wrist = Keypoint(0.80f, 0.43f),
    hip = Keypoint(0.41f, 0.57f),
    knee = Keypoint(0.64f, 0.62f),
    ankle = Keypoint(0.60f, 0.81f),
    toe = Keypoint(0.70f, 0.83f)
)