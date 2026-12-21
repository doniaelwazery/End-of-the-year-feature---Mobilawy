package com.mobilawy.wrapped.share

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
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
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.mobilawy.wrapped.R
import com.mobilawy.wrapped.WrappedData
import com.mobilawy.wrapped.WrappedFormatter
import com.mobilawy.wrapped.design.WText
import com.mobilawy.wrapped.design.at
import com.mobilawy.wrapped.stories.SummaryBackground
import com.mobilawy.wrapped.stories.SummaryGrid
import com.mobilawy.wrapped.stories.SummaryHeader
import com.mobilawy.wrapped.stories.summaryTiles

/** Size of the exported story image (9:16). */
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
        Box(Modifier.size(0.dp).clearAndSetSemantics { }) {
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

/**
 * The 9:16 share image, drawn at 360 × 640. Same content as the summary story.
 * Static, and never shows money.
 */
@Composable
internal fun ShareCard(data: WrappedData, format: WrappedFormatter, showsRank: Boolean, modifier: Modifier = Modifier) {
    val year = format.year(data.year)
    Box(modifier.background(SummaryBackground).clipToBounds()) {
        Row(Modifier.at(24, 44).width(312.dp), verticalAlignment = Alignment.CenterVertically) {
            Image(painterResource(R.drawable.wrapped_logo_white), contentDescription = null, modifier = Modifier.height(22.dp))
            Spacer(Modifier.weight(1f))
            WText(
                format.string(R.string.wrapped_tag, year), 9f, color = Color.White, softWrap = false, lineHeight = 14f,
                modifier = Modifier.border(1.dp, Color.White, RoundedCornerShape(50)).padding(horizontal = 8.dp, vertical = 2.dp),
            )
        }
        SummaryHeader(data, format, showsRank, isAnimated = false, modifier = Modifier.at(0, 104).width(360.dp))
        SummaryGrid(remember(data) { summaryTiles(data, format) }, spacing = 10f, isAnimated = false, modifier = Modifier.at(17, 312))
        WText(format.string(R.string.wrapped_summary_tagline, format.year(data.year + 1)), 14f, color = Color.White, lineHeight = 17f,
            align = TextAlign.Center, modifier = Modifier.at(0, 530).width(360.dp))
        WText(format.string(R.string.wrapped_share_footer, year), 11f, color = Color.White.copy(alpha = 0.7f), align = TextAlign.Center,
            modifier = Modifier.at(24, 588).width(312.dp))
    }
}
