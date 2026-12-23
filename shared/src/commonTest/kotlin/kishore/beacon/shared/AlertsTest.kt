package kishore.beacon.shared

import kishore.beacon.data.Acknowledgements
import kishore.beacon.data.LocalAlertRepository
import kishore.beacon.presentation.AlertFilter
import kishore.beacon.presentation.AlertsUiState
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class AlertsTest {
    private val saved = mutableSetOf<String>()
    private val store = object : Acknowledgements {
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
}
