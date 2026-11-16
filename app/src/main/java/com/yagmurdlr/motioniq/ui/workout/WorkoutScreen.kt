package com.yagmurdlr.motioniq.ui.workout

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yagmurdlr.motioniq.ui.home.exercises
import com.yagmurdlr.motioniq.ui.theme.CameraDark

private val PanelDark = Color(0xFF1A1E33)
private val TextMuted = Color(0xFFA3A8C3)

@Composable
fun WorkoutScreen(exerciseId: String, onBack: () -> Unit) {
    // Gelen id'ye ("squat") bakıp egzersizin adını buluyoruz
    val exerciseName = exercises.find {
        it.id == exerciseId
    }?.name ?: "Egzersiz"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CameraDark)
            .systemBarsPadding() // saat/pil çubuğunun altında kalmasın
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Üst çubuk: geri butonu + egzersiz adı
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Geri", tint = Color.White)
            }
            Text(exerciseName, color = Color.White, style = MaterialTheme.typography.titleMedium)
        }

        // Kamera alanı: şimdilik yer tutucu. weight(1f) = kalan bütün yüksekliği kapla
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .background(PanelDark, RoundedCornerShape(20.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text("Kamera görüntüsü burada olacak", color = TextMuted)
        }

        // İstatistik kutuları
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            WorkoutStat(label = "Tekrar", value = "0", modifier = Modifier.weight(1f))
            WorkoutStat(label = "Diz açısı", value = "—", modifier = Modifier.weight(1f))
            WorkoutStat(label = "Süre", value = "0:00", modifier = Modifier.weight(1f))
        }

        // Bitir butonu: şimdilik sadece geri dönüyor
        Button(
            onClick = onBack,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444))
        ) {
            Text("Seansı bitir")
        }
    }
}

@Composable
fun WorkoutStat(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .background(PanelDark, RoundedCornerShape(16.dp))
            .padding(14.dp)
    ) {
        Text(label, color = TextMuted, style = MaterialTheme.typography.bodyMedium)
        Text(value, color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.ExtraBold)
    }
}