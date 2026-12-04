# Architecture & 120 FPS Engine / Mimari ve 120 FPS Motoru

## 🏗️ Unidirectional Data Flow (UDF)

```mermaid
flowchart TD
    UI["LauncherScreen (120Hz Compose UI)"]
    PTR["PointerEventPass.Initial Gesture Router"]
    DND["LauncherDragDropController (120 FPS Ghost Layer)"]
    VM["LauncherViewModel (Single Immutable StateFlow)"]
    APPS["InstalledAppsRepository (LRU Icon Cache + Package Callbacks)"]
    LAYOUT["HomeLayoutRepository (Jetpack DataStore JSON)"]
    SYS["DeviceSystemController (Dispatchers.IO Hardware Bridge)"]

    PTR --> VM
    DND --> VM
    UI --> PTR
    UI --> DND
    VM --> UI
    APPS --> VM
    LAYOUT --> VM
    UI -. "Async IO" .-> SYS
```

---

## ⚡ Key Engineering Decisions / Temel Mimari Kararlar

1. **`PointerEventPass.Initial` Top Pull-Down Routing (`LauncherScreen.kt`):**
   - Downward swipes starting in the top status bar strip (`0..62dp`) or upper Home Screen (`0..44%`) are intercepted on `PointerEventPass.Initial` *before* `HorizontalPager` or icon click handlers can compete with diagonal thumb trajectories.
   - `awaitFirstDown` is strictly the first suspension point in every `awaitEachGesture` loop, guaranteeing zero CPU usage when idle or while overlays are open.

2. **GPU-Only Micro-Motions (`Modifier.graphicsLayer`):**
   - Background depth recession (`scale = 0.945f`, `alpha = 0.62f`), `HorizontalPager` interpolation, floating drag ghost translation, and phase-staggered Edit Mode jiggle all execute purely on the RenderThread via `graphicsLayer`, avoiding Compose measure/layout passes.

3. **Zero Main-Thread Binder IPC:**
   - App enumeration (`LauncherApps`), adaptive squircle icon rasterization (`LruCache`), and hardware telemetry (`BatteryManager`, `AudioManager`, `ConnectivityManager`, `Settings.System`) run off the Main UI Thread (`Dispatchers.IO` / `Dispatchers.Default`).

4. **Native Refresh Rate & 60Hz Zero-Tail Pacing (`HighRefreshRateHelper.kt` & `HnmMotion.kt`):**
   - Queries `Display.supportedModes` for the highest refresh rate matching the native resolution (`90Hz` / `120Hz` / `144Hz`) while avoiding redundant `window.attributes` layout traversals on single-mode `60Hz` AMOLED panels (e.g. Xiaomi Redmi Note 10 `M2101K7AG`).
   - On `60Hz` / `4GB RAM` profiles, switches `HnmMotion` to critically-damped (`dampingRatio = 1.0f`) zero-tail springs and disables offscreen `alpha < 1f` hardware `saveLayer` allocations during `HorizontalPager` swipes (`beyondViewportPageCount = 0`).

5. **4GB RAM Byte-Bounded Texture Cache & `onTrimMemory` (`DevicePerformanceAdvisor.kt` & `InstalledAppsRepository.kt`):**
   - Caps the icon `LruCache` to `8 MB` (`123px` density-adapted textures — `46%` lower RAM per icon) on ≤4.6GB RAM devices, prewarming only active Home + Dock icons and trimming off-screen App Library textures upon `ComponentCallbacks2.onTrimMemory` or 1-tap `HNM Optimizer` compaction.

6. **100% Offline Stereo Speaker DSP & Optimizer (`AudioDiagnosticsEngine.kt` & `SystemOptimizerEngine.kt`):**
   - Synthesizes real-time `44.1 kHz` 16-bit Stereo PCM waveforms for Left/Right channel isolation, Earpiece routing, Bass/Vocal/Treble diagnostics, and `165 Hz` pulsed speaker mesh cleaning alongside `LoudnessEnhancer` acoustic gain presets with zero external assets or extra permissions.
