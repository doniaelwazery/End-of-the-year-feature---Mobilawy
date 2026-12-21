import SwiftUI

/// 10 · Loyalty: point badges drop into a slot and a banknote prints out below,
/// so the points turn into money.
struct LoyaltyStory: View {
    let ctx: StoryContext

    private struct Badge {
        let x: CGFloat
        /// Sideways move while falling, towards the middle of the slot.
        let drift: Double
    }

    private static let badges = [
        Badge(x: 44, drift: 52), Badge(x: 331, drift: -60), Badge(x: 72, drift: 34),
        Badge(x: 303, drift: -30), Badge(x: 40, drift: 86), Badge(x: 335, drift: -84),
        Badge(x: 76, drift: 62), Badge(x: 299, drift: -44), Badge(x: 54, drift: 70),
    ]
    private static let fall = CubicBezier(0.5, 0, 0.85, 0.6)

    private var loyalty: WrappedData.Loyalty { ctx.data.loyalty ?? .init(pointsEarned: 0, cashback: 0) }

    var body: some View {
        StoryCanvas {
            WColor.violet
        } content: {
            halves
            fallingBadges.at(0, 200)
            points
            banknoteArea.at(0, 398)
            slot
            Text(L10n.string("loyalty.money.caption"))
                .wFont(24, tracking: -0.48, lineHeight: 30)
                .foregroundColor(.white)
                .multilineTextAlignment(.center)
                .frame(width: 240)
                .fixedSize(horizontal: false, vertical: true)
                .rise(4.2)
                .at(67.5, 632)
        }
    }

    /// Blue for points, green for money. Larger than the canvas, so they fill any
    /// screen and still meet exactly at the slot.
    private var halves: some View {
        ZStack(alignment: .topLeading) {
            cssLinear(180, [
                .init(color: WColor.electric, location: 0.6),
                .init(color: WColor.violet, location: 1),
            ])
            .frame(width: 1575, height: 990)
            .at(-600, -594)
            cssLinear(180, [
                .init(color: WColor.green, location: 0),
                .init(color: Color(red: 0, green: 122 / 255, blue: 58 / 255), location: 0.42),
            ])
            .frame(width: 1575, height: 990)
            .at(-600, 396)
        }
        .frame(width: 375, height: 812, alignment: .topLeading)
        .accessibilityHidden(true)
    }

    // MARK: - Points

    @ViewBuilder
    private var points: some View {
        line(L10n.string("loyalty.earned")).rise().at(0, 118)
        CountUp(value: loyalty.pointsEarned, duration: 1.3) { shown in
            Text(ctx.format.number(shown))
                .wFont(132, tracking: -6.6)
                .monospacedDigit()
                .foregroundColor(WColor.yellow)
                .lineLimit(1)
                .minimumScaleFactor(0.4)
                .frame(width: 335, height: 114)
        }
        .accessibilityElement(children: .ignore)
        .accessibilityLabel(ctx.format.number(loyalty.pointsEarned))
        .pop(0.15)
        .at(20, 164)
        line(L10n.string("loyalty.points")).rise(0.35).at(0, 286)
    }

    private func line(_ text: String) -> some View {
        Text(text)
            .wFont(28, tracking: -0.56, lineHeight: 34)
            .foregroundColor(.white)
            .frame(width: 375)
    }

    /// Clipped at the slot, so the badges disappear into it.
    private var fallingBadges: some View {
        ZStack(alignment: .topLeading) {
            ForEach(Self.badges.indices, id: \.self) { index in
                let badge = Self.badges[index]
                let turn = (index % 2 == 0 ? 1.0 : -1.0) * Double(60 + index * 9)
                Sticker(kind: .star, color: WColor.yellow)
                    .frame(width: 36, height: 36)
                    .posed { time in
                        let p = time.progress(1.6 + 0.15 * Double(index), 0.85)
                        return Pose(
                            x: keyframes(p, Self.fall, [(0, 0), (0.25, 0), (0.6, badge.drift * 0.25), (1, badge.drift)]),
                            y: keyframes(p, Self.fall, [(0, 84), (0.25, 66), (0.6, 112), (1, 200)]),
                            scale: keyframes(p, Self.fall, [(0, 0.3), (0.25, 1), (0.6, 1), (1, 0.9)]),
                            rotation: keyframes(p, Self.fall, [(0, 0), (0.25, 0), (0.6, turn * 0.5), (1, turn)]),
                            opacity: keyframes(p, Self.fall, [(0, 0), (0.25, 1), (1, 1)])
                        )
                    }
                    .at(badge.x - 18, 0)
            }
        }
        .frame(width: 375, height: 196, alignment: .topLeading)
        .clipped()
        .accessibilityHidden(true)
    }

    private var slot: some View {
        ZStack {
            Capsule().fill(WColor.navy)
            Capsule().strokeBorder(Color.white.opacity(0.22), lineWidth: 2).padding(3)
            Capsule().fill(Color.black).frame(width: 291, height: 6)
        }
        .frame(width: 323, height: 26)
        .posed { time in
            let p = time.progress(2.4, 1.6)
            return Pose(
                y: keyframes(p, Ease.inOut, [(0, 0), (0.12, 2), (0.24, -1), (0.36, 2), (0.48, -1), (0.6, 2), (0.72, -1), (0.84, 2), (1, 0)]),
                scaleX: keyframes(p, Ease.inOut, [(0, 1), (0.12, 1.012), (0.24, 1), (0.36, 1.012), (0.48, 1), (0.6, 1.012), (0.72, 1), (0.84, 1.012), (1, 1)])
            )
        }
        .at(26, 383)
        .accessibilityHidden(true)
    }

    // MARK: - Money

    /// Clipped at the slot, so the note comes out of it.
    private var banknoteArea: some View {
        ZStack(alignment: .topLeading) {
            banknote
                .posed { Self.printed($0.progress(2.75, 1.5)) }
                .at(40, 34)
        }
        .frame(width: 375, height: 250, alignment: .topLeading)
        .clipped()
    }

    /// Three pulls out of the slot; the last one overshoots and tilts the note.
    private static func printed(_ p: Double) -> Pose {
        if p <= 0.62 {
            return Pose(y: keyframes(p, CubicBezier(0.3, 0, 0.3, 1), [(0, -204), (0.28, -142), (0.34, -142), (0.56, -78), (0.62, -78)]))
        }
        let v = CubicBezier(0.34, 1.4, 0.64, 1)((p - 0.62) / 0.38)
        return Pose(y: -78 * (1 - v), rotation: -3 * v)
    }

    private var banknote: some View {
        let green = Color(red: 0, green: 98 / 255, blue: 45 / 255)
        let value = ctx.format.number(loyalty.cashback)
        return ZStack {
            RoundedRectangle(cornerRadius: 12)
                .fill(Color(red: 234 / 255, green: 251 / 255, blue: 233 / 255))
                .shadow(color: Color(red: 0, green: 30 / 255, blue: 14 / 255).opacity(0.45), radius: 9, y: 12)
            Rosette()
                .stroke(WColor.green, lineWidth: 2)
                .opacity(0.2)
                .clipShape(RoundedRectangle(cornerRadius: 12))
            RoundedRectangle(cornerRadius: 6).strokeBorder(WColor.green, lineWidth: 2).padding(9)
            Text(value).wFont(15).foregroundColor(green)
                .frame(maxWidth: .infinity, maxHeight: .infinity, alignment: .topLeading)
                .padding(.leading, 20).padding(.top, 18)
            Text(value).wFont(15).foregroundColor(green)
                .frame(maxWidth: .infinity, maxHeight: .infinity, alignment: .bottomTrailing)
                .padding(.trailing, 20).padding(.bottom, 18)
            HStack(spacing: 10) {
                Text(ctx.data.currency).wFont(26).foregroundColor(green).lineLimit(1).fixedSize()
                CountUp(value: loyalty.cashback, duration: 1.1, delay: 3) { shown in
                    Text(ctx.format.number(shown))
                        .wFont(92, tracking: -4.6)
                        .monospacedDigit()
                        .foregroundColor(Color(red: 0, green: 73 / 255, blue: 31 / 255))
                        .lineLimit(1)
                        .minimumScaleFactor(0.3)
                }
            }
            .frame(width: 245, height: 80)
        }
        .frame(width: 295, height: 156)
        .accessibilityElement(children: .ignore)
        .accessibilityLabel(ctx.format.money(loyalty.cashback))
    }
}

/// The banknote's guilloche: 12 thin ellipses turned around the centre.
private struct Rosette: Shape {
    func path(in rect: CGRect) -> Path {
        var path = Path()
        for step in 0..<12 {
            let turn = CGAffineTransform(translationX: rect.midX, y: rect.midY).rotated(by: CGFloat(step) * .pi / 12)
            path.addPath(Path(ellipseIn: CGRect(x: -108, y: -39, width: 216, height: 78)), transform: turn)
        }
        return path
    }
}
