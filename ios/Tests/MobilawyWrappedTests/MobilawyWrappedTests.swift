import XCTest
@testable import MobilawyWrapped

final class DecodingTests: XCTestCase {
    func testFullFixtureDecodesAndMatchesSample() throws {
        XCTAssertEqual(try WrappedData.decode(from: fixture("wrapped_full")), WrappedData.sample)
    }

    func testMinimalFixtureDecodesWithMissingSections() throws {
        let data = try WrappedData.decode(from: fixture("wrapped_minimal"))
        XCTAssertEqual(data, WrappedData.sampleMinimal)
        XCTAssertNil(data.oil)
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
        XCTAssertEqual(WrappedStoryKind.allCases.count, 14)
    }

    func testLightUserOnlySeesStoriesWithData() {
        XCTAssertEqual(StoryBuilder.stories(for: .sampleMinimal, configuration: config),
                       [.intro, .time, .fuelQuiz, .fuel, .summary, .newYear])
    }

    func testRankIsHiddenAboveThreshold() {
        var data = WrappedData.sample
        data.rank = .init(topPercent: 40)
        XCTAssertFalse(StoryBuilder.stories(for: data, configuration: config).contains(.rank))
        XCTAssertFalse(StoryBuilder.stories(for: data, configuration: config).contains(.suspense))
        XCTAssertTrue(StoryBuilder.stories(for: data, configuration: WrappedConfiguration(rankRevealThreshold: 50)).contains(.rank))
    }

    func testQuizzesCanBeTurnedOff() {
        let kinds = StoryBuilder.stories(for: .sample, configuration: WrappedConfiguration(isQuizEnabled: false))
        XCTAssertFalse(kinds.contains { $0.isQuiz })
        XCTAssertTrue(kinds.contains(.fuel))
        XCTAssertTrue(kinds.contains(.oil))
    }

    func testZeroSectionsAreSkipped() {
        var data = WrappedData.sample
        data.oil = .init(changes: 0)
        data.odometer = .init(km: 0)
        data.roadside = .init(requests: 0)
        data.loyalty = .init(pointsEarned: 1520, cashback: 0)
        let kinds = StoryBuilder.stories(for: data, configuration: config)
        for kind in [WrappedStoryKind.oilQuiz, .oil, .kilometres, .roadside, .loyalty] {
            XCTAssertFalse(kinds.contains(kind), kind.rawValue)
        }
    }

    func testNewUserStillGetsIntroSummaryAndWish() {
        let data = WrappedData(year: 2026, currency: "EGP", user: .init(firstName: "New"))
        XCTAssertEqual(StoryBuilder.stories(for: data, configuration: config), [.intro, .summary, .newYear])
    }

    func testShareShowsOnlyOnTheAgreedStories() {
        XCTAssertEqual(WrappedStoryKind.allCases.filter(\.showsSharePill), [.car, .fuel, .oil, .kilometres, .roadside, .loyalty, .rank])
    }
}

final class QuizBuilderTests: XCTestCase {
    func testAlwaysThreeDistinctPositiveOptionsWithOneCorrect() {
        for actual in [1, 2, 3, 4, 7, 12, 25, 48, 85, 99, 100, 180, 640, 1320, 9999] {
            let options = QuizBuilder.options(actual: actual, provided: nil)
            XCTAssertEqual(options.count, 3, "\(actual)")
            XCTAssertEqual(Set(options.map(\.value)).count, 3, "\(actual)")
            XCTAssertTrue(options.allSatisfy { $0.value > 0 }, "\(actual)")
            XCTAssertEqual(options.filter(\.isCorrect).map(\.value), [actual], "\(actual)")
            XCTAssertEqual(options.map(\.value), options.map(\.value).sorted(), "\(actual)")
        }
    }

    func testCorrectAnswerPositionVaries() {
        let positions = Set([170, 180, 190].map { actual in
            QuizBuilder.options(actual: actual, provided: nil).firstIndex { $0.isCorrect }
        })
        XCTAssertGreaterThan(positions.count, 1)
    }

    func testBackendOptionsAreUsedWhenValid() {
        XCTAssertEqual(QuizBuilder.options(actual: 180, provided: [120, 180, 200]).map(\.value), [120, 180, 200])
    }

    func testInvalidBackendOptionsFallBack() {
        XCTAssertTrue(QuizBuilder.options(actual: 180, provided: [120, 200, 220]).contains { $0.value == 180 && $0.isCorrect })
        XCTAssertEqual(QuizBuilder.options(actual: 180, provided: [180, 200]).count, 3)
    }
}

final class CopyTests: XCTestCase {
    private let format = WrappedFormatter(locale: Locale(identifier: "en_US"), currency: "EGP")

    func testPluralsResolve() {
        XCTAssertEqual(L10n.plural("time.years", count: 1, "1"), "1 year together")
        XCTAssertEqual(L10n.plural("time.years", count: 3, "3"), "3 years together")
        XCTAssertEqual(L10n.plural("fuel.monthly", count: 15, "15"), "That’s about 15 fill-ups every month.")
        XCTAssertEqual(L10n.plural("roadside.share", count: 2, "1", "2"), "1 of your 2 requests")
        XCTAssertEqual(L10n.plural("oil.caption", count: 1), "oil change on Mobilawy")
    }

    func testPercentSignsSurviveFormatting() {
        XCTAssertEqual(L10n.format("rank.value", "5"), "5%")
        XCTAssertEqual(L10n.format("banner.mini.top", "5"), "Top 5%")
    }

    func testMonthlyAverage() {
        XCTAssertEqual(WrappedData.Fuel(fills: 180).perMonth, 15)
        XCTAssertEqual(WrappedData.Fuel(fills: 5).perMonth, 0)
    }

    func testSummaryTilesHideMissingAndZeroValues() {
        XCTAssertEqual(SummaryTile.make(.sample, format: format).map(\.id), ["oil", "fuel", "points", "km"])
        XCTAssertEqual(SummaryTile.make(.sampleMinimal, format: format).map(\.id), ["fuel"])
        var data = WrappedData.sample
        data.odometer = .init(km: 0)
        XCTAssertEqual(SummaryTile.make(data, format: format).map(\.id), ["oil", "fuel", "points"])
    }

    func testNoMoneyOnTheShareImage() {
        XCTAssertFalse(SummaryTile.make(.sample, format: format).contains { $0.value.contains("EGP") })
    }

    func testFormats() {
        XCTAssertEqual(format.money(1800), "EGP 1,800")
        XCTAssertEqual(format.year(2026), "2026")
        XCTAssertEqual(format.arabicYear(2027), "٢٠٢٧")
    }
}

final class MotionTests: XCTestCase {
    func testCurvesStartAndEndExactly() {
        for ease in [Ease.linear, Ease.standard, Ease.out, Ease.spring, Ease.inOut] {
            XCTAssertEqual(ease(0), 0)
            XCTAssertEqual(ease(1), 1)
        }
        XCTAssertEqual(Ease.linear(0.3), 0.3, accuracy: 0.001)
        XCTAssertGreaterThan(Ease.spring(0.6), 1, "The spring overshoots")
    }

    func testKeyframesHitTheirStops() {
        let stops: [(at: Double, value: Double)] = [(0, -180), (0.7, -44), (0.85, -55), (1, -52)]
        for stop in stops {
            XCTAssertEqual(keyframes(stop.at, Ease.out, stops), stop.value, accuracy: 0.001)
        }
    }

    func testStoryTime() {
        let time = StoryTime(seconds: 2, isStill: false)
        XCTAssertEqual(time.progress(1, 4), 0.25)
        XCTAssertNil(time.phase(3, 1))
        XCTAssertEqual(time.phase(0.5, 1), 0.5)
        XCTAssertEqual(StoryTime(seconds: 0, isStill: true).progress(5, 1), 1, "Reduce Motion shows the final state")
    }

    func testClockStopsWhilePaused() {
        let clock = StoryClock()
        clock.pause()
        let frozen = clock.elapsed()
        XCTAssertEqual(clock.elapsed(at: Date().addingTimeInterval(5)), frozen)
        clock.resume()
        XCTAssertGreaterThan(clock.elapsed(at: Date().addingTimeInterval(5)), frozen + 4)
    }

    func testArtIsParsed() {
        XCTAssertFalse(ArtData.car.layers.isEmpty)
        XCTAssertEqual(Path(artData: "M0 0 L10 0 L10 20 Z").boundingRect, CGRect(x: 0, y: 0, width: 10, height: 20))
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
        player.stop()
    }

    func testPauseFreezesProgressAndAnimations() {
        let player = StoryPlayer(kinds: [.intro, .summary], onEvent: nil)
        player.start()
        player.pause(.hold)
        let frozen = player.progress(at: Date())
        XCTAssertEqual(player.progress(at: Date().addingTimeInterval(3)), frozen, accuracy: 0.0001)
        XCTAssertEqual(player.clock.elapsed(at: Date().addingTimeInterval(3)), player.clock.elapsed(), accuracy: 0.0001)
        player.pause(.sharing)
        player.resume(.hold)
        XCTAssertTrue(player.isPaused, "Still paused while the share sheet is open")
        player.resume(.sharing)
        XCTAssertFalse(player.isPaused)
        player.stop()
    }

    func testWaitingStoriesShowFullBar() {
        let player = StoryPlayer(kinds: [.fuelQuiz], onEvent: nil)
        player.start()
        XCTAssertEqual(player.progress(at: Date()), 1)
        player.stop()
    }

    func testQuizMovesOnAfterAnAnswer() async throws {
        let player = StoryPlayer(kinds: [.fuelQuiz, .summary], onEvent: nil)
        player.start()
        player.advance(after: 0.05)
        try await Task.sleep(nanoseconds: 400_000_000)
        XCTAssertEqual(player.current, .summary)
        player.stop()
    }
}
