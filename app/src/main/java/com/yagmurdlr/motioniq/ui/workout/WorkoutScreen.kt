package com.yagmurdlr.motioniq.ui.workout

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.yagmurdlr.motioniq.pose.RepCounter
import com.yagmurdlr.motioniq.pose.blendPoses
import com.yagmurdlr.motioniq.pose.fakeSquatPose
import com.yagmurdlr.motioniq.pose.fakeStandingPose
import com.yagmurdlr.motioniq.pose.kneeAngle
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
    onFinish: (Int, Int) -> Unit
) {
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

    var cameraAspectRatio by remember {//kutunun oranını tutar başka telefonlar değişimi
        mutableFloatStateOf(1f)
    }

    val infiniteTransition = rememberInfiniteTransition(label = "squat")

    val squatProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500),
            repeatMode = RepeatMode.Reverse//ters yönde tekrarlama 0->1, 1->0
        ),
        label = "squatProgress"
    )

    val currentPose = blendPoses(fakeStandingPose, fakeSquatPose, squatProgress)

    val currentKneeAngle = kneeAngle(currentPose, cameraAspectRatio)

    val repCounter = remember {
        RepCounter()
    }

    var repCount by remember {
        mutableIntStateOf(0)
    }

    var elapsedSeconds by remember {
        mutableIntStateOf(0)
    }

    LaunchedEffect(currentKneeAngle) {
        val repFinished = repCounter.update(currentKneeAngle)
        if (repFinished) {
            repCount = repCount + 1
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
            IconButton(onClick = onBack) {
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
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(20.dp))
                .background(PanelDark)
                .onSizeChanged { size ->
                    cameraAspectRatio = size.width.toFloat() / size.height//her telefon oranına göre hesaplama
                },
            contentAlignment = Alignment.Center
        ) {

            if (hasCameraPermission) {
                CameraPreview(
                    modifier = Modifier.fillMaxSize()
                )
                SkeletonOverlay(
                    pose = currentPose,
                    modifier = Modifier.fillMaxSize()
                )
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
            WorkoutStat(
                label = "Diz açısı",
                value = "${currentKneeAngle.roundToInt()}°",
                modifier = Modifier.weight(1f)
            )
            WorkoutStat(
                label = "Süre",
                value = formatDuration(elapsedSeconds),
                modifier = Modifier.weight(1f)
            )
        }

        Button(
            onClick = { onFinish(repCount, elapsedSeconds) },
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

fun formatDuration(totalSeconds: Int): String {
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return "$minutes:" + seconds.toString().padStart(2, '0')
}
