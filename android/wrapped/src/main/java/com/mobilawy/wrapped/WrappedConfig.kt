package com.mobilawy.wrapped

import androidx.compose.runtime.Immutable
import androidx.compose.ui.text.font.FontFamily

/**
 * Options for the Wrap-up. The defaults match the approved design.
 *
 * @param fontFamily The brand font (EMprint) with weights 400 and 600. The system font is used if not provided.
 * @param rankRevealThreshold The "Top 5%" story only shows when `topPercent` is at or under this value.
 * @param isQuizEnabled Turn both quizzes off without changing the backend.
 * @param onEvent Analytics hook. Called on the main thread.
 */
@Immutable
data class WrappedConfig(
    val fontFamily: FontFamily = FontFamily.Default,
    val rankRevealThreshold: Int = 25,
    val isQuizEnabled: Boolean = true,
    val onEvent: (WrappedEvent) -> Unit = {},
)

/** Events for analytics. */
sealed interface WrappedEvent {
    data class Opened(val storyCount: Int) : WrappedEvent
    data class StoryViewed(val kind: WrappedStoryKind, val index: Int) : WrappedEvent

    /**
     * Sent once per quiz. Remember it to show the small [WrappedBanner].
     */
    data class QuizAnswered(val kind: WrappedStoryKind, val correct: Boolean) : WrappedEvent
    data class ShareTapped(val from: WrappedStoryKind) : WrappedEvent
    /** The user came back from the share sheet. Android does not say which app was picked. */
    data object ShareFinished : WrappedEvent
    data object Replayed : WrappedEvent
    data object Completed : WrappedEvent
    data class Closed(val at: WrappedStoryKind) : WrappedEvent
}
