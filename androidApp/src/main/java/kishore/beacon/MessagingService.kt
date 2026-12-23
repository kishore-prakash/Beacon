package kishore.beacon

import android.app.Application
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Intent
import android.net.Uri
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import kishore.beacon.shared.AndroidPush
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking

class BeaconApplication : Application() {
    val push by lazy { AndroidPush(this) }
    private val manager by lazy { getSystemService(NotificationManager::class.java) }

    override fun onCreate() {
        super.onCreate()
        manager.createNotificationChannel(NotificationChannel(CHANNEL, "Local alerts", NotificationManager.IMPORTANCE_HIGH))
    }

    fun saveRegistration(installationId: String?) {
        getSharedPreferences("push", MODE_PRIVATE).edit().putString("installationId", installationId).apply()
    }

    fun receive(payload: String) {
        push.receive(payload, ::display)
    }

    fun display(id: String, title: String, summary: String) {
        if (!manager.areNotificationsEnabled()) return
        val intent = Intent(this, MainActivity::class.java).apply {
            data = Uri.Builder().scheme("beacon").authority("alert").appendPath(id).build()
            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val tap = PendingIntent.getActivity(this, 0, intent, PendingIntent.FLAG_IMMUTABLE)
        val notification = Notification.Builder(this, CHANNEL)
            .setSmallIcon(R.drawable.ic_alert)
            .setContentTitle(title)
            .setContentText(summary)
            .setStyle(Notification.BigTextStyle().bigText(summary))
            .setContentIntent(tap)
            .setAutoCancel(true)
            .build()
        manager.notify(id, 1, notification)
    }

    companion object {
        const val CHANNEL = "local_alerts"
    }
}

class MessagingService : FirebaseMessagingService() {
    override fun onRegistered(installationId: String) {
        (application as BeaconApplication).saveRegistration(installationId)
    }

    override fun onUnregistered(installationId: String) {
        (application as BeaconApplication).saveRegistration(null)
    }

    override fun onMessageReceived(message: RemoteMessage) {
        val beacon = application as BeaconApplication
        val payload = message.data["beacon"]
        if (payload != null) {
            runBlocking(Dispatchers.Main.immediate) { beacon.receive(payload) }
        } else {
            val notification = message.notification ?: return
            beacon.display("notice-${message.messageId}", notification.title ?: "Beacon", notification.body.orEmpty())
        }
    }
}
