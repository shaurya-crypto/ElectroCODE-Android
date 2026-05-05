package com.ayan.electrocode.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ayan.electrocode.usb.ConnectionState
import com.ayan.electrocode.usb.UsbSerialManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class EditorViewModel(application: Application) : AndroidViewModel(application) {

    private val usbManager = UsbSerialManager(application)

    private val _editorText = MutableStateFlow("")
    val editorText: StateFlow<String> = _editorText.asStateFlow()

    private val _currentFileName = MutableStateFlow("main.py")
    val currentFileName: StateFlow<String> = _currentFileName.asStateFlow()

    val connectionState: StateFlow<ConnectionState> = usbManager.connectionState

    private val _consoleLog = MutableStateFlow("> MicroPython REPL initializing...\n")
    val consoleLog: StateFlow<String> = _consoleLog.asStateFlow()

    private val _picoFiles = MutableStateFlow<List<String>>(emptyList())
    val picoFiles: StateFlow<List<String>> = _picoFiles.asStateFlow()

    private val _showSaveDialog = MutableStateFlow(false)
    val showSaveDialog: StateFlow<Boolean> = _showSaveDialog.asStateFlow()

    private val _showNewFileDialog = MutableStateFlow(false)
    val showNewFileDialog: StateFlow<Boolean> = _showNewFileDialog.asStateFlow()

    private val _hardwareErrorEvent = MutableSharedFlow<String>(extraBufferCapacity = 1)
    val hardwareErrorEvent: SharedFlow<String> = _hardwareErrorEvent.asSharedFlow()

    val rawBuffer = StringBuilder()
    private val consoleBuffer = StringBuilder("> MicroPython REPL initializing...\n")
    
    @Volatile
    private var isSystemExecuting = false

    init {
        viewModelScope.launch(Dispatchers.Default) {
            usbManager.incomingData.collect { newText ->
                rawBuffer.append(newText)

                if (rawBuffer.length > 50000) {
                    rawBuffer.delete(0, rawBuffer.length - 25000)
                }

                val currentStream = rawBuffer.toString()

                if (isSystemExecuting) {
                    if (currentStream.contains("OSError:") || currentStream.contains("Traceback (most recent call last):")) {
                        viewModelScope.launch {
                            _hardwareErrorEvent.emit("Hardware Error: Operation Failed (Check Storage & Formatting).")
                        }
                        rawBuffer.clear()
                    }
                }

                val filesRegex = Regex("\\[FILES\\](.*?)\\[/FILES\\]", RegexOption.DOT_MATCHES_ALL)
                val filesMatch = filesRegex.find(currentStream)
                if (filesMatch != null) {
                    val rawArrayStr = filesMatch.groupValues[1]
                    val cleaned = rawArrayStr
                        .replace("[", "").replace("]", "")
                        .replace("'", "").replace("\"", "")
                        .split(",")
                        .map { it.trim() }
                        .filter { it.isNotEmpty() }

                    _picoFiles.value = cleaned
                    rawBuffer.replace(filesMatch.range.first, filesMatch.range.last + 1, "")
                }

                if (!isSystemExecuting) {
                    val cleanStream = newText.replace(">>> ", "").replace("... ", "")
                    consoleBuffer.append(cleanStream)
                    if (consoleBuffer.length > 10000) {
                        consoleBuffer.delete(0, consoleBuffer.length - 5000)
                    }
                    _consoleLog.value = consoleBuffer.toString()
                }
            }
        }
    }

    fun setShowSaveDialog(show: Boolean) {
        _showSaveDialog.value = show
    }

    fun setShowNewFileDialog(show: Boolean) {
        _showNewFileDialog.value = show
    }

    fun createNewFile(name: String) {
        val validName = if (name.endsWith(".py")) name else "$name.py"
        setFileName(validName)
        updateEditorText("") // Flushes editor cleanly
        saveFileToPico() // Pushes the empty block formatting correctly over hex loop
    }

    fun fetchPicoFiles() {
        if (connectionState.value == ConnectionState.Connected) {
            viewModelScope.launch(Dispatchers.IO) {
                isSystemExecuting = true
                usbManager.writeRaw(byteArrayOf(0x03))
                delay(100)
                val cmd = "import os; print('\\n[FILES]' + str(os.listdir()) + '[/FILES]\\n')\r\n"
                usbManager.write(cmd)
                delay(300)
                isSystemExecuting = false
            }
        }
    }

    fun openFile(name: String) {
        if (connectionState.value == ConnectionState.Connected) {
            setFileName(name)
            viewModelScope.launch(Dispatchers.IO) {
                isSystemExecuting = true
                usbManager.writeRaw(byteArrayOf(0x03))
                delay(100)
                
                // Flush buffer aggressively resolving prompt artifacts
                rawBuffer.clear()
                
                val cmd = "print(open('${name}').read())\r\n"
                usbManager.writeRaw(cmd.toByteArray(Charsets.UTF_8))
                delay(400) // Buffer accumulation 
                
                var content = rawBuffer.toString()
                content = content.replace(">>> ", "").replace("... ", "")
                
                // Discard execution echo artifact securely resolving IDE bugs
                if (content.contains("print(open('${name}').read())")) {
                    content = content.substringAfter("print(open('${name}').read())").trimStart()
                }
                
                _editorText.value = content.trimEnd()
                
                rawBuffer.clear()
                isSystemExecuting = false
            }
        }
    }

    fun deleteFile(name: String) {
        if (connectionState.value == ConnectionState.Connected) {
            viewModelScope.launch(Dispatchers.IO) {
                isSystemExecuting = true
                usbManager.writeRaw(byteArrayOf(0x03))
                delay(100)
                val cmd = "import os; os.remove('${name}')\r\n"
                usbManager.write(cmd)
                delay(300)
                isSystemExecuting = false
                fetchPicoFiles()
            }
        }
    }

    fun renameFile(oldName: String, newName: String) {
        if (connectionState.value == ConnectionState.Connected) {
            viewModelScope.launch(Dispatchers.IO) {
                isSystemExecuting = true
                usbManager.writeRaw(byteArrayOf(0x03))
                delay(100)
                val cmd = "import os; os.rename('${oldName}', '${newName}')\r\n"
                usbManager.write(cmd)
                delay(300)
                isSystemExecuting = false
                
                if (_currentFileName.value == oldName) {
                    setFileName(newName)
                }
                fetchPicoFiles()
            }
        }
    }

    fun saveFileToPico() {
        if (connectionState.value == ConnectionState.Connected) {
            val fileName = _currentFileName.value
            val text = _editorText.value

            viewModelScope.launch(Dispatchers.IO) {
                isSystemExecuting = true
                
                usbManager.writeRaw(byteArrayOf(0x03))
                delay(150)

                usbManager.write("import ubinascii\r\n")
                delay(50)
                
                usbManager.write("f = open('${fileName}', 'w')\r\n")
                delay(100)

                val hexText = text.toByteArray(Charsets.UTF_8).joinToString("") { "%02x".format(it) }
                val chunks = hexText.chunked(128) 

                for (chunk in chunks) {
                    usbManager.write("f.write(ubinascii.unhexlify(b'$chunk'))\r\n")
                    delay(50) 
                }

                usbManager.write("f.close()\r\n")
                delay(150)
                isSystemExecuting = false
                
                fetchPicoFiles()
            }
        }
    }

    fun updateEditorText(newText: String) {
        _editorText.value = newText
    }

    fun setFileName(name: String) {
        _currentFileName.value = name
    }

    fun connectDevice() {
        usbManager.connect()
    }

    fun executeScript() {
        if (connectionState.value == ConnectionState.Connected) {
            viewModelScope.launch(Dispatchers.IO) {
                usbManager.writeRaw(byteArrayOf(0x03))
                delay(100)
                // Execute precisely terminating hardware wait locks effectively mapping literal bytes natively
                val cmd = "exec(open('${_currentFileName.value}').read())\r\n"
                usbManager.writeRaw(cmd.toByteArray(Charsets.UTF_8))
            }
        }
    }

    fun sendInterrupt() {
        if (connectionState.value == ConnectionState.Connected) {
            usbManager.writeRaw(byteArrayOf(0x03)) 
        }
    }

    override fun onCleared() {
        super.onCleared()
        usbManager.cleanup()
    }
}
