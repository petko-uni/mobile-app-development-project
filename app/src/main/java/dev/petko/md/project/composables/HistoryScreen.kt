package dev.petko.md.project.composables

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.petko.md.project.data.HobbySession

@Composable
internal fun HistoryScreen(
    sessions: List<HobbySession>,
    onEditSession: (HobbySession) -> Unit,
    onDeleteSession: (HobbySession) -> Unit,
    modifier: Modifier = Modifier
) {
    var sessionPendingDelete by remember { mutableStateOf<HobbySession?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("History", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Text("Your sessions, all in one place.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        if (sessions.isEmpty()) {
            EmptyState(
                title = "No sessions yet",
                message = "Sessions you log will appear here."
            )
        } else {
            sessions.sortedByDescending(HobbySession::date).forEach { session ->
                SessionCard(
                    session = session,
                    onEdit = { onEditSession(session) },
                    onDelete = { sessionPendingDelete = session }
                )
            }
        }
    }

    sessionPendingDelete?.let { session ->
        AlertDialog(
            onDismissRequest = { sessionPendingDelete = null },
            title = { Text("Delete session?") },
            text = { Text("This will permanently remove “${session.activity}” from your history.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteSession(session)
                        sessionPendingDelete = null
                    }
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { sessionPendingDelete = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}
