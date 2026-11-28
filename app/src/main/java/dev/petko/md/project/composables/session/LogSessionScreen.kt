package dev.petko.md.project.composables.session

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.petko.md.project.R
import dev.petko.md.project.data.HobbySession
import java.time.LocalDate

@Composable
internal fun LogSessionScreen(
    initialSession: HobbySession?,
    onSave: (HobbySession) -> Unit,
    modifier: Modifier = Modifier
) {
    var activity by rememberSaveable(initialSession?.id) { mutableStateOf(initialSession?.activity.orEmpty()) }
    var dateText by rememberSaveable(initialSession?.id) {
        mutableStateOf(initialSession?.date?.toString() ?: LocalDate.now().toString())
    }
    var durationText by rememberSaveable(initialSession?.id) {
        mutableStateOf(initialSession?.durationMinutes?.toString().orEmpty())
    }
    var notes by rememberSaveable(initialSession?.id) { mutableStateOf(initialSession?.notes.orEmpty()) }

    val date = runCatching { LocalDate.parse(dateText) }.getOrNull()
    val duration = durationText.toIntOrNull()
    val canSave = activity.isNotBlank() && date != null && duration != null && duration > 0

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(stringResource(R.string.capture_moment), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        OutlinedTextField(
            value = activity,
            onValueChange = { activity = it },
            label = { Text(stringResource(R.string.activity)) },
            placeholder = { Text(stringResource(R.string.activity_example)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = dateText,
            onValueChange = { dateText = it },
            label = { Text(stringResource(R.string.date)) },
            supportingText = { Text(stringResource(R.string.date_format_hint)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = durationText,
            onValueChange = { value -> durationText = value.filter(Char::isDigit) },
            label = { Text(stringResource(R.string.duration_minutes)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = notes,
            onValueChange = { notes = it },
            label = { Text(stringResource(R.string.notes_optional)) },
            minLines = 3,
            modifier = Modifier.fillMaxWidth()
        )
        Button(
            onClick = {
                if (date != null && duration != null) {
                    onSave(
                        HobbySession(
                            id = initialSession?.id ?: 0,
                            activity = activity.trim(),
                            date = date,
                            durationMinutes = duration,
                            notes = notes.trim()
                        )
                    )
                }
            },
            enabled = canSave,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.save_session))
        }
    }
}
