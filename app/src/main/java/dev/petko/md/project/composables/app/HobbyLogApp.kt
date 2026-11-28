package dev.petko.md.project.composables.app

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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import dev.petko.md.project.R
import dev.petko.md.project.composables.history.HistoryScreen
import dev.petko.md.project.composables.home.HomeScreen
import dev.petko.md.project.composables.insights.InsightsScreen
import dev.petko.md.project.composables.session.LogSessionScreen
import dev.petko.md.project.composables.theme.HobbyLogTheme
import dev.petko.md.project.data.HobbySession
import dev.petko.md.project.data.HobbySessionDao
import kotlinx.coroutines.launch

private enum class HobbyScreen(val labelRes: Int) {
    HOME(R.string.home),
    HISTORY(R.string.history),
    INSIGHTS(R.string.insights),
    LOG_SESSION(R.string.log_session)
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
internal fun HobbyLogApp(sessionDao: HobbySessionDao) {
    var selectedScreenName by rememberSaveable { mutableStateOf(HobbyScreen.HOME.name) }
    var selectedSessionId by remember { mutableStateOf<Int?>(null) }
    val sessions by sessionDao.observeSessions().collectAsState(initial = emptyList())
    val coroutineScope = rememberCoroutineScope()
    val selectedScreen = HobbyScreen.valueOf(selectedScreenName)
    val editingSession = selectedSessionId?.let { id -> sessions.firstOrNull { it.id == id } }

    HobbyLogTheme {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                if (selectedScreen == HobbyScreen.LOG_SESSION) {
                    TopAppBar(
                        title = { Text(stringResource(selectedScreen.labelRes)) },
                        navigationIcon = {
                            TextButton(
                                onClick = {
                                    selectedSessionId = null
                                    selectedScreenName = HobbyScreen.HOME.name
                                }
                            ) {
                                Text(stringResource(R.string.back))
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
                                label = { Text(stringResource(screen.labelRes)) }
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
                    onEditSession = { session ->
                        selectedSessionId = session.id
                        selectedScreenName = HobbyScreen.LOG_SESSION.name
                    },
                    onDeleteSession = { session ->
                        coroutineScope.launch { sessionDao.delete(session) }
                    },
                    modifier = Modifier.padding(innerPadding)
                )
                HobbyScreen.INSIGHTS -> InsightsScreen(
                    sessions = sessions,
                    modifier = Modifier.padding(innerPadding)
                )
                HobbyScreen.LOG_SESSION -> LogSessionScreen(
                    initialSession = editingSession,
                    onSave = { session ->
                        coroutineScope.launch {
                            if (session.id == 0) {
                                sessionDao.insert(session)
                            } else {
                                sessionDao.update(session)
                            }
                            selectedSessionId = null
                            selectedScreenName = HobbyScreen.HOME.name
                        }
                    },
                    modifier = Modifier.padding(innerPadding)
                )
            }
        }
    }
}
