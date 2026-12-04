<div align="center">

# HNMUI

**iOS Simplicity Meets Android Freedom — Frosted-Glass 120 FPS Home Launcher**  
**iOS Sadeliği, Android Özgürlüğüyle Buluştu — Buzlu Cam Dokulu 120 FPS Ana Ekran**

[![Current Test](https://img.shields.io/badge/test-v0.3.7-FFB74D?style=for-the-badge)](releases/HNMUI-v0.3.7-test.apk)
[![Stable Release](https://img.shields.io/badge/stable-v0.3.6-0A84FF?style=for-the-badge)](https://github.com/ChiefVenzox/HNMUI/raw/main/releases/HNMUI-latest.apk)
[![CI & Secret Audit](https://img.shields.io/github/actions/workflow/status/ChiefVenzox/HNMUI/android-ci.yml?branch=main&style=for-the-badge&label=CI%20%26%20Security)](https://github.com/ChiefVenzox/HNMUI/actions)
[![Android](https://img.shields.io/badge/Android-9.0%2B%20(API%2028--35)-30D158?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com)
[![Offline First](https://img.shields.io/badge/Privacy-Zero%20Internet-10B981?style=for-the-badge)](SECURITY.md)
[![License: MIT](https://img.shields.io/badge/License-MIT-F59E0B?style=for-the-badge)](LICENSE)

[**🇬🇧 English**](#english) · [**🇹🇷 Türkçe**](#türkçe) · [**📄 `README.tr.md`**](README.tr.md) · [**📚 Wiki**](docs/wiki/Home.md) · [**🔒 Security**](SECURITY.md) · [**📋 Changelog**](CHANGELOG.md) · [**🤝 Contributing**](CONTRIBUTING.md) · [**⬇️ Current Test APK / Güncel Test APK’sı**](releases/HNMUI-v0.3.7-test.apk)

</div>

---

> [!TIP]
> ### 📦 Doğrudan APK İndir / Direct APK Download (test `v0.3.7` / stable `v0.3.6`)
> - **🧪 Güncel test APK’sı / Current test APK (`v0.3.7`; responsive panels, screen-edge fix, optional Today page):** [**HNMUI-v0.3.7-test.apk İndir / Download**](releases/HNMUI-v0.3.7-test.apk) *(58.0 MiB, 4 Dec 2026)*
> - **🚀 Kararlı sürüm / Stable release (`v0.3.6`):** [**HNMUI-latest.apk İndir / Download**](https://github.com/ChiefVenzox/HNMUI/raw/main/releases/HNMUI-latest.apk) *(3.1 MB)*
> - **🌐 Sürüm Sabit GitHub Raw Bağlantısı (`v0.3.6`):** `https://github.com/ChiefVenzox/HNMUI/raw/main/releases/HNMUI-v0.3.6.apk` ([**Tıkla & İndir**](https://github.com/ChiefVenzox/HNMUI/raw/main/releases/HNMUI-v0.3.6.apk))
> - **🔗 Kararlı sürüm / Stable release GitHub Raw link:** `https://github.com/ChiefVenzox/HNMUI/raw/main/releases/HNMUI-latest.apk`
> - **📁 Depo İçi Konum:** [`releases/HNMUI-latest.apk`](releases/HNMUI-latest.apk) · [`releases/HNMUI-v0.3.6.apk`](releases/HNMUI-v0.3.6.apk)
>
> The test APK uses a different development signing key and cannot update an existing `v0.3.6` installation in place. Uninstalling the old version may erase app data. / Test APK’sı farklı bir geliştirme anahtarıyla imzalıdır; eski sürümü kaldırmak uygulama verilerini silebilir.

---

<a id="english"></a>

## 🇬🇧 English

**HNMUI** is a lightweight, battery-friendly, native **Android Home Launcher** (`CATEGORY_HOME`) crafted by **HNMLabs**. Inspired by the calm spatial ergonomics of iOS and powered by Android's open ecosystem, HNMUI unifies your apps under continuous-curvature **Squircle** icons, **System-Adaptive Light & Dark Frosted Glass** surfaces, minimalist depth-recession spring physics, **HNM Settings**, **Zero-Miss Control Center**, **Notification Cover Sheet**, and **120 FPS Drag & Drop**.

### ✨ Key Features

- **4GB RAM Minimalist Engine & 60Hz Zero-Jank Architecture (`Redmi Note 10 M2101K7AG` Tuned):** Auto-detects ≤4.6GB RAM, 60Hz AMOLED panels, and Redmi Note 10 hardware via `DevicePerformanceAdvisor` — enabling shader-free **Minimal Matte Glass**, **Super AMOLED `#000000` Pitch-Black Mode**, zero offscreen GPU render-target allocation (`beyondViewportPageCount = 0`), byte-bounded `8MB` compact icon textures (`46%` lower RAM), and `ComponentCallbacks2.onTrimMemory` integration.
- **Built-in "HNM Optimizer" & Stereo Speaker / Hardware Diagnostics (`100% Offline`):** Features 1-tap RAM & icon-cache compaction, synthesized 44.1kHz stereo PCM **Left/Right Speaker**, **Call Earpiece**, **125Hz Bass / 1kHz Vocal / 6kHz Treble** checks, **165Hz Acoustic Speaker Dust/Moisture Cleaner**, hardware **`LoudnessEnhancer`** presets, and live `Choreographer` **60Hz FPS / Multi-Touch / Haptic** testing.
- **Tablet & Horizontal Landscape Adaptation:** Fluid auto-rotation across portrait and landscape, responsive 6x4 landscape grid, iPadOS-style centered floating glass Dock, 2-column Today View dashboard, and responsive 3-4 category columns in App Library.
- **System-Adaptive Light & Dark Glass Engine (`SYSTEM` / `LIGHT` / `DARK`):** Automatically tracks Android's Dark & Light mode live without restarting, or lets you switch manually from Control Center and HNM Settings with smooth transitions between **Midnight Dark Glass** and **Daylight Pearlescent Glass**.
- **60Hz–120Hz Calibrated Refresh Rate & Calm Minimalist Motion:** Locks onto the optimal display refresh rate via `HighRefreshRateHelper`, applying critically-damped zero-tail 60Hz springs on 60Hz panels and full high-refresh spring physics on 90Hz/120Hz/144Hz panels.
- **Center Punch-Hole Safe iOS Status Bar + Zero-Miss Dual Top Pull-Down Shades:** Hides OEM status bars on the Home Screen in favor of `HnmIosStatusBar` with cutout-aware `86dp+` pull zones and diagonal thumb-arc recognition:
  - **Top-Right / Right-Edge Pull-Down → Control Center:** Vertical Brightness & Volume bars, Optimizer shortcut, Live Appearance Mode switcher (`Auto` / `Light` / `Dark`), Flashlight, Rotation Lock, Media controls, and Connectivity pods.
  - **Top-Left Pull-Down → HNM Notification & Cover Sheet:** Large iOS typography clock & date, live battery/ringer pills, notification cards, instant reminders, and Flashlight/Camera quick buttons.
- **SpringBoard Drag & Drop (Home Grid + Folders + Dock In/Out):** Long-press and move any icon to seamlessly transition into live dragging — reorder across pages (with edge auto-pagination), drop onto apps/folders, **drag apps into the Dock** (with smart full-Dock swap), and **drag apps out of the Dock** back onto the Home Screen.
- **Built-in iOS-Style HNM Settings:** Complete frosted-glass **HNM Settings** suite (*Optimizer*, *Battery & Health*, *Display & Brightness*, *Sounds & Haptics*, *Storage*, *Wi-Fi & Connectivity*, *Apps*, *General & RAM*), automatically intercepting the stock Settings icon.
- **Minimalist Customization Studio (`4×4` up to `7×7`):** Customize Home Screen grids up to **`7×7`**, expanded Folder grids from `3×3` up to **`7×7`**, folder cover mini-previews (`2×2` / `3×3`), Appearance Mode (`System` / `Light` / `Dark`), icon size, label visibility, glass opacity, and **Dock size (`75%–125%`) & icon capacity (`3–7` icons)**.
- **Zero-Copy Live System Wallpaper & 3-Plane Navigation:** Today View (`Page 0` with Quick Notes, Optimizer card & Android `AppWidgetHost`), Paged Home Screen (`4×4`–`7×7`), and automatic **App Library (`Page N+1`)**.

### 📦 Download & Installation (test `v0.3.7` / stable `v0.3.6`)

Download the current test build or the stable release:
- **[Current test APK: `HNMUI-v0.3.7-test.apk`](releases/HNMUI-v0.3.7-test.apk)** — includes the latest UI fixes; see the signing note above.
- **[GitHub Raw Link (Latest Stable): `HNMUI-latest.apk`](https://github.com/ChiefVenzox/HNMUI/raw/main/releases/HNMUI-latest.apk)**
- **[Versioned GitHub Raw Link (`v0.3.6`): `HNMUI-v0.3.6.apk`](https://github.com/ChiefVenzox/HNMUI/raw/main/releases/HNMUI-v0.3.6.apk)**
- **[Direct Repository Download: `releases/HNMUI-latest.apk`](releases/HNMUI-latest.apk)**
- After installing, tap **"Set as Default" / "Ayarla"** at the top of the Home Screen and select **HNMUI** as your Default Home App.

### 🏗️ Architecture & Build Variants

```text
app/src/main/java/com/hnmlabs/hnmui/
├── core/
│   ├── formfactor/     # Responsive 4x4..7x7 grid, Transposed landscape/portrait slot conservation, Dock scaling
│   └── system/         # DevicePerformanceAdvisor (4GB/60Hz), SystemOptimizerEngine, AudioDiagnosticsEngine,
│                       # HighRefreshRateHelper (60Hz–120Hz), DeviceSystemController & DefaultLauncherHelper
├── data/               # InstalledAppsRepository (8MB byte-bounded LRU + compact icon cache),
│                       # HomeLayoutRepository (DataStore), AppCategoryClassifier
├── model/              # @Immutable Launcher domain, customization & UI state models
├── ui/
│   ├── components/     # HnmIosStatusBar, DynamicGlassIsland, GlassSurface, SquircleShape, AppIconTile
│   ├── drag/           # LauncherDragDropController (60Hz–120Hz Home, Folder & Dock drag-in/drag-out)
│   ├── surfaces/       # TodayViewPage, HomeGridPage + Resizable Dock, AppLibraryPage
│   ├── overlays/       # HnmOptimizerOverlay, HnmSettingsOverlay, ControlCenterOverlay,
│   │                   # NotificationCenterOverlay, SpotlightOverlay, FolderModalOverlay, QuickActionMenuOverlay
│   └── theme/          # HnmPalette, AmoledDarkHnmColors, HnmTypography, Minimalist Spring Physics (HnmMotion)
└── widget/             # LauncherWidgetHostManager (AppWidgetHost)
```

| Product Flavor | Purpose | Permissions |
| :--- | :--- | :--- |
| **`sideload`** *(default)* | Direct APK distribution compatible with Google Play Protect Enhanced Fraud Protection | `VIBRATE`, `EXPAND_STATUS_BAR`, `ACCESS_NETWORK_STATE`, `WRITE_SETTINGS` + `<queries>` |
| **`playstore`** | Google Play Store distribution with live unread notification count badges | Adds `HnmNotificationListenerService` |

### 🛠️ Building from Source

Requires **JDK 17+** and **Android SDK 35**.

```bash
# Build Play Protect-safe Sideload Release APK
./gradlew assembleSideloadRelease

# Build Play Store Debug APK (with live notification badges)
./gradlew assemblePlaystoreDebug

# Run unit tests (FormFactorPolicy, AppCategoryClassifier, Drag & Drop, etc.)
./gradlew testSideloadDebugUnitTest
```

---

<a id="türkçe"></a>

## 🇹🇷 Türkçe

**HNMUI**, **HNMLabs** tarafından geliştirilen; iOS işletim sisteminin dinginliğini, sistem uyumlu **Açık ve Koyu Buzlu Cam (*Adaptive Frosted Glass*)** estetiğini ve yay fiziğine (*spring physics*) dayalı 60Hz–120Hz animasyonlarını Android'in açık sistem gücüyle birleştiren saf, hızlı ve pil dostu bir **Android Ana Ekran (Home Launcher)** uygulamasıdır.

### ✨ Öne Çıkan Özellikler

- **4GB RAM Minimalist Motor & 60Hz Sıfır Donma Mimarisi (`Redmi Note 10 M2101K7AG` Uyumlu):** `DevicePerformanceAdvisor` ile ≤4.6GB RAM, 60Hz AMOLED paneller ve Redmi Note 10 ailesini otomatik tanır; tek geçişli **Minimal Mat Cam**, **Super AMOLED Saf Siyah (`#000000`)**, sıfır offscreen GPU katmanı (`beyondViewportPageCount = 0`), `8 MB` bayt-sınırlı yoğunluk uyumlu ikon önbelleği (`%46` daha düşük RAM) ve sistem `onTrimMemory` desteğiyle takılmasız akıcılık sunar.
- **Uygulama İçi "HNM Optimizer" & Stereo Hoparlör / Donanım Stüdyosu (`%100 Çevrimdışı`):** Tek dokunuşla arka plan doku/RAM sıkıştırması, **Sol/Sağ Stereo Hoparlör**, **İç Ahize**, **125 Hz Bas / 1 kHz Vokal / 6 kHz Tiz** ses testleri, **165 Hz Akustik Hoparlör Toz/Nem Temizleyici**, donanımsal `LoudnessEnhancer` ses güçlendirici ve canlı `Choreographer` **60Hz FPS / Çoklu Dokunuş / Titreşim** testlerini içerir.
- **Sistem Uyumlu Açık & Koyu Cam Motoru (`Otomatik` / `Açık` / `Koyu`):** Android sisteminin Açık/Koyu modunu yeniden başlatma gerektirmeden canlı takip eder; **Sedefli Açık Cam** ile **Gece Koyu Cam** arasında akıcı geçiş sunar ve Denetim Merkezi / HNM Ayarlar içinden anında değiştirilebilir.
- **Merkez Kamera Deliği Korumalı iOS Durum Çubuğu + Kesintisiz Sağ Üst Denetim Merkezi & Sol Üst Bildirim Merkezi:** Ana ekranda OEM üst çubuğunu gizleyerek nokta kamera uyumlu kendi iOS durum çubuğunu sunar; sağ üstten çekince **Denetim Merkezi** (Parlaklık, Ses, Optimizer, Görünüm Modu, Fener, Yön Kilidi), sol üstten çekince **HNM Bildirim & Özet Merkezi** açılır.
- **Sürükle-Bırak (Izgara + Klasör + Dock'a Ekle / Dock'tan Çıkar):** Herhangi bir ikona basılı tutup parmağınızı kaydırarak uygulamaları sayfalar arasında taşıyabilir, klasöre bırakabilir, **alt Dock'a sürükleyip sabitleyebilir** veya **Dock'tan sürükleyip ana ekrana çıkarabilirsiniz**.
- **Dahili "HNM Ayarlar" Uygulaması:** Optimizer, pil sağlığı ve sıcaklığı (`°C`), ekran parlaklığı, görünüm modu, ses profilleri, depolama, RAM ve `7×7`'ye kadar ızgara/klasör ile Dock boyutu (`%75–%125`) özelleştirmelerini tek çatı altında sunar.

### 📦 İndirme ve Kurulum (test `v0.3.7` / kararlı `v0.3.6`)

Güncel test APK’sını veya kararlı sürümü doğrudan indirebilirsiniz:
- **[Güncel test APK’sı: `HNMUI-v0.3.7-test.apk`](releases/HNMUI-v0.3.7-test.apk)** — son arayüz düzeltmelerini içerir; imza farkı için yukarıdaki notu okuyun.
- **[Kararlı sürüm APK (GitHub Raw): `HNMUI-latest.apk`](https://github.com/ChiefVenzox/HNMUI/raw/main/releases/HNMUI-latest.apk)**
- **[Sürüm Sabit APK (`v0.3.6`): `HNMUI-v0.3.6.apk`](https://github.com/ChiefVenzox/HNMUI/raw/main/releases/HNMUI-v0.3.6.apk)**
- **[Doğrudan Depodan İndir: `releases/HNMUI-latest.apk`](releases/HNMUI-latest.apk)**
- Kurulumdan sonra ana ekranın üstündeki **"Ayarla"** çubuğuna dokunup varsayılan ana ekran uygulaması olarak **HNMUI**'yi seçmeniz yeterlidir.

### 🛠️ Kaynak Koddan Derleme

Derleme için **JDK 17+** ve **Android SDK 35** gereklidir:

```bash
# Play Protect uyumlu Sideload Release APK üretimi
./gradlew assembleSideloadRelease

# Canlı bildirim rozeti destekli Play Store Debug APK üretimi
./gradlew assemblePlaystoreDebug

# Birim testlerini çalıştırma
./gradlew testSideloadDebugUnitTest
```

---

<div align="center">
  <sub>Built with ❤️ by <b>HNMLabs</b></sub>
</div>
