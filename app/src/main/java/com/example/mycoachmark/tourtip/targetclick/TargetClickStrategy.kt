package com.example.mycoachmark.tourtip.targetclick

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.input.pointer.PointerInputScope

interface TargetClickStrategy {

    suspend fun PointerInputScope.handle(
        localTarget: Rect?,
        onTargetClick: (() -> Unit)?,
        onDismiss: (() -> Unit)?
    )
}