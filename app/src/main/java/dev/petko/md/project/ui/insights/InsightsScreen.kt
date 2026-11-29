package dev.petko.md.project.ui.insights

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
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.petko.md.project.R
import dev.petko.md.project.ui.components.SummaryValue
import dev.petko.md.project.data.WorkoutSession

@Composable
internal fun InsightsScreen(sessions: List<WorkoutSession>, modifier: Modifier = Modifier) {
    val totalMinutes = sessions.sumOf(WorkoutSession::durationMinutes)
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(stringResource(R.string.insights), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Text(stringResource(R.string.insights_tagline), color = MaterialTheme.colorScheme.onSurfaceVariant)
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                SummaryValue(
                    stringResource(R.string.sessions_logged),
                    sessions.size.toString(),
                    stringResource(R.string.total),
                    MaterialTheme.colorScheme.onSurface
                )
                SummaryValue(
                    stringResource(R.string.time_invested),
                    totalMinutes.toString(),
                    pluralStringResource(R.plurals.minute_count, totalMinutes, totalMinutes),
                    MaterialTheme.colorScheme.onSurface
                )
            }
        }
        if (sessions.isEmpty()) {
            Text(stringResource(R.string.insights_empty_message), color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        InspirationCard()
    }
}
