package com.ayan.electrocode.utils

object
PythonDictionary {
    val tokens = listOf(
        "False", "None", "True", "and", "as", "assert", "async", "await", "break",
        "class", "continue", "def", "del", "elif", "else", "except", "finally", "for",
        "from", "global", "if", "import", "in", "is", "lambda", "nonlocal", "not",
        "or", "pass", "raise", "return", "try", "while", "with", "yield",
        
        // Built-ins
        "print", "len", "range", "str", "int", "float", "bool", "list", "dict",
        "set", "tuple", "type", "id", "dir", "help", "open", "abs", "min", "max",
        "sum", "all", "any", "eval", "exec", "isinstance", "issubclass",
        
        // MicroPython Standard Libs & Constants
        "machine", "time", "os", "sys", "network", "socket", "struct", "json",
        "math", "random", "re", "ubinascii", "hashlib", "binascii", "gc",
        
        // Typical Hardware
        "Pin", "ADC", "PWM", "I2C", "SPI", "UART", "Timer", "WDT", "RTC", "WLAN"
    ).sorted()
}
