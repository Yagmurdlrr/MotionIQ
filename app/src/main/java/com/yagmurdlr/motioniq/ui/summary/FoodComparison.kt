package com.yagmurdlr.motioniq.ui.summary

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yagmurdlr.motioniq.ui.components.glass
import com.yagmurdlr.motioniq.ui.theme.PrimarySoft
import kotlin.math.roundToInt

data class Food(val name: String, val emoji: String, val kcal: Int)

val foods = listOf(
    Food("simit", "🥯", 280),
    Food("muz", "🍌", 105),
    Food("elma", "🍎", 95),
    Food("dilim ekmek", "🍞", 75),
    Food("kare çikolata", "🍫", 25),
    Food("badem", "🌰", 7),
    Food("çilek", "🍓", 4),
)

fun foodComparison(kcal: Int): Pair<String, String> {
    if (kcal <= 0) return "🙂" to "Bu sette tekrar sayılmadı. Bir sonraki sette görüşürüz!"

    val food = foods.firstOrNull { it.kcal / 2 <= kcal }
        ?: return "💪" to "Küçük bir başlangıç! Her tekrar sayılır."

    val amount = (kcal.toFloat() / food.kcal * 2).roundToInt() / 2f

    val amountText = when {
        amount == 0.5f -> "yarım"
        amount % 1f == 0f -> amount.toInt().toString()
        else -> amount.toString().replace('.', ',')
    }
    return food.emoji to "Yaklaşık $amountText ${food.name} kadar kalori yaktın!"
}

@Composable
fun FoodComparisonCard(kcal: Int) {
    val (emoji, message) = foodComparison(kcal)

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
                .size(44.dp)
                .background(PrimarySoft, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(emoji, fontSize = 22.sp)
        }
        Text(
            message,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.SemiBold
        )
    }
}
