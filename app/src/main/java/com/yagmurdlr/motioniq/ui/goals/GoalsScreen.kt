package com.yagmurdlr.motioniq.ui.goals

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.yagmurdlr.motioniq.data.SessionEntity
import com.yagmurdlr.motioniq.ui.summary.SummaryStat
import com.yagmurdlr.motioniq.ui.theme.Border
import com.yagmurdlr.motioniq.ui.theme.Indigo
import com.yagmurdlr.motioniq.ui.theme.ReliableGreen
import com.yagmurdlr.motioniq.ui.workout.formatDuration
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

private val dayLabels = listOf("Pzt", "Sal", "Çar", "Per", "Cum", "Cmt", "Paz")
private val BarLight = Color(0x40FFFFFF) // soluk cam çubuk

@Composable
fun GoalsScreen(
    modifier: Modifier = Modifier,
    onEditGoal: () -> Unit = {},
    goalsViewModel: GoalsViewModel = viewModel()
) {
    val sessions by goalsViewModel.weeklySessions.collectAsState(initial = emptyList())
    val profile by goalsViewModel.profile.collectAsState(initial = null)

    val weeklyGoal = profile?.weeklyGoal ?: 5
    val sessionCount = sessions.size
    val remaining = (weeklyGoal - sessionCount).coerceAtLeast(0)
    val repsPerDay = repsByDayOfWeek(sessions)
    val todayIndex = LocalDate.now().dayOfWeek.value - 1
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Hedefler", style = MaterialTheme.typography.headlineMedium)

        GoalCard(sessionCount, weeklyGoal, remaining, onEditGoal)

        WeekChartCard(repsPerDay, todayIndex)

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            SummaryStat("Tekrar", "${sessions.sumOf { it.reps }}", Modifier.weight(1f))
            SummaryStat(
                "Süre",
                formatDuration(sessions.sumOf { it.durationSeconds }),
                Modifier.weight(1f)
            )
        }
        SummaryStat(
            "Enerji (tahmini)",
            "~${sessions.sumOf { it.kcal }} kcal",
            Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun GoalCard(sessionCount: Int, weeklyGoal: Int, remaining: Int, onEditGoal: () -> Unit) {
    val shape = RoundedCornerShape(18.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface, shape)
            .border(1.dp, Border, shape)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            "Haftalık hedef",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            "$sessionCount / $weeklyGoal seans",
            fontSize = 28.sp,
            fontWeight = FontWeight.ExtraBold
        )
        LinearProgressIndicator(
            progress = { (sessionCount.toFloat() / weeklyGoal).coerceAtMost(1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
        )
        if (remaining == 0) {
            Text("Bu haftanın hedefine ulaştın!", color = ReliableGreen, fontWeight = FontWeight.Bold)
        } else {
            Text(
                "Hedefe ulaşmak için kalan seans: $remaining",
                style = MaterialTheme.typography.bodyMedium
            )
        }
        TextButton(onClick = onEditGoal) {
            Text("Hedefi değiştir")
        }
    }
}

@Composable
fun WeekChartCard(repsPerDay: IntArray, todayIndex: Int) {
    val shape = RoundedCornerShape(18.dp)
    val maxReps = (repsPerDay.maxOrNull() ?: 0).coerceAtLeast(1)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface, shape)
            .border(1.dp, Border, shape)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Bu hafta günlük tekrar", style = MaterialTheme.typography.titleMedium)

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            repsPerDay.forEachIndexed { index, reps ->
                val isToday = index == todayIndex
                val barHeight = (reps.toFloat() / maxReps * 110f).coerceAtLeast(4f)

                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.Bottom)
                ) {
                    if (reps > 0) {
                        Text("$reps", style = MaterialTheme.typography.labelMedium)
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(barHeight.dp)
                            .background(
                                if (isToday) Indigo else BarLight,
                                RoundedCornerShape(6.dp)
                            )
                    )
                    Text(
                        dayLabels[index],
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (isToday) FontWeight.ExtraBold else FontWeight.Normal
                    )
                }
            }
        }
    }
}

fun repsByDayOfWeek(sessions: List<SessionEntity>): IntArray {
    val reps = IntArray(7)
    sessions.forEach { session ->
        val day = Instant.ofEpochMilli(session.timestamp)
            .atZone(ZoneId.systemDefault())
            .dayOfWeek.value
        reps[day - 1] += session.reps
    }
    return reps
}
