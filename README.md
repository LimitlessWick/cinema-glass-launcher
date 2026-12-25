# Cinema Glass v3.2.0 — Apple Liquid Glass for Google TV

Ultra-fast **tvOS Liquid Glass** reimagining of Google TV built in Kotlin + Jetpack Compose for the **Hisense 75" QD6 Series QLED (`75QD6`)**. Just **1.7 MB** (`1,700,231` bytes) with R8 optimization and zero real-time blur lag.

## Direct APK Download (TV Downloader App)

If you already have **v1.1.0–v3.1.0**, open **Quick Settings / Control Center → Software Update → Check for Updates → Download & Install** to upgrade cleanly in place while keeping your pinned apps, hidden apps, dock style, and Accessibility Home Override.

For fresh installs or upgrading from `v1.0.0`, enter this all-lowercase URL in **Downloader**:

```text
https://limitlesswick.github.io/cinema-glass-launcher/cg.apk
```

- **TV download page:** https://limitlesswick.github.io/cinema-glass-launcher/
- **OTA manifest:** https://limitlesswick.github.io/cinema-glass-launcher/version.json
- **Backup raw link:** https://github.com/limitlesswick/cinema-glass-launcher/raw/apk/cg.apk
- **All releases:** [GitHub Releases](https://github.com/LimitlessWick/cinema-glass-launcher/releases)

## Highlights (`v3.2.0` — Ambient Polish & Feel)

- **Sliding Capsule Tab Bar:** One frosted-white capsule physically glides across `Home · Apps · Live · Inputs · Library` with a spring animation.
- **Upgraded Ambient Screensaver (`CinemaGlassDreamService` + In-App):** Liquid Glass clock, date, live **weather pill**, **Twilight / OLED Black** styling, and slow anti-burn-in drift — launch anytime with the **Screensaver** squircle or automatic **Idle Timer (`5 / 10 / 15m`)**.
- **Subtle Icon Ambient Halo & Focus Lift:** Dominant accent color computed once per icon during disk caching (`app_icons_v1`, zero runtime lag) casts a soft glow behind the focused dock tile with a crisp GPU upward lift.
- **Subtle UI Click Sounds (Optional):** Ultra-light D-pad navigation & select sound toggle in Control Center (off by default).
- **Auto Day/Night Tint Shift:** Gentle **Morning · Day · Dusk · Night** tint wash behind the glass (toggleable in Control Center).
- **Now-Playing Mini Bar:** When music or a podcast is playing in the background, Control Center reveals compact **Previous · Play/Pause · Next** glass controls.
- **Clean Wake Fade-In:** Smooth `180ms` ease-in reveal on cold launch and when waking from sleep or screensaver.
- **All `v3.1.0` Features Included:** Grab-to-Reorder dock, focus memory & overlay focus trapping, instant cold-boot disk cache, auto-switch tabs, live Volume/Mute bar, Sleep Timer curtain, Recent Apps strip, smart **Resume** pill on Home, minimal top-bar weather, OLED Black backdrop, and 1-click OTA updates (`com.cinemaglass.launcher`).

## Building from Source

Requires JDK 17+ and Android SDK (`compileSdk 35`, `minSdk 26`). Supply signing credentials via environment variables:

```bash
export CG_STORE_FILE=/path/to/your-release.jks
export CG_KEY_ALIAS=your-alias
export CG_STORE_PASS=...
export CG_KEY_PASS=...
gradle testDebugUnitTest assembleRelease
```
