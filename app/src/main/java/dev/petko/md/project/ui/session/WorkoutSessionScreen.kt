package dev.petko.md.project.ui.session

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
import dev.petko.md.project.data.WorkoutSession
import dev.petko.md.project.ui.components.WorkoutDropdown
import java.time.LocalDate

@Composable
internal fun WorkoutSessionScreen(
    initialSession: WorkoutSession?,
    onSave: (WorkoutSession) -> Unit,
    modifier: Modifier = Modifier
) {
    var bodyPart by rememberSaveable(initialSession?.id) {
        mutableStateOf(initialSession?.bodyPart?.takeUnless { it == WorkoutCatalog.UNSPECIFIED }.orEmpty())
    }
    var activity by rememberSaveable(initialSession?.id) {
        mutableStateOf(
            initialSession?.activity?.takeIf { key ->
                WorkoutCatalog.exercisesFor(initialSession.bodyPart).any { it.key == key }
            }.orEmpty()
        )
    }
    var location by rememberSaveable(initialSession?.id) {
        mutableStateOf(
            initialSession?.location?.let { key ->
                when {
                    WorkoutCatalog.locations.any { it.key == key } -> key
                    key == WorkoutCatalog.UNSPECIFIED -> ""
                    else -> WorkoutCatalog.OTHER_LOCATION
                }
            }.orEmpty()
        )
    }
    var customLocation by rememberSaveable(initialSession?.id) {
        mutableStateOf(
            initialSession?.location?.takeUnless {
                it == WorkoutCatalog.UNSPECIFIED || WorkoutCatalog.locations.any { option -> option.key == it }
            }.orEmpty()
        )
    }
    var dateText by rememberSaveable(initialSession?.id) {
        mutableStateOf(initialSession?.date?.toString() ?: LocalDate.now().toString())
    }
    var durationText by rememberSaveable(initialSession?.id) {
        mutableStateOf(initialSession?.durationMinutes?.toString().orEmpty())
    }
    var notes by rememberSaveable(initialSession?.id) { mutableStateOf(initialSession?.notes.orEmpty()) }

    val date = runCatching { LocalDate.parse(dateText) }.getOrNull()
    val duration = durationText.toIntOrNull()
    val locationIsValid = location.isNotBlank() &&
        (location != WorkoutCatalog.OTHER_LOCATION || customLocation.isNotBlank())
    val canSave = bodyPart.isNotBlank() && activity.isNotBlank() && locationIsValid &&
        date != null && duration != null && duration > 0

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(stringResource(R.string.capture_moment), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        WorkoutDropdown(
            labelRes = R.string.workout_location,
            placeholderRes = R.string.choose_location,
            selectedKey = location,
            options = WorkoutCatalog.locations,
            onSelected = { selected ->
                location = selected
                if (selected != WorkoutCatalog.OTHER_LOCATION) customLocation = ""
            }
        )
        if (location == WorkoutCatalog.OTHER_LOCATION) {
            OutlinedTextField(
                value = customLocation,
                onValueChange = { customLocation = it },
                label = { Text(stringResource(R.string.custom_location)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }
        WorkoutDropdown(
            labelRes = R.string.body_part,
            placeholderRes = R.string.choose_body_part,
            selectedKey = bodyPart,
            options = WorkoutCatalog.bodyParts,
            onSelected = { selected ->
                if (selected != bodyPart) activity = ""
                bodyPart = selected
            }
        )
        WorkoutDropdown(
            labelRes = R.string.exercise,
            placeholderRes = R.string.choose_exercise,
            selectedKey = activity,
            options = WorkoutCatalog.exercisesFor(bodyPart),
            onSelected = { activity = it },
            enabled = bodyPart.isNotBlank()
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
                        WorkoutSession(
                            id = initialSession?.id ?: 0,
                            activity = activity,
                            date = date,
                            durationMinutes = duration,
                            notes = notes.trim(),
                            bodyPart = bodyPart,
                            location = if (location == WorkoutCatalog.OTHER_LOCATION) {
                                customLocation.trim()
                            } else {
                                location
                            }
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
