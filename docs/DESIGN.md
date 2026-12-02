# Design system — Liquid Glass

NOVA MUSIC's default appearance is a dark, frosted-glass interface built entirely with Jetpack Compose. It takes visual cues from modern premium music players (large edge-lit artwork, floating controls, translucent panels) without copying source code, assets, logos or branding from any other project.

## Principles

1. **Artwork first.** The current track's art is the brightest thing on screen. Backdrops reuse a blurred copy when the user enables dynamic artwork.
2. **Glass, not noise.** Panels are simulated with layered translucent white fills, a 1 dp hairline border and a soft shadow. A real backdrop blur would be expensive on low-end phones and is intentionally avoided.
3. **One accent at a time.** Violet, magenta, cyan and lime palettes drive aurora glows, selection states and the equalizer. Text remains near-white for contrast.
4. **Soft geometry.** Artwork and hero cards use 24–32 dp corners; pills and transport controls are circular. Nothing is fully square except the artwork itself.
5. **Quiet motion.** A slow breathing glow and a rotating artwork ring show playback without distracting from content. All animation uses Compose's frame clock and stops when the screen is not visible.

## Tokens

| Token | Value | Use |
|---|---|---|
| `GlassInk` | `#08090F` | Window and scaffold background |
| `GlassSurface` | `#141722` | Solid fallback panels, bottom sheets |
| `GlassSurfaceHigh` | `#1C2030` | Elevated fallback surfaces |
| `GlassMuted` | `#B4B9C9` | Secondary text on glass |
| `GlassHairline` | `#2EFFFFFF` | Panel/button borders |
| `GlassHighlight` | `#18FFFFFF` | Top-edge sheen |
| Shape scale | 10 / 14 / 20 / 28 / 36 dp | Material 3 shapes |

The legacy `NovaSurface` and `NovaSurfaceHigh` names now resolve to the same cool-ink values so older screens blend with the glass theme. `LocalNovaGlass` tells components whether the glass treatment is active; AMOLED and Dark themes keep their own solid surfaces.

## Components

- `GlassPanel` — the base surface. `strong = true` raises the white fill for the mini-player and now-playing card.
- `GlassIconButton` — circular translucent button used for back, more, refresh and search.
- `NovaBackground` — ink gradient plus three aurora blobs and a faint diagonal sheen.
- `NovaBottomBar` — floating 30 dp-radius glass bar with a highlighted active tab.
- `MiniPlayer` — strong glass panel with artwork, title, play/pause, next and a 2 dp progress line.
- `ArtworkStage` — large rounded artwork with a breathing glow, rotating accent ring and deep shadow.

## Accessibility and performance

- Text uses `NovaWhite` (`#F5F6FA`) or `GlassMuted` on dark fills; no body text sits directly on bright artwork without a dark scrim.
- Glass fills are static gradients, so scrolling does not trigger per-frame blur work.
- Touch targets for transport controls are at least 48 dp; utility buttons are 42 dp inside a padded row.
- Reduced-motion support is not yet wired to the system setting; this remains on the testing checklist.
