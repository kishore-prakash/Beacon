# Beacon

Beacon is a Kotlin Multiplatform demo for reviewing local alerts in Bengaluru. The four incidents and all timestamps are fictional. The app has no live feed, push registration or background tracking. MapKit loads map tiles on iOS without requesting the user's location.

## Run

Use JDK 21, Android SDK 37 and an Apple silicon Mac with Xcode and XcodeGen for iOS. Set ANDROID_HOME or add sdk.dir to local.properties.

### Android

Run `./gradlew :androidApp:installDebug` with an Android 8.0 or newer emulator or device connected. Open Beacon from the launcher.

### iOS

Run `cd iosApp && xcodegen generate && open Beacon.xcodeproj`. Select the Beacon scheme and an iOS 18.5 or newer simulator. The Xcode build phase builds the Shared framework. Select a signing team for a physical device.

## Review the flow

Open an alert and tap Acknowledge. Choose Acknowledged, reopen the alert and tap Undo acknowledgement. Closing the detail without choosing an action leaves the alert unchanged.

- `feature/alerts/domain` defines the alert and repository contract.
- `feature/alerts/data` combines the sample feed with saved acknowledgements.
- `feature/alerts/presentation` owns the ViewModel, filter state, Compose inbox and Android detail screen.
- `shared` wires Koin, navigation and platform storage. Android uses SharedPreferences and iOS uses UserDefaults.
- `iosApp` hosts Compose and presents one SwiftUI sheet. The sheet receives an immutable snapshot from Kotlin and sends the action back to the same ViewModel. The inbox observes changes through StateFlow.

## Tests

Run `./gradlew :shared:testAndroidHostTest :shared:iosSimulatorArm64Test` for filter and persistence tests. Use Product → Test in Xcode to exercise the SwiftUI sheet from Compose, relaunch the app and restore the original acknowledgement state.
