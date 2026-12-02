# Music providers and legal policy

NOVA MUSIC only integrates sources that can be played legally through a public interface. No provider in this repository circumvents DRM, paywalls, subscriptions, or authentication.

## Enabled by default

### On this device (MediaStore)
Reads audio the user already owns or has downloaded. Android 12 uses `READ_EXTERNAL_STORAGE`; Android 13+ uses `READ_MEDIA_AUDIO`. Files are never uploaded.

### Radio Browser
A community catalogue of internet radio stations (<https://www.radio-browser.info>). The app requests top stations and searches by station name and tag. Only HTTPS-resolved streams are accepted; HTTP-only stations are skipped for transport security. Station content and licensing are the responsibility of each broadcaster. Radio is live, so seeking and duration are not available.

### Openverse
The Openverse audio API (<https://api.openverse.org>) aggregates openly licensed audio, including Jamendo and Wikimedia sources. Results show creator and license metadata; the full attribution link is available from the track menu. NOVA does not download Openverse audio because the terms vary by upstream source. Anonymous requests are rate-limited; errors are shown instead of cached fake results.

## Optional

### Jamendo
Uses the official Jamendo API v3 with a **user-supplied free Client ID**. Only tracks the API returns are playable. Downloads are enabled only when the API's `audiodownload_allowed` flag is true. License and attribution are displayed in the player. Jamendo's terms apply to API use.

A user key is required because shipping a shared key would expose it and violate the intention of Jamendo's developer registration. The key lives in app-private DataStore and is never logged or committed.

## Deliberately not integrated

### JioSaavn
There is no official public JioSaavn playback API. The unofficial endpoints used by some open-source projects are not authorised and may violate terms of service. NOVA does **not** include a scraper or unofficial stream resolver. The provider interface can accommodate an official integration if one becomes available.

### YouTube Music
The YouTube Data API provides metadata, not licensed full-track audio streams. The IFrame player cannot legally replace a native music player for this use case. NOVA offers an "Open in YouTube Music" external action only.

### Spotify
Spotify's official App Remote SDK controls the Spotify app and requires a Premium account; it does not permit a third-party app to stream Spotify's catalogue through its own player. NOVA offers an external Spotify search link only. No Spotify audio is proxied or extracted.

## Attribution

Creative Commons tracks display their license and creator. Users are responsible for complying with the license when downloading or reusing content. Radio station streams are provided by third parties; NOVA does not host any audio.

## Adding a provider

Implement `com.novamusic.app.data.providers.MusicProvider`, expose it through Hilt, and add it to `ProviderRegistry`. Only use an official API or content you are licensed to stream. Map results into `Track`, `Album`, and `Artist`; keep attribution fields populated.
