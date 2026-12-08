package study.focus.companion

import android.os.Bundle
import android.os.SystemClock
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import study.focus.core.DisconnectedIntegration
import study.focus.core.FocusState
import study.focus.core.IntegrationAvailability
import study.focus.core.MAX_LABEL
import study.focus.core.SocialCapability
import java.io.File
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.util.UUID

class MainActivity : ComponentActivity() {
    private lateinit var store: SnapshotStore
    private var session by mutableStateOf(FocusState())
    private var issue by mutableStateOf<String?>(null)
    private var blocked by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        store = SnapshotStore(File(noBackupFilesDir, "focus-v1.json"))
        runCatching { store.read() }.onSuccess { session = it }.onFailure {
            blocked = true
            issue = "Session history could not be read. Your file has not been changed."
        }
        setContent {
            FocusTheme {
                var now by remember { mutableLongStateOf(SystemClock.elapsedRealtime()) }
                val running = session.active?.runningSinceMs != null
                LaunchedEffect(running) {
                    now = SystemClock.elapsedRealtime()
                    if (running) {
                        var checkpoint = now
                        while (true) {
                            delay(250)
                            now = SystemClock.elapsedRealtime()
                            if (now - checkpoint >= 5000) {
                                persist(session, now)
                                checkpoint = now
                            }
                        }
                    }
                }
                FocusScreen(
                    session = session, now = now, issue = issue, blocked = blocked,
                    onStart = { name -> change { state, t -> state.start(UUID.randomUUID().toString(), name, t) } },
                    onPause = { change { state, t -> state.pause(t) } },
                    onResume = { change { state, t -> state.resume(t) } },
                    onFinish = { change { state, t -> state.finish(t, System.currentTimeMillis()) } },
                )
            }
        }
    }

    override fun onStop() {
        if (session.active?.runningSinceMs != null) change { state, t -> state.pause(t) }
        super.onStop()
    }

    private fun change(reduce: (FocusState, Long) -> FocusState) {
        if (blocked) return
        val now = SystemClock.elapsedRealtime()
        val next = reduce(session, now)
        // Always stop counting background time, even if disk is temporarily unavailable.
        if (persist(next, now) || (next.active != null && next.active?.runningSinceMs == null)) {
            session = next
        }
    }

    private fun persist(next: FocusState, now: Long): Boolean =
        runCatching { store.write(next.pause(now)) }.fold(
            onSuccess = { issue = null; true },
            onFailure = { issue = "Couldn’t save on this device. Check free storage and try again."; false },
        )
}

@Composable
private fun FocusTheme(content: @Composable () -> Unit) {
    val dark = isSystemInDarkTheme()
    val scheme = if (dark) darkColorScheme(
        primary = Color(0xFFC9DFA2), onPrimary = Color(0xFF263511),
        background = Color(0xFF131612), surface = Color(0xFF1C2119), onSurface = Color(0xFFE8EBDD),
        surfaceVariant = Color(0xFF293027), onSurfaceVariant = Color(0xFFBBC5B2),
    ) else lightColorScheme(
        primary = Color(0xFF3B5522), onPrimary = Color.White,
        background = Color(0xFFF5F6EF), surface = Color(0xFFFFFFFF), onSurface = Color(0xFF20281C),
        surfaceVariant = Color(0xFFE7ECDF), onSurfaceVariant = Color(0xFF414C3B),
    )
    MaterialTheme(colorScheme = scheme, content = content)
}

@Composable
private fun FocusScreen(
    session: FocusState, now: Long, issue: String?, blocked: Boolean,
    onStart: (String) -> Unit, onPause: () -> Unit, onResume: () -> Unit, onFinish: () -> Unit,
) {
    var label by rememberSaveable { mutableStateOf("") }
    var confirmFinish by rememberSaveable { mutableStateOf(false) }
    val active = session.active
    val status = DisconnectedIntegration.availability(SocialCapability.SHARED_ACTIVITY)
    if (confirmFinish && active != null) {
        AlertDialog(onDismissRequest = { confirmFinish = false }, title = { Text("Finish session?") },
            text = { Text("Your focus time will stay in your history on this device.") },
            confirmButton = { TextButton(onClick = { confirmFinish = false; onFinish() }) { Text("Finish") } },
            dismissButton = { TextButton(onClick = { confirmFinish = false }) { Text("Keep session") } })
    }
    Surface(color = MaterialTheme.colorScheme.background, modifier = Modifier.fillMaxSize()) {
        Box(Modifier.fillMaxSize().safeDrawingPadding(), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier.widthIn(max = 560.dp).fillMaxWidth().imePadding(),
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 28.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                item {
                    Text("FOCUS COMPANION", style = MaterialTheme.typography.labelLarge,
                        letterSpacing = 2.sp, color = MaterialTheme.colorScheme.primary)
                    Text("Study timer", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.SemiBold)
                }
                if (issue != null) item { Text(issue, color = MaterialTheme.colorScheme.error) }
                item {
                    ElevatedCard(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text(active?.label ?: "Ready to focus", style = MaterialTheme.typography.titleLarge)
                            Text(formatElapsed(active?.durationAt(now) ?: 0), fontFamily = FontFamily.Monospace,
                                style = MaterialTheme.typography.headlineLarge)
                            if (active == null) {
                                OutlinedTextField(value = label, onValueChange = { label = it.take(MAX_LABEL) },
                                    singleLine = true, label = { Text("Subject (optional)") }, enabled = !blocked,
                                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done), modifier = Modifier.fillMaxWidth())
                                Button(enabled = !blocked, onClick = { onStart(label) }, modifier = Modifier.fillMaxWidth()) {
                                    Text("Start focus")
                                }
                            } else {
                                val running = active.runningSinceMs != null
                                Text(if (running) "Running" else "Paused", style = MaterialTheme.typography.labelLarge)
                                Button(onClick = if (running) onPause else onResume, modifier = Modifier.fillMaxWidth()) {
                                    Text(if (running) "Pause" else "Resume")
                                }
                                OutlinedButton(onClick = { confirmFinish = true }, modifier = Modifier.fillMaxWidth()) {
                                    Text("Finish session")
                                }
                            }
                        }
                    }
                }
                item {
                    Text("On this device", style = MaterialTheme.typography.titleLarge)
                    if (session.history.isEmpty()) Text("Finished sessions will appear here.")
                }
                items(session.history, key = { it.id }) { record ->
                    OutlinedCard(Modifier.fillMaxWidth()) {
                        Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Column(Modifier.weight(1f)) {
                                Text(record.label, style = MaterialTheme.typography.titleMedium)
                                Text(Instant.ofEpochMilli(record.endedEpochMs).atZone(ZoneId.systemDefault())
                                    .format(DateTimeFormatter.ofPattern("MMM d, yyyy")),
                                    style = MaterialTheme.typography.bodySmall)
                            }
                            Text(formatElapsed(record.durationMs), style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
                item {
                    if (status is IntegrationAvailability.Unavailable) {
                        Text(status.reason, style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

private fun formatElapsed(ms: Long): String {
    val seconds = ms / 1000
    return String.format(Locale.ROOT, "%02d:%02d:%02d", seconds / 3600, (seconds / 60) % 60, seconds % 60)
}
