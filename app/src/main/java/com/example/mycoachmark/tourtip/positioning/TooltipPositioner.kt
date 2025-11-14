package com.example.mycoachmark.tourtip.positioning

import androidx.compose.ui.geometry.Rect

interface TooltipPositioner {
    fun computeStartX(
        maxWidthPx: Float,
        target: Rect,
        measuredTooltipWidthPx: Float?,
        tooltipMaxWidthPx: Float,
        sidePaddingPx: Float
    ): Float

    fun computeStartY(
        screenHeightPx: Float,
        target: Rect,
        spacingPx: Float
    ): Float
}