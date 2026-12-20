package com.yagmurdlr.motioniq.ui.home

import com.yagmurdlr.motioniq.ui.theme.OnPrimary
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.yagmurdlr.motioniq.ui.components.AccentGradient
import com.yagmurdlr.motioniq.ui.components.StatusChip
import com.yagmurdlr.motioniq.ui.components.glass
import com.yagmurdlr.motioniq.ui.theme.ReliableGreen
import com.yagmurdlr.motioniq.ui.theme.ReliableGreenBg
import com.yagmurdlr.motioniq.ui.theme.Surface
import com.yagmurdlr.motioniq.ui.theme.SurfaceStrong
import com.yagmurdlr.motioniq.ui.theme.Primary
import com.yagmurdlr.motioniq.ui.theme.PrimarySoft

data class Exercise(
    val id: String, val name: String, val description: String
)

val exercises = listOf(
    Exercise(
        id = "squat", name = "Squat", description = "Kalça derinliği · yandan veya önden"
    ), Exercise(
        id = "lunge", name = "Lunge", description = "Kalça derinliği · yandan veya önden"
    )
)

fun exerciseDisplayName(id: String): String =
    exercises.find { it.id == id }?.name ?: id

@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    onExerciseClick: (String) -> Unit = {},
    homeViewModel: HomeViewModel = viewModel()
) {

    val weeklySessions by homeViewModel.weeklySessions.collectAsState(initial = emptyList())

    val profile by homeViewModel.profile.collectAsState(initial = null)
    val displayName = profile?.name?.takeIf { it.isNotBlank() } ?: "Sporcu"
    val weeklyGoal = profile?.weeklyGoal ?: 5

    val sessionCount = weeklySessions.size
    val totalReps = weeklySessions.sumOf { it.reps }
    val totalKcal = weeklySessions.sumOf { it.kcal }

    var showManualDialog by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        HomeHeader(userName = displayName)
        WeeklySummaryCard(
            sessions = sessionCount,
            reps = totalReps,
            kcal = totalKcal,
            weeklyGoal = weeklyGoal
        )


        Text(
            text = "Egzersiz seç",
            fontSize = 20.sp,
            fontWeight = FontWeight.ExtraBold,
            style = MaterialTheme.typography.titleMedium
        )

        exercises.forEach { exercise ->
            ExerciseCard(
                exercise = exercise, onClick = { onExerciseClick(exercise.id) })
        }

        Text(
            text = "+ Manuel seans ekle",
            color = Primary,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .glass()
                .border(1.5.dp, Primary, RoundedCornerShape(24.dp))
                .clickable { showManualDialog = true }
                .padding(16.dp)
        )

        TipCard()
    }

    if (showManualDialog) {
        ManualSessionDialog(
            onDismiss = { showManualDialog = false },
            onSave = { exerciseId, reps, minutes ->
                homeViewModel.addManualSession(exerciseId, reps, minutes, profile?.weightKg ?: 70f)
                showManualDialog = false
            }
        )
    }
}

@Composable
fun HomeHeader(userName: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = "Merhaba,",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = userName,
                fontSize = 32.sp,
                fontWeight = FontWeight.ExtraBold,
                style = MaterialTheme.typography.headlineMedium
            )
        }
        Box(
            modifier = Modifier
                .size(48.dp)
                .background(AccentGradient, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = userName.take(1).uppercase(),
                color = OnPrimary,
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}

@Composable
fun WeeklySummaryCard(sessions: Int, reps: Int, kcal: Int, weeklyGoal: Int) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .glass()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = "Bu hafta", style = MaterialTheme.typography.titleMedium)
            StatusChip(
                text = if (sessions >= weeklyGoal) "Hedef tamam ✓" else "Hedef $sessions / $weeklyGoal",
                textColor = if (sessions >= weeklyGoal) ReliableGreen else Primary,
                backgroundColor = if (sessions >= weeklyGoal) ReliableGreenBg else PrimarySoft
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatItem(value = "$sessions", label = "seans", modifier = Modifier.weight(1f))
            StatItem(value = "$reps", label = "tekrar", modifier = Modifier.weight(1f))
            StatItem(value = "~$kcal", label = "kcal", modifier = Modifier.weight(1f))
        }

        LinearProgressIndicator(
            progress = { (sessions.toFloat() / weeklyGoal).coerceAtMost(1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(CircleShape),
            color = Primary,
            trackColor = SurfaceStrong
        )
    }
}

@Composable
fun StatItem(value: String, label: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .background(SurfaceStrong, RoundedCornerShape(16.dp))
            .padding(vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = value, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun ExerciseCard(exercise: Exercise, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .glass()
            .clickable { onClick() }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(
            modifier = Modifier
                .size(60.dp)
                .background(AccentGradient, RoundedCornerShape(18.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = exercise.name.take(1),
                color = OnPrimary,
                fontSize = 26.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(text = exercise.name, style = MaterialTheme.typography.titleMedium)
            Text(
                text = exercise.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Text(
            text = "Başla",
            color = OnPrimary,
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier
                .background(AccentGradient, CircleShape)
                .padding(horizontal = 16.dp, vertical = 8.dp)
        )
    }
}

@Composable
fun TipCard() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .glass()
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .background(PrimarySoft, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(text = "💡", fontSize = 18.sp)
        }
        Column {
            Text(text = "İpucu", style = MaterialTheme.typography.titleMedium)
            Text(
                text = "Telefonu bel hizasında, yaklaşık 2–3 m uzağa yandan ya da önden koy. Tüm vücudun kadrajda olsun.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
