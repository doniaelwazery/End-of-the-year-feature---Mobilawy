package com.mobilawy.wrapped.stories

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.keyframes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.mobilawy.wrapped.R
import com.mobilawy.wrapped.StoryContext
import com.mobilawy.wrapped.design.Confetti
import com.mobilawy.wrapped.design.Marquee
import com.mobilawy.wrapped.design.Sticker
import com.mobilawy.wrapped.design.StickerKind
import com.mobilawy.wrapped.design.StoryCanvas
import com.mobilawy.wrapped.design.WColor
import com.mobilawy.wrapped.design.WEasing
import com.mobilawy.wrapped.design.WText
import com.mobilawy.wrapped.design.at
import com.mobilawy.wrapped.design.cssLinear
import com.mobilawy.wrapped.design.highlighted
import com.mobilawy.wrapped.design.marqueeText
import com.mobilawy.wrapped.design.outline
import com.mobilawy.wrapped.design.pop
import com.mobilawy.wrapped.design.rememberAppear
import com.mobilawy.wrapped.design.rememberClock
import com.mobilawy.wrapped.design.rise
import com.mobilawy.wrapped.design.seconds
import com.mobilawy.wrapped.player.ShareIcon
import com.mobilawy.wrapped.player.tappable
import com.mobilawy.wrapped.share.StatTile
import com.mobilawy.wrapped.share.summaryStats
import kotlin.math.cos
import kotlinx.coroutines.delay

/** 9 · Suspense: a breathing colour orb and "you ranked…" with blinking dots. */
@Composable
internal fun SuspenseStory(ctx: StoryContext) {
    val clock = rememberClock()
    StoryCanvas(WColor.Night) {
        Box(
            Modifier
                .at(-72.5f, 146)
                .requiredSize(520.dp)
                .graphicsLayer {
                    val phase = (clock.seconds % 3.2f) / 3.2f
                    val s = 0.85f - 0.15f * cos(phase * 2f * Math.PI.toFloat())
                    scaleX = s
                    scaleY = s
                    rotationZ = phase * 360f
                    alpha = 0.55f
                }
                .blur(60.dp)
                .clip(CircleShape)
                .background(
                    // Blur needs Android 12+; older phones get a soft radial glow instead.
                    if (android.os.Build.VERSION.SDK_INT >= 31) {
                        Brush.sweepGradient(listOf(WColor.Electric, WColor.Red, WColor.Yellow, WColor.Green, WColor.Electric))
                    } else {
                        Brush.radialGradient(listOf(WColor.Electric, WColor.Red.copy(alpha = 0.5f), Color.Transparent))
                    },
                ),
        )
        Column(Modifier.at(24, 320).width(327.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(22.dp)) {
            WText(ctx.format.string(R.string.wrapped_suspense_title), 30f, color = Color.White, tracking = -0.02f, lineHeight = 36f,
                align = TextAlign.Center, modifier = Modifier.rise())
            Canvas(Modifier.size(56.dp, 16.dp)) {
                for (i in 0 until 3) {
                    val wave = 0.5f - 0.5f * cos(((clock.seconds - i * 0.2f) * 2f * Math.PI).toFloat())
                    drawCircle(
                        Color.White.copy(alpha = 0.2f + 0.8f * wave),
                        radius = 6.dp.toPx() * (0.8f + 0.4f * wave),
                        center = Offset(6.dp.toPx() + i * 22.dp.toPx(), size.height / 2),
                    )
                }
            }
        }
    }
}

/** 10 · Rank: spinning rays, a burst slams in with "TOP 5%", the screen shakes, confetti flies. */
@Composable
internal fun RankStory(ctx: StoryContext) {
    val f = ctx.format
    val percent = ctx.data.rank?.topPercent ?: return
    val clock = rememberClock()
    val haptics = LocalHapticFeedback.current
    val shake = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        delay(450)
        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        delay(150)
        shake.animateTo(0f, keyframes {
            durationMillis = 350
            -5f at 70
            5f at 140
            -3f at 210
            2f at 280
        })
    }
    val stripes = remember {
        (0 until 36).flatMap { i ->
            val a = i / 36f
            val b = (i + 0.5f) / 36f
            val c = (i + 1) / 36f
            listOf(a to WColor.Orange, b to WColor.Orange, b to WColor.Yellow, c to WColor.Yellow)
        }.toTypedArray()
    }

    StoryCanvas(WColor.Yellow) {
        Box(Modifier.fillMaxSize().graphicsLayer { translationX = shake.value.dp.toPx() }) {
            Box(
                Modifier
                    .at(-362.5f, -170)
                    .requiredSize(1100.dp)
                    .graphicsLayer {
                        rotationZ = clock.seconds / 22f * 360f
                        alpha = 0.9f
                    }
                    .clip(CircleShape)
                    .background(Brush.sweepGradient(*stripes)),
            )
            Eyebrow(f.string(R.string.wrapped_rank_eyebrow), WColor.Navy, Modifier.at(0, 112).width(375.dp), align = TextAlign.Center)

            val slam = rememberAppear(150, 900, WEasing.Spring)
            val label = f.string(R.string.wrapped_rank_a11y, f.number(percent))
            Box(
                Modifier
                    .at(22.5f, 215)
                    .size(330.dp)
                    .semantics { contentDescription = label }
                    .graphicsLayer {
                        val v = slam.value
                        val s = 2.6f - 1.6f * v
                        scaleX = s
                        scaleY = s
                        rotationZ = -20f * (1f - v)
                        alpha = v.coerceIn(0f, 1f)
                    },
                contentAlignment = Alignment.Center,
            ) {
                Sticker(StickerKind.Star, Modifier.fillMaxSize(), color = WColor.Red)
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    WText(f.string(R.string.wrapped_rank_top), 16f, color = Color.White, tracking = 0.12f)
                    WText(f.string(R.string.wrapped_rank_value, f.number(percent)), 104f, color = Color.White, tracking = -0.05f,
                        lineHeight = 90f, maxLines = 1, softWrap = false)
                }
            }

            Column(Modifier.at(24, 590).width(327.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                WText(f.string(R.string.wrapped_rank_caption, ctx.year), 26f, color = WColor.Navy, tracking = -0.02f, lineHeight = 30f,
                    align = TextAlign.Center, modifier = Modifier.rise(1000))
                WText(f.string(R.string.wrapped_rank_basis), 13f, color = WColor.Navy.copy(alpha = 0.8f), lineHeight = 18f,
                    align = TextAlign.Center, modifier = Modifier.rise(1200))
            }
        }
        Confetti(Modifier.size(375.dp, 812.dp))
    }
}

/** 11 · Summary: the shareable year card plus "Share My Wrapped" and "Watch Again". */
@Composable
internal fun SummaryStory(ctx: StoryContext) {
    val f = ctx.format
    val stats = remember(ctx.data) { summaryStats(ctx.data, f) }
    val headline = ctx.data.rank?.takeIf { ctx.showsRank }
        ?.let { f.string(R.string.wrapped_summary_whoRank, ctx.data.user.firstName, f.number(it.topPercent)) }
        ?: f.string(R.string.wrapped_summary_who, ctx.data.user.firstName, ctx.year)

    StoryCanvas(cssLinear(160f, listOf(WColor.Violet, WColor.Blue, WColor.Electric))) {
        val stroke = outline(2f)
        Column(
            Modifier
                .at(-110, 60)
                .requiredWidth(595.dp)
                .graphicsLayer {
                    rotationZ = -9f
                    alpha = 0.18f
                },
        ) {
            Marquee(20_000, Modifier.height(92.dp)) {
                WText(marqueeText(f.string(R.string.wrapped_marquee_yearWrapped, ctx.year)), 90f, color = Color.White, tracking = -0.04f,
                    lineHeight = 92f, maxLines = 1, softWrap = false)
            }
            Marquee(16_000, Modifier.height(92.dp), reversed = true) {
                WText(marqueeText(f.string(R.string.wrapped_marquee_fullTank)), 90f, color = Color.White, tracking = -0.04f,
                    lineHeight = 92f, maxLines = 1, softWrap = false, drawStyle = stroke)
            }
        }

        val cardIn = rememberAppear(100, 900, WEasing.Spring)
        Column(
            Modifier
                .at(20, 124)
                .width(335.dp)
                .graphicsLayer {
                    val v = cardIn.value
                    translationY = (1f - v) * 80.dp.toPx()
                    rotationZ = -6f * (1f - v)
                    val s = 0.9f + 0.1f * v
                    scaleX = s
                    scaleY = s
                    alpha = v.coerceIn(0f, 1f)
                }
                .shadow(30.dp, RoundedCornerShape(26.dp))
                .clip(RoundedCornerShape(26.dp))
                .background(WColor.Night)
                .padding(18.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(painterResource(R.drawable.wrapped_logo_white), contentDescription = "Mobilawy", modifier = Modifier.height(22.dp))
                Spacer(Modifier.weight(1f))
                WText(f.string(R.string.wrapped_summary_tag, ctx.year), 11f, color = WColor.Yellow, tracking = 0.14f)
            }
            WText(highlighted(headline, emphasis = WColor.Yellow), 26f, color = Color.White, tracking = -0.02f, lineHeight = 28f,
                modifier = Modifier.padding(top = 14.dp, bottom = 12.dp))
            StatsGrid(stats, spacing = 10f, animated = true, compact = false)
        }

        Column(Modifier.at(20, 640).width(335.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .tappable(onClick = ctx.share)
                    .clip(RoundedCornerShape(25.dp))
                    .background(Color.White),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            ) {
                ShareIcon(WColor.Blue, Modifier.size(15.dp))
                WText(f.string(R.string.wrapped_summary_share), 15f, color = WColor.Blue)
            }
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .tappable(onClick = ctx.replay)
                    .border(1.5.dp, Color.White, RoundedCornerShape(25.dp)),
                contentAlignment = Alignment.Center,
            ) {
                WText(f.string(R.string.wrapped_summary_replay), 15f, color = Color.White)
            }
        }
    }
}

/** Tiles in rows of two (an odd last one stretches), with the wide "offers" tile last. */
@Composable
internal fun StatsGrid(stats: com.mobilawy.wrapped.share.SummaryStats, spacing: Float, animated: Boolean, compact: Boolean) {
    Column(verticalArrangement = Arrangement.spacedBy(spacing.dp)) {
        stats.cells.chunked(2).forEachIndexed { row, pair ->
            Row(horizontalArrangement = Arrangement.spacedBy(spacing.dp)) {
                pair.forEachIndexed { column, tile ->
                    val order = row * 2 + column
                    StatTile(tile, wide = false, compact = compact,
                        modifier = Modifier.weight(1f).then(if (animated) Modifier.pop(300 + order * 80, 0f, 500) else Modifier))
                }
            }
        }
        stats.wide?.let {
            StatTile(it, wide = true, compact = compact,
                modifier = Modifier.fillMaxWidth().then(if (animated) Modifier.pop(300 + stats.cells.size * 80, 0f, 500) else Modifier))
        }
    }
}
