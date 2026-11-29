package dev.petko.md.project.ui.app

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
import dev.petko.md.project.ui.history.HistoryScreen
import dev.petko.md.project.ui.home.HomeScreen
import dev.petko.md.project.ui.insights.InsightsScreen
import dev.petko.md.project.ui.session.WorkoutSessionScreen
import dev.petko.md.project.ui.theme.AppTheme
import dev.petko.md.project.data.WorkoutSessionDao
import dev.petko.md.project.data.WorkoutSet
import kotlinx.coroutines.launch

private enum class WorkoutScreen(val labelRes: Int) {
    HOME(R.string.home),
    HISTORY(R.string.history),
    INSIGHTS(R.string.insights),
    LOG_SESSION(R.string.log_session)
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
internal fun WorkoutLogApp(sessionDao: WorkoutSessionDao) {
    var selectedScreenName by rememberSaveable { mutableStateOf(WorkoutScreen.HOME.name) }
    var selectedSessionId by remember { mutableStateOf<Int?>(null) }
    val sessions by sessionDao.observeSessions().collectAsState(initial = emptyList())
    val sets by sessionDao.observeSets().collectAsState(initial = emptyList())
    val setsByWorkoutId = remember(sets) { sets.groupBy(WorkoutSet::workoutId) }
    val coroutineScope = rememberCoroutineScope()
    val selectedScreen = WorkoutScreen.valueOf(selectedScreenName)
    val editingSession = selectedSessionId?.let { id -> sessions.firstOrNull { it.id == id } }

    AppTheme(dynamicColor = false, darkTheme = true) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                if (selectedScreen == WorkoutScreen.LOG_SESSION) {
                    TopAppBar(
                        title = { Text(stringResource(selectedScreen.labelRes)) },
                        navigationIcon = {
                            TextButton(
                                onClick = {
                                    selectedSessionId = null
                                    selectedScreenName = WorkoutScreen.HOME.name
                                }
                            ) {
                                Text(stringResource(R.string.back))
                            }
                        }
                    )
                }
            },
            bottomBar = {
                if (selectedScreen != WorkoutScreen.LOG_SESSION) {
                    NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                        listOf(
                            WorkoutScreen.HOME to Icons.Filled.Home,
                            WorkoutScreen.HISTORY to Icons.Filled.History,
                            WorkoutScreen.INSIGHTS to Icons.Filled.BarChart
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
                WorkoutScreen.HOME -> HomeScreen(
                    sessions = sessions,
                    setsByWorkoutId = setsByWorkoutId,
                    onLogSession = { selectedScreenName = WorkoutScreen.LOG_SESSION.name },
                    modifier = Modifier.padding(innerPadding)
                )
                WorkoutScreen.HISTORY -> HistoryScreen(
                    sessions = sessions,
                    setsByWorkoutId = setsByWorkoutId,
                    onEditSession = { session ->
                        selectedSessionId = session.id
                        selectedScreenName = WorkoutScreen.LOG_SESSION.name
                    },
                    onDeleteSession = { session ->
                        coroutineScope.launch { sessionDao.delete(session) }
                    },
                    modifier = Modifier.padding(innerPadding)
                )
                WorkoutScreen.INSIGHTS -> InsightsScreen(
                    sessions = sessions,
                    sets = sets,
                    modifier = Modifier.padding(innerPadding)
                )
                WorkoutScreen.LOG_SESSION -> WorkoutSessionScreen(
                    initialSession = editingSession,
                    initialSets = editingSession?.let { setsByWorkoutId[it.id] }.orEmpty(),
                    onSave = { session, workoutSets ->
                        coroutineScope.launch {
                            sessionDao.saveWithSets(session, workoutSets)
                            selectedSessionId = null
                            selectedScreenName = WorkoutScreen.HOME.name
                        }
                    },
                    modifier = Modifier.padding(innerPadding)
                )
            }
        }
    }
}
