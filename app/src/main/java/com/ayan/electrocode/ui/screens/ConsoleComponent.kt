package com.ayan.electrocode.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ayan.electrocode.ui.theme.CodeTextStyle
import com.ayan.electrocode.ui.theme.EditorSurface
import com.ayan.electrocode.ui.theme.TextSecondary

@Composable
fun ConsoleComponent(
    consoleText: String,
    modifier: Modifier = Modifier
) {
    val verticalScrollState = rememberScrollState()
    val horizontalScrollState = rememberScrollState()

    // Auto-scroll to the bottom whenever text updates
    LaunchedEffect(consoleText.length) {
        verticalScrollState.scrollTo(verticalScrollState.maxValue)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(EditorSurface)
            .verticalScroll(verticalScrollState)
            .horizontalScroll(horizontalScrollState)
            .padding(8.dp)
    ) {
        SelectionContainer {
            Text(
                text = consoleText,
                style = CodeTextStyle,
                color = TextSecondary
            )
        }
    }
}
