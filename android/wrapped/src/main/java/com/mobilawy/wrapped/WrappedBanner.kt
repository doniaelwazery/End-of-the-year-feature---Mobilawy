package com.mobilawy.wrapped

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.coerceAtLeast
import androidx.compose.ui.unit.dp
import com.mobilawy.wrapped.design.LocalStoryClock
import com.mobilawy.wrapped.design.LocalWrappedFont
import com.mobilawy.wrapped.design.Marquee
import com.mobilawy.wrapped.design.Pose
import com.mobilawy.wrapped.design.Sticker
import com.mobilawy.wrapped.design.StickerKind
import com.mobilawy.wrapped.design.WColor
import com.mobilawy.wrapped.design.WEasing
import com.mobilawy.wrapped.design.WText
import com.mobilawy.wrapped.design.cssLinear
import com.mobilawy.wrapped.design.keyframes
import com.mobilawy.wrapped.design.outline
import com.mobilawy.wrapped.design.posed
import com.mobilawy.wrapped.design.rememberReduceMotion
import com.mobilawy.wrapped.design.rememberRunningClock
import com.mobilawy.wrapped.design.softShadow
import com.mobilawy.wrapped.player.tappable

/** Where the banner was in the window, so [WrappedCover] can grow out of it. */
internal object WrappedBannerFrame {
    var last: Rect? = null
}

/**
 * The entry card, "Your 2026 Wrap-up is here". It looks the same before and after the user plays.
 *
 * 98dp tall on its own. In the Home carousel pass [height] = 117.dp, so it lines up
 * with the KM reading card. Width follows the container. Show [WrappedCover] from [onClick].
 */
@Composable
fun WrappedBanner(
    data: WrappedData,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    height: Dp = 98.dp,
    config: WrappedConfig = WrappedConfig(),
) {
    val context = LocalContext.current
    val format = remember(data.currency, context) { WrappedFormatter(context.resources, data.currency) }
    val year = format.year(data.year)
    val label = format.string(R.string.wrapped_banner_a11y, year)
    val clock = rememberRunningClock(rememberReduceMotion())
    // Kept per banner and shared on tap: the app can show one on Home and one on More.
    val frame = remember { arrayOfNulls<Rect>(1) }

    CompositionLocalProvider(LocalWrappedFont provides config.fontFamily, LocalStoryClock provides clock) {
        Box(
            modifier
                .fillMaxWidth()
                .height(height)
                .onGloballyPositioned { frame[0] = it.boundsInWindow() }
                .drawBehind {
                    // Pulsing yellow ring that invites the first tap.
                    val phase = clock.now.phase(1f, 2.4f)
                    if (phase == null) return@drawBehind
                    val v = keyframes(phase, WEasing.Ease, 0f to 0f, 0.7f to 1f, 1f to 1f)
                    val scale = 0.98f + 0.06f * v
                    val w = (size.width + 8.dp.toPx()) * scale
                    val h = (size.height + 8.dp.toPx()) * scale
                    drawRoundRect(
                        WColor.Yellow.copy(alpha = 0.9f * (1f - v)), Offset((size.width - w) / 2f, (size.height - h) / 2f), Size(w, h),
                        CornerRadius(16.dp.toPx()), style = Stroke(2.dp.toPx()),
                    )
                }
                .tappable(label = label, onClick = {
                    WrappedBannerFrame.last = frame[0]
                    onClick()
                })
                .clearAndSetSemantics { contentDescription = label }
                .softShadow(WColor.Navy.copy(alpha = 0.35f), blur = 16f, y = 7f, corner = 12f, fill = WColor.Blue)
                .clip(RoundedCornerShape(12.dp))
                .background(cssLinear(120f, 0f to WColor.Violet, 0.55f to WColor.Blue, 1f to WColor.Electric)),
        ) {
            BannerContent(format, year, height)
        }
    }
}

@Composable
private fun BannerContent(format: WrappedFormatter, year: String, height: Dp) {
    // A taller card spreads its extra space above the marquee, the text and the sticker.
    val extra = (height - 98.dp).coerceAtLeast(0.dp)
    Box(Modifier.fillMaxSize()) {
        val stroke = outline(1.2f)
        Marquee(18f, Modifier.padding(top = 2.dp + extra * 0.32f).height(38.dp)) {
            WText(format.string(R.string.wrapped_banner_marquee, year) + "\u00A0", 34f, color = Color.White.copy(alpha = 0.4f),
                tracking = -0.03f, lineHeight = 38f, maxLines = 1, softWrap = false, drawStyle = stroke)
        }
        WText(
            format.string(R.string.wrapped_banner_new), 10f, color = WColor.Navy,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 9.dp, end = 10.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(WColor.Yellow)
                .padding(horizontal = 8.dp, vertical = 2.dp),
        )
        Column(Modifier.padding(start = 14.dp, end = 70.dp, top = 44.dp + extra * 0.74f)) {
            WText(format.string(R.string.wrapped_banner_title, year), 16f, color = Color.White, lineHeight = 20f)
            WText(format.string(R.string.wrapped_banner_cta), 12f, color = WColor.Yellow, modifier = Modifier.padding(top = 3.dp))
        }
        Sticker(
            StickerKind.Mark,
            Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 14.dp, bottom = 10.dp + extra * 0.32f)
                .size(44.dp)
                .posed { Pose.float(it.phase(0f, 3f) ?: 0f, rotation = 12f) },
            hasShadow = true,
        )
    }
}

@Preview(widthDp = 375)
@Composable
private fun WrappedBannerPreview() {
    Column(Modifier.background(Color(0xFFF1F2F2)).padding(20.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
        WrappedBanner(WrappedData.Sample, onClick = {})
        WrappedBanner(WrappedData.Sample, onClick = {}, height = 117.dp)
    }
}
