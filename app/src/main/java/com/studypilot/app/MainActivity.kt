package com.studypilot.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.studypilot.app.ui.screens.WelcomeScreen
import com.studypilot.app.ui.navigation.StudyPilotApp
import com.studypilot.app.ui.theme.StudyPilotTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("studypilot_prefs", MODE_PRIVATE)
        setContent {
            StudyPilotTheme {
                var userName by remember { mutableStateOf(prefs.getString("user_name", null)) }
                val current = userName
                if (current == null) {
                    WelcomeScreen { entered ->
                        prefs.edit().putString("user_name", entered).apply()
                        userName = entered
                    }
                } else {
                    StudyPilotApp(current)
                }
            }
        }
    }
}
