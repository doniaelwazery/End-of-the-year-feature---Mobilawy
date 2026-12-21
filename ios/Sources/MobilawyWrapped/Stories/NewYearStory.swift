import SwiftUI

/// 14 · Happy 2027: fireworks, the new year echoed three times and a random wish in English and Arabic.
struct NewYearStory: View {
    let ctx: StoryContext
    @State private var wish: WrappedData.Wish

    init(ctx: StoryContext) {
        self.ctx = ctx
        _wish = State(initialValue: Self.wishes(ctx).randomElement() ?? .init(en: ""))
    }

    var body: some View {
        StoryCanvas {
            cssLinear(180, [WColor.electric, WColor.violet])
        } content: {
            FireworksView().frame(width: 375, height: 812)

            EchoNumber(text: ctx.nextYear).at(0, 120)

            Text(L10n.format("newYear.title", ctx.nextYear))
                .wFont(34, tracking: -0.68, lineHeight: 40)
                .foregroundColor(.white)
                .frame(width: 327, alignment: .leading)
                .rise(0.5)
                .at(24, 466)

            VStack(alignment: .leading, spacing: 10) {
                Text(wish.en)
                    .wFont(17, lineHeight: 24)
                    .foregroundColor(WColor.navy)
                    .frame(maxWidth: .infinity, alignment: .leading)
                if let arabic = wish.ar, !arabic.isEmpty {
                    Text(arabic)
                        .font(.system(size: 16, weight: .bold))
                        .lineSpacing(6)
                        .foregroundColor(WColor.blue)
                        .frame(maxWidth: .infinity, alignment: .leading)
                        .environment(\.layoutDirection, .rightToLeft)
                        .environment(\.locale, Locale(identifier: "ar"))
                }
            }
            .padding(.horizontal, 20)
            .padding(.vertical, 18)
            .frame(width: 327)
            .fixedSize(horizontal: false, vertical: true)
            .background(RoundedRectangle(cornerRadius: 20).fill(Color.white))
            .shadow(color: .black.opacity(0.22), radius: 10, y: 14)
            .accessibilityElement(children: .combine)
            .pop(0.6, rotation: -1.5)
            .at(24, 520)

            StoryButton(title: L10n.string("newYear.share"), height: 48, fontSize: 16, action: ctx.share)
                .at(20, 718)
        }
    }

    /// The backend's wishes, or the four built-in ones.
    static func wishes(_ ctx: StoryContext) -> [WrappedData.Wish] {
        if let wishes = ctx.data.wishes, !wishes.isEmpty { return wishes }
        let arabicYear = ctx.format.arabicYear(ctx.data.year + 1)
        return (1...4).map { index in
            WrappedData.Wish(
                en: L10n.format("wish.\(index).en", ctx.nextYear),
                ar: L10n.format("wish.\(index).ar", arabicYear)
            )
        }
    }
}
