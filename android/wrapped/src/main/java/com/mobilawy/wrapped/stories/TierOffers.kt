package com.mobilawy.wrapped.stories

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.StartOffset
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.mobilawy.wrapped.OfferFan
import com.mobilawy.wrapped.R
import com.mobilawy.wrapped.StoryContext
import com.mobilawy.wrapped.TierProgress
import com.mobilawy.wrapped.WrappedData
import com.mobilawy.wrapped.design.CouponShape
import com.mobilawy.wrapped.design.LocalReduceMotion
import com.mobilawy.wrapped.design.RadialGlow
import com.mobilawy.wrapped.design.StoryCanvas
import com.mobilawy.wrapped.design.WColor
import com.mobilawy.wrapped.design.WEasing
import com.mobilawy.wrapped.design.WText
import com.mobilawy.wrapped.design.at
import com.mobilawy.wrapped.design.cssLinear
import com.mobilawy.wrapped.design.rememberAppear
import com.mobilawy.wrapped.design.rememberClock
import com.mobilawy.wrapped.design.rememberCountUp
import com.mobilawy.wrapped.design.rise
import com.mobilawy.wrapped.design.seconds

/** 7 · Tier: the card flips in, a bar fills towards the next tier, and a nudge says how far is left. */
@Composable
internal fun TierStory(ctx: StoryContext) {
    val f = ctx.format
    val tier = ctx.data.tier ?: return
    val state = remember(tier) { TierProgress(tier) }

    StoryCanvas(background = {
        Box(Modifier.fillMaxSize().background(WColor.Navy))
        RadialGlow(WColor.Electric.copy(alpha = 0.55f), Offset(0.5f, 0.32f), 0.8f)
    }) {
        Column(Modifier.at(24, 118).width(327.dp)) {
            Eyebrow(f.string(R.string.wrapped_tier_eyebrow), WColor.Yellow, Modifier.padding(bottom = 8.dp))
            WText(f.string(R.string.wrapped_tier_title, tier.current.name), 28f, color = Color.White, tracking = -0.02f, lineHeight = 32f,
                modifier = Modifier.rise(100))
        }

        val flip = rememberAppear(200, 900, WEasing.Spring)
        TierCard(
            tier.current,
            ctx.data.user.cardName ?: ctx.data.user.firstName,
            f.string(R.string.wrapped_tier_card_a11y, tier.current.name),
            ctx,
            Modifier.at(37.5f, 206).graphicsLayer {
                rotationY = -80f * (1f - flip.value)
                cameraDistance = 12f * density
                val s = 0.8f + 0.2f * flip.value
                scaleX = s
                scaleY = s
                alpha = flip.value.coerceIn(0f, 1f)
            },
        )

        if (state.showsBar) TierBar(tier, state, ctx, Modifier.at(24, 426))

        Column(Modifier.at(24, 500).width(327.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            when (val mode = state.mode) {
                is TierProgress.Mode.Progress -> {
                    WText(f.number(mode.remaining), 76f, color = WColor.Yellow, tracking = -0.04f, lineHeight = 72f, modifier = Modifier.rise(2200))
                    WText(f.plural(R.plurals.wrapped_tier_remaining, mode.remaining, f.number(mode.remaining), tier.next?.name.orEmpty()),
                        24f, color = Color.White, lineHeight = 30f, align = TextAlign.Center, modifier = Modifier.rise(2200))
                    WText(f.string(R.string.wrapped_tier_nudge_body, ctx.nextYear), 15f, color = Color.White.copy(alpha = 0.85f),
                        weight = FontWeight.Normal, lineHeight = 21f, align = TextAlign.Center, modifier = Modifier.padding(top = 10.dp).rise(2500))
                }
                TierProgress.Mode.TopTier -> {
                    WText(f.string(R.string.wrapped_tier_top_title), 24f, color = Color.White, lineHeight = 30f, align = TextAlign.Center, modifier = Modifier.rise(1600))
                    WText(f.string(R.string.wrapped_tier_top_body, ctx.nextYear), 15f, color = Color.White.copy(alpha = 0.85f),
                        weight = FontWeight.Normal, lineHeight = 21f, align = TextAlign.Center, modifier = Modifier.padding(top = 10.dp).rise(1900))
                }
                TierProgress.Mode.Unknown -> {
                    WText(f.string(R.string.wrapped_tier_unknown_body, tier.next?.name.orEmpty()), 15f, color = Color.White.copy(alpha = 0.85f),
                        weight = FontWeight.Normal, lineHeight = 21f, align = TextAlign.Center, modifier = Modifier.rise(1600))
                }
            }
        }
    }
}

/** Card colours per tier code. Unknown codes fall back to gold. */
internal object TierPalette {
    fun colors(code: String): List<Color> = when (code.lowercase()) {
        "bronze" -> listOf(Color(0xFFF3C9A3), Color(0xFFC8803F), Color(0xFF8A4F1F), Color(0xFFE7A873))
        "silver" -> listOf(Color(0xFFFFFFFF), Color(0xFFD7DDE6), Color(0xFF9AA6B8), Color(0xFFEEF1F5))
        "platinum" -> listOf(Color(0xFFFFFFFF), Color(0xFFC9D3E3), Color(0xFF8E9BB3), Color(0xFFE9EEF6))
        else -> listOf(Color(0xFFFFE2A0), WColor.Yellow, Color(0xFFC98612), Color(0xFFFFD277))
    }
}

@Composable
private fun TierCard(level: WrappedData.TierLevel, memberName: String, description: String, ctx: StoryContext, modifier: Modifier) {
    val c = TierPalette.colors(level.code)
    val clock = rememberClock()
    Box(
        modifier
            .size(300.dp, 184.dp)
            .shadow(20.dp, RoundedCornerShape(20.dp))
            .clip(RoundedCornerShape(20.dp))
            .background(cssLinear(135f, 0f to c[0], 0.35f to c[1], 0.7f to c[2], 1f to c[3]))
            .border(1.dp, Color.White.copy(alpha = 0.45f), RoundedCornerShape(20.dp))
            .semantics { contentDescription = description }
            .drawWithContent {
                drawContent()
                // Shine sweep every 2.4s after 1.2s.
                val t = clock.seconds - 1.2f
                if (t > 0f) {
                    val phase = (t % 2.4f) / 2.4f
                    val x = -size.width * 0.6f + phase * size.width * 2.2f
                    drawRect(
                        androidx.compose.ui.graphics.Brush.linearGradient(
                            0.42f to Color.Transparent, 0.5f to Color.White.copy(alpha = 0.7f), 0.58f to Color.Transparent,
                            start = Offset(x - size.width * 0.5f, 0f), end = Offset(x + size.width * 0.3f, size.height),
                        ),
                    )
                }
            },
    ) {
        Image(painterResource(R.drawable.wrapped_logo_blue), contentDescription = null, modifier = Modifier.at(20, 20).height(20.dp))
        Box(
            Modifier
                .at(240, 18)
                .size(40.dp, 30.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(cssLinear(135f, listOf(Color(0xFFFFF3CF), Color(0xFFD9A441))))
                .border(1.dp, WColor.Navy.copy(alpha = 0.25f), RoundedCornerShape(6.dp)),
        )
        WText(level.name.uppercase(), 46f, color = WColor.Navy, tracking = 0.08f, lineHeight = 46f, maxLines = 1, modifier = Modifier.at(20, 96).width(260.dp))
        WText(ctx.format.string(R.string.wrapped_tier_member, memberName.uppercase()), 11f, color = WColor.Navy.copy(alpha = 0.8f),
            tracking = 0.14f, maxLines = 1, modifier = Modifier.at(20, 151).width(260.dp))
    }
}

@Composable
private fun TierBar(tier: WrappedData.Tier, state: TierProgress, ctx: StoryContext, modifier: Modifier) {
    val f = ctx.format
    val c = TierPalette.colors(tier.current.code)
    val fill = rememberAppear(900, 1800, WEasing.Out)
    Column(modifier.width(327.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Box(Modifier.size(327.dp, 14.dp)) {
            Box(Modifier.fillMaxSize().clip(RoundedCornerShape(7.dp)).background(Color.White.copy(alpha = 0.15f)))
            Box(
                Modifier
                    .size((327f * state.fraction).coerceAtLeast(14f).dp, 14.dp)
                    .graphicsLayer {
                        transformOrigin = TransformOrigin(0f, 0.5f)
                        scaleX = fill.value
                    }
                    .clip(RoundedCornerShape(7.dp))
                    .background(androidx.compose.ui.graphics.Brush.horizontalGradient(listOf(c[2], c[1], c[0]))),
            )
            tier.next?.let { NextTierBadge(TierPalette.colors(it.code), Modifier.at(299, -11)) }
        }
        Row(Modifier.width(327.dp), verticalAlignment = Alignment.CenterVertically) {
            WText(tier.current.name, 13f, color = Color.White)
            Spacer(Modifier.weight(1f))
            val target = tier.target
            if (state.mode is TierProgress.Mode.Progress && target != null) {
                val counted = rememberCountUp(tier.progress ?: 0, 1500, 900)
                WText(f.string(R.string.wrapped_tier_progress, f.number(counted), f.number(target)), 13f,
                    color = Color.White.copy(alpha = 0.85f), weight = FontWeight.Normal)
                Spacer(Modifier.weight(1f))
            }
            tier.next?.let { WText(it.name, 13f, color = Color.White) }
        }
    }
}

@Composable
private fun NextTierBadge(colors: List<Color>, modifier: Modifier) {
    val reduce = LocalReduceMotion.current
    val pulse = rememberInfiniteTransition(label = "pulse").animateFloat(
        0f, 1f,
        infiniteRepeatable(tween(1600), RepeatMode.Restart, StartOffset(2600)),
        label = "pulseValue",
    )
    Box(modifier.size(36.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(36.dp)) {
            val p = if (reduce) 0f else pulse.value
            if (p > 0f) {
                drawCircle(Color.White.copy(alpha = 0.18f * (1f - p)), radius = size.width / 2 + 9.dp.toPx() * p, style = Stroke(3.dp.toPx() + 9.dp.toPx() * p))
            }
        }
        Box(
            Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(cssLinear(135f, listOf(colors[0], colors[1], colors[2])))
                .border(3.dp, WColor.Navy, CircleShape),
        )
        LockIcon(Modifier.size(16.dp))
    }
}

@Composable
private fun LockIcon(modifier: Modifier) {
    Canvas(modifier) {
        val s = size.width / 24f
        val stroke = Stroke(2.4f * s, cap = StrokeCap.Round)
        drawRoundRect(WColor.Navy, Offset(5f * s, 11f * s), androidx.compose.ui.geometry.Size(14f * s, 10f * s),
            androidx.compose.ui.geometry.CornerRadius(2f * s), style = stroke)
        drawArc(WColor.Navy, 180f, 180f, false, Offset(8f * s, 4f * s), androidx.compose.ui.geometry.Size(8f * s, 8f * s), style = stroke)
        drawLine(WColor.Navy, Offset(8f * s, 8f * s), Offset(8f * s, 11f * s), 2.4f * s)
        drawLine(WColor.Navy, Offset(16f * s, 8f * s), Offset(16f * s, 11f * s), 2.4f * s)
    }
}

/** 8 · Offers: how many offers were used, a fan of coupons, the go-to deal and money saved. */
@Composable
internal fun OffersStory(ctx: StoryContext) {
    val f = ctx.format
    val offers = ctx.data.offers ?: return
    val fan = remember(offers) { OfferFan(offers.top) }
    val digits = offers.redeemed.toString().length
    val bigSize = when {
        digits <= 1 -> 220f
        digits == 2 -> 150f
        else -> 108f
    }

    StoryCanvas(cssLinear(200f, 0f to WColor.Electric, 0.55f to WColor.Blue, 1f to WColor.Violet)) {
        Row(Modifier.at(24, 108), horizontalArrangement = Arrangement.spacedBy(18.dp)) {
            WText(f.number(rememberCountUp(offers.redeemed, 900)), bigSize, color = WColor.Yellow, tracking = -0.05f,
                lineHeight = bigSize * 0.86f, maxLines = 1, softWrap = false, modifier = Modifier.rise())
            WText(f.plural(R.plurals.wrapped_offers_label, offers.redeemed, ctx.year), 26f, color = Color.White, lineHeight = 30f,
                softWrap = false, modifier = Modifier.padding(top = 42.dp).rise(200))
        }

        val styles = listOf(WColor.Yellow to WColor.Navy, WColor.White to WColor.Navy, WColor.Orange to WColor.White)
        Box(Modifier.at(87.5f, 340).size(200.dp, 124.dp)) {
            fan.tickets.forEachIndexed { index, ticket ->
                val deal = rememberAppear(500 + index * 150, 800, WEasing.Spring)
                val (bg, fg) = styles[ticket.style]
                val uses = f.plural(R.plurals.wrapped_offers_uses, ticket.offer.uses, f.number(ticket.offer.uses))
                Column(
                    Modifier
                        .size(200.dp, 124.dp)
                        .graphicsLayer {
                            transformOrigin = TransformOrigin(0.5f, 420f / 124f)
                            rotationZ = ticket.rotation * deal.value
                            translationY = (1f - deal.value) * 300.dp.toPx()
                            alpha = deal.value.coerceIn(0f, 1f)
                        }
                        .clip(CouponShape(12f, 16f))
                        .background(bg)
                        .padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.Center,
                ) {
                    WText(ticket.offer.badge, 32f, color = fg, tracking = -0.03f, lineHeight = 36f, maxLines = 1)
                    WText(ticket.offer.title, 15f, color = fg, maxLines = 1)
                    WText(if (ticket.isFavorite) "$uses · ${f.string(R.string.wrapped_offers_fave)}" else uses, 12f,
                        color = fg.copy(alpha = 0.8f), weight = FontWeight.Normal, maxLines = 1)
                }
            }
        }

        Column(Modifier.at(24, 560).width(327.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
            fan.favorite?.let {
                WText(f.string(R.string.wrapped_offers_goto, it.title), 28f, color = Color.White, tracking = -0.02f, lineHeight = 32f,
                    align = TextAlign.Center, modifier = Modifier.rise(1200))
            }
            offers.saved?.takeIf { it > 0 }?.let {
                WText(f.string(R.string.wrapped_offers_saved, f.money(it)), 16f, color = WColor.Navy, modifier = Modifier
                    .rise(1400)
                    .clip(RoundedCornerShape(14.dp))
                    .background(WColor.Yellow)
                    .padding(horizontal = 14.dp, vertical = 8.dp))
            }
        }
    }
}
