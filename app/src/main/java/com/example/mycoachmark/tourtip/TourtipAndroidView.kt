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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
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
fun TourtipAndroidView(
    modifier: Modifier = Modifier,
    state: TourtipState,
    onTargetClick: (() -> Unit)?,
    onDismiss: () -> Unit,
    highlightRadius: Dp = 12.dp,
    highlightPadding: Dp = 8.dp,
    targetToTooltipSpacing: Dp = 4.dp,
    overlayRenderer: OverlayRenderer = CircularRenderer(),
    customTooltip: (@Composable (Modifier) -> Unit),
) {
    val density = LocalDensity.current
    var overlayWindowOffset by remember { mutableStateOf(Offset.Zero) }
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
                .onGloballyPositioned { overlayWindowOffset = it.positionInWindow() }
                .onSizeChanged { containerSize = it }
        ) {
            val configuration = LocalConfiguration.current
            val maxWidthPx = containerSize.width.takeIf { it > 0 }?.toFloat()
                ?: with(density) { configuration.screenWidthDp.dp.toPx() }
            val sidePaddingPx = with(density) { 8.dp.toPx() }
            val availableWidthPx = (maxWidthPx - sidePaddingPx * 2f).coerceAtLeast(0f)
            val availableWidthDp = with(density) { availableWidthPx.toDp() }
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

            val localTarget = state.targetRect?.let { tr ->
                val ox = overlayWindowOffset.x
                val oy = overlayWindowOffset.y
                Rect(tr.left - ox, tr.top - oy, tr.right - ox, tr.bottom - oy)
            }

            Canvas(modifier = Modifier.fillMaxSize()) {
                renderer.draw(this, localTarget, Color.Black.copy(alpha = 0.6f))
            }

            val targetRect = state.targetRect!!
            var measuredTooltipWidthPx by remember { mutableFloatStateOf(0f) }

            val effectiveTooltipWidthPx = measuredTooltipWidthPx.takeIf { it > 0f }
                ?.coerceAtMost((maxWidthPx - sidePaddingPx * 2f).coerceAtLeast(0f))
                ?: availableWidthPx
            val tooltipPositioner = BelowTargetPositioner()
            val tooltipStartXPx = tooltipPositioner.computeStartX(
                maxWidthPx = maxWidthPx,
                target = targetRect,
                measuredTooltipWidthPx = measuredTooltipWidthPx.takeIf { it > 0f },
                tooltipMaxWidthPx = effectiveTooltipWidthPx,
                sidePaddingPx = sidePaddingPx
            )
            val tooltipYStartPx = tooltipPositioner.computeStartY(
                screenHeightPx = screenHeightPx,
                target = targetRect,
                spacingPx = with(density) { targetToTooltipSpacing.toPx() }
            )
            DrawArrow(
                effectiveTooltipWidthPx,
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
                    .pointerInput(localTarget, onTargetClick) {
                        with(targetClick) {
                            this@pointerInput.handle(
                                localTarget,
                                onTargetClick,
                                onDismiss
                            )
                        }
                    }
            )
            Box(
                modifier = Modifier
                    .offset {
                        IntOffset(
                            tooltipStartXPx.roundToInt(),
                            tooltipYStartPx.roundToInt()
                        )
                    }
                    .onGloballyPositioned { measuredTooltipWidthPx = it.size.width.toFloat() },
                contentAlignment = Alignment.TopStart
            ) {
                customTooltip(Modifier.widthIn(max = availableWidthDp))
            }
        }
    }
}


@Composable
fun DrawArrow(
    measuredTooltipWidthPx: Float,
    target: Rect,
    density: Density,
    tooltipStartXPx: Float,
    tooltipYStartPx: Float
) {
    val tooltipWidthForArrow = measuredTooltipWidthPx
    val targetCenterX = (target.left + target.right) / 2f
    val cornerInsetPx = with(density) { 12.dp.toPx() + 4.dp.toPx() }
    val arrowBasePx = with(density) { 16.dp.toPx() }
    val arrowHeightPx = with(density) { 8.dp.toPx() }
    val arrowCenterX = targetCenterX.coerceAtLeast(tooltipStartXPx + cornerInsetPx)
        .coerceAtMost(tooltipStartXPx + tooltipWidthForArrow - cornerInsetPx)

    Canvas(modifier = Modifier.fillMaxSize()) {
        val path = Path().apply {
            moveTo(arrowCenterX, tooltipYStartPx - arrowHeightPx)
            lineTo(arrowCenterX - arrowBasePx / 2f, tooltipYStartPx)
            lineTo(arrowCenterX + arrowBasePx / 2f, tooltipYStartPx)
            close()
        }
        drawPath(path = path, color = Color.White)
    }
}
