package com.mobilawy.wrapped.share

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.mobilawy.wrapped.R
import com.mobilawy.wrapped.WrappedData
import com.mobilawy.wrapped.WrappedFormatter
import com.mobilawy.wrapped.design.Sticker
import com.mobilawy.wrapped.design.StickerKind
import com.mobilawy.wrapped.design.WColor
import com.mobilawy.wrapped.design.WText
import com.mobilawy.wrapped.design.at
import com.mobilawy.wrapped.design.cssLinear
import com.mobilawy.wrapped.design.marqueeText
import com.mobilawy.wrapped.design.outline
import com.mobilawy.wrapped.stories.StatsGrid

/** Size of the exported story image (Instagram Story 9:16). */
internal val ShareImageSize = IntSize(1080, 1920)

/** Holds the recorded share image so it can be turned into a bitmap on demand. */
@Stable
internal class ShareCapture(val layer: GraphicsLayer) {
    suspend fun bitmap(): Bitmap = layer.toImageBitmap().asAndroidBitmap()
}

@Composable
internal fun rememberShareCapture(): ShareCapture {
    val layer = rememberGraphicsLayer()
    return remember(layer) { ShareCapture(layer) }
}

/**
 * Lays out the share card without showing it: its drawing is recorded into
 * [capture] at 1080 × 1920 instead of being drawn on screen.
 */
@Composable
internal fun ShareCardHost(capture: ShareCapture, data: WrappedData, format: WrappedFormatter, showsRank: Boolean) {
    val density = LocalDensity.current
    // fontScale 1: the image must look the same whatever the phone's text size.
    CompositionLocalProvider(LocalDensity provides Density(density.density, 1f)) {
        Box(Modifier.size(0.dp)) {
            ShareCard(
                data, format, showsRank,
                Modifier
                    .wrapContentSize(align = Alignment.TopStart, unbounded = true)
                    .requiredSize(360.dp, 640.dp)
                    .drawWithContent {
                        val sx = ShareImageSize.width / size.width
                        val sy = ShareImageSize.height / size.height
                        capture.layer.record(size = ShareImageSize) {
                            scale(sx, sy, pivot = Offset.Zero) {
                                this@drawWithContent.drawContent()
                            }
                        }
                        // Intentionally not drawn on screen.
                    },
            )
        }
    }
}

/** The 9:16 share image, drawn at 360 × 640. Static: no animation. */
@Composable
internal fun ShareCard(data: WrappedData, format: WrappedFormatter, showsRank: Boolean, modifier: Modifier = Modifier) {
    val year = format.year(data.year)
    val stats = remember(data) { summaryStats(data, format) }
    val stroke = outline(2f)
    Box(modifier.background(cssLinear(160f, listOf(WColor.Violet, WColor.Blue, WColor.Electric))).clipToBounds()) {
        Column(
            Modifier
                .at(-200, 150)
                .requiredWidth(760.dp)
                .graphicsLayer {
                    rotationZ = -9f
                    alpha = 0.13f
                },
        ) {
            repeat(4) { index ->
                val unit = if (index % 2 == 0) format.string(R.string.wrapped_marquee_yearWrapped, year) else format.string(R.string.wrapped_marquee_fullTank)
                WText(marqueeText(unit, 3), 86f, color = Color.White, tracking = -0.04f, lineHeight = 88f, maxLines = 1, softWrap = false,
                    drawStyle = if (index % 2 == 0) null else stroke)
            }
        }

        Image(painterResource(R.drawable.wrapped_logo_white), contentDescription = null, modifier = Modifier.at(24, 96).height(22.dp))
        WText(format.string(R.string.wrapped_summary_tag, year), 10f, color = WColor.Yellow, tracking = 0.14f, align = TextAlign.End,
            modifier = Modifier.at(24, 102).width(312.dp))
        WText(format.string(R.string.wrapped_share_headline, data.user.firstName, year), 30f, color = Color.White, tracking = -0.02f,
            lineHeight = 32f, modifier = Modifier.at(24, 136).width(if (showsRank) 200.dp else 312.dp))

        val rank = data.rank
        if (showsRank && rank != null) {
            Box(Modifier.at(232, 134).size(104.dp).graphicsLayer { rotationZ = -10f }, contentAlignment = Alignment.Center) {
                Sticker(StickerKind.Star, Modifier.size(104.dp), color = WColor.Red)
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    WText(format.string(R.string.wrapped_rank_top), 10f, color = Color.White, tracking = 0.12f)
                    WText(format.string(R.string.wrapped_rank_value, format.number(rank.topPercent)), 34f, color = Color.White,
                        tracking = -0.04f, lineHeight = 32f)
                }
            }
        }

        Box(Modifier.at(24, 240).width(312.dp)) {
            StatsGrid(stats, spacing = 8f, animated = false, compact = true)
        }

        WText(format.string(R.string.wrapped_share_footer, year), 12f, color = Color.White.copy(alpha = 0.8f), align = TextAlign.Center,
            modifier = Modifier.at(24, 560).width(312.dp))
    }
}

/** One tile on the summary card and the share image. */
internal data class SummaryStat(val id: String, val label: String, val value: String, val background: Color, val foreground: Color)

/** The year's stats that exist for this user, in design order; "offers" is the wide tile. */
internal data class SummaryStats(val cells: List<SummaryStat>, val wide: SummaryStat?)

internal fun summaryStats(data: WrappedData, f: WrappedFormatter): SummaryStats {
    val cells = buildList {
        data.fuel?.takeIf { it.litres > 0 }?.let {
            add(SummaryStat("fuel", f.string(R.string.wrapped_summary_fuel), f.string(R.string.wrapped_summary_fuel_value, f.number(it.litres)), WColor.Orange, WColor.Navy))
        }
        data.oil?.takeIf { it.changes > 0 }?.let {
            add(SummaryStat("oil", f.string(R.string.wrapped_summary_oil), f.number(it.changes), WColor.Green, Color.White))
        }
        data.services?.takeIf { it.visits > 0 }?.let {
            add(SummaryStat("services", f.string(R.string.wrapped_summary_services),
                f.plural(R.plurals.wrapped_summary_visits, it.visits, f.number(it.visits)), WColor.Red, Color.White))
        }
        data.loyalty?.let { l ->
            if (l.pointsEarned > 0) add(SummaryStat("points", f.string(R.string.wrapped_summary_points), f.number(l.pointsEarned), WColor.Electric, Color.White))
            if (l.coins > 0) add(SummaryStat("coins", f.string(R.string.wrapped_summary_coins), f.number(l.coins), WColor.Yellow, WColor.Navy))
            if (l.cashback > 0) add(SummaryStat("money", f.string(R.string.wrapped_summary_money), f.money(l.cashback), WColor.Green, Color.White))
        }
    }
    val wide = data.offers?.takeIf { it.redeemed > 0 }?.let {
        SummaryStat("offers", f.string(R.string.wrapped_summary_offers), f.number(it.redeemed), Color.White, WColor.Navy)
    }
    return SummaryStats(cells, wide)
}

@Composable
internal fun StatTile(stat: SummaryStat, wide: Boolean, compact: Boolean, modifier: Modifier = Modifier) {
    val box = modifier
        .clip(RoundedCornerShape(14.dp))
        .background(stat.background)
        .padding(horizontal = 14.dp, vertical = if (compact) 10.dp else 16.dp)
    if (wide) {
        Row(box, verticalAlignment = Alignment.CenterVertically) {
            WText(stat.label.uppercase(), 11f, color = stat.foreground, tracking = 0.08f)
            Spacer(Modifier.weight(1f))
            WText(stat.value, if (compact) 22f else 34f, color = stat.foreground, tracking = -0.03f, lineHeight = if (compact) 26f else 36f)
        }
    } else {
        Column(box) {
            WText(stat.label.uppercase(), 11f, color = stat.foreground, tracking = 0.08f, maxLines = 1)
            WText(stat.value, 22f, color = stat.foreground, tracking = -0.03f, lineHeight = 26f, maxLines = 1)
        }
    }
}
