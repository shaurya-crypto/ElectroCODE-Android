package com.ayan.electrocode.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation

class PythonSyntaxTransformation : VisualTransformation {

    private val keywordColor = Color(0xFFFF9800) // Deep Orange
    private val builtInColor = Color(0xFF03A9F4) // Bright Blue
    private val stringColor = Color(0xFF8BC34A)  // Vibrant Green
    private val numberColor = Color(0xFF00BCD4)  // Cyan
    private val commentColor = Color(0xFF9E9E9E) // Grey
    
    // Ordered sequentially capturing strings and hashes natively avoiding internal overlaps 
    private val pattern = Regex(
        "(?m)^\\s*#.*$|(\".*?\"|'.*?')|\\b(def|import|class|if|return|else|elif|for|while|try|except|finally|with|as|pass|break|continue|global|nonlocal|lambda|yield|True|False|None|and|or|not|is|in|from)\\b|\\b(print|len|range|str|int|float|bool|list|dict|set|tuple|type|id|dir|help|open)\\b|\\b\\d+(\\.\\d+)?\\b"
    )

    override fun filter(text: AnnotatedString): TransformedText {
        val annotatedString = buildAnnotatedString {
            append(text.text)
            
            val matches = pattern.findAll(text.text)
            for (match in matches) {
                val value = match.value
                val style = when {
                    value.trimStart().startsWith("#") -> SpanStyle(color = commentColor)
                    value.startsWith("\"") || value.startsWith("'") -> SpanStyle(color = stringColor)
                    match.groups[2] != null -> SpanStyle(color = keywordColor) 
                    match.groups[3] != null -> SpanStyle(color = builtInColor) 
                    else -> SpanStyle(color = numberColor) 
                }
                addStyle(style, match.range.first, match.range.last + 1)
            }
        }
        return TransformedText(annotatedString, OffsetMapping.Identity)
    }
}
