# Testing and verification

This page records what was actually built and exercised. It is updated with each release candidate; unverified behaviour is not presented as working.

## Build environment

| Item | Value |
|---|---|
| Build host | Termux proot Ubuntu 26.04, aarch64, 3.7 GB RAM |
| JDK | 21.0.13.1 (portable, project-local) |
| Gradle | 8.10.2 (portable, project-local) |
| Android SDK | Platform 35, Build Tools 35 |
| aapt2 | Termux aarch64 build 16.0.0.4 via `android.aapt2FromMavenOverride` |
| Target device | Motorola Moto E32, Android 12 (API 31) |

The Termux/aarch64 toolchain lives in `.toolchain/` and is gitignored. No system packages, OpenCode files, or unrelated projects are modified.

## Automated checks

| Check | Command | Result |
|---|---|---|
| Debug build | `./scripts/build.sh :app:assembleDebug` | _pending_ |
| Unit tests | `./scripts/build.sh :app:testDebugUnitTest` | _pending_ |
| APK metadata | `aapt2 dump badging …` | _pending_ |
| APK signature | `apksigner verify --print-certs …` | _pending_ |

## Unit test coverage

- `LrcParserTest` — LRC timestamps, multiple timestamps per line, malformed lines.
- `TimeUtilsTest` — duration formatting and parsing edge cases.
- `ModelsTest` — track keys, provider filtering, and search aggregate helpers.

These are JVM tests; they do not replace on-device playback verification.

## On-device verification

Runtime checks on the Moto E32 are pending installation of the debug APK. The following must be confirmed before a release is called stable:

- [ ] App launches without crashing; splash and home render.
- [ ] Notification permission prompt behaves correctly on Android 13+; app remains usable if denied.
- [ ] Local tab requests `READ_MEDIA_AUDIO` and lists on-device audio.
- [ ] Radio Browser search returns HTTPS stations and a station plays in the background.
- [ ] Openverse search returns audio and plays with attribution.
- [ ] Jamendo search/playback works after entering a free Client ID.
- [ ] Lock-screen and notification transport controls, artwork, and metadata.
- [ ] Queue reorder/remove, shuffle, repeat, history and favorites.
- [ ] Playlist create, add, remove, delete.
- [ ] Equalizer and bass boost change output on a supported device; unsupported hardware shows a message.
- [ ] Sleep timer pauses playback.
- [ ] Visualizer requires the microphone permission and shows real waveform data.
- [ ] Jamendo download (only when the API allows it) completes and the file plays offline.
- [ ] Search providers can be disabled independently in Settings.
- [ ] External Spotify/YouTube Music links open the installed app or browser.
- [ ] AMOLED and Dark Purple themes, accent switching, and text contrast.

## Known limitations

- Spotify and YouTube Music are external-app links only. Their official APIs/SDKs do not permit third-party full-track streaming.
- JioSaavn is not integrated; there is no official public API and no scraping or access-control bypass is included.
- Lyrics are available only for local tracks with embedded/sidecar LRC data; streaming lyrics are not licensed for display.
- Visualizer depends on `android.media.audiofx.Visualizer`; some devices or outputs do not provide data.
- Download is offered only for Jamendo tracks whose API response explicitly permits it.
- Screenshots will be added after the APK is installed on the test device; no mock screenshots are presented as real captures.
