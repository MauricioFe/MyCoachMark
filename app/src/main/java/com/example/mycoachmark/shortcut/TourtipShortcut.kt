package com.example.mycoachmark.shortcut

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect

@Stable
interface TourtipStateHandle {
    val visible: Boolean
    fun show()
    fun dismiss()
    fun updateTarget(rect: Rect?)
    fun updateTargetClick(handler: (() -> Unit)?)
}

interface TourtipShortcut {
    @Composable
    fun rememberTourtipStateApi(initiallyVisible: Boolean = false): TourtipStateHandle

    fun tourtipAndroidViewTarget(modifier: Modifier, state: TourtipStateHandle): Modifier
    fun tourtipComposableTarget(modifier: Modifier, state: TourtipStateHandle): Modifier

    @Composable
    fun Tourtip(
        state: TourtipStateHandle,
        modifier: Modifier = Modifier,
        onTargetClick: (() -> Unit)?,
        onDismiss: () -> Unit,
    )
}