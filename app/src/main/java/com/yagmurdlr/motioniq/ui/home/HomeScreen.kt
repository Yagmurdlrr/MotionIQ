package com.yagmurdlr.motioniq.ui.home

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yagmurdlr.motioniq.ui.theme.Border
import com.yagmurdlr.motioniq.ui.theme.Indigo
import com.yagmurdlr.motioniq.ui.theme.IndigoLight
import com.yagmurdlr.motioniq.ui.theme.MotionIQTheme

// YENİ: Bir egzersizin hangi bilgileri olduğunu tarif eden "kalıp"
data class Exercise(
    val id: String,
    val name: String,
    val description: String
)

// YENİ: Uygulamadaki egzersizlerin listesi
val exercises = listOf(
    Exercise(id = "squat", name = "Squat", description = "Diz ve kalça açısı · yan profil"),
    Exercise(id = "lunge", name = "Lunge", description = "Ön diz açısı · yan profil")
)

@Composable
fun HomeScreen(modifier: Modifier = Modifier, onExerciseClick: (String) -> Unit = {}){

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState()) // YENİ: ekran taşarsa kaydırılabilsin
            .padding(horizontal = 20.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        HomeHeader(userName = "Yağmur")
        WeeklySummaryCard(sessions = 3, reps = 96, kcal = 210, weeklyGoal = 5)

        // YENİ: Başlık
        Text(text = "Egzersiz seç", style = MaterialTheme.typography.titleMedium)

        // YENİ: Listedeki her egzersiz için bir kart çiz
        exercises.forEach { exercise ->
            ExerciseCard(
                exercise = exercise,
                onClick = { onExerciseClick(exercise.id) }
            )
        }

        // YENİ: İpucu kartı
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
            Text(text = userName, style = MaterialTheme.typography.headlineMedium)
        }
        Box(
            modifier = Modifier
                .size(44.dp)
                .background(IndigoLight, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(text = userName.take(1), color = Indigo, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun WeeklySummaryCard(sessions: Int, reps: Int, kcal: Int, weeklyGoal: Int) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Indigo, RoundedCornerShape(20.dp))
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(text = "Bu hafta", color = Color(0xFFE0E7FF))
        Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
            StatItem(value = "$sessions", label = "seans")
            StatItem(value = "$reps", label = "tekrar")
            StatItem(value = "~$kcal", label = "kcal (tahmini)")
        }
        LinearProgressIndicator(
            progress = { sessions.toFloat() / weeklyGoal },
            modifier = Modifier.fillMaxWidth().height(8.dp),
            color = Color.White,
            trackColor = Color(0xFF6366F1)
        )
        Text(
            text = "Haftalık hedef: $weeklyGoal seansın $sessions'ü tamam",
            color = Color(0xFFE0E7FF),
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@Composable
fun StatItem(value: String, label: String) {
    Column {
        Text(text = value, color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold)
        Text(text = label, color = Color(0xFFE0E7FF), style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
fun ExerciseCard(exercise: Exercise, onClick: () -> Unit) {
    val shape = RoundedCornerShape(18.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)                                   // köşeleri yuvarla
            .background(MaterialTheme.colorScheme.surface) // beyaz zemin
            .border(1.dp, Border, shape)                   // ince gri kenar
            .clickable { onClick() }                       // tıklanabilir yap
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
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
        // Orta: isim ve açıklama. weight(1f) = kalan boşluğun hepsini kapla
        Column(modifier = Modifier.weight(1f)) {
            Text(text = exercise.name, style = MaterialTheme.typography.titleMedium)
            Text(
                text = exercise.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        // Sağ: ok işareti
        Text(text = "›", fontSize = 28.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

// YENİ: İpucu kartı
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

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    MotionIQTheme {
        HomeScreen()
    }
}