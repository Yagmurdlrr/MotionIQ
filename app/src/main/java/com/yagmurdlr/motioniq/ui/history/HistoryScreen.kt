package com.yagmurdlr.motioniq.ui.history

import com.yagmurdlr.motioniq.ui.theme.ReliableGreen
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.yagmurdlr.motioniq.data.SessionEntity
import com.yagmurdlr.motioniq.ui.home.ManualSessionDialog
import com.yagmurdlr.motioniq.ui.home.exerciseDisplayName
import com.yagmurdlr.motioniq.ui.theme.AccentAmber
import com.yagmurdlr.motioniq.ui.theme.Border
import com.yagmurdlr.motioniq.ui.theme.Primary
import com.yagmurdlr.motioniq.ui.theme.PrimarySoft
import com.yagmurdlr.motioniq.ui.theme.Warning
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

    var selected by remember { mutableStateOf<SessionEntity?>(null) }
    var editing by remember { mutableStateOf<SessionEntity?>(null) }
    var deleting by remember { mutableStateOf<SessionEntity?>(null) }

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
                    SessionCard(session, onClick = { selected = session })
                }
            }
        }
    }

    selected?.let { session ->
        AlertDialog(
            onDismissRequest = { selected = null },
            title = { Text(exerciseDisplayName(session.exerciseId)) },
            text = { Text("${formatDate(session.timestamp)}\nBu seansla ne yapmak istersin?") },
            confirmButton = {
                TextButton(onClick = {
                    editing = session
                    selected = null
                }) {
                    Text("Düzenle")
                }
            },
            dismissButton = {
                Row {
                    TextButton(onClick = {
                        deleting = session
                        selected = null
                    }) {
                        Text("Sil", color = Warning)
                    }
                    TextButton(onClick = { selected = null }) {
                        Text("Kapat")
                    }
                }
            }
        )
    }

    deleting?.let { session ->
        AlertDialog(
            onDismissRequest = { deleting = null },
            title = { Text("Seansı sil") },
            text = { Text("Bu seans kalıcı olarak silinecek. Emin misin?") },
            confirmButton = {
                TextButton(onClick = {
                    historyViewModel.delete(session)
                    deleting = null
                }) {
                    Text("Sil", color = Warning)
                }
            },
            dismissButton = {
                TextButton(onClick = { deleting = null }) {
                    Text("Vazgeç")
                }
            }
        )
    }

    editing?.let { session ->
        ManualSessionDialog(
            title = "Seansı düzenle",
            initial = session,
            onDismiss = { editing = null },
            onSave = { exerciseId, reps, minutes ->
                historyViewModel.update(session, exerciseId, reps, minutes)
                editing = null
            }
        )
    }
}

@Composable
fun SessionCard(session: SessionEntity, onClick: () -> Unit = {}) {
    val exerciseName = exerciseDisplayName(session.exerciseId)
    val shape = RoundedCornerShape(16.dp)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .glass(shape)
            .clickable { onClick() }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                if (session.isManual && session.reps == 0) "$exerciseName · ${session.durationSeconds / 60} dk"
                else "$exerciseName · ${session.reps} tekrar",
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                formatDate(session.timestamp),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (session.isManual) {
                Text(
                    "✍️ Manuel",
                    style = MaterialTheme.typography.labelMedium,
                    color = AccentAmber
                )
            } else {
                session.reliability?.let { percent ->
                    Text(
                        "📷 %$percent güvenilir",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (percent >= 70) ReliableGreen else Warning
                    )
                }
            }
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
