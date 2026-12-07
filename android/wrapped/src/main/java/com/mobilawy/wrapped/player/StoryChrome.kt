package com.mobilawy.wrapped.player

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.mobilawy.wrapped.R
import com.mobilawy.wrapped.design.WColor
import com.mobilawy.wrapped.design.WText

/** Progress bars, logo, "Wrapped 2026" tag and close button on top of every story. */
@Composable
internal fun StoryChrome(player: StoryPlayerState, year: String, onClose: () -> Unit, modifier: Modifier = Modifier) {
    val dark = player.current.usesDarkInk
    val ink by animateColorAsState(if (dark) WColor.Navy else WColor.White, label = "ink")
    val progressLabel = stringResource(R.string.wrapped_a11y_progress, player.index + 1, player.kinds.size)

    Column(modifier) {
        Canvas(
            Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, end = 12.dp, top = 6.dp)
                .height(3.dp)
                .semantics { contentDescription = progressLabel },
        ) {
            val gap = 4.dp.toPx()
            val count = player.kinds.size
            val segment = (size.width - gap * (count - 1)) / count
            val radius = CornerRadius(size.height / 2)
            for (i in 0 until count) {
                val x = i * (segment + gap)
                val fraction = when {
                    i < player.index -> 1f
                    i > player.index -> 0f
                    else -> player.progress
                }
                drawRoundRect(ink.copy(alpha = 0.3f), Offset(x, 0f), Size(segment, size.height), radius)
                if (fraction > 0f) drawRoundRect(ink, Offset(x, 0f), Size(segment * fraction, size.height), radius)
            }
        }

        Row(
            Modifier.padding(start = 20.dp, end = 8.dp, top = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Image(
                painter = painterResource(if (dark) R.drawable.wrapped_logo_blue else R.drawable.wrapped_logo_white),
                contentDescription = "Mobilawy",
                modifier = Modifier.height(24.dp),
            )
            WText(
                stringResource(R.string.wrapped_wrapped_tag, year), 10f, color = ink, lineHeight = 14f,
                modifier = Modifier
                    .border(1.dp, ink, RoundedCornerShape(20.dp))
                    .padding(horizontal = 8.dp, vertical = 2.dp),
            )
            Spacer(Modifier.weight(1f))
            CloseButton(ink, onClose)
        }
    }
}

@Composable
private fun CloseButton(ink: Color, onClose: () -> Unit) {
    val label = stringResource(R.string.wrapped_a11y_close)
    Box(
        Modifier
            .size(44.dp)
            .clip(RoundedCornerShape(22.dp))
            .clickable(role = Role.Button, onClickLabel = label, onClick = onClose)
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.size(16.dp)) {
            val w = 2.dp.toPx()
            drawLine(ink, Offset(2.dp.toPx(), 2.dp.toPx()), Offset(size.width - 2.dp.toPx(), size.height - 2.dp.toPx()), w, StrokeCap.Round)
            drawLine(ink, Offset(size.width - 2.dp.toPx(), 2.dp.toPx()), Offset(2.dp.toPx(), size.height - 2.dp.toPx()), w, StrokeCap.Round)
        }
    }
}

/** "Share this story" pill at the bottom of the middle stories. */
@Composable
internal fun SharePill(darkInk: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier
            .tappable(onClick = onClick)
            .clip(RoundedCornerShape(18.dp))
            .background(if (darkInk) WColor.Navy.copy(alpha = 0.85f) else Color.Black.copy(alpha = 0.28f))
            .height(36.dp)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        ShareIcon(Color.White, Modifier.size(14.dp))
        WText(stringResource(R.string.wrapped_share_pill), 13f, color = Color.White)
    }
}

/** Up-arrow-out-of-tray share glyph. */
@Composable
internal fun ShareIcon(color: Color, modifier: Modifier) {
    Canvas(modifier) {
        val s = size.width / 24f
        val w = 2.2f * s
        fun p(x: Float, y: Float) = Offset(x * s, y * s)
        drawLine(color, p(4f, 12f), p(4f, 20f), w, StrokeCap.Round)
        drawLine(color, p(4f, 20f), p(20f, 20f), w, StrokeCap.Round)
        drawLine(color, p(20f, 20f), p(20f, 12f), w, StrokeCap.Round)
        drawLine(color, p(12f, 3f), p(12f, 16f), w, StrokeCap.Round)
        drawLine(color, p(7f, 8f), p(12f, 3f), w, StrokeCap.Round)
        drawLine(color, p(12f, 3f), p(17f, 8f), w, StrokeCap.Round)
    }
}

/** Click with a slight shrink while pressed (no ripple), used by all custom buttons. */
@Composable
internal fun Modifier.tappable(label: String? = null, role: Role = Role.Button, onClick: () -> Unit): Modifier {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    return this
        .graphicsLayer {
            val s = if (pressed) 0.97f else 1f
            scaleX = s
            scaleY = s
        }
        .clickable(interactionSource = source, indication = null, role = role, onClickLabel = label, onClick = onClick)
}
