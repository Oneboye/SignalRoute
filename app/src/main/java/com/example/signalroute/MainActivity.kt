package com.example.signalroute

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.core.graphics.toColorInt
import androidx.core.view.WindowCompat
import com.example.signalroute.navigation.AppNavigation
import com.example.signalroute.ui.theme.SignalRouteTheme
import org.osmdroid.config.Configuration

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        WindowCompat.setDecorFitsSystemWindows(window, false)

        window.statusBarColor = "#F5F7F6".toColorInt()
        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = true
        }

        val osmConfig = Configuration.getInstance()
        osmConfig.load(applicationContext, getPreferences(MODE_PRIVATE))
        osmConfig.userAgentValue = "SignalRoute/1.0 ($packageName)"

        setContent {
            SignalRouteTheme {
                AppNavigation()
            }
        }
    }
}