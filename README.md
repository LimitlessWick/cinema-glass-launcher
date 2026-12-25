# Cinema Glass Launcher

Minimal, ad-free Android TV / Google TV launcher built in Kotlin + Jetpack Compose for the **Hisense 75" QD6 Series QLED (`75QD6`)**.

## Direct APK Download (TV Downloader App)

Enter this short, all-lowercase URL in the **Downloader** app on your Google TV:

```text
https://limitlesswick.github.io/cinema-glass-launcher/cg.apk
```

- **TV download page (one button):** https://limitlesswick.github.io/cinema-glass-launcher/
- **OTA manifest:** https://limitlesswick.github.io/cinema-glass-launcher/version.json
- **Backup raw link:** https://github.com/limitlesswick/cinema-glass-launcher/raw/apk/cg.apk
- **All releases:** [GitHub Releases](https://github.com/LimitlessWick/cinema-glass-launcher/releases)

## Highlights (`v1.1.0`)

- **Cinema Glass Aesthetic:** Full-bleed crossfading atmospheric backdrops with dual scrims, floating frosted top navigation pill bar, editorial serif Hero Spotlight, and frosted bottom App Dock.
- **4K-Ready High-Res Icons & Banners:** Loads `DENSITY_XXXHIGH` square icons (`384×384` with `AdaptiveIconDrawable` compositing) and crisp `640×360` 16:9 TV banners separately with `FilterQuality.High`.
- **Dock Style Toggle:** Switch between **Square Icons** (`68×68`) and **Wide Banners** (`116×65`) anytime in **Quick Settings → Backdrop & Appearance**.
- **Built-In One-Click OTA Auto-Updater:** Checks `version.json` automatically on launch and every 6 hours, displays an **Update** pill in the top bar when a newer release is available, downloads & validates the APK in-app, and launches the Android installer.
- **4 Bundled 1080p Themes:** *Kyoto Lantern*, *Arrakis Dusk*, *Nordic Fjord*, and *Obsidian Studio*, plus dynamic Watch Next artwork and optional `Palette` adaptive app tint.
- **App Dock & Drawer:** Auto-seeds popular apps; hold `OK` (or press `Menu`) on any app to pin/unpin, reorder left/right, hide bloatware, or inspect App Info. Includes a **Sideloaded** filter and one-click restore in Quick Settings.
- **Continue Watching (`WatchNext`):** Reads `TvContractCompat.WatchNextPrograms` with live hero updates, progress bars, details modal, and clear empty/permission states.
- **Quick Settings & Voice Search:** Hey Google voice search trigger, live local filter, Wi-Fi, Bluetooth, Picture/Display, All Settings, dynamic HDMI inputs via `TvInputManager`, and a 15-second **Stock Google TV** escape hatch.
- **Dual Home-Button Support:** Works as a standard Android `HOME` launcher **and** includes an optional no-PC `AccessibilityService` Home-button override.
- **Ambient Mode:** Configurable in-launcher idle clock overlay plus a native Android TV `DreamService` (`Cinema Glass Ambient`) with subtle Ken Burns and burn-in clock drift.

## Quick Setup on Hisense 75" QD6

1. Enable **Settings → System → About → Android TV OS Build** (press **OK** 7 times) and allow **Install unknown apps** for *Downloader* (or your file manager).
2. Download & install `cg.apk` (`v1.1.0`). Future updates download inside **Cinema Glass → Quick Settings → App Updates**.
3. Open **Cinema Glass → Quick Settings (gear icon / Menu) → Home Button Override → Accessibility** and enable **Cinema Glass Home Override**.
   *(If Google TV shows "Restricted setting", open **Settings → Apps → See all apps → Cinema Glass → Allow restricted settings** first.)*
4. *(Optional, via ADB)* Grant Watch Next read permission if restricted by your firmware:
   ```bash
   adb shell pm grant com.cinemaglass.launcher com.android.providers.tv.permission.READ_EPG_DATA
   ```

## Building from Source

Requires JDK 17+ and Android SDK (`compileSdk 35`, `minSdk 26`). For signed release builds, supply signing credentials via environment variables:

```bash
export CG_STORE_FILE=/path/to/your-release.jks
export CG_KEY_ALIAS=your-alias
export CG_STORE_PASS=...
export CG_KEY_PASS=...
gradle testDebugUnitTest assembleRelease
```
