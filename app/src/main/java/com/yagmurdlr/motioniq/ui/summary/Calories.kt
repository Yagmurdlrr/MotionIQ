package com.yagmurdlr.motioniq.ui.summary

import com.yagmurdlr.motioniq.data.UserProfile
import kotlin.math.roundToInt

fun metFor(exerciseId: String): Float = when (exerciseId) {
    "squat", "lunge" -> 3.8f
    else -> 3.5f
}

fun restingKcalPerDay(profile: UserProfile): Float? {
    val height = profile.heightCm ?: return null
    val age = profile.age ?: return null
    val base = 10f * profile.weightKg + 6.25f * height - 5f * age
    return when (profile.sex) {
        "male" -> base + 5f
        "female" -> base - 161f
        else -> null
    }
}

fun bodyMassIndex(profile: UserProfile): Float? {
    val heightM = (profile.heightCm ?: return null) / 100f
    return profile.weightKg / (heightM * heightM)
}

fun bmiCategory(bmi: Float): String = when {
    bmi < 18.5f -> "Zayıf"
    bmi < 25f -> "Normal"
    bmi < 30f -> "Fazla kilolu"
    else -> "Obez"
}

fun estimateKcal(durationSeconds: Int, profile: UserProfile?, exerciseId: String): Int {
    val hours = durationSeconds / 3600f
    val restingPerHour = profile?.let { restingKcalPerDay(it) }?.div(24f) ?: (profile?.weightKg ?: 70f)
    return (metFor(exerciseId) * restingPerHour * hours).roundToInt()
}
