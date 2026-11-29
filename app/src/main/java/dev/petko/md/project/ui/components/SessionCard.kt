package dev.petko.md.project.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.petko.md.project.R
import dev.petko.md.project.data.WorkoutSession
import dev.petko.md.project.data.WorkoutSet
import dev.petko.md.project.ui.session.WorkoutCatalog
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale
import java.text.NumberFormat
import androidx.compose.ui.platform.LocalLocale

@Composable
internal fun SessionCard(
    session: WorkoutSession,
    sets: List<WorkoutSet> = emptyList(),
    onEdit: (() -> Unit)? = null,
    onDelete: (() -> Unit)? = null
) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                WorkoutCatalog.labelResource(session.activity)?.let { stringResource(it) } ?: session.activity,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                stringResource(
                    R.string.session_date_duration,
                    session.date.format(
                        DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM)
                            .withLocale(LocalLocale.current.platformLocale)
                    ),
                    session.durationMinutes
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            WorkoutCatalog.labelResource(session.bodyPart)?.let { labelRes ->
                Text(
                    stringResource(R.string.session_body_part, stringResource(labelRes)),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            val locationLabelRes = WorkoutCatalog.labelResource(session.location)
            if (session.location != WorkoutCatalog.UNSPECIFIED) {
                Text(
                    stringResource(
                        R.string.session_location,
                        locationLabelRes?.let { stringResource(it) } ?: session.location
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (session.notes.isNotBlank()) {
                Text(session.notes, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (sets.isNotEmpty()) {
                val reps = sets.sumOf(WorkoutSet::reps)
                Text(
                    stringResource(R.string.session_set_summary, sets.size, reps),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                sets.forEach { set ->
                    val weight = NumberFormat.getNumberInstance(LocalLocale.current.platformLocale).apply {
                        maximumFractionDigits = 1
                    }.format(set.weightKg)
                    Text(
                        stringResource(R.string.session_set_detail, set.setNumber, set.reps, weight) +
                            if (set.isPowerSet) " · ${stringResource(R.string.power_set_marker)}" else "",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
            if (onEdit != null || onDelete != null) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    onEdit?.let {
                        IconButton(onClick = it) {
                            Icon(Icons.Filled.Edit, contentDescription = stringResource(R.string.edit_session_accessibility))
                        }
                    }
                    onDelete?.let {
                        IconButton(onClick = it) {
                            Icon(Icons.Filled.Delete, contentDescription = stringResource(R.string.delete_session_accessibility))
                        }
                    }
                }
            }
        }
    }
}
