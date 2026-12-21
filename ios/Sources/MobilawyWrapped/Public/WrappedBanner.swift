import SwiftUI

/// The Home-screen entry card.
///
/// - Before the user plays: 98pt tall, "Your 2026 Wrap-up is here".
/// - After a quiz answer: pass `isAnswered: true` and it shrinks to a 56pt row
///   with the user's numbers and "Watch again".
///
/// Width follows the container (335pt in the design).
public struct WrappedBanner: View {
    private let data: WrappedData
    private let isAnswered: Bool
    private let configuration: WrappedConfiguration
    private let action: () -> Void
    @State private var frame: CGRect?

    public init(data: WrappedData, isAnswered: Bool = false, configuration: WrappedConfiguration = WrappedConfiguration(),
                action: @escaping () -> Void) {
        self.data = data
        self.isAnswered = isAnswered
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
                full(year)
                    .opacity(isAnswered ? 0 : 1)
                    .animation(.easeInOut(duration: 0.3), value: isAnswered)
                mini(year)
                    .opacity(isAnswered ? 1 : 0)
                    .animation(.easeInOut(duration: 0.3).delay(isAnswered ? 0.15 : 0), value: isAnswered)
            }
            .frame(height: isAnswered ? 56 : 98, alignment: .top)
            .frame(maxWidth: .infinity)
            .clipShape(RoundedRectangle(cornerRadius: 12))
            .shadow(color: WColor.navy.opacity(0.35), radius: 8, y: 7)
            .background(ring)
            .animation(.timingCurve(0.22, 1, 0.36, 1, duration: 0.45), value: isAnswered)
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
        .accessibilityLabel(L10n.format(isAnswered ? "banner.mini.a11y" : "banner.a11y", year))
    }

    private func full(_ year: String) -> some View {
        ZStack(alignment: .topLeading) {
            Marquee(duration: 12) {
                OutlinedText(text: L10n.format("banner.marquee", year) + "\u{00A0}", size: 34, tracking: -1.02,
                             stroke: .white.opacity(0.4), lineWidth: 1.2)
            }
            .frame(height: 38)
            .padding(.top, 2)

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
            .padding(.top, 44)
        }
        .frame(maxWidth: .infinity, alignment: .topLeading)
        .frame(height: 98, alignment: .top)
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
                .padding(.bottom, 10)
        }
    }

    private func mini(_ year: String) -> some View {
        HStack(spacing: 12) {
            Sticker(kind: .mark).frame(width: 32, height: 32)
            VStack(alignment: .leading, spacing: 0) {
                Text(L10n.format("banner.mini.title", year))
                    .wFont(14, lineHeight: 18)
                    .foregroundColor(.white)
                Text(miniSubtitle)
                    .wFont(12, .regular, lineHeight: 16)
                    .foregroundColor(.white.opacity(0.75))
            }
            .lineLimit(1)
            Spacer(minLength: 0)
            Text(L10n.string("banner.mini.cta"))
                .wFont(12)
                .foregroundColor(WColor.yellow)
                .fixedSize()
        }
        .padding(.horizontal, 14)
        .frame(height: 56)
    }

    /// "180 Super 95 fills · Top 5%", with only the parts the user has.
    private var miniSubtitle: String {
        let format = WrappedFormatter(currency: data.currency)
        var parts: [String] = []
        if let fuel = data.fuel, fuel.fills > 0 {
            let grade = fuel.grade ?? ""
            let unit = grade.isEmpty ? L10n.string("fuel.fillsNoGrade") : L10n.format("fuel.fills", grade)
            parts.append("\(format.number(fuel.fills)) \(unit)")
        }
        if let rank = data.rank, StoryBuilder.showsRank(data, configuration: configuration) {
            parts.append(L10n.format("banner.mini.top", format.number(rank.topPercent)))
        }
        return parts.joined(separator: " · ")
    }

    /// Pulsing yellow ring that invites the first tap.
    @ViewBuilder
    private var ring: some View {
        if !isAnswered {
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
}

/// Where the banner was on the screen when it was tapped, so the opening grows from there.
/// Not a SwiftUI preference: those do not leave a NavigationStack or TabView.
enum WrappedBannerFrame {
    static var last: CGRect?
}
