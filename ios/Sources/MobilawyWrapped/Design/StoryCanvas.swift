import SwiftUI

/// The design is drawn on a 375 × 812 canvas (iPhone 13 mini / X logical size).
/// Every story lays its content out in those points, and the canvas is scaled
/// to fit the real screen. The background always fills the whole screen.
enum DesignSize {
    static let width: CGFloat = 375
    static let height: CGFloat = 812
}

/// Scales a 375 × 812 design to fit the available space, centred.
struct DesignCanvas<Content: View>: View {
    private let content: Content

    init(@ViewBuilder content: () -> Content) {
        self.content = content()
    }

    var body: some View {
        GeometryReader { geo in
            let scale = min(geo.size.width / DesignSize.width, geo.size.height / DesignSize.height)
            content
                .frame(width: DesignSize.width, height: DesignSize.height, alignment: .topLeading)
                .scaleEffect(scale, anchor: .center)
                .frame(width: geo.size.width, height: geo.size.height)
        }
    }
}

/// One full-screen story: a full-bleed background plus absolutely placed content.
struct StoryCanvas<Background: View, Content: View>: View {
    private let background: Background
    private let content: Content

    init(@ViewBuilder background: () -> Background, @ViewBuilder content: () -> Content) {
        self.background = background()
        self.content = content()
    }

    var body: some View {
        ZStack {
            background
            DesignCanvas {
                ZStack(alignment: .topLeading) {
                    Color.clear
                    content
                }
            }
        }
        .ignoresSafeArea()
        .clipped()
    }
}
