package kishore.beacon

import android.Manifest
import android.app.AlertDialog
import android.app.NotificationManager
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import com.google.firebase.FirebaseApp
import com.google.firebase.messaging.FirebaseMessaging
import kishore.beacon.shared.BeaconApp

class MainActivity : ComponentActivity() {
    private val beacon get() = application as BeaconApplication
    private val permission = registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) {
            register()
        } else if (Build.VERSION.SDK_INT >= 33 && !shouldShowRequestPermissionRationale(Manifest.permission.POST_NOTIFICATIONS)) {
            AlertDialog.Builder(this)
                .setMessage("Notifications are off. Open Settings to enable alerts?")
                .setPositiveButton("Settings") { _, _ -> openSettings() }
                .setNegativeButton("Cancel", null)
                .show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (savedInstanceState == null) openAlert(intent)
        setContent { BeaconApp(beacon.push, ::enableNotifications) }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        openAlert(intent)
    }

    private fun openAlert(intent: Intent) {
        val uri = intent.data ?: return
        if (uri.scheme == "beacon" && uri.host == "alert") uri.lastPathSegment?.let(beacon.push::open)
    }

    private fun enableNotifications() {
        val manager = getSystemService(NotificationManager::class.java)
        val channel = manager.getNotificationChannel(BeaconApplication.CHANNEL)
        when {
            Build.VERSION.SDK_INT >= 33 && !manager.areNotificationsEnabled() ->
                permission.launch(Manifest.permission.POST_NOTIFICATIONS)
            !manager.areNotificationsEnabled() || channel.importance == NotificationManager.IMPORTANCE_NONE -> openSettings()
            else -> register()
        }
    }

    private fun openSettings() {
        startActivity(Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, packageName))
    }

    private fun register() {
        if (FirebaseApp.getApps(this).isEmpty()) {
            showStatus("FCM is not configured. Showing a test notification.")
            beacon.receive(assets.open("demo.json").bufferedReader().use { it.readText() }
                .replace("demo-feed", "demo-${System.currentTimeMillis()}"))
            return
        }
        val messaging = FirebaseMessaging.getInstance()
        messaging.isAutoInitEnabled = true
        messaging.register().addOnSuccessListener(this) {
            showStatus("Notifications enabled")
        }.addOnFailureListener(this) {
            showStatus("Could not register for notifications. Try again later.")
        }
    }

    private fun showStatus(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }
}
