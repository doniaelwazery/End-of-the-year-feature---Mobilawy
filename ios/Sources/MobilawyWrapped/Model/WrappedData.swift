import Foundation

/// Everything one user's Wrapped needs. Decoded from the backend response
/// (see `docs/DATA_CONTRACT.md`). Every section except `user` is optional:
/// when a section is missing or empty, its story is skipped.
public struct WrappedData: Codable, Equatable, Sendable {
    public var schemaVersion: Int?
    public var year: Int
    /// ISO currency label shown next to money values, e.g. "EGP".
    public var currency: String
    public var user: User
    public var fuel: Fuel?
    public var oil: Oil?
    public var services: Services?
    public var loyalty: Loyalty?
    public var tier: Tier?
    public var offers: Offers?
    public var rank: Rank?
    /// Deep link attached to the shared image (opens the app on the Wrapped).
    public var shareLink: URL?

    public init(
        schemaVersion: Int? = 1,
        year: Int,
        currency: String,
        user: User,
        fuel: Fuel? = nil,
        oil: Oil? = nil,
        services: Services? = nil,
        loyalty: Loyalty? = nil,
        tier: Tier? = nil,
        offers: Offers? = nil,
        rank: Rank? = nil,
        shareLink: URL? = nil
    ) {
        self.schemaVersion = schemaVersion
        self.year = year
        self.currency = currency
        self.user = user
        self.fuel = fuel
        self.oil = oil
        self.services = services
        self.loyalty = loyalty
        self.tier = tier
        self.offers = offers
        self.rank = rank
        self.shareLink = shareLink
    }

    /// Decodes the backend JSON.
    public static func decode(from json: Data) throws -> WrappedData {
        try JSONDecoder().decode(WrappedData.self, from: json)
    }
}

public extension WrappedData {
    struct User: Codable, Equatable, Sendable {
        /// Used in headlines: "Karim, your 2026 on Mobilawy is wrapped."
        public var firstName: String
        /// Printed on the membership card, e.g. "KARIM A.". Falls back to `firstName`.
        public var cardName: String?

        public init(firstName: String, cardName: String? = nil) {
            self.firstName = firstName
            self.cardName = cardName
        }
    }

    struct RoadTrip: Codable, Equatable, Sendable {
        public var count: Int
        public var from: String
        public var to: String

        public init(count: Int, from: String, to: String) {
            self.count = count
            self.from = from
            self.to = to
        }
    }

    struct Fuel: Codable, Equatable, Sendable {
        /// Whole litres pumped in the year.
        public var litres: Int
        public var fillUps: Int?
        public var favoriteGrade: String?
        /// 1 = January … 12 = December.
        public var peakMonth: Int?
        public var roadTrip: RoadTrip?
        /// Optional quiz answers chosen by the backend. Must contain `litres`.
        /// When missing, the app generates two believable wrong answers.
        public var quizOptions: [Int]?

        public init(litres: Int, fillUps: Int? = nil, favoriteGrade: String? = nil, peakMonth: Int? = nil,
                    roadTrip: RoadTrip? = nil, quizOptions: [Int]? = nil) {
            self.litres = litres
            self.fillUps = fillUps
            self.favoriteGrade = favoriteGrade
            self.peakMonth = peakMonth
            self.roadTrip = roadTrip
            self.quizOptions = quizOptions
        }
    }

    struct Oil: Codable, Equatable, Sendable {
        public var changes: Int
        public var product: String?
        public var viscosity: String?
        public var litres: Int?
        public var avgKmBetweenChanges: Int?
        /// Months (1–12) of each oil change, drawn on the timeline.
        public var months: [Int]?

        public init(changes: Int, product: String? = nil, viscosity: String? = nil, litres: Int? = nil,
                    avgKmBetweenChanges: Int? = nil, months: [Int]? = nil) {
            self.changes = changes
            self.product = product
            self.viscosity = viscosity
            self.litres = litres
            self.avgKmBetweenChanges = avgKmBetweenChanges
            self.months = months
        }
    }

    struct Service: Codable, Equatable, Sendable {
        public var name: String
        public var count: Int

        public init(name: String, count: Int) {
            self.name = name
            self.count = count
        }
    }

    struct Services: Codable, Equatable, Sendable {
        public var visits: Int
        /// Total spent on services, in `currency`.
        public var spent: Int?
        /// Ranked most used first. Up to 4 are shown.
        public var top: [Service]

        public init(visits: Int, spent: Int? = nil, top: [Service]) {
            self.visits = visits
            self.spent = spent
            self.top = top
        }
    }

    struct Loyalty: Codable, Equatable, Sendable {
        public var pointsEarned: Int
        public var pointsRedeemed: Int?
        public var coins: Int
        /// Money returned to the wallet, in `currency`.
        public var cashback: Int

        public init(pointsEarned: Int, pointsRedeemed: Int? = nil, coins: Int, cashback: Int) {
            self.pointsEarned = pointsEarned
            self.pointsRedeemed = pointsRedeemed
            self.coins = coins
            self.cashback = cashback
        }
    }

    struct TierLevel: Codable, Equatable, Sendable {
        /// Stable id that picks the card colours: bronze, silver, gold, platinum.
        public var code: String
        /// Display name, already localised by the backend.
        public var name: String

        public init(code: String, name: String) {
            self.code = code
            self.name = name
        }
    }

    struct Tier: Codable, Equatable, Sendable {
        public var current: TierLevel
        /// `nil` when the user is already on the top tier.
        public var next: TierLevel?
        /// Fill-ups counted towards `next`.
        public var progress: Int?
        /// Fill-ups needed to reach `next`.
        public var target: Int?

        public init(current: TierLevel, next: TierLevel? = nil, progress: Int? = nil, target: Int? = nil) {
            self.current = current
            self.next = next
            self.progress = progress
            self.target = target
        }
    }

    struct Offer: Codable, Equatable, Sendable {
        public var title: String
        /// Short label printed big on the ticket: "50%", "FREE".
        public var badge: String
        public var uses: Int

        public init(title: String, badge: String, uses: Int) {
            self.title = title
            self.badge = badge
            self.uses = uses
        }
    }

    struct Offers: Codable, Equatable, Sendable {
        public var redeemed: Int
        public var saved: Int?
        /// Up to 3 are shown. The one with the most uses is the "fave".
        public var top: [Offer]

        public init(redeemed: Int, saved: Int? = nil, top: [Offer] = []) {
            self.redeemed = redeemed
            self.saved = saved
            self.top = top
        }
    }

    struct Rank: Codable, Equatable, Sendable {
        /// 5 means "Top 5%". Only revealed when it is at or under
        /// `WrappedConfiguration.rankRevealThreshold`.
        public var topPercent: Int

        public init(topPercent: Int) {
            self.topPercent = topPercent
        }
    }
}
