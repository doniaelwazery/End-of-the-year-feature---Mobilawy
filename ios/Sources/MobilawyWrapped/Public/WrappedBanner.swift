import SwiftUI

/// The entry card, "Your 2026 Wrap-up is here". It looks the same before and after the user plays.
///
/// 98pt tall on its own. In the Home carousel pass `height: 117`, so it lines up
/// with the KM reading card. Width follows the container.
public struct WrappedBanner: View {
    private let data: WrappedData
    private let height: CGFloat
    private let configuration: WrappedConfiguration
    private let action: () -> Void
    @State private var frame: CGRect?

    public init(data: WrappedData, height: CGFloat = 98, configuration: WrappedConfiguration = WrappedConfiguration(),
                action: @escaping () -> Void) {
        self.data = data
        self.height = height
        self.configuration = configuration
        self.action = action
    }

    public var body: some View {
        let year = String(data.year)
        Button {
            WrappedBannerFrame.last = frame
            action()
        } label: {
            ZStack(alignment: .topLeading) {
                cssLinear(120, [
                    .init(color: WColor.violet, location: 0),
                    .init(color: WColor.blue, location: 0.55),
                    .init(color: WColor.electric, location: 1)
                ])
                content(year)
            }
            .frame(height: height)
            .frame(maxWidth: .infinity)
            .clipShape(RoundedRectangle(cornerRadius: 12))
            .shadow(color: WColor.navy.opacity(0.35), radius: 8, y: 7)
            .background(ring)
        }
        .buttonStyle(PressableButtonStyle())
        .background(
            GeometryReader { geo in
                Color.clear
                    .onAppear { frame = geo.frame(in: .global) }
                    .onChange(of: geo.frame(in: .global)) { frame = $0 }
            }
        )
        .environment(\.wrappedFonts, configuration.fonts)
        .accessibilityLabel(L10n.format("banner.a11y", year))
    }

    private func content(_ year: String) -> some View {
        // A taller card spreads its extra space above the marquee, the text and the sticker.
        let extra = max(0, height - 98)
        return ZStack(alignment: .topLeading) {
            Marquee(duration: 18) {
                OutlinedText(text: L10n.format("banner.marquee", year) + "\u{00A0}", size: 34, tracking: -1.02,
                             stroke: .white.opacity(0.4), lineWidth: 1.2)
            }
            .frame(height: 38)
            .padding(.top, 2 + extra * 0.32)

            VStack(alignment: .leading, spacing: 3) {
                Text(L10n.format("banner.title", year))
                    .wFont(16, lineHeight: 20)
                    .foregroundColor(.white)
                Text(L10n.string("banner.cta"))
                    .wFont(12)
                    .foregroundColor(WColor.yellow)
            }
            .padding(.leading, 14)
            .padding(.trailing, 70)
            .padding(.top, 44 + extra * 0.74)
        }
        .frame(maxWidth: .infinity, alignment: .topLeading)
        .frame(height: height, alignment: .top)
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
            Sticker(kind: .mark)
                .frame(width: 44, height: 44)
                .shadow(color: .black.opacity(0.3), radius: 3, y: 4)
                .posed { Pose.float($0.phase(0, 3) ?? 0, rotation: 12) }
                .padding(.trailing, 14)
                .padding(.bottom, 10 + extra * 0.32)
        }
    }

    /// Pulsing yellow ring that invites the first tap.
    private var ring: some View {
        RoundedRectangle(cornerRadius: 16)
            .stroke(WColor.yellow, lineWidth: 2)
            .padding(-4)
            .posed { time in
                guard let phase = time.phase(1, 2.4) else { return Pose(opacity: 0) }
                let v = keyframes(phase, Ease.standard, [(0, 0), (0.7, 1), (1, 1)])
                return Pose(scale: 0.98 + 0.06 * v, opacity: 0.9 * (1 - v))
            }
    }
}

/// Where the banner was on the screen when it was tapped, so the opening grows from there.
/// Not a SwiftUI preference: those do not leave a NavigationStack or TabView.
enum WrappedBannerFrame {
    static var last: CGRect?
}
