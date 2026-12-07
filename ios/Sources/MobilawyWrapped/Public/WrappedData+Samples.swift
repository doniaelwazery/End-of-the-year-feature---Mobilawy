import Foundation

public extension WrappedData {
    /// A heavy user who has every story. Same data as `shared/samples/wrapped_full.json`.
    /// Use for SwiftUI previews and QA; never ship it to real users.
    static let sample = WrappedData(
        year: 2026,
        currency: "EGP",
        user: User(firstName: "Karim", cardName: "KARIM A."),
        fuel: Fuel(litres: 1320, fillUps: 48, favoriteGrade: "Mobil 92", peakMonth: 8,
                   roadTrip: RoadTrip(count: 6, from: "Cairo", to: "Aswan")),
        oil: Oil(changes: 3, product: "Mobil Super 3000", viscosity: "5W-30", litres: 12,
                 avgKmBetweenChanges: 5100, months: [2, 6, 10]),
        services: Services(visits: 7, spent: 4350, top: [
            Service(name: "Oil change", count: 3),
            Service(name: "Car wash", count: 2),
            Service(name: "Tyre repair", count: 1),
            Service(name: "Battery check", count: 1)
        ]),
        loyalty: Loyalty(pointsEarned: 12450, pointsRedeemed: 9200, coins: 860, cashback: 1800),
        tier: Tier(current: TierLevel(code: "gold", name: "Gold"),
                   next: TierLevel(code: "platinum", name: "Platinum"), progress: 75, target: 100),
        offers: Offers(redeemed: 9, saved: 640, top: [
            Offer(title: "Car wash", badge: "50%", uses: 4),
            Offer(title: "Coffee", badge: "FREE", uses: 3),
            Offer(title: "Oil change", badge: "20%", uses: 2)
        ]),
        rank: Rank(topPercent: 5),
        shareLink: URL(string: "https://mobilawy.com/wrapped")
    )

    /// A light user: a little fuel, already Platinum, rank too low to brag about.
    /// Same data as `shared/samples/wrapped_minimal.json`.
    static let sampleMinimal = WrappedData(
        year: 2026,
        currency: "EGP",
        user: User(firstName: "Salma"),
        fuel: Fuel(litres: 85, fillUps: 3),
        tier: Tier(current: TierLevel(code: "platinum", name: "Platinum")),
        rank: Rank(topPercent: 62)
    )
}
