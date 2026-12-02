package com.m21go.optimizer

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.m21go.optimizer.ui.dashboard.DashboardScreen
import com.m21go.optimizer.ui.theme.M21GoTheme

class MainActivity : ComponentActivity() {
    private val statePrefs by lazy { getSharedPreferences("m21go_state", Context.MODE_PRIVATE) }

    override fun onStart() {
        super.onStart()
        statePrefs.edit().putBoolean("dashboard_visible", true).apply()
    }

    override fun onStop() {
        statePrefs.edit().putBoolean("dashboard_visible", false).apply()
        super.onStop()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            M21GoTheme {
                DashboardScreen()
            }
        }
    }
}
