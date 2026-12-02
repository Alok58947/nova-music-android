package com.novamusic.app

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class NovaApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        createChannels()
    }

    private fun createChannels() {
        val manager = getSystemService(NotificationManager::class.java)
        val downloads = NotificationChannel(
            DOWNLOAD_CHANNEL_ID,
            "Downloads",
            NotificationManager.IMPORTANCE_LOW,
        ).apply {
            description = "Progress for permitted offline downloads"
            setShowBadge(false)
        }
        manager.createNotificationChannel(downloads)
    }

    companion object {
        const val DOWNLOAD_CHANNEL_ID = "nova_downloads"
    }
}
