package dev.petko.md.project.composables

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.SystemClock
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.petko.md.project.R
import dev.petko.md.project.data.HobbyQuote
import dev.petko.md.project.data.HobbyQuoteService
import dev.petko.md.project.data.HobbySession
import java.io.IOException
import kotlin.math.sqrt
import kotlinx.coroutines.launch
import org.json.JSONException

@Composable
internal fun InsightsScreen(sessions: List<HobbySession>, modifier: Modifier = Modifier) {
    val totalMinutes = sessions.sumOf(HobbySession::durationMinutes)
    var quote by remember { mutableStateOf<HobbyQuote?>(null) }
    var loadingQuote by remember { mutableStateOf(false) }
    var quoteLoadFailed by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current
    val sensorManager = remember {
        context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    }
    val accelerometer = remember { sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER) }
    val fetchQuote: () -> Unit = {
        if (!loadingQuote) {
            coroutineScope.launch {
                loadingQuote = true
                quoteLoadFailed = false
                try {
                    quote = HobbyQuoteService.fetchQuote()
                } catch (_: IOException) {
                    quoteLoadFailed = true
                } catch (_: JSONException) {
                    quoteLoadFailed = true
                } finally {
                    loadingQuote = false
                }
            }
        }
    }
    val currentFetchQuote by rememberUpdatedState(fetchQuote)

    DisposableEffect(sensorManager, accelerometer) {
        var lastShakeTime = 0L
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent?) {
                if (event == null) return
                val x = event.values[0] / SensorManager.GRAVITY_EARTH
                val y = event.values[1] / SensorManager.GRAVITY_EARTH
                val z = event.values[2] / SensorManager.GRAVITY_EARTH
                val acceleration = sqrt(x * x + y * y + z * z)
                val now = SystemClock.elapsedRealtime()
                if (acceleration > 2.7f && now - lastShakeTime > 1_500) {
                    lastShakeTime = now
                    currentFetchQuote()
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }
        accelerometer?.let {
            sensorManager.registerListener(listener, it, SensorManager.SENSOR_DELAY_UI)
        }
        onDispose { sensorManager.unregisterListener(listener) }
    }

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
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    stringResource(R.string.inspiration_title),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold
                )
                Text(stringResource(R.string.inspiration_hint), color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (accelerometer == null) {
                    Text(
                        stringResource(R.string.sensor_unavailable),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                quote?.let {
                    Text(it.text, style = MaterialTheme.typography.bodyLarge)
                    Text(it.author, style = MaterialTheme.typography.labelLarge)
                }
                if (quoteLoadFailed) {
                    Text(stringResource(R.string.inspiration_error), color = MaterialTheme.colorScheme.error)
                }
                Button(
                    onClick = fetchQuote,
                    enabled = !loadingQuote,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        stringResource(
                            if (loadingQuote) R.string.loading_inspiration else R.string.get_inspiration
                        )
                    )
                }
            }
        }
    }
}
