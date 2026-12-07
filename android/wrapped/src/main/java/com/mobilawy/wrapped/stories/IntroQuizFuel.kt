package com.mobilawy.wrapped.stories

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.mobilawy.wrapped.QuizBuilder
import com.mobilawy.wrapped.QuizOption
import com.mobilawy.wrapped.R
import com.mobilawy.wrapped.StoryContext
import com.mobilawy.wrapped.design.Marquee
import com.mobilawy.wrapped.design.RadialGlow
import com.mobilawy.wrapped.design.StickerKind
import com.mobilawy.wrapped.design.Sticker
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
import com.mobilawy.wrapped.design.rememberCountUp
import com.mobilawy.wrapped.design.rise
import com.mobilawy.wrapped.design.sticker
import com.mobilawy.wrapped.player.tappable
import kotlinx.coroutines.delay

/** 1 · Intro: tilted scrolling marquee rows, stickers, greeting and "Start the ride". */
@Composable
internal fun IntroStory(ctx: StoryContext) {
    val f = ctx.format
    StoryCanvas(cssLinear(160f, listOf(WColor.Electric, WColor.Blue, WColor.Violet))) {
        val rows = rememberAppear(0, 1000, WEasing.Out)
        Column(
            Modifier
                .at(-110, 108)
                .requiredWidth(595.dp)
                .graphicsLayer {
                    rotationZ = -9f
                    val s = 1.4f - 0.4f * rows.value
                    scaleX = s
                    scaleY = s
                    alpha = rows.value.coerceIn(0f, 1f)
                },
        ) {
            MarqueeRow(f.string(R.string.wrapped_marquee_wrapped, ctx.year), 16_000, false, null)
            MarqueeRow(f.string(R.string.wrapped_marquee_fullTank), 12_000, true, WColor.Yellow)
            MarqueeRow(f.string(R.string.wrapped_marquee_brand), 18_000, false, null)
            MarqueeRow(f.string(R.string.wrapped_marquee_onTheRoad), 14_000, true, WColor.White)
        }

        Sticker(StickerKind.Drop, Modifier.at(22, 404).size(64.dp).sticker(600, -14f))
        Sticker(StickerKind.Coin, Modifier.at(294, 408).size(58.dp).sticker(750, 12f))
        Sticker(StickerKind.Ticket, Modifier.at(270, 110).size(80.dp).sticker(900, -8f), color = WColor.Red)

        Column(Modifier.at(24, 492).width(327.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            WText(f.string(R.string.wrapped_intro_title, ctx.data.user.firstName, ctx.year), 34f,
                color = Color.White, tracking = -0.02f, lineHeight = 38f, modifier = Modifier.rise(500))
            WText(f.string(R.string.wrapped_intro_body), 15f, color = Color.White,
                weight = androidx.compose.ui.text.font.FontWeight.Normal, lineHeight = 21f, modifier = Modifier.rise(700))
        }

        Box(
            Modifier
                .at(24, 690)
                .rise(1000)
                .size(327.dp, 52.dp)
                .shadow(12.dp, RoundedCornerShape(26.dp))
                .clip(RoundedCornerShape(26.dp))
                .background(Color.White)
                .tappable(onClick = ctx.next),
            contentAlignment = Alignment.Center,
        ) {
            WText(f.string(R.string.wrapped_intro_cta), 16f, color = WColor.Blue)
        }
    }
}

@Composable
private fun MarqueeRow(word: String, durationMs: Int, reversed: Boolean, strokeColor: Color?) {
    val stroke = outline(2f)
    Marquee(durationMs, Modifier.height(76.dp), reversed) {
        WText(
            marqueeText(word), 72f, color = strokeColor ?: Color.White, tracking = -0.04f, lineHeight = 76f,
            maxLines = 1, softWrap = false, drawStyle = if (strokeColor != null) stroke else null,
        )
    }
}

/** 2 · Quiz: three answers, reveal on tap, then auto-advance to the fuel story. */
@Composable
internal fun QuizStory(ctx: StoryContext) {
    val f = ctx.format
    val options = remember(ctx.data.fuel) { ctx.data.fuel?.let(QuizBuilder::options).orEmpty() }
    var picked by rememberSaveable { mutableStateOf<Int?>(null) }
    val haptics = LocalHapticFeedback.current

    LaunchedEffect(picked) {
        if (picked != null) {
            delay(1500)
            ctx.next()
        }
    }

    StoryCanvas(background = {
        Box(Modifier.fillMaxSize().background(WColor.Yellow))
        RadialGlow(WColor.Orange, androidx.compose.ui.geometry.Offset(1f, 1f), 1.2f)
    }) {
        Column(Modifier.at(24, 124).width(327.dp)) {
            WText(f.string(R.string.wrapped_quiz_eyebrow).uppercase(), 12f, color = WColor.Navy, tracking = 0.16f,
                modifier = Modifier.padding(bottom = 8.dp).rise())
            WText(f.string(R.string.wrapped_quiz_question), 34f, color = WColor.Navy, tracking = -0.02f, lineHeight = 38f,
                modifier = Modifier.rise(150))
        }

        Sticker(StickerKind.Drop, Modifier.at(268, 262).size(86.dp).sticker(400, 14f), color = Color.White)

        Column(Modifier.at(24, 380).width(327.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            options.forEachIndexed { index, option ->
                QuizOptionButton(
                    option = option,
                    label = f.string(R.string.wrapped_quiz_option, f.number(option.litres)),
                    reveal = f.string(if (option.isCorrect) R.string.wrapped_quiz_right else R.string.wrapped_quiz_wrong),
                    picked = picked,
                    enterDelay = 300 + index * 120,
                    onPick = {
                        if (picked == null) {
                            picked = option.litres
                            ctx.quizAnswered(option.isCorrect)
                            haptics.performHapticFeedback(if (option.isCorrect) HapticFeedbackType.LongPress else HapticFeedbackType.TextHandleMove)
                        }
                    },
                )
            }
        }

        val hintAlpha by animateFloatAsState(if (picked == null) 0.7f else 0f, label = "hint")
        WText(f.string(R.string.wrapped_quiz_hint), 13f, color = WColor.Navy, align = TextAlign.Center,
            modifier = Modifier.at(0, 640).width(375.dp).rise(900).graphicsLayer { alpha = hintAlpha })
    }
}

@Composable
private fun QuizOptionButton(option: QuizOption, label: String, reveal: String, picked: Int?, enterDelay: Int, onPick: () -> Unit) {
    val answered = picked != null
    val isPicked = picked == option.litres
    val (fg, bg, border) = when {
        answered && option.isCorrect -> Triple(WColor.Yellow, WColor.Navy, WColor.Navy)
        answered && isPicked -> Triple(Color.White, WColor.Red, WColor.Red)
        answered -> Triple(WColor.Navy.copy(alpha = 0.35f), Color.Transparent, WColor.Navy.copy(alpha = 0.3f))
        else -> Triple(WColor.Navy, Color.Transparent, WColor.Navy)
    }
    val fgColor by animateColorAsState(fg, label = "fg")
    val bgColor by animateColorAsState(bg, label = "bg")
    val borderColor by animateColorAsState(border, label = "border")
    val scale by animateFloatAsState(if (answered && option.isCorrect) 1.04f else 1f, label = "scale")
    val enter = rememberAppear(enterDelay, 600, WEasing.Spring)
    val shake = remember { Animatable(0f) }
    LaunchedEffect(isPicked) {
        if (isPicked && !option.isCorrect) {
            shake.animateTo(0f, keyframes {
                durationMillis = 350
                -8f at 90
                8f at 260
            })
        }
    }

    Row(
        Modifier
            .graphicsLayer {
                translationX = (1f - enter.value) * 420.dp.toPx() + shake.value.dp.toPx()
                scaleX = scale
                scaleY = scale
            }
            .size(327.dp, 64.dp)
            .clip(RoundedCornerShape(32.dp))
            .background(bgColor)
            .border(2.5.dp, borderColor, RoundedCornerShape(32.dp))
            .tappable(onClick = onPick)
            .semantics { selected = isPicked }
            .padding(horizontal = 26.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        WText(label, 24f, color = fgColor, tracking = -0.02f)
        Spacer(Modifier.weight(1f))
        WText(reveal, 14f, color = fgColor, modifier = Modifier.graphicsLayer {
            alpha = if (answered && (option.isCorrect || isPicked)) 1f else 0f
        })
    }
}

/** 3 · Fuel: the litres number echoed three times, a fun comparison and up to three chips. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun FuelStory(ctx: StoryContext) {
    val f = ctx.format
    val fuel = ctx.data.fuel ?: return
    val number = f.number(fuel.litres)

    StoryCanvas(Brush.verticalGradient(listOf(WColor.Red, WColor.DarkRed))) {
        val a = rememberAppear(0, 700, WEasing.Out)
        val b = rememberAppear(120, 700, WEasing.Out)
        val c = rememberAppear(240, 700, WEasing.Out)
        val counted = rememberCountUp(fuel.litres, 1600, 0)
        val description = f.string(R.string.wrapped_fuel_a11y, number)
        Column(
            Modifier.at(0, 150).width(375.dp).semantics { contentDescription = description },
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            EchoLine(number, outlined = true, Modifier.graphicsLayer { translationX = -(1f - a.value) * 420.dp.toPx(); alpha = 0.9f })
            EchoLine(f.number(counted), outlined = false, Modifier.graphicsLayer { translationX = (1f - b.value) * 420.dp.toPx() })
            EchoLine(number, outlined = true, Modifier.graphicsLayer { translationX = -(1f - c.value) * 420.dp.toPx(); alpha = 0.9f })
        }

        Column(Modifier.at(24, 502).width(327.dp), horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)) {
            WText(f.string(R.string.wrapped_fuel_unit), 30f, color = Color.White, tracking = -0.02f, lineHeight = 32f,
                align = TextAlign.Center, modifier = Modifier.rise(800))
            fuel.roadTrip?.takeIf { it.count > 0 }?.let { trip ->
                WText(
                    highlighted(f.plural(R.plurals.wrapped_fuel_roadTrips, trip.count, f.number(trip.count), trip.from, trip.to), bold = true),
                    15f, color = Color.White, weight = androidx.compose.ui.text.font.FontWeight.Normal, lineHeight = 21f,
                    align = TextAlign.Center, modifier = Modifier.rise(1000),
                )
            }
        }

        FlowRow(
            Modifier.at(20, 612).width(335.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            val chips = buildList {
                fuel.fillUps?.takeIf { it > 0 }?.let {
                    add(Chip(f.plural(R.plurals.wrapped_fuel_fillUps, it, f.number(it)), Color.White, WColor.Red, -3f))
                }
                fuel.favoriteGrade?.takeIf { it.isNotBlank() }?.let {
                    add(Chip(f.string(R.string.wrapped_fuel_favoriteGrade, it), WColor.Yellow, WColor.Navy, 2f))
                }
                fuel.peakMonth?.takeIf { it in 1..12 }?.let {
                    add(Chip(f.string(R.string.wrapped_fuel_peakMonth, f.month(it)), WColor.Navy, Color.White, -2f))
                }
            }
            chips.forEachIndexed { index, chip ->
                WText(chip.text, 14f, color = chip.foreground, modifier = Modifier
                    .pop(1400 + index * 150, chip.rotation, 600)
                    .clip(RoundedCornerShape(20.dp))
                    .background(chip.background)
                    .padding(horizontal = 14.dp, vertical = 8.dp))
            }
        }
    }
}

private data class Chip(val text: String, val background: Color, val foreground: Color, val rotation: Float)

@Composable
private fun EchoLine(text: String, outlined: Boolean, modifier: Modifier) {
    Box(modifier.height(112.dp), contentAlignment = Alignment.Center) {
        WText(
            text, 132f, color = if (outlined) Color.White else WColor.Yellow, tracking = -0.05f, lineHeight = 112f,
            maxLines = 1, softWrap = false, drawStyle = if (outlined) outline(2.5f) else null,
        )
    }
}
