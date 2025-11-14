package com.example.mycoachmark.tourtip.targetclick

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.input.pointer.PointerInputScope

class BlockOutsideForwardTargetStrategy : TargetClickStrategy {
    override suspend fun PointerInputScope.handle(
        localTarget: Rect?,
        onTargetClick: (() -> Unit)?,
        onDismiss: (() -> Unit)?
    ) {
        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false)
            val insideTarget = localTarget?.contains(down.position) == true
            if (insideTarget) {
                // Block underlying and forward click to target (Android View) when available
                currentEvent.changes.forEach { it.consume() }
                onTargetClick?.invoke()
                onDismiss?.invoke()
                // Consume remaining events of this gesture
                do {
                    val e = awaitPointerEvent()
                    e.changes.forEach { it.consume() }
                } while (currentEvent.changes.any { it.pressed })
            } else {
                // Block completely
                var e = currentEvent
                e.changes.forEach { it.consume() }
                do {
                    e = awaitPointerEvent()
                    e.changes.forEach { it.consume() }
                } while (e.changes.any { it.pressed })
            }
        }
    }
}