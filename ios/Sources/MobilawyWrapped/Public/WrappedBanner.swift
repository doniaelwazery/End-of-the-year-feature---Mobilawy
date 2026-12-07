import SwiftUI

/// The Home-screen entry card ("Your 2026 Wrapped is here").
/// Place it on Home and open `WrappedView` from `action`.
///
/// Height is fixed at 98pt; width follows the container (335pt in the design).
public struct WrappedBanner: View {
    private let year: Int
    private let fonts: WrappedFonts
    private let action: () -> Void

    @State private var ringPulse = false
    @Environment(\.accessibilityReduceMotion) private var reduceMotion

    public init(year: Int, fonts: WrappedFonts = WrappedFonts(), action: @escaping () -> Void) {
        self.year = year
        self.fonts = fonts
        self.action = action
    }

    public var body: some View {
        let yearText = String(year)
        Button(action: action) {
            ZStack(alignment: .topLeading) {
                cssLinear(120, [
                    .init(color: WColor.violet, location: 0),
                    .init(color: WColor.blue, location: 0.55),
                    .init(color: WColor.electric, location: 1)
                ])

                Marquee(duration: 12) {
                    OutlinedText(text: L10n.format("banner.marquee", yearText) + "\u{00A0}", size: 34, tracking: -1.02,
                                 stroke: .white.opacity(0.4), lineWidth: 1.2)
                }
                .frame(height: 38)
                .padding(.top, 2)

                VStack(alignment: .leading, spacing: 3) {
                    Text(L10n.format("banner.title", yearText))
                        .wFont(16, lineHeight: 20)
                        .foregroundColor(.white)
                    Text(L10n.string("banner.cta"))
                        .wFont(12)
                        .foregroundColor(WColor.yellow)
                }
                .padding(.leading, 14)
                .padding(.trailing, 70)
                .padding(.top, 44)
            }
            .frame(height: 98)
            .frame(maxWidth: .infinity)
            .overlay(alignment: .topTrailing) {
                Text(L10n.string("banner.new"))
                    .wFont(10)
                    .foregroundColor(WColor.navy)
                    .padding(.horizontal, 8)
                    .padding(.vertical, 2)
                    .background(RoundedRectangle(cornerRadius: 8).fill(WColor.yellow))
                    .padding(.top, 9)
                    .padding(.trailing, 10)
            }
            .overlay(alignment: .bottomTrailing) {
                Sticker(kind: .coin)
                    .frame(width: 44, height: 44)
                    .sticker(0, rotation: 12)
                    .padding(.trailing, 14)
                    .padding(.bottom, 10)
            }
            .clipShape(RoundedRectangle(cornerRadius: 12))
            .shadow(color: WColor.navy.opacity(0.6), radius: 9, y: 8)
            .background(
                RoundedRectangle(cornerRadius: 16)
                    .stroke(WColor.yellow, lineWidth: 2)
                    .padding(-4)
                    .scaleEffect(ringPulse ? 1.04 : 0.98)
                    .opacity(ringPulse ? 0 : 0.9)
            )
        }
        .buttonStyle(PressableButtonStyle())
        .environment(\.wrappedFonts, fonts)
        .accessibilityLabel(L10n.format("banner.a11y", yearText))
        .onAppear {
            guard !reduceMotion else { return }
            withAnimation(.easeOut(duration: 2.4).repeatForever(autoreverses: false).delay(1)) { ringPulse = true }
        }
    }
}
