package com.example.mycoachmark.tourtip.positioning

import androidx.compose.ui.geometry.Rect

class BelowTargetPositioner : TooltipPositioner{
    override fun computeStartX(
        maxWidthPx: Float,
        target: Rect,
        measuredTooltipWidthPx: Float?,
        tooltipMaxWidthPx: Float,
        sidePaddingPx: Float
    ): Float {
        val width = measuredTooltipWidthPx ?: tooltipMaxWidthPx
        val centerX = (target.left + target.right) / 2f
        val desired = centerX - width / 2f
        return desired
            .coerceAtLeast(sidePaddingPx)
            .coerceAtMost(maxWidthPx - sidePaddingPx - width)
    }

    override fun computeStartY(
        screenHeightPx: Float,
        target: Rect,
        spacingPx: Float
    ): Float {
        return target.bottom + spacingPx
    }
}