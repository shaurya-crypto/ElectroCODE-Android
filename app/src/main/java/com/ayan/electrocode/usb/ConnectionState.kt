package com.ayan.electrocode.usb

/**
 * Represents the current state of the USB serial connection to the hardware device.
 */
sealed class ConnectionState {
    object Disconnected : ConnectionState()
    object Connecting : ConnectionState()
    object Connected : ConnectionState()
}
