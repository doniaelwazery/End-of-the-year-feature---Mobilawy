package com.mobilawy.wrapped.design

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp

/** The design is drawn on a 375 × 812 canvas; everything is laid out in those points. */
internal object DesignSize {
    const val WIDTH = 375f
    const val HEIGHT = 812f
}

/**
 * Scales a 375 × 812 design to fit the screen, centred, by giving the content a
 * scaled [Density]. Layout, text and touch targets all scale together.
 */
@Composable
internal fun DesignCanvas(modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    BoxWithConstraints(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        val density = LocalDensity.current
        val scale = minOf(maxWidth.value / DesignSize.WIDTH, maxHeight.value / DesignSize.HEIGHT)
        CompositionLocalProvider(LocalDensity provides Density(density.density * scale, fontScale = 1f)) {
            Box(Modifier.requiredSize(DesignSize.WIDTH.dp, DesignSize.HEIGHT.dp), content = content)
        }
    }
}

/** One full-screen story: a full-bleed background plus absolutely placed content. */
@Composable
internal fun StoryCanvas(
    background: Brush,
    content: @Composable BoxScope.() -> Unit,
) {
    StoryCanvas(background = { Box(Modifier.fillMaxSize().background(background)) }, content = content)
}

@Composable
internal fun StoryCanvas(
    background: Color,
    content: @Composable BoxScope.() -> Unit,
) {
    StoryCanvas(background = { Box(Modifier.fillMaxSize().background(background)) }, content = content)
}

@Composable
internal fun StoryCanvas(
    background: @Composable BoxScope.() -> Unit,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(Modifier.fillMaxSize().clipToBounds()) {
        background()
        DesignCanvas(content = content)
    }
}

/**
 * A soft radial glow, like CSS `radial-gradient(… at x% y%, color, transparent)`.
 * [center] and [radius] are fractions of the box (radius of its width).
 */
@Composable
internal fun RadialGlow(color: Color, center: androidx.compose.ui.geometry.Offset, radius: Float, modifier: Modifier = Modifier.fillMaxSize()) {
    Box(
        modifier.drawBehind {
            drawRect(
                Brush.radialGradient(
                    colors = listOf(color, color.copy(alpha = 0f)),
                    center = androidx.compose.ui.geometry.Offset(size.width * center.x, size.height * center.y),
                    radius = size.width * radius,
                ),
            )
        },
    )
}
