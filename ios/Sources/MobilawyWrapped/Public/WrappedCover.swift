import SwiftUI

public extension View {
    /// Opens the Wrap-up the way the prototype does: the blue gradient grows out of
    /// `WrappedBanner` until it fills the screen, then the stories start.
    ///
    /// Put it on the root view of the window (outside any tab or navigation bar),
    /// so it can cover the whole screen.
    ///
    /// ```swift
    /// RootTabView()
    ///     .wrappedCover(isPresented: $showWrapUp, data: wrapUp)
    /// ```
    func wrappedCover(isPresented: Binding<Bool>, data: WrappedData?, configuration: WrappedConfiguration = WrappedConfiguration()) -> some View {
        modifier(WrappedCoverModifier(isPresented: isPresented, data: data, configuration: configuration))
    }
}

private struct WrappedCoverModifier: ViewModifier {
    @Binding var isPresented: Bool
    let data: WrappedData?
    let configuration: WrappedConfiguration

    @State private var progress: CGFloat = 0
    @State private var showsStories = false
    @Environment(\.accessibilityReduceMotion) private var reduceMotion

    func body(content: Content) -> some View {
        content.overlay {
            if isPresented, let data {
                cover(data)
            }
        }
    }

    private func cover(_ data: WrappedData) -> some View {
        ZStack {
            cssLinear(160, [WColor.electric, WColor.blue, WColor.violet])
                .clipShape(GrowShape(start: WrappedBannerFrame.last, progress: progress))
                .ignoresSafeArea()
            if showsStories {
                WrappedView(data: data, configuration: configuration) { isPresented = false }
            }
        }
        .task {
            if !reduceMotion {
                withAnimation(.timingCurve(0.22, 1, 0.36, 1, duration: 0.55)) { progress = 1 }
                try? await Task.sleep(nanoseconds: 560_000_000)
            }
            showsStories = true
        }
        .onDisappear {
            progress = 0
            showsStories = false
        }
    }
}

/// A rounded rectangle that grows from the banner to the full screen.
private struct GrowShape: Shape {
    let start: CGRect?
    var progress: CGFloat

    var animatableData: CGFloat {
        get { progress }
        set { progress = newValue }
    }

    func path(in rect: CGRect) -> Path {
        let from = start ?? CGRect(x: rect.midX - 168, y: rect.midY - 49, width: 336, height: 98)
        func mix(_ a: CGFloat, _ b: CGFloat) -> CGFloat { a + (b - a) * progress }
        let frame = CGRect(x: mix(from.minX, rect.minX), y: mix(from.minY, rect.minY),
                           width: mix(from.width, rect.width), height: mix(from.height, rect.height))
        return Path(roundedRect: frame, cornerRadius: max(0, mix(12, 0)))
    }
}
