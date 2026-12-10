package com.yagmurdlr.motioniq.ui.components

import com.yagmurdlr.motioniq.ui.theme.SurfaceLow
import com.yagmurdlr.motioniq.ui.theme.Surface
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yagmurdlr.motioniq.ui.theme.AccentAmber
import com.yagmurdlr.motioniq.ui.theme.Border
import com.yagmurdlr.motioniq.ui.theme.Primary

// Ortak kart görünümü: koyu griden siyaha degrade + ince kenarlık.
// Her kartta aynı 3 satırı tekrar yazmamak için tek bir yerde topladık.
fun Modifier.glass(shape: Shape = RoundedCornerShape(24.dp)): Modifier =
    this
        .clip(shape)
        .background(
            Brush.verticalGradient(
                listOf(Surface, SurfaceLow) // açık griden koyuya
            )
        )
        .border(1.dp, Border, shape)

// Sarı → turuncu degrade: rozetler ve vurgulu kutular için
val AccentGradient = Brush.linearGradient(listOf(Primary, AccentAmber))

// Küçük renkli etiket ("chip"): ör. "Güven yüksek", "12 tekrar"
@Composable
fun StatusChip(text: String, textColor: Color, backgroundColor: Color) {
    Text(
        text = text,
        color = textColor,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.Bold,
        modifier = Modifier
            .background(backgroundColor, CircleShape)
            .padding(horizontal = 12.dp, vertical = 6.dp)
    )
}

// Küçük istatistik kutusu ("stat tile"): büyük renkli sayı + altında açıklama
@Composable
fun StatTile(
    value: String,
    label: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .glass(RoundedCornerShape(20.dp))
            .padding(vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            color = valueColor,
            fontSize = 26.sp,
            fontWeight = FontWeight.ExtraBold
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
