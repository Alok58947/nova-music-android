package com.novamusic.app.core.util

import java.util.Locale

fun formatDuration(ms: Long): String {
    if (ms <= 0L) return "0:00"
    val totalSeconds = ms / 1000
    val hours = totalSeconds / 3600
    val minutes = (totalSeconds % 3600) / 60
    val seconds = totalSeconds % 60
    return if (hours > 0) {
        String.format(Locale.US, "%d:%02d:%02d", hours, minutes, seconds)
    } else {
        String.format(Locale.US, "%d:%02d", minutes, seconds)
    }
}

fun formatPosition(ms: Long): String = if (ms < 0) "0:00" else formatDuration(ms)

fun greetingForHour(hour: Int): String = when (hour) {
    in 5..11 -> "Good morning"
    in 12..16 -> "Good afternoon"
    in 17..21 -> "Good evening"
    else -> "Good night"
}

fun initialsOf(name: String): String {
    val words = name.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
    return when {
        words.isEmpty() -> "N"
        words.size == 1 -> words.first().take(1).uppercase(Locale.US)
        else -> (words[0].take(1) + words[1].take(1)).uppercase(Locale.US)
    }
}

fun cleanText(value: String?): String? =
    value?.replace(Regex("<[^>]*>"), "")?.trim()?.takeIf { it.isNotEmpty() }
