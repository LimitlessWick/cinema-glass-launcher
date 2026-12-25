# Cinema Glass v3.1.0 — Apple Liquid Glass for Google TV

Ultra-fast **tvOS Liquid Glass** reimagining of Google TV built in Kotlin + Jetpack Compose for the **Hisense 75" QD6 Series QLED (`75QD6`)**. Just **1.7 MB** (`1,683,475` bytes) with R8 optimization and zero real-time blur lag.

## Direct APK Download (TV Downloader App)

If you already have **v1.1.0–v3.0.0**, open **Quick Settings / Control Center → Software Update → Check for Updates → Download & Install** to upgrade cleanly in place while keeping your pinned apps, hidden apps, dock style, and Accessibility Home Override.

For fresh installs or upgrading from `v1.0.0`, enter this all-lowercase URL in **Downloader**:

```text
https://limitlesswick.github.io/cinema-glass-launcher/cg.apk
```

- **TV download page:** https://limitlesswick.github.io/cinema-glass-launcher/
- **OTA manifest:** https://limitlesswick.github.io/cinema-glass-launcher/version.json
- **Backup raw link:** https://github.com/limitlesswick/cinema-glass-launcher/raw/apk/cg.apk
- **All releases:** [GitHub Releases](https://github.com/LimitlessWick/cinema-glass-launcher/releases)

## Highlights (`v3.1.0` — Liquid Glass + Control Center)

- **Grab-to-Reorder Dock:** App Options → **Move on Dock** → slide live with **`◀ / ▶`**, press **OK** or **Back** to drop (with animated Apple Blue highlight & instruction pill).
- **Focus Memory & Overlay Focus Trapping:** Returns focus to your last highlighted dock tile when closing overlays or coming back to Home, and traps D-pad focus cleanly inside Search, Control Center, and modal dialogs.
- **Instant Cold-Boot Icon & Banner Cache:** Supersampled `192×192` icons & `400×225` banners cached on disk under `app_icons_v1` (keyed by package + `lastUpdateTime` with `_nobanner` markers).
- **Auto-Switch Tabs on Focus:** Slide smoothly across `Home · Apps · Live · Inputs · Library` without clicking `OK` (toggleable in Control Center).
- **Live Volume Bar & Mute:** Control `STREAM_MUSIC` (and HDMI-CEC eARC soundbars) straight from Control Center with **`◀ / ▶`**, `− / +`, and one-tap Mute.
- **Sleep Timer & OLED Black Backdrop:** Cycle `Off → 30m → 60m → 90m` (triggers Android TV Screensaver + pitch-black `#FF000000` Sleep Curtain with dimmed brightness that wakes on any key press), plus a one-tap **Twilight / OLED Black** backdrop toggle.
- **Recent Apps Strip:** Quick-relaunch the last 4 opened apps from Control Center, or hold **OK** for App Info / 1-click Force Stop.
- **Smart "Resume" Pill on Home:** Keeps Home radically clean (zero Continue Watching rows or badges), surfacing one sleek **`↺ Resume <Title>`** glass pill beside **Open** only when the highlighted dock app has an active Watch Next item.
- **Minimal Top-Bar Weather:** Optional silent local temperature + monochrome condition icon chip beside the clock (via `ipwho.is` + Open-Meteo, no API key required, refreshes every 30 min).
- **Fast-First Engine:** Isolated `StateFlow`s (`focusedApp`, `clockText`, `weather`, `audioState`), zero dynamic `shadow()`, zero real-time blur lag, `85ms` GPU focus scale, R8 shrinking, and full in-place OTA upgrade compatibility (`com.cinemaglass.launcher`).

## Building from Source

Requires JDK 17+ and Android SDK (`compileSdk 35`, `minSdk 26`). Supply signing credentials via environment variables:

```bash
export CG_STORE_FILE=/path/to/your-release.jks
export CG_KEY_ALIAS=your-alias
export CG_STORE_PASS=...
export CG_KEY_PASS=...
gradle testDebugUnitTest assembleRelease
```
