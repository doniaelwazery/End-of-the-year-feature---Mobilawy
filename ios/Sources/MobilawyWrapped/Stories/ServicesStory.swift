import SwiftUI

/// 5 · Maintenance: ranked top services with bars, and the visits / spend total.
struct ServicesStory: View {
    let ctx: StoryContext

    var body: some View {
        let services = ctx.data.services ?? WrappedData.Services(visits: 0, top: [])
        let top = Array(services.top.prefix(4))
        let maxCount = max(1, top.map(\.count).max() ?? 1)

        StoryCanvas {
            cssLinear(165, [
                .init(color: WColor.orange, location: 0),
                .init(color: WColor.lightOrange, location: 0.6),
                .init(color: Color(hex: 0xF39A30), location: 1)
            ])
        } content: {
            VStack(alignment: .leading, spacing: 0) {
                Text(L10n.string("services.eyebrow").uppercased())
                    .wFont(12, tracking: 1.92)
                    .foregroundColor(WColor.navy)
                    .padding(.bottom, 8)
                    .rise()
                Text(L10n.string("services.title"))
                    .wFont(28, tracking: -0.56, lineHeight: 32)
                    .foregroundColor(.white)
                    .rise(0.1)
            }
            .frame(width: 250, alignment: .leading)
            .at(24, 118)

            Sticker(kind: .wrench).frame(width: 74, height: 74).sticker(1, rotation: 18).at(282, 120)

            VStack(alignment: .leading, spacing: 28) {
                ForEach(Array(top.enumerated()), id: \.offset) { index, service in
                    let delay = 0.4 + Double(index) * 0.15
                    Appear(delay: delay, animation: .wSpring(0.7)) { on in
                        HStack(alignment: .center, spacing: 10) {
                            MegaText(text: ctx.format.number(index + 1), size: 76, tracking: -3.8,
                                     fill: index == 0 ? WColor.yellow : WColor.navy,
                                     stroke: index == 0 ? WColor.navy : nil, lineWidth: 2)
                                .frame(width: 62, alignment: .leading)
                            VStack(alignment: .leading, spacing: 6) {
                                Text(service.name)
                                    .wFont(20, lineHeight: 24)
                                    .lineLimit(1)
                                    .minimumScaleFactor(0.7)
                                HStack(spacing: 8) {
                                    Appear(delay: delay + 0.35, animation: .wOut(0.8)) { grown in
                                        Capsule()
                                            .fill(WColor.navy)
                                            .frame(width: max(24, 150 * CGFloat(service.count) / CGFloat(maxCount)), height: 12)
                                            .scaleEffect(x: grown ? 1 : 0, y: 1, anchor: .leading)
                                    }
                                    Text(L10n.format("services.count", ctx.format.number(service.count)))
                                        .wFont(14)
                                }
                            }
                        }
                        .foregroundColor(.white)
                        .offset(x: on ? 0 : 420)
                    }
                }
            }
            .frame(width: 335, alignment: .leading)
            .at(20, 196)

            Text(total(services))
                .wFont(15)
                .foregroundColor(.white)
                .padding(.horizontal, 16)
                .padding(.vertical, 10)
                .background(RoundedRectangle(cornerRadius: 14).fill(WColor.navy))
                .rotationEffect(.degrees(-2))
                .rise(1.5)
                .at(24, 652)
        }
    }

    private func total(_ services: WrappedData.Services) -> String {
        let visits = ctx.format.number(services.visits)
        if let spent = services.spent, spent > 0 {
            return L10n.plural("services.total", count: services.visits, visits, ctx.format.money(spent))
        }
        return L10n.plural("services.totalNoSpend", count: services.visits, visits)
    }
}
