package kishore.beacon.data

import kishore.beacon.domain.Alert
import kishore.beacon.domain.AlertRepository
import kishore.beacon.domain.Severity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

interface Acknowledgements {
    fun contains(id: String): Boolean

    fun save(id: String, acknowledged: Boolean)
}

class LocalAlertRepository(
    private val store: Acknowledgements,
) : AlertRepository {
    private val items = MutableStateFlow(sampleAlerts.map { it.copy(acknowledged = store.contains(it.id)) })
    override val alerts = items.asStateFlow()

    override fun setAcknowledged(id: String, acknowledged: Boolean) {
        val current = items.value.firstOrNull { it.id == id } ?: return
        if (current.acknowledged == acknowledged) return

        store.save(id, acknowledged)
        items.value = items.value.map { if (it == current) it.copy(acknowledged = acknowledged) else it }
    }
}

private val sampleAlerts = listOf(
    Alert(
        id = "underpass",
        title = "Underpass flooded",
        area = "Halasuru, Bengaluru",
        latitude = 12.9755,
        longitude = 77.6245,
        severity = Severity.Warning,
        issued = "10:42 AM",
        summary = "Water has cut off both lanes near the lake.",
        update = "The east approach is closed. Crews are pumping water from the underpass and will inspect the road before reopening it.",
    ),
    Alert(
        id = "rain",
        title = "Heavy rain expected",
        area = "Indiranagar, Bengaluru",
        latitude = 12.9784,
        longitude = 77.6408,
        severity = Severity.Watch,
        issued = "10:18 AM",
        summary = "A second band of rain is moving east.",
        update = "The district team is monitoring low-lying streets. The next rainfall report is due at noon.",
    ),
    Alert(
        id = "power",
        title = "Power restoration",
        area = "Domlur, Bengaluru",
        latitude = 12.9609,
        longitude = 77.6387,
        severity = Severity.Advisory,
        issued = "9:55 AM",
        summary = "Repair crews have restored two of three feeders.",
        update = "The final feeder is under inspection. Street lighting along the service road remains offline.",
    ),
    Alert(
        id = "bus",
        title = "Bus stop relocated",
        area = "Trinity Circle, Bengaluru",
        latitude = 12.972,
        longitude = 77.617,
        severity = Severity.Advisory,
        issued = "9:20 AM",
        summary = "Eastbound services are using a temporary stop.",
        update = "The temporary stop is beside the metro entrance. Westbound routes are running as scheduled.",
    ),
)
