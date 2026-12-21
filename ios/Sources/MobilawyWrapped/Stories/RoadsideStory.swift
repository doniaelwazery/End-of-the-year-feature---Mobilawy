import SwiftUI

/// 9 · Roadside assistance: how many times Mobilawy came to the rescue.
struct RoadsideStory: View {
    let ctx: StoryContext

    var body: some View {
        let roadside = ctx.data.roadside ?? .init(requests: 0)
        let top = roadside.top ?? []

        StoryCanvas {
            cssLinear(180, [WColor.leaf, WColor.deepLeaf])
        } content: {
            StoryTitle(eyebrow: L10n.string("roadside.eyebrow"), title: L10n.string("roadside.title"), eyebrowColor: WColor.navy)
                .at(24, 118)

            ArtView(ArtData.towTruck)
                .frame(width: 96, height: 64)
                .posed { time in
                    let p = time.progress(0.3, 1)
                    return Pose(x: keyframes(p, Ease.out, [(0, 160), (0.7, -8), (1, 0)]), rotation: 6)
                }
                .at(258, 176)

            MegaText(text: ctx.format.number(roadside.requests), size: 240, tracking: -12, fill: .white,
                     stroke: WColor.navy, lineWidth: 3, maxWidth: 128)
                .frame(width: 130, height: 240, alignment: .leading)
                .pop(0.3)
                .at(24, 170)

            Text(L10n.plural("roadside.times", count: roadside.requests))
                .wFont(30, tracking: -0.6, lineHeight: 34)
                .foregroundColor(.white)
                .frame(width: 201, alignment: .leading)
                .fixedSize(horizontal: false, vertical: true)
                .rise(0.6)
                .at(150, 280)

            if let first = top.first {
                WhiteCard(
                    label: L10n.string("roadside.most"),
                    title: first.name,
                    caption: L10n.plural("roadside.share", count: roadside.requests, ctx.format.number(first.count), ctx.format.number(roadside.requests)),
                    labelColor: WColor.red
                )
                .rise(1)
                .at(24, 460)
            }

            if top.count > 1 {
                Chip(text: L10n.format("roadside.other", top[1].name, ctx.format.number(top[1].count)), background: WColor.navy, foreground: .white)
                    .pop(1.4, rotation: -3, duration: 0.6)
                    .at(38, 612)
            }
            if let completed = roadside.completed, completed > 0 {
                Chip(text: L10n.format("roadside.completed", ctx.format.number(completed), ctx.format.number(roadside.requests)),
                     background: Color(hex: 0xC8000A), foreground: .white)
                    .pop(1.55, rotation: 3, duration: 0.6)
                    .at(top.count > 1 ? 160 : 38, 623)
            }
        }
    }
}
