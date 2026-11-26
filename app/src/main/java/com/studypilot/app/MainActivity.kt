package com.studypilot.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.studypilot.app.ui.navigation.StudyPilotApp
import com.studypilot.app.ui.theme.StudyPilotTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            StudyPilotTheme {
                StudyPilotApp()
            }
        }
    }
}
