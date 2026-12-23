package kishore.beacon.shared

import android.content.Context
import androidx.compose.runtime.Composable
import kishore.beacon.data.AlertStore

private class PreferencesStore(context: Context) : AlertStore {
    private val preferences = context.getSharedPreferences("acknowledgements", Context.MODE_PRIVATE)

    override var messages: String
        get() = preferences.getString("messages", null) ?: "[]"
        set(value) {
            preferences.edit().putString("messages", value).apply()
        }

    override fun contains(id: String) = preferences.getBoolean(id, false)

    override fun save(id: String, acknowledged: Boolean) {
        preferences.edit().putBoolean(id, acknowledged).apply()
    }
}

class AndroidPush(context: Context) {
    internal val inbox = PushInbox(PreferencesStore(context.applicationContext))

    fun receive(payload: String, notify: (String, String, String) -> Unit) {
        val alert = inbox.repository.receive(payload) ?: return
        notify(alert.id, alert.title, alert.summary)
    }

    fun open(id: String) = inbox.open(id)
}

@Composable
fun BeaconApp(push: AndroidPush, onNotifications: () -> Unit) {
    App(push.inbox, onNotifications)
}
