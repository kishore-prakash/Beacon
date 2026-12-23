package kishore.beacon.shared

import androidx.compose.ui.window.ComposeUIViewController
import kishore.beacon.data.Acknowledgements
import platform.Foundation.NSUserDefaults
import platform.UIKit.UIViewController

private class DefaultsStore : Acknowledgements {
    private val defaults = NSUserDefaults.standardUserDefaults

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

fun mainViewController(present: (AlertDetail) -> Unit): UIViewController {
    val store = DefaultsStore()
    return ComposeUIViewController {
        App(store) { alert, toggle ->
            with(alert) {
                present(AlertDetail(id, title, area, latitude, longitude, severity.name, issued, summary, update, acknowledged, toggle))
            }
        }
    }
}
