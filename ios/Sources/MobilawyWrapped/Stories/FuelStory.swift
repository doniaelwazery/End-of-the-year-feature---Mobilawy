import SwiftUI

/// 5 · Fuel: the number of fills echoed three times, and the monthly average.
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
        }
    }

    private func title(_ fuel: WrappedData.Fuel) -> String {
        guard let grade = fuel.grade, !grade.isEmpty else { return L10n.string("fuel.fillsNoGrade") }
        return L10n.format("fuel.fills", grade)
    }
}
