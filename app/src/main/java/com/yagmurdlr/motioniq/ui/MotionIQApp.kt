package com.yagmurdlr.motioniq.ui

import com.yagmurdlr.motioniq.ui.theme.Surface
import com.yagmurdlr.motioniq.ui.theme.Primary
import androidx.compose.foundation.background
import com.yagmurdlr.motioniq.ui.theme.Ink
import com.yagmurdlr.motioniq.ui.theme.Border
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.clickable
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import com.yagmurdlr.motioniq.ui.history.HistoryScreen
import com.yagmurdlr.motioniq.ui.goals.GoalsScreen
import com.yagmurdlr.motioniq.ui.profile.ProfileScreen
import com.yagmurdlr.motioniq.ui.home.HomeScreen
import com.yagmurdlr.motioniq.ui.theme.PrimarySoft
import com.yagmurdlr.motioniq.ui.theme.InkSoft
import com.yagmurdlr.motioniq.ui.theme.Manrope

enum class Tab(val title: String, val icon: ImageVector) {
    HOME("Ana Sayfa", Icons.Filled.Home),
    HISTORY("Geçmiş", Icons.Filled.DateRange),
    GOALS("Hedefler", Icons.Filled.Star),
    PROFILE("Profil", Icons.Filled.Person)
}

@Composable
fun MotionIQApp(onStartWorkout: (String) -> Unit = {}) {
    var selectedTab by remember {
        mutableStateOf(Tab.HOME)
    }

    Scaffold(
        containerColor = Color.Transparent,
        bottomBar = {
            FloatingNavBar(selected = selectedTab, onSelect = { selectedTab = it })
        }
    ) { innerPadding ->
        val modifier = Modifier.padding(innerPadding)
        when (selectedTab) {
            Tab.HOME -> HomeScreen(modifier, onExerciseClick = onStartWorkout)
            Tab.HISTORY -> HistoryScreen(modifier)
            Tab.GOALS -> GoalsScreen(modifier, onEditGoal = { selectedTab = Tab.PROFILE })
            Tab.PROFILE -> ProfileScreen(modifier)
        }
    }
}

@Composable
fun PlaceholderScreen(title: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "$title ekranı yakında",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}


@Composable
fun FloatingNavBar(selected: Tab, onSelect: (Tab) -> Unit) {
    Row(
        modifier = Modifier
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 12.dp)
            .fillMaxWidth()
            .clip(CircleShape)
            .background(NavGlass)
            .border(1.dp, Border, CircleShape)
            .padding(6.dp)
    ) {
        Tab.entries.forEach { tab ->
            val isSelected = tab == selected
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(CircleShape)
                    .background(if (isSelected) PrimarySoft else Color.Transparent)
                    .clickable { onSelect(tab) }
                    .padding(vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    tab.icon,
                    contentDescription = tab.title,
                    tint = if (isSelected) Primary else InkSoft
                )
                Text(
                    tab.title,
                    fontFamily = Manrope,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.sp,
                    color = if (isSelected) Primary else InkSoft
                )
            }
        }
    }
}

private val NavGlass = Surface // koyu gri hap menü

