package kishore.beacon.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kishore.beacon.domain.Alert
import kishore.beacon.domain.Severity

private val ink = Color(0xFF132F36)
private val muted = Color(0xFF51676C)
private val teal = Color(0xFF00685F)

@Composable
fun AlertsScreen(
    state: AlertsUiState,
    onFilter: (AlertFilter) -> Unit,
    onNotifications: () -> Unit,
    onOpen: (Alert) -> Unit,
) {
    Column(Modifier.fillMaxSize().background(Color(0xFFF2F6F5))) {
        Column(Modifier.fillMaxWidth().background(ink).padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Warning, null, tint = Color(0xFF9AECD3))
                Text("  BEACON", color = Color.White, letterSpacing = 2.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.weight(1f))
                IconButton(onClick = onNotifications) {
                    Icon(Icons.Default.Notifications, "Enable notifications", tint = Color.White)
                }
                Text("DEMO DATA", color = Color(0xFF9AECD3), style = MaterialTheme.typography.labelMedium)
            }
            Text("Local alerts", fontSize = 32.sp, fontWeight = FontWeight.Bold, color = Color.White)
            Text("${state.alerts.count { !it.acknowledged }} pending", color = Color(0xFFB7D5D2))
        }
        Row(
            Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            AlertFilter.entries.forEach { filter ->
                FilterChip(
                    selected = state.filter == filter,
                    onClick = { onFilter(filter) },
                    label = { Text(filter.name) },
                    shape = CircleShape,
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = teal, selectedLabelColor = Color.White),
                )
            }
        }
        val listState = rememberLazyListState()
        LaunchedEffect(state.filter, state.visibleAlerts.firstOrNull()?.id) {
            if (listState.firstVisibleItemIndex <= 1 && listState.firstVisibleItemScrollOffset == 0) {
                listState.scrollToItem(0)
            }
        }
        LazyColumn(
            state = listState,
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (state.visibleAlerts.isEmpty()) {
                item {
                    val message = if (state.filter == AlertFilter.Pending) "All caught up" else "No acknowledgements yet"
                    Text(message, Modifier.padding(16.dp), color = muted)
                }
            }
            items(state.visibleAlerts, key = Alert::id) { alert ->
                Surface(shape = RoundedCornerShape(18.dp), color = Color.White) {
                    Column(Modifier.fillMaxWidth().clickable { onOpen(alert) }.padding(18.dp)) {
                        AlertHeading(alert)
                        Spacer(Modifier.height(8.dp))
                        Text(alert.summary, color = muted, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }
}

@Composable
private fun AlertHeading(alert: Alert) {
    val accent = when (alert.severity) {
        Severity.Warning -> Color(0xFFB33623)
        Severity.Watch -> Color(0xFF935300)
        Severity.Advisory -> Color(0xFF225F97)
    }
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            alert.severity.name.uppercase(),
            Modifier.background(accent.copy(alpha = 0.09f), CircleShape).padding(horizontal = 10.dp, vertical = 4.dp),
            color = accent,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
        )
        Spacer(Modifier.weight(1f))
        if (alert.acknowledged) {
            Icon(Icons.Default.Check, "Acknowledged", Modifier.size(20.dp), tint = teal)
            Spacer(Modifier.width(6.dp))
        }
        Text(alert.issued, color = muted, style = MaterialTheme.typography.labelMedium)
    }
    Spacer(Modifier.height(10.dp))
    Text(alert.title, color = ink, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
    Text(alert.area, color = teal, style = MaterialTheme.typography.bodyMedium)
}

@Composable
fun AlertDetailScreen(
    alert: Alert,
    onBack: () -> Unit,
    onToggle: () -> Unit,
) {
    Column(Modifier.fillMaxSize().background(Color.White).verticalScroll(rememberScrollState()).padding(20.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") }
            Text("Demo alert", color = muted)
        }
        Spacer(Modifier.height(28.dp))
        AlertHeading(alert)
        Spacer(Modifier.height(24.dp))
        Text(alert.summary, style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(12.dp))
        Text(alert.update, color = muted)
        Spacer(Modifier.height(32.dp))
        Button(onClick = onToggle, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = teal)) {
            Text(if (alert.acknowledged) "Undo acknowledgement" else "Acknowledge")
        }
    }
}
