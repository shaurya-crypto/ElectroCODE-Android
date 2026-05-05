package com.ayan.electrocode.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.InsertDriveFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ayan.electrocode.ui.theme.EditorSurface
import com.ayan.electrocode.ui.theme.EditorSurfaceVariant
import com.ayan.electrocode.ui.theme.GutterForeground
import com.ayan.electrocode.ui.theme.StatusError
import com.ayan.electrocode.ui.theme.TextPrimary
import com.ayan.electrocode.ui.theme.TextSecondary

@Composable
fun SaveFileDialog(
    currentFileName: String,
    picoFiles: List<String>,
    onDismissRequest: () -> Unit,
    onSaveConfirm: (String) -> Unit
) {
    var inputName by remember { mutableStateOf(currentFileName) }

    // Collision evaluating logic natively mapping distinct overwrite scenarios safely
    val isCollision = inputName != currentFileName && picoFiles.contains(inputName)

    AlertDialog(
        onDismissRequest = onDismissRequest,
        containerColor = EditorSurfaceVariant,
        title = { Text(text = "Save File to Pico", color = TextPrimary, fontWeight = FontWeight.Bold) },
        text = {
            Column {
                OutlinedTextField(
                    value = inputName,
                    onValueChange = { inputName = it },
                    singleLine = true,
                    label = { Text("File Name", color = TextSecondary) },
                    modifier = Modifier.fillMaxWidth()
                )

                if (isCollision) {
                    Text(
                        text = "Warning: A distinct file named '$inputName' already exists. Saving will overwrite it permanently.",
                        style = MaterialTheme.typography.bodySmall,
                        color = StatusError,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Existing Device Files:",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextPrimary,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                // Isolated device volume visualizer bounded dynamically ensuring dialog doesn't bloat endlessly
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 120.dp)
                        .background(EditorSurface)
                        .padding(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    items(picoFiles) { fileName ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.InsertDriveFile,
                                contentDescription = null,
                                tint = GutterForeground,
                                modifier = Modifier
                                    .padding(end = 4.dp)
                                    .height(16.dp)
                            )
                            Text(
                                text = fileName,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSaveConfirm(inputName) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isCollision) StatusError else MaterialTheme.colorScheme.primary
                )
            ) {
                Text(text = if (isCollision) "Overwrite" else "Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismissRequest) {
                Text("Cancel", color = TextSecondary)
            }
        }
    )
}
