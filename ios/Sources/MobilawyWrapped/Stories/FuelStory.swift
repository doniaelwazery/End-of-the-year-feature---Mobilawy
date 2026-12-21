import SwiftUI

/// 5 · Fuel: the number of fills echoed three times, the monthly average and two chips.
struct FuelStory: View {
    let ctx: StoryContext

    var body: some View {
        let fuel = ctx.data.fuel ?? .init(fills: 0)

        StoryCanvas {
            cssLinear(180, [WColor.red, WColor.darkRed])
        } content: {
            EchoNumber(text: ctx.format.number(fuel.fills), countTo: fuel.fills, format: ctx.format.number)
                .at(0, 150)

            VStack(spacing: 10) {
                Text(title(fuel))
                    .wFont(30, tracking: -0.6, lineHeight: 32)
                    .rise(0.8)
                if fuel.perMonth > 0 {
                    Text(L10n.plural("fuel.monthly", count: fuel.perMonth, ctx.format.number(fuel.perMonth)))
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
                if let grade = fuel.grade, !grade.isEmpty {
                    Chip(text: L10n.format("fuel.favoriteGrade", grade), background: WColor.yellow, foreground: WColor.navy)
                        .pop(1.55, rotation: 2, duration: 0.6)
                }
                if let month = fuel.peakMonth, (1...12).contains(month) {
                    Chip(text: L10n.format("fuel.peakMonth", ctx.format.month(month)), background: WColor.navy, foreground: .white)
                        .pop(1.7, rotation: -2, duration: 0.6)
                }
            }
            .frame(width: 335)
            .at(20, 612)
        }
    }

    private func title(_ fuel: WrappedData.Fuel) -> String {
        guard let grade = fuel.grade, !grade.isEmpty else { return L10n.string("fuel.fillsNoGrade") }
        return L10n.format("fuel.fills", grade)
    }
}
