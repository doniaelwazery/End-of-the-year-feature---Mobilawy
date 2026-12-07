import SwiftUI

/// Counts from 0 to `value` with an ease-out, then holds.
/// The closure receives the current number so it can be styled any way
/// (plain text, outlined text, inside a sentence…).
struct CountUp<Content: View>: View {
    let value: Int
    var duration: Double = 1.5
    var delay: Double = 0
    @ViewBuilder var content: (Int) -> Content

    @State private var start = Date()
    @Environment(\.accessibilityReduceMotion) private var reduceMotion

    var body: some View {
        TimelineView(.animation(paused: reduceMotion)) { timeline in
            content(current(at: timeline.date))
        }
        .onAppear { start = Date() }
    }

    private func current(at date: Date) -> Int {
        if reduceMotion { return value }
        let elapsed = date.timeIntervalSince(start) - delay
        let progress = min(1, max(0, elapsed / max(duration, 0.01)))
        let eased = 1 - pow(1 - progress, 3)
        return Int((Double(value) * eased).rounded())
    }
}
