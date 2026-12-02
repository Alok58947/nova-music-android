package com.novamusic.app.core.util

import org.junit.Assert.assertEquals
import org.junit.Test

class TimeUtilsTest {
    @Test
    fun `formats short durations`() {
        assertEquals("0:00", formatDuration(0))
        assertEquals("0:09", formatDuration(9_000))
        assertEquals("4:05", formatDuration(245_000))
    }

    @Test
    fun `formats hour long durations`() {
        assertEquals("1:02:03", formatDuration(3_723_000))
    }

    @Test
    fun `greeting changes across the day`() {
        assertEquals("Good morning", greetingForHour(7))
        assertEquals("Good afternoon", greetingForHour(13))
        assertEquals("Good evening", greetingForHour(19))
        assertEquals("Good night", greetingForHour(2))
    }

    @Test
    fun `initials use first two words`() {
        assertEquals("NM", initialsOf("Nova Music"))
        assertEquals("A", initialsOf("Adele"))
        assertEquals("N", initialsOf("  "))
    }
}
