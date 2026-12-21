import SwiftUI

/// 8 · Kilometres: the latest odometer reading on a speedometer.
struct KilometresStory: View {
    let ctx: StoryContext

    var body: some View {
        let km = ctx.data.odometer?.km ?? 0

        StoryCanvas {
            cssLinear(143, [
                .init(color: Color(hex: 0xF24A3F), location: 0),
                .init(color: Color(hex: 0xD72027), location: 0.55),
                .init(color: Color(hex: 0xB5161C), location: 1)
            ])
        } content: {
            Text(L10n.string("km.eyebrow"))
                .wFont(16)
                .foregroundColor(.white)
                .rise()
                .at(24, 116)

            Clocked { time in
                Canvas { context, _ in Self.drawGauge(in: context, time: time) }
            }
            .frame(width: 320, height: 176)
            .at(27.5, 232)
            .accessibilityHidden(true)

            Path(artData: "M0 1.5 L96 5 L96 7 L0 10.5 Z")
                .fill(Color.white)
                .frame(width: 96, height: 12)
                .posed(anchor: .leading) { time in
                    let p = time.progress(0.4, 2.4)
                    return Pose(rotation: keyframes(p, Ease.out, [(0, -180), (0.7, -44), (0.85, -55), (1, -52)]))
                }
                .at(187.5, 386)
                .accessibilityHidden(true)

            ArtView(ArtData.gaugeHub)
                .frame(width: 66, height: 66)
                .posed { time in
                    Pose(scaleX: cos(Ease.out(time.progress(2, 1.2)) * 2 * .pi))
                }
                .shadow(color: Color(hex: 0x5A0000, opacity: 0.45), radius: 4, y: 6)
                .at(154.5, 359)

            CountUp(value: km, duration: 2) { value in
                MegaText(text: ctx.format.number(value), size: 72, tracking: -2.16, fill: .white, maxWidth: 327)
            }
            .frame(width: 375, height: 84)
            .at(0, 442)
            .accessibilityElement()
            .accessibilityLabel(ctx.format.number(km))

            Text(caption)
                .wFont(18, tracking: -0.36, lineHeight: 24)
                .foregroundColor(.white)
                .multilineTextAlignment(.center)
                .frame(width: 327)
                .fixedSize(horizontal: false, vertical: true)
                .rise(0.8)
                .at(24, 530)
        }
    }

    private var caption: String {
        guard let car = ctx.data.car else { return L10n.string("km.captionNoCar") }
        return L10n.format("km.caption", car.name)
    }

    /// Drawn in a 300 × 166 box with a 10pt margin, centre at (150, 150).
    private static func drawGauge(in base: GraphicsContext, time: StoryTime) {
        var context = base
        context.translateBy(x: 10, y: 10)
        let center = CGPoint(x: 150, y: 150)
        let style = StrokeStyle(lineWidth: 12, lineCap: .round)

        func arc(to fraction: Double) -> Path {
            Path { path in
                path.addArc(center: center, radius: 138, startAngle: .degrees(180), endAngle: .degrees(180 + 180 * fraction), clockwise: false)
            }
        }
        context.stroke(arc(to: 1), with: .color(Color(hex: 0xA3131A)), style: style)
        let fill = 0.733 * Ease.out(time.progress(0.4, 2.2))
        if fill > 0 { context.stroke(arc(to: fill), with: .color(Color(hex: 0xF2B33D)), style: style) }

        for step in 0...30 {
            let isMajor = step.isMultiple(of: 5)
            let angle = Double.pi * (1 + Double(step) / 30)
            let outer: CGFloat = isMajor ? 118 : 114
            let inner: CGFloat = isMajor ? 100 : 108
            var tick = Path()
            tick.move(to: CGPoint(x: center.x + outer * CGFloat(cos(angle)), y: center.y + outer * CGFloat(sin(angle))))
            tick.addLine(to: CGPoint(x: center.x + inner * CGFloat(cos(angle)), y: center.y + inner * CGFloat(sin(angle))))
            context.stroke(tick, with: .color(.white.opacity(isMajor ? 1 : 0.55)), style: StrokeStyle(lineWidth: isMajor ? 4 : 2, lineCap: .round))
        }
    }
}
