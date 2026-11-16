package com.yagmurdlr.motioniq

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.yagmurdlr.motioniq.ui.AppNavigation
import com.yagmurdlr.motioniq.ui.MotionIQApp
import com.yagmurdlr.motioniq.ui.theme.MotionIQTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MotionIQTheme {
                AppNavigation()
            }
        }
    }
}