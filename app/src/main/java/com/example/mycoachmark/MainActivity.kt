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
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.mycoachmark.tourtip.TargetType
import com.example.mycoachmark.tourtip.Tooltip
import com.example.mycoachmark.tourtip.Coachmark
import com.example.mycoachmark.tourtip.overlay.RoundedRectRenderer
import com.example.mycoachmark.tourtip.state.TourtipState
import com.example.mycoachmark.tourtip.state.rememberTourtipState
import com.example.mycoachmark.tourtip.state.tourtipAndroidViewTarget
import com.example.mycoachmark.tourtip.state.tourtipComposableTarget
import com.example.mycoachmark.ui.theme.MyCoachMarkTheme
import com.example.mycoachmark.view.HeaderView
import com.example.mycoachmark.tourtip.interop.AndroidViewCoachmarkTarget
import com.example.mycoachmark.tourtip.interop.findByContentDescriptionContains

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyCoachMarkTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    val context = LocalContext.current
                    val coachmarkState = rememberTourtipState(initiallyVisible = true)

                    AndroidViewContentTest(
                        innerPadding,
                        context,
                        coachmarkState,
                        { actionClick(context) },
                        "AndroidView"
                    )
//                    ComposeContentTest(
//                        innerPadding,
//                        context,
//                        coachmarkState,
//                    ) { actionClick(context) }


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
                    this.onAction1Click = {
                        actionClick(context)
                    }
                }
            },
            update = { it ->
                it as HeaderView
                it.setTitle(title)
                it.showAction(true)
                it.onBackClick = {}
                it.onAction1Click = { }
            },
            anchorSelector = {
                it.findByContentDescriptionContains("Ação")
            }
        )

        Button(
            modifier = Modifier.align(Alignment.Center),
            onClick = {
                Toast.makeText(context, "Bacon", Toast.LENGTH_SHORT).show()
            }) {
            Text("Center")
        }

        Coachmark(
            state = coachmarkState,
            onDismiss = { coachmarkState.dismiss() },
            onTargetClick = { actionClick(context) }
        ) { modifier ->
            Tooltip(
                modifier = modifier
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
                .align(alignment = Alignment.Center)
                .tourtipComposableTarget(coachmarkState),
            text = "Teste com compose"
        )

        Coachmark(
            state = coachmarkState,
            overlayRenderer = RoundedRectRenderer(),
            targetToTooltipSpacing = 32.dp,
            onDismiss = { coachmarkState.dismiss() },
            targetType = TargetType.Compose,
            onTargetClick = { actionClick(context) }
        ) { modifier ->
            Tooltip(
                modifier = modifier
                    .focusable(),
                padding = 16.dp
            ) {
                coachmarkState.dismiss()
            }
        }
    }
}

