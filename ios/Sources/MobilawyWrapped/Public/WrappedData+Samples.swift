import Foundation

public extension WrappedData {
    /// A user who has every story. Same data as `shared/samples/wrapped_full.json`.
    /// Use for SwiftUI previews and QA; never ship it to real users.
    static let sample = WrappedData(
        year: 2026,
        currency: "EGP",
        user: User(firstName: "Karim", memberSince: MemberSince(year: 2023, month: 3)),
        car: Car(make: "Changan", model: "Benni", year: 2018, isPrimary: true, garageCount: 2,
                 driverCount: 3, driverInitials: ["K", "S", "O"]),
        fuel: Fuel(fills: 180, grade: "Super 95", peakMonth: 8, quizOptions: [120, 180, 200]),
        oil: Oil(changes: 3, pointsEarned: 1350, quizOptions: [2, 3, 5]),
        odometer: Odometer(km: 86420),
        roadside: Roadside(requests: 2, completed: 2, top: [
            ServiceCount(name: "Battery boost", count: 1),
            ServiceCount(name: "Towing", count: 1)
        ]),
        loyalty: Loyalty(pointsEarned: 12450, pointsRedeemed: 9200, cashback: 1800),
        rank: Rank(topPercent: 5),
        shareLink: URL(string: "https://mobilawy.com/wrapped")
    )

    /// A light user who joined this year: a few fill-ups, rank too low to show.
    /// Same data as `shared/samples/wrapped_minimal.json`.
    static let sampleMinimal = WrappedData(
        year: 2026,
        currency: "EGP",
        user: User(firstName: "Salma", memberSince: MemberSince(year: 2026, month: 5)),
        fuel: Fuel(fills: 7),
        rank: Rank(topPercent: 62)
    )
}
