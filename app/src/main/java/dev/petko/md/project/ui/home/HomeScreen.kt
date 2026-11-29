package dev.petko.md.project.ui.home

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
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.petko.md.project.R
import dev.petko.md.project.ui.components.EmptyState
import dev.petko.md.project.ui.components.SessionCard
import dev.petko.md.project.ui.components.SummaryValue
import dev.petko.md.project.data.WorkoutSession
import dev.petko.md.project.data.WorkoutSet
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters

@Composable
internal fun HomeScreen(
    sessions: List<WorkoutSession>,
    setsByWorkoutId: Map<Int, List<WorkoutSet>>,
    onLogSession: () -> Unit,
    modifier: Modifier = Modifier
) {
    val today = LocalDate.now()
    val weekStart = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
    val thisWeek = sessions.filter { it.date >= weekStart && it.date <= today }
    val recentSessions = sessions.sortedByDescending(WorkoutSession::date).take(3)

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                painter = painterResource(R.drawable.baseline_sports_gymnastics_24),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(36.dp)
            )
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(stringResource(R.string.workout_log), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                Text(stringResource(R.string.home_tagline), color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                SummaryValue(
                    stringResource(R.string.this_week),
                    thisWeek.size.toString(),
                    pluralStringResource(R.plurals.session_count, thisWeek.size, thisWeek.size),
                    Color.White
                )
                SummaryValue(
                    stringResource(R.string.time),
                    thisWeek.sumOf(WorkoutSession::durationMinutes).toString(),
                    pluralStringResource(
                        R.plurals.minute_count,
                        thisWeek.sumOf(WorkoutSession::durationMinutes),
                        thisWeek.sumOf(WorkoutSession::durationMinutes)
                    ),
                    Color.White
                )
            }
        }

        Button(onClick = onLogSession, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
            Text(stringResource(R.string.log_session_action))
        }

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(stringResource(R.string.recent_sessions), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
            if (recentSessions.isEmpty()) {
                EmptyState(
                    title = stringResource(R.string.home_empty_title),
                    message = stringResource(R.string.home_empty_message)
                )
            } else {
                recentSessions.forEach { session ->
                    SessionCard(session, setsByWorkoutId[session.id].orEmpty())
                }
            }
        }
    }
}
