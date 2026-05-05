package com.ayan.electrocode.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ayan.electrocode.ui.theme.EditorSurfaceVariant
import com.ayan.electrocode.ui.theme.TextPrimary
import com.ayan.electrocode.ui.theme.TextSecondary

@Composable
fun NewFileDialog(
    onDismissRequest: () -> Unit,
    onCreateConfirm: (String) -> Unit
) {
    var inputName by remember { mutableStateOf("new_file.py") }

    AlertDialog(
        onDismissRequest = onDismissRequest,
        containerColor = EditorSurfaceVariant,
        title = { Text(text = "Create New File", color = TextPrimary, fontWeight = FontWeight.Bold) },
        text = {
            Column {
                Text(
                    text = "A new empty file payload will be flashed instantly onto the Pico securely overriding stale states.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
                OutlinedTextField(
                    value = inputName,
                    onValueChange = { inputName = it },
                    singleLine = true,
                    label = { Text("File Name", color = TextSecondary) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = { onCreateConfirm(inputName) }) {
                Text("Create")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismissRequest) {
                Text("Cancel", color = TextSecondary)
            }
        }
    )
}
