package kishore.beacon.shared

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import kishore.beacon.data.Acknowledgements

private class PreferencesStore(context: Context) : Acknowledgements {
    private val preferences = context.getSharedPreferences("acknowledgements", Context.MODE_PRIVATE)

    override fun contains(id: String) = preferences.getBoolean(id, false)

    override fun save(id: String, acknowledged: Boolean) {
        preferences.edit().putBoolean(id, acknowledged).apply()
    }
}

@Composable
fun BeaconApp() {
    val context = LocalContext.current.applicationContext
    App(remember(context) { PreferencesStore(context) })
}
