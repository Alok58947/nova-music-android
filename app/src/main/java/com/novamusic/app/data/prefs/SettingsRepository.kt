package com.novamusic.app.data.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.novamusic.app.core.model.AccentColor
import com.novamusic.app.core.model.AppTheme
import com.novamusic.app.core.model.AudioQuality
import com.novamusic.app.core.model.ProviderIds
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

private val Context.novaDataStore: DataStore<Preferences> by preferencesDataStore(name = "nova_settings")

data class AppSettings(
    val theme: AppTheme = AppTheme.AMOLED,
    val accent: AccentColor = AccentColor.VIOLET,
    val quality: AudioQuality = AudioQuality.AUTO,
    val wifiOnlyDownloads: Boolean = true,
    val equalizerEnabled: Boolean = false,
    val dynamicArtwork: Boolean = true,
    val localEnabled: Boolean = true,
    val radioEnabled: Boolean = true,
    val openverseEnabled: Boolean = true,
    val jamendoEnabled: Boolean = true,
    val jamendoClientId: String = "",
) {
    fun isProviderEnabled(providerId: String): Boolean = when (providerId) {
        ProviderIds.LOCAL -> localEnabled
        ProviderIds.RADIO -> radioEnabled
        ProviderIds.OPENVERSE -> openverseEnabled
        ProviderIds.JAMENDO -> jamendoEnabled && jamendoClientId.isNotBlank()
        else -> false
    }
}

@Singleton
class SettingsRepository @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private object Keys {
        val THEME = stringPreferencesKey("theme")
        val ACCENT = stringPreferencesKey("accent")
        val QUALITY = stringPreferencesKey("quality")
        val WIFI_ONLY = booleanPreferencesKey("wifi_only_downloads")
        val EQUALIZER = booleanPreferencesKey("equalizer_enabled")
        val DYNAMIC_ART = booleanPreferencesKey("dynamic_artwork")
        val LOCAL = booleanPreferencesKey("provider_local")
        val RADIO = booleanPreferencesKey("provider_radio")
        val OPENVERSE = booleanPreferencesKey("provider_openverse")
        val JAMENDO = booleanPreferencesKey("provider_jamendo")
        val JAMENDO_KEY = stringPreferencesKey("jamendo_client_id")
    }

    val settings: Flow<AppSettings> = context.novaDataStore.data
        .catch { error ->
            if (error is IOException) emit(emptyPreferences()) else throw error
        }
        .map { prefs ->
            AppSettings(
                theme = AppTheme.from(prefs[Keys.THEME]),
                accent = AccentColor.from(prefs[Keys.ACCENT]),
                quality = AudioQuality.from(prefs[Keys.QUALITY]),
                wifiOnlyDownloads = prefs[Keys.WIFI_ONLY] ?: true,
                equalizerEnabled = prefs[Keys.EQUALIZER] ?: false,
                dynamicArtwork = prefs[Keys.DYNAMIC_ART] ?: true,
                localEnabled = prefs[Keys.LOCAL] ?: true,
                radioEnabled = prefs[Keys.RADIO] ?: true,
                openverseEnabled = prefs[Keys.OPENVERSE] ?: true,
                jamendoEnabled = prefs[Keys.JAMENDO] ?: true,
                jamendoClientId = prefs[Keys.JAMENDO_KEY].orEmpty(),
            )
        }

    suspend fun setTheme(theme: AppTheme) = context.novaDataStore.edit { it[Keys.THEME] = theme.storageKey }
    suspend fun setAccent(accent: AccentColor) = context.novaDataStore.edit { it[Keys.ACCENT] = accent.storageKey }
    suspend fun setQuality(quality: AudioQuality) = context.novaDataStore.edit { it[Keys.QUALITY] = quality.storageKey }
    suspend fun setWifiOnlyDownloads(enabled: Boolean) = context.novaDataStore.edit { it[Keys.WIFI_ONLY] = enabled }
    suspend fun setEqualizerEnabled(enabled: Boolean) = context.novaDataStore.edit { it[Keys.EQUALIZER] = enabled }
    suspend fun setDynamicArtwork(enabled: Boolean) = context.novaDataStore.edit { it[Keys.DYNAMIC_ART] = enabled }
    suspend fun setJamendoClientId(value: String) = context.novaDataStore.edit {
        it[Keys.JAMENDO_KEY] = value.trim()
    }

    suspend fun setProviderEnabled(providerId: String, enabled: Boolean) = context.novaDataStore.edit { prefs ->
        when (providerId) {
            ProviderIds.LOCAL -> prefs[Keys.LOCAL] = enabled
            ProviderIds.RADIO -> prefs[Keys.RADIO] = enabled
            ProviderIds.OPENVERSE -> prefs[Keys.OPENVERSE] = enabled
            ProviderIds.JAMENDO -> prefs[Keys.JAMENDO] = enabled
        }
    }
}
