# Cinema Glass v3.0.0 — Apple Liquid Glass for Google TV

Ultra-fast **tvOS Liquid Glass** reimagining of Google TV built in Kotlin + Jetpack Compose for the **Hisense 75" QD6 Series QLED (`75QD6`)**. Just **1.6 MB** (`1,650,707` bytes) with R8 optimization and zero real-time blur lag.

## Direct APK Download (TV Downloader App)

If you already have **v1.1.0**, **v2.0.0**, or **v2.1.0**, open **Quick Settings / Control Center → Software Update → Check for Updates → Download & Install** to upgrade cleanly in place while keeping your pinned apps, hidden apps, dock style, and Accessibility Home Override.

For fresh installs or upgrading from `v1.0.0`, enter this all-lowercase URL in **Downloader**:

```text
https://limitlesswick.github.io/cinema-glass-launcher/cg.apk
```

- **TV download page:** https://limitlesswick.github.io/cinema-glass-launcher/
- **OTA manifest:** https://limitlesswick.github.io/cinema-glass-launcher/version.json
- **Backup raw link:** https://github.com/limitlesswick/cinema-glass-launcher/raw/apk/cg.apk
- **All releases:** [GitHub Releases](https://github.com/LimitlessWick/cinema-glass-launcher/releases)

## Highlights (`v3.0.0` — Liquid Glass Edition)

- **Apple tvOS Liquid Glass Aesthetic:** Centered floating translucent top pill bar with bright frosted-white active capsule (`Home · Apps · Live · Inputs · Library`), hairline divider, Hey Google mic orb, Control Center toggle, and tabular clock.
- **Zero-Clutter Home Screen:** Single pre-vignetted `43 KB` `1280×720` twilight Aerial backdrop (`1` GPU blit, zero gradient overdraw!), crisp white app title with frosted-white **`▶ Open`** pill and circular glass **`···`** Options button (**zero badges**, zero ads), and one floating Liquid Glass **App Dock**.
- **Apple-Style Control Center Drawer:** Right-edge floating glass sheet with tactile 2-column squircles (`Wi-Fi` in Apple Blue when online, `Bluetooth`, quick `HDMI` inputs, `Picture`, `Hey Google`, `Dock Style`, `Clock`, `All Settings`), plus **Home Button Override**, **Software Update (OTA)**, and **Hidden Apps** restore.
- **Open, Airy Secondary Tabs:** Spacious 5-column **Apps** grid with segmented glass filter pill (`All` / `TV` / `Sideloaded`), open **Live** & **Inputs** squircle layouts, and **Library** (Watch Next with thin white progress hairlines).
- **Fast-First Engine (`1.6 MB` R8 APK):**
  - Hardware-accelerated specular glass rim lighting & `85ms` GPU focus scale (zero dynamic `shadow()`, zero real-time blur lag, zero click ripple overhead).
  - Isolated `focusedApp` & `clockText` `StateFlow`s, precomputed lists, and pre-wrapped `192×192` / `400×225` `ImageBitmap`s with `FilterQuality.Medium`.
  - **100% In-Place Upgrade Compatibility:** Package ID `com.cinemaglass.launcher`, matching release signing certificate, preserved preferences, Accessibility Home Override (15s Stock Google TV bypass), clean `sans-serif-light` `DreamService`, Voice Search, and 1-click **OTA Auto-Updater**.

## Building from Source

Requires JDK 17+ and Android SDK (`compileSdk 35`, `minSdk 26`). Supply signing credentials via environment variables:

```bash
export CG_STORE_FILE=/path/to/your-release.jks
export CG_KEY_ALIAS=your-alias
export CG_STORE_PASS=...
export CG_KEY_PASS=...
gradle testDebugUnitTest assembleRelease
```
