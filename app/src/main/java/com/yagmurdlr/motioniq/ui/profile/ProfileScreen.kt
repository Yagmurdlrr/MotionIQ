package com.yagmurdlr.motioniq.ui.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.yagmurdlr.motioniq.ui.theme.ReliableGreen

@Composable
fun ProfileScreen(
    modifier: Modifier = Modifier,
    profileViewModel: ProfileViewModel = viewModel()
) {
    val profile by profileViewModel.profile.collectAsState(initial = null)

    var name by remember { mutableStateOf("") }
    var weightText by remember { mutableStateOf("") }
    var goalText by remember { mutableStateOf("") }

    var loaded by remember { mutableStateOf(false) }

    var errorMessage by remember { mutableStateOf<String?>(null) }
    var savedMessage by remember { mutableStateOf(false) }

    LaunchedEffect(profile) {
        val p = profile
        if (p != null && !loaded) {
            name = p.name
            weightText = formatWeight(p.weightKg)
            goalText = p.weeklyGoal.toString()
            loaded = true
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Profil", style = MaterialTheme.typography.headlineMedium)

        OutlinedTextField(
            value = name,
            onValueChange = { name = it; savedMessage = false },
            label = { Text("Adın") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = weightText,
            onValueChange = { weightText = it; savedMessage = false },
            label = { Text("Kilon (kg)") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = goalText,
            onValueChange = { goalText = it; savedMessage = false },
            label = { Text("Haftalık hedef (seans)") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )

        Text(
            "Kilo, kalori tahmini için kullanılır. Bilgiler sadece bu telefonda saklanır.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        errorMessage?.let { message ->
            Text(message, color = MaterialTheme.colorScheme.error)
        }

        Button(
            onClick = {
                val weight = weightText.replace(',', '.').toFloatOrNull()
                val goal = goalText.toIntOrNull()

                if (weight == null || weight < 30f || weight > 250f) {
                    errorMessage = "Kilo 30 ile 250 arasında olmalı."
                } else if (goal == null || goal < 1 || goal > 14) {
                    errorMessage = "Haftalık hedef 1 ile 14 arasında olmalı."
                } else {
                    errorMessage = null
                    profileViewModel.saveProfile(name.trim(), weight, goal) {
                        savedMessage = true
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            Text("Kaydet")
        }

        if (savedMessage) {
            Text(
                "Kaydedildi ✓",
                color = ReliableGreen,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
        }
    }
}

fun formatWeight(weight: Float): String {
    return if (weight % 1f == 0f) weight.toInt().toString() else weight.toString()
}
