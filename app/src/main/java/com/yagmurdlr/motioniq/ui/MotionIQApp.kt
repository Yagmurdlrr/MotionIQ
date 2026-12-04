package com.yagmurdlr.motioniq.ui

import androidx.compose.foundation.background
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
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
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
import com.yagmurdlr.motioniq.ui.theme.Indigo
import com.yagmurdlr.motioniq.ui.theme.IndigoLight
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
        bottomBar = {
            NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                Tab.entries.forEach { tab ->
                    NavigationBarItem(
                        selected = selectedTab == tab,
                        onClick = {
                            selectedTab = tab
                        },
                        icon = {
                            Icon(
                                tab.icon,
                                contentDescription = tab.title
                            )
                        },
                        label = {
                            Text(
                                tab.title,
                                fontFamily = Manrope,
                                fontWeight = FontWeight.SemiBold
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Indigo,
                            selectedTextColor = Indigo,
                            indicatorColor = IndigoLight,
                            unselectedIconColor = InkSoft,
                            unselectedTextColor = InkSoft
                        )
                    )
                }
            }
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