package com.example.mycoachmark.tourtip.state

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.boundsInParent
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned

class TourtipState(initiallyVisible: Boolean = false) {
    var visible by mutableStateOf(initiallyVisible)
        internal set

    var targetRect: Rect? by mutableStateOf(null)
        internal set

    var onTargetClick: (() -> Unit)? by mutableStateOf(null)
        internal set

    fun show() { visible = true }
    fun dismiss() { visible = false }

    internal fun updateTarget(rect: Rect?) {
        targetRect = rect
    }

    internal fun updateTargetClick(handler: (() -> Unit)?) {
        onTargetClick = handler
    }
}
@Composable
fun rememberCoachmarkState(initiallyVisible: Boolean = false): TourtipState {
    return remember { TourtipState(initiallyVisible) }
}

fun Modifier.tourtipAndroidViewTarget(state: TourtipState): Modifier =
    this.then(
        Modifier.onGloballyPositioned { coords ->
            // Default: WINDOW coordinates (funciona com AndroidView e Compose mistos)
            state.updateTarget(coords.boundsInWindow())
        }
    )

fun Modifier.tourtipComposableTarget(state: TourtipState): Modifier =
    this.then(
        Modifier.onGloballyPositioned { coords ->
            // Para Compose com mesmo pai do overlay: usa coordenadas do PARENT
            state.updateTarget(coords.boundsInParent())
        }
    )