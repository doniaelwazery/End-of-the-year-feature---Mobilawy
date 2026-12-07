package com.mobilawy.wrapped.stories

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.mobilawy.wrapped.R
import com.mobilawy.wrapped.StoryContext
import com.mobilawy.wrapped.design.ColumnShape
import com.mobilawy.wrapped.design.RadialGlow
import com.mobilawy.wrapped.design.CoinRain
import com.mobilawy.wrapped.design.StickerKind
import com.mobilawy.wrapped.design.Sticker
import com.mobilawy.wrapped.design.StoryCanvas
import com.mobilawy.wrapped.design.WColor
import com.mobilawy.wrapped.design.WEasing
import com.mobilawy.wrapped.design.WText
import com.mobilawy.wrapped.design.at
import com.mobilawy.wrapped.design.cssLinear
import com.mobilawy.wrapped.design.outline
import com.mobilawy.wrapped.design.rememberAppear
import com.mobilawy.wrapped.design.rememberClock
import com.mobilawy.wrapped.design.rememberCountUp
import com.mobilawy.wrapped.design.rise
import com.mobilawy.wrapped.design.seconds
import com.mobilawy.wrapped.design.sticker
import kotlin.math.max

/** 4 · Oil: big change count, three facts, a dipstick filling up and a Jan–Dec timeline. */
@Composable
internal fun OilStory(ctx: StoryContext) {
    val f = ctx.format
    val oil = ctx.data.oil ?: return

    StoryCanvas(background = {
        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(WColor.Green, WColor.DeepGreen))))
        RadialGlow(WColor.Mint, Offset(0.2f, 0.1f), 0.9f)
    }) {
        Eyebrow(f.string(R.string.wrapped_oil_eyebrow), WColor.Yellow, Modifier.at(24, 118))

        Row(Modifier.at(24, 140), verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            WText(f.number(rememberCountUp(oil.changes, 1200)), 190f, color = WColor.Yellow, tracking = -0.05f, lineHeight = 163f, maxLines = 1, softWrap = false)
            WText(f.plural(R.plurals.wrapped_oil_changes, oil.changes), 26f, color = Color.White, lineHeight = 30f,
                modifier = Modifier.padding(bottom = 6.dp).rise(300))
        }

        Column(Modifier.at(24, 338).width(196.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            val facts = buildList {
                oil.product?.takeIf { it.isNotBlank() }?.let { product ->
                    add(product to (oil.viscosity?.let { f.string(R.string.wrapped_oil_grade, it) } ?: f.string(R.string.wrapped_oil_productCaption)))
                }
                oil.litres?.takeIf { it > 0 }?.let {
                    add(f.string(R.string.wrapped_oil_litres_value, f.number(it)) to f.string(R.string.wrapped_oil_litres_caption, ctx.year))
                }
                oil.avgKmBetweenChanges?.takeIf { it > 0 }?.let {
                    add(f.string(R.string.wrapped_oil_km_value, f.number(it)) to f.string(R.string.wrapped_oil_km_caption))
                }
            }
            facts.forEachIndexed { index, (title, caption) ->
                Row(Modifier.height(IntrinsicSize.Min).rise(700 + index * 150)) {
                    Box(Modifier.width(3.dp).fillMaxHeight().background(WColor.Yellow))
                    Column(Modifier.padding(start = 12.dp)) {
                        WText(title, 20f, color = Color.White, lineHeight = 24f)
                        WText(caption, 13f, color = Color.White.copy(alpha = 0.85f), weight = FontWeight.Normal, lineHeight = 18f)
                    }
                }
            }
        }

        Dipstick(Modifier.at(276, 150))

        OilTimeline(oil.months.orEmpty(), ctx, Modifier.at(24, 646))
    }
}

@Composable
private fun Dipstick(modifier: Modifier) {
    val fill = rememberAppear(400, 2200, WEasing.Out)
    val clock = rememberClock()
    Box(modifier.size(70.dp, 470.dp)) {
        Box(
            Modifier
                .at(28, 52)
                .size(14.dp, 418.dp)
                .clip(RoundedCornerShape(7.dp))
                .background(Color.White.copy(alpha = 0.22f)),
        ) {
            Canvas(Modifier.align(Alignment.BottomStart).padding(bottom = 18.dp).size(14.dp, 120.dp)) {
                var x = -size.height
                while (x < size.width + size.height) {
                    drawLine(Color.White.copy(alpha = 0.45f), Offset(x, size.height), Offset(x + size.height, 0f), strokeWidth = 3.dp.toPx())
                    x += 8.dp.toPx()
                }
            }
            Box(
                Modifier
                    .align(Alignment.BottomStart)
                    .size(14.dp, 152.dp)
                    .graphicsLayer {
                        transformOrigin = TransformOrigin(0.5f, 1f)
                        scaleY = fill.value
                        alpha = 0.92f
                    }
                    .background(Brush.verticalGradient(0f to Color(0xFFFFD27A), 0.4f to WColor.Yellow, 1f to WColor.Orange)),
            )
        }
        Box(
            Modifier
                .at(7, 0)
                .size(56.dp)
                .shadow(7.dp, CircleShape)
                .border(9.dp, WColor.Yellow, CircleShape),
        )
        DipMark("MAX", Modifier.at(-48, 306))
        DipMark("MIN", Modifier.at(-48, 438))
        // Oil drip: grows at the tip, falls 50pt and fades, every 1.8s after 2.6s.
        Sticker(StickerKind.Drop, Modifier.at(29, 471).size(12.dp, 15.dp).graphicsLayer {
            val t = clock.seconds - 2.6f
            val phase = if (t < 0) 0f else (t % 1.8f) / 1.8f
            val grow = when {
                t < 0 || phase < 0.4f -> 0f
                phase < 0.5f -> (phase - 0.4f) * 10f
                else -> 1f
            }
            val fall = if (phase < 0.5f) 0f else (phase - 0.5f) / 0.5f
            scaleX = grow
            scaleY = grow
            translationY = 50.dp.toPx() * fall * fall
            alpha = if (grow == 0f) 0f else 1f - fall
        })
    }
}

@Composable
private fun DipMark(label: String, modifier: Modifier) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        WText(label, 11f, color = Color.White, tracking = 0.12f)
        Box(Modifier.size(14.dp, 2.dp).background(Color.White))
    }
}

@Composable
private fun OilTimeline(months: List<Int>, ctx: StoryContext, modifier: Modifier) {
    val f = ctx.format
    val valid = months.filter { it in 1..12 }.sorted()
    val line = rememberAppear(1000, 2000, WEasing.Out)
    val description = f.string(R.string.wrapped_oil_timeline_a11y, valid.joinToString(", ") { f.month(it) })
    Box(modifier.size(327.dp, 64.dp).semantics { contentDescription = description }) {
        Box(Modifier.at(0, 30).size(327.dp, 3.dp).clip(RoundedCornerShape(2.dp)).background(Color.White.copy(alpha = 0.3f))) {
            Box(Modifier.fillMaxSize().graphicsLayer {
                transformOrigin = TransformOrigin(0f, 0.5f)
                scaleX = line.value
            }.background(Color.White))
        }
        WText(f.shortMonth(1), 11f, color = Color.White.copy(alpha = 0.7f), modifier = Modifier.at(0, 42))
        WText(f.shortMonth(12), 11f, color = Color.White.copy(alpha = 0.7f), align = TextAlign.End, modifier = Modifier.at(0, 42).width(327.dp))
        valid.forEachIndexed { index, month ->
            val drop = rememberAppear(1400 + index * 400, 700, WEasing.Spring)
            // February ≈ 10%, June ≈ 44%, October ≈ 79%, like the prototype.
            val x = 327f * (0.01f + (month - 1) * 0.0866f) - 20f
            Column(
                Modifier.at(x, 2).width(40.dp).graphicsLayer {
                    translationY = -(1f - drop.value) * 70.dp.toPx()
                    alpha = drop.value.coerceIn(0f, 1f)
                },
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Sticker(StickerKind.Drop, Modifier.size(20.dp, 24.dp))
                WText(f.shortMonth(month), 11f, color = Color.White, modifier = Modifier.padding(top = 10.dp))
            }
        }
    }
}

/** 5 · Maintenance: ranked top services with bars, and the visits / spend total. */
@Composable
internal fun ServicesStory(ctx: StoryContext) {
    val f = ctx.format
    val services = ctx.data.services ?: return
    val top = services.top.take(4)
    val maxCount = max(1, top.maxOfOrNull { it.count } ?: 1)

    StoryCanvas(cssLinear(165f, 0f to WColor.Orange, 0.6f to WColor.LightOrange, 1f to Color(0xFFF39A30))) {
        Column(Modifier.at(24, 118).width(250.dp)) {
            Eyebrow(f.string(R.string.wrapped_services_eyebrow), WColor.Navy, Modifier.padding(bottom = 8.dp))
            WText(f.string(R.string.wrapped_services_title), 28f, color = Color.White, tracking = -0.02f, lineHeight = 32f, modifier = Modifier.rise(100))
        }
        Sticker(StickerKind.Wrench, Modifier.at(282, 120).size(74.dp).sticker(1000, 18f))

        val numberStroke = outline(2f)
        Column(Modifier.at(20, 186).width(335.dp), verticalArrangement = Arrangement.spacedBy(28.dp)) {
            top.forEachIndexed { index, service ->
                val delay = 400 + index * 150
                val slide = rememberAppear(delay, 700, WEasing.Spring)
                val bar = rememberAppear(delay + 350, 800, WEasing.Out)
                Row(
                    Modifier.graphicsLayer { translationX = (1f - slide.value) * 420.dp.toPx() },
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Box(Modifier.width(62.dp)) {
                        val n = f.number(index + 1)
                        if (index == 0) {
                            WText(n, 76f, color = WColor.Yellow, tracking = -0.05f, lineHeight = 70f)
                            WText(n, 76f, color = WColor.Navy, tracking = -0.05f, lineHeight = 70f, drawStyle = numberStroke)
                        } else {
                            WText(n, 76f, color = WColor.Navy, tracking = -0.05f, lineHeight = 70f)
                        }
                    }
                    Column {
                        WText(service.name, 20f, color = Color.White, lineHeight = 24f, maxLines = 1)
                        Row(Modifier.padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            val width = max(24f, 150f * service.count / maxCount)
                            Box(
                                Modifier
                                    .size(width.dp, 12.dp)
                                    .graphicsLayer {
                                        transformOrigin = TransformOrigin(0f, 0.5f)
                                        scaleX = bar.value
                                    }
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(WColor.Navy),
                            )
                            WText(f.string(R.string.wrapped_services_count, f.number(service.count)), 14f, color = Color.White)
                        }
                    }
                }
            }
        }

        val visits = f.number(services.visits)
        val total = services.spent?.takeIf { it > 0 }
            ?.let { f.plural(R.plurals.wrapped_services_total, services.visits, visits, f.money(it)) }
            ?: f.plural(R.plurals.wrapped_services_totalNoSpend, services.visits, visits)
        WText(total, 15f, color = Color.White, modifier = Modifier
            .at(24, 652)
            .rise(1500)
            .graphicsLayer { rotationZ = -2f }
            .clip(RoundedCornerShape(14.dp))
            .background(WColor.Navy)
            .padding(horizontal = 16.dp, vertical = 10.dp))
    }
}

/** 6 · Loyalty: points, coins and cashback as three columns growing up, with coins raining. */
@Composable
internal fun LoyaltyStory(ctx: StoryContext) {
    val f = ctx.format
    val loyalty = ctx.data.loyalty ?: return

    StoryCanvas(background = {
        Box(Modifier.fillMaxSize().background(WColor.Navy))
        RadialGlow(WColor.Electric.copy(alpha = 0.53f), Offset(0.5f, 0f), 0.85f)
    }) {
        CoinRain(Modifier.size(375.dp, 812.dp))

        Column(Modifier.at(24, 118).width(327.dp)) {
            Eyebrow(f.string(R.string.wrapped_loyalty_eyebrow), WColor.Yellow, Modifier.padding(bottom = 8.dp))
            WText(f.string(R.string.wrapped_loyalty_title), 28f, color = Color.White, tracking = -0.02f, lineHeight = 32f, modifier = Modifier.rise(100))
        }

        Row(Modifier.at(20, 222).size(335.dp, 470.dp), verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            val redeemed = loyalty.pointsRedeemed ?: 0
            LoyaltyColumn(
                Modifier.weight(1f), 430, 300, WColor.Electric, Color.White,
                f.string(R.string.wrapped_loyalty_points),
                if (redeemed > 0) f.string(R.string.wrapped_loyalty_points_caption, f.number(redeemed)) else f.string(R.string.wrapped_loyalty_points_captionNoRedeem),
            ) { WText(f.number(rememberCountUp(loyalty.pointsEarned, 1800)), 28f, color = Color.White, tracking = -0.03f, lineHeight = 30f, maxLines = 1) }
            LoyaltyColumn(
                Modifier.weight(1f), 300, 500, WColor.Yellow, WColor.Navy,
                f.string(R.string.wrapped_loyalty_coins), f.string(R.string.wrapped_loyalty_coins_caption),
            ) { WText(f.number(rememberCountUp(loyalty.coins, 1600)), 28f, color = WColor.Navy, tracking = -0.03f, lineHeight = 30f, maxLines = 1) }
            LoyaltyColumn(
                Modifier.weight(1f), 360, 700, WColor.Green, Color.White,
                f.string(R.string.wrapped_loyalty_money), f.string(R.string.wrapped_loyalty_money_caption),
            ) {
                Column {
                    WText(ctx.data.currency, 28f, color = Color.White, tracking = -0.03f, lineHeight = 30f)
                    WText(f.number(rememberCountUp(loyalty.cashback, 1700)), 28f, color = Color.White, tracking = -0.03f, lineHeight = 30f, maxLines = 1)
                }
            }
        }
    }
}

@Composable
private fun LoyaltyColumn(
    modifier: Modifier,
    height: Int,
    delayMs: Int,
    background: Color,
    foreground: Color,
    label: String,
    caption: String,
    value: @Composable () -> Unit,
) {
    val grow = rememberAppear(delayMs, 1000, WEasing.Spring)
    Column(
        modifier
            .height(height.dp)
            .graphicsLayer {
                transformOrigin = TransformOrigin(0.5f, 1f)
                scaleY = grow.value
            }
            .clip(ColumnShape())
            .background(background)
            .padding(horizontal = 12.dp, vertical = 14.dp),
    ) {
        WText(label.uppercase(), 12f, color = foreground, tracking = 0.12f, modifier = Modifier.padding(bottom = 6.dp))
        value()
        WText(caption, 12f, color = foreground, weight = FontWeight.Normal, lineHeight = 16f, modifier = Modifier.padding(top = 6.dp))
        Spacer(Modifier.weight(1f))
    }
}

/** Small uppercase label above story titles. */
@Composable
internal fun Eyebrow(text: String, color: Color, modifier: Modifier = Modifier, align: TextAlign = TextAlign.Start) {
    WText(text.uppercase(), 12f, color = color, tracking = 0.16f, align = align, modifier = modifier.rise())
}
