package com.example.mycoachmark.tourtip

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.example.mycoachmark.tourtip.overlay.CircularRenderer
import com.example.mycoachmark.tourtip.overlay.OverlayRenderer
import com.example.mycoachmark.tourtip.overlay.RoundedRectRenderer
import com.example.mycoachmark.tourtip.positioning.BelowTargetPositioner
import com.example.mycoachmark.tourtip.state.TourtipState
import com.example.mycoachmark.tourtip.targetclick.BlockOutsideForwardTargetStrategy
import kotlin.math.roundToInt

@Composable
fun TourtipComposable(
    modifier: Modifier = Modifier,
    state: TourtipState,
    onTargetClick: (() -> Unit)?,
    onDismiss: () -> Unit,
    highlightRadius: Dp = 12.dp,
    highlightPadding: Dp = 8.dp,
    targetToTooltipSpacing: Dp = 4.dp,
    overlayRenderer: OverlayRenderer = CircularRenderer(),
    customTooltip: (@Composable () -> Unit),
) {
    val density = LocalDensity.current
    var containerSize by remember { mutableStateOf(IntSize.Zero) }

    AnimatedVisibility(
        modifier = modifier,
        visible = state.visible && state.targetRect != null,
        enter = fadeIn(tween(180)),
        exit = fadeOut(tween(120))
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .onGloballyPositioned {it.positionInParent() }
                .onSizeChanged { containerSize = it }
        ) {
            val tooltipMaxWidth = 280.dp
            val configuration = LocalConfiguration.current
            val maxWidthPx = containerSize.width.takeIf { it > 0 }?.toFloat()
                ?: with(density) { configuration.screenWidthDp.dp.toPx() }
            val sidePaddingPx = with(density) { 8.dp.toPx() }
            val tooltipMaxWidthPx = with(density) { tooltipMaxWidth.toPx() }
            val screenHeightPx = containerSize.height.takeIf { it > 0 }?.toFloat()
                ?: with(density) { configuration.screenHeightDp.dp.toPx() }

            val renderer = when (overlayRenderer) {
                is CircularRenderer -> CircularRenderer()
                is RoundedRectRenderer -> RoundedRectRenderer(
                    radius = highlightRadius,
                    padding = highlightPadding
                )
                else -> overlayRenderer
            }
            val targetRect = state.targetRect!!
            Canvas(modifier = Modifier.fillMaxSize()) {
                renderer.draw(this, targetRect, Color.Black.copy(alpha = 0.6f))
            }

            var measuredTooltipWidthPx by remember { mutableFloatStateOf(0f) }
            val tooltipPositioner = BelowTargetPositioner()
            val tooltipStartXPx = tooltipPositioner.computeStartX(
                maxWidthPx = maxWidthPx,
                target = targetRect,
                measuredTooltipWidthPx = if (measuredTooltipWidthPx > 0f) measuredTooltipWidthPx else null,
                tooltipMaxWidthPx = tooltipMaxWidthPx,
                sidePaddingPx = sidePaddingPx
            )
            val tooltipYStartPx = tooltipPositioner.computeStartY(
                screenHeightPx = screenHeightPx,
                target = targetRect,
                spacingPx = with(density) { targetToTooltipSpacing.toPx() }
            )
            DrawArrow(
                measuredTooltipWidthPx,
                tooltipMaxWidthPx,
                targetRect,
                density,
                tooltipStartXPx,
                tooltipYStartPx
            )

            // Input handling: blocks outside, forwards click (AndroidView) or allows pass-through (Compose)
            val targetClick = BlockOutsideForwardTargetStrategy()
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(targetRect, onTargetClick) {
                        with(targetClick) {
                            this@pointerInput.handle(
                                targetRect,
                                onTargetClick,
                                onDismiss
                            )
                        }
                    }
            )
            Box(
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .offset {
                        IntOffset(
                            tooltipStartXPx.roundToInt(),
                            tooltipYStartPx.roundToInt()
                        )
                    }
                    .onGloballyPositioned { measuredTooltipWidthPx = it.size.width.toFloat() },
                contentAlignment = Alignment.TopStart
            ) {
                customTooltip()
            }
        }
    }
}