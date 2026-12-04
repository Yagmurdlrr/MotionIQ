package com.yagmurdlr.motioniq.ui.home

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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.yagmurdlr.motioniq.ui.theme.Border
import com.yagmurdlr.motioniq.ui.theme.Indigo
import com.yagmurdlr.motioniq.ui.theme.IndigoLight

data class Exercise(
    val id: String, val name: String, val description: String
)

val exercises = listOf(
    Exercise(
        id = "squat", name = "Squat", description = "Diz ve kalça açısı · yan profil"
    ), Exercise(
        id = "lunge", name = "Lunge", description = "Ön diz açısı · yan profil"
    )
)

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

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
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


        Text(text = "Egzersiz seç", style = MaterialTheme.typography.titleMedium)

        exercises.forEach { exercise ->
            ExerciseCard(
                exercise = exercise, onClick = { onExerciseClick(exercise.id) })
        }

        TipCard()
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
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = userName, style = MaterialTheme.typography.headlineMedium
            )
        }
        Box(
            modifier = Modifier
                .size(44.dp)
                .background(IndigoLight, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = userName.take(1), color = Indigo, fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun WeeklySummaryCard(sessions: Int, reps: Int, kcal: Int, weeklyGoal: Int) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Indigo, RoundedCornerShape(20.dp))
            .padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "Bu hafta", color = Color(0xFFE0E7FF)
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            StatItem(value = "$sessions", label = "seans")
            StatItem(value = "$reps", label = "tekrar")
            StatItem(value = "~$kcal", label = "kcal (tahmini)")
        }
        LinearProgressIndicator(
            progress = { (sessions.toFloat() / weeklyGoal).coerceAtMost(1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp),
            color = Color.White,
            trackColor = Color(0xFF6366F1)
        )
        Text(
            text = "Haftalık hedef: $sessions / $weeklyGoal seans",
            color = Color(0xFFE0E7FF),
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@Composable
fun StatItem(value: String, label: String) {
    Column {
        Text(
            text = value, color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold
        )
        Text(
            text = label, color = Color(0xFFE0E7FF), style = MaterialTheme.typography.bodyMedium
        )
    }
}

@Composable
fun ExerciseCard(exercise: Exercise, onClick: () -> Unit) {
    val shape = RoundedCornerShape(18.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, Border, shape)
            .clickable { onClick() }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .background(IndigoLight, RoundedCornerShape(14.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = exercise.name.take(1),
                color = Indigo,
                fontSize = 24.sp,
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
            text = "›", fontSize = 28.sp, color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}


@Composable
fun TipCard() {
    Text(
        text = "İpucu: Telefonu bel hizasında, yaklaşık 2–3 m uzağa yan profilden koy. Tüm vücudun kadrajda olsun.",
        style = MaterialTheme.typography.bodyMedium,
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(18.dp))
            .border(1.dp, Border, RoundedCornerShape(18.dp))
            .padding(16.dp)
    )
}
