import SwiftUI

/// 2 · Time on Mobilawy: "With Mobilawy since March 2023", or "You joined this year".
struct TimeStory: View {
    let ctx: StoryContext

    var body: some View {
        let since = ctx.data.user.memberSince ?? .init(year: ctx.data.year, month: 1)
        let years = ctx.data.year - since.year
        let joinedThisYear = years <= 0

        StoryCanvas {
            cssLinear(180, [WColor.red, WColor.darkRed])
        } content: {
            StoryTitle(
                eyebrow: L10n.string("time.eyebrow"),
                title: L10n.string(joinedThisYear ? "time.joined" : "time.since"),
                eyebrowColor: Color(hex: 0xFFF3D9)
            )
            .at(24, 118)

            CountUp(value: since.year, duration: 0.9) { value in
                MegaText(text: ctx.format.year(value), size: 150, tracking: -7.5, fill: WColor.yellow, maxWidth: 330)
            }
            .frame(width: 318, height: 150, alignment: .leading)
            .pop(0.3)
            .at(24, 261)

            Text(ctx.format.month(since.month))
                .wFont(56, tracking: -1.68, lineHeight: 60)
                .foregroundColor(.white)
                .rise(0.6)
                .at(24, 197)

            WhiteCard(
                label: L10n.string(joinedThisYear ? "time.welcome" : "time.makes"),
                title: joinedThisYear
                    ? L10n.string("time.firstYear")
                    : L10n.plural("time.years", count: years, ctx.format.number(years))
            )
            .rise(1)
            .at(24, 470)

            // Above the white card.
            Sticker(kind: .mark)
                .frame(width: 84, height: 84)
                .shadow(color: .black.opacity(0.25), radius: 6, y: 8)
                .sticker(0.9, rotation: 0)
                .at(276, 420)

            Text(L10n.string(joinedThisYear ? "time.footJoined" : "time.foot"))
                .wFont(15, .regular, lineHeight: 21)
                .foregroundColor(.white)
                .frame(width: 327, alignment: .leading)
                .fixedSize(horizontal: false, vertical: true)
                .rise(1.2)
                .at(24, 598)
        }
    }
}
