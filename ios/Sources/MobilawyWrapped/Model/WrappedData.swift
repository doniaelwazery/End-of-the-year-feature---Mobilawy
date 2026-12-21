import Foundation

/// Everything one user's Wrap-up needs. Decoded from the backend response
/// (see `docs/DATA_CONTRACT.md`). Every section except `user` is optional:
/// when a section is missing or zero, its story is skipped.
public struct WrappedData: Codable, Equatable, Sendable {
    public var schemaVersion: Int?
    public var year: Int
    /// Currency label shown next to money values, e.g. "EGP".
    public var currency: String
    public var user: User
    public var car: Car?
    public var fuel: Fuel?
    public var oil: Oil?
    public var odometer: Odometer?
    public var roadside: Roadside?
    public var loyalty: Loyalty?
    public var rank: Rank?
    /// New year wishes. One is picked at random. Leave out to use the built-in ones.
    public var wishes: [Wish]?
    /// Deep link attached to the shared image (opens the app on the Wrap-up).
    public var shareLink: URL?

    public init(
        schemaVersion: Int? = 2,
        year: Int,
        currency: String,
        user: User,
        car: Car? = nil,
        fuel: Fuel? = nil,
        oil: Oil? = nil,
        odometer: Odometer? = nil,
        roadside: Roadside? = nil,
        loyalty: Loyalty? = nil,
        rank: Rank? = nil,
        wishes: [Wish]? = nil,
        shareLink: URL? = nil
    ) {
        self.schemaVersion = schemaVersion
        self.year = year
        self.currency = currency
        self.user = user
        self.car = car
        self.fuel = fuel
        self.oil = oil
        self.odometer = odometer
        self.roadside = roadside
        self.loyalty = loyalty
        self.rank = rank
        self.wishes = wishes
        self.shareLink = shareLink
    }

    /// Decodes the backend JSON.
    public static func decode(from json: Data) throws -> WrappedData {
        try JSONDecoder().decode(WrappedData.self, from: json)
    }
}

public extension WrappedData {
    struct MemberSince: Codable, Equatable, Sendable {
        public var year: Int
        /// 1 = January … 12 = December.
        public var month: Int

        public init(year: Int, month: Int) {
            self.year = year
            self.month = month
        }
    }

    struct User: Codable, Equatable, Sendable {
        /// Used in headlines: "Karim, your 2026 Wrap-up is here."
        public var firstName: String
        /// When the user joined Mobilawy. Same year as the Wrap-up shows "You joined this year".
        public var memberSince: MemberSince?

        public init(firstName: String, memberSince: MemberSince? = nil) {
            self.firstName = firstName
            self.memberSince = memberSince
        }
    }

    struct Car: Codable, Equatable, Sendable {
        public var make: String
        public var model: String
        /// Model year.
        public var year: Int?
        public var isPrimary: Bool?
        /// Cars in the user's garage.
        public var garageCount: Int?
        /// People who share this car.
        public var driverCount: Int?
        /// First letters for the driver circles. Up to 3 are drawn.
        public var driverInitials: [String]?

        public init(make: String, model: String, year: Int? = nil, isPrimary: Bool? = nil, garageCount: Int? = nil,
                    driverCount: Int? = nil, driverInitials: [String]? = nil) {
            self.make = make
            self.model = model
            self.year = year
            self.isPrimary = isPrimary
            self.garageCount = garageCount
            self.driverCount = driverCount
            self.driverInitials = driverInitials
        }

        /// "Changan Benni"
        var name: String { "\(make) \(model)" }
    }

    struct Fuel: Codable, Equatable, Sendable {
        /// Number of fill-ups with `grade` in the year.
        public var fills: Int
        /// e.g. "Super 95".
        public var grade: String?
        /// 1 = January … 12 = December.
        public var peakMonth: Int?
        /// Optional quiz answers chosen by the backend: 3 different numbers, one of them `fills`.
        public var quizOptions: [Int]?

        public init(fills: Int, grade: String? = nil, peakMonth: Int? = nil, quizOptions: [Int]? = nil) {
            self.fills = fills
            self.grade = grade
            self.peakMonth = peakMonth
            self.quizOptions = quizOptions
        }

        /// Rounded average, 0 when it is less than one every two months.
        var perMonth: Int { Int((Double(fills) / 12).rounded()) }
    }

    struct Oil: Codable, Equatable, Sendable {
        public var changes: Int
        public var pointsEarned: Int?
        /// Optional quiz answers chosen by the backend: 3 different numbers, one of them `changes`.
        public var quizOptions: [Int]?

        public init(changes: Int, pointsEarned: Int? = nil, quizOptions: [Int]? = nil) {
            self.changes = changes
            self.pointsEarned = pointsEarned
            self.quizOptions = quizOptions
        }
    }

    struct Odometer: Codable, Equatable, Sendable {
        /// The latest reading the user logged, not the distance driven this year.
        public var km: Int

        public init(km: Int) {
            self.km = km
        }
    }

    struct ServiceCount: Codable, Equatable, Sendable {
        public var name: String
        public var count: Int

        public init(name: String, count: Int) {
            self.name = name
            self.count = count
        }
    }

    struct Roadside: Codable, Equatable, Sendable {
        public var requests: Int
        public var completed: Int?
        /// Most requested first. The first is on the card, the second on a chip.
        public var top: [ServiceCount]?

        public init(requests: Int, completed: Int? = nil, top: [ServiceCount]? = nil) {
            self.requests = requests
            self.completed = completed
            self.top = top
        }
    }

    struct Loyalty: Codable, Equatable, Sendable {
        public var pointsEarned: Int
        public var pointsRedeemed: Int?
        /// Money returned to the wallet, in `currency`. Never on the shared image.
        public var cashback: Int

        public init(pointsEarned: Int, pointsRedeemed: Int? = nil, cashback: Int) {
            self.pointsEarned = pointsEarned
            self.pointsRedeemed = pointsRedeemed
            self.cashback = cashback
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

    struct Wish: Codable, Equatable, Sendable {
        public var en: String
        public var ar: String?

        public init(en: String, ar: String? = nil) {
            self.en = en
            self.ar = ar
        }
    }
}
