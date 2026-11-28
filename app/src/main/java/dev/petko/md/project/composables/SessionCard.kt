package dev.petko.md.project.composables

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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.petko.md.project.data.HobbySession
import java.time.format.DateTimeFormatter

@Composable
internal fun SessionCard(
    session: HobbySession,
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
            Text(session.activity, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Text(
                "${session.date.format(DateTimeFormatter.ofPattern("MMM d, yyyy"))} · ${session.durationMinutes} min",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (session.notes.isNotBlank()) {
                Text(session.notes, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (onEdit != null || onDelete != null) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    onEdit?.let {
                        IconButton(onClick = it) {
                            Icon(Icons.Filled.Edit, contentDescription = "Edit session")
                        }
                    }
                    onDelete?.let {
                        IconButton(onClick = it) {
                            Icon(Icons.Filled.Delete, contentDescription = "Delete session")
                        }
                    }
                }
            }
        }
    }
}
