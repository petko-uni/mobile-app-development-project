package dev.petko.md.project

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.enableEdgeToEdge
import androidx.activity.compose.setContent
import dev.petko.md.project.composables.app.HobbyLogApp
import dev.petko.md.project.data.HobbyLogDatabase

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        val sessionDao = HobbyLogDatabase.getInstance(applicationContext).hobbySessionDao()
        setContent {
            HobbyLogApp(sessionDao)
        }
    }
}