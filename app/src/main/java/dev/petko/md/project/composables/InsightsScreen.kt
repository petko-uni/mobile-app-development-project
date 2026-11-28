package dev.petko.md.project.composables

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.petko.md.project.data.HobbySession

@Composable
internal fun InsightsScreen(sessions: List<HobbySession>, modifier: Modifier = Modifier) {
    val totalMinutes = sessions.sumOf(HobbySession::durationMinutes)
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Insights", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Text("Small steps add up.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                SummaryValue("Sessions logged", sessions.size.toString(), "total", MaterialTheme.colorScheme.onSurface)
                SummaryValue(
                    "Time invested",
                    totalMinutes.toString(),
                    "minutes",
                    MaterialTheme.colorScheme.onSurface
                )
            }
        }
        if (sessions.isEmpty()) {
            Text("Your progress summary will grow as you log sessions.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
