package kishore.beacon.shared

import kishore.beacon.data.AlertStore
import kishore.beacon.data.LocalAlertRepository
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow

internal class PushInbox(store: AlertStore) {
    val repository = LocalAlertRepository(store)
    private val taps = Channel<String>(Channel.CONFLATED)
    val selections = taps.receiveAsFlow()

    fun open(id: String) {
        taps.trySend(id)
    }
}
