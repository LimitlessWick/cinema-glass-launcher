# ChalkTV (v2.1.0 — Fast-First Edition)

Ultra-fast, minimal Android TV / Google TV launcher built in Kotlin + Jetpack Compose for the **Hisense 75" QD6 Series QLED (`75QD6`)**. Shrunk from **13 MB → 1.9 MB** with R8 optimization and rebuilt for instant 60fps D-pad navigation.

## Direct APK Download (TV Downloader App)

If you already have **v1.1.0** or **v2.0.0**, open **Quick Settings → App Updates → Check for Updates → Download & Install** to upgrade in place over OTA while keeping all pinned apps, hidden apps, and your Accessibility Home override.

For fresh installs or upgrading from `v1.0.0`, enter this all-lowercase URL in **Downloader**:

```text
https://limitlesswick.github.io/cinema-glass-launcher/cg.apk
```

- **TV download page:** https://limitlesswick.github.io/cinema-glass-launcher/
- **OTA manifest:** https://limitlesswick.github.io/cinema-glass-launcher/version.json
- **Backup raw link:** https://github.com/limitlesswick/cinema-glass-launcher/raw/apk/cg.apk
- **All releases:** [GitHub Releases](https://github.com/LimitlessWick/cinema-glass-launcher/releases)

## Highlights (`v2.1.0` — Fast-First Cleanup)

- **Blazing-Fast Navigation:**
  - Removed all dynamic `shadow()` passes, dashed `PathEffect` borders, click ripple coroutines, multi-layer JPEG backdrops, Palette scanning, Ambient overlay timers, and the 130ms launch delay.
  - Enabled **R8 minification + resource shrinking** (`13 MB → 1.9 MB` release APK).
  - Isolated `focusedApp` & `clockText` into dedicated `StateFlow`s so D-pad focus moves and clock ticks never recompose the root UI.
  - Precomputed all derived app/input/Watch Next lists and pre-wrapped `ImageBitmap`s once on `Dispatchers.IO` (`192×192` icons / `400×225` banners with hardware `FilterQuality.Medium`).
- **One Single Clean Base Theme:** Midnight Chalk (`#0B1630`) with authentic `Caveat Brush` titles, `Schoolbell` body labels, and chalk-yellow (`#FFCF70`) focus rings/underlines — single GPU-cached radial gradient draw call.
- **Zero Clutter Under Selected App:** Shows only the app title, subtle angled underline, **Open**, and **Options** (removed eyebrow text, `4K`, `TV APP`, `PINNED` badges, redundant `All Apps` button, and floating dock label pill).
- **5 Clean Tabs:** **Home**, **Apps** (`All` / `TV Apps` / `Sideloaded` filters), **Live TV**, **Inputs** (`TvInputManager` HDMI/AV/Tuner + QD6 shortcuts), and **Library** (Watch Next tucked cleanly off Home).
- **Seamless In-Place Upgrades:** Same package ID (`com.cinemaglass.launcher`), same signing certificate, preserved pinned/hidden apps, Accessibility Home Override (with 15s Stock Google TV bypass), minimal drifting Midnight Chalk `DreamService`, Voice Search, and 1-click **OTA Auto-Updater**.

## Building from Source

Requires JDK 17+ and Android SDK (`compileSdk 35`, `minSdk 26`). Supply signing credentials via environment variables:

```bash
export CG_STORE_FILE=/path/to/your-release.jks
export CG_KEY_ALIAS=your-alias
export CG_STORE_PASS=...
export CG_KEY_PASS=...
gradle testDebugUnitTest assembleRelease
```
