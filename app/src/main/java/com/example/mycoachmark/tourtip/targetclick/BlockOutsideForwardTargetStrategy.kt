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
                currentEvent.changes.forEach { it.consume() }
                onTargetClick?.invoke()
                onDismiss?.invoke()
                var e = awaitPointerEvent()
                e.changes.forEach { it.consume() }
                while (e.changes.any { it.pressed }) {
                    e = awaitPointerEvent()
                    e.changes.forEach { it.consume() }
                }
            } else {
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
