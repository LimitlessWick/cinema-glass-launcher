# ChalkTV (Cinema Glass Launcher v2.0.0)

Clean Cinematic Chalk Android TV / Google TV launcher built in Kotlin + Jetpack Compose for the **Hisense 75" QD6 Series QLED (`75QD6`)**. Styled after `Chalked` / `Chalkbites` with hand-lettered fonts, all 16 chalkboard themes, and choreographed transitions on every click and navigation event — with no wooden ledge, no mascot, and no Continue Watching clutter on Home.

## Direct APK Download (TV Downloader App)

If you already have **Cinema Glass v1.1.0**, open **Quick Settings → App Updates → Check for Updates → Download & Install** to upgrade in place over OTA while keeping all pinned apps and your Accessibility Home override.

For fresh installs or upgrading from `v1.0.0`, enter this all-lowercase URL in **Downloader**:

```text
https://limitlesswick.github.io/cinema-glass-launcher/cg.apk
```

- **TV download page (one button):** https://limitlesswick.github.io/cinema-glass-launcher/
- **OTA manifest:** https://limitlesswick.github.io/cinema-glass-launcher/version.json
- **Backup raw link:** https://github.com/limitlesswick/cinema-glass-launcher/raw/apk/cg.apk
- **All releases:** [GitHub Releases](https://github.com/LimitlessWick/cinema-glass-launcher/releases)

## Highlights (`v2.0.0` — Clean Cinematic Chalk)

- **Clean Cinematic Chalk Aesthetic:** Full-bleed atmospheric backdrop scenes seamlessly melt into your active chalkboard theme via dual vignettes, ambient radial glows, organic chalk dust, dashed chalk borders, and angled chalk underlines. Zero wooden ledge, zero mascot, zero Continue Watching row on Home.
- **Authentic Chalked Typography:** Bundled `Caveat Brush` (titles), `Schoolbell` (UI & labels), and `Cabin Sketch Bold` (Ambient clock numerals).
- **All 16 Authentic Chalked Themes + OLED True Black:** Classic (`Midnight`, `Classic Green`, `Slate`, `Barn`, `Neon`), Light (`Whiteboard`, `Kraft`), Hero (`Ironman`, `Thor`, `Hulk`, `Spidey`, `Viking`, `Panther`, `Sovereign`, `Samurai`), and Holiday (`Christmas`), plus an **OLED True Black** toggle (`#000000`) — all morphing smoothly over `420ms`.
- **Choreographed Motion & Click Transitions:**
  - Physically gliding angled chalk underline across all 5 tabs (`Home`, `Apps`, `Live TV`, `Inputs`, `Library`) + directional slide/crossfade content transitions.
  - Spring focus scale/lift + tactile `0.94×` press recoil + expanding dashed chalk ripple on every click.
  - Cross-sliding focused App Spotlight, morphing **Square Icons ↔ Wide Banners** dock, subtle backdrop crossfade + settle scale, animated scrims/right-edge Quick Settings drawer/scale-fade modals, rotating dashed chalk **Launch Curtain**, and calm fading Ambient Mode.
- **5-Tab Navigation:**
  - **Home:** Floating top bar, serene Focused App Spotlight, and one hovering dashed-chalk App Dock.
  - **Apps:** Dashed-chalk 16:9 grid with `All` / `TV Apps` / `Sideloaded` filters, animated placement, and pushpin badges.
  - **Live TV:** One-click tuner/Live TV launch plus curated installed live streaming apps (YouTube TV, Pluto TV, Tubi, Plex, Sling, etc.).
  - **Inputs:** Real `TvInputManager` HDMI/AV/Tuner input cards plus QD6 Picture, Bluetooth Audio, Wi-Fi, and System Settings shortcuts.
  - **Library:** Watch Next queue tucked cleanly off Home with progress bars, Details modal, and Google TV Library escape hatch.
- **Preserved `v1.1.0` Compatibility:** Keeps package ID `com.cinemaglass.launcher`, signing key, `DENSITY_XXXHIGH` `384×384` square icons + `640×360` banners, `HomeOverrideAccessibilityService` (with 15s Stock Google TV bypass), `DreamService` ambient clock (now synced to your Chalked theme!), Voice Search, and built-in 1-click **OTA Auto-Updater**.

## Quick Setup on Hisense 75" QD6

1. **Upgrading from v1.1.0:** Open **Quick Settings → App Updates → Check for Updates → Download & Install**.
2. **Fresh install / from v1.0.0:** Enable **Install unknown apps** for *Downloader*, visit `https://limitlesswick.github.io/cinema-glass-launcher/cg.apk`, and install.
3. Open **ChalkTV → Quick Settings (gear icon / Menu) → Home Button Override → Accessibility** and enable **ChalkTV Home Override**.
   *(If Google TV shows "Restricted setting", open **Settings → Apps → See all apps → ChalkTV → Allow restricted settings** first.)*
4. *(Optional, via ADB)* Grant Watch Next read permission if restricted by your firmware:
   ```bash
   adb shell pm grant com.cinemaglass.launcher com.android.providers.tv.permission.READ_EPG_DATA
   ```

## Building from Source

Requires JDK 17+ and Android SDK (`compileSdk 35`, `minSdk 26`). Supply signing credentials via environment variables:

```bash
export CG_STORE_FILE=/path/to/your-release.jks
export CG_KEY_ALIAS=your-alias
export CG_STORE_PASS=...
export CG_KEY_PASS=...
gradle testDebugUnitTest assembleRelease
```
