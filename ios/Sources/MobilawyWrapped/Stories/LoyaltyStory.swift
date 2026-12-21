import SwiftUI

/// 10 · Loyalty: points and money as two columns growing up.
struct LoyaltyStory: View {
    let ctx: StoryContext

    var body: some View {
        let loyalty = ctx.data.loyalty ?? .init(pointsEarned: 0, cashback: 0)
        let redeemed = loyalty.pointsRedeemed ?? 0

        StoryCanvas {
            ZStack {
                WColor.navy
                RadialGradient(colors: [WColor.electric.opacity(0.53), WColor.electric.opacity(0)],
                               center: .top, startRadius: 0, endRadius: 320)
            }
        } content: {
            StoryTitle(eyebrow: L10n.string("loyalty.eyebrow"), title: L10n.string("loyalty.title"))
                .at(24, 118)

            HStack(alignment: .bottom, spacing: 13) {
                if loyalty.pointsEarned > 0 {
                    column(
                        height: 430, delay: 0.3, background: WColor.electric,
                        label: L10n.string("loyalty.points"),
                        caption: redeemed > 0
                            ? L10n.format("loyalty.points.caption", ctx.format.number(redeemed))
                            : L10n.string("loyalty.points.captionNoRedeem"),
                        value: loyalty.pointsEarned, duration: 1.8, format: ctx.format.number
                    )
                }
                if loyalty.cashback > 0 {
                    column(
                        height: 360, delay: 0.7, background: WColor.green,
                        label: L10n.string("loyalty.money"),
                        caption: L10n.string("loyalty.money.caption"),
                        value: loyalty.cashback, duration: 1.7, format: ctx.format.money
                    )
                }
            }
            .frame(width: 335, height: 470, alignment: .bottomLeading)
            .at(20, 222)
        }
    }

    private func column(height: CGFloat, delay: Double, background: Color, label: String, caption: String,
                        value: Int, duration: Double, format: @escaping (Int) -> String) -> some View {
        VStack(alignment: .leading, spacing: 6) {
            Text(label.uppercased()).wFont(12, tracking: 1.44)
            CountUp(value: value, duration: duration) { shown in
                Text(format(shown))
                    .wFont(28, tracking: -0.84, lineHeight: 30)
                    .monospacedDigit()
                    .lineLimit(1)
                    .minimumScaleFactor(0.55)
            }
            Text(caption).wFont(12, .regular, lineHeight: 16)
            Spacer(minLength: 0)
        }
        .padding(.horizontal, 12)
        .padding(.vertical, 14)
        .frame(width: 161, height: height, alignment: .topLeading)
        .foregroundColor(.white)
        .background(ColumnShape().fill(background))
        .posed(anchor: .bottom) { time in
            Pose(scaleY: keyframes(time.progress(delay, 1), Ease.spring, [(0, 0), (0.7, 1.04), (1, 1)]))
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
