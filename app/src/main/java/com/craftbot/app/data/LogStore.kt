package com.craftbot.app.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class LogEntry(
    val timestamp: String,
    val level: Level,
    val message: String
) {
    enum class Level { INFO, WARN, ERROR }
}

object LogStore {
    private const val MAX_LOGS = 300
    private val timeFormat = SimpleDateFormat("HH:mm:ss", Locale.US)

    private val _logs = MutableStateFlow<List<LogEntry>>(emptyList())
    val logs: StateFlow<List<LogEntry>> = _logs.asStateFlow()

    fun info(message: String) = append(LogEntry.Level.INFO, message)
    fun warn(message: String) = append(LogEntry.Level.WARN, message)
    fun error(message: String) = append(LogEntry.Level.ERROR, message)

    @Synchronized
    private fun append(level: LogEntry.Level, message: String) {
        val entry = LogEntry(
            timestamp = timeFormat.format(Date()),
            level = level,
            message = message
        )
        _logs.value = (_logs.value + entry).takeLast(MAX_LOGS)
    }

    @Synchronized
    fun clear() {
        _logs.value = emptyList()
    }
}
