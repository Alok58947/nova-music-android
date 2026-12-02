# Architecture

NOVA MUSIC is a single-module Android app using Kotlin, Jetpack Compose, Material 3, MVVM, Hilt, Room, DataStore, Retrofit, and Media3. Minimum SDK is 31 (Android 12); target/compile SDK is 35.

## Layers

```
Compose screens
   │  events                ▲ StateFlow / Flow
ViewModels (Hilt)
   │
Repositories ──────────────── Providers (local, radio, Openverse, Jamendo)
   │                              │
Room + DataStore            Retrofit APIs / MediaStore
   │
PlaybackController ── MediaController ── PlaybackService ── ExoPlayer + MediaSession
```

- **UI** is stateless where practical; screens collect immutable UI state from `@HiltViewModel` classes.
- **Playback** is owned by `PlaybackService` (a Media3 `MediaSessionService`). The UI talks to it only through `PlaybackController` and a `MediaController`; playback survives activity destruction and drives the system notification/lock-screen controls.
- **MediaSessionService** records history on media transitions and hosts the real equalizer and visualizer effects on the current audio session.
- **Providers** implement one small interface and are independently filtered by `ProviderRegistry` using the user's DataStore settings. Adding a provider does not require changing the player.
- **Downloads** are handled by a foreground `dataSync` service, serialized with a mutex, into app-specific external storage. Only tracks whose provider explicitly allows downloading are accepted.

## Playback data flow

1. A screen calls `PlaybackController.playQueue(tracks, index)`.
2. Domain `Track`s are converted to Media3 `MediaItem`s. Provider metadata is carried in `MediaMetadata.extras` so the service can rebuild a `Track` without sharing provider objects.
3. ExoPlayer resolves local `content://` URIs or HTTPS streams through an OkHttp data source (custom User-Agent, redirects, certificate validation).
4. MediaSession exposes transport controls; Media3 creates the media notification and lock-screen session.
5. On media transitions the service persists the track and inserts history.

## Audio effects

- `EqualizerController` creates `android.media.audiofx.Equalizer` and `BassBoost` on the player's audio session. Unsupported outputs return a message; nothing is faked.
- `VisualizerController` captures real waveform data from `android.media.audiofx.Visualizer`. It requires `RECORD_AUDIO`, and is only enabled when the user turns it on.
- Sleep timer is handled by `PlaybackController`; it pauses playback after the requested interval while the playback process is alive.

## Storage

Room tables: `tracks`, `favorites`, `playlists`, `playlist_tracks`, `history`, `downloads`.
DataStore preferences: theme, accent, quality preference, provider switches, optional Jamendo client ID, download/equalizer settings.

Provider API responses are not persisted except for catalogue metadata needed by favorites/playlists/history. No account or analytics data exists.

## Dependency choices

| Area | Library |
|---|---|
| UI | Compose BOM 2024.12.01, Material 3, Navigation Compose |
| Playback | Media3 1.5.0 (ExoPlayer, Session, OkHttp datasource) |
| DI | Hilt 2.52 (KSP) |
| Local DB | Room 2.6.1 (KSP) |
| Preferences | DataStore Preferences 1.1.1 |
| Network | Retrofit 2.11.0, OkHttp 4.12.0, kotlinx.serialization |
| Images | Coil 2.7.0 |
| Palette | androidx.palette 1.0.0 |

## Threading

- Database and file work is dispatched to `Dispatchers.IO`.
- PlaybackController callbacks and controller commands are main-thread bound.
- Service history writes use a service-scoped coroutine.
- Download progress updates are throttled to avoid database/notification churn.
