package com.novamusic.app.core.util

import com.novamusic.app.core.model.Lyrics
import com.novamusic.app.core.model.LyricsLine

/**
 * Parses standard LRC files. Supports multiple timestamps per line and ignores metadata tags.
 * Lines are sorted by start time; malformed timestamps are skipped rather than crashing.
 */
object LrcParser {
    private val timestamp = Regex("\\[(\\d{1,3}):(\\d{1,2})(?:[.:](\\d{1,3}))?]")

    fun parse(raw: String): Lyrics {
        val out = mutableListOf<LyricsLine>()
        raw.lineSequence().forEach { line ->
            val matches = timestamp.findAll(line).toList()
            if (matches.isEmpty()) return@forEach
            val text = line.replace(timestamp, "").trim()
            if (text.isEmpty()) return@forEach
            matches.forEach { match ->
                val minutes = match.groupValues[1].toLongOrNull() ?: return@forEach
                val seconds = match.groupValues[2].toLongOrNull() ?: return@forEach
                val fractionRaw = match.groupValues[3]
                val millis = when (fractionRaw.length) {
                    0 -> 0L
                    1 -> fractionRaw.toLong() * 100
                    2 -> fractionRaw.toLong() * 10
                    else -> fractionRaw.take(3).toLong()
                }
                out += LyricsLine((minutes * 60 + seconds) * 1000 + millis, text)
            }
        }
        return Lyrics(out.sortedBy { it.timeMs })
    }
}
