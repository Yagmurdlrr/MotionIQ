package com.yagmurdlr.motioniq.ui.summary

import androidx.compose.ui.graphics.Color
import com.yagmurdlr.motioniq.ui.theme.Warning
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yagmurdlr.motioniq.ui.theme.Border
import com.yagmurdlr.motioniq.ui.theme.ReliableGreen
import com.yagmurdlr.motioniq.ui.theme.ReliableGreenBg
import com.yagmurdlr.motioniq.ui.workout.formatDuration
import kotlin.math.roundToInt

@Composable
fun SummaryScreen(
    exerciseName: String,
    reps: Int,
    durationSeconds: Int,
    kcal: Int,
    reliability: Int,
    onDone: () -> Unit,
    onAgain: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .systemBarsPadding()
            .padding(horizontal = 20.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .background(ReliableGreenBg, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Filled.Check,
                    contentDescription = null,
                    tint = ReliableGreen,
                    modifier = Modifier.size(32.dp)
                )
            }
            Text(
                "Seans tamamlandı",
                style = MaterialTheme.typography.headlineMedium
            )
            Text(
                exerciseName,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            SummaryStat(
                "Tekrar",
                "$reps",
                Modifier.weight(1f)
            )
            SummaryStat(
                "Süre",
                formatDuration(durationSeconds),
                Modifier.weight(1f)
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            SummaryStat(
                "Enerji (tahmini)",
                "~$kcal kcal",
                Modifier.weight(1f)
            )
            SummaryStat(
                "Güvenilirlik",
                "%$reliability",
                Modifier.weight(1f),
                valueColor = if (reliability >= 70) ReliableGreen else Warning
            )
        }

        Text(
            "Güvenilirlik, kameranın seni net gördüğü sürenin oranıdır. Kalori değeri MET yaklaşımıyla hesaplanmış kaba bir tahmindir, tıbbi ölçüm değildir.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        FoodComparisonCard(kcal = kcal)

        Spacer(modifier = Modifier.weight(1f))

        Button(
            onClick = onDone,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            Text("Kaydet ve bitir")
        }
        OutlinedButton(
            onClick = onAgain,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            Text("Bir set daha")
        }
    }
}

@Composable
fun SummaryStat(label: String, value: String, modifier: Modifier = Modifier, valueColor: Color = Color.Unspecified) {
    Column(
        modifier = modifier
            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(18.dp))
            .border(1.dp, Border, RoundedCornerShape(18.dp))
            .padding(16.dp)
    ) {
        Text(
            label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(value, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = valueColor)
    }
}

fun estimateKcal(durationSeconds: Int, weightKg: Float = 70f, met: Float = 5f): Int {
    val hours = durationSeconds / 3600f
    return (met * weightKg * hours).roundToInt()
}