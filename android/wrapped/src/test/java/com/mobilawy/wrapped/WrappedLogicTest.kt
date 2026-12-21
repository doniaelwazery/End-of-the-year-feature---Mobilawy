package com.mobilawy.wrapped

import com.mobilawy.wrapped.design.StoryClock
import com.mobilawy.wrapped.design.StoryTime
import com.mobilawy.wrapped.design.WEasing
import com.mobilawy.wrapped.design.at
import com.mobilawy.wrapped.design.keyframes
import com.mobilawy.wrapped.player.StoryPlayerState
import com.mobilawy.wrapped.player.StoryPlayerState.PauseReason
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
    }

    @Test
    fun unknownFieldsAreIgnored() {
        WrappedData.decode("""{"year":2026,"currency":"EGP","user":{"firstName":"A"},"somethingNew":{"x":1}}""")
    }

    @Test
    fun monthlyAverage() {
        assertEquals(15, WrappedData.Fuel(180).perMonth)
        assertEquals(0, WrappedData.Fuel(5).perMonth)
    }
}

class StoryBuilderTest {
    private val config = WrappedConfig()

    @Test
    fun heavyUserSeesEveryStoryInOrder() {
        assertEquals(WrappedStoryKind.entries.toList(), StoryBuilder.stories(WrappedData.Sample, config))
        assertEquals(14, WrappedStoryKind.entries.size)
    }

    @Test
    fun lightUserOnlySeesStoriesWithData() {
        assertEquals(
            listOf(WrappedStoryKind.Intro, WrappedStoryKind.Time, WrappedStoryKind.FuelQuiz, WrappedStoryKind.Fuel, WrappedStoryKind.Summary, WrappedStoryKind.NewYear),
            StoryBuilder.stories(WrappedData.SampleMinimal, config),
        )
    }

    @Test
    fun rankHiddenAboveThreshold() {
        val data = WrappedData.Sample.copy(rank = WrappedData.Rank(40))
        assertFalse(WrappedStoryKind.Rank in StoryBuilder.stories(data, config))
        assertFalse(WrappedStoryKind.Suspense in StoryBuilder.stories(data, config))
        assertTrue(WrappedStoryKind.Rank in StoryBuilder.stories(data, WrappedConfig(rankRevealThreshold = 50)))
    }

    @Test
    fun quizzesCanBeTurnedOff() {
        val kinds = StoryBuilder.stories(WrappedData.Sample, WrappedConfig(isQuizEnabled = false))
        assertFalse(kinds.any { it.isQuiz })
        assertTrue(WrappedStoryKind.Fuel in kinds)
        assertTrue(WrappedStoryKind.Oil in kinds)
    }

    @Test
    fun zeroSectionsAreSkipped() {
        val data = WrappedData.Sample.copy(
            oil = WrappedData.Oil(0),
            odometer = WrappedData.Odometer(0),
            roadside = WrappedData.Roadside(0),
            loyalty = WrappedData.Loyalty(pointsEarned = 1520, cashback = 0),
        )
        val kinds = StoryBuilder.stories(data, config)
        for (kind in listOf(WrappedStoryKind.OilQuiz, WrappedStoryKind.Oil, WrappedStoryKind.Kilometres, WrappedStoryKind.Roadside, WrappedStoryKind.Loyalty)) {
            assertFalse(kind.name, kind in kinds)
        }
    }

    @Test
    fun newUserStillGetsIntroSummaryAndWish() {
        val data = WrappedData(year = 2026, currency = "EGP", user = WrappedData.User("New"))
        assertEquals(listOf(WrappedStoryKind.Intro, WrappedStoryKind.Summary, WrappedStoryKind.NewYear), StoryBuilder.stories(data, config))
    }

    @Test
    fun shareShowsOnlyOnTheAgreedStories() {
        assertEquals(
            listOf(WrappedStoryKind.Time, WrappedStoryKind.Car, WrappedStoryKind.Fuel, WrappedStoryKind.Oil,
                WrappedStoryKind.Kilometres, WrappedStoryKind.Roadside, WrappedStoryKind.Loyalty, WrappedStoryKind.Rank),
            WrappedStoryKind.entries.filter { it.showsSharePill },
        )
    }
}

class QuizBuilderTest {
    @Test
    fun alwaysThreeDistinctPositiveOptionsWithOneCorrect() {
        for (actual in listOf(1, 2, 3, 4, 7, 12, 25, 48, 85, 99, 100, 180, 640, 1320, 9999)) {
            val options = QuizBuilder.options(actual, null)
            assertEquals("$actual", 3, options.map { it.value }.toSet().size)
            assertTrue("$actual", options.all { it.value > 0 })
            assertEquals("$actual", listOf(actual), options.filter { it.isCorrect }.map { it.value })
            assertEquals("$actual", options.map { it.value }.sorted(), options.map { it.value })
        }
    }

    @Test
    fun backendOptionsUsedWhenValid() {
        assertEquals(listOf(120, 180, 200), QuizBuilder.options(180, listOf(120, 180, 200)).map { it.value })
    }

    @Test
    fun invalidBackendOptionsFallBack() {
        assertTrue(QuizBuilder.options(180, listOf(120, 200, 220)).any { it.value == 180 && it.isCorrect })
        assertEquals(3, QuizBuilder.options(180, listOf(180, 200)).size)
    }
}

class MotionTest {
    @Test
    fun curvesStartAndEndExactly() {
        for (ease in listOf(WEasing.Linear, WEasing.Ease, WEasing.Out, WEasing.Spring, WEasing.InOut)) {
            assertEquals(0f, ease.at(0f), 0f)
            assertEquals(1f, ease.at(1f), 0f)
        }
        assertTrue("The spring overshoots", WEasing.Spring.at(0.6f) > 1f)
    }

    @Test
    fun keyframesHitTheirStops() {
        val stops = arrayOf(0f to -180f, 0.7f to -44f, 0.85f to -55f, 1f to -52f)
        for ((at, value) in stops) assertEquals(value, keyframes(at, WEasing.Out, *stops), 0.01f)
    }

    @Test
    fun storyTime() {
        val time = StoryTime(2f, isStill = false)
        assertEquals(0.25f, time.progress(1f, 4f), 0.0001f)
        assertNull(time.phase(3f, 1f))
        assertEquals(0.5f, time.phase(0.5f, 1f)!!, 0.0001f)
        assertEquals("Reduce motion shows the final state", 1f, StoryClock(isStill = true).now.progress(5f, 1f), 0f)
    }
}

class StoryPlayerTest {
    private val events = mutableListOf<WrappedEvent>()
    private fun player(vararg kinds: WrappedStoryKind) = StoryPlayerState(kinds.toList()) { events += it }.also { it.start() }

    @Test
    fun navigationClampsAndEmitsEvents() {
        val player = player(WrappedStoryKind.Intro, WrappedStoryKind.Fuel, WrappedStoryKind.Summary)
        player.previous()
        assertEquals(0, player.index)
        repeat(3) { player.next() }
        assertEquals(WrappedStoryKind.Summary, player.current)
        assertEquals(WrappedEvent.Opened(3), events.first())
        assertTrue(WrappedEvent.Completed in events)
    }

    @Test
    fun movesOnWhenTheTimeIsUp() {
        val player = player(WrappedStoryKind.Intro, WrappedStoryKind.Summary)
        player.tick(6f)
        assertEquals(WrappedStoryKind.Intro, player.current)
        player.tick(0.6f)
        assertEquals(WrappedStoryKind.Summary, player.current)
    }

    @Test
    fun pauseFreezesProgressAndAnimations() {
        val player = player(WrappedStoryKind.Intro, WrappedStoryKind.Summary)
        player.tick(1f)
        player.pause(PauseReason.Hold)
        player.tick(3f)
        assertEquals(1f, player.clock.seconds, 0.0001f)
        player.pause(PauseReason.Sharing)
        player.resume(PauseReason.Hold)
        assertTrue("Still paused while the share sheet is open", player.isPaused)
        player.resume(PauseReason.Sharing)
        assertFalse(player.isPaused)
    }

    @Test
    fun quizWaitsForAnAnswerThenMovesOn() {
        val player = player(WrappedStoryKind.FuelQuiz, WrappedStoryKind.Summary)
        player.tick(60f)
        assertEquals(WrappedStoryKind.FuelQuiz, player.current)
        assertEquals(1f, player.progress, 0f)
        player.advance(2.2f)
        player.tick(2f)
        assertEquals(WrappedStoryKind.FuelQuiz, player.current)
        player.tick(0.3f)
        assertEquals(WrappedStoryKind.Summary, player.current)
    }
}
