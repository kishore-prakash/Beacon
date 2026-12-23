package kishore.beacon.shared

import androidx.compose.ui.window.ComposeUIViewController
import kishore.beacon.data.AlertStore
import platform.Foundation.NSUserDefaults
import platform.UIKit.UIViewController

private class DefaultsStore : AlertStore {
    private val defaults = NSUserDefaults.standardUserDefaults

    override var messages: String
        get() = defaults.stringForKey("messages") ?: "[]"
        set(value) {
            defaults.setObject(value, forKey = "messages")
        }

    override fun contains(id: String) = defaults.boolForKey("ack.$id")

    override fun save(id: String, acknowledged: Boolean) {
        defaults.setBool(acknowledged, forKey = "ack.$id")
    }
}

class AlertDetail(
    val id: String,
    val title: String,
    val area: String,
    val latitude: Double,
    val longitude: Double,
    val severity: String,
    val issued: String,
    val summary: String,
    val update: String,
    val acknowledged: Boolean,
    private val onToggle: () -> Unit,
) {
    fun toggle() = onToggle()
}

object ApplePush {
    internal val inbox = PushInbox(DefaultsStore())

    fun receive(payload: String): Boolean = inbox.repository.receive(payload) != null

    fun open(payload: String) {
        val id = inbox.repository.alertId(payload) ?: return
        receive(payload)
        inbox.open(id)
    }
}

fun mainViewController(onNotifications: () -> Unit, present: (AlertDetail) -> Unit): UIViewController =
    ComposeUIViewController {
        App(ApplePush.inbox, onNotifications) { alert, toggle ->
            with(alert) {
                present(AlertDetail(id, title, area, latitude, longitude, severity.name, issued, summary, update, acknowledged, toggle))
            }
        }
    }
