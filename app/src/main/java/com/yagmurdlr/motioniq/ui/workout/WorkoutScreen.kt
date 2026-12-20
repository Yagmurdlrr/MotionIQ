package com.yagmurdlr.motioniq.ui.workout

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.width
import com.yagmurdlr.motioniq.pose.Measure
import androidx.compose.material3.TextButton
import androidx.compose.foundation.layout.Spacer
import java.util.concurrent.Executors
import com.yagmurdlr.motioniq.pose.toPose
import com.yagmurdlr.motioniq.pose.PoseAnalyzer
import com.yagmurdlr.motioniq.pose.FrameResult
import androidx.compose.runtime.DisposableEffect
import com.yagmurdlr.motioniq.ui.theme.WarningBg
import com.yagmurdlr.motioniq.ui.theme.Warning
import com.yagmurdlr.motioniq.ui.theme.ReliableGreenBg
import com.yagmurdlr.motioniq.ui.theme.ReliableGreen
import androidx.compose.foundation.shape.CircleShape
import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.yagmurdlr.motioniq.pose.Reliability
import com.yagmurdlr.motioniq.pose.ReliableRepCounter
import com.yagmurdlr.motioniq.pose.configFor
import com.yagmurdlr.motioniq.pose.jointAngle
import com.yagmurdlr.motioniq.pose.torsoLean
import com.yagmurdlr.motioniq.ui.home.exercises
import com.yagmurdlr.motioniq.ui.theme.CameraDark
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

private val PanelDark = Color(0xFF1A1E33)
private val TextMuted = Color(0xFFA3A8C3)

@Composable
fun WorkoutScreen(
    exerciseId: String,
    onBack: () -> Unit,
    onFinish: (Int, Int, Int) -> Unit
) {
    val exerciseConfig = remember(exerciseId) { configFor(exerciseId) }

    val exerciseName = exercises.find {
        it.id == exerciseId
    }?.name ?: "Egzersiz"

    val context = LocalContext.current

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context, Manifest.permission.CAMERA
            ) ==
                    PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
    }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    var frameResult by remember { mutableStateOf<FrameResult?>(null) }

    val analysisExecutor = remember { Executors.newSingleThreadExecutor() }
    val mainExecutor = remember { ContextCompat.getMainExecutor(context) }
    val poseAnalyzer = remember {
        PoseAnalyzer(context.applicationContext) { result ->
            mainExecutor.execute { frameResult = result }
        }
    }
    val voiceCoach = remember { VoiceCoach(context) }
    var voiceOn by remember { mutableStateOf(true) }

    DisposableEffect(Unit) {
        onDispose {
            voiceCoach.shutdown()
            analysisExecutor.execute { poseAnalyzer.close() }
            analysisExecutor.shutdown()
        }
    }

    val currentPose = frameResult?.pose?.toPose(mirror = true)
    val imageAspect = frameResult?.imageAspect ?: 0.75f

    val repCounter = remember {
        exerciseConfig.newCounter()
    }

    var reliability by remember {
        mutableStateOf(Reliability.HIGH)
    }

    var displayAngle by remember {
        mutableStateOf<Float?>(null)
    }

    var repCount by remember {
        mutableIntStateOf(0)
    }

    var elapsedSeconds by remember {
        mutableIntStateOf(0)
    }

    val formCoach = remember { exerciseConfig.newFormCoach() }

    var totalFrames by remember { mutableIntStateOf(0) }
    var reliableFrames by remember { mutableIntStateOf(0) }

    var feedback by remember {
        mutableStateOf<String?>(null)
    }

    var feedbackId by remember {
        mutableIntStateOf(0)
    }

    LaunchedEffect(frameResult) {
        val result = frameResult ?: return@LaunchedEffect
        val (angle, confidence) = result.pose.jointAngle(exerciseConfig.joint, imageAspect)
        val repFinished = repCounter.update(exerciseConfig.toCounterAngle(angle), confidence)
        if (repFinished) {
            repCount = repCount + 1
            voiceCoach.sayRep(repCount)
        }
        val newReliability = repCounter.reliability
        if (newReliability == Reliability.LOW && reliability == Reliability.HIGH) {
            voiceCoach.warnLowConfidence()
        }
        val reliableNow = confidence >= 0.5f && newReliability == Reliability.HIGH
        totalFrames = totalFrames + 1
        if (reliableNow) reliableFrames = reliableFrames + 1
        val issue = formCoach?.update(
            value = repCounter.smoothedAngle,
            lean = result.pose.torsoLean(imageAspect),
            repFinished = repFinished,
            reliable = reliableNow,
            timeMillis = System.currentTimeMillis()
        )
        if (issue != null) {
            feedback = issue.message
            feedbackId = feedbackId + 1
            voiceCoach.sayFeedback(issue.message)
        }
        reliability = newReliability
        displayAngle = repCounter.smoothedAngle?.let { exerciseConfig.fromCounterAngle(it) }
    }

    LaunchedEffect(feedbackId) {
        if (feedback != null) {
            delay(2500)
            feedback = null
        }
    }

    LaunchedEffect(Unit) {
        while (true) {
            delay(1000)
            elapsedSeconds = elapsedSeconds + 1
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CameraDark)
            .systemBarsPadding()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = {
                poseAnalyzer.paused = true
                onBack()
            }) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Geri",
                    tint = Color.White
                )
            }
            Text(
                exerciseName,
                color = Color.White,
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(modifier = Modifier.weight(1f))
            TextButton(onClick = {
                voiceOn = !voiceOn
                voiceCoach.enabled = voiceOn
            }) {
                Text(
                    if (voiceOn) "🔊 Ses açık" else "🔇 Ses kapalı",
                    color = Color.White,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(20.dp))
                .background(PanelDark),
            contentAlignment = Alignment.Center
        ) {

            if (hasCameraPermission) {
                CameraPreview(
                    modifier = Modifier.fillMaxSize(),
                    analyzer = poseAnalyzer,
                    analysisExecutor = analysisExecutor
                )
                currentPose?.takeIf { pose -> pose.allPoints.map { it.score }.average() >= 0.3 }?.let { pose ->
                    SkeletonOverlay(
                        pose = pose,
                        modifier = Modifier.fillMaxSize(),
                        imageAspect = imageAspect
                    )
                }
                val result = frameResult
                if (result == null) {
                    Text(
                        "Yapay zekâ hazırlanıyor…",
                        color = Color.White,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .background(Color(0x99000000), CircleShape)
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                } else {
                    ReliabilityBadge(
                        reliability = reliability,
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(12.dp)
                    )
                    feedback?.let { message ->
                        FeedbackBanner(
                            message = message,
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .padding(top = 64.dp)
                        )
                    }
                    Text(
                        "${result.fps.roundToInt()} FPS",
                        color = Color.White,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(12.dp)
                            .background(Color(0x99000000), CircleShape)
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            } else {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(24.dp)
                ) {
                    Text(
                        "Hareketlerini analiz edebilmek için kamera iznine ihtiyacımız var.",
                        color = TextMuted,
                        textAlign = TextAlign.Center
                    )
                    Button(
                        onClick = {
                            permissionLauncher.launch(Manifest.permission.CAMERA)
                        }
                    ) {
                        Text("Kameraya izin ver")
                    }
                }
            }
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            WorkoutStat(
                label = "Tekrar",
                value = "$repCount",
                modifier = Modifier.weight(1f)
            )
            if (exerciseConfig.joint.measure == Measure.DEPTH) {
                DepthGauge(
                    value = displayAngle,
                    downThreshold = exerciseConfig.downThreshold,
                    upThreshold = exerciseConfig.upThreshold,
                    modifier = Modifier.weight(1f)
                )
            } else {
                WorkoutStat(
                    label = exerciseConfig.joint.label,
                    value = displayAngle?.let { "${it.roundToInt()}${exerciseConfig.joint.unit}" } ?: "–",
                    modifier = Modifier.weight(1f)
                )
            }
            WorkoutStat(
                label = "Süre",
                value = formatDuration(elapsedSeconds),
                modifier = Modifier.weight(1f)
            )
        }

        Button(
            onClick = {
                poseAnalyzer.paused = true
                val percent = if (totalFrames == 0) 0 else (100f * reliableFrames / totalFrames).roundToInt()
                onFinish(repCount, elapsedSeconds, percent)
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFFEF4444)
            )
        ) {
            Text("Seansı bitir")
        }
    }
}

@Composable
fun WorkoutStat(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .background(
                PanelDark,
                RoundedCornerShape(16.dp)
            )
            .padding(14.dp)
    ) {
        Text(
            label,
            color = TextMuted,
            style = MaterialTheme.typography.bodyMedium
        )
        Text(
            value,
            color = Color.White,
            fontSize = 30.sp,
            fontWeight = FontWeight.ExtraBold
        )
    }
}

@Composable
fun DepthGauge(value: Float?, downThreshold: Float, upThreshold: Float, modifier: Modifier = Modifier) {
    val top = upThreshold + 15f
    val bottom = downThreshold - 20f
    val fraction = value?.let { ((top - it) / (top - bottom)).coerceIn(0f, 1f) } ?: 0f
    val target = (top - downThreshold) / (top - bottom)
    val deepEnough = value != null && value < downThreshold
    val status = when {
        value == null -> "–"
        deepEnough -> "Tam ✓"
        value < upThreshold -> "İniyor"
        else -> "Ayakta"
    }
    Column(
        modifier = modifier
            .background(PanelDark, RoundedCornerShape(16.dp))
            .padding(14.dp)
    ) {
        Text("Derinlik", color = TextMuted, style = MaterialTheme.typography.bodyMedium)
        Text(
            status,
            color = if (deepEnough) ReliableGreen else Color.White,
            fontSize = 22.sp,
            fontWeight = FontWeight.ExtraBold
        )
        Spacer(modifier = Modifier.height(8.dp))
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .background(Color(0x33FFFFFF), CircleShape)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(fraction)
                    .background(if (deepEnough) ReliableGreen else Color(0xFFFFD600), CircleShape)
            )
            Box(
                modifier = Modifier
                    .offset(x = maxWidth * target)
                    .width(2.dp)
                    .fillMaxHeight()
                    .background(Color.White)
            )
        }
    }
}

fun formatDuration(totalSeconds: Int): String {
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return "$minutes:" + seconds.toString().padStart(2, '0')
}

@Composable
fun FeedbackBanner(message: String, modifier: Modifier = Modifier) {
    Text(
        text = message,
        color = Color.White,
        fontWeight = FontWeight.Bold,
        style = MaterialTheme.typography.titleMedium,
        textAlign = TextAlign.Center,
        modifier = modifier
            .background(Color(0xE6F59E0B), CircleShape)
            .padding(horizontal = 18.dp, vertical = 10.dp)
    )
}

@Composable
fun ReliabilityBadge(reliability: Reliability, modifier: Modifier = Modifier) {
    val (text, textColor, bgColor) = when (reliability) {
        Reliability.HIGH -> Triple("● Güven yüksek", ReliableGreen, ReliableGreenBg)
        Reliability.LOW -> Triple("⚠ Seni net göremiyorum, tüm vücudun kadrajda olsun", Warning, WarningBg)
    }
    Text(
        text = text,
        color = textColor,
        fontWeight = FontWeight.Bold,
        style = MaterialTheme.typography.bodyMedium,
        textAlign = TextAlign.Center,
        modifier = modifier
            .background(bgColor, CircleShape)
            .padding(horizontal = 14.dp, vertical = 8.dp)
    )
}
