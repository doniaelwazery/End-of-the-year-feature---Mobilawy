package com.mobilawy.wrapped

/** The stories that can appear, in playback order. */
enum class WrappedStoryKind(
    /** Auto-advance time. `null` means the story waits for the user. */
    val durationMillis: Long?,
) {
    Intro(6_500),
    Quiz(null),
    Fuel(7_000),
    Oil(7_500),
    Services(7_500),
    Loyalty(7_500),
    Tier(7_500),
    Offers(7_500),
    Suspense(4_200),
    Rank(7_000),
    Summary(null);

    /** Light backgrounds use navy chrome instead of white. */
    internal val usesDarkInk: Boolean get() = this == Quiz || this == Rank

    /** The "Share this story" pill is hidden on the intro, quiz and summary. */
    internal val showsSharePill: Boolean get() = this != Intro && this != Quiz && this != Summary
}

/** Decides which stories a user sees, from their data. */
internal object StoryBuilder {
    fun stories(data: WrappedData, config: WrappedConfig): List<WrappedStoryKind> = buildList {
        add(WrappedStoryKind.Intro)
        data.fuel?.takeIf { it.litres > 0 }?.let {
            if (config.isQuizEnabled) add(WrappedStoryKind.Quiz)
            add(WrappedStoryKind.Fuel)
        }
        if ((data.oil?.changes ?: 0) > 0) add(WrappedStoryKind.Oil)
        data.services?.let { if (it.visits > 0 && it.top.isNotEmpty()) add(WrappedStoryKind.Services) }
        data.loyalty?.let { if (it.pointsEarned + it.coins + it.cashback > 0) add(WrappedStoryKind.Loyalty) }
        if (data.tier != null) add(WrappedStoryKind.Tier)
        if ((data.offers?.redeemed ?: 0) > 0) add(WrappedStoryKind.Offers)
        if (showsRank(data, config)) {
            add(WrappedStoryKind.Suspense)
            add(WrappedStoryKind.Rank)
        }
        add(WrappedStoryKind.Summary)
    }

    /** The rank is a brag, so it only shows when it is a good one. */
    fun showsRank(data: WrappedData, config: WrappedConfig): Boolean {
        val percent = data.rank?.topPercent ?: return false
        return percent in 1..config.rankRevealThreshold
    }
}

internal data class QuizOption(val litres: Int, val isCorrect: Boolean)

/** Builds the three "How many litres?" answers. */
internal object QuizBuilder {
    fun options(fuel: WrappedData.Fuel): List<QuizOption> {
        val actual = fuel.litres
        val provided = fuel.quizOptions
        if (provided != null && provided.size >= 2 && actual in provided && provided.toSet().size == provided.size) {
            return provided.map { QuizOption(it, it == actual) }
        }

        // The correct answer's position changes from user to user; options stay ascending.
        val factors = when ((actual / 10) % 3) {
            0 -> listOf(1.55, 2.2)  // correct is the smallest
            1 -> listOf(0.5, 1.55)  // correct is in the middle
            else -> listOf(0.45, 0.7) // correct is the largest
        }
        val values = mutableListOf(actual)
        for (factor in factors) {
            var candidate = nice(actual * factor)
            val step = stepFor(actual)
            while (candidate <= 0 || candidate in values) {
                candidate += if (factor < 1) -step else step
                if (candidate <= 0) candidate = actual + step * (values.size + 1)
            }
            values += candidate
        }
        return values.sorted().map { QuizOption(it, it == actual) }
    }

    private fun stepFor(value: Int) = when {
        value >= 1000 -> 10
        value >= 100 -> 5
        else -> 1
    }

    private fun nice(value: Double): Int {
        val step = stepFor(value.toInt()).toDouble()
        return (Math.round(value / step) * step).toInt()
    }
}

/** What the tier story can honestly say from the data it got. */
internal class TierProgress(tier: WrappedData.Tier) {
    sealed interface Mode {
        data class Progress(val remaining: Int) : Mode
        data object TopTier : Mode
        data object Unknown : Mode
    }

    val mode: Mode
    val fraction: Float

    init {
        val progress = tier.progress
        val target = tier.target
        when {
            tier.next == null -> {
                mode = Mode.TopTier
                fraction = 1f
            }
            progress != null && target != null && target > 0 -> {
                val clamped = progress.coerceIn(0, target)
                mode = Mode.Progress(target - clamped)
                fraction = clamped.toFloat() / target
            }
            else -> {
                mode = Mode.Unknown
                fraction = 0f
            }
        }
    }

    val showsBar: Boolean get() = mode != Mode.Unknown
}

/** Picks up to three coupons. The most used is last (drawn on top, tilted right). */
internal class OfferFan(offers: List<WrappedData.Offer>) {
    data class Ticket(val offer: WrappedData.Offer, val rotation: Float, val style: Int, val isFavorite: Boolean)

    val favorite: WrappedData.Offer?
    val tickets: List<Ticket>

    init {
        val top = offers.sortedByDescending { it.uses }.take(3)
        favorite = top.firstOrNull()
        val ordered = top.reversed()
        val rotations = when (ordered.size) {
            3 -> listOf(-13f, 0f, 13f)
            2 -> listOf(-7f, 7f)
            else -> listOf(0f)
        }
        val styleOffset = 3 - ordered.size
        tickets = ordered.mapIndexed { index, offer ->
            Ticket(offer, rotations[index], styleOffset + index, index == ordered.lastIndex)
        }
    }
}
