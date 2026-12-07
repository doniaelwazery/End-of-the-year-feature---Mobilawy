package com.mobilawy.wrapped

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.mobilawy.wrapped.design.LocalReduceMotion
import com.mobilawy.wrapped.design.LocalWrappedFont
import com.mobilawy.wrapped.design.WColor
import com.mobilawy.wrapped.design.WText
import com.mobilawy.wrapped.design.rememberReduceMotion
import com.mobilawy.wrapped.player.SharePill
import com.mobilawy.wrapped.player.StoryChrome
import com.mobilawy.wrapped.player.StoryPlayerState
import com.mobilawy.wrapped.player.StoryPlayerState.PauseReason
import com.mobilawy.wrapped.share.ShareCardHost
import com.mobilawy.wrapped.share.WrappedSharer
import com.mobilawy.wrapped.share.rememberShareCapture
import com.mobilawy.wrapped.stories.FuelStory
import com.mobilawy.wrapped.stories.IntroStory
import com.mobilawy.wrapped.stories.LoyaltyStory
import com.mobilawy.wrapped.stories.OffersStory
import com.mobilawy.wrapped.stories.OilStory
import com.mobilawy.wrapped.stories.QuizStory
import com.mobilawy.wrapped.stories.RankStory
import com.mobilawy.wrapped.stories.ServicesStory
import com.mobilawy.wrapped.stories.SummaryStory
import com.mobilawy.wrapped.stories.SuspenseStory
import com.mobilawy.wrapped.stories.TierStory
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * The full-screen Wrapped experience. Show it edge-to-edge (e.g. its own Activity
 * with `enableEdgeToEdge()`, or a full-screen destination).
 *
 * Controls: tap the right side for the next story, the left 30% to go back,
 * hold to pause, swipe down or press Back to close.
 */
@Composable
fun WrappedScreen(
    data: WrappedData,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    config: WrappedConfig = WrappedConfig(),
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val currentOnEvent by rememberUpdatedState(config.onEvent)
    val currentOnClose by rememberUpdatedState(onClose)

    val kinds = remember(data, config.isQuizEnabled, config.rankRevealThreshold) { StoryBuilder.stories(data, config) }
    val player = remember(kinds) { StoryPlayerState(kinds) { currentOnEvent(it) } }
    val format = remember(data.currency, context) { WrappedFormatter(context.resources, data.currency) }
    val showsRank = remember(data, config.rankRevealThreshold) { StoryBuilder.showsRank(data, config) }
    val capture = rememberShareCapture()
    val gestures = remember { GestureFlags() }

    val shareLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        player.emit(WrappedEvent.ShareFinished)
        player.resume(PauseReason.Sharing)
    }

    fun close() {
        player.emit(WrappedEvent.Closed(player.current))
        currentOnClose()
    }

    fun share(from: WrappedStoryKind) {
        player.emit(WrappedEvent.ShareTapped(from))
        player.pause(PauseReason.Sharing)
        scope.launch {
            val uri = runCatching { WrappedSharer.saveImage(context, capture.bitmap(), data.year) }.getOrNull()
            if (uri == null) {
                player.resume(PauseReason.Sharing)
                return@launch
            }
            val text = format.string(R.string.wrapped_share_text, data.year.toString())
            shareLauncher.launch(WrappedSharer.chooserIntent(uri, text, data.shareLink))
        }
    }

    LaunchedEffect(player) { player.start() }
    LaunchedEffect(player, player.epoch, player.isPaused) { player.run() }
    LifecycleEventEffect(Lifecycle.Event.ON_PAUSE) { player.pause(PauseReason.Background) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { player.resume(PauseReason.Background) }
    BackHandler { close() }

    CompositionLocalProvider(
        LocalWrappedFont provides config.fontFamily,
        LocalReduceMotion provides rememberReduceMotion(),
    ) {
        Box(modifier.fillMaxSize().background(WColor.Night)) {
            // Invisible: lays out the share image so it can be captured on demand.
            ShareCardHost(capture, data, format, showsRank)

            Box(
                Modifier
                    .fillMaxSize()
                    .pointerInput(player) {
                        detectTapGestures(
                            onPress = {
                                gestures.suppressTap = false
                                val hold: Job = scope.launch {
                                    delay(260)
                                    gestures.held = true
                                    player.pause(PauseReason.Hold)
                                }
                                tryAwaitRelease()
                                hold.cancel()
                                if (gestures.held) {
                                    gestures.held = false
                                    gestures.suppressTap = true
                                    player.resume(PauseReason.Hold)
                                }
                            },
                            onTap = { offset ->
                                if (gestures.suppressTap) {
                                    gestures.suppressTap = false
                                } else {
                                    val back = offset.x < size.width * 0.3f
                                    // The quiz needs an answer and the summary is the end: only "back" works there.
                                    val blocked = !back && (player.current == WrappedStoryKind.Quiz || player.isLast)
                                    if (!blocked) {
                                        if (back) player.previous() else player.next()
                                    }
                                }
                            },
                        )
                    }
                    .pointerInput(Unit) {
                        var dragged = 0f
                        detectVerticalDragGestures(
                            onDragStart = { dragged = 0f },
                            onDragEnd = { if (dragged > 120.dp.toPx()) close() },
                        ) { _, dy -> dragged += dy }
                    },
            ) {
                AnimatedContent(
                    targetState = StoryKey(player.epoch, player.current),
                    transitionSpec = { fadeIn(tween(250)) togetherWith fadeOut(tween(250)) },
                    label = "story",
                ) { key ->
                    val ctx = StoryContext(
                        data = data,
                        format = format,
                        showsRank = showsRank,
                        next = { player.next() },
                        replay = { player.replay() },
                        share = { share(key.kind) },
                        quizAnswered = { player.emit(WrappedEvent.QuizAnswered(it)) },
                    )
                    Story(key.kind, ctx)
                }
            }

            Column(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
                StoryChrome(player, format.year(data.year), onClose = { close() }, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.weight(1f))
                AnimatedVisibility(
                    visible = player.current.showsSharePill,
                    enter = fadeIn(),
                    exit = fadeOut(),
                    modifier = Modifier.align(Alignment.CenterHorizontally).padding(bottom = 14.dp),
                ) {
                    SharePill(player.current.usesDarkInk, onClick = { share(player.current) })
                }
            }

            if (player.isHeld) {
                WText(
                    stringResource(R.string.wrapped_a11y_paused), 12f, color = Color.White,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .windowInsetsPadding(WindowInsets.safeDrawing)
                        .padding(top = 64.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.Black.copy(alpha = 0.45f))
                        .padding(horizontal = 12.dp, vertical = 4.dp),
                )
            }
        }
    }
}

@Composable
private fun Story(kind: WrappedStoryKind, ctx: StoryContext) {
    when (kind) {
        WrappedStoryKind.Intro -> IntroStory(ctx)
        WrappedStoryKind.Quiz -> QuizStory(ctx)
        WrappedStoryKind.Fuel -> FuelStory(ctx)
        WrappedStoryKind.Oil -> OilStory(ctx)
        WrappedStoryKind.Services -> ServicesStory(ctx)
        WrappedStoryKind.Loyalty -> LoyaltyStory(ctx)
        WrappedStoryKind.Tier -> TierStory(ctx)
        WrappedStoryKind.Offers -> OffersStory(ctx)
        WrappedStoryKind.Suspense -> SuspenseStory(ctx)
        WrappedStoryKind.Rank -> RankStory(ctx)
        WrappedStoryKind.Summary -> SummaryStory(ctx)
    }
}

private data class StoryKey(val epoch: Int, val kind: WrappedStoryKind)

private class GestureFlags {
    var held = false
    var suppressTap = false
}

/** What every story gets: the data, formatting and the actions it can trigger. */
internal class StoryContext(
    val data: WrappedData,
    val format: WrappedFormatter,
    val showsRank: Boolean,
    val next: () -> Unit,
    val replay: () -> Unit,
    val share: () -> Unit,
    val quizAnswered: (Boolean) -> Unit,
) {
    val year: String get() = format.year(data.year)
    val nextYear: String get() = format.year(data.year + 1)
}

@Preview(widthDp = 393, heightDp = 852)
@Composable
private fun WrappedScreenPreview() {
    WrappedScreen(WrappedData.Sample, onClose = {})
}
