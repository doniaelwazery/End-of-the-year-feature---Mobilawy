import SwiftUI
import UIKit

/// 11 · Suspense: a breathing colour orb and "you ranked…" with blinking dots.
struct SuspenseStory: View {
    let ctx: StoryContext

    var body: some View {
        StoryCanvas {
            WColor.night
        } content: {
            Circle()
                .fill(AngularGradient(colors: [WColor.electric, WColor.red, WColor.yellow, WColor.green, WColor.electric],
                                      center: .center, angle: .degrees(-90)))
                .frame(width: 520, height: 520)
                .blur(radius: 60)
                .opacity(0.55)
                .posed { time in
                    guard let phase = time.phase(0, 3.2) else { return Pose() }
                    let v = keyframes(phase, Ease.inOut, [(0, 0), (0.5, 1), (1, 0)])
                    return Pose(scale: 0.7 + 0.3 * v, rotation: 180 * v)
                }
                .at(-72.5, 146)
                .accessibilityHidden(true)

            VStack(spacing: 22) {
                Text(L10n.string("suspense.title"))
                    .wFont(30, tracking: -0.6, lineHeight: 36)
                    .multilineTextAlignment(.center)
                    .rise()
                HStack(spacing: 10) {
                    ForEach(0..<3, id: \.self) { index in
                        Circle()
                            .fill(Color.white)
                            .frame(width: 12, height: 12)
                            .posed { time in
                                guard let phase = time.phase(0.2 * Double(index), 1) else { return Pose() }
                                let v = keyframes(phase, Ease.inOut, [(0, 0), (0.5, 1), (1, 0)])
                                return Pose(scale: 0.8 + 0.4 * v, opacity: 0.2 + 0.8 * v)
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
    }
}

/// 12 · Rank: spinning rays, a star burst slams in with "TOP 5%", the screen
/// shakes, confetti flies and the phone gives a success haptic.
struct RankStory: View {
    let ctx: StoryContext

    var body: some View {
        let percent = ctx.data.rank?.topPercent ?? 0

        StoryCanvas {
            WColor.yellow
        } content: {
            ZStack(alignment: .topLeading) {
                Color.clear.frame(width: 375, height: 812)

                Circle()
                    .fill(AngularGradient(stops: Self.rayStops, center: .center, angle: .degrees(-90)))
                    .frame(width: 1100, height: 1100)
                    .posed { Pose(rotation: 360 * ($0.phase(0, 22) ?? 0)) }
                    .opacity(0.9)
                    .at(-362.5, -170)
                    .accessibilityHidden(true)

                Eyebrow(text: L10n.string("rank.eyebrow"), color: WColor.navy)
                    .frame(width: 375)
                    .rise()
                    .at(0, 112)

                burst(percent)
                    .posed { time in
                        let p = time.progress(0.15, 0.9)
                        let ease = CubicBezier(0.2, 0.9, 0.3, 1.2)
                        return Pose(
                            scale: keyframes(p, ease, [(0, 2.6), (0.55, 0.92), (0.75, 1.05), (1, 1)]),
                            rotation: keyframes(p, ease, [(0, -20), (0.55, 4), (0.75, -2), (1, 0)]),
                            opacity: keyframes(p, ease, [(0, 0), (0.55, 1), (1, 1)])
                        )
                    }
                    .at(22.5, 215)

                VStack(spacing: 8) {
                    Text(L10n.format("rank.caption", ctx.year))
                        .wFont(26, tracking: -0.52, lineHeight: 30)
                        .rise(1)
                    Text(L10n.string("rank.basis"))
                        .wFont(13, lineHeight: 18)
                        .rise(1.2)
                }
                .foregroundColor(WColor.navy)
                .multilineTextAlignment(.center)
                .frame(width: 327)
                .fixedSize(horizontal: false, vertical: true)
                .at(24, 590)
            }
            .posed { time in
                let p = time.progress(0.6, 0.35)
                return Pose(
                    x: keyframes(p, Ease.linear, [(0, 0), (0.2, -5), (0.4, 5), (0.6, -3), (0.8, 2), (1, 0)]),
                    y: keyframes(p, Ease.linear, [(0, 0), (0.2, 3), (0.4, -3), (0.6, 2), (0.8, -1), (1, 0)])
                )
            }

            ConfettiView().frame(width: 375, height: 812)
        }
        .task {
            // Lands with the star burst.
            try? await Task.sleep(nanoseconds: 450_000_000)
            guard !Task.isCancelled else { return }
            UINotificationFeedbackGenerator().notificationOccurred(.success)
        }
    }

    private func burst(_ percent: Int) -> some View {
        ZStack {
            Sticker(kind: .star, color: WColor.red)
            VStack(spacing: 8) {
                Text(L10n.string("rank.top")).wFont(16, tracking: 1.92)
                MegaText(text: L10n.format("rank.value", ctx.format.number(percent)), size: 104, tracking: -5.2, fill: .white, maxWidth: 230)
            }
            .foregroundColor(.white)
        }
        .frame(width: 330, height: 330)
        .accessibilityElement()
        .accessibilityLabel(L10n.format("rank.a11y", ctx.format.number(percent)))
    }

    /// repeating-conic-gradient(orange 0 10deg, yellow 10deg 20deg)
    private static let rayStops: [Gradient.Stop] = (0..<18).flatMap { index -> [Gradient.Stop] in
        let a = Double(index) / 18
        let b = (Double(index) + 0.5) / 18
        let c = Double(index + 1) / 18
        return [
            .init(color: WColor.orange, location: a), .init(color: WColor.orange, location: b),
            .init(color: WColor.yellow, location: b), .init(color: WColor.yellow, location: c)
        ]
    }
}
