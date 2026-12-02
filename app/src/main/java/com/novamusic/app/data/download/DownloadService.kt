package com.novamusic.app.data.download

import android.app.Notification
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Environment
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import com.novamusic.app.MainActivity
import com.novamusic.app.NovaApplication
import com.novamusic.app.R
import com.novamusic.app.core.model.Track
import com.novamusic.app.data.db.DownloadDao
import com.novamusic.app.data.db.DownloadEntity
import com.novamusic.app.data.db.DownloadStatus
import com.novamusic.app.data.prefs.SettingsRepository
import com.novamusic.app.data.repository.LibraryRepository
import dagger.hilt.android.AndroidEntryPoint
import java.io.File
import java.io.IOException
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.Request

@AndroidEntryPoint
class DownloadService : Service() {
    @Inject lateinit var libraryRepository: LibraryRepository
    @Inject lateinit var settingsRepository: SettingsRepository
    @Inject lateinit var downloadDao: DownloadDao
    @Inject lateinit var okHttpClient: OkHttpClient
    @Inject lateinit var json: Json

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val active = AtomicInteger(0)
    private val downloadMutex = Mutex()
    private var lastStartId = 0

    override fun onCreate() {
        super.onCreate()
        startForegroundWith(buildProgressNotification("Preparing download", null))
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val payload = intent?.getStringExtra(EXTRA_TRACK)
        val track = payload?.let {
            runCatching { json.decodeFromString<Track>(it) }.getOrNull()
        }
        if (track == null) {
            stopSelf(startId)
            return START_NOT_STICKY
        }
        lastStartId = startId
        active.incrementAndGet()
        startForegroundWith(buildProgressNotification(track.title, null))
        scope.launch {
            try {
                downloadMutex.withLock { download(track) }
            } finally {
                if (active.decrementAndGet() == 0) {
                    ServiceCompat.stopForeground(this@DownloadService, ServiceCompat.STOP_FOREGROUND_REMOVE)
                    stopSelf(lastStartId)
                }
            }
        }
        return START_NOT_STICKY
    }

    private suspend fun download(track: Track) {
        val url = track.downloadUrl
        if (!track.downloadable || url.isNullOrBlank()) {
            fail(track, "This provider does not permit downloading this track.")
            return
        }
        val prefs = settingsRepository.settings.first()
        if (prefs.wifiOnlyDownloads && !onWifi()) {
            fail(track, "Wi-Fi is required by your download settings.")
            return
        }

        val dir = (getExternalFilesDir(Environment.DIRECTORY_MUSIC) ?: filesDir)
            .resolve("NovaMusic")
        if (!dir.exists() && !dir.mkdirs()) {
            fail(track, "Could not create the download folder.")
            return
        }
        val extension = url.substringBefore('?').substringAfterLast('.', "mp3")
            .lowercase()
            .takeIf { it in setOf("mp3", "m4a", "aac", "ogg", "opus", "flac", "wav") }
            ?: "mp3"
        val safeId = track.key.replace(Regex("[^A-Za-z0-9._-]"), "_").take(80)
        val target = dir.resolve("$safeId.$extension")

        libraryRepository.saveTrack(track)
        downloadDao.upsert(
            DownloadEntity(
                trackKey = track.key,
                title = track.title,
                artist = track.artist,
                artworkUrl = track.artworkUrl,
                fileName = target.name,
                filePath = null,
                status = DownloadStatus.RUNNING,
            )
        )

        val client = okHttpClient.newBuilder()
            .readTimeout(0, TimeUnit.MILLISECONDS)
            .callTimeout(0, TimeUnit.MILLISECONDS)
            .build()
        val request = Request.Builder().url(url).build()
        val temp = File(target.parentFile, "${target.name}.part")
        try {
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) throw IOException("Server returned HTTP ${response.code}")
                val body = response.body ?: throw IOException("Empty response")
                val total = body.contentLength().coerceAtLeast(0L)
                body.byteStream().use { input ->
                    temp.outputStream().use { output ->
                        val buffer = ByteArray(64 * 1024)
                        var downloaded = 0L
                        var lastUpdate = 0L
                        while (true) {
                            val read = input.read(buffer)
                            if (read < 0) break
                            output.write(buffer, 0, read)
                            downloaded += read
                            val now = System.currentTimeMillis()
                            if (now - lastUpdate > 700) {
                                lastUpdate = now
                                downloadDao.updateProgress(
                                    track.key, DownloadStatus.RUNNING, downloaded, total,
                                )
                                notifyProgress(track, downloaded, total)
                            }
                        }
                        output.flush()
                    }
                }
                if (target.exists()) target.delete()
                if (!temp.renameTo(target)) throw IOException("Could not finalize the downloaded file.")
                val size = target.length()
                libraryRepository.markDownloadComplete(track, target.absolutePath, size)
                notifyDone(track)
            }
        } catch (error: Exception) {
            temp.delete()
            fail(track, error.message ?: "Download failed")
        }
    }

    private suspend fun fail(track: Track, message: String) {
        withContext(Dispatchers.IO) {
            libraryRepository.markDownloadFailed(track.key, message)
        }
        val notification = NotificationCompat.Builder(this, NovaApplication.DOWNLOAD_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("Download failed")
            .setContentText("${track.title} • ${message.take(80)}")
            .setOngoing(false)
            .setAutoCancel(true)
            .setContentIntent(contentIntent())
            .build()
        getSystemService(android.app.NotificationManager::class.java)
            .notify(track.key.hashCode(), notification)
    }

    private fun notifyProgress(track: Track, downloaded: Long, total: Long) {
        getSystemService(android.app.NotificationManager::class.java)
            .notify(NOTIFICATION_ID, buildProgressNotification(track.title, downloaded to total))
    }

    private fun notifyDone(track: Track) {
        val notification = NotificationCompat.Builder(this, NovaApplication.DOWNLOAD_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("Saved for offline")
            .setContentText(track.title)
            .setOngoing(false)
            .setAutoCancel(true)
            .setContentIntent(contentIntent())
            .build()
        getSystemService(android.app.NotificationManager::class.java).notify(NOTIFICATION_ID, notification)
    }

    private fun buildProgressNotification(title: String, progress: Pair<Long, Long>?): Notification {
        val builder = NotificationCompat.Builder(this, NovaApplication.DOWNLOAD_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("Downloading")
            .setContentText(title)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setContentIntent(contentIntent())
        if (progress != null && progress.second > 0) {
            val percent = ((progress.first * 100) / progress.second).toInt().coerceIn(0, 100)
            builder.setProgress(100, percent, false)
        } else {
            builder.setProgress(0, 0, true)
        }
        return builder.build()
    }

    private fun startForegroundWith(notification: Notification) {
        ServiceCompat.startForeground(
            this,
            NOTIFICATION_ID,
            notification,
            ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC,
        )
    }

    private fun contentIntent(): PendingIntent = PendingIntent.getActivity(
        this,
        0,
        Intent(this, MainActivity::class.java),
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
    )

    private fun onWifi(): Boolean {
        val manager = getSystemService(ConnectivityManager::class.java) ?: return false
        val network = manager.activeNetwork ?: return false
        val caps = manager.getNetworkCapabilities(network) ?: return false
        return caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
            caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)
    }

    override fun onBind(intent: Intent?) = null

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }

    companion object {
        private const val EXTRA_TRACK = "nova.download.track"
        private const val NOTIFICATION_ID = 2201

        fun start(context: Context, track: Track, json: Json) {
            val intent = Intent(context, DownloadService::class.java)
                .putExtra(EXTRA_TRACK, json.encodeToString(Track.serializer(), track))
            ContextCompat.startForegroundService(context, intent)
        }
    }
}
