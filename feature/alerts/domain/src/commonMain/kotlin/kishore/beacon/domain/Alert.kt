package kishore.beacon.domain

import kotlinx.coroutines.flow.StateFlow

enum class Severity { Warning, Watch, Advisory }

data class Alert(
    val id: String,
    val title: String,
    val area: String,
    val latitude: Double,
    val longitude: Double,
    val severity: Severity,
    val issued: String,
    val summary: String,
    val update: String,
    val acknowledged: Boolean = false,
)

interface AlertRepository {
    val alerts: StateFlow<List<Alert>>

    fun setAcknowledged(id: String, acknowledged: Boolean)
}
