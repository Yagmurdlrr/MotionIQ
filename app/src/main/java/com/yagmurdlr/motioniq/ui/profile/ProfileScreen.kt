package com.yagmurdlr.motioniq.ui.profile

import androidx.compose.material3.FilterChip
import com.yagmurdlr.motioniq.data.UserProfile
import com.yagmurdlr.motioniq.ui.summary.bodyMassIndex
import com.yagmurdlr.motioniq.ui.summary.bmiCategory
import com.yagmurdlr.motioniq.ui.theme.OnPrimary
import androidx.compose.foundation.background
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.yagmurdlr.motioniq.ui.components.AccentGradient
import com.yagmurdlr.motioniq.data.SessionEntity
import com.yagmurdlr.motioniq.ui.home.exerciseDisplayName
import com.yagmurdlr.motioniq.ui.components.StatusChip
import com.yagmurdlr.motioniq.ui.components.glass
import com.yagmurdlr.motioniq.ui.theme.Border
import com.yagmurdlr.motioniq.ui.theme.Primary
import com.yagmurdlr.motioniq.ui.theme.PrimarySoft
import com.yagmurdlr.motioniq.ui.theme.ReliableGreen
import com.yagmurdlr.motioniq.ui.theme.ReliableGreenBg

@Composable
fun ProfileScreen(
    modifier: Modifier = Modifier,
    profileViewModel: ProfileViewModel = viewModel()
) {
    val profile by profileViewModel.profile.collectAsState(initial = null)
    val sessions by profileViewModel.allSessions.collectAsState(initial = emptyList())

    var name by remember { mutableStateOf("") }
    var weightText by remember { mutableStateOf("") }
    var goalText by remember { mutableStateOf("") }
    var heightText by remember { mutableStateOf("") }
    var ageText by remember { mutableStateOf("") }
    var sex by remember { mutableStateOf<String?>(null) }

    var loaded by remember { mutableStateOf(false) }

    var errorMessage by remember { mutableStateOf<String?>(null) }
    var savedMessage by remember { mutableStateOf(false) }

    LaunchedEffect(profile) {
        val p = profile
        if (p != null && !loaded) {
            name = p.name
            weightText = formatWeight(p.weightKg)
            goalText = p.weeklyGoal.toString()
            heightText = p.heightCm?.let { formatWeight(it) } ?: ""
            ageText = p.age?.toString() ?: ""
            sex = p.sex
            loaded = true
        }
    }

    val displayName = profile?.name?.takeIf { it.isNotBlank() } ?: "Sporcu"

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        ProfileHeader(displayName = displayName)
        Text(
            "İstatistiklerim",
            fontSize = 20.sp,
            fontWeight = FontWeight.ExtraBold,
            style = MaterialTheme.typography.titleMedium
        )
        StatsCard(sessions = sessions)

        profile?.let { p -> bodyMassIndex(p) }?.let { bmi ->
            BmiCard(bmi)
        }

        Text(
            "Bilgilerim",
            fontSize = 20.sp,
            fontWeight = FontWeight.ExtraBold,
            style = MaterialTheme.typography.titleMedium
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .glass()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ProfileField(
                value = name,
                onValueChange = { name = it; savedMessage = false },
                label = "Adın",
                keyboardType = KeyboardType.Text
            )
            ProfileField(
                value = weightText,
                onValueChange = { weightText = it; savedMessage = false },
                label = "Kilon (kg)",
                keyboardType = KeyboardType.Decimal
            )
            ProfileField(
                value = heightText,
                onValueChange = { heightText = it; savedMessage = false },
                label = "Boyun (cm) · isteğe bağlı",
                keyboardType = KeyboardType.Decimal
            )
            ProfileField(
                value = ageText,
                onValueChange = { ageText = it.filter(Char::isDigit).take(3); savedMessage = false },
                label = "Yaşın · isteğe bağlı",
                keyboardType = KeyboardType.Number
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Cinsiyet",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                listOf("female" to "Kadın", "male" to "Erkek").forEach { (value, label) ->
                    FilterChip(
                        selected = sex == value,
                        onClick = {
                            sex = if (sex == value) null else value
                            savedMessage = false
                        },
                        label = { Text(label) }
                    )
                }
            }
            ProfileField(
                value = goalText,
                onValueChange = { goalText = it; savedMessage = false },
                label = "Haftalık hedef (seans)",
                keyboardType = KeyboardType.Number
            )
        }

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
                    .background(ReliableGreenBg, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text("🔒", fontSize = 18.sp)
            }
            Text(
                "Kilo, boy, yaş ve cinsiyet sadece kalori tahmini ve VKİ için kullanılır. Bilgilerin yalnızca bu telefonda saklanır.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        errorMessage?.let { message ->
            Text(message, color = MaterialTheme.colorScheme.error)
        }
        Button(
            onClick = {
                val weight = weightText.replace(',', '.').toFloatOrNull()
                val goal = goalText.toIntOrNull()
                val height = heightText.replace(',', '.').toFloatOrNull()
                val age = ageText.toIntOrNull()

                if (weight == null || weight < 30f || weight > 250f) {
                    errorMessage = "Kilo 30 ile 250 arasında olmalı."
                } else if (heightText.isNotBlank() && (height == null || height < 100f || height > 230f)) {
                    errorMessage = "Boy 100 ile 230 cm arasında olmalı."
                } else if (ageText.isNotBlank() && (age == null || age < 13 || age > 100)) {
                    errorMessage = "Yaş 13 ile 100 arasında olmalı."
                } else if (goal == null || goal < 1 || goal > 14) {
                    errorMessage = "Haftalık hedef 1 ile 14 arasında olmalı."
                } else {
                    errorMessage = null
                    val newProfile = UserProfile(
                        name = name.trim(),
                        weightKg = weight,
                        weeklyGoal = goal,
                        heightCm = height,
                        age = age,
                        sex = sex
                    )
                    profileViewModel.saveProfile(newProfile) {
                        savedMessage = true
                    }
                }
            },
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(containerColor = Primary),
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
        ) {
            Text("Kaydet", fontWeight = FontWeight.Bold, color = OnPrimary)
        }

        if (savedMessage) {
            Box(modifier = Modifier.align(Alignment.CenterHorizontally)) {
                StatusChip(
                    text = "Kaydedildi ✓",
                    textColor = ReliableGreen,
                    backgroundColor = ReliableGreenBg
                )
            }
        }
    }
}

@Composable
fun StatsCard(sessions: List<SessionEntity>) {
    val bestSet = sessions.maxOfOrNull { it.reps } ?: 0

    val favoriteId = sessions
        .groupingBy { it.exerciseId }
        .eachCount()
        .maxByOrNull { it.value }
        ?.key
    val favoriteName = favoriteId?.let { exerciseDisplayName(it) } ?: "—"

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .glass()
            .padding(horizontal = 16.dp, vertical = 6.dp)
    ) {
        StatRow("🏋️", ReliableGreenBg, "Toplam seans", "${sessions.size}")
        RowDivider()
        StatRow("🔁", PrimarySoft, "Toplam tekrar", "${sessions.sumOf { it.reps }}")
        RowDivider()
        StatRow("🔥", PrimarySoft, "Yakılan kalori", "~${sessions.sumOf { it.kcal }} kcal")
        RowDivider()
        StatRow("🏆", PrimarySoft, "En iyi set", "$bestSet tekrar")
        RowDivider()
        StatRow("⭐", PrimarySoft, "Favori egzersiz", favoriteName)
    }
}

@Composable
fun StatRow(emoji: String, iconBackground: Color, title: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .background(iconBackground, RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(emoji, fontSize = 18.sp)
        }
        Text(
            title,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.weight(1f)
        )
        Text(value, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp)
    }
}

@Composable
fun RowDivider() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(Border)
    )
}

@Composable
fun ProfileHeader(displayName: String) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(92.dp)
                .background(PrimarySoft, CircleShape)
                .padding(4.dp)
                .background(AccentGradient, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = displayName.take(1).uppercase(),
                color = OnPrimary,
                fontSize = 38.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }
        Text(
            text = displayName,
            fontSize = 28.sp,
            fontWeight = FontWeight.ExtraBold,
            style = MaterialTheme.typography.headlineMedium
        )
        StatusChip(
            text = "MotionIQ sporcusu",
            textColor = Primary,
            backgroundColor = PrimarySoft
        )
    }
}

@Composable
fun BmiCard(bmi: Float) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .glass()
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                "Vücut kitle indeksi (VKİ)",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                String.format(java.util.Locale.forLanguageTag("tr-TR"), "%.1f", bmi),
                fontSize = 28.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                "VKİ genel bir göstergedir; kas oranı gibi farkları hesaba katmaz.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        StatusChip(
            text = bmiCategory(bmi),
            textColor = Primary,
            backgroundColor = PrimarySoft
        )
    }
}

@Composable
fun ProfileField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    keyboardType: KeyboardType
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        shape = RoundedCornerShape(16.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Primary,
            unfocusedBorderColor = Border,
            focusedLabelColor = Primary,
            cursorColor = Primary
        ),
        modifier = Modifier.fillMaxWidth()
    )
}

fun formatWeight(weight: Float): String {
    return if (weight % 1f == 0f) weight.toInt().toString() else weight.toString()
}
