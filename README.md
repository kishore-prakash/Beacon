# Beacon

Beacon is a Kotlin Multiplatform demo for reviewing local alerts in Bengaluru. The four incidents and all timestamps are fictional. Firebase Cloud Messaging delivers new alerts. The app does not track location. MapKit loads map tiles on iOS without requesting the user's location.

## Run

Use JDK 21, Android SDK 37 and an Apple silicon Mac with Xcode and XcodeGen for iOS. Set ANDROID_HOME or add sdk.dir to local.properties.

### Android

Run `./gradlew :androidApp:installDebug` with an Android 8.0 or newer emulator or device connected. Open Beacon from the launcher.

### iOS

Run `cd iosApp && xcodegen generate && open Beacon.xcodeproj`. Select the Beacon scheme and an iOS 18.5 or newer simulator. The Xcode build phase builds the Shared framework. Select a signing team for a physical device.

## Push notifications

Use a Firebase project with Android and iOS apps registered as `kishore.beacon`. Put `google-services.json` in `androidApp/` and `GoogleService-Info.plist` in `iosApp/Beacon/` before generating the Xcode project. Both files are ignored by Git. For a signed iPhone build, enable Push Notifications for the app ID and configure the APNs authentication key in Firebase Cloud Messaging.

Tap the bell to enable notifications. Android 13 and newer and iOS ask for permission on first use. Android 8–12 use the system notification settings. On iOS, the app passes its APNs token to Firebase. Both platforms use Firebase Installation ID registration and save the registration ID locally. This sample has no server that collects IDs or sends alerts.

For an inbox alert, send the JSON in `androidApp/src/main/assets/demo.json` as a string in FCM `data.beacon`. Use a unique ID per incident. On Android send a data-only message so the service handles it in the background. For iOS include an APNs alert and `content-available` as shown in `Beacon.apns`. Standard notification-only messages display without creating map entries.

After allowing notifications on an iOS simulator, run `xcrun simctl push booted kishore.beacon Beacon.apns` from the repository root. With no Firebase configuration, the Android bell generates a local demo alert. Neither simulation verifies remote delivery.

## Review the flow

Open an alert and tap Acknowledge. Choose Acknowledged, reopen the alert and tap Undo acknowledgement. Closing the detail without choosing an action leaves the alert unchanged.

- `feature/alerts/domain` defines the alert and repository contract.
- `feature/alerts/data` combines the sample feed with saved acknowledgements.
- `feature/alerts/presentation` owns the ViewModel, filter state, Compose inbox and Android detail screen.
- `shared` wires Koin, navigation and platform storage. Android uses SharedPreferences and iOS uses UserDefaults.
- `iosApp` hosts Compose and presents one SwiftUI sheet. The sheet receives an immutable snapshot from Kotlin and sends the action back to the same ViewModel. The inbox observes changes through StateFlow.

## Tests

Run `./gradlew :shared:testAndroidHostTest :shared:iosSimulatorArm64Test` for filter and persistence tests. Use Product → Test in Xcode to exercise the SwiftUI sheet from Compose, relaunch the app and restore the original acknowledgement state.
