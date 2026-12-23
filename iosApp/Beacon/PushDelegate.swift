import FirebaseCore
import FirebaseMessaging
import Shared
import UIKit
import UserNotifications

final class PushDelegate: NSObject, UIApplicationDelegate, UNUserNotificationCenterDelegate {
    private let center = UNUserNotificationCenter.current()
    private var requestedByUser = false

    func application(
        _ application: UIApplication,
        didFinishLaunchingWithOptions launchOptions: [UIApplication.LaunchOptionsKey: Any]? = nil
    ) -> Bool {
        if Bundle.main.url(forResource: "GoogleService-Info", withExtension: "plist") != nil {
            FirebaseApp.configure()
            Messaging.messaging().delegate = self
        }
        center.delegate = self
        return true
    }

    func refresh() async {
        let settings = await center.notificationSettings()
        guard settings.authorizationStatus == .authorized else { return }
        if !UIApplication.shared.isRegisteredForRemoteNotifications {
            UIApplication.shared.registerForRemoteNotifications()
        }
        let delivered = await center.deliveredNotifications()
        for notification in delivered.sorted(by: { $0.date < $1.date }) {
            let info = notification.request.content.userInfo
            if let payload = Self.encode(info["beacon"]) {
                _ = ApplePush.shared.receive(payload: payload)
            }
        }
    }

    func enable() {
        Task {
            do {
                if try await center.requestAuthorization(options: [.alert, .sound]) {
                    requestedByUser = true
                    UIApplication.shared.registerForRemoteNotifications()
                } else if let url = URL(string: UIApplication.openNotificationSettingsURLString) {
                    await UIApplication.shared.open(url)
                }
            } catch {
                showStatus("Could not request notification permission.")
            }
        }
    }

    func application(_ application: UIApplication, didRegisterForRemoteNotificationsWithDeviceToken token: Data) {
        let showResult = requestedByUser
        requestedByUser = false
        guard FirebaseApp.app() != nil else {
            if showResult { showStatus("APNs enabled. Firebase configuration is missing.") }
            return
        }
        let messaging = Messaging.messaging()
        messaging.apnsToken = token
        messaging.isAutoInitEnabled = true
        Task {
            do {
                try await messaging.register()
                if showResult { showStatus("Notifications enabled.") }
            } catch {
                if showResult { showStatus("Firebase registration failed. Try again later.") }
            }
        }
    }

    func application(_ application: UIApplication, didFailToRegisterForRemoteNotificationsWithError error: Error) {
        defer { requestedByUser = false }
        if requestedByUser { showStatus("Remote registration failed. Check signing and network access.") }
        UserDefaults.standard.removeObject(forKey: "installationId")
    }

    func application(
        _ application: UIApplication,
        didReceiveRemoteNotification userInfo: [AnyHashable: Any],
        fetchCompletionHandler completion: @escaping (UIBackgroundFetchResult) -> Void
    ) {
        guard let payload = Self.encode(userInfo["beacon"]) else {
            completion(.noData)
            return
        }
        completion(ApplePush.shared.receive(payload: payload) ? .newData : .noData)
    }

    nonisolated func userNotificationCenter(
        _ center: UNUserNotificationCenter,
        willPresent notification: UNNotification
    ) async -> UNNotificationPresentationOptions {
        let info = notification.request.content.userInfo
        if let payload = Self.encode(info["beacon"]) {
            await MainActor.run {
                _ = ApplePush.shared.receive(payload: payload)
            }
        }
        return [.banner, .list, .sound]
    }

    nonisolated func userNotificationCenter(
        _ center: UNUserNotificationCenter,
        didReceive response: UNNotificationResponse
    ) async {
        let info = response.notification.request.content.userInfo
        guard response.actionIdentifier == UNNotificationDefaultActionIdentifier,
              let payload = Self.encode(info["beacon"]) else { return }
        await MainActor.run {
            ApplePush.shared.open(payload: payload)
        }
    }

    nonisolated private static func encode(_ value: Any?) -> String? {
        if let json = value as? String { return json }
        guard let object = value as? [String: Any],
              let data = try? JSONSerialization.data(withJSONObject: object) else { return nil }
        return String(data: data, encoding: .utf8)
    }

    private func showStatus(_ message: String) {
        let scene = UIApplication.shared.connectedScenes.compactMap { $0 as? UIWindowScene }.first
        let alert = UIAlertController(title: "Notifications", message: message, preferredStyle: .alert)
        alert.addAction(UIAlertAction(title: "OK", style: .default))
        scene?.keyWindow?.rootViewController?.present(alert, animated: true)
    }
}

extension PushDelegate: MessagingDelegate {
    nonisolated func messaging(_ messaging: Messaging, didReceiveRegistration installationID: String?) {
        UserDefaults.standard.set(installationID, forKey: "installationId")
    }

    nonisolated func messaging(_ messaging: Messaging, didUnregister installationID: String) {
        UserDefaults.standard.removeObject(forKey: "installationId")
    }
}
