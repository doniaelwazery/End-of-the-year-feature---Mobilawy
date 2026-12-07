import SwiftUI

/// 3 · Fuel: the litres number echoed three times (outline / counting / outline),
/// a fun comparison and up to three chips.
struct FuelStory: View {
    let ctx: StoryContext

    var body: some View {
        let fuel = ctx.data.fuel ?? WrappedData.Fuel(litres: 0)
        let number = ctx.format.number(fuel.litres)

        StoryCanvas {
            cssLinear(180, [WColor.red, WColor.darkRed])
        } content: {
            VStack(spacing: 0) {
                Appear(animation: .wOut(0.7)) { on in
                    MegaText(text: number, size: 132, tracking: -6.6, fill: .clear, stroke: .white, lineWidth: 2.5, maxWidth: 355)
                        .opacity(0.9)
                        .frame(width: 375, height: 112)
                        .offset(x: on ? 0 : -420)
                }
                Appear(delay: 0.12, animation: .wOut(0.7)) { on in
                    CountUp(value: fuel.litres, duration: 1.6) { value in
                        MegaText(text: ctx.format.number(value), size: 132, tracking: -6.6, fill: WColor.yellow, maxWidth: 355)
                    }
                    .frame(width: 375, height: 112)
                    .offset(x: on ? 0 : 420)
                }
                Appear(delay: 0.24, animation: .wOut(0.7)) { on in
                    MegaText(text: number, size: 132, tracking: -6.6, fill: .clear, stroke: .white, lineWidth: 2.5, maxWidth: 355)
                        .opacity(0.9)
                        .frame(width: 375, height: 112)
                        .offset(x: on ? 0 : -420)
                }
            }
            .accessibilityElement()
            .accessibilityLabel(L10n.format("fuel.a11y", number))
            .at(0, 150)

            VStack(spacing: 10) {
                Text(L10n.string("fuel.unit"))
                    .wFont(30, tracking: -0.6, lineHeight: 32)
                    .rise(0.8)
                if let trip = fuel.roadTrip, trip.count > 0 {
                    WrappedFontsReader { fonts in
                        highlighted(
                            L10n.plural("fuel.roadTrips", count: trip.count, ctx.format.number(trip.count), trip.from, trip.to),
                            bold: true, fonts: fonts, size: 15
                        )
                    }
                    .wFont(15, .regular, lineHeight: 21)
                    .rise(1)
                }
            }
            .foregroundColor(.white)
            .multilineTextAlignment(.center)
            .frame(width: 327)
            .fixedSize(horizontal: false, vertical: true)
            .at(24, 502)

            CenteredFlowLayout(spacing: 8) {
                ForEach(Array(chips(fuel).enumerated()), id: \.offset) { index, chip in
                    Text(chip.text)
                        .wFont(14)
                        .foregroundColor(chip.foreground)
                        .padding(.horizontal, 14)
                        .padding(.vertical, 8)
                        .background(Capsule().fill(chip.background))
                        .pop(1.4 + Double(index) * 0.15, rotation: chip.rotation, duration: 0.6)
                }
            }
            .frame(width: 335)
            .at(20, 612)
        }
    }

    private struct Chip {
        let text: String
        let background: Color
        let foreground: Color
        let rotation: Double
    }

    private func chips(_ fuel: WrappedData.Fuel) -> [Chip] {
        var chips: [Chip] = []
        if let fillUps = fuel.fillUps, fillUps > 0 {
            chips.append(Chip(text: L10n.plural("fuel.fillUps", count: fillUps, ctx.format.number(fillUps)),
                              background: .white, foreground: WColor.red, rotation: -3))
        }
        if let grade = fuel.favoriteGrade, !grade.isEmpty {
            chips.append(Chip(text: L10n.format("fuel.favoriteGrade", grade),
                              background: WColor.yellow, foreground: WColor.navy, rotation: 2))
        }
        if let month = fuel.peakMonth, (1...12).contains(month) {
            chips.append(Chip(text: L10n.format("fuel.peakMonth", ctx.format.month(month)),
                              background: WColor.navy, foreground: .white, rotation: -2))
        }
        return chips
    }
}

/// Gives a `Text`-building closure access to the brand fonts from the environment.
struct WrappedFontsReader<Content: View>: View {
    @Environment(\.wrappedFonts) private var fonts
    @ViewBuilder var content: (WrappedFonts) -> Content
    var body: some View { content(fonts) }
}
