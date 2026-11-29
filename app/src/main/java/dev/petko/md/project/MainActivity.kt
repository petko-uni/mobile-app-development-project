package dev.petko.md.project

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.enableEdgeToEdge
import androidx.activity.compose.setContent
import dev.petko.md.project.ui.app.WorkoutLogApp
import dev.petko.md.project.data.WorkoutLogDatabase

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        val sessionDao = WorkoutLogDatabase.getInstance(applicationContext).workoutSessionDao()
        setContent {
            WorkoutLogApp(sessionDao)
        }
    }
}