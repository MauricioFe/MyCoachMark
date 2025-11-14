package com.example.mycoachmark.tourtip

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun Tooltip(
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    contentColor: Color = MaterialTheme.colorScheme.onSurface,
    padding: Dp = 8.dp,
    shapeRadius: Dp = 12.dp,
    onClickButton: () -> Unit,
) {
    Box(modifier = modifier, contentAlignment = Alignment.TopStart) {
        Card(
            colors = CardDefaults.cardColors(
                containerColor = containerColor,
                contentColor = contentColor
            ),
            shape = RoundedCornerShape(shapeRadius)
        ) {
            Box(
                Modifier
                    .padding(padding)
            ) {
                Column {
                    Text(text = "Inteligência Itaú", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "Você pode conhecer nossa inteligência artifical para ajudar você no controle das suas vendas",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Button(onClick = onClickButton) {
                        Text("Entendi")
                    }
                }
            }
        }
    }
}
