# NOVA MUSIC

NOVA MUSIC is a native Android music player built around **legal, free music sources**. It combines a local on-device library, community internet radio, Creative Commons audio from Openverse, and an optional Jamendo integration that uses your own free API key.

> **Status:** buildable preview. Continuous integration compiles the debug APK and runs JVM unit tests on every push. On-device verification on a Motorola Moto E32 (Android 12) is pending; see [docs/TESTING.md](docs/TESTING.md) for the exact tested/untested list. Features that could not be verified on hardware are not advertised as working.

## Highlights

- **Liquid-glass interface** — frosted layered panels, floating navigation, large edge-lit artwork, soft aurora backdrops and a white-on-glass transport bar, built entirely with Compose. The layout is inspired by modern premium players but uses no third-party UI code, assets or branding.
- **Real playback** — Media3 ExoPlayer, background `MediaSessionService`, notification and lock-screen controls, queue, shuffle, repeat, buffering and error states.
- **Library** — favorites, custom playlists, playback history, offline downloads for permitted Jamendo tracks, local MediaStore library.
- **Free providers** — Radio Browser (no key), Openverse (no key), Jamendo (free developer key), local files. Each can be disabled independently.
- **Audio tools** — device equalizer and bass boost bound to the real audio session, sleep timer, LRC lyrics for local files, live waveform visualizer (with microphone permission).
- **Privacy first** — no analytics, no ads, no tracking. Your Jamendo key and library stay on the device.

## Design

The default **Glass** theme uses simulated frosted glass rather than a live backdrop blur: layered translucent fills, 1 px white hairline borders, soft shadows and aurora gradients behind the content. This keeps scrolling smooth on low-end devices while preserving the premium look. Two solid themes (AMOLED and Dark) remain available in **Settings → Appearance**, along with four accent palettes.

The visual direction is inspired by contemporary glass-style music players, including BitChord's public screenshots. NOVA contains no BitChord source code, assets, logo or other GPL material and is not affiliated with that project. Design tokens and component rules are documented in [docs/DESIGN.md](docs/DESIGN.md).

## Providers and legal scope

| Provider | Key required | Playback | Notes |
|---|---|---|---|
| On this device | No | Yes | Android MediaStore, scoped storage |
| Radio Browser | No | Yes | HTTPS community radio streams only |
| Openverse | No | Yes | Creative Commons / public-domain audio; attribution shown |
| Jamendo | Free developer key | Yes | Official API, CC-licensed catalogue; downloads only when the API permits |
| Spotify | — | External app only | The official Spotify SDK does not allow third-party in-app streaming of the full catalogue |
| YouTube Music | — | External app only | No official public playback API for third-party players |
| JioSaavn | — | Not integrated | No official public API; no scraping or access-control bypass is included |

NOVA MUSIC **does not** bypass DRM, subscriptions, geo-restrictions, or access controls. See [docs/PROVIDERS.md](docs/PROVIDERS.md).

## Build

### Requirements

- JDK 17 or newer
- Android SDK Platform 35 and Build Tools 35
- Android 12 (API 31) or newer device

### Standard desktop build

```bash
git clone <repo-url>
cd nova-music-android
./gradlew assembleDebug
```

The APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

### Automated build

Every push to `main` runs the **Android CI** workflow, which builds the debug APK and runs the JVM unit tests. The APK is attached to the workflow run as the `nova-music-debug` artifact. See [Actions](https://github.com/Alok58947/nova-music-android/actions) and [docs/TESTING.md](docs/TESTING.md).

### Termux / aarch64 (this project's validated path)

Android's official build tools are x86_64-only. On aarch64 Linux/Termux, install the portable toolchain and official Termux `aapt2`:

```bash
./scripts/setup-toolchain.sh
./scripts/build.sh :app:assembleDebug
```

`setup-toolchain.sh` keeps everything inside `.toolchain/` (gitignored) and does not modify system packages or OpenCode.

### API keys

No key is required to use local music, Radio Browser, or Openverse.

Jamendo is optional:

1. Create a free developer account at <https://developer.jamendo.com/v3.0>.
2. Copy the Client ID.
3. Open **Settings → Providers → Jamendo** and paste the key.

Keys are never committed to this repository. The app stores the key in app-private DataStore storage. Never add keys to source files or build config in a fork.

## Installation

### Preview APK

Download the CI-built preview from the [latest prerelease](https://github.com/Alok58947/nova-music-android/releases/tag/v1.0.0-preview.1):

[`nova-music-1.0.0-preview-debug.apk`](https://github.com/Alok58947/nova-music-android/releases/download/v1.0.0-preview.1/nova-music-1.0.0-preview-debug.apk)

It is debug-signed, targets Android 12+, and uses the package id `com.novamusic.app.debug`, so it installs alongside a future release build. Enable "install unknown apps" for your browser or file manager, then open the downloaded APK. Runtime testing on a physical device is pending; see [docs/TESTING.md](docs/TESTING.md).

### Build it yourself

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

On a device without ADB, open the APK in a file manager and allow installation from that app. If Android blocks the debug build due to an existing installation with a different signature, uninstall the old copy first.

## Project layout

```
app/src/main/java/com/novamusic/app/
├── core/          domain models, LRC parser, formatting
├── data/          Room, DataStore, providers, repositories, downloads
├── playback/      Media3 service, controller, equalizer, visualizer
├── di/            Hilt modules
└── ui/            Compose theme, screens and components
```

Architecture details: [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md). Visual system: [docs/DESIGN.md](docs/DESIGN.md). Provider scope: [docs/PROVIDERS.md](docs/PROVIDERS.md).

## License and credits

Application code: Apache License 2.0 (see [LICENSE](LICENSE)).
Bundled Outfit font: SIL Open Font License 1.1 (see `app/src/main/res/raw/outfit_ofl.txt`).

Third-party libraries remain under their own licenses; see the in-app About screen and the dependency table in [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md).
