import SwiftUI

/// 13 · Summary: the year on one screen, plus "Share My Wrap-up" and "Watch Again".
struct SummaryStory: View {
    let ctx: StoryContext

    var body: some View {
        StoryCanvas {
            SummaryStory.background
        } content: {
            SummaryHeader(data: ctx.data, format: ctx.format, showsRank: ctx.showsRank, isAnimated: true)
                .frame(width: 375)
                .at(0, 140)

            SummaryGrid(tiles: SummaryTile.make(ctx.data, format: ctx.format), spacing: 12, isAnimated: true)
                .at(24, 353)

            Text(L10n.format("summary.tagline", ctx.nextYear))
                .wFont(14, lineHeight: 17)
                .foregroundColor(.white)
                .frame(width: 375)
                .rise(1)
                .at(0, 608)

            VStack(spacing: 10) {
                StoryButton(title: L10n.string("summary.share"), action: ctx.share)
                StoryButton(title: L10n.string("summary.replay"), filled: false, action: ctx.replay)
            }
            .at(20, 650)
        }
    }

    static var background: LinearGradient {
        cssLinear(180, [Color(hex: 0x0A2A6B), WColor.navy])
    }
}

/// "Karim · 2026 Wrap-up / You're in the top / 5% / of Mobilawy drivers in 2026".
/// Without a rank to show: "Your 2026 on the road".
struct SummaryHeader: View {
    let data: WrappedData
    let format: WrappedFormatter
    let showsRank: Bool
    let isAnimated: Bool

    var body: some View {
        let year = format.year(data.year)
        VStack(spacing: 0) {
            Text(L10n.format("summary.who", data.user.firstName, year))
                .wFont(13, lineHeight: 16)
                .rise(0, if: isAnimated)

            if showsRank, let rank = data.rank {
                Text(L10n.string("summary.top"))
                    .wFont(26, tracking: -0.52, lineHeight: 32)
                    .padding(.top, 10)
                    .rise(0.1, if: isAnimated)
                Text(L10n.format("rank.value", format.number(rank.topPercent)))
                    .wFont(96, lineHeight: 100)
                    .foregroundColor(WColor.yellow)
                    .padding(.top, 4)
                    .pop(0.25, if: isAnimated)
                Text(L10n.format("rank.caption", year))
                    .wFont(14, .regular, lineHeight: 17)
                    .padding(.top, 6)
                    .rise(0.4, if: isAnimated)
            } else {
                Text(L10n.format("summary.noRank", year))
                    .wFont(44, tracking: -0.88, lineHeight: 50)
                    .foregroundColor(WColor.yellow)
                    .multilineTextAlignment(.center)
                    .frame(width: 300)
                    .fixedSize(horizontal: false, vertical: true)
                    .padding(.top, 26)
                    .pop(0.25, if: isAnimated)
            }
        }
        .foregroundColor(.white)
    }
}

/// One coloured box. Boxes whose value is missing or zero are not made.
struct SummaryTile: Identifiable, Equatable {
    let id: String
    let label: String
    let value: String
    let background: Color
    let foreground: Color

    static func make(_ data: WrappedData, format: WrappedFormatter) -> [SummaryTile] {
        var tiles: [SummaryTile] = []
        if let changes = data.oil?.changes, changes > 0 {
            tiles.append(SummaryTile(id: "oil", label: L10n.string("summary.oil"), value: format.number(changes),
                                     background: WColor.yellow, foreground: WColor.navy))
        }
        if let fuel = data.fuel, fuel.fills > 0 {
            let grade = fuel.grade ?? ""
            let label = grade.isEmpty ? L10n.string("fuel.fillsNoGrade") : L10n.format("fuel.fills", grade)
            tiles.append(SummaryTile(id: "fuel", label: label.prefix(1).uppercased() + label.dropFirst(), value: format.number(fuel.fills),
                                     background: WColor.orange, foreground: .white))
        }
        if let points = data.loyalty?.pointsEarned, points > 0 {
            tiles.append(SummaryTile(id: "points", label: L10n.string("summary.points"), value: format.number(points),
                                     background: WColor.electric, foreground: .white))
        }
        if let km = data.odometer?.km, km > 0 {
            tiles.append(SummaryTile(id: "km", label: L10n.string("summary.km"), value: format.number(km),
                                     background: WColor.green, foreground: .white))
        }
        return tiles
    }
}

/// Up to 2 × 2 boxes. They stay in place when one is missing.
struct SummaryGrid: View {
    let tiles: [SummaryTile]
    let spacing: CGFloat
    let isAnimated: Bool

    var body: some View {
        ZStack(alignment: .topLeading) {
            ForEach(Array(tiles.enumerated()), id: \.element.id) { index, tile in
                box(tile)
                    .pop(0.5 + 0.1 * Double(index), duration: 0.6, if: isAnimated)
                    .at(CGFloat(index % 2) * (158 + spacing), CGFloat(index / 2) * (92 + spacing))
            }
        }
        .frame(width: 316 + spacing, height: 184 + spacing, alignment: .topLeading)
    }

    private func box(_ tile: SummaryTile) -> some View {
        VStack(alignment: .leading, spacing: 14) {
            Text(tile.label).wFont(13, lineHeight: 16)
            Text(tile.value).wFont(30, tracking: -0.6, lineHeight: 37)
        }
        .lineLimit(1)
        .minimumScaleFactor(0.6)
        .padding(.horizontal, 16)
        .padding(.vertical, 14)
        .frame(width: 158, height: 92, alignment: .topLeading)
        .foregroundColor(tile.foreground)
        .background(RoundedRectangle(cornerRadius: 16).fill(tile.background))
        .accessibilityElement(children: .combine)
    }
}

private extension View {
    /// The share image uses the same views without animation.
    @ViewBuilder
    func rise(_ delay: Double, if isAnimated: Bool) -> some View {
        if isAnimated { rise(delay) } else { self }
    }

    @ViewBuilder
    func pop(_ delay: Double, duration: Double = 0.8, if isAnimated: Bool) -> some View {
        if isAnimated { pop(delay, duration: duration) } else { self }
    }
}
