package com.mobilawy.wrapped

import androidx.compose.runtime.Immutable
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/**
 * Everything one user's Wrapped needs. Decoded from the backend response
 * (see `docs/DATA_CONTRACT.md`). Every section except [user] is optional:
 * when a section is missing or empty, its story is skipped.
 */
@Immutable
@Serializable
data class WrappedData(
    val schemaVersion: Int? = 1,
    val year: Int,
    /** Currency label shown next to money values, e.g. "EGP". */
    val currency: String,
    val user: User,
    val fuel: Fuel? = null,
    val oil: Oil? = null,
    val services: Services? = null,
    val loyalty: Loyalty? = null,
    val tier: Tier? = null,
    val offers: Offers? = null,
    val rank: Rank? = null,
    /** Deep link attached to the shared image (opens the app on the Wrapped). */
    val shareLink: String? = null,
) {
    @Serializable
    data class User(
        /** Used in headlines: "Karim, your 2026 on Mobilawy is wrapped." */
        val firstName: String,
        /** Printed on the membership card, e.g. "KARIM A.". Falls back to [firstName]. */
        val cardName: String? = null,
    )

    @Serializable
    data class RoadTrip(val count: Int, val from: String, val to: String)

    @Serializable
    data class Fuel(
        /** Whole litres pumped in the year. */
        val litres: Int,
        val fillUps: Int? = null,
        val favoriteGrade: String? = null,
        /** 1 = January … 12 = December. */
        val peakMonth: Int? = null,
        val roadTrip: RoadTrip? = null,
        /** Optional quiz answers chosen by the backend. Must contain [litres]. */
        val quizOptions: List<Int>? = null,
    )

    @Serializable
    data class Oil(
        val changes: Int,
        val product: String? = null,
        val viscosity: String? = null,
        val litres: Int? = null,
        val avgKmBetweenChanges: Int? = null,
        /** Months (1–12) of each oil change, drawn on the timeline. */
        val months: List<Int>? = null,
    )

    @Serializable
    data class Service(val name: String, val count: Int)

    @Serializable
    data class Services(
        val visits: Int,
        /** Total spent on services, in [currency]. */
        val spent: Int? = null,
        /** Ranked most used first. Up to 4 are shown. */
        val top: List<Service> = emptyList(),
    )

    @Serializable
    data class Loyalty(
        val pointsEarned: Int,
        val pointsRedeemed: Int? = null,
        val coins: Int,
        /** Money returned to the wallet, in [currency]. */
        val cashback: Int,
    )

    @Serializable
    data class TierLevel(
        /** Stable id that picks the card colours: bronze, silver, gold, platinum. */
        val code: String,
        /** Display name, already localised by the backend. */
        val name: String,
    )

    @Serializable
    data class Tier(
        val current: TierLevel,
        /** `null` when the user is already on the top tier. */
        val next: TierLevel? = null,
        /** Fill-ups counted towards [next]. */
        val progress: Int? = null,
        /** Fill-ups needed to reach [next]. */
        val target: Int? = null,
    )

    @Serializable
    data class Offer(
        val title: String,
        /** Short label printed big on the ticket: "50%", "FREE". */
        val badge: String,
        val uses: Int,
    )

    @Serializable
    data class Offers(
        val redeemed: Int,
        val saved: Int? = null,
        /** Up to 3 are shown. The one with the most uses is the "fave". */
        val top: List<Offer> = emptyList(),
    )

    @Serializable
    data class Rank(
        /** 5 means "Top 5%". Only revealed at or under [WrappedConfig.rankRevealThreshold]. */
        val topPercent: Int,
    )

    companion object {
        private val json = Json {
            ignoreUnknownKeys = true
            explicitNulls = false
        }

        /** Decodes the backend JSON. Unknown fields are ignored so the API can grow. */
        fun decode(jsonString: String): WrappedData = json.decodeFromString(serializer(), jsonString)

        /** A heavy user who has every story. Same data as `shared/samples/wrapped_full.json`. */
        val Sample = WrappedData(
            year = 2026,
            currency = "EGP",
            user = User(firstName = "Karim", cardName = "KARIM A."),
            fuel = Fuel(litres = 1320, fillUps = 48, favoriteGrade = "Mobil 92", peakMonth = 8,
                roadTrip = RoadTrip(count = 6, from = "Cairo", to = "Aswan")),
            oil = Oil(changes = 3, product = "Mobil Super 3000", viscosity = "5W-30", litres = 12,
                avgKmBetweenChanges = 5100, months = listOf(2, 6, 10)),
            services = Services(visits = 7, spent = 4350, top = listOf(
                Service("Oil change", 3), Service("Car wash", 2), Service("Tyre repair", 1), Service("Battery check", 1),
            )),
            loyalty = Loyalty(pointsEarned = 12450, pointsRedeemed = 9200, coins = 860, cashback = 1800),
            tier = Tier(current = TierLevel("gold", "Gold"), next = TierLevel("platinum", "Platinum"), progress = 75, target = 100),
            offers = Offers(redeemed = 9, saved = 640, top = listOf(
                Offer("Car wash", "50%", 4), Offer("Coffee", "FREE", 3), Offer("Oil change", "20%", 2),
            )),
            rank = Rank(topPercent = 5),
            shareLink = "https://mobilawy.com/wrapped",
        )

        /** A light user: a little fuel, already Platinum, rank too low to brag about. */
        val SampleMinimal = WrappedData(
            year = 2026,
            currency = "EGP",
            user = User(firstName = "Salma"),
            fuel = Fuel(litres = 85, fillUps = 3),
            tier = Tier(current = TierLevel("platinum", "Platinum")),
            rank = Rank(topPercent = 62),
        )
    }
}
