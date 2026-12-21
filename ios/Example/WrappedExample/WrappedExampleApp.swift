import SwiftUI
import MobilawyWrapped

/// Demo host app. Shows how the real Mobilawy app should wire the feature:
/// the same banner on Home and on More, opening the Wrap-up with the user's data.
@main
struct WrappedExampleApp: App {
    var body: some Scene {
        WindowGroup {
            RootView()
        }
    }
}

struct RootView: View {
    @State private var sampleFile = "wrapped_full"
    @State private var isPresented = false
    /// The real app should store this per user (e.g. UserDefaults), so the banner stays small.
    @State private var isAnswered = false

    var body: some View {
        TabView {
            home.tabItem { Label("Home", systemImage: "house.fill") }
            MoreView { banner }.tabItem { Label("More", systemImage: "line.3.horizontal") }
        }
        // On the root view, so it can cover the tab bar.
        .wrappedCover(isPresented: $isPresented, data: data, configuration: configuration)
    }

    /// Both tabs share the data and the answered state, so the banner shrinks in both.
    @ViewBuilder
    private var banner: some View {
        if let data {
            WrappedBanner(data: data, isAnswered: isAnswered, configuration: configuration) { isPresented = true }
        } else {
            Text("Could not read \(sampleFile).json").foregroundColor(.red).font(.footnote)
        }
    }

    private var home: some View {
        NavigationStack {
            ScrollView {
                VStack(alignment: .leading, spacing: 20) {
                    Picker("Sample user", selection: $sampleFile) {
                        Text("Heavy user").tag("wrapped_full")
                        Text("Light user").tag("wrapped_minimal")
                    }
                    .pickerStyle(.segmented)

                    banner

                    if isAnswered {
                        Button("Reset the quiz state") { isAnswered = false }.font(.footnote)
                    }

                    Text("This screen stands in for Mobilawy Home. In the real app, fetch the user's Wrap-up from the API, decode it with `WrappedData.decode(from:)` and pass it to `WrappedBanner` and `.wrappedCover`.")
                        .font(.footnote)
                        .foregroundColor(.secondary)
                }
                .padding(20)
            }
            .background(Color(white: 0.945))
            .navigationTitle("Home")
        }
    }

    private var data: WrappedData? {
        guard let url = Bundle.main.url(forResource: sampleFile, withExtension: "json"),
              let json = try? Data(contentsOf: url) else { return nil }
        return try? WrappedData.decode(from: json)
    }

    private var configuration: WrappedConfiguration {
        WrappedConfiguration(onEvent: { event in
            // Forward to your analytics SDK here.
            print("[Wrap-up]", event)
            if case .quizAnswered = event { isAnswered = true }
        })
    }
}
