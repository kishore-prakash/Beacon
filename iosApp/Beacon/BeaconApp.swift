import Shared
import SwiftUI

@main
struct BeaconApp: App {
    @UIApplicationDelegateAdaptor(PushDelegate.self) private var push
    @Environment(\.scenePhase) private var phase
    @State private var selection: Selection?

    var body: some Scene {
        WindowGroup {
            Inbox(enable: push.enable) { selection = Selection(alert: $0) }
                .ignoresSafeArea()
                .task(id: phase) {
                    if phase == .active { await push.refresh() }
                }
                .sheet(item: $selection) { selection in
                    AlertDetailView(alert: selection.alert)
                }
        }
    }
}

private struct Selection: Identifiable {
    let alert: AlertDetail
    var id: String { alert.id }
}

private struct Inbox: UIViewControllerRepresentable {
    let enable: () -> Void
    let present: (AlertDetail) -> Void

    func makeUIViewController(context: Context) -> UIViewController {
        MainViewControllerKt.mainViewController(onNotifications: enable, present: present)
    }

    func updateUIViewController(_ controller: UIViewController, context: Context) {}
}
