import SwiftUI

/// 7 · Membership tier: the tier card flips in, a progress bar fills towards the
/// next tier, and a nudge says how many fill-ups are left. Top-tier users get a thank-you.
struct TierStory: View {
    let ctx: StoryContext

    var body: some View {
        let tier = ctx.data.tier ?? WrappedData.Tier(current: .init(code: "gold", name: "Gold"))
        let state = TierProgress(tier)

        StoryCanvas {
            ZStack {
                WColor.navy
                RadialGradient(colors: [WColor.electric.opacity(0.55), WColor.electric.opacity(0)],
                               center: UnitPoint(x: 0.5, y: 0.32), startRadius: 0, endRadius: 300)
            }
        } content: {
            VStack(alignment: .leading, spacing: 0) {
                Text(L10n.string("tier.eyebrow").uppercased())
                    .wFont(12, tracking: 1.92)
                    .foregroundColor(WColor.yellow)
                    .padding(.bottom, 8)
                    .rise()
                Text(L10n.format("tier.title", tier.current.name))
                    .wFont(28, tracking: -0.56, lineHeight: 32)
                    .foregroundColor(.white)
                    .rise(0.1)
            }
            .frame(width: 327, alignment: .leading)
            .at(24, 118)

            Appear(delay: 0.2, animation: .wSpring(0.9)) { on in
                TierCard(level: tier.current, memberName: ctx.data.user.cardName ?? ctx.data.user.firstName)
                    .rotation3DEffect(.degrees(on ? 0 : -80), axis: (x: 0, y: 1, z: 0), perspective: 0.6)
                    .scaleEffect(on ? 1 : 0.8)
                    .opacity(on ? 1 : 0)
            }
            .at(37.5, 206)

            if state.showsBar {
                TierBar(tier: tier, state: state, format: ctx.format)
                    .at(24, 426)
            }

            nudge(tier: tier, state: state)
                .frame(width: 327)
                .multilineTextAlignment(.center)
                .fixedSize(horizontal: false, vertical: true)
                .at(24, 500)
        }
    }

    @ViewBuilder
    private func nudge(tier: WrappedData.Tier, state: TierProgress) -> some View {
        VStack(spacing: 0) {
            switch state.mode {
            case .progress(let remaining):
                Text(ctx.format.number(remaining))
                    .wFont(76, tracking: -3.04, lineHeight: 72)
                    .foregroundColor(WColor.yellow)
                    .rise(2.2)
                Text(L10n.plural("tier.remaining", count: remaining, ctx.format.number(remaining), tier.next?.name ?? ""))
                    .wFont(24, lineHeight: 30)
                    .rise(2.2)
                Text(L10n.format("tier.nudge.body", ctx.nextYear))
                    .wFont(15, .regular, lineHeight: 21)
                    .opacity(0.85)
                    .padding(.top, 10)
                    .rise(2.5)
            case .topTier:
                Text(L10n.string("tier.top.title"))
                    .wFont(24, lineHeight: 30)
                    .rise(1.6)
                Text(L10n.format("tier.top.body", ctx.nextYear))
                    .wFont(15, .regular, lineHeight: 21)
                    .opacity(0.85)
                    .padding(.top, 10)
                    .rise(1.9)
            case .unknown:
                Text(L10n.format("tier.unknown.body", tier.next?.name ?? ""))
                    .wFont(15, .regular, lineHeight: 21)
                    .opacity(0.85)
                    .rise(1.6)
            }
        }
        .foregroundColor(.white)
    }
}

/// Works out what the tier story can honestly say from the data it got.
struct TierProgress {
    enum Mode: Equatable {
        case progress(remaining: Int)
        case topTier
        case unknown
    }

    let mode: Mode
    let fraction: Double

    init(_ tier: WrappedData.Tier) {
        if tier.next == nil {
            mode = .topTier
            fraction = 1
        } else if let progress = tier.progress, let target = tier.target, target > 0 {
            let clamped = min(max(0, progress), target)
            mode = .progress(remaining: max(0, target - clamped))
            fraction = Double(clamped) / Double(target)
        } else {
            mode = .unknown
            fraction = 0
        }
    }

    var showsBar: Bool { mode != .unknown }
}

/// Card colours per tier code. Unknown codes fall back to gold.
enum TierPalette {
    static func colors(for code: String) -> [Color] {
        switch code.lowercased() {
        case "bronze": return [Color(hex: 0xF3C9A3), Color(hex: 0xC8803F), Color(hex: 0x8A4F1F), Color(hex: 0xE7A873)]
        case "silver": return [Color(hex: 0xFFFFFF), Color(hex: 0xD7DDE6), Color(hex: 0x9AA6B8), Color(hex: 0xEEF1F5)]
        case "platinum": return [Color(hex: 0xFFFFFF), Color(hex: 0xC9D3E3), Color(hex: 0x8E9BB3), Color(hex: 0xE9EEF6)]
        default: return [Color(hex: 0xFFE2A0), WColor.yellow, Color(hex: 0xC98612), Color(hex: 0xFFD277)]
        }
    }

    static func gradient(for code: String) -> LinearGradient {
        let c = colors(for: code)
        return cssLinear(135, [
            .init(color: c[0], location: 0), .init(color: c[1], location: 0.35),
            .init(color: c[2], location: 0.7), .init(color: c[3], location: 1)
        ])
    }
}

private struct TierCard: View {
    let level: WrappedData.TierLevel
    let memberName: String
    @State private var start = Date()

    var body: some View {
        ZStack(alignment: .topLeading) {
            TierPalette.gradient(for: level.code)

            TimelineView(.animation) { timeline in
                let t = timeline.date.timeIntervalSince(start) - 1.2
                let phase = t < 0 ? -1 : (t.truncatingRemainder(dividingBy: 2.4) / 2.4) * 2 - 1
                cssLinear(105, [
                    .init(color: .white.opacity(0), location: 0.42),
                    .init(color: .white.opacity(0.7), location: 0.5),
                    .init(color: .white.opacity(0), location: 0.58)
                ])
                .frame(width: 540, height: 330)
                .offset(x: -120 + CGFloat(phase) * 540, y: -73)
            }

            WrappedLogo(style: .blue, height: 20).at(20, 20)

            RoundedRectangle(cornerRadius: 6)
                .fill(cssLinear(135, [Color(hex: 0xFFF3CF), Color(hex: 0xD9A441)]))
                .overlay(RoundedRectangle(cornerRadius: 6).strokeBorder(WColor.navy.opacity(0.25), lineWidth: 1))
                .frame(width: 40, height: 30)
                .at(240, 18)

            Text(level.name.uppercased())
                .wFont(46, tracking: 3.68)
                .lineLimit(1)
                .minimumScaleFactor(0.55)
                .frame(width: 260, height: 46, alignment: .leading)
                .at(20, 96)

            Text(L10n.format("tier.member", memberName.uppercased()))
                .wFont(11, tracking: 1.54)
                .opacity(0.8)
                .lineLimit(1)
                .frame(width: 260, alignment: .leading)
                .at(20, 151)
        }
        .foregroundColor(WColor.navy)
        .frame(width: 300, height: 184, alignment: .topLeading)
        .clipShape(RoundedRectangle(cornerRadius: 20))
        .overlay(RoundedRectangle(cornerRadius: 20).strokeBorder(Color.white.opacity(0.45), lineWidth: 1))
        .shadow(color: .black.opacity(0.55), radius: 20, y: 24)
        .onAppear { start = Date() }
        .accessibilityElement()
        .accessibilityLabel(L10n.format("tier.card.a11y", level.name))
    }
}

private struct TierBar: View {
    let tier: WrappedData.Tier
    let state: TierProgress
    let format: WrappedFormatter
    private let width: CGFloat = 327

    var body: some View {
        let colors = TierPalette.colors(for: tier.current.code)
        VStack(spacing: 14) {
            ZStack(alignment: .leading) {
                Capsule().fill(Color.white.opacity(0.15))
                Appear(delay: 0.9, animation: .wOut(1.8)) { on in
                    Capsule()
                        .fill(LinearGradient(colors: [colors[2], colors[1], colors[0]], startPoint: .leading, endPoint: .trailing))
                        .frame(width: max(14, width * state.fraction))
                        .shadow(color: colors[1].opacity(0.6), radius: 8)
                        .scaleEffect(x: on ? 1 : 0, y: 1, anchor: .leading)
                }
                if let next = tier.next {
                    NextTierBadge(colors: TierPalette.colors(for: next.code))
                        .offset(x: width - 28)
                }
            }
            .frame(width: width, height: 14)

            HStack {
                Text(tier.current.name).wFont(13)
                Spacer()
                if case .progress = state.mode, let target = tier.target {
                    CountUp(value: tier.progress ?? 0, duration: 1.5, delay: 0.9) { value in
                        Text(L10n.format("tier.progress", format.number(value), format.number(target)))
                            .wFont(13, .regular)
                            .opacity(0.85)
                    }
                    Spacer()
                }
                if let next = tier.next {
                    Text(next.name).wFont(13)
                }
            }
            .frame(width: width)
        }
        .foregroundColor(.white)
    }
}

private struct NextTierBadge: View {
    let colors: [Color]
    @State private var pulse = false
    @Environment(\.accessibilityReduceMotion) private var reduceMotion

    var body: some View {
        ZStack {
            Circle()
                .stroke(Color.white.opacity(pulse ? 0 : 0.18), lineWidth: pulse ? 12 : 3)
                .frame(width: pulse ? 54 : 42, height: pulse ? 54 : 42)
            Circle()
                .fill(cssLinear(135, [colors[0], colors[1], colors[2]]))
                .overlay(Circle().stroke(WColor.navy, lineWidth: 3))
                .frame(width: 36, height: 36)
            Image(systemName: "lock")
                .font(.system(size: 14, weight: .bold))
                .foregroundColor(WColor.navy)
        }
        .frame(width: 36, height: 36)
        .onAppear {
            guard !reduceMotion else { return }
            withAnimation(.easeInOut(duration: 1.6).repeatForever(autoreverses: false).delay(2.6)) { pulse = true }
        }
        .accessibilityHidden(true)
    }
}
