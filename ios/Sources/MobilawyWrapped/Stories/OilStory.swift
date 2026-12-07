import SwiftUI

/// 4 · Oil: big change count, three facts, an engine dipstick filling up,
/// and a Jan–Dec timeline with a drop on each oil-change month.
struct OilStory: View {
    let ctx: StoryContext

    var body: some View {
        let oil = ctx.data.oil ?? WrappedData.Oil(changes: 0)

        StoryCanvas {
            ZStack {
                cssLinear(180, [WColor.green, WColor.deepGreen])
                RadialGradient(colors: [WColor.mint, WColor.mint.opacity(0)], center: UnitPoint(x: 0.2, y: 0.1), startRadius: 0, endRadius: 330)
            }
        } content: {
            Text(L10n.string("oil.eyebrow").uppercased())
                .wFont(12, tracking: 1.92)
                .foregroundColor(WColor.yellow)
                .rise()
                .at(24, 118)

            HStack(alignment: .bottom, spacing: 12) {
                CountUp(value: oil.changes, duration: 1.2) { value in
                    MegaText(text: ctx.format.number(value), size: 190, tracking: -9.5, fill: WColor.yellow)
                }
                Text(L10n.plural("oil.changes", count: oil.changes))
                    .wFont(26, lineHeight: 30)
                    .foregroundColor(.white)
                    .fixedSize()
                    .rise(0.3)
            }
            .at(24, 156)

            VStack(alignment: .leading, spacing: 16) {
                ForEach(Array(facts(oil).enumerated()), id: \.offset) { index, fact in
                    VStack(alignment: .leading, spacing: 0) {
                        Text(fact.title).wFont(20, lineHeight: 24)
                        Text(fact.caption).wFont(13, .regular, lineHeight: 18).opacity(0.85)
                    }
                    .padding(.leading, 12)
                    .frame(width: 196, alignment: .leading)
                    .overlay(alignment: .leading) { Rectangle().fill(WColor.yellow).frame(width: 3) }
                    .fixedSize(horizontal: false, vertical: true)
                    .rise(0.7 + Double(index) * 0.15)
                }
            }
            .foregroundColor(.white)
            .at(24, 338)

            Dipstick().at(276, 150)

            OilTimeline(months: oil.months ?? [], format: ctx.format)
                .at(24, 646)
        }
    }

    private struct Fact {
        let title: String
        let caption: String
    }

    private func facts(_ oil: WrappedData.Oil) -> [Fact] {
        var facts: [Fact] = []
        if let product = oil.product, !product.isEmpty {
            let caption = oil.viscosity.map { L10n.format("oil.grade", $0) } ?? L10n.string("oil.productCaption")
            facts.append(Fact(title: product, caption: caption))
        }
        if let litres = oil.litres, litres > 0 {
            facts.append(Fact(title: L10n.format("oil.litres.value", ctx.format.number(litres)),
                              caption: L10n.format("oil.litres.caption", ctx.year)))
        }
        if let km = oil.avgKmBetweenChanges, km > 0 {
            facts.append(Fact(title: L10n.format("oil.km.value", ctx.format.number(km)),
                              caption: L10n.string("oil.km.caption")))
        }
        return facts
    }
}

/// Decorative dipstick: ring handle, striped safe zone, oil rising to the MAX mark, dripping.
private struct Dipstick: View {
    @State private var start = Date()

    var body: some View {
        ZStack(alignment: .topLeading) {
            ZStack(alignment: .bottom) {
                Color.white.opacity(0.22)
                Stripes()
                    .frame(height: 120)
                    .padding(.bottom, 18)
                Appear(delay: 0.4, animation: .wOut(2.2)) { on in
                    LinearGradient(stops: [
                        .init(color: Color(hex: 0xFFD27A), location: 0),
                        .init(color: WColor.yellow, location: 0.4),
                        .init(color: WColor.orange, location: 1)
                    ], startPoint: .top, endPoint: .bottom)
                    .opacity(0.92)
                    .frame(height: 152)
                    .scaleEffect(x: 1, y: on ? 1 : 0, anchor: .bottom)
                }
            }
            .frame(width: 14, height: 418)
            .clipShape(RoundedRectangle(cornerRadius: 7))
            .at(28, 52)

            Circle()
                .strokeBorder(WColor.yellow, lineWidth: 9)
                .frame(width: 56, height: 56)
                .shadow(color: .black.opacity(0.4), radius: 7, y: 6)
                .at(7, 0)

            mark("MAX").at(-48, 312)
            mark("MIN").at(-48, 444)

            TimelineView(.animation) { timeline in
                let t = timeline.date.timeIntervalSince(start) - 2.6
                let phase = t < 0 ? 0 : t.truncatingRemainder(dividingBy: 1.8) / 1.8
                let scale = phase < 0.4 ? 0 : phase < 0.5 ? (phase - 0.4) * 10 : 1
                let fall = phase < 0.5 ? 0 : (phase - 0.5) / 0.5
                Sticker(kind: .drop)
                    .frame(width: 12, height: 15)
                    .scaleEffect(t < 0 ? 0 : scale)
                    .offset(y: 50 * fall * fall)
                    .opacity(t < 0 || phase < 0.4 ? 0 : 1 - fall)
            }
            .frame(width: 12, height: 15)
            .at(29, 471)
        }
        .frame(width: 70, height: 470, alignment: .topLeading)
        .foregroundColor(.white)
        .onAppear { start = Date() }
        .accessibilityHidden(true)
    }

    private func mark(_ label: String) -> some View {
        HStack(spacing: 6) {
            Text(label).wFont(11, tracking: 1.32)
            Rectangle().frame(width: 14, height: 2)
        }
    }
}

private struct Stripes: View {
    var body: some View {
        Canvas { context, size in
            var x: CGFloat = -size.height
            while x < size.width + size.height {
                var line = Path()
                line.move(to: CGPoint(x: x, y: size.height))
                line.addLine(to: CGPoint(x: x + size.height, y: 0))
                context.stroke(line, with: .color(.white.opacity(0.45)), lineWidth: 3)
                x += 8
            }
        }
    }
}

/// Jan–Dec line with a bouncing drop on each oil-change month.
private struct OilTimeline: View {
    let months: [Int]
    let format: WrappedFormatter
    private let width: CGFloat = 327

    var body: some View {
        ZStack(alignment: .topLeading) {
            ZStack(alignment: .leading) {
                Capsule().fill(Color.white.opacity(0.3))
                Appear(delay: 1, animation: .wOut(2)) { on in
                    Capsule().fill(Color.white)
                        .scaleEffect(x: on ? 1 : 0, y: 1, anchor: .leading)
                }
            }
            .frame(width: width, height: 3)
            .at(0, 30)

            Text(format.shortMonth(1)).wFont(11).opacity(0.7).at(0, 42)
            Text(format.shortMonth(12)).wFont(11).opacity(0.7)
                .frame(width: width, alignment: .trailing)
                .at(0, 42)

            ForEach(Array(validMonths.enumerated()), id: \.offset) { index, month in
                Appear(delay: 1.4 + Double(index) * 0.4, animation: .interpolatingSpring(stiffness: 220, damping: 14)) { on in
                    VStack(spacing: 0) {
                        Sticker(kind: .drop).frame(width: 20, height: 24)
                        Text(format.shortMonth(month)).wFont(11).padding(.top, 10)
                    }
                    .frame(width: 40)
                    .offset(y: on ? 0 : -70)
                    .opacity(on ? 1 : 0)
                }
                .at(width * position(month) - 20, 2)
            }
        }
        .frame(width: width, height: 64, alignment: .topLeading)
        .foregroundColor(.white)
        .accessibilityElement()
        .accessibilityLabel(L10n.format("oil.timeline.a11y", validMonths.map(format.month).joined(separator: ", ")))
    }

    private var validMonths: [Int] {
        months.filter { (1...12).contains($0) }.sorted()
    }

    /// Matches the prototype: February ≈ 10%, June ≈ 44%, October ≈ 79%.
    private func position(_ month: Int) -> CGFloat {
        0.01 + CGFloat(month - 1) * 0.0866
    }
}
