package dev.petko.md.project.composables

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.petko.md.project.data.HobbySession
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters

@Composable
internal fun HomeScreen(
    sessions: List<HobbySession>,
    onLogSession: () -> Unit,
    modifier: Modifier = Modifier
) {
    val today = LocalDate.now()
    val weekStart = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
    val thisWeek = sessions.filter { it.date >= weekStart && it.date <= today }
    val recentSessions = sessions.sortedByDescending(HobbySession::date).take(3)

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("Hobby Log", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text("Make time for what you love.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                SummaryValue("This week", thisWeek.size.toString(), "sessions", Color.White)
                SummaryValue(
                    "Time",
                    thisWeek.sumOf(HobbySession::durationMinutes).toString(),
                    "minutes",
                    Color.White
                )
            }
        }

        Button(onClick = onLogSession, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
            Text("Log a session")
        }

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Recent sessions", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
            if (recentSessions.isEmpty()) {
                EmptyState(
                    title = "Your hobby starts here",
                    message = "Log your first session to see your progress take shape."
                )
            } else {
                recentSessions.forEach { SessionCard(it) }
            }
        }
    }
}
