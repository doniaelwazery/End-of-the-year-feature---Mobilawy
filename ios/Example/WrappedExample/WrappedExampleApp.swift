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
    /// The real app already knows if the KM card should show.
    @State private var showsKM = true

    var body: some View {
        TabView {
            home.tabItem { Label("Home", systemImage: "house.fill") }
            MoreView { banner(height: 98) }.tabItem { Label("More", systemImage: "line.3.horizontal") }
        }
        // On the root view, so it can cover the tab bar.
        .wrappedCover(isPresented: $isPresented, data: data, configuration: configuration)
    }

    @ViewBuilder
    private func banner(height: CGFloat) -> some View {
        if let data {
            WrappedBanner(data: data, height: height, configuration: configuration) { isPresented = true }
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
                    .padding(.horizontal, 20)

                    if showsKM {
                        HomeCarousel { banner(height: HomeCarousel<EmptyView>.cardHeight) } onDismissKM: { showsKM = false }
                    } else {
                        banner(height: 98).padding(.horizontal, 20)
                    }

                    if !showsKM {
                        Button("Show the KM card again") { showsKM = true }.font(.footnote).padding(.horizontal, 20)
                    }

                    Text("This screen stands in for Mobilawy Home. In the real app, fetch the user's Wrap-up from the API, decode it with `WrappedData.decode(from:)` and pass it to `WrappedBanner` and `.wrappedCover`.")
                        .font(.footnote)
                        .foregroundColor(.secondary)
                        .padding(.horizontal, 20)
                }
                .padding(.vertical, 20)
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
        })
    }
}
