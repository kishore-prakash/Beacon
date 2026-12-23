import Shared
import SwiftUI

@main
struct BeaconApp: App {
    @State private var selection: Selection?

    var body: some Scene {
        WindowGroup {
            Inbox { selection = Selection(alert: $0) }
                .ignoresSafeArea()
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
    let present: (AlertDetail) -> Void

    func makeUIViewController(context: Context) -> UIViewController {
        MainViewControllerKt.mainViewController(present: present)
    }

    func updateUIViewController(_ controller: UIViewController, context: Context) {}
}
