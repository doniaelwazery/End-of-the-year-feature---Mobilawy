package com.mobilawy.wrapped

import androidx.compose.runtime.Immutable
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlin.math.roundToInt

/**
 * Everything one user's Wrap-up needs. Decoded from the backend response
 * (see `docs/DATA_CONTRACT.md`). Every section except [user] is optional:
 * when a section is missing or zero, its story is skipped.
 */
@Immutable
@Serializable
data class WrappedData(
    val schemaVersion: Int? = 2,
    val year: Int,
    /** Currency label shown next to money values, e.g. "EGP". */
    val currency: String,
    val user: User,
    val car: Car? = null,
    val fuel: Fuel? = null,
    val oil: Oil? = null,
    val odometer: Odometer? = null,
    val roadside: Roadside? = null,
    val loyalty: Loyalty? = null,
    val rank: Rank? = null,
    /** New year wishes. One is picked at random. Leave out to use the built-in ones. */
    val wishes: List<Wish>? = null,
    /** Deep link attached to the shared image (opens the app on the Wrap-up). */
    val shareLink: String? = null,
) {
    @Serializable
    data class MemberSince(
        val year: Int,
        /** 1 = January … 12 = December. */
        val month: Int,
    )

    @Serializable
    data class User(
        /** Used in headlines: "Karim, your 2026 Wrap-up is here." */
        val firstName: String,
        /** When the user joined Mobilawy. Same year as the Wrap-up shows "You joined this year". */
        val memberSince: MemberSince? = null,
    )

    @Serializable
    data class Car(
        val make: String,
        val model: String,
        /** Model year. */
        val year: Int? = null,
        val isPrimary: Boolean? = null,
        /** Cars in the user's garage. */
        val garageCount: Int? = null,
        /** People who share this car. */
        val driverCount: Int? = null,
        /** First letters for the driver circles. Up to 3 are drawn. */
        val driverInitials: List<String>? = null,
    ) {
        /** "Changan Benni" */
        internal val name: String get() = "$make $model"
    }

    @Serializable
    data class Fuel(
        /** Number of fill-ups with [grade] in the year. */
        val fills: Int,
        /** e.g. "Super 95". */
        val grade: String? = null,
        /** 1 = January … 12 = December. */
        val peakMonth: Int? = null,
        /** Optional quiz answers chosen by the backend: 3 different numbers, one of them [fills]. */
        val quizOptions: List<Int>? = null,
    ) {
        /** Rounded average, 0 when it is less than one every two months. */
        internal val perMonth: Int get() = (fills / 12.0).roundToInt()
    }

    @Serializable
    data class Oil(
        val changes: Int,
        val pointsEarned: Int? = null,
        /** Optional quiz answers chosen by the backend: 3 different numbers, one of them [changes]. */
        val quizOptions: List<Int>? = null,
    )

    @Serializable
    data class Odometer(
        /** The latest reading the user logged, not the distance driven this year. */
        val km: Int,
    )

    @Serializable
    data class ServiceCount(val name: String, val count: Int)

    @Serializable
    data class Roadside(
        val requests: Int,
        val completed: Int? = null,
        /** Most requested first. The first is on the card, the second on a chip. */
        val top: List<ServiceCount>? = null,
    )

    @Serializable
    data class Loyalty(
        val pointsEarned: Int,
        val pointsRedeemed: Int? = null,
        /** Money returned to the wallet, in [currency]. Never on the shared image. */
        val cashback: Int,
    )

    @Serializable
    data class Rank(
        /** 5 means "Top 5%". Only revealed at or under [WrappedConfig.rankRevealThreshold]. */
        val topPercent: Int,
    )

    @Serializable
    data class Wish(val en: String, val ar: String? = null)

    companion object {
        private val json = Json {
            ignoreUnknownKeys = true
            explicitNulls = false
        }

        /** Decodes the backend JSON. Unknown fields are ignored so the API can grow. */
        fun decode(jsonString: String): WrappedData = json.decodeFromString(serializer(), jsonString)

        /** A user who has every story. Same data as `shared/samples/wrapped_full.json`. */
        val Sample = WrappedData(
            year = 2026,
            currency = "EGP",
            user = User(firstName = "Karim", memberSince = MemberSince(year = 2023, month = 3)),
            car = Car(make = "Changan", model = "Benni", year = 2018, isPrimary = true, garageCount = 2,
                driverCount = 3, driverInitials = listOf("K", "S", "O")),
            fuel = Fuel(fills = 180, grade = "Super 95", peakMonth = 8, quizOptions = listOf(120, 180, 200)),
            oil = Oil(changes = 3, pointsEarned = 1350, quizOptions = listOf(2, 3, 5)),
            odometer = Odometer(km = 86420),
            roadside = Roadside(requests = 2, completed = 2, top = listOf(
                ServiceCount("Battery boost", 1), ServiceCount("Towing", 1),
            )),
            loyalty = Loyalty(pointsEarned = 12450, pointsRedeemed = 9200, cashback = 1800),
            rank = Rank(topPercent = 5),
            shareLink = "https://mobilawy.com/wrapped",
        )

        /**
         * A light user who joined this year: a few fill-ups, rank too low to show.
         * Same data as `shared/samples/wrapped_minimal.json`.
         */
        val SampleMinimal = WrappedData(
            year = 2026,
            currency = "EGP",
            user = User(firstName = "Salma", memberSince = MemberSince(year = 2026, month = 5)),
            fuel = Fuel(fills = 7),
            rank = Rank(topPercent = 62),
        )
    }
}
