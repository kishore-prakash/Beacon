import MapKit
import Shared
import SwiftUI

struct AlertDetailView: View {
    @Environment(\.dismiss) private var dismiss
    let alert: AlertDetail

    private var location: CLLocationCoordinate2D {
        CLLocationCoordinate2D(latitude: alert.latitude, longitude: alert.longitude)
    }

    private var accent: Color {
        switch alert.severity {
        case "Warning": .red
        case "Watch": .orange
        default: .blue
        }
    }

    var body: some View {
        NavigationStack {
            ScrollView {
                VStack(alignment: .leading, spacing: 16) {
                    HStack {
                        Label(alert.severity, systemImage: "exclamationmark.triangle.fill")
                            .foregroundStyle(accent)
                        Spacer()
                        Text(alert.issued).foregroundStyle(.secondary)
                    }
                    .font(.subheadline.weight(.semibold))

                    Text(alert.title).font(.largeTitle.bold())
                    Text(alert.summary).font(.headline)
                    Map(initialPosition: .region(MKCoordinateRegion(
                        center: location,
                        latitudinalMeters: 1800,
                        longitudinalMeters: 1800
                    ))) {
                        Marker(alert.area, coordinate: location).tint(accent)
                    }
                    .frame(height: 220)
                    .clipShape(RoundedRectangle(cornerRadius: 18))
                    Label(alert.area, systemImage: "mappin.and.ellipse")
                        .foregroundStyle(.secondary)
                    Text(alert.update)
                }
                .padding(20)
            }
            .navigationTitle("Demo alert")
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .cancellationAction) {
                    Button("Close") { dismiss() }
                }
            }
            .safeAreaInset(edge: .bottom) {
                Button {
                    alert.toggle()
                    dismiss()
                } label: {
                    Text(alert.acknowledged ? "Undo acknowledgement" : "Acknowledge")
                        .frame(maxWidth: .infinity)
                }
                .buttonStyle(.borderedProminent)
                .controlSize(.large)
                .tint(Color(red: 0, green: 0.41, blue: 0.37))
                .padding()
            }
        }
    }
}
