import SwiftUI

/// Progress bars, logo, "Wrapped 2026" tag and close button on top of every story.
struct StoryChrome: View {
    @ObservedObject var player: StoryPlayer
    let year: String
    let onClose: () -> Void

    var body: some View {
        let ink = player.current.usesDarkInk ? WColor.navy : WColor.white
        VStack(spacing: 0) {
            TimelineView(.animation(paused: player.isPaused)) { timeline in
                HStack(spacing: 4) {
                    ForEach(player.kinds.indices, id: \.self) { index in
                        ProgressSegment(fraction: fraction(for: index, at: timeline.date), ink: ink)
                    }
                }
            }
            .padding(.horizontal, 12)
            .padding(.top, 6)
            .accessibilityElement()
            .accessibilityLabel(L10n.format("a11y.progress", player.index + 1, player.kinds.count))

            HStack(spacing: 8) {
                WrappedLogo(style: player.current.usesDarkInk ? .blue : .white, height: 24)
                Text(L10n.format("wrapped.tag", year))
                    .wFont(10, lineHeight: 14)
                    .padding(.horizontal, 8)
                    .padding(.vertical, 2)
                    .overlay(Capsule().stroke(ink, lineWidth: 1))
                Spacer(minLength: 0)
                Button(action: onClose) {
                    Image(systemName: "xmark")
                        .font(.system(size: 15, weight: .semibold))
                        .frame(width: 44, height: 44)
                        .contentShape(Rectangle())
                }
                .accessibilityLabel(L10n.string("a11y.close"))
            }
            .padding(.leading, 20)
            .padding(.trailing, 8)
            .padding(.top, 2)
        }
        .foregroundColor(ink)
        .animation(.easeInOut(duration: 0.3), value: player.current.usesDarkInk)
    }

    private func fraction(for index: Int, at date: Date) -> Double {
        if index < player.index { return 1 }
        if index > player.index { return 0 }
        return player.progress(at: date)
    }
}

private struct ProgressSegment: View {
    let fraction: Double
    let ink: Color

    var body: some View {
        GeometryReader { geo in
            ZStack(alignment: .leading) {
                Capsule().fill(ink.opacity(0.3))
                Capsule().fill(ink).frame(width: geo.size.width * fraction)
            }
        }
        .frame(height: 3)
    }
}

/// "Share this story" pill at the bottom of the middle stories.
struct SharePill: View {
    let darkInk: Bool
    let action: () -> Void

    var body: some View {
        Button(action: action) {
            HStack(spacing: 8) {
                Image(systemName: "square.and.arrow.up")
                    .font(.system(size: 13, weight: .semibold))
                Text(L10n.string("share.pill")).wFont(13)
            }
            .foregroundColor(.white)
            .padding(.horizontal, 16)
            .frame(height: 36)
            .background(Capsule().fill(darkInk ? WColor.navy.opacity(0.85) : Color.black.opacity(0.28)))
        }
        .buttonStyle(PressableButtonStyle())
    }
}

/// Slight shrink on press, used by all custom buttons.
struct PressableButtonStyle: ButtonStyle {
    func makeBody(configuration: Configuration) -> some View {
        configuration.label
            .scaleEffect(configuration.isPressed ? 0.97 : 1)
            .animation(.easeOut(duration: 0.15), value: configuration.isPressed)
    }
}
