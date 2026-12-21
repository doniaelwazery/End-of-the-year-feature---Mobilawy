import SwiftUI

/// 3 · Your car: a night drive towards the viewer, headlights flash, then the licence plate flips up.
struct CarStory: View {
    let ctx: StoryContext

    var body: some View {
        let car = ctx.data.car ?? .init(make: "", model: "")

        StoryCanvas {
            cssLinear(180, [
                .init(color: Color(hex: 0x000B33), location: 0),
                .init(color: Color(hex: 0x0A2A78), location: 0.45),
                .init(color: WColor.blue, location: 1)
            ])
        } content: {
            scene.accessibilityHidden(true)

            StoryTitle(
                eyebrow: L10n.string("car.eyebrow"),
                title: L10n.format("car.title", ctx.year),
                size: 30,
                lineHeight: 37
            )
            .at(24, 116)

            Plate(car: car, year: ctx.year)
                .modifier(PlateFlip())
                .at(32, 462)
                .accessibilityElement()
                .accessibilityLabel(L10n.format("car.a11y", car.make, car.model, car.year.map { String($0) } ?? ""))

            if car.isPrimary ?? false {
                Text(L10n.string("car.primary"))
                    .wFont(12)
                    .foregroundColor(WColor.navy)
                    .padding(.horizontal, 12)
                    .padding(.vertical, 6)
                    .background(Capsule().fill(WColor.yellow))
                    .overlay(Capsule().strokeBorder(WColor.navy, lineWidth: 2))
                    .fixedSize()
                    .pop(2, rotation: 8, duration: 0.6)
                    .at(252, 442)
            }

            if let count = car.garageCount, count > 0 {
                tile("car.garage", count: count, highlighted: false) {
                    // The drawing has two cars; its first three layers are the first one.
                    ArtView(count > 1 ? ArtData.garage : Art(size: ArtData.garage.size, layers: Array(ArtData.garage.layers.prefix(3))))
                }
                .pop(2.2, rotation: 2, duration: 0.6)
                .at(32, 598)
            }
            if let count = car.driverCount, count > 0 {
                tile("car.drivers", count: count, highlighted: true) {
                    DriverCircles(initials: car.driverInitials ?? [], count: count)
                }
                .pop(2.35, rotation: -2, duration: 0.6)
                .at(188, 598)
            }
        }
    }

    // MARK: - Scene

    @ViewBuilder
    private var scene: some View {
        ForEach(Array(Self.stars.enumerated()), id: \.offset) { index, star in
            Circle()
                .fill(Color.white)
                .frame(width: 3, height: 3)
                .posed { Pose.twinkle($0.phase(Double(index) * 0.3, 2.4), rest: 0.6) }
                .at(star.x, star.y)
        }

        Ellipse()
            .fill(WColor.yellow)
            .frame(width: 300, height: 140)
            .blur(radius: 60)
            .opacity(0.35)
            .at(37, 232)

        Clocked { time in
            Canvas { context, _ in
                Self.drawRoad(in: context, dash: 40 * (time.phase(0, 0.7) ?? 0))
            }
        }
        // Wider and taller than the design so the road also fills other screen shapes.
        .frame(width: 1375, height: 700)
        .at(-500, 300)

        Clocked { time in
            Canvas { context, _ in
                let phase = time.phase(0, 0.5)
                var copy = context
                copy.opacity = phase.map { 0.5 + 0.5 * $0 } ?? 1
                copy.translateBy(x: 20 + CGFloat(phase.map { 14 - 28 * $0 } ?? 0), y: 0)
                copy.stroke(Self.speedLines, with: .color(.white.opacity(0.35)), style: StrokeStyle(lineWidth: 3, lineCap: .round))
            }
        }
        .frame(width: 415, height: 140)
        .at(-20, 316)

        Canvas { context, _ in
            let light = Color(hex: 0xFFF1C4)
            context.fill(Self.beams, with: .linearGradient(
                Gradient(colors: [light.opacity(0.55), light.opacity(0)]),
                startPoint: .zero, endPoint: CGPoint(x: 0, y: 200)
            ))
        }
        .frame(width: 375, height: 200)
        .posed { time in
            let p = time.progress(1.1, 1.4)
            return Pose(opacity: keyframes(p, Ease.easeOut, [(0, 0), (0.15, 1), (0.3, 0.2), (0.45, 1), (1, 1)]))
        }
        .at(0, 362)

        Clocked { time in
            Canvas { context, _ in
                let p = time.progress(1.1, 1.4)
                let flash = keyframes(p, Ease.standard, [(0, 0), (0.15, 1), (0.3, 0), (0.45, 1), (1, 0)])
                ArtData.car.draw(in: context, flash: ["lamp": flash])
            }
        }
        .frame(width: 230, height: 160)
        .posed(anchor: .bottom) { time in
            let p = time.progress(0.2, 1.1)
            return Pose(
                y: keyframes(p, Ease.out, [(0, -40), (0.7, 4), (0.85, -3), (1, 0)]),
                scale: keyframes(p, Ease.out, [(0, 0.25), (0.7, 1.04), (0.85, 1), (1, 1)]),
                opacity: keyframes(p, Ease.out, [(0, 0), (0.7, 1), (1, 1)])
            )
        }
        .at(72, 282)
    }

    private static let stars: [CGPoint] = [
        CGPoint(x: 40, y: 200), CGPoint(x: 96, y: 236), CGPoint(x: 300, y: 190), CGPoint(x: 340, y: 250),
        CGPoint(x: 250, y: 226), CGPoint(x: 60, y: 270), CGPoint(x: 180, y: 184)
    ]

    private static func drawRoad(in base: GraphicsContext, dash: Double) {
        var context = base
        context.translateBy(x: 500, y: 0)
        // The road edges leave (176, 0) and (199, 0) and pass (-95, 512) and (470, 512).
        let depth: CGFloat = 700
        let spread = 271 * depth / 512
        var road = Path()
        road.move(to: CGPoint(x: 176, y: 0))
        road.addLine(to: CGPoint(x: 199, y: 0))
        road.addLine(to: CGPoint(x: 199 + spread, y: depth))
        road.addLine(to: CGPoint(x: 176 - spread, y: depth))
        road.closeSubpath()
        context.fill(road, with: .color(Color(hex: 0x0A1A4A)))

        var edges = Path()
        edges.move(to: CGPoint(x: 176, y: 0))
        edges.addLine(to: CGPoint(x: 176 - spread, y: depth))
        edges.move(to: CGPoint(x: 199, y: 0))
        edges.addLine(to: CGPoint(x: 199 + spread, y: depth))
        context.stroke(edges, with: .color(.white.opacity(0.55)), lineWidth: 3)

        context.translateBy(x: 0, y: CGFloat(dash))
        context.fill(dashes, with: .color(WColor.yellow))
    }

    private static let dashes = Path(artData: "M186.9 10.2 L188.1 10.2 L188.3 30.7 L186.7 30.7 Z M186.6 51.2 L188.4 51.2 L188.8 87 L186.2 87 Z M185.9 122.9 L189.1 122.9 L189.6 184.3 L185.4 184.3 Z M184.9 235.5 L190.1 235.5 L190.9 327.7 L184.1 327.7 Z M183.5 399.4 L191.5 399.4 L192.5 512 L182.5 512 Z")
    private static let speedLines = Path(artData: "M10 20 L70 20 M0 60 L52 60 M18 100 L80 100 M305 30 L365 30 M320 72 L375 72 M296 112 L350 112")
    private static let beams = Path(artData: "M110 0 L132 0 L190 200 L10 200 Z M244 0 L266 0 L365 200 L186 200 Z")

    // MARK: - Tiles

    /// `key` is a plural ("2 cars"); `key.caption` is the line under it.
    private func tile<Icon: View>(_ key: String, count: Int, highlighted: Bool, @ViewBuilder icon: () -> Icon) -> some View {
        let shape = RoundedRectangle(cornerRadius: 18)
        return VStack(alignment: .leading, spacing: 0) {
            icon()
                .frame(width: 62, height: 22)
                .padding(.bottom, 4)
            CountUp(value: count, duration: 0.7) { shown in
                Text(L10n.plural(key, count: count, ctx.format.number(shown)))
                    .wFont(24, lineHeight: 30)
                    .lineLimit(1)
                    .minimumScaleFactor(0.6)
            }
            Text(L10n.string(key + ".caption")).wFont(13).opacity(0.8).lineLimit(1).minimumScaleFactor(0.7)
        }
        .foregroundColor(highlighted ? WColor.navy : .white)
        .padding(.horizontal, 14)
        .padding(.vertical, 12)
        .frame(width: 155, alignment: .leading)
        .background(shape.fill(highlighted ? WColor.yellow : Color.white.opacity(0.12)))
        .overlay(shape.strokeBorder(Color.white.opacity(highlighted ? 0 : 0.25), lineWidth: 1.5))
        .accessibilityElement(children: .combine)
    }
}

/// The licence plate: strip on top, make and model, model year.
private struct Plate: View {
    let car: WrappedData.Car
    let year: String

    var body: some View {
        ZStack(alignment: .topLeading) {
            Color.white

            HStack {
                Text(L10n.string("car.strip"))
                Spacer()
                Text(year)
            }
            .wFont(11, tracking: 1.32)
            .foregroundColor(.white)
            .padding(.horizontal, 12)
            .frame(width: 303, height: 26)
            .background(WColor.blue)

            VStack(alignment: .leading, spacing: 0) {
                Text(car.make.uppercased()).foregroundColor(WColor.navy)
                Text(car.model.uppercased()).foregroundColor(WColor.blue)
            }
            .wFont(26, tracking: 0.52, lineHeight: 28)
            .lineLimit(1)
            .minimumScaleFactor(0.5)
            .frame(width: car.year == nil ? 279 : 164, alignment: .leading)
            .at(12, 36)

            if let modelYear = car.year {
                Rectangle()
                    .fill(WColor.navy.opacity(0.2))
                    .frame(width: 3, height: 62)
                    .at(182, 38)
                VStack(alignment: .leading, spacing: 0) {
                    Text(String(modelYear))
                        .wFont(40, lineHeight: 44)
                        .foregroundColor(WColor.navy)
                    Text(L10n.string("car.modelYear"))
                        .wFont(9, tracking: 1.26)
                        .foregroundColor(WColor.gray)
                }
                .fixedSize()
                .at(196, 40)
            }
        }
        .frame(width: 303, height: 110, alignment: .topLeading)
        .clipShape(RoundedRectangle(cornerRadius: 12))
        .padding(4)
        .background(RoundedRectangle(cornerRadius: 16).fill(WColor.navy))
        .shadow(color: Color(hex: 0x00001A, opacity: 0.45), radius: 9, y: 12)
    }
}

/// `perspective(600px) rotateX(80deg) translateY(30px)` → flat, around the bottom edge.
private struct PlateFlip: ViewModifier {
    func body(content: Content) -> some View {
        Clocked { time in
            flipped(content, Ease.spring(time.progress(1.3, 0.8)))
        }
    }

    private func flipped(_ content: Content, _ v: Double) -> some View {
        content
            .offset(y: CGFloat(30 * (1 - v)))
            .rotation3DEffect(.degrees(80 * (1 - v)), axis: (x: 1, y: 0, z: 0), anchor: .bottom, perspective: 0.52)
            .opacity(min(1, max(0, v)))
    }
}

/// Up to three overlapping circles with the drivers' initials.
private struct DriverCircles: View {
    let initials: [String]
    let count: Int

    var body: some View {
        ZStack(alignment: .topLeading) {
            ForEach(0..<min(3, count), id: \.self) { index in
                Text(index < initials.count ? String(initials[index].prefix(1)) : "")
                    .wFont(10)
                    .foregroundColor(.white)
                    .frame(width: 20, height: 20)
                    .background(Circle().fill([WColor.blue, WColor.red, WColor.green][index]))
                    .overlay(Circle().stroke(WColor.yellow, lineWidth: 2))
                    .at(1 + CGFloat(index) * 16, 1)
            }
        }
        .frame(width: 62, height: 22, alignment: .topLeading)
        .accessibilityHidden(true)
    }
}
