import UIKit

/// Options for the Wrap-up experience. The defaults match the approved design.
public struct WrappedConfiguration {
    /// Font names registered by the host app. When a font cannot be loaded the
    /// system font is used, so the feature still works without EMprint.
    public var fonts: WrappedFonts

    /// The rank story ("Top 5%") only shows when `topPercent` is at or under this value.
    public var rankRevealThreshold: Int

    /// Turn both quizzes off without changing the backend.
    public var isQuizEnabled: Bool

    /// Analytics hook. Called on the main thread.
    public var onEvent: ((WrappedEvent) -> Void)?

    public init(
        fonts: WrappedFonts = WrappedFonts(),
        rankRevealThreshold: Int = 25,
        isQuizEnabled: Bool = true,
        onEvent: ((WrappedEvent) -> Void)? = nil
    ) {
        self.fonts = fonts
        self.rankRevealThreshold = rankRevealThreshold
        self.isQuizEnabled = isQuizEnabled
        self.onEvent = onEvent
    }
}

/// Events for analytics.
public enum WrappedEvent: Equatable {
    case opened(storyCount: Int)
    case storyViewed(WrappedStoryKind, index: Int)
    /// Sent once per quiz. Remember it to show the small `WrappedBanner`.
    case quizAnswered(WrappedStoryKind, correct: Bool)
    case shareTapped(from: WrappedStoryKind)
    /// `activity` is the iOS activity type raw value (e.g. Instagram's share extension), or nil if cancelled.
    case shareFinished(activity: String?, completed: Bool)
    case replayed
    case completed
    case closed(at: WrappedStoryKind)
}

public struct WrappedFonts: Sendable {
    public enum Weight: Sendable { case regular, semibold }

    /// PostScript names. The defaults are EMprint, the Mobilawy brand font.
    public var regularName: String?
    public var semiboldName: String?

    public init(regularName: String? = "EMprint-Regular", semiboldName: String? = "EMprint-Semibold") {
        self.regularName = regularName
        self.semiboldName = semiboldName
    }

    func uiFont(_ size: CGFloat, _ weight: Weight) -> UIFont {
        let name = weight == .semibold ? semiboldName : regularName
        if let name, let font = UIFont(name: name, size: size) { return font }
        return .systemFont(ofSize: size, weight: weight == .semibold ? .semibold : .regular)
    }
}
