package com.yagmurdlr.motioniq.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.yagmurdlr.motioniq.data.SessionEntity
import com.yagmurdlr.motioniq.ui.history.roundedMinutes

@Composable
fun ManualSessionDialog(
    onDismiss: () -> Unit,
    onSave: (exerciseId: String, reps: Int, minutes: Int) -> Unit,
    title: String = "Manuel seans ekle",
    initial: SessionEntity? = null
) {
    val initialKnown = initial == null || exercises.any { it.id == initial.exerciseId }
    var exerciseId by remember { mutableStateOf(if (initial != null && initialKnown) initial.exerciseId else exercises.first().id) }
    var repsText by remember { mutableStateOf(initial?.reps?.takeIf { it > 0 }?.toString() ?: "") }
    var minutesText by remember { mutableStateOf(initial?.let { roundedMinutes(it.durationSeconds).toString() } ?: "") }
    var isOther by remember { mutableStateOf(!initialKnown) }
    var otherName by remember { mutableStateOf(if (!initialKnown) initial?.exerciseId ?: "" else "") }

    val reps = repsText.toIntOrNull()
    val minutes = minutesText.toIntOrNull()
    val nameOk = !isOther || otherName.isNotBlank()
    val repsOk = repsText.isEmpty() || (reps != null && reps in 1..500)
    val valid = nameOk && repsOk && minutes != null && minutes in 1..180

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    exercises.forEach { exercise ->
                        FilterChip(
                            selected = !isOther && exerciseId == exercise.id,
                            onClick = {
                                exerciseId = exercise.id
                                isOther = false
                            },
                            label = { Text(exercise.name) }
                        )
                    }
                    FilterChip(
                        selected = isOther,
                        onClick = { isOther = true },
                        label = { Text("Diğer") }
                    )
                }
                if (isOther) {
                    OutlinedTextField(
                        value = otherName,
                        onValueChange = { otherName = it.take(30) },
                        label = { Text("Egzersiz adı") },
                        placeholder = { Text("ör. Plank, Koşu") },
                        singleLine = true
                    )
                }
                OutlinedTextField(
                    value = repsText,
                    onValueChange = { repsText = it.filter(Char::isDigit).take(3) },
                    label = { Text("Tekrar sayısı (isteğe bağlı)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                OutlinedTextField(
                    value = minutesText,
                    onValueChange = { minutesText = it.filter(Char::isDigit).take(3) },
                    label = { Text("Süre (dakika)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                Text(
                    "Kamerasız eklenen seanslar geçmişte ✍️ Manuel olarak işaretlenir.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val id = if (isOther) otherName.trim() else exerciseId
                    onSave(id, reps ?: 0, minutes ?: 0)
                },
                enabled = valid
            ) {
                Text("Kaydet")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Vazgeç")
            }
        }
    )
}
