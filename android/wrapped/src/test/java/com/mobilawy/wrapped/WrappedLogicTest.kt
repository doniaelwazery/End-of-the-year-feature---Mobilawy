package com.mobilawy.wrapped

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DecodingTest {
    private fun fixture(name: String): String =
        requireNotNull(javaClass.classLoader?.getResource("$name.json")) { "missing $name.json" }.readText()

    @Test
    fun fullFixtureMatchesSample() {
        assertEquals(WrappedData.Sample, WrappedData.decode(fixture("wrapped_full")))
    }

    @Test
    fun minimalFixtureDecodesWithMissingSections() {
        val data = WrappedData.decode(fixture("wrapped_minimal"))
        assertEquals(WrappedData.SampleMinimal, data)
        assertNull(data.oil)
        assertNull(data.tier?.next)
    }

    @Test
    fun unknownFieldsAreIgnored() {
        WrappedData.decode("""{"year":2026,"currency":"EGP","user":{"firstName":"A"},"somethingNew":{"x":1}}""")
    }
}

class StoryBuilderTest {
    private val config = WrappedConfig()

    @Test
    fun heavyUserSeesEveryStoryInOrder() {
        assertEquals(WrappedStoryKind.entries.toList(), StoryBuilder.stories(WrappedData.Sample, config))
    }

    @Test
    fun lightUserOnlySeesStoriesWithData() {
        assertEquals(
            listOf(WrappedStoryKind.Intro, WrappedStoryKind.Quiz, WrappedStoryKind.Fuel, WrappedStoryKind.Tier, WrappedStoryKind.Summary),
            StoryBuilder.stories(WrappedData.SampleMinimal, config),
        )
    }

    @Test
    fun rankHiddenAboveThreshold() {
        val data = WrappedData.Sample.copy(rank = WrappedData.Rank(40))
        assertFalse(WrappedStoryKind.Rank in StoryBuilder.stories(data, config))
        assertTrue(WrappedStoryKind.Rank in StoryBuilder.stories(data, WrappedConfig(rankRevealThreshold = 50)))
    }

    @Test
    fun quizCanBeTurnedOff() {
        val kinds = StoryBuilder.stories(WrappedData.Sample, WrappedConfig(isQuizEnabled = false))
        assertFalse(WrappedStoryKind.Quiz in kinds)
        assertTrue(WrappedStoryKind.Fuel in kinds)
    }

    @Test
    fun newUserStillGetsIntroAndSummary() {
        val data = WrappedData(year = 2026, currency = "EGP", user = WrappedData.User("New"))
        assertEquals(listOf(WrappedStoryKind.Intro, WrappedStoryKind.Summary), StoryBuilder.stories(data, config))
    }
}

class QuizBuilderTest {
    @Test
    fun alwaysThreeDistinctPositiveOptionsWithOneCorrect() {
        for (litres in listOf(1, 2, 7, 12, 25, 85, 99, 100, 640, 1320, 2050, 9999, 15000)) {
            val options = QuizBuilder.options(WrappedData.Fuel(litres))
            assertEquals("litres $litres", 3, options.size)
            assertEquals("litres $litres", 3, options.map { it.litres }.toSet().size)
            assertTrue("litres $litres", options.all { it.litres > 0 })
            assertEquals("litres $litres", listOf(litres), options.filter { it.isCorrect }.map { it.litres })
            assertEquals("litres $litres", options.map { it.litres }.sorted(), options.map { it.litres })
        }
    }

    @Test
    fun matchesIosForTheSameInput() {
        // Same algorithm on both platforms, so QA sees the same answers.
        assertEquals(listOf(1320, 2050, 2900), QuizBuilder.options(WrappedData.Fuel(1320)).map { it.litres })
    }

    @Test
    fun backendOptionsUsedWhenValid() {
        assertEquals(listOf(300, 500, 900), QuizBuilder.options(WrappedData.Fuel(500, quizOptions = listOf(300, 500, 900))).map { it.litres })
    }
}

class TierProgressTest {
    @Test
    fun progressTowardsNextTier() {
        val state = TierProgress(WrappedData.Sample.tier!!)
        assertEquals(TierProgress.Mode.Progress(25), state.mode)
        assertEquals(0.75f, state.fraction, 0.001f)
    }

    @Test
    fun topTier() {
        assertEquals(TierProgress.Mode.TopTier, TierProgress(WrappedData.SampleMinimal.tier!!).mode)
    }

    @Test
    fun missingNumbersDoNotInventProgress() {
        val tier = WrappedData.Tier(WrappedData.TierLevel("gold", "Gold"), WrappedData.TierLevel("platinum", "Platinum"))
        assertEquals(TierProgress.Mode.Unknown, TierProgress(tier).mode)
        assertFalse(TierProgress(tier).showsBar)
    }
}

class OfferFanTest {
    @Test
    fun favoriteIsMostUsedAndDrawnLast() {
        val fan = OfferFan(WrappedData.Sample.offers!!.top)
        assertEquals("Car wash", fan.favorite?.title)
        assertEquals("Car wash", fan.tickets.last().offer.title)
        assertTrue(fan.tickets.last().isFavorite)
        assertEquals(listOf(-13f, 0f, 13f), fan.tickets.map { it.rotation })
    }

    @Test
    fun atMostThreeTickets() {
        val offers = (1..6).map { WrappedData.Offer("O$it", "$it%", it) }
        assertEquals(3, OfferFan(offers).tickets.size)
    }
}
