package kishore.beacon.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kishore.beacon.domain.Alert
import kishore.beacon.domain.AlertRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

enum class AlertFilter { All, Pending, Acknowledged }

data class AlertsUiState(
    val alerts: List<Alert>,
    val filter: AlertFilter,
) {
    val visibleAlerts = alerts.filter {
        when (filter) {
            AlertFilter.All -> true
            AlertFilter.Pending -> !it.acknowledged
            AlertFilter.Acknowledged -> it.acknowledged
        }
    }
}

class AlertsViewModel(
    private val repository: AlertRepository,
) : ViewModel() {
    private val filter = MutableStateFlow(AlertFilter.All)
    val state = combine(repository.alerts, filter, ::AlertsUiState)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AlertsUiState(repository.alerts.value, filter.value))

    fun selectFilter(value: AlertFilter) {
        filter.value = value
    }

    fun toggle(alert: Alert) {
        repository.setAcknowledged(alert.id, !alert.acknowledged)
    }
}
