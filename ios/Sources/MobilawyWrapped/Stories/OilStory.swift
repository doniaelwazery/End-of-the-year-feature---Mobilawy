import SwiftUI

/// 7 · Oil: a jug slides in, pours, and the oil rises while the gauge fills and the number counts.
struct OilStory: View {
    let ctx: StoryContext

    var body: some View {
        let oil = ctx.data.oil ?? .init(changes: 0)

        StoryCanvas {
            WColor.yellow
        } content: {
            Ellipse()
                .fill(Color(hex: 0xF7C25E))
                .frame(width: 330, height: 548)
                .posed { time in
                    let v = Ease.out(time.progress(0, 1))
                    return Pose(scale: 0.6 + 0.4 * v, opacity: v)
                }
                .at(22, 176)

            ForEach(Array(Self.sparkles.enumerated()), id: \.offset) { index, sparkle in
                ArtView(ArtData.sparkle)
                    .frame(width: sparkle.width, height: sparkle.width)
                    .posed { Pose.twinkle($0.phase(1.6 + 0.3 * Double(index), 1.8), rest: 0) }
                    .at(sparkle.minX, sparkle.minY)
            }

            header(oil)

            OilGauge().at(28, 296)
            OilStream().at(0, 0)
            OilJug().at(184.2, 409.8)
            OilFill().at(-375, 0)
        }
    }

    private static let sparkles: [CGRect] = [
        CGRect(x: 308, y: 96, width: 28, height: 28), CGRect(x: 6, y: 186, width: 20, height: 20),
        CGRect(x: 338, y: 408, width: 18, height: 18), CGRect(x: 308, y: 640, width: 22, height: 22),
        CGRect(x: 27, y: 587, width: 18, height: 18)
    ]

    @ViewBuilder
    private func header(_ oil: WrappedData.Oil) -> some View {
        CountUp(value: oil.changes, duration: 2, delay: 2.25) { value in
            MegaText(text: ctx.format.number(value), size: 72, tracking: -1.44, fill: WColor.ink)
        }
        .frame(width: 375, height: 76)
        .posed { time in
            let v = Ease.spring(time.progress(2.2, 0.35))
            return Pose(scale: 0.5 + 0.5 * v, opacity: v)
        }
        .at(0, 104)

        VStack(spacing: 13) {
            Text(L10n.plural("oil.caption", count: oil.changes))
                .wFont(20, tracking: -0.4, lineHeight: 25)
                .rise(0.3)
            if let points = oil.pointsEarned, points > 0 {
                WrappedFontsReader { fonts in
                    highlighted(L10n.format("oil.points", ctx.format.number(points)), emphasis: WColor.blue, fonts: fonts, size: 17)
                }
                .wFont(17)
                .padding(.horizontal, 20)
                .padding(.vertical, 10)
                .background(Capsule().fill(Color.white))
                .rise(0.5)
            }
        }
        .foregroundColor(WColor.ink)
        .frame(width: 375)
        .at(0, 190)
    }
}

/// MIN–MAX tube; the ticks turn green one by one while it fills.
private struct OilGauge: View {
    private let ease = CubicBezier(0.45, 0, 0.55, 1)

    var body: some View {
        ZStack(alignment: .topLeading) {
            Clocked { time in
                Canvas { context, _ in draw(in: context, time: time) }
            }
            .frame(width: 319, height: 60)

            HStack {
                Text(L10n.string("oil.min"))
                Spacer()
                Text(L10n.string("oil.max"))
            }
            .wFont(13, tracking: 0.78)
            .foregroundColor(WColor.ink)
            .frame(width: 331)
            .at(-6, 64)
        }
        .frame(width: 319, height: 80, alignment: .topLeading)
        .accessibilityHidden(true)
    }

    private func draw(in context: GraphicsContext, time: StoryTime) {
        let tube = Path(roundedRect: CGRect(x: 0, y: 0, width: 319, height: 32), cornerRadius: 16)
        context.fill(tube, with: .color(.white))
        let border = Path(roundedRect: CGRect(x: 1.5, y: 1.5, width: 316, height: 29), cornerRadius: 14.5)
        context.stroke(border, with: .color(WColor.ink), lineWidth: 3)

        let fill = ease(time.progress(2.25, 2))
        if fill > 0 {
            var copy = context
            copy.translateBy(x: 6, y: 6)
            copy.scaleBy(x: CGFloat(fill), y: 1)
            copy.fill(Path(roundedRect: CGRect(x: 0, y: 0, width: 250, height: 20), cornerRadius: 10), with: .color(WColor.ink))
        }

        for index in 0..<22 {
            let isLit = index < 17
            let p = isLit ? time.progress(2.25 + 0.1176 * Double(index), 0.3) : 0
            let stretch = isLit ? keyframes(p, Ease.standard, [(0, 0.6), (0.6, 1.35), (1, 1)]) : 1
            let green = isLit ? Ease.standard(p) : 0
            let height = 11 * CGFloat(stretch)
            let rect = CGRect(x: 6 + 14.4 * CGFloat(index), y: 47.5 - height / 2, width: 6, height: height)
            let tick = Path(roundedRect: rect, cornerRadius: 3)
            context.fill(tick, with: .color(Color(hex: 0x8B7F4E, opacity: 0.45 * (1 - green))))
            context.fill(tick, with: .color(Color(hex: 0x2FA84F, opacity: green)))
        }
    }
}

private struct OilStream: View {
    private static let path = Path(artData: "M169 523 C139 543 126 500 122 768")

    var body: some View {
        Clocked { time in
            Canvas { context, _ in
                let down = CubicBezier(0.5, 0, 0.75, 0)(time.progress(1.75, 0.3))
                let end = Ease.easeIn(time.progress(3.35, 0.35))
                var copy = context
                copy.opacity = 1 - end
                let top = 812 * end
                let bottom = 812 - 300 * (1 - down)
                copy.clip(to: Path(CGRect(x: 0, y: top, width: 375, height: max(0, bottom - top))))
                copy.stroke(Self.path, with: .color(WColor.ink), style: StrokeStyle(lineWidth: 12, lineCap: .round))
                copy.stroke(Self.path, with: .color(Color(hex: 0xF2B33D)), style: StrokeStyle(lineWidth: 7, lineCap: .round))
                let flow = -22 * (time.phase(0, 0.6) ?? 0)
                copy.stroke(Self.path, with: .color(Color(hex: 0xFFF1C4)),
                            style: StrokeStyle(lineWidth: 1.6, lineCap: .round, dash: [10, 12], dashPhase: CGFloat(flow)))
            }
        }
        .frame(width: 375, height: 812)
        .allowsHitTesting(false)
        .accessibilityHidden(true)
    }
}

private struct OilJug: View {
    @Environment(\.wrappedFonts) private var fonts

    var body: some View {
        Canvas { context, _ in
            ArtData.oilJug.draw(in: context)
            let brand = Text("M").foregroundColor(WColor.blue) + Text("o").foregroundColor(WColor.red) + Text("bil").foregroundColor(WColor.blue)
            draw(brand, size: 26, at: CGPoint(x: 34, y: 80), in: context)
            draw(Text(verbatim: "Super 3000").foregroundColor(.white), size: 13, at: CGPoint(x: 32, y: 117), in: context)
            draw(Text(verbatim: "5W-30").foregroundColor(.white), size: 18, at: CGPoint(x: 32, y: 137), in: context)
        }
        .frame(width: 150, height: 160)
        .posed { time in
            let out = time.progress(3.4, 0.7)
            if out > 0, !time.isStill {
                let v = CubicBezier(0.5, 0, 0.75, 0)(out)
                return Pose(x: 190 * v, y: -150 * v, rotation: -70 + 50 * v, opacity: 1 - v)
            }
            if time.isStill { return Pose(opacity: 0) }
            let p = time.progress(0, 1.75)
            return Pose(
                x: keyframes(p, Ease.linear, [(0, 150), (0.37, 150), (0.55, 70), (0.8, 20), (1, 0)]),
                y: keyframes(p, Ease.linear, [(0, -40), (0.37, -40), (0.55, -30), (0.8, -8), (1, 0)]),
                rotation: keyframes(p, Ease.linear, [(0, 0), (0.37, 0), (0.55, -6), (0.8, -52), (1, -70)]),
                opacity: keyframes(p, Ease.linear, [(0, 0), (0.36, 0), (0.37, 1), (1, 1)])
            )
        }
        .allowsHitTesting(false)
        .accessibilityHidden(true)
    }

    /// Draws text with its baseline at `point`, like an SVG `<text>`.
    private func draw(_ text: Text, size: CGFloat, at point: CGPoint, in context: GraphicsContext) {
        let resolved = context.resolve(text.font(Font(fonts.uiFont(size, .semibold) as CTFont)))
        let box = resolved.measure(in: CGSize(width: 400, height: 100))
        let baseline = resolved.firstBaseline(in: box)
        context.draw(resolved, in: CGRect(x: point.x, y: point.y - baseline, width: box.width, height: box.height))
    }
}

/// The rising oil with its wave and bubbles. Three design widths wide, so it also
/// reaches the edges of wider screens.
private struct OilFill: View {
    private struct Bubble { let x, y, size: CGFloat; let delay: Double }

    private static let bubbles: [Bubble] = [
        .init(x: 30, y: 120, size: 9, delay: 0), .init(x: 80, y: 260, size: 6, delay: 0.6), .init(x: 140, y: 60, size: 7, delay: 1.1),
        .init(x: 190, y: 200, size: 10, delay: 0.3), .init(x: 240, y: 320, size: 6, delay: 0.9), .init(x: 300, y: 140, size: 8, delay: 1.4),
        .init(x: 340, y: 260, size: 7, delay: 0.2), .init(x: 110, y: 380, size: 5, delay: 1.7), .init(x: 60, y: 40, size: 6, delay: 2.1),
        .init(x: 270, y: 60, size: 9, delay: 1.2), .init(x: 210, y: 420, size: 7, delay: 0.5)
    ]
    private static let crest = "M0 16 C47 4 94 28 141 16 C188 4 235 4 282 16 C329 28 376 28 423 16 C470 4 517 4 564 16 C611 28 658 28 750 16"
    private static let wave = Path(artData: crest)
    private static let waveBody = Path(artData: crest + " L750 34 L0 34 Z")

    var body: some View {
        Clocked { time in
            Canvas { context, _ in draw(in: context, time: time) }
        }
        .frame(width: 1125, height: 1000)
        .allowsHitTesting(false)
        .accessibilityHidden(true)
    }

    private func draw(in base: GraphicsContext, time: StoryTime) {
        let rise = CubicBezier(0.3, 0.1, 0.35, 1)(time.progress(2.8, 1.6))
        var context = base
        context.translateBy(x: 0, y: CGFloat(812 - 376 * rise))

        var waves = context
        waves.translateBy(x: CGFloat(-375 * (time.phase(0, 2.4) ?? 0)), y: 0)
        for tile in 0..<2 {
            var copy = waves
            copy.translateBy(x: CGFloat(tile) * 750, y: 0)
            copy.fill(Self.waveBody, with: .color(Color(hex: 0xF7C04F)))
            copy.stroke(Self.wave, with: .color(WColor.ink), lineWidth: 3)
            for x in [30.0, 405.0] {
                var shine = Path()
                shine.move(to: CGPoint(x: x, y: 26))
                shine.addLine(to: CGPoint(x: x + 66, y: 26))
                copy.stroke(shine, with: .color(.white.opacity(0.8)), style: StrokeStyle(lineWidth: 2.5, lineCap: .round))
            }
        }

        context.fill(Path(CGRect(x: 0, y: 33, width: 1125, height: 960)), with: .linearGradient(
            Gradient(stops: [
                .init(color: Color(hex: 0xF7C04F), location: 0),
                .init(color: Color(hex: 0xEFAE35), location: 0.35),
                .init(color: Color(hex: 0xE39A1C), location: 1)
            ]),
            startPoint: CGPoint(x: 0, y: 33), endPoint: CGPoint(x: 0, y: 812)
        ))

        for bubble in Self.bubbles {
            guard let phase = time.phase(bubble.delay + 3, 2.6) else { continue }
            var copy = context
            copy.opacity = keyframes(phase, Ease.easeIn, [(0, 0), (0.2, 1), (1, 0)])
            let y = 33 + bubble.y + CGFloat(40 - 100 * Ease.easeIn(phase))
            let circle = CGRect(x: 375 + bubble.x, y: y, width: bubble.size, height: bubble.size).insetBy(dx: 0.75, dy: 0.75)
            copy.stroke(Path(ellipseIn: circle), with: .color(.white.opacity(0.75)), lineWidth: 1.5)
        }
    }
}
