package dev.petko.md.project.composables

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.petko.md.project.data.HobbySession

@Composable
internal fun HistoryScreen(sessions: List<HobbySession>, modifier: Modifier = Modifier) {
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
            sessions.sortedByDescending(HobbySession::date).forEach { SessionCard(it) }
        }
    }
}
