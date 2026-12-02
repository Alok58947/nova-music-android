package com.novamusic.app.core.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ModelsTest {
    @Test
    fun `track key is provider scoped`() {
        val track = Track(providerId = "openverse", id = "abc", title = "Song", artist = "Artist")
        assertEquals("openverse:abc", track.key)
        assertFalse(track.downloadable)
        assertEquals(true, track.copy(downloadable = true).downloadable)
    }

    @Test
    fun `provider enablement respects jamendo key`() {
        val withoutKey = com.novamusic.app.data.prefs.AppSettings(jamendoClientId = "")
        assertFalse(withoutKey.isProviderEnabled(ProviderIds.JAMENDO))
        val withKey = withoutKey.copy(jamendoClientId = "free-key")
        assertTrue(withKey.isProviderEnabled(ProviderIds.JAMENDO))
    }

    @Test
    fun `quality falls back safely`() {
        assertEquals(AudioQuality.AUTO, AudioQuality.from("nonsense"))
        assertEquals(AudioQuality.DATA_SAVER, AudioQuality.from("saver"))
    }
}
