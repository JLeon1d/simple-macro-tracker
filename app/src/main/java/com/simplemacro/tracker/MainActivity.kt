package com.simplemacro.tracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val store = TrackerStore(this)
        setContent {
            MaterialTheme(colorScheme = if (isSystemInDarkTheme()) darkColors else lightColors) {
                TrackerScreen(store)
            }
        }
    }
}

private val lightColors = lightColorScheme(
    primary = Color(0xFF245D46),
    secondary = Color(0xFF396A9B),
    background = Color(0xFFF7F8F5),
    surface = Color.White,
    surfaceVariant = Color(0xFFE8EEE7),
    onBackground = Color(0xFF1B2922),
    onSurface = Color(0xFF1B2922),
)
private val darkColors = darkColorScheme(
    primary = Color(0xFF9ED6B6),
    secondary = Color(0xFFAAC9F2),
    background = Color(0xFF131D18),
    surface = Color(0xFF1D2922),
    surfaceVariant = Color(0xFF35463D),
)
