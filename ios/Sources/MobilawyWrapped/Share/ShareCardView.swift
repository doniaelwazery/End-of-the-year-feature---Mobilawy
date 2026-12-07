import SwiftUI

/// The 9:16 image that gets shared (drawn at 360 × 640, exported at 3× = 1080 × 1920).
/// Static: no animation, nothing that ImageRenderer cannot draw.
struct ShareCardView: View {
    let data: WrappedData
    let format: WrappedFormatter
    let showsRank: Bool

    static let size = CGSize(width: 360, height: 640)

    var body: some View {
        let year = format.year(data.year)
        let stats = SummaryStats(data, format: format)

        ZStack(alignment: .topLeading) {
            cssLinear(160, [WColor.violet, WColor.blue, WColor.electric])

            VStack(alignment: .leading, spacing: 0) {
                ForEach(0..<4, id: \.self) { index in
                    let unit = index.isMultiple(of: 2)
                        ? L10n.format("marquee.yearWrapped", year)
                        : L10n.string("marquee.fullTank")
                    let line = marqueeText(unit, times: 3)
                    if index.isMultiple(of: 2) {
                        Text(line).wFont(86, tracking: -3.44).foregroundColor(.white).fixedSize().frame(height: 88)
                    } else {
                        OutlinedText(text: line, size: 86, tracking: -3.44, stroke: .white, lineWidth: 2).frame(height: 88)
                    }
                }
            }
            .frame(width: 760, alignment: .leading)
            .opacity(0.13)
            .rotationEffect(.degrees(-9))
            .at(-200, 150)

            WrappedLogo(style: .white, height: 22).at(24, 96)

            Text(L10n.format("summary.tag", year))
                .wFont(10, tracking: 1.4)
                .foregroundColor(WColor.yellow)
                .frame(width: 312, alignment: .trailing)
                .at(24, 102)

            Text(L10n.format("share.headline", data.user.firstName, year))
                .wFont(30, tracking: -0.6, lineHeight: 32)
                .foregroundColor(.white)
                .frame(width: showsRank ? 200 : 312, alignment: .leading)
                .fixedSize(horizontal: false, vertical: true)
                .at(24, 136)

            if showsRank, let rank = data.rank {
                ZStack {
                    Sticker(kind: .star, color: WColor.red)
                    VStack(spacing: 0) {
                        Text(L10n.string("rank.top")).wFont(10, tracking: 1.2)
                        Text(L10n.format("rank.value", format.number(rank.topPercent))).wFont(34, tracking: -1.36, lineHeight: 32)
                    }
                    .foregroundColor(.white)
                }
                .frame(width: 104, height: 104)
                .rotationEffect(.degrees(-10))
                .at(232, 134)
            }

            StatsGrid(stats: stats, spacing: 8, popDelay: nil) { stat, wide in
                VStack(alignment: .leading, spacing: 0) {
                    Text(stat.label.uppercased()).wFont(11, tracking: 0.88)
                    Text(stat.value).wFont(22, tracking: -0.66, lineHeight: 26).lineLimit(1).minimumScaleFactor(0.6)
                }
                .padding(.vertical, 10)
                .padding(.horizontal, 14)
                .frame(maxWidth: .infinity, alignment: .leading)
                .foregroundColor(stat.foreground)
                .background(RoundedRectangle(cornerRadius: 14).fill(stat.background))
            }
            .frame(width: 312)
            .at(24, 240)

            Text(L10n.format("share.footer", year))
                .wFont(12)
                .foregroundColor(.white.opacity(0.8))
                .multilineTextAlignment(.center)
                .frame(width: 312)
                .at(24, 560)
        }
        .frame(width: Self.size.width, height: Self.size.height, alignment: .topLeading)
        .clipped()
    }
}
