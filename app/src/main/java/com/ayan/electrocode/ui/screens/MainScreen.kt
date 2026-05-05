package com.ayan.electrocode.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.InsertDriveFile
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ayan.electrocode.ui.theme.EditorBackground
import com.ayan.electrocode.ui.theme.EditorSurface
import com.ayan.electrocode.ui.theme.EditorSurfaceVariant
import com.ayan.electrocode.ui.theme.GutterForeground
import com.ayan.electrocode.ui.theme.StatusError
import com.ayan.electrocode.ui.theme.StatusSuccess
import com.ayan.electrocode.ui.theme.TextPrimary
import com.ayan.electrocode.ui.theme.TextSecondary
import com.ayan.electrocode.usb.ConnectionState
import com.ayan.electrocode.viewmodel.EditorViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    viewModel: EditorViewModel = viewModel()
) {
    val editorText by viewModel.editorText.collectAsState()
    val currentFileName by viewModel.currentFileName.collectAsState()
    val connectionState by viewModel.connectionState.collectAsState()
    val consoleLog by viewModel.consoleLog.collectAsState()
    val picoFiles by viewModel.picoFiles.collectAsState()
    val showSaveDialog by viewModel.showSaveDialog.collectAsState()
    val showNewFileDialog by viewModel.showNewFileDialog.collectAsState()
    
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current

    val requireConnection = { action: () -> Unit ->
        if (connectionState == ConnectionState.Connected) {
            action()
        } else {
            Toast.makeText(context, "No compatible device connected.", Toast.LENGTH_SHORT).show()
        }
    }

    LaunchedEffect(Unit) {
        viewModel.hardwareErrorEvent.collect { errorMessage ->
            Toast.makeText(context, errorMessage, Toast.LENGTH_LONG).show()
        }
    }

    if (showSaveDialog) {
        SaveFileDialog(
            currentFileName = currentFileName,
            picoFiles = picoFiles,
            onDismissRequest = { viewModel.setShowSaveDialog(false) },
            onSaveConfirm = { newName ->
                viewModel.setShowSaveDialog(false)
                viewModel.setFileName(newName)
                viewModel.saveFileToPico()
            }
        )
    }

    if (showNewFileDialog) {
        NewFileDialog(
            onDismissRequest = { viewModel.setShowNewFileDialog(false) },
            onCreateConfirm = { newName ->
                viewModel.setShowNewFileDialog(false)
                viewModel.createNewFile(newName)
            }
        )
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = false,
        drawerContent = {
            ModalDrawerSheet(
                drawerShape = RectangleShape,
                drawerContainerColor = EditorSurface,
                modifier = Modifier
                    .width(320.dp)
                    .fillMaxHeight()
            ) {
                SidebarContent(
                    files = picoFiles,
                    onFileClick = {
                        viewModel.openFile(it)
                        coroutineScope.launch { drawerState.close() }
                    },
                    onRefreshClick = { viewModel.fetchPicoFiles() },
                    onDeleteClick = { viewModel.deleteFile(it) },
                    onRenameSubmit = { oldName, newName -> viewModel.renameFile(oldName, newName) }
                )
            }
        }
    ) {
        Scaffold(
            topBar = {
                CenterAlignedTopAppBar(
                    title = {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = currentFileName,
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                            Text(
                                text = connectionState.javaClass.simpleName,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (connectionState == ConnectionState.Connected) 
                                    StatusSuccess 
                                else TextSecondary
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(
                            onClick = {
                                requireConnection { coroutineScope.launch { drawerState.snapTo(DrawerValue.Open) } }
                            }
                        ) {
                            Icon(imageVector = Icons.Default.Menu, contentDescription = "Menu", tint = TextPrimary)
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = { requireConnection { viewModel.setShowNewFileDialog(true) } }
                        ) {
                            Icon(imageVector = Icons.Default.Add, contentDescription = "New File", tint = TextPrimary)
                        }
                        IconButton(
                            onClick = { 
                                requireConnection { 
                                    viewModel.fetchPicoFiles()
                                    viewModel.setShowSaveDialog(true) 
                                } 
                            }
                        ) {
                            Icon(imageVector = Icons.Default.Save, contentDescription = "Save", tint = TextPrimary)
                        }
                        IconButton(
                            onClick = { requireConnection { viewModel.executeScript() } }
                        ) {
                            Icon(imageVector = Icons.Default.PlayArrow, contentDescription = "Run", tint = StatusSuccess)
                        }
                        IconButton(
                            onClick = { requireConnection { viewModel.sendInterrupt() } }
                        ) {
                            Icon(imageVector = Icons.Default.Stop, contentDescription = "Stop", tint = StatusError)
                        }
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = EditorSurfaceVariant
                    )
                )
            },
            containerColor = EditorBackground
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                EditorComponent(
                    editorText = editorText,
                    onTextChanged = { viewModel.updateEditorText(it) },
                    modifier = Modifier.weight(0.7f) 
                )
                Spacer(modifier = Modifier.height(1.dp).fillMaxWidth().background(GutterForeground))
                ConsoleComponent(
                    consoleText = consoleLog,
                    modifier = Modifier.weight(0.3f) 
                )
            }
        }
    }
}

@Composable
fun SidebarContent(
    files: List<String>,
    onFileClick: (String) -> Unit,
    onRefreshClick: () -> Unit,
    onDeleteClick: (String) -> Unit,
    onRenameSubmit: (String, String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 4.dp, vertical = 8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(end = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "EXPLORER",
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = 4.dp)
            )
            IconButton(onClick = onRefreshClick) {
                Icon(imageVector = Icons.Default.Refresh, contentDescription = "Refresh", tint = TextSecondary)
            }
        }
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Text(
            text = "PICO W FILES",
            style = MaterialTheme.typography.labelMedium,
            color = TextPrimary,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(start = 8.dp, bottom = 8.dp)
        )
        
        if (files.isEmpty()) {
            Text(
                text = "No files found or device disconnected.",
                style = MaterialTheme.typography.bodySmall,
                color = GutterForeground,
                modifier = Modifier.padding(start = 8.dp, top = 4.dp)
            )
        } else {
            files.forEach { fileName ->
                FileItemNode(
                    name = fileName,
                    onClick = { onFileClick(fileName) },
                    onDelete = { onDeleteClick(fileName) },
                    onRename = { newName -> onRenameSubmit(fileName, newName) }
                )
            }
        }
    }
}

@Composable
fun FileItemNode(
    name: String,
    onClick: () -> Unit,
    onDelete: () -> Unit,
    onRename: (String) -> Unit
) {
    var showRenameDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var renameInput by remember { mutableStateOf(name) }

    if (showRenameDialog) {
        AlertDialog(
            onDismissRequest = { showRenameDialog = false },
            title = { Text(text = "Rename File", color = TextPrimary) },
            text = {
                OutlinedTextField(
                    value = renameInput,
                    onValueChange = { renameInput = it },
                    singleLine = true
                )
            },
            confirmButton = {
                Button(onClick = {
                    onRename(renameInput)
                    showRenameDialog = false
                }) {
                    Text("Rename")
                }
            },
            dismissButton = {
                TextButton(onClick = { showRenameDialog = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            },
            containerColor = EditorSurfaceVariant
        )
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text(text = "Confirm Delete", color = StatusError, fontWeight = FontWeight.Bold) },
            text = { Text("Are you sure you want to permanently delete $name from the Pico?", color = TextPrimary) },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = StatusError),
                    onClick = {
                        onDelete()
                        showDeleteDialog = false
                    }
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            },
            containerColor = EditorSurfaceVariant
        )
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 4.dp, horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            Icon(
                imageVector = Icons.Default.InsertDriveFile,
                contentDescription = "File",
                tint = GutterForeground,
                modifier = Modifier.padding(end = 6.dp)
            )
            Text(
                text = name,
                style = MaterialTheme.typography.bodyMedium,
                color = TextPrimary
            )
        }
        Row {
            IconButton(onClick = { showRenameDialog = true }) {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = "Rename",
                    tint = TextSecondary
                )
            }
            IconButton(onClick = { showDeleteDialog = true }) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Delete",
                    tint = StatusError
                )
            }
        }
    }
}
