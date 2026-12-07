import SwiftUI

/// 11 · Summary: the shareable year card plus "Share My Wrapped" and "Watch Again".
struct SummaryStory: View {
    let ctx: StoryContext

    var body: some View {
        let stats = SummaryStats(ctx.data, format: ctx.format)

        StoryCanvas {
            cssLinear(160, [WColor.violet, WColor.blue, WColor.electric])
        } content: {
            VStack(spacing: 2) {
                Marquee(duration: 20) {
                    Text(marqueeText(L10n.format("marquee.yearWrapped", ctx.year))).wFont(90, tracking: -3.6)
                }
                .frame(height: 92)
                Marquee(duration: 16, reversed: true) {
                    OutlinedText(text: marqueeText(L10n.string("marquee.fullTank")), size: 90, tracking: -3.6, stroke: .white, lineWidth: 2)
                }
                .frame(height: 92)
            }
            .foregroundColor(.white)
            .frame(width: 595)
            .opacity(0.18)
            .rotationEffect(.degrees(-9))
            .at(-110, 60)

            Appear(delay: 0.1, animation: .wSpring(0.9)) { on in
                card(stats)
                    .offset(y: on ? 0 : 80)
                    .rotationEffect(.degrees(on ? 0 : -6))
                    .scaleEffect(on ? 1 : 0.9)
                    .opacity(on ? 1 : 0)
            }
            .at(20, 124)

            VStack(spacing: 10) {
                Button(action: ctx.share) {
                    Label(L10n.string("summary.share"), systemImage: "square.and.arrow.up")
                        .wFont(15)
                        .foregroundColor(WColor.blue)
                        .frame(width: 335, height: 50)
                        .background(Capsule().fill(Color.white))
                }
                Button(action: ctx.replay) {
                    Text(L10n.string("summary.replay"))
                        .wFont(15)
                        .foregroundColor(.white)
                        .frame(width: 335, height: 50)
                        .overlay(Capsule().strokeBorder(Color.white, lineWidth: 1.5))
                }
            }
            .buttonStyle(PressableButtonStyle())
            .at(20, 640)
        }
    }

    private func card(_ stats: SummaryStats) -> some View {
        VStack(alignment: .leading, spacing: 0) {
            HStack {
                WrappedLogo(style: .white, height: 22)
                Spacer()
                Text(L10n.format("summary.tag", ctx.year))
                    .wFont(11, tracking: 1.54)
                    .foregroundColor(WColor.yellow)
            }
            WrappedFontsReader { fonts in
                highlighted(headline, emphasis: WColor.yellow, fonts: fonts, size: 26)
            }
            .wFont(26, tracking: -0.52, lineHeight: 28)
            .foregroundColor(.white)
            .fixedSize(horizontal: false, vertical: true)
            .padding(.top, 14)
            .padding(.bottom, 12)

            StatsGrid(stats: stats, spacing: 10, popDelay: 0.3) { stat, wide in
                StatCell(stat: stat, wide: wide)
            }
        }
        .padding(18)
        .frame(width: 335, alignment: .leading)
        .background(RoundedRectangle(cornerRadius: 26).fill(WColor.night))
        .shadow(color: .black.opacity(0.6), radius: 30, y: 30)
    }

    private var headline: String {
        if ctx.showsRank, let rank = ctx.data.rank {
            return L10n.format("summary.whoRank", ctx.data.user.firstName, ctx.format.number(rank.topPercent))
        }
        return L10n.format("summary.who", ctx.data.user.firstName, ctx.year)
    }
}

private struct StatCell: View {
    let stat: SummaryStat
    let wide: Bool

    var body: some View {
        Group {
            if wide {
                HStack {
                    label
                    Spacer()
                    Text(stat.value).wFont(34, tracking: -1.02, lineHeight: 36)
                }
            } else {
                VStack(alignment: .leading, spacing: 0) {
                    label
                    Text(stat.value)
                        .wFont(22, tracking: -0.66, lineHeight: 26)
                        .lineLimit(1)
                        .minimumScaleFactor(0.6)
                }
            }
        }
        .padding(.vertical, 16)
        .padding(.horizontal, 14)
        .frame(maxWidth: .infinity, alignment: .leading)
        .foregroundColor(stat.foreground)
        .background(RoundedRectangle(cornerRadius: 14).fill(stat.background))
    }

    private var label: some View {
        Text(stat.label.uppercased()).wFont(11, tracking: 0.88)
    }
}
