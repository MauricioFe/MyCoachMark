package com.example.mycoachmark.shortcut

import androidx.compose.foundation.focusable
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.unit.dp
import com.example.mycoachmark.tourtip.Tooltip
import com.example.mycoachmark.tourtip.TourtipAndroidView
import com.example.mycoachmark.tourtip.state.TourtipState
import com.example.mycoachmark.tourtip.state.rememberTourtipState
import com.example.mycoachmark.tourtip.state.tourtipAndroidViewTarget
import com.example.mycoachmark.tourtip.state.tourtipComposableTarget

private class TourtipStateAdapter(private val state: TourtipState) : TourtipStateHandle {
    override val visible: Boolean
        get() = state.visible

    override fun show() = state.show()
    override fun dismiss() = state.dismiss()
    override fun updateTarget(rect: Rect?) = state.updateTarget(rect)
    override fun updateTargetClick(handler: (() -> Unit)?) = state.updateTargetClick(handler)

    fun unwrap(): TourtipState = state

}

class TourtipShortcutImpl : TourtipShortcut {
    @Composable
    override fun rememberTourtipStateApi(initiallyVisible: Boolean): TourtipStateHandle {
        return TourtipStateAdapter(rememberTourtipState(initiallyVisible))
    }

    override fun tourtipAndroidViewTarget(
        modifier: Modifier,
        state: TourtipStateHandle
    ): Modifier {
        val realState =
            (state as? TourtipStateAdapter)?.unwrap() ?: error("Unsupported state implementation")
        return modifier.tourtipAndroidViewTarget(realState)
    }

    override fun tourtipComposableTarget(
        modifier: Modifier,
        state: TourtipStateHandle
    ): Modifier {
        val realState =
            (state as? TourtipStateAdapter)?.unwrap() ?: error("Unsupported state implementation")
        return modifier.tourtipComposableTarget(realState)
    }

    @Composable
    override fun Tourtip(
        state: TourtipStateHandle,
        modifier: Modifier,
        onTargetClick: (() -> Unit)?,
        onDismiss: () -> Unit
    ) {
        val realState = (state as? TourtipStateAdapter)?.unwrap()
            ?: error("Unsupported state handle implementation")
        TourtipAndroidView(
            modifier = modifier,
            state = realState,
            onTargetClick = onTargetClick,
            onDismiss = onDismiss
        ) {
            Tooltip(
                modifier = modifier
                    .focusable(),
                padding = 16.dp
            ) {
                realState.dismiss()
                onDismiss()
            }
        }
    }
}