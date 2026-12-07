import SwiftUI

/// 1 · Intro: tilted scrolling marquee rows, stickers, greeting and "Start the ride".
struct IntroStory: View {
    let ctx: StoryContext

    var body: some View {
        StoryCanvas {
            cssLinear(160, [WColor.electric, WColor.blue, WColor.violet])
        } content: {
            Appear(animation: .wOut(1)) { on in
                VStack(spacing: 0) {
                    row(L10n.format("marquee.wrapped", ctx.year), duration: 16, reversed: false, outline: nil)
                    row(L10n.string("marquee.fullTank"), duration: 12, reversed: true, outline: WColor.yellow)
                    row(L10n.string("marquee.brand"), duration: 18, reversed: false, outline: nil)
                    row(L10n.string("marquee.onTheRoad"), duration: 14, reversed: true, outline: WColor.white)
                }
                .frame(width: 595, height: 304, alignment: .topLeading)
                .scaleEffect(on ? 1 : 1.4)
                .opacity(on ? 1 : 0)
                .rotationEffect(.degrees(-9))
            }
            .at(-110, 108)

            Sticker(kind: .drop).frame(width: 64, height: 64).sticker(0.6, rotation: -14).at(22, 404)
            Sticker(kind: .coin).frame(width: 58, height: 58).sticker(0.75, rotation: 12).at(294, 408)
            Sticker(kind: .ticket, color: WColor.red).frame(width: 80, height: 80).sticker(0.9, rotation: -8).at(270, 110)

            VStack(alignment: .leading, spacing: 10) {
                Text(L10n.format("intro.title", ctx.data.user.firstName, ctx.year))
                    .wFont(34, tracking: -0.68, lineHeight: 38)
                    .rise(0.5)
                Text(L10n.string("intro.body"))
                    .wFont(15, .regular, lineHeight: 21)
                    .rise(0.7)
            }
            .foregroundColor(.white)
            .frame(width: 327, alignment: .leading)
            .fixedSize(horizontal: false, vertical: true)
            .at(24, 492)

            Button(action: ctx.next) {
                Text(L10n.string("intro.cta"))
                    .wFont(16)
                    .foregroundColor(WColor.blue)
                    .frame(width: 327, height: 52)
                    .background(Capsule().fill(Color.white))
                    .shadow(color: .black.opacity(0.35), radius: 12, y: 10)
            }
            .buttonStyle(PressableButtonStyle())
            .rise(1)
            .at(24, 690)
        }
    }

    private func row(_ word: String, duration: Double, reversed: Bool, outline: Color?) -> some View {
        Marquee(duration: duration, reversed: reversed) {
            if let outline {
                OutlinedText(text: marqueeText(word), size: 72, tracking: -2.88, stroke: outline, lineWidth: 2)
            } else {
                Text(marqueeText(word))
                    .wFont(72, tracking: -2.88)
                    .foregroundColor(.white)
            }
        }
        .frame(height: 76)
    }
}
