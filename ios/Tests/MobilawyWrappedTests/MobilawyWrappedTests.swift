import XCTest
@testable import MobilawyWrapped

final class DecodingTests: XCTestCase {
    func testFullFixtureDecodesAndMatchesSample() throws {
        let data = try WrappedData.decode(from: fixture("wrapped_full"))
        XCTAssertEqual(data, WrappedData.sample)
    }

    func testMinimalFixtureDecodesWithMissingSections() throws {
        let data = try WrappedData.decode(from: fixture("wrapped_minimal"))
        XCTAssertEqual(data, WrappedData.sampleMinimal)
        XCTAssertNil(data.oil)
        XCTAssertNil(data.offers)
        XCTAssertNil(data.tier?.next)
    }

    func testUnknownFieldsAreIgnored() throws {
        let json = #"{"year":2026,"currency":"EGP","user":{"firstName":"A"},"somethingNew":{"x":1}}"#
        XCTAssertNoThrow(try WrappedData.decode(from: Data(json.utf8)))
    }

    private func fixture(_ name: String) throws -> Data {
        let url = try XCTUnwrap(Bundle.module.url(forResource: name, withExtension: "json", subdirectory: "Fixtures"))
        return try Data(contentsOf: url)
    }
}

final class StoryBuilderTests: XCTestCase {
    private let config = WrappedConfiguration()

    func testHeavyUserSeesEveryStoryInOrder() {
        XCTAssertEqual(StoryBuilder.stories(for: .sample, configuration: config), WrappedStoryKind.allCases)
    }

    func testLightUserOnlySeesStoriesWithData() {
        XCTAssertEqual(StoryBuilder.stories(for: .sampleMinimal, configuration: config),
                       [.intro, .quiz, .fuel, .tier, .summary])
    }

    func testRankIsHiddenAboveThreshold() {
        var data = WrappedData.sample
        data.rank = .init(topPercent: 40)
        XCTAssertFalse(StoryBuilder.stories(for: data, configuration: config).contains(.rank))
        XCTAssertTrue(StoryBuilder.stories(for: data, configuration: WrappedConfiguration(rankRevealThreshold: 50)).contains(.rank))
    }

    func testQuizCanBeTurnedOff() {
        let kinds = StoryBuilder.stories(for: .sample, configuration: WrappedConfiguration(isQuizEnabled: false))
        XCTAssertFalse(kinds.contains(.quiz))
        XCTAssertTrue(kinds.contains(.fuel))
    }

    func testEmptySectionsAreSkipped() {
        var data = WrappedData.sample
        data.oil = .init(changes: 0)
        data.services = .init(visits: 3, top: [])
        data.offers = .init(redeemed: 0)
        let kinds = StoryBuilder.stories(for: data, configuration: config)
        XCTAssertFalse(kinds.contains(.oil))
        XCTAssertFalse(kinds.contains(.services))
        XCTAssertFalse(kinds.contains(.offers))
    }

    func testNewUserStillGetsIntroAndSummary() {
        let data = WrappedData(year: 2026, currency: "EGP", user: .init(firstName: "New"))
        XCTAssertEqual(StoryBuilder.stories(for: data, configuration: config), [.intro, .summary])
    }
}

final class QuizBuilderTests: XCTestCase {
    func testAlwaysThreeDistinctPositiveOptionsWithOneCorrect() {
        for litres in [1, 2, 7, 12, 25, 85, 99, 100, 640, 1320, 2050, 9999, 15000] {
            let options = QuizBuilder.options(for: .init(litres: litres))
            XCTAssertEqual(options.count, 3, "litres \(litres)")
            XCTAssertEqual(Set(options.map(\.litres)).count, 3, "litres \(litres)")
            XCTAssertTrue(options.allSatisfy { $0.litres > 0 }, "litres \(litres)")
            XCTAssertEqual(options.filter(\.isCorrect).map(\.litres), [litres], "litres \(litres)")
            XCTAssertEqual(options.map(\.litres), options.map(\.litres).sorted(), "litres \(litres)")
        }
    }

    func testCorrectAnswerPositionVaries() {
        let positions = Set([1320, 1450, 1560].map { litres in
            QuizBuilder.options(for: .init(litres: litres)).firstIndex { $0.isCorrect }
        })
        XCTAssertGreaterThan(positions.count, 1)
    }

    func testBackendOptionsAreUsedWhenValid() {
        let options = QuizBuilder.options(for: .init(litres: 500, quizOptions: [300, 500, 900]))
        XCTAssertEqual(options.map(\.litres), [300, 500, 900])
    }

    func testInvalidBackendOptionsFallBack() {
        let options = QuizBuilder.options(for: .init(litres: 500, quizOptions: [300, 900]))
        XCTAssertTrue(options.contains { $0.litres == 500 && $0.isCorrect })
    }
}

final class TierProgressTests: XCTestCase {
    func testProgressTowardsNextTier() {
        let state = TierProgress(WrappedData.sample.tier!)
        XCTAssertEqual(state.mode, .progress(remaining: 25))
        XCTAssertEqual(state.fraction, 0.75, accuracy: 0.001)
    }

    func testTopTier() {
        let state = TierProgress(.init(current: .init(code: "platinum", name: "Platinum")))
        XCTAssertEqual(state.mode, .topTier)
        XCTAssertEqual(state.fraction, 1)
    }

    func testProgressIsClamped() {
        let state = TierProgress(.init(current: .init(code: "gold", name: "Gold"), next: .init(code: "platinum", name: "Platinum"), progress: 140, target: 100))
        XCTAssertEqual(state.mode, .progress(remaining: 0))
        XCTAssertEqual(state.fraction, 1)
    }

    func testMissingNumbersDoNotInventProgress() {
        let state = TierProgress(.init(current: .init(code: "gold", name: "Gold"), next: .init(code: "platinum", name: "Platinum")))
        XCTAssertEqual(state.mode, .unknown)
        XCTAssertFalse(state.showsBar)
    }
}

final class OfferFanTests: XCTestCase {
    func testFavoriteIsMostUsedAndDrawnLast() {
        let fan = OfferFan(WrappedData.sample.offers!.top)
        XCTAssertEqual(fan.favorite?.title, "Car wash")
        XCTAssertEqual(fan.tickets.last?.offer.title, "Car wash")
        XCTAssertTrue(fan.tickets.last?.isFavorite ?? false)
        XCTAssertEqual(fan.tickets.map(\.rotation), [-13, 0, 13])
    }

    func testAtMostThreeTickets() {
        let offers = (1...6).map { WrappedData.Offer(title: "O\($0)", badge: "\($0)%", uses: $0) }
        XCTAssertEqual(OfferFan(offers).tickets.count, 3)
    }
}

final class CopyTests: XCTestCase {
    func testPluralsResolve() {
        XCTAssertEqual(L10n.plural("fuel.fillUps", count: 1, "1"), "1 fill-up")
        XCTAssertEqual(L10n.plural("fuel.fillUps", count: 48, "48"), "48 fill-ups")
        XCTAssertEqual(L10n.plural("tier.remaining", count: 25, "25", "Platinum"), "more fill-ups to Platinum")
    }

    func testSummaryStatsSkipMissingData() {
        let format = WrappedFormatter(locale: Locale(identifier: "en_US"), currency: "EGP")
        XCTAssertEqual(SummaryStats(.sample, format: format).cells.count, 6)
        XCTAssertNotNil(SummaryStats(.sample, format: format).wide)
        XCTAssertEqual(SummaryStats(.sampleMinimal, format: format).cells.map(\.id), ["fuel"])
        XCTAssertNil(SummaryStats(.sampleMinimal, format: format).wide)
    }

    func testMoneyFormat() {
        let format = WrappedFormatter(locale: Locale(identifier: "en_US"), currency: "EGP")
        XCTAssertEqual(format.money(4350), "EGP 4,350")
    }
}

@MainActor
final class StoryPlayerTests: XCTestCase {
    func testNavigationClampsAndEmitsEvents() {
        var events: [WrappedEvent] = []
        let player = StoryPlayer(kinds: [.intro, .fuel, .summary]) { events.append($0) }
        player.start()
        player.previous()
        XCTAssertEqual(player.index, 0)
        player.next()
        player.next()
        player.next()
        XCTAssertEqual(player.current, .summary)
        XCTAssertTrue(events.contains(.completed))
        XCTAssertEqual(events.first, .opened(storyCount: 3))
    }

    func testPauseFreezesProgress() {
        let player = StoryPlayer(kinds: [.intro, .summary], onEvent: nil)
        player.start()
        player.pause(.hold)
        let frozen = player.progress(at: Date())
        XCTAssertEqual(player.progress(at: Date().addingTimeInterval(3)), frozen, accuracy: 0.0001)
        player.pause(.sharing)
        player.resume(.hold)
        XCTAssertTrue(player.isPaused, "Still paused while the share sheet is open")
        player.resume(.sharing)
        XCTAssertFalse(player.isPaused)
        player.stop()
    }

    func testWaitingStoriesShowFullBar() {
        let player = StoryPlayer(kinds: [.quiz], onEvent: nil)
        player.start()
        XCTAssertEqual(player.progress(at: Date()), 1)
    }
}
