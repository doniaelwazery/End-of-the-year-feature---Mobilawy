import SwiftUI

/// The 9:16 image that gets shared (drawn at 360 × 640, exported at 3× = 1080 × 1920).
/// Same content as the summary story. Static, and never shows money.
struct ShareCardView: View {
    let data: WrappedData
    let format: WrappedFormatter
    let showsRank: Bool

    static let size = CGSize(width: 360, height: 640)

    var body: some View {
        let year = format.year(data.year)

        ZStack(alignment: .topLeading) {
            SummaryStory.background

            HStack {
                WrappedLogo(style: .white, height: 22)
                Spacer()
                Text(L10n.format("tag", year))
                    .wFont(9)
                    .foregroundColor(.white)
                    .padding(.horizontal, 8)
                    .frame(height: 18)
                    .overlay(Capsule().strokeBorder(Color.white, lineWidth: 1))
            }
            .frame(width: 312)
            .at(24, 44)

            SummaryHeader(data: data, format: format, showsRank: showsRank, isAnimated: false)
                .frame(width: 360)
                .at(0, 104)

            SummaryGrid(tiles: SummaryTile.make(data, format: format), spacing: 10, isAnimated: false)
                .at(17, 312)

            Text(L10n.format("summary.tagline", format.year(data.year + 1)))
                .wFont(14, lineHeight: 17)
                .foregroundColor(.white)
                .frame(width: 360)
                .at(0, 530)

            Text(L10n.format("share.footer", year))
                .wFont(11)
                .foregroundColor(.white.opacity(0.7))
                .multilineTextAlignment(.center)
                .frame(width: 312)
                .at(24, 588)
        }
        .frame(width: Self.size.width, height: Self.size.height, alignment: .topLeading)
        .clipped()
    }
}
