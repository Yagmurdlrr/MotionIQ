package com.yagmurdlr.motioniq.ui.history

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.yagmurdlr.motioniq.data.SessionEntity
import com.yagmurdlr.motioniq.ui.home.exercises
import com.yagmurdlr.motioniq.ui.theme.Border
import com.yagmurdlr.motioniq.ui.theme.Primary
import com.yagmurdlr.motioniq.ui.theme.PrimarySoft
import com.yagmurdlr.motioniq.ui.components.StatusChip
import com.yagmurdlr.motioniq.ui.components.glass
import com.yagmurdlr.motioniq.ui.workout.formatDuration
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HistoryScreen(
    modifier: Modifier = Modifier,
    historyViewModel: HistoryViewModel = viewModel()
) {
    val sessions by historyViewModel.sessions.collectAsState(initial = emptyList())

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 20.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Geçmiş", style = MaterialTheme.typography.headlineMedium)

        if (sessions.isEmpty()) {
            Text(
                "Henüz kayıtlı seans yok. Bir antrenman yapıp kaydettiğinde burada görünecek.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(sessions) { session ->
                    SessionCard(session)
                }
            }
        }
    }
}

@Composable
fun SessionCard(session: SessionEntity) {
    val exerciseName = exercises.find { it.id == session.exerciseId }?.name ?: session.exerciseId
    val shape = RoundedCornerShape(16.dp)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .glass(shape)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                "$exerciseName · ${session.reps} tekrar",
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                formatDate(session.timestamp),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        StatusChip(
            text = formatDuration(session.durationSeconds),
            textColor = Primary,
            backgroundColor = PrimarySoft
        )
    }
}

fun formatDate(timestamp: Long): String {
    val format = SimpleDateFormat("d MMMM, HH:mm", Locale.forLanguageTag("tr"))
    return format.format(Date(timestamp))
}
