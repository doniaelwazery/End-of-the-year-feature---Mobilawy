import SwiftUI

/// An endlessly scrolling row of text, like the big type behind the intro.
/// The text is repeated so the loop is seamless.
struct Marquee<Content: View>: View {
    /// Seconds for one full loop.
    var duration: Double = 14
    var reversed = false
    @ViewBuilder var content: () -> Content

    @State private var unitWidth: CGFloat = 0
    @Environment(\.accessibilityReduceMotion) private var reduceMotion

    var body: some View {
        TimelineView(.animation(paused: reduceMotion || unitWidth == 0)) { timeline in
            let time = timeline.date.timeIntervalSinceReferenceDate
            let progress = CGFloat(time.truncatingRemainder(dividingBy: duration) / duration)
            let x = reduceMotion ? 0 : (reversed ? -unitWidth + progress * unitWidth : -progress * unitWidth)
            HStack(spacing: 0) {
                content()
                    .fixedSize()
                    .background(
                        GeometryReader { geo in
                            Color.clear.preference(key: MarqueeWidthKey.self, value: geo.size.width)
                        }
                    )
                content().fixedSize()
                content().fixedSize()
            }
            .frame(maxWidth: .infinity, alignment: .leading)
            .offset(x: x)
        }
        .onPreferenceChange(MarqueeWidthKey.self) { unitWidth = $0 }
        .accessibilityHidden(true)
    }
}

private struct MarqueeWidthKey: PreferenceKey {
    static var defaultValue: CGFloat = 0
    static func reduce(value: inout CGFloat, nextValue: () -> CGFloat) { value = max(value, nextValue()) }
}

/// "WORD · WORD · " repeated `times` times, the unit used by every marquee row.
func marqueeText(_ word: String, times: Int = 2) -> String {
    String(repeating: "\(word)\u{00A0}·\u{00A0}", count: times)
}
