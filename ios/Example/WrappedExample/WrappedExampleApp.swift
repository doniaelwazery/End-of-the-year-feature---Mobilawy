import SwiftUI
import MobilawyWrapped

/// Demo host app. Shows how the real Mobilawy app should wire the feature:
/// a banner on Home that opens `WrappedView` full screen with the user's data.
@main
struct WrappedExampleApp: App {
    var body: some Scene {
        WindowGroup {
            HomeView()
        }
    }
}

struct HomeView: View {
    @State private var sampleFile = "wrapped_full"
    @State private var presented: PresentedWrapped?
    @State private var errorMessage: String?
    @Namespace private var zoom

    var body: some View {
        NavigationStack {
            ScrollView {
                VStack(alignment: .leading, spacing: 20) {
                    Picker("Sample user", selection: $sampleFile) {
                        Text("Heavy user").tag("wrapped_full")
                        Text("Light user").tag("wrapped_minimal")
                    }
                    .pickerStyle(.segmented)

                    WrappedBanner(year: 2026) { open() }
                        .zoomSource(zoom)

                    if let errorMessage {
                        Text(errorMessage).foregroundColor(.red).font(.footnote)
                    }

                    Text("This screen stands in for Mobilawy Home. In the real app, fetch the user's Wrapped from the API, decode it with `WrappedData.decode(from:)` and pass it to `WrappedView`.")
                        .font(.footnote)
                        .foregroundColor(.secondary)
                }
                .padding(20)
            }
            .background(Color(white: 0.945))
            .navigationTitle("Home")
        }
        .fullScreenCover(item: $presented) { item in
            WrappedView(data: item.data, configuration: configuration) {
                presented = nil
            }
            .zoomDestination(zoom)
        }
    }

    private var configuration: WrappedConfiguration {
        WrappedConfiguration(onEvent: { event in
            // Forward to your analytics SDK here.
            print("[Wrapped]", event)
        })
    }

    private func open() {
        do {
            guard let url = Bundle.main.url(forResource: sampleFile, withExtension: "json") else {
                errorMessage = "Missing \(sampleFile).json in the app bundle"
                return
            }
            presented = PresentedWrapped(data: try WrappedData.decode(from: Data(contentsOf: url)))
            errorMessage = nil
        } catch {
            errorMessage = "Could not decode \(sampleFile).json: \(error)"
        }
    }
}

private struct PresentedWrapped: Identifiable {
    let id = UUID()
    let data: WrappedData
}

private extension View {
    /// iOS 18+: the story grows out of the banner, like the prototype.
    @ViewBuilder
    func zoomSource(_ namespace: Namespace.ID) -> some View {
        if #available(iOS 18.0, *) {
            matchedTransitionSource(id: "wrapped", in: namespace)
        } else {
            self
        }
    }

    @ViewBuilder
    func zoomDestination(_ namespace: Namespace.ID) -> some View {
        if #available(iOS 18.0, *) {
            navigationTransition(.zoom(sourceID: "wrapped", in: namespace))
        } else {
            self
        }
    }
}
