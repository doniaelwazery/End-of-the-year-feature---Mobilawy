import Foundation

/// The stories that can appear, in playback order.
public enum WrappedStoryKind: String, CaseIterable, Sendable {
    case intro, quiz, fuel, oil, services, loyalty, tier, offers, suspense, rank, summary

    /// Auto-advance time. `nil` means the story waits for the user
    /// (quiz needs an answer, summary is the last card).
    public var defaultDuration: TimeInterval? {
        switch self {
        case .intro: return 6.5
        case .quiz, .summary: return nil
        case .fuel, .rank: return 7
        case .suspense: return 4.2
        case .oil, .services, .loyalty, .tier, .offers: return 7.5
        }
    }

    /// Light backgrounds use navy chrome instead of white.
    var usesDarkInk: Bool { self == .quiz || self == .rank }

    /// The "Share this story" pill is hidden on the intro, quiz and summary.
    var showsSharePill: Bool { !(self == .intro || self == .quiz || self == .summary) }
}

/// Decides which stories a user sees, from their data.
enum StoryBuilder {
    static func stories(for data: WrappedData, configuration: WrappedConfiguration) -> [WrappedStoryKind] {
        var kinds: [WrappedStoryKind] = [.intro]

        if let fuel = data.fuel, fuel.litres > 0 {
            if configuration.isQuizEnabled { kinds.append(.quiz) }
            kinds.append(.fuel)
        }
        if let oil = data.oil, oil.changes > 0 {
            kinds.append(.oil)
        }
        if let services = data.services, services.visits > 0, !services.top.isEmpty {
            kinds.append(.services)
        }
        if let loyalty = data.loyalty, loyalty.pointsEarned + loyalty.coins + loyalty.cashback > 0 {
            kinds.append(.loyalty)
        }
        if data.tier != nil {
            kinds.append(.tier)
        }
        if let offers = data.offers, offers.redeemed > 0 {
            kinds.append(.offers)
        }
        if showsRank(data, configuration: configuration) {
            kinds.append(contentsOf: [.suspense, .rank])
        }
        kinds.append(.summary)
        return kinds
    }

    /// The rank is a brag, so it only shows when it is a good one.
    static func showsRank(_ data: WrappedData, configuration: WrappedConfiguration) -> Bool {
        guard let rank = data.rank else { return false }
        return rank.topPercent >= 1 && rank.topPercent <= configuration.rankRevealThreshold
    }
}
