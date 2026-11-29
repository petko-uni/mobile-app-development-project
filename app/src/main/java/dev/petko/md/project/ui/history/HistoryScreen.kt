package dev.petko.md.project.ui.history

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.petko.md.project.R
import dev.petko.md.project.ui.components.EmptyState
import dev.petko.md.project.ui.components.SessionCard
import dev.petko.md.project.data.WorkoutSession
import dev.petko.md.project.data.WorkoutSet
import dev.petko.md.project.ui.session.WorkoutCatalog
import java.time.LocalDate

@SuppressLint("LocalContextGetResourceValueCall")
@Composable
internal fun HistoryScreen(
    sessions: List<WorkoutSession>,
    setsByWorkoutId: Map<Int, List<WorkoutSet>>,
    onEditSession: (WorkoutSession) -> Unit,
    onDeleteSession: (WorkoutSession) -> Unit,
    modifier: Modifier = Modifier
) {
    var sessionPendingDelete by remember { mutableStateOf<WorkoutSession?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var onlyThisWeek by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val activityLabels = remember(context) {
        WorkoutCatalog.exercises.associate { option ->
            option.key to context.getString(option.labelRes)
        }
    }
    val visibleSessions = filterSessions(
        sessions,
        searchQuery,
        onlyThisWeek,
        LocalDate.now(),
        activityLabels
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(stringResource(R.string.history), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Text(stringResource(R.string.history_tagline), color = MaterialTheme.colorScheme.onSurfaceVariant)
        if (sessions.isEmpty()) {
            EmptyState(
                title = stringResource(R.string.history_empty_title),
                message = stringResource(R.string.history_empty_message)
            )
        } else {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                label = { Text(stringResource(R.string.search_sessions)) },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(
                                Icons.Filled.Clear,
                                contentDescription = stringResource(R.string.clear_search)
                            )
                        }
                    }
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = !onlyThisWeek,
                    onClick = { onlyThisWeek = false },
                    label = { Text(stringResource(R.string.all_time)) }
                )
                FilterChip(
                    selected = onlyThisWeek,
                    onClick = { onlyThisWeek = true },
                    label = { Text(stringResource(R.string.this_week_filter)) }
                )
            }
            if (visibleSessions.isEmpty()) {
                EmptyState(
                    title = stringResource(R.string.no_matching_sessions),
                    message = stringResource(R.string.no_matching_sessions_message)
                )
            } else {
                visibleSessions.forEach { session ->
                    SessionCard(
                        session = session,
                        sets = setsByWorkoutId[session.id].orEmpty(),
                        onEdit = { onEditSession(session) },
                        onDelete = { sessionPendingDelete = session }
                    )
                }
            }
        }
    }

    sessionPendingDelete?.let { session ->
        AlertDialog(
            onDismissRequest = { sessionPendingDelete = null },
            title = { Text(stringResource(R.string.delete_session_title)) },
            text = { Text(stringResource(R.string.delete_session_message, session.activity)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteSession(session)
                        sessionPendingDelete = null
                    }
                ) {
                    Text(stringResource(R.string.delete))
                }
            },
            dismissButton = {
                TextButton(onClick = { sessionPendingDelete = null }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }
}
