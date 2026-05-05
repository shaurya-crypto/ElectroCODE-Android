package com.ayan.electrocode.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.SuggestionChipDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ayan.electrocode.ui.components.PythonSyntaxTransformation
import com.ayan.electrocode.ui.theme.EditorBackground
import com.ayan.electrocode.ui.theme.EditorSurfaceVariant
import com.ayan.electrocode.ui.theme.GutterBackground
import com.ayan.electrocode.ui.theme.GutterForeground
import com.ayan.electrocode.ui.theme.TextPrimary
import com.ayan.electrocode.ui.theme.JetBrainsMono
import com.ayan.electrocode.utils.PythonDictionary

@Composable
fun EditorComponent(
    editorText: String,
    onTextChanged: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var textFieldValue by remember { mutableStateOf(TextFieldValue(editorText)) }

    LaunchedEffect(editorText) {
        if (editorText != textFieldValue.text) {
            textFieldValue = TextFieldValue(
                text = editorText,
                selection = TextRange(editorText.length)
            )
        }
    }

    val cursorPosition = textFieldValue.selection.start
    val safeCursorPosition = if (cursorPosition > textFieldValue.text.length) textFieldValue.text.length else if (cursorPosition < 0) 0 else cursorPosition
    
    val codeBeforeCursor = textFieldValue.text.substring(0, safeCursorPosition)
    val activeWord = codeBeforeCursor.takeLastWhile { it.isLetterOrDigit() || it == '_' }

    val suggestions = if (activeWord.isNotEmpty()) {
        PythonDictionary.tokens.filter { it.startsWith(activeWord, ignoreCase = true) && it != activeWord }
    } else {
        emptyList()
    }

    val lineCount = textFieldValue.text.count { it == '\n' } + 1
    val verticalScrollState = rememberScrollState()

    Column(modifier = modifier.fillMaxSize().background(EditorBackground)) {
        
        if (suggestions.isNotEmpty()) {
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(EditorSurfaceVariant)
                    .padding(horizontal = 4.dp, vertical = 2.dp)
            ) {
                items(suggestions) { suggestion ->
                    SuggestionChip(
                        onClick = {
                            val prefix = textFieldValue.text.substring(0, safeCursorPosition - activeWord.length)
                            val suffix = textFieldValue.text.substring(safeCursorPosition)
                            val insertion = "$prefix$suggestion$suffix"
                            
                            val newCursorPos = prefix.length + suggestion.length
                            
                            val newState = TextFieldValue(text = insertion, selection = TextRange(newCursorPos))
                            textFieldValue = newState
                            onTextChanged(insertion)
                        },
                        label = { Text(suggestion, color = TextPrimary, style = MaterialTheme.typography.bodySmall) },
                        modifier = Modifier.padding(horizontal = 4.dp),
                        colors = SuggestionChipDefaults.suggestionChipColors(
                            containerColor = EditorBackground
                        )
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().weight(1f).verticalScroll(verticalScrollState)
        ) {
            Column(
                modifier = Modifier
                    .width(48.dp)
                    .background(GutterBackground)
                    .padding(vertical = 12.dp),
                horizontalAlignment = androidx.compose.ui.Alignment.End
            ) {
                for (i in 1..lineCount) {
                    Text(
                        text = i.toString(),
                        color = GutterForeground,
                        fontFamily = JetBrainsMono,
                        fontSize = 14.sp,
                        modifier = Modifier.padding(end = 8.dp)
                    )
                }
            }

            BasicTextField(
                value = textFieldValue,
                onValueChange = { newValue ->
                    textFieldValue = newValue
                    onTextChanged(newValue.text)
                },
                textStyle = TextStyle(
                    color = TextPrimary,
                    fontFamily = JetBrainsMono,
                    fontSize = 14.sp,
                    lineHeight = 20.sp
                ),
                cursorBrush = SolidColor(TextPrimary),
                visualTransformation = PythonSyntaxTransformation(),
                modifier = Modifier
                    .weight(1f)
                    .horizontalScroll(rememberScrollState())
                    .padding(12.dp)
            )
        }
    }
}
