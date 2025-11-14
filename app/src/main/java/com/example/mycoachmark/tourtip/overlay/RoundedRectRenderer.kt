package com.example.mycoachmark.tourtip.overlay

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

class RoundedRectRenderer(
    private val radius: Dp = 12.dp,
    private val padding: Dp = 8.dp
) : OverlayRenderer {
    override fun draw(scope: DrawScope, targetRect: Rect?, overlayColor: Color) = with(scope) {
        val full = Path().apply { addRect(Rect(0f, 0f, size.width, size.height)) }
        val target = targetRect
        if (target != null) {
            val radiusPx = radius.toPx()
            val padPx = padding.toPx()
            val left = (target.left - padPx).coerceAtLeast(0f)
            val top = (target.top - padPx).coerceAtLeast(0f)
            val right = (target.right + padPx).coerceAtMost(size.width)
            val bottom = (target.bottom + padPx).coerceAtMost(size.height)
            val cutout = Path().apply {
                fillType = PathFillType.EvenOdd
                addRect(Rect(0f, 0f, size.width, size.height))
                addRoundRect(
                    RoundRect(
                        left = left,
                        top = top,
                        right = right,
                        bottom = bottom,
                        cornerRadius = CornerRadius(radiusPx, radiusPx)
                    )
                )
            }
            drawPath(cutout, overlayColor)
        } else {
            drawPath(full, overlayColor)
        }
    }
}
