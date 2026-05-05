package com.ayan.electrocode.usb

import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.hardware.usb.UsbDevice
import android.hardware.usb.UsbManager
import android.os.Build
import androidx.core.content.ContextCompat
import com.hoho.android.usbserial.driver.CdcAcmSerialDriver
import com.hoho.android.usbserial.driver.ProbeTable
import com.hoho.android.usbserial.driver.UsbSerialPort
import com.hoho.android.usbserial.driver.UsbSerialProber
import com.hoho.android.usbserial.util.SerialInputOutputManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class UsbSerialManager(private val context: Context) : SerialInputOutputManager.Listener {

    companion object {
        private const val ACTION_USB_PERMISSION = "com.ayan.electrocode.GRANT_USB"
    }

    private val usbManager = context.getSystemService(Context.USB_SERVICE) as UsbManager
    private var usbSerialPort: UsbSerialPort? = null
    private var ioManager: SerialInputOutputManager? = null

    private val scope = CoroutineScope(Dispatchers.IO)

    private val _connectionState = MutableStateFlow<ConnectionState>(ConnectionState.Disconnected)
    val connectionState: StateFlow<ConnectionState> = _connectionState.asStateFlow()

    private val _incomingData = MutableSharedFlow<String>(extraBufferCapacity = 64)
    val incomingData: SharedFlow<String> = _incomingData.asSharedFlow()

    private val usbReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            when (intent?.action) {
                ACTION_USB_PERMISSION -> {
                    synchronized(this) {
                        val device: UsbDevice? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            intent.getParcelableExtra(UsbManager.EXTRA_DEVICE, UsbDevice::class.java)
                        } else {
                            @Suppress("DEPRECATION")
                            intent.getParcelableExtra(UsbManager.EXTRA_DEVICE)
                        }

                        if (intent.getBooleanExtra(UsbManager.EXTRA_PERMISSION_GRANTED, false)) {
                            device?.let { connect() } 
                        } else {
                            _connectionState.value = ConnectionState.Disconnected
                        }
                    }
                }
                UsbManager.ACTION_USB_DEVICE_ATTACHED -> {
                    // Triggers auto-connecting loops upon physical attachment instances securely natively
                    connect()
                }
                UsbManager.ACTION_USB_DEVICE_DETACHED -> {
                    val device: UsbDevice? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        intent.getParcelableExtra(UsbManager.EXTRA_DEVICE, UsbDevice::class.java)
                    } else {
                        @Suppress("DEPRECATION")
                        intent.getParcelableExtra(UsbManager.EXTRA_DEVICE)
                    }

                    // Directly intercepting detach loops executing robust UI tear downs smoothly natively
                    if (usbSerialPort?.device == device) {
                        disconnect()
                    }
                }
            }
        }
    }

    init {
        val filter = IntentFilter().apply {
            addAction(ACTION_USB_PERMISSION)
            addAction(UsbManager.ACTION_USB_DEVICE_ATTACHED)
            addAction(UsbManager.ACTION_USB_DEVICE_DETACHED)
        }
        
        ContextCompat.registerReceiver(
            context,
            usbReceiver,
            filter,
            ContextCompat.RECEIVER_NOT_EXPORTED
        )

        // Force native OS check bypassing stale UI sync vulnerabilities instantly
        connect()
    }

    fun connect() {
        _connectionState.value = ConnectionState.Connecting

        val customTable = ProbeTable()
        customTable.addProduct(0x2E8A, 0x0005, CdcAcmSerialDriver::class.java)

        val prober = UsbSerialProber(customTable)
        
        val availableDrivers = prober.findAllDrivers(usbManager)
        
        if (availableDrivers.isEmpty()) {
            availableDrivers.addAll(UsbSerialProber.getDefaultProber().findAllDrivers(usbManager))
        }

        if (availableDrivers.isEmpty()) {
            _connectionState.value = ConnectionState.Disconnected
            return
        }

        val driver = availableDrivers[0]
        val device = driver.device

        if (!usbManager.hasPermission(device)) {
            val intentFlags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                PendingIntent.FLAG_MUTABLE
            } else {
                0
            }
            val permissionIntent = PendingIntent.getBroadcast(
                context,
                0,
                Intent(ACTION_USB_PERMISSION),
                intentFlags
            )
            usbManager.requestPermission(device, permissionIntent)
            return 
        }

        try {
            val connection = usbManager.openDevice(device)
            if (connection == null) {
                _connectionState.value = ConnectionState.Disconnected
                return
            }

            usbSerialPort = driver.ports[0]
            usbSerialPort?.open(connection)
            
            usbSerialPort?.setParameters(
                115200,
                8,
                UsbSerialPort.STOPBITS_1,
                UsbSerialPort.PARITY_NONE
            )

            ioManager = SerialInputOutputManager(usbSerialPort, this)
            ioManager?.start()
            
            _connectionState.value = ConnectionState.Connected
        } catch (e: Exception) {
            disconnect()
        }
    }

    fun write(data: String) {
        if (_connectionState.value != ConnectionState.Connected) return
        scope.launch {
            try {
                usbSerialPort?.write(data.toByteArray(Charsets.UTF_8), 2000)
            } catch (e: Exception) {
                disconnect()
            }
        }
    }

    fun writeRaw(bytes: ByteArray) {
        if (_connectionState.value != ConnectionState.Connected) return
        scope.launch {
            try {
                usbSerialPort?.write(bytes, 2000)
            } catch (e: Exception) {
                disconnect()
            }
        }
    }

    fun disconnect() {
        try {
            _connectionState.value = ConnectionState.Disconnected
            ioManager?.stop()
            ioManager = null
            usbSerialPort?.close()
            usbSerialPort = null
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun cleanup() {
        disconnect()
        try {
            context.unregisterReceiver(usbReceiver)
        } catch (e: Exception) {
            // Secure pass bounds mapped handling native un-registered traps globally natively
        }
    }

    override fun onNewData(data: ByteArray?) {
        data?.let {
            val decodedString = String(it, Charsets.UTF_8)
            scope.launch {
                _incomingData.emit(decodedString) 
            }
        }
    }

    override fun onRunError(e: Exception?) {
        scope.launch {
            disconnect()
        }
    }
}
