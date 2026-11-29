package dev.petko.md.project.ui.session

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import dev.petko.md.project.R

internal data class WorkoutSetFormState(
    val repsText: String = "",
    val weightText: String = "0",
    val isPowerSet: Boolean = false
)

@Composable
internal fun WorkoutSetEditor(
    sets: List<WorkoutSetFormState>,
    onSetChanged: (Int, WorkoutSetFormState) -> Unit,
    onAddSet: () -> Unit,
    onRemoveSet: (Int) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(stringResource(R.string.workout_sets), style = MaterialTheme.typography.titleLarge)
        sets.forEachIndexed { index, set ->
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            stringResource(R.string.set_number, index + 1),
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = { onRemoveSet(index) },
                            enabled = sets.size > 1
                        ) {
                            Icon(
                                Icons.Filled.Delete,
                                contentDescription = stringResource(R.string.remove_set)
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedTextField(
                            value = set.repsText,
                            onValueChange = { value ->
                                onSetChanged(index, set.copy(repsText = value.filter(Char::isDigit)))
                            },
                            label = { Text(stringResource(R.string.reps)) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = set.weightText,
                            onValueChange = { value ->
                                onSetChanged(
                                    index,
                                    set.copy(weightText = value.filter { it.isDigit() || it == '.' })
                                )
                            },
                            label = { Text(stringResource(R.string.weight_kg)) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(stringResource(R.string.power_set), modifier = Modifier.weight(1f))
                        Switch(
                            checked = set.isPowerSet,
                            onCheckedChange = { checked ->
                                onSetChanged(index, set.copy(isPowerSet = checked))
                            }
                        )
                    }
                }
            }
        }
        Button(onClick = onAddSet, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Filled.Add, contentDescription = null)
            Text(stringResource(R.string.add_set))
        }
    }
}
