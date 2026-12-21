package com.mobilawy.wrapped

/** The stories that can appear, in playback order. */
enum class WrappedStoryKind(
    /**
     * Auto-advance time. `null` means the story waits for the user
     * (quizzes need an answer, the last two have buttons).
     */
    val durationMillis: Long?,
) {
    Intro(6_500),
    Time(7_000),
    Car(7_500),
    FuelQuiz(null),
    Fuel(7_000),
    OilQuiz(null),
    Oil(6_800),
    Kilometres(7_500),
    Roadside(7_500),
    Loyalty(7_500),
    Suspense(4_200),
    Rank(7_000),
    Summary(null),
    NewYear(null);

    internal val isQuiz: Boolean get() = this == FuelQuiz || this == OilQuiz

    /** Light backgrounds use navy chrome instead of white. */
    internal val usesDarkInk: Boolean get() = this == Oil || this == Rank

    /** "Share this story" shows on time, car, fuel, oil, kilometres, roadside, loyalty and Top X% only. */
    internal val showsSharePill: Boolean
        get() = when (this) {
            Time, Car, Fuel, Oil, Kilometres, Roadside, Loyalty, Rank -> true
            else -> false
        }
}

/** Decides which stories a user sees, from their data. */
internal object StoryBuilder {
    fun stories(data: WrappedData, config: WrappedConfig): List<WrappedStoryKind> = buildList {
        add(WrappedStoryKind.Intro)
        data.user.memberSince?.let { if (it.year <= data.year) add(WrappedStoryKind.Time) }
        if (data.car != null) add(WrappedStoryKind.Car)
        if ((data.fuel?.fills ?: 0) > 0) {
            if (config.isQuizEnabled) add(WrappedStoryKind.FuelQuiz)
            add(WrappedStoryKind.Fuel)
        }
        if ((data.oil?.changes ?: 0) > 0) {
            if (config.isQuizEnabled) add(WrappedStoryKind.OilQuiz)
            add(WrappedStoryKind.Oil)
        }
        if ((data.odometer?.km ?: 0) > 0) add(WrappedStoryKind.Kilometres)
        if ((data.roadside?.requests ?: 0) > 0) add(WrappedStoryKind.Roadside)
        data.loyalty?.let { if (it.pointsEarned > 0 && it.cashback > 0) add(WrappedStoryKind.Loyalty) }
        if (showsRank(data, config)) {
            add(WrappedStoryKind.Suspense)
            add(WrappedStoryKind.Rank)
        }
        add(WrappedStoryKind.Summary)
        add(WrappedStoryKind.NewYear)
    }

    /** The rank is a brag, so it only shows when it is a good one. */
    fun showsRank(data: WrappedData, config: WrappedConfig): Boolean {
        val percent = data.rank?.topPercent ?: return false
        return percent in 1..config.rankRevealThreshold
    }
}

internal data class QuizOption(val value: Int, val isCorrect: Boolean)

/** Builds the three answers of a quiz (fuel fills or oil changes). */
internal object QuizBuilder {
    /**
     * [provided] are the backend's answers. They are used when they contain [actual]
     * and are all different; otherwise two believable wrong answers are generated.
     */
    fun options(actual: Int, provided: List<Int>?): List<QuizOption> {
        if (provided != null && provided.size == 3 && actual in provided && provided.toSet().size == provided.size) {
            return provided.map { QuizOption(it, it == actual) }
        }

        // The correct answer's position changes from user to user. Options stay ascending.
        val slot = (if (actual >= 30) actual / 10 else actual) % 3
        val factors = when (slot) {
            0 -> listOf(1.55, 2.2) // correct is the smallest
            1 -> listOf(0.5, 1.55) // correct is in the middle
            else -> listOf(0.45, 0.7) // correct is the largest
        }
        val step = stepFor(actual)
        val values = mutableListOf(actual)
        for (factor in factors) {
            var candidate = nice(actual * factor)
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
