package com.novamusic.app.core.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LrcParserTest {
    @Test
    fun `parses timestamps and sorts lines`() {
        val lyrics = LrcParser.parse(
            """
            [00:12.50]Second line
            [00:01.00]First line
            [ar:Someone]
            [00:20]Third line
            """.trimIndent()
        )
        assertEquals(3, lyrics.lines.size)
        assertEquals(1_000L, lyrics.lines[0].timeMs)
        assertEquals("First line", lyrics.lines[0].text)
        assertEquals(12_500L, lyrics.lines[1].timeMs)
        assertEquals(20_000L, lyrics.lines[2].timeMs)
    }

    @Test
    fun `supports multiple timestamps on one line`() {
        val lyrics = LrcParser.parse("[00:05.00][00:15.00]Chorus")
        assertEquals(2, lyrics.lines.size)
        assertEquals("Chorus", lyrics.lines[0].text)
        assertEquals(15_000L, lyrics.lines[1].timeMs)
    }

    @Test
    fun `ignores malformed and empty lines`() {
        val lyrics = LrcParser.parse("not a timestamp\n[bad]oops\n[00:03.2]")
        assertTrue(lyrics.lines.isEmpty())
    }

    @Test
    fun `handles three digit milliseconds`() {
        val lyrics = LrcParser.parse("[01:02.123]Precise")
        assertEquals(62_123L, lyrics.lines.single().timeMs)
    }
}
