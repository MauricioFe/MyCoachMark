package com.example.mycoachmark.tourtip.overlay

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope

interface OverlayRenderer {
    fun draw(scope: DrawScope, targetRect: Rect?, overlayColor: Color)
}