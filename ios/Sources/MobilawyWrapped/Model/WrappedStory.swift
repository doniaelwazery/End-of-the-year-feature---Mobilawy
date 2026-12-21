import Foundation

/// The stories that can appear, in playback order.
public enum WrappedStoryKind: String, CaseIterable, Sendable {
    case intro, time, car, fuelQuiz, fuel, oilQuiz, oil, kilometres, roadside, loyalty, suspense, rank, summary, newYear

    /// Auto-advance time. `nil` means the story waits for the user
    /// (quizzes need an answer, the last two have buttons).
    public var defaultDuration: TimeInterval? {
        switch self {
        case .intro: return 6.5
        case .time, .fuel, .rank: return 7
        case .oil: return 6.8
        case .car, .kilometres, .roadside, .loyalty: return 7.5
        case .suspense: return 4.2
        case .fuelQuiz, .oilQuiz, .summary, .newYear: return nil
        }
    }

    var isQuiz: Bool { self == .fuelQuiz || self == .oilQuiz }

    /// Light backgrounds use navy chrome instead of white.
    var usesDarkInk: Bool { self == .oil || self == .rank }

    /// "Share this story" shows on time, car, fuel, oil, kilometres, roadside, loyalty and Top X% only.
    var showsSharePill: Bool {
        switch self {
        case .time, .car, .fuel, .oil, .kilometres, .roadside, .loyalty, .rank: return true
        default: return false
        }
    }
}

/// Decides which stories a user sees, from their data.
enum StoryBuilder {
    static func stories(for data: WrappedData, configuration: WrappedConfiguration) -> [WrappedStoryKind] {
        var kinds: [WrappedStoryKind] = [.intro]

        if let since = data.user.memberSince, since.year <= data.year {
            kinds.append(.time)
        }
        if data.car != nil {
            kinds.append(.car)
        }
        if let fuel = data.fuel, fuel.fills > 0 {
            if configuration.isQuizEnabled { kinds.append(.fuelQuiz) }
            kinds.append(.fuel)
        }
        if let oil = data.oil, oil.changes > 0 {
            if configuration.isQuizEnabled { kinds.append(.oilQuiz) }
            kinds.append(.oil)
        }
        if let odometer = data.odometer, odometer.km > 0 {
            kinds.append(.kilometres)
        }
        if let roadside = data.roadside, roadside.requests > 0 {
            kinds.append(.roadside)
        }
        if let loyalty = data.loyalty, loyalty.pointsEarned > 0, loyalty.cashback > 0 {
            kinds.append(.loyalty)
        }
        if showsRank(data, configuration: configuration) {
            kinds.append(contentsOf: [.suspense, .rank])
        }
        kinds.append(contentsOf: [.summary, .newYear])
        return kinds
    }

    /// The rank is a brag, so it only shows when it is a good one.
    static func showsRank(_ data: WrappedData, configuration: WrappedConfiguration) -> Bool {
        guard let rank = data.rank else { return false }
        return rank.topPercent >= 1 && rank.topPercent <= configuration.rankRevealThreshold
    }
}
