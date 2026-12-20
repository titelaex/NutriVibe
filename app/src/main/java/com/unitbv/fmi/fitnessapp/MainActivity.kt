package com.unitbv.fmi.fitnessapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.unitbv.fmi.fitnessapp.navigation.MainNavigation
import com.unitbv.fmi.fitnessapp.ui.theme.UnitBvFMI2026Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val networkMonitor = (application as NutriVibeApp).container.networkMonitor
        setContent {
            UnitBvFMI2026Theme {
                val isOnline by networkMonitor.isOnline.collectAsStateWithLifecycle(initialValue = true)
                MainNavigation(isOnline = isOnline)
            }
        }
    }
}
