import SwiftUI

/// 8 · Offers: how many offers were used, a fan of coupons (the fave on top),
/// the go-to deal and the money saved.
struct OffersStory: View {
    let ctx: StoryContext

    var body: some View {
        let offers = ctx.data.offers ?? WrappedData.Offers(redeemed: 0)
        let fan = OfferFan(offers.top)
        let digits = String(offers.redeemed).count
        let bigSize: CGFloat = digits <= 1 ? 220 : digits == 2 ? 150 : 108

        StoryCanvas {
            cssLinear(200, [
                .init(color: WColor.electric, location: 0),
                .init(color: WColor.blue, location: 0.55),
                .init(color: WColor.violet, location: 1)
            ])
        } content: {
            HStack(alignment: .top, spacing: 18) {
                CountUp(value: offers.redeemed, duration: 0.9) { value in
                    MegaText(text: ctx.format.number(value), size: bigSize, tracking: -bigSize * 0.05, fill: WColor.yellow)
                }
                .rise()
                Text(L10n.plural("offers.label", count: offers.redeemed, ctx.year))
                    .wFont(26, lineHeight: 30)
                    .foregroundColor(.white)
                    .fixedSize()
                    .padding(.top, 22)
                    .rise(0.2)
            }
            .at(24, 125)

            ZStack {
                ForEach(Array(fan.tickets.enumerated()), id: \.offset) { index, ticket in
                    Appear(delay: 0.5 + Double(index) * 0.15, animation: .wSpring(0.8)) { on in
                        Coupon(ticket: ticket, format: ctx.format)
                            .rotationEffect(.degrees(on ? ticket.rotation : 0), anchor: UnitPoint(x: 0.5, y: 420.0 / 124.0))
                            .offset(y: on ? 0 : 300)
                            .opacity(on ? 1 : 0)
                    }
                }
            }
            .frame(width: 200, height: 124)
            .accessibilityHidden(true)
            .at(87.5, 340)

            VStack(spacing: 12) {
                if let fave = fan.favorite {
                    Text(L10n.format("offers.goto", fave.title))
                        .wFont(28, tracking: -0.56, lineHeight: 32)
                        .foregroundColor(.white)
                        .rise(1.2)
                }
                if let saved = offers.saved, saved > 0 {
                    Text(L10n.format("offers.saved", ctx.format.money(saved)))
                        .wFont(16)
                        .foregroundColor(WColor.navy)
                        .padding(.horizontal, 14)
                        .padding(.vertical, 8)
                        .background(RoundedRectangle(cornerRadius: 14).fill(WColor.yellow))
                        .rise(1.4)
                }
            }
            .multilineTextAlignment(.center)
            .frame(width: 327)
            .fixedSize(horizontal: false, vertical: true)
            .at(24, 560)
        }
    }
}

/// Picks and styles up to three coupons. The most used one is drawn last
/// (on top, tilted right) in orange, like the design.
struct OfferFan {
    struct Ticket {
        let offer: WrappedData.Offer
        let rotation: Double
        let background: Color
        let foreground: Color
        let isFavorite: Bool
    }

    let tickets: [Ticket]
    let favorite: WrappedData.Offer?

    init(_ offers: [WrappedData.Offer]) {
        let top = Array(offers.sorted { $0.uses > $1.uses }.prefix(3))
        favorite = top.first
        let ordered = Array(top.reversed())
        let rotations: [Double]
        switch ordered.count {
        case 3: rotations = [-13, 0, 13]
        case 2: rotations = [-7, 7]
        default: rotations = [0]
        }
        let styles: [(Color, Color)] = [(WColor.yellow, WColor.navy), (WColor.white, WColor.navy), (WColor.orange, WColor.white)]
        let styleOffset = styles.count - ordered.count
        tickets = ordered.enumerated().map { index, offer in
            let style = styles[styleOffset + index]
            return Ticket(offer: offer, rotation: rotations[index], background: style.0, foreground: style.1,
                          isFavorite: index == ordered.count - 1)
        }
    }
}

private struct Coupon: View {
    let ticket: OfferFan.Ticket
    let format: WrappedFormatter

    var body: some View {
        VStack(alignment: .leading, spacing: 0) {
            Text(ticket.offer.badge)
                .wFont(32, tracking: -0.96, lineHeight: 36)
                .lineLimit(1)
                .minimumScaleFactor(0.6)
            Text(ticket.offer.title)
                .wFont(15)
                .lineLimit(1)
            Text(usesLabel)
                .wFont(12, .regular)
                .opacity(0.8)
                .lineLimit(1)
        }
        .padding(.horizontal, 20)
        .frame(width: 200, height: 124, alignment: .leading)
        .foregroundColor(ticket.foreground)
        .background(ticket.background)
        .clipShape(CouponShape(notchRadius: 12, cornerRadius: 16), style: FillStyle(eoFill: true))
    }

    private var usesLabel: String {
        let uses = L10n.plural("offers.uses", count: ticket.offer.uses, format.number(ticket.offer.uses))
        return ticket.isFavorite ? "\(uses) · \(L10n.string("offers.fave"))" : uses
    }
}
