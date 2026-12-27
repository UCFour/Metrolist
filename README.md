# Metrolist — Windows ARM64 (Surface Pro X SQ1) & x64 Performance Fork

A performance-focused Windows Desktop fork of [MetrolistGroup/Metrolist](https://github.com/MetrolistGroup/Metrolist), tuned for constrained Windows ARM64 hardware (specifically the **Microsoft Surface Pro X SQ1**, 8 GB RAM, 2880×1920 @ 200% DPI) while delivering fast cold startup and low-latency scrolling on Windows x64 desktops.

> **Upstream Credit:** All core YouTube Music playback, InnerTube integration, UI architecture, and multiplatform foundations come from [MetrolistGroup/Metrolist](https://github.com/MetrolistGroup/Metrolist). This fork ([UCFour/Metrolist](https://github.com/UCFour/Metrolist)) maintains targeted desktop runtime, rendering, and startup optimizations on top of upstream.

---

## Key Performance & Stability Improvements

Measured on **Microsoft Surface Pro X (SQ1 ARM64, Adreno 680, 8 GB RAM)**:

| Metric | Before | After |
| :--- | :---: | :---: |
| **First Window Visible** | >30 s | **~2.9 s** |
| **Max GC Pause** | 139 ms | **13.4 ms** |

### JVM & Memory Tuning
- **Low-Pause G1GC:** Configured with `-XX:MaxGCPauseMillis=8`, `-XX:G1HeapRegionSize=2m` (preventing humongous-object concurrent marks), and `-Xmx768m` heap cap for tight 8 GB ARM64 memory budgets.
- **Tiered C2 Compilation & CodeCache:** Enabled full C2 tiered compilation (`-XX:CICompilerCount=4`) with a `128 MB` `ReservedCodeCacheSize`.
- **Skia GPU Cache & AppCDS:** `192 MB` Skia GPU resource cache budget paired with aligned dynamic AppCDS (`appcds-*.jsa`) archive generation for faster repeat launches.

### Windows ARM64 Low-Power Mode
- **Hardware-Detected Default (`isWindowsArm64`):** Automatically enabled on Windows ARM64 devices to keep frame pacing smooth on Adreno 680 / integrated GPUs.
- **Shader & Blur Reduction:** Disables expensive 21-tap Gaussian blurs and continuous liquid shaders while preserving readable contrast scrims.
- **Tiered Artwork Sizing:** Caps scrolling feed thumbnails at `256×256` to cut decode and texture-upload pressure, while keeping hero headers and fullscreen player artwork crisp at `720×720` (`highQuality = true`).

### Scroll & Startup Pipeline
- **Viewport Prefetching:** `LazyLayoutCacheWindow` prefetching across Home, Search, and Library feeds to eliminate scroll hitching.
- **Non-Blocking Startup:** Deduplicated initial `primary home` fetch, asynchronous Windows taskbar `.ico` loading, off-main-thread `WindowsTrustStore` CryptoAPI initialization on `Dispatchers.IO` (overlapping with window creation), and deferred post-frame background tasks.
- **Session Reliability:** Persistent YouTube session cleanup (`36fab4481`) for clean sign-in/sign-out state handling.

---

## Installation & Quick Start

1. **Download & Extract:** Download the **Portable Windows ARM64** or **Windows x64** ZIP from this repository's **Actions** (`build-win-arm64-custom.yml`) or **Releases** page, and extract it to a standalone folder such as `C:\Apps\Metrolist-SQ1` (ARM64) or `C:\Apps\Metrolist-x64` (x64).
2. **Add a Windows Defender Exclusion:** Exclude the extracted app folder in Windows Security (`Virus & threat protection → Manage settings → Exclusions`) to prevent real-time scanning from stalling JVM class loading and JAR reads on launch.
3. **Warm Up the AppCDS Cache:** Launch `Metrolist.exe`, wait for the home screen to load, then close the app cleanly once. This writes the dynamic `appcds-*.jsa` archive so subsequent launches hit full speed.

### Performance & Rendering Controls
- **Low-Power Performance Mode:** Toggle anytime in `Settings → Appearance → Layouts` (on by default on Windows ARM64; optional on x64).
- **Render Backend:** Switch between `DIRECT3D` and `SOFTWARE` in `Settings → Devtools → Render Backend` if you encounter GPU driver quirks.

---

## Building

### Local Windows Release Build
Run from the repository root using **Command Prompt** (or quote `-Pmetrolist.debug=false` in PowerShell so `-P` is not parsed as a PowerShell parameter):

```bat
gradlew.bat :desktopApp:assembleWindowsRelease -Pmetrolist.debug=false
```

### GitHub Actions (Windows ARM64 Portable Build)
Trigger the standalone Windows ARM64 workflow directly from GitHub Actions or via the GitHub CLI:

```bash
gh workflow run build-win-arm64-custom.yml --repo UCFour/Metrolist --ref main
```

---

## Disclaimer & License

Using Metrolist to access YouTube Music is at your own risk and may conflict with YouTube's Terms of Service. Licensed under the [GNU General Public License v3.0](LICENSE).