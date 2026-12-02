package com.m21go.optimizer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.m21go.optimizer.ui.dashboard.DashboardScreen
import com.m21go.optimizer.ui.theme.M21GoTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            M21GoTheme {
                DashboardScreen()
            }
        }
    }
}
