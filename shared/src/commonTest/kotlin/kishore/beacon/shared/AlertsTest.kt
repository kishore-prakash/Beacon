package kishore.beacon.shared

import kishore.beacon.data.AlertStore
import kishore.beacon.data.LocalAlertRepository
import kishore.beacon.presentation.AlertFilter
import kishore.beacon.presentation.AlertsUiState
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class AlertsTest {
    private val saved = mutableSetOf<String>()
    private val store = object : AlertStore {
        override var messages = "[]"

        override fun contains(id: String) = id in saved

        override fun save(id: String, acknowledged: Boolean) {
            if (acknowledged) saved.add(id) else saved.remove(id)
        }
    }
    private val repository = LocalAlertRepository(store)

    @Test
    fun acknowledgementMovesOnlyTheSelectedAlert() {
        val initial = repository.alerts.value
        val selected = initial.first()
        repository.setAcknowledged(selected.id, true)
        val updated = repository.alerts.value

        assertEquals(initial.drop(1), AlertsUiState(updated, AlertFilter.Pending).visibleAlerts)
        assertEquals(listOf(selected.copy(acknowledged = true)), AlertsUiState(updated, AlertFilter.Acknowledged).visibleAlerts)
        assertEquals(updated, AlertsUiState(updated, AlertFilter.All).visibleAlerts)
    }

    @Test
    fun undoSurvivesReopeningTheInbox() {
        val id = repository.alerts.value.first().id
        repository.setAcknowledged(id, true)
        val reopened = LocalAlertRepository(store)
        assertTrue(reopened.alerts.value.first().acknowledged)
        reopened.setAcknowledged(id, false)
        assertFalse(LocalAlertRepository(store).alerts.value.first().acknowledged)
    }

    @Test
    fun unknownIdsAreIgnored() {
        repository.setAcknowledged("missing", true)
        assertTrue(saved.isEmpty())
    }

    private val payload = """
        {
            "id":"bridge-42", "title":"Bridge reopened", "area":"Halasuru",
            "latitude":12.9, "longitude":77.6, "severity":"Advisory",
            "issued":"11:30 AM", "summary":"Traffic restored", "update":"Both lanes open"
        }
    """.trimIndent()

    @Test
    fun duplicatePushPreservesAcknowledgementAfterRelaunch() {
        val alert = requireNotNull(repository.receive(payload))
        repository.setAcknowledged(alert.id, true)
        val reopened = LocalAlertRepository(store)
        assertEquals(null, reopened.receive(payload))
        assertEquals(alert.copy(acknowledged = true), reopened.alerts.value.first())
        assertEquals(1, reopened.alerts.value.count { it.id == alert.id })
        assertEquals(alert.id, reopened.alertId(payload))
    }

    @Test
    fun invalidPushDoesNotChangeTheInbox() {
        val initial = repository.alerts.value
        listOf(
            "{",
            "{}",
            payload.replace("12.9", "95.0"),
            payload.replace("Advisory", "Unknown"),
            payload.replace("bridge-42", ""),
            payload.replace("Bridge reopened", " "),
        ).forEach { assertEquals(null, repository.receive(it)) }
        assertEquals(initial, repository.alerts.value)
        assertEquals("[]", store.messages)
    }

    @Test
    fun historyKeepsTheLatestHundredPushesAndTheSampleFeed() {
        val initial = repository.alerts.value
        repeat(101) { repository.receive(payload.replace("bridge-42", "bridge-$it")) }
        val alerts = LocalAlertRepository(store).alerts.value
        assertEquals("push.bridge-100", alerts.first().id)
        assertEquals("push.bridge-1", alerts[99].id)
        assertEquals(initial, alerts.drop(100))
    }
}
