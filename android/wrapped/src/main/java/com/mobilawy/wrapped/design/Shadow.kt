package com.mobilawy.wrapped.design

import android.graphics.Paint
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asAndroidPath
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp

/**
 * CSS `box-shadow: 0 y blur color` behind a rounded rectangle. [fill] is the colour of
 * the box itself. (Android's elevation shadow changes with the position on the screen,
 * so it cannot match the design.) Drawn on Android 9+, simply absent before.
 */
internal fun Modifier.softShadow(color: Color, blur: Float, y: Float, corner: Float, fill: Color = Color.White): Modifier = drawBehind {
    val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        this.color = fill.toArgb()
        setShadowLayer(maskRadius(blur / 2f).dp.toPx(), 0f, y.dp.toPx(), color.toArgb())
    }
    val radius = minOf(corner.dp.toPx(), size.height / 2f)
    drawIntoCanvas { it.nativeCanvas.drawRoundRect(0f, 0f, size.width, size.height, radius, radius, paint) }
}

/** CSS `filter: drop-shadow()` for one shape, in the shape's own units. */
internal fun DrawScope.drawShapeShadow(path: Path, fill: Color, color: Color, blur: Float, y: Float) {
    val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        this.color = fill.toArgb()
        setShadowLayer(maskRadius(blur / 2f), 0f, y, color.toArgb())
    }
    drawIntoCanvas { it.nativeCanvas.drawPath(path.asAndroidPath(), paint) }
}
