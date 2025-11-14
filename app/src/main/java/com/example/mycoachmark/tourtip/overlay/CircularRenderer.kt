package com.example.mycoachmark.tourtip.overlay

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.max

class CircularRenderer(
    private val padding: Dp = 8.dp,
    private val minRadius: Dp? = null,
    private val extraRadiusPxProvider: (() -> Float)? = null
) : OverlayRenderer {
    override fun draw(scope: DrawScope, targetRect: Rect?, overlayColor: Color) = with(scope) {
        val full = Path().apply { addRect(Rect(0f, 0f, size.width, size.height)) }
        val target = targetRect
        if (target != null) {
            val padPx = padding.toPx()
            val minR = minRadius?.toPx() ?: 0f
            val cx = (target.left + target.right) / 2f
            val cy = (target.top + target.bottom) / 2f
            val base = max(target.width, target.height) / 2f
            val extra = extraRadiusPxProvider?.invoke() ?: 0f
            val r = max(minR, base + padPx + extra)
            val cutout = Path().apply {
                fillType = PathFillType.EvenOdd
                addRect(Rect(0f, 0f, size.width, size.height))
                addOval(Rect(cx - r, cy - r, cx + r, cy + r))
            }
            drawPath(cutout, overlayColor)
        } else {
            drawPath(full, overlayColor)
        }
    }
}