package dev.petko.md.project.composables

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import dev.petko.md.project.data.HobbySession

private enum class HobbyScreen(val label: String) {
    HOME("Home"),
    HISTORY("History"),
    INSIGHTS("Insights"),
    LOG_SESSION("Log a session")
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
internal fun HobbyLogApp() {
    var selectedScreenName by rememberSaveable { mutableStateOf(HobbyScreen.HOME.name) }
    val sessions = remember { mutableStateListOf<HobbySession>() }
    val selectedScreen = HobbyScreen.valueOf(selectedScreenName)

    HobbyLogTheme {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                if (selectedScreen == HobbyScreen.LOG_SESSION) {
                    TopAppBar(
                        title = { Text(selectedScreen.label) },
                        navigationIcon = {
                            TextButton(onClick = { selectedScreenName = HobbyScreen.HOME.name }) {
                                Text("Back")
                            }
                        }
                    )
                }
            },
            bottomBar = {
                if (selectedScreen != HobbyScreen.LOG_SESSION) {
                    NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                        listOf(
                            HobbyScreen.HOME to Icons.Filled.Home,
                            HobbyScreen.HISTORY to Icons.Filled.History,
                            HobbyScreen.INSIGHTS to Icons.Filled.BarChart
                        ).forEach { (screen, icon) ->
                            NavigationBarItem(
                                selected = selectedScreen == screen,
                                onClick = { selectedScreenName = screen.name },
                                icon = { Icon(icon, contentDescription = null) },
                                label = { Text(screen.label) }
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            when (selectedScreen) {
                HobbyScreen.HOME -> HomeScreen(
                    sessions = sessions,
                    onLogSession = { selectedScreenName = HobbyScreen.LOG_SESSION.name },
                    modifier = Modifier.padding(innerPadding)
                )
                HobbyScreen.HISTORY -> HistoryScreen(
                    sessions = sessions,
                    modifier = Modifier.padding(innerPadding)
                )
                HobbyScreen.INSIGHTS -> InsightsScreen(
                    sessions = sessions,
                    modifier = Modifier.padding(innerPadding)
                )
                HobbyScreen.LOG_SESSION -> LogSessionScreen(
                    onSave = { activity, date, duration, notes ->
                        sessions.add(
                            HobbySession(
                                id = (sessions.maxOfOrNull(HobbySession::id) ?: 0) + 1,
                                activity = activity,
                                date = date,
                                durationMinutes = duration,
                                notes = notes
                            )
                        )
                        selectedScreenName = HobbyScreen.HOME.name
                    },
                    modifier = Modifier.padding(innerPadding)
                )
            }
        }
    }
}
