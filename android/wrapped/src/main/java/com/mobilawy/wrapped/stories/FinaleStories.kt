package com.mobilawy.wrapped.stories

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.mobilawy.wrapped.R
import com.mobilawy.wrapped.StoryContext
import com.mobilawy.wrapped.WrappedData
import com.mobilawy.wrapped.WrappedFormatter
import com.mobilawy.wrapped.design.Confetti
import com.mobilawy.wrapped.design.Fireworks
import com.mobilawy.wrapped.design.Pose
import com.mobilawy.wrapped.design.Sticker
import com.mobilawy.wrapped.design.StickerKind
import com.mobilawy.wrapped.design.StoryCanvas
import com.mobilawy.wrapped.design.WColor
import com.mobilawy.wrapped.design.WEasing
import com.mobilawy.wrapped.design.WText
import com.mobilawy.wrapped.design.at
import com.mobilawy.wrapped.design.cssLinear
import com.mobilawy.wrapped.design.fittedSize
import com.mobilawy.wrapped.design.keyframes
import com.mobilawy.wrapped.design.place
import com.mobilawy.wrapped.design.pop
import com.mobilawy.wrapped.design.posed
import com.mobilawy.wrapped.design.rise
import com.mobilawy.wrapped.design.softShadow
import kotlinx.coroutines.delay

/** 11 · Suspense: a breathing colour orb and "you ranked…" with blinking dots. */
@Composable
internal fun SuspenseStory(ctx: StoryContext) {
    StoryCanvas(WColor.Night) {
        // 520pt circle in a larger box, so the blur is not cut off.
        Box(
            Modifier.place(-262.5f, -44f, 900f, 900f).posed { time ->
                val v = time.phase(0f, 3.2f)?.let { keyframes(it, WEasing.InOut, 0f to 0f, 0.5f to 1f, 1f to 0f) }
                if (v == null) Pose(opacity = 0.55f) else Pose(scale = 0.7f + 0.3f * v, rotation = 180f * v, opacity = 0.55f)
            },
            contentAlignment = Alignment.Center,
        ) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                Box(
                    Modifier
                        .size(520.dp)
                        // CSS blur(60px): Android turns a radius of 103 into the same softness.
                        .blur(103.dp, BlurredEdgeTreatment.Unbounded)
                        .drawBehind {
                            // CSS conic gradients start at the top; sweepGradient starts at the right.
                            rotate(-90f) {
                                drawCircle(Brush.sweepGradient(listOf(WColor.Electric, WColor.Red, WColor.Yellow, WColor.Green, WColor.Electric)))
                            }
                        },
                )
            } else {
                // Blur needs Android 12. Older phones get a soft radial glow.
                Box(Modifier.size(640.dp).background(
                    Brush.radialGradient(listOf(WColor.Electric, WColor.Red.copy(alpha = 0.5f), WColor.Red.copy(alpha = 0f))), CircleShape))
            }
        }

        Column(Modifier.at(24, 320).width(327.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(22.dp)) {
            WText(ctx.format.string(R.string.wrapped_suspense_title), 30f, color = Color.White, tracking = -0.02f, lineHeight = 36f,
                align = TextAlign.Center, modifier = Modifier.rise())
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                for (index in 0 until 3) {
                    Box(
                        Modifier
                            .size(12.dp)
                            .posed { time ->
                                val v = time.phase(0.2f * index, 1f)?.let { keyframes(it, WEasing.InOut, 0f to 0f, 0.5f to 1f, 1f to 0f) }
                                if (v == null) Pose() else Pose(scale = 0.8f + 0.4f * v, opacity = 0.2f + 0.8f * v)
                            }
                            .background(Color.White, CircleShape),
                    )
                }
            }
        }
    }
}

/** repeating-conic-gradient(orange 0 10deg, yellow 10deg 20deg) */
private val rays = (0 until 18).flatMap { i ->
    listOf(i / 18f to WColor.Orange, (i + 0.5f) / 18f to WColor.Orange, (i + 0.5f) / 18f to WColor.Yellow, (i + 1) / 18f to WColor.Yellow)
}.toTypedArray()

/**
 * 12 · Rank: spinning rays, a star burst slams in with "TOP 5%", the screen
 * shakes, confetti flies and the phone gives a haptic tap.
 */
@Composable
internal fun RankStory(ctx: StoryContext) {
    val f = ctx.format
    val percent = ctx.data.rank?.topPercent ?: return
    val haptics = LocalHapticFeedback.current
    LaunchedEffect(Unit) {
        // Lands with the star burst.
        delay(450)
        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
    }

    StoryCanvas(WColor.Yellow) {
        Box(
            Modifier.place(0f, 0f, 375f, 812f).posed { time ->
                val p = time.progress(0.6f, 0.35f)
                Pose(
                    x = keyframes(p, WEasing.Linear, 0f to 0f, 0.2f to -5f, 0.4f to 5f, 0.6f to -3f, 0.8f to 2f, 1f to 0f),
                    y = keyframes(p, WEasing.Linear, 0f to 0f, 0.2f to 3f, 0.4f to -3f, 0.6f to 2f, 0.8f to -1f, 1f to 0f),
                )
            },
        ) {
            Box(
                Modifier
                    .place(-362.5f, -170f, 1100f, 1100f)
                    .posed { Pose(rotation = 360f * (it.phase(0f, 22f) ?: 0f), opacity = 0.9f) }
                    .background(Brush.sweepGradient(*rays), CircleShape),
            )
            Eyebrow(f.string(R.string.wrapped_rank_eyebrow), WColor.Navy, Modifier.at(0, 112).width(375.dp).rise(), align = TextAlign.Center)

            val value = f.string(R.string.wrapped_rank_value, f.number(percent))
            val description = f.string(R.string.wrapped_rank_a11y, f.number(percent))
            Box(
                Modifier
                    .place(22.5f, 215f, 330f, 330f)
                    .posed { time ->
                        val p = time.progress(0.15f, 0.9f)
                        val ease = WEasing.Slam
                        Pose(
                            scale = keyframes(p, ease, 0f to 2.6f, 0.55f to 0.92f, 0.75f to 1.05f, 1f to 1f),
                            rotation = keyframes(p, ease, 0f to -20f, 0.55f to 4f, 0.75f to -2f, 1f to 0f),
                            opacity = keyframes(p, ease, 0f to 0f, 0.55f to 1f, 1f to 1f),
                        )
                    }
                    .clearAndSetSemantics { contentDescription = description },
                contentAlignment = Alignment.Center,
            ) {
                Sticker(StickerKind.Star, Modifier.fillMaxSize(), color = WColor.Red)
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    WText(f.string(R.string.wrapped_rank_top), 16f, color = Color.White, tracking = 0.12f)
                    WText(value, fittedSize(value, 104f, 230f, -0.05f), color = Color.White, tracking = -0.05f, lineHeight = 90f, softWrap = false)
                }
            }

            Column(Modifier.at(24, 590).width(327.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                WText(f.string(R.string.wrapped_rank_caption, ctx.year), 26f, color = WColor.Navy, tracking = -0.02f, lineHeight = 30f,
                    align = TextAlign.Center, modifier = Modifier.rise(1f))
                WText(f.string(R.string.wrapped_rank_basis), 13f, color = WColor.Navy, lineHeight = 18f, align = TextAlign.Center, modifier = Modifier.rise(1.2f))
            }
        }
        Confetti(Modifier.place(0f, 0f, 375f, 812f))
    }
}

internal val SummaryBackground = cssLinear(180f, listOf(Color(0xFF0A2A6B), WColor.Navy))

/** 13 · Summary: the year on one screen, plus "Share My Wrap-up" and "Watch Again". */
@Composable
internal fun SummaryStory(ctx: StoryContext) {
    val f = ctx.format
    StoryCanvas(SummaryBackground) {
        SummaryHeader(ctx.data, f, ctx.showsRank, isAnimated = true, modifier = Modifier.at(0, 140).width(375.dp))
        SummaryGrid(remember(ctx.data) { summaryTiles(ctx.data, f) }, spacing = 12f, isAnimated = true, modifier = Modifier.at(24, 353))
        WText(f.string(R.string.wrapped_summary_tagline, ctx.nextYear), 14f, color = Color.White, lineHeight = 17f, align = TextAlign.Center,
            modifier = Modifier.at(0, 608).width(375.dp).rise(1f))
        Column(Modifier.at(20, 650), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            StoryButton(f.string(R.string.wrapped_summary_share), ctx.share)
            StoryButton(f.string(R.string.wrapped_summary_replay), ctx.replay, filled = false)
        }
    }
}

/**
 * "Karim · 2026 Wrap-up / You're in the top / 5% / of Mobilawy drivers in 2026".
 * Without a rank to show: "Your 2026 on the road". Not animated on the share image.
 */
@Composable
internal fun SummaryHeader(data: WrappedData, format: WrappedFormatter, showsRank: Boolean, isAnimated: Boolean, modifier: Modifier) {
    val year = format.year(data.year)

    @Composable
    fun Modifier.riseIn(delay: Float) = if (isAnimated) rise(delay) else this

    @Composable
    fun Modifier.popIn(delay: Float) = if (isAnimated) pop(delay) else this

    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        WText(format.string(R.string.wrapped_summary_who, data.user.firstName, year), 13f, color = Color.White, lineHeight = 16f,
            modifier = Modifier.riseIn(0f))
        val rank = data.rank
        if (showsRank && rank != null) {
            WText(format.string(R.string.wrapped_summary_top), 26f, color = Color.White, tracking = -0.02f, lineHeight = 32f,
                modifier = Modifier.padding(top = 10.dp).riseIn(0.1f))
            WText(format.string(R.string.wrapped_rank_value, format.number(rank.topPercent)), 96f, color = WColor.Yellow, lineHeight = 100f, softWrap = false,
                modifier = Modifier.padding(top = 4.dp).popIn(0.25f))
            WText(format.string(R.string.wrapped_rank_caption, year), 14f, color = Color.White, weight = FontWeight.Normal, lineHeight = 17f,
                modifier = Modifier.padding(top = 6.dp).riseIn(0.4f))
        } else {
            WText(format.string(R.string.wrapped_summary_noRank, year), 44f, color = WColor.Yellow, tracking = -0.02f, lineHeight = 50f,
                align = TextAlign.Center, modifier = Modifier.padding(top = 26.dp).width(300.dp).popIn(0.25f))
        }
    }
}

/** One coloured box of the summary. */
internal data class SummaryTile(val id: String, val label: String, val value: String, val background: Color, val foreground: Color)

/** Boxes whose value is missing or zero are not made. No money: this is on the shared image. */
internal fun summaryTiles(data: WrappedData, f: WrappedFormatter): List<SummaryTile> = buildList {
    val oil = data.oil?.changes ?: 0
    if (oil > 0) add(SummaryTile("oil", f.string(R.string.wrapped_summary_oil), f.number(oil), WColor.Yellow, WColor.Navy))
    val fills = data.fuel?.fills ?: 0
    if (fills > 0) {
        val grade = data.fuel?.grade.orEmpty()
        val label = if (grade.isEmpty()) f.string(R.string.wrapped_fuel_fillsNoGrade) else f.string(R.string.wrapped_fuel_fills, grade)
        add(SummaryTile("fuel", label.replaceFirstChar { it.uppercase() }, f.number(fills), WColor.Orange, Color.White))
    }
    val points = data.loyalty?.pointsEarned ?: 0
    if (points > 0) add(SummaryTile("points", f.string(R.string.wrapped_summary_points), f.number(points), WColor.Electric, Color.White))
    val km = data.odometer?.km ?: 0
    if (km > 0) add(SummaryTile("km", f.string(R.string.wrapped_summary_km), f.number(km), WColor.Green, Color.White))
}

/** Up to 2 × 2 boxes. */
@Composable
internal fun SummaryGrid(tiles: List<SummaryTile>, spacing: Float, isAnimated: Boolean, modifier: Modifier) {
    Box(modifier.size((316 + spacing).dp, (184 + spacing).dp)) {
        tiles.forEachIndexed { index, tile ->
            val place = Modifier.at((index % 2) * (158 + spacing), (index / 2) * (92 + spacing))
            Column(
                (if (isAnimated) place.pop(0.5f + 0.1f * index, duration = 0.6f) else place)
                    .size(158.dp, 92.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(tile.background)
                    .semantics(mergeDescendants = true) { }
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                WText(tile.label, fittedSize(tile.label, 13f, 126f), color = tile.foreground, lineHeight = 16f, softWrap = false)
                WText(tile.value, fittedSize(tile.value, 30f, 126f, -0.02f), color = tile.foreground, tracking = -0.02f, lineHeight = 37f, softWrap = false)
            }
        }
    }
}

/** 14 · Happy 2027: fireworks, the new year echoed three times and a random wish in English and Arabic. */
@Composable
internal fun NewYearStory(ctx: StoryContext) {
    val f = ctx.format
    val wish = remember(ctx.data) { wishes(ctx).random() }

    StoryCanvas(Brush.verticalGradient(listOf(WColor.Electric, WColor.Violet))) {
        Fireworks(Modifier.place(0f, 0f, 375f, 812f))
        EchoNumber(ctx.nextYear, 120f)
        WText(f.string(R.string.wrapped_newYear_title, ctx.nextYear), 34f, color = Color.White, tracking = -0.02f, lineHeight = 40f,
            modifier = Modifier.at(24, 466).width(327.dp).rise(0.5f))

        Column(
            Modifier
                .at(24, 520)
                .width(327.dp)
                .pop(0.6f, -1.5f)
                .softShadow(Color.Black.copy(alpha = 0.22f), blur = 20f, y = 14f, corner = 20f)
                .clip(RoundedCornerShape(20.dp))
                .background(Color.White)
                .semantics(mergeDescendants = true) { }
                .padding(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            WText(wish.en, 17f, color = WColor.Navy, lineHeight = 24f)
            if (!wish.ar.isNullOrEmpty()) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    WText(wish.ar, 16f, color = WColor.Blue, lineHeight = 26f, modifier = Modifier.fillMaxWidth())
                }
            }
        }

        StoryButton(f.string(R.string.wrapped_newYear_share), ctx.share, Modifier.at(20, 718), height = 48f, fontSize = 16f)
    }
}

/** The backend's wishes, or the four built-in ones. */
private fun wishes(ctx: StoryContext): List<WrappedData.Wish> {
    ctx.data.wishes?.takeIf { it.isNotEmpty() }?.let { return it }
    val f = ctx.format
    val arabicYear = f.arabicYear(ctx.data.year + 1)
    return listOf(
        R.string.wrapped_wish_1_en to R.string.wrapped_wish_1_ar,
        R.string.wrapped_wish_2_en to R.string.wrapped_wish_2_ar,
        R.string.wrapped_wish_3_en to R.string.wrapped_wish_3_ar,
        R.string.wrapped_wish_4_en to R.string.wrapped_wish_4_ar,
    ).map { (en, ar) -> WrappedData.Wish(f.string(en, ctx.nextYear), f.string(ar, arabicYear)) }
}
