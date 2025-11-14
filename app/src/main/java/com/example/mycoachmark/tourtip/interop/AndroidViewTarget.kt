package com.example.testheader.coachmark.interop

import android.content.Context
import android.view.View
import android.view.ViewTreeObserver
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.viewinterop.AndroidView
import com.example.mycoachmark.tourtip.state.TourtipState


private fun computeRectInWindow(anchor: View): Rect {
    val loc = IntArray(2)
    anchor.getLocationInWindow(loc)
    val left = loc[0].toFloat()
    val top = loc[1].toFloat()
    return Rect(left, top, left + anchor.width, top + anchor.height)
}

@Composable
fun AndroidViewCoachmarkTarget(
    state: TourtipState,
    modifier: Modifier = Modifier,
    factory: (Context) -> View,
    update: (View) -> Unit = {},
    anchorSelector: (View) -> View? = { it }
) {
    val composeRoot = LocalView.current
    var currentAnchor by remember { mutableStateOf<View?>(null) }

    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            factory(ctx)
        },
        update = { rootView ->
            update(rootView)
            val anchor = anchorSelector(rootView)
            currentAnchor = anchor
            anchor?.let {
                state.updateTarget(computeRectInWindow(it))
                state.updateTargetClick { it.performClick() }
            }
        }
    )

    // Listen to layout/scroll changes to keep rect in sync
    DisposableEffect(currentAnchor, composeRoot) {
        val anchor = currentAnchor
        if (anchor == null) return@DisposableEffect onDispose { }
        val vto = anchor.viewTreeObserver
        val onGlobal = ViewTreeObserver.OnGlobalLayoutListener {
            state.updateTarget(computeRectInWindow(anchor))
            state.updateTargetClick { anchor.performClick() }
        }
        val onScroll = ViewTreeObserver.OnScrollChangedListener {
            state.updateTarget(computeRectInWindow(anchor))
        }
        vto.addOnGlobalLayoutListener(onGlobal)
        vto.addOnScrollChangedListener(onScroll)
        onDispose {
            if (vto.isAlive) {
                vto.removeOnGlobalLayoutListener(onGlobal)
                vto.removeOnScrollChangedListener(onScroll)
            }
        }
    }
}
