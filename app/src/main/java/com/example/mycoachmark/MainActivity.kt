package com.example.mycoachmark

import android.content.Context
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ComposableTarget
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.mycoachmark.tourtip.Tooltip
import com.example.mycoachmark.tourtip.TourtipAndroidView
import com.example.mycoachmark.tourtip.TourtipComposable
import com.example.mycoachmark.tourtip.overlay.RoundedRectRenderer
import com.example.mycoachmark.tourtip.state.TourtipState
import com.example.mycoachmark.tourtip.state.rememberCoachmarkState
import com.example.mycoachmark.tourtip.state.tourtipAndroidViewTarget
import com.example.mycoachmark.tourtip.state.tourtipComposableTarget
import com.example.mycoachmark.ui.theme.MyCoachMarkTheme
import com.example.mycoachmark.view.HeaderView
import com.example.testheader.coachmark.interop.AndroidViewCoachmarkTarget
import com.example.testheader.coachmark.interop.findByContentDescriptionContains

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyCoachMarkTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    val context = LocalContext.current
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                    ) {
                        val coachmarkState = rememberCoachmarkState(initiallyVisible = true)

//                        AndroidViewContentTest(
//                            innerPadding,
//                            context,
//                            coachmarkState,
//                            { actionClick(context) },
//                            "AndroidView"
//                        )
                        ComposeContentTest(
                            innerPadding,
                            context,
                            coachmarkState,
                        ) { actionClick(context) }
                    }
                }
            }
        }
    }

    fun actionClick(context: Context) = {
        Toast.makeText(context, "Botão de ação", Toast.LENGTH_SHORT).show()
    }
}


@Composable
fun AndroidViewContentTest(
    innerPadding: PaddingValues,
    context: Context,
    coachmarkState: TourtipState,
    actionClick: (Context) -> Unit,
    title: String
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding),
    ) {
        AndroidViewCoachmarkTarget(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .tourtipAndroidViewTarget(coachmarkState),
            state = coachmarkState,
            factory = { context ->
                HeaderView(context).apply {
                    setTitle(title)
                    showAction(true)
                    setActionIcon(R.drawable.baseline_stars_24)
                    this.onBackClick = {
                        Toast.makeText(
                            context,
                            "Botão de voltar",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                    this.onActionClick = {
                        actionClick(context)
                    }
                }
            },
            update = { it ->
                it as HeaderView
                it.setTitle(title)
                it.showAction(true)
                it.onBackClick = {}
                it.onActionClick = { }
            },
            anchorSelector = {
                it.findByContentDescriptionContains("Ação")
            }
        )



        TourtipAndroidView(
            state = coachmarkState,
            onDismiss = { coachmarkState.dismiss() },
            onTargetClick = { actionClick(context) }
        ) {
            Tooltip(
                modifier = Modifier
                    .focusable(),
                padding = 16.dp
            ) {
                coachmarkState.dismiss()
            }
        }
    }
}

@Composable
fun ComposeContentTest(
    innerPadding: PaddingValues,
    context: Context,
    coachmarkState: TourtipState,
    actionClick: (Context) -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding),
    ) {

        Text(
            modifier = Modifier
                .padding(64.dp)
                .tourtipComposableTarget(coachmarkState),
            text = "Teste com compose"
        )

        TourtipComposable(
            state = coachmarkState,
            overlayRenderer = RoundedRectRenderer(),
            targetToTooltipSpacing = 32.dp,
            onDismiss = { coachmarkState.dismiss() },
            onTargetClick = { actionClick(context) }
        ) {
            Tooltip(
                modifier = Modifier
                    .focusable(),
                padding = 16.dp
            ) {
                coachmarkState.dismiss()
            }
        }
    }
}

