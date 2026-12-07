import SwiftUI
import UIKit

/// 9 · Suspense: a breathing colour orb and "you ranked…" with blinking dots.
struct SuspenseStory: View {
    let ctx: StoryContext
    @State private var start = Date()

    var body: some View {
        StoryCanvas {
            WColor.night
        } content: {
            TimelineView(.animation) { timeline in
                let t = timeline.date.timeIntervalSince(start)
                let phase = (t.truncatingRemainder(dividingBy: 3.2)) / 3.2
                Circle()
                    .fill(AngularGradient(colors: [WColor.electric, WColor.red, WColor.yellow, WColor.green, WColor.electric], center: .center))
                    .frame(width: 520, height: 520)
                    .blur(radius: 60)
                    .opacity(0.55)
                    .scaleEffect(0.85 - 0.15 * cos(phase * 2 * .pi))
                    .rotationEffect(.degrees(phase * 360))
            }
            .frame(width: 520, height: 520)
            .at(-72.5, 146)
            .accessibilityHidden(true)

            VStack(spacing: 22) {
                Text(L10n.string("suspense.title"))
                    .wFont(30, tracking: -0.6, lineHeight: 36)
                    .multilineTextAlignment(.center)
                    .rise()
                TimelineView(.animation) { timeline in
                    let t = timeline.date.timeIntervalSince(start)
                    HStack(spacing: 10) {
                        ForEach(0..<3, id: \.self) { index in
                            let wave = 0.5 - 0.5 * cos((t - Double(index) * 0.2) * 2 * .pi)
                            Circle()
                                .fill(Color.white)
                                .frame(width: 12, height: 12)
                                .opacity(0.2 + 0.8 * wave)
                                .scaleEffect(0.8 + 0.4 * wave)
                        }
                    }
                }
                .accessibilityHidden(true)
            }
            .foregroundColor(.white)
            .frame(width: 327)
            .fixedSize(horizontal: false, vertical: true)
            .at(24, 320)
        }
        .onAppear { start = Date() }
    }
}

/// 10 · Rank: spinning rays, a star burst slams in with "TOP 5%", the screen
/// shakes, confetti flies and the phone gives a success haptic.
struct RankStory: View {
    let ctx: StoryContext
    @State private var start = Date()

    var body: some View {
        let percent = ctx.data.rank?.topPercent ?? 0

        StoryCanvas {
            WColor.yellow
        } content: {
            Appear(delay: 0.6, animation: .linear(duration: 0.35)) { shaken in
                ZStack(alignment: .topLeading) {
                    Color.clear.frame(width: 375, height: 812)

                    TimelineView(.animation) { timeline in
                        Circle()
                            .fill(AngularGradient(stops: Self.rayStops, center: .center))
                            .frame(width: 1100, height: 1100)
                            .rotationEffect(.degrees(timeline.date.timeIntervalSince(start) / 22 * 360))
                    }
                    .frame(width: 1100, height: 1100)
                    .opacity(0.9)
                    .at(-362.5, -170)
                    .accessibilityHidden(true)

                    Text(L10n.string("rank.eyebrow").uppercased())
                        .wFont(12, tracking: 1.92)
                        .foregroundColor(WColor.navy)
                        .frame(width: 375)
                        .rise()
                        .at(0, 112)

                    Appear(delay: 0.15, animation: .spring(response: 0.55, dampingFraction: 0.5)) { on in
                        ZStack {
                            Sticker(kind: .star, color: WColor.red)
                            VStack(spacing: 6) {
                                Text(L10n.string("rank.top"))
                                    .wFont(16, tracking: 1.92)
                                MegaText(text: L10n.format("rank.value", ctx.format.number(percent)), size: 104, tracking: -5.2, fill: .white, maxWidth: 230)
                            }
                            .foregroundColor(.white)
                        }
                        .frame(width: 330, height: 330)
                        .scaleEffect(on ? 1 : 2.6)
                        .rotationEffect(.degrees(on ? 0 : -20))
                        .opacity(on ? 1 : 0)
                    }
                    .accessibilityElement()
                    .accessibilityLabel(L10n.format("rank.a11y", ctx.format.number(percent)))
                    .at(22.5, 215)

                    VStack(spacing: 8) {
                        Text(L10n.format("rank.caption", ctx.year))
                            .wFont(26, tracking: -0.52, lineHeight: 30)
                            .rise(1)
                        Text(L10n.string("rank.basis"))
                            .wFont(13, lineHeight: 18)
                            .opacity(0.8)
                            .rise(1.2)
                    }
                    .foregroundColor(WColor.navy)
                    .multilineTextAlignment(.center)
                    .frame(width: 327)
                    .fixedSize(horizontal: false, vertical: true)
                    .at(24, 590)
                }
                .modifier(ShakeEffect(amount: 5, shakes: 2, animatableData: shaken ? 1 : 0))
            }

            ConfettiView(delay: 0.7)
                .frame(width: 375, height: 812)
        }
        .onAppear {
            start = Date()
            DispatchQueue.main.asyncAfter(deadline: .now() + 0.45) {
                UINotificationFeedbackGenerator().notificationOccurred(.success)
            }
        }
    }

    /// repeating-conic-gradient(orange 0 10deg, yellow 10deg 20deg)
    private static let rayStops: [Gradient.Stop] = (0..<36).flatMap { index -> [Gradient.Stop] in
        let a = Double(index) / 36
        let b = (Double(index) + 0.5) / 36
        let c = Double(index + 1) / 36
        return [
            .init(color: WColor.orange, location: a), .init(color: WColor.orange, location: b),
            .init(color: WColor.yellow, location: b), .init(color: WColor.yellow, location: c)
        ]
    }
}
