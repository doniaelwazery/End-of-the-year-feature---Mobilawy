import SwiftUI

/// 6 · Loyalty: points, coins and cashback as three columns growing up, with coins raining.
struct LoyaltyStory: View {
    let ctx: StoryContext

    var body: some View {
        let loyalty = ctx.data.loyalty ?? WrappedData.Loyalty(pointsEarned: 0, coins: 0, cashback: 0)

        StoryCanvas {
            ZStack {
                WColor.navy
                RadialGradient(colors: [WColor.electric.opacity(0.53), WColor.electric.opacity(0)],
                               center: .top, startRadius: 0, endRadius: 320)
            }
        } content: {
            CoinRain().frame(width: 375, height: 812)

            title.at(24, 118)

            HStack(alignment: .bottom, spacing: 10) {
                column(height: 430, delay: 0.3, background: WColor.electric, foreground: .white,
                       label: L10n.string("loyalty.points"),
                       caption: (loyalty.pointsRedeemed ?? 0) > 0
                           ? L10n.format("loyalty.points.caption", ctx.format.number(loyalty.pointsRedeemed ?? 0))
                           : L10n.string("loyalty.points.captionNoRedeem")) {
                    CountUp(value: loyalty.pointsEarned, duration: 1.8) { value in
                        Text(ctx.format.number(value))
                    }
                }
                column(height: 300, delay: 0.5, background: WColor.yellow, foreground: WColor.navy,
                       label: L10n.string("loyalty.coins"),
                       caption: L10n.string("loyalty.coins.caption")) {
                    CountUp(value: loyalty.coins, duration: 1.6) { value in
                        Text(ctx.format.number(value))
                    }
                }
                column(height: 360, delay: 0.7, background: WColor.green, foreground: .white,
                       label: L10n.string("loyalty.money"),
                       caption: L10n.string("loyalty.money.caption")) {
                    VStack(alignment: .leading, spacing: 0) {
                        Text(ctx.data.currency)
                        CountUp(value: loyalty.cashback, duration: 1.7) { value in
                            Text(ctx.format.number(value))
                        }
                    }
                }
            }
            .frame(width: 335, height: 470, alignment: .bottom)
            .at(20, 222)
        }
    }

    private var title: some View {
        VStack(alignment: .leading, spacing: 0) {
            Text(L10n.string("loyalty.eyebrow").uppercased())
                .wFont(12, tracking: 1.92)
                .foregroundColor(WColor.yellow)
                .padding(.bottom, 8)
                .rise()
            Text(L10n.string("loyalty.title"))
                .wFont(28, tracking: -0.56, lineHeight: 32)
                .foregroundColor(.white)
                .rise(0.1)
        }
        .frame(width: 327, alignment: .leading)
    }

    private func column<Value: View>(height: CGFloat, delay: Double, background: Color, foreground: Color,
                                     label: String, caption: String, @ViewBuilder value: () -> Value) -> some View {
        let valueView = value()
        return Appear(delay: delay, animation: .wSpring(1)) { on in
            VStack(alignment: .leading, spacing: 0) {
                Text(label.uppercased())
                    .wFont(12, tracking: 1.44)
                    .padding(.bottom, 6)
                valueView
                    .wFont(28, tracking: -0.84, lineHeight: 30)
                    .monospacedDigit()
                    .lineLimit(1)
                    .minimumScaleFactor(0.55)
                Text(caption)
                    .wFont(12, .regular, lineHeight: 16)
                    .padding(.top, 6)
                Spacer(minLength: 0)
            }
            .padding(.horizontal, 12)
            .padding(.vertical, 14)
            .frame(maxWidth: .infinity, alignment: .topLeading)
            .frame(height: height)
            .foregroundColor(foreground)
            .background(ColumnShape().fill(background))
            .scaleEffect(x: 1, y: on ? 1 : 0, anchor: .bottom)
        }
    }
}

/// Rounded top (22pt) and tighter bottom (10pt) corners.
struct ColumnShape: Shape {
    var top: CGFloat = 22
    var bottom: CGFloat = 10

    func path(in rect: CGRect) -> Path {
        var path = Path()
        path.move(to: CGPoint(x: rect.minX, y: rect.minY + top))
        path.addArc(tangent1End: CGPoint(x: rect.minX, y: rect.minY), tangent2End: CGPoint(x: rect.minX + top, y: rect.minY), radius: top)
        path.addLine(to: CGPoint(x: rect.maxX - top, y: rect.minY))
        path.addArc(tangent1End: CGPoint(x: rect.maxX, y: rect.minY), tangent2End: CGPoint(x: rect.maxX, y: rect.minY + top), radius: top)
        path.addLine(to: CGPoint(x: rect.maxX, y: rect.maxY - bottom))
        path.addArc(tangent1End: CGPoint(x: rect.maxX, y: rect.maxY), tangent2End: CGPoint(x: rect.maxX - bottom, y: rect.maxY), radius: bottom)
        path.addLine(to: CGPoint(x: rect.minX + bottom, y: rect.maxY))
        path.addArc(tangent1End: CGPoint(x: rect.minX, y: rect.maxY), tangent2End: CGPoint(x: rect.minX, y: rect.maxY - bottom), radius: bottom)
        path.closeSubpath()
        return path
    }
}
