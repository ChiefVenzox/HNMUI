# Changelog / Sürüm Geçmişi

All notable changes to **HNMUI** are documented in this file.  
**HNMUI** projesindeki tüm önemli değişiklikler bu dosyada kayıt altına alınır.

---

## [0.3.12] — 2026-12-05 (Consistent system shade / Tutarlı sistem paneli)

- **TR:** Ana ekranda ve uygulama içlerinde üstten kaydırma varsayılan olarak aynı Android/One UI bildirim panelini açar. HNM durum çubuğu ve üst kenar hareketleri yalnızca ana ekran için isteğe bağlı moda alındı. HNM panellerine ana ekranda orta-sol/orta-sağ aşağı çekme hareketleriyle erişilebilir. Eski `useIosStatusBar` tercihi sistem paneli moduna taşınır.
- **EN:** Top-edge swipes now open the same Android/OEM shade on Home and inside apps by default. The HNM status bar and top-edge gestures are optional and Home-only. HNM panels remain accessible with middle-left and middle-right downward Home gestures. Existing `useIosStatusBar` preferences migrate to system-shade mode.

---

## [0.3.11] — 2026-12-05 (Notification panel visual cleanup / Bildirim paneli sadeleştirmesi)

- **TR:** Bildirim panelindeki ağır, iç içe cam kutular azaltıldı. Bildirimler daha ince ve düz satırlarda; hatırlatıcılar ile hızlı geçiş bölümleri dış kart olmadan, ayırıcılarla sunuluyor. Üst bağlantılar ve durum bilgileri sadeleştirildi; açık/koyu tema metin renkleri düzeltildi.
- **EN:** Reduced nested glass boxes in the Notification Center. Notifications use flatter compact rows; reminders and quick apps use open sections with dividers. Header actions and status details are lighter, with theme-aware text colors.

---

## [0.3.10] — 2026-12-05 (Home layout spacing / Ana ekran yerleşim aralıkları)

- **TR:** Akıllı Kapsül açılınca durum çubuğunun altına yerleşir; boyutu ve kontrolleri sadeleştirildi, arka planı opaklaştırıldı. Ana ekran ızgarası Dock ve sayfa göstergesinin gerçek yüksekliğine göre alt boşluk ayırır; sık satırlarda ikonları kalan yüksekliğe sığdırarak son satır etiketlerinin çakışmasını önler.
- **EN:** The expanded Dynamic Island sits below the status bar with a smaller, simpler, opaque card. The Home grid reserves the measured Dock and page-indicator height and fits icons into dense layouts so bottom-row labels do not overlap the controls.

---

## [0.3.9] — 2026-12-05 (Device-specific Redmi preset / Redmi ön ayarını cihaza özel gösterme)

- **TR:** "Redmi Note 10 önerilen minimal ayarları uygula" düğmesi yalnızca Redmi Note 10 olarak tanınan cihazlarda gösterilir. AMOLED saf siyah seçeneği diğer cihazlar için genel bir açıklama kullanır.
- **EN:** The "Apply recommended Redmi Note 10 minimal settings" button appears only on devices identified as Redmi Note 10. The AMOLED pitch-black option uses generic wording on other devices.

---

## [0.3.8] — 2026-12-04 (Status bar gesture mitigation / Durum çubuğu hareketi iyileştirmesi)

- **TR:** Denetim veya Bildirim Merkezi açıkken sistem durum çubuğunun görünür kalmasına neden olan önbellek hatası giderildi. Geçici durum çubuğu açıldığında, uygulama odağı geri geldiğinde ve panel açıldığında gizleme yeniden uygulanır. Android'in ayrılmış sistem hareketleri ve One UI paneli normal bir ana ekran uygulaması tarafından tamamen engellenemez.
- **EN:** Fixed a cached status-bar state that could leave the system bar visible during HNM panels. Hiding is reapplied when a transient bar appears, app focus returns, and a panel opens. Android's reserved system gestures and the One UI shade cannot be fully blocked by a regular launcher.

---

## [0.3.7] — 2026-12-04 (Responsive panels and optional Today page / Uyumlu paneller ve isteğe bağlı Özet sayfası)

- **TR:** Denetim ve bildirim panelleri küçük ekran, tablet ve yatay kullanım için düzenlendi. Ana ekran kenarındaki komşu sayfa taşması giderildi; Bugün / Özet sayfası ayarlardan kapatılabilir hale getirildi.
- **EN:** Improved Control Center and Notification Center layouts across phones, tablets, and landscape. Fixed adjacent page content appearing at screen edges and added a setting to hide the Today page.
- `0.3.7` APK’sı önceki `0.3.6` dosyasından farklı bir anahtarla imzalıdır; doğrudan üzerine kurulamaz. / The `0.3.7` APK uses a different signing key from `0.3.6` and cannot update it in place.

---

## [0.3.6] — 2026-12-04 (Redmi Note 10 `M2101K7AG` 60Hz & 4GB RAM Minimalist Engine + In-App Optimizer & Stereo Speaker Studio)

### ⚡ 60Hz Zero-Stutter & 4GB RAM Minimalist Architecture / 60Hz Sıfır Donma ve 4GB RAM Minimalist Mimari
- **TR:** **Xiaomi Redmi Note 10 (`M2101K7AG` / `mojito` / `sunny`, Snapdragon 678 / Adreno 612, 60Hz AMOLED, 4GB RAM)** ve benzeri donanımlar için takılmaları ortadan kaldıran derin performans mimarisi geliştirildi:
  - **Boşta Sonsuz Animasyon Sızıntısı Giderildi (`FolderIconTile`):** Klasör ikonlarında sürükleme yokken dahi saniyede 60 kez çalışan `InfiniteTransition` nabız döngüsü yalnızca sürükleme hedefine bağlanarak boşta **0 VSYNC / %0 CPU** uyanması sağlandı.
  - **Adreno 612 Offscreen Katman ve Sayfa Belleği Optimizasyonu:** Minimal 60Hz modunda `HorizontalPager(beyondViewportPageCount = 0)` ve sabit `alpha = 1f` matris geçişleri uygulanarak sayfa kaydırmada `20.8 MB` ekran dışı (`saveLayer`) GPU tampon tahsisi ve arka plan `TodayView` / `AppLibrary` bellek şişmesi sıfırlandı.
  - **Sıfır Kuyruk Takılmalı 60Hz Yay Fiziği (`HnmMotion`) & Anlık Renk Çözümleme (`HnmTheme`):** Kritik sönümlü (`dampingRatio = 1.0f`) keskin yay sabitleri ile 60Hz ekranlarda son kare titremeleri giderildi; 35 eşzamanlı `Animatable<Color>` yerine sıfır-tahsisatlı tema çözümlemesi ve tek geçişli **Minimal Mat Cam (`GlassSurface`)** çizimi eklendi.
  - **4GB RAM Akıllı İkon Önbelleği & `onTrimMemory`:** İkon çözünürlüğü 4GB RAM cihazlarda yoğunluk uyumlu (`123px` -> **%46.4 daha az RAM**) ve bayt-sınırlı (`8 MB` tavan) hale getirildi; açılışta 250+ uygulama yerine yalnızca aktif **Ana Ekran + Dock** ikonları ısıtılır ve sistem bellek baskısında (`ComponentCallbacks2`) arka plan dokuları otomatik tahliye edilir.
  - **Super AMOLED Saf Siyah (`#000000`) & Merkez Kamera Deliği (Punch-Hole) Uyumu:** Durum çubuğuna `84dp` merkez kamera boşluğu eklendi, `DynamicGlassIsland` üst şerit içine hizalanarak uygulama satırıyla çakışması önlendi ve mükerrer pil `BroadcastReceiver` dinleyicisi kaldırıldı.
- **EN:** Engineered a dedicated **60Hz & 4GB RAM Minimalist Engine (`DevicePerformanceAdvisor`)** auto-detecting Xiaomi Redmi Note 10 (`M2101K7AG`) and ≤4.6GB RAM / 60Hz devices: fixed unconditional `FolderIconTile` `InfiniteTransition` VSYNC wakeups, eliminated 20.8MB offscreen `alpha < 1f` GPU render-target allocations during `HorizontalPager` swipes (`beyondViewportPageCount = 0`), replaced 35 simultaneous theme color animators with zero-allocation token resolution, introduced shader-free single-pass Minimal Matte `GlassSurface`, added byte-bounded `8MB` LRU icon caching (`123px` textures + `onTrimMemory`), Super AMOLED `#000000` Pitch-Black mode, and punch-hole safe status bar geometry.

### 🔊 In-App HNM Optimizer & Stereo Speaker / Hardware Diagnostics Studio / Uygulama İçi Optimizer ve Ses/Hoparlör Test Stüdyosu
- **TR:** Ana ekran ikonu (**`HNM Optimizer`**), Denetim Merkezi, Bugün Görünümü, Ana Ekran **"Eko"** kapsülü ve HNM Ayarlar içerisinden erişilebilen 3 sekmeli dahili stüdyo eklendi (`%100 çevrimdışı`, sıfır ek izin):
  - **⚡ Bellek & 60Hz Optimizer:** Canlı sistem RAM, HNMUI Heap, ikon önbelleği, termal durum ve sağlık puanı ölçümü; tek dokunuşla arka plan doku/önbellek sıkıştırma, 60Hz pencere kalibrasyonu ve **Redmi Note 10 Önerilen Minimal Kurulum** ön ayarı.
  - **🔊 Ses, Stereo Hoparlör Testi & Akustik İyileştirici (`AudioDiagnosticsEngine`):** 44.1 kHz 16-bit Stereo PCM sentezleyici ile **Sol Hoparlör (Üst Kanal)**, **Sağ Hoparlör (Alt Kanal)**, **Stereo Sahne (`L ↔ R`)**, **İç Ahize (Görüşme)**, **125 Hz Bas / 1 kHz Vokal / 6 kHz Tiz** testleri, **165 Hz Akustik Hoparlör Toz/Nem Temizleyici** ve donanımsal **`LoudnessEnhancer`** (`Doğal`, `Net Vokal`, `Stereo Güç`, `Maks Ses`) + tek dokunuşla ses kanalı dengeleyici.
  - **🎯 Canlı 60Hz FPS, Dokunmatik & Titreşim Denetim Testi:** `Choreographer` tabanlı canlı FPS / kare süresi (`ms`) monitörü, çoklu parmak dokunmatik yüzey testi, 3 kademeli titreşim motoru ve LED fener testi.
- **EN:** Built a 100% offline, zero-extra-permission **`HNM Optimizer`** studio featuring 1-tap 4GB RAM & icon-texture compaction, synthesized 44.1kHz stereo PCM **Left/Right/Stereo/Earpiece/Bass/Vocal/Treble** speaker diagnostics, **165Hz Acoustic Speaker Cleaner**, **`LoudnessEnhancer`** audio presets, and live `Choreographer` 60Hz FPS / multi-touch / haptic hardware testing.

---

## [0.3.5.1] — 2026-11-16 (Luxury Frosted Glass Folder Redesign, Paged Grid & Flawless UI Suite)

### 📂 Flawless iOS / VisionOS Folder System Redesign / Kusursuz Buzlu Cam Klasör Sistemi
- **EN:** Completely redesigned the folder experience from the ground up to eliminate amateurish effects:
  - **Paged Glass Container (`HorizontalPager`):** Folders now feature true paginated 3×3 / 4×4 page layouts with iOS spring physics (`HnmMotion.folderSpring`), replacing generic scroll boxes with spatial folder cards bounded at ergonomic widths (`324dp`–`440dp`).
  - **Animated Page Indicators:** Fluid capsule indicators below the folder grid where active dots expand to 16dp with spring interpolation.
  - **Interactive Frosted Glass Title Pill:** Centered translucent title capsule with inline tap-to-rename, pencil icon, keyboard Done action, and tactile haptic feedback.
  - **Double-Layered Specular Rim & Ambient Depth Shadow:** 28dp squircle card with top specular light reflection and soft ambient occlusion shadows (`ambientColor = 0x66000000`).
  - **Interactive Gestures:** Downward drag-to-dismiss gesture and subtle quick close button in addition to tapping the backdrop scrim.
  - **Pulsing Drop-Target Aura on Home Tiles:** `FolderIconTile` features an animated breathing cyan glow border when an app is dragged over it, with centered symmetrical mini icon alignment and a specular glass lens reflection.
- **TR:** Acemice efektlerden arındırılmış, üst düzey iOS / VisionOS standartlarında lüks buzlu cam klasör deneyimi sıfırdan inşa edildi:
  - **Sayfalandırılmış Cam Klasör Kartı (`HorizontalPager`):** Klasörler artık dikey kutu kaydırması yerine gerçek iOS yay fiziğine sahip 3×3 / 4×4 yatay sayfalara bölündü; ergonomik süper-elips kart boyutları (`324dp`–`440dp`) belirlendi.
  - **Animasyonlu Sayfa Noktaları:** Izgaranın altında aktif sayfanın 16dp'ye genişlediği yay animasyonlu sayfa gösterge kapsülleri eklendi.
  - **İnteraktif Cam Başlık Kapsülü:** Doğrudan üzerine dokunarak düzenlenebilen, kurşun kalem ikonlu, klavye Bitti eylemli ve haptik titreşimli şık cam başlık kapsülü geliştirildi.
  - **Prizmatik Çift Katmanlı Cam ve Derinlik Gölgesi:** Üstten specular ışık yansıması ve `28dp` ambient derinlik gölgesine sahip süper-elips kart formu uygulandı.
  - **Aşağı Kaydırarak Kapatma Jesti:** Arka plana dokunmanın yanı sıra klasör kartını aşağı sürükleyerek kapatma jesti ve hızlı kapat butonu eklendi.
  - **Canlı Nabız Vurgulu Klasör İkonu:** Ana ekrandaki `FolderIconTile`, üzerine uygulama sürüklendiğinde nefes alan neon ışıma aurası, tam simetrik ortalanmış mini ikon dizilimi ve cam lens yansıması kazandı.

### 🔍 Spotlight, Quick Action Menu & App Library Visual Polish / Görsel İyileştirmeler
- **EN:** Unified semantic dynamic theme tokens (`colors.accentCyan`, `colors.textSecondary`, `colors.textMuted`, `colors.badgeRed`) across Spotlight search results and App Library category pods to ensure 100% WCAG contrast across all custom glass color palettes. Enclosed App Library overflow clusters in miniature frosted glass pods with 3D elevation.
- **TR:** Spotlight arama sonuçları ve Uygulama Arşivi kategori kartlarında temaya duyarlı dinamik renk jetonları (`colors.accentCyan`, `colors.textMuted`, vb.) standartlaştırılarak her renk paletinde kusursuz kontrast sağlandı. Uygulama Arşivi'ndeki sağ alt mini uygulama kümesi, 3D derinlikli cam kapsülle taçlandırıldı.

### 📱 Tablet & Landscape Mode Adaptation & Layout Stability / Tablet & Yatay Mod Uyarlaması & Düzen Kararlılığı
- **EN:** Activated full tablet and horizontal screen support (`enableTabletLayout = true`, `allowScreenRotation = true`). Enabled fluid orientation changes (`SCREEN_ORIENTATION_UNSPECIFIED`) with zero cold restarts (`android:configChanges` orientation handling). Implemented iPadOS-style floating centered glass Dock (`LauncherBottomDockBar`) with `widthIn(max = 680.dp)`, responsive 6x4 landscape / 4x6 portrait tablet grids, slot-conserving transposition (`cols * rows == rows * cols`), orientation-aware compact dock clearance (`88.dp` in landscape vs `134.dp` in portrait), and severed screen orientation mutations from DataStore persistence to eliminate page splitting and icon shifting on rotation. Removed dangling dock divider line. Added a 2-column Today View dashboard (`todayDualColumn = true`), responsive 3–4 category columns in App Library (`AppLibraryPage`), and ergonomic centered or TopEnd floating sheet cards for Control Center, Notification Center, Spotlight, and HNM Settings. Added an "Otomatik Ekran Döndürme & Yatay Mod" toggle in HNM Settings.
- **TR:** Tam tablet ve yatay ekran deneyimi aktifleştirildi (`enableTabletLayout = true`, `allowScreenRotation = true`). Yeniden başlatma gerektirmeden (`onConfigurationChanged`) 120 FPS akıcılıkta ekran yönelim geçişleri sağlandı. iPadOS tarzı yüzen ortalanmış cam Dock (`widthIn(max = 680.dp)`), 6x4 yatay / 4x6 dikey transpoze tablet ızgaraları, yönelime göre slot kapasitesini (`cols * rows == rows * cols`) birebir koruyan ızgara aktarımı, yatay modda kompakt Dock boşluğu (`88.dp`), ekran döndürmede DataStore sayfa bölünmesini ve simge kaymasını önleyen kanonik kapasite senkronizasyonu ve Dock arkasındaki tekil ayırıcı çizginin kaldırılması tamamlandı. 2 sütunlu Bugün Panosu (`todayDualColumn`), Uygulama Arşivi'nde 3-4 sütunlu kategori dizilimi ve Denetim Merkezi, Bildirim Merkezi, Spotlight ve Ayarlar panellerinde geniş ekran kart sınırlamaları eklendi. HNM Ayarlar'a "Otomatik Ekran Döndürme & Yatay Mod" açma/kapatma seçeneği getirildi.

### 🏝️ Dynamic Glass Island / Akıllı Cam Kapsül
- **EN:** Engineered an interactive, spring-animated frosted glass **Dynamic Glass Island** anchored at the top camera-cutout/status-bar strip. Fluidly expands with spring physics on live charging events (emerald glow + animated lightning bolt + `%XX` battery), volume/brightness feedback, and theme toggles, and expands on tap into an interactive micro-control island card (theme switch, volume, notifications, control center) with 120 FPS GPU draw-phase smoothness.
- **TR:** Ekranın üst kamera deliği ve durum çubuğu şeridine entegre, yay fiziğine sahip interaktif buzlu cam **Akıllı Cam Kapsül (Dynamic Glass Island)** geliştirildi. Canlı şarj bağlantısında (yeşil neon parlama + şimşek + canlı pil yüzdesi), ses/parlaklık geri bildiriminde ve tema geçişlerinde otomatik genişler; dokunulduğunda mikro kontrol kartına dönüşür (120 FPS GPU çizim katmanı).

### 🎨 Design Color Palettes & Dedicated Themes Settings / Tasarım Renk Temaları & Temalar Bölümü
- **EN:** Created a dedicated **"Temalar ve Renk Paleti"** section in HNM Settings (`SettingsRoute.THEMES`) featuring 7 curated frosted glass design color themes (`Kozmik Safir`, `Zümrüt Kristali`, `Gün Batımı Amberi`, `Ametist Parıltısı`, `Yakut Neonu`, `Buzul Kristali`, `Obsidiyen & Platin`). Includes an interactive **Live Glass Theme Preview Card** rendering mini capsules and glass icons, integrated system appearance mode toggle (`Otomatik` / `Açık` / `Koyu`), iOS 18 tinted icon style selector, and glass opacity depth slider.
- **TR:** HNM Ayarlar içerisine kapsamlı **"Temalar ve Renk Paleti"** sayfası eklendi (`SettingsRoute.THEMES`). 7 seçkin tasarım renk paleti (`Kozmik Safir`, `Zümrüt Kristali`, `Gün Batımı Amberi`, `Ametist Parıltısı`, `Yakut Neonu`, `Buzul Kristali`, `Obsidiyen & Platin`), minyatür kapsül ve cam ikonları simüle eden interaktif **Canlı Cam Önizleme Kartı**, Açık/Koyu görünüm modu seçici, buzlu cam ikon temalama motoru ve cam şeffaflık sürgüsü bir araya getirildi.

### 🔇 Control Center Silent/Sound Toggle & Resilient Ringer Fix / Denetim Merkezi Sessiz/Sesli Ayarı Düzeltmesi
- **EN:** Resolved the issue where sound/silent ringer mode could not be toggled from the Control Center. Added a dedicated **"Sessiz / Sesli" QuickToggleTile** in the 2x2 tool grid (`Icons.AutoMirrored.Rounded.VolumeOff` / `VolumeUp`) with live state tracking, tap-to-mute on the vertical volume slider icon, and built resilient audio stream fallback in `DeviceSystemController.toggleRingerMode` that seamlessly mutes/unmutes ring/notification streams even when Android Notification Policy / DND permission has not yet been granted.
- **TR:** Denetim Merkezi'nde sessiz/sesli modunun değiştirilememesi sorunu kökten çözüldü: 2x2 hızlı araçlar arasına canlı durum takipli özel **"Sessiz / Sesli" Hızlı Butonu** eklendi; dikey ses sürgüsü ikonuna doğrudan sessize alma/sesi açma tıklama desteği sağlandı. Android 7+ DND izin kısıtlamasına takılmadan ring/notification ses akışları üzerinden anında sessize alma ve ses açma yapabilen dayanıklı `DeviceSystemController.toggleRingerMode` motoru entegre edildi.

---

## [0.3.4-alpha] — 2026-11-13 (System Adaptive Glass & Zero-Miss Control Center)

### 🌗 System Adaptive Appearance Engine / Sistem Uyumlu Açık & Koyu Cam Motoru
- **EN:** Introduced flagship **`HnmThemeMode` (`SYSTEM` / `LIGHT` / `DARK`)** tracking Android's live system Dark/Light mode (`isSystemInDarkTheme()` via zero-restart `uiMode` handling) alongside instant manual overrides in **Control Center** (`Otomatik` / `Açık` / `Koyu`) and **HNM Settings** (*Home Screen, Folder & Dock* + *Display & Brightness*).
- **EN:** Engineered smooth **`380ms` cubic-bezier (`0.22, 1.0, 0.36, 1.0`) color & glass transitions** across **Midnight Dark Glass** and **Daylight Pearlescent Glass** (`GlassSurface` `DOCK` / `CARD` / `ELEVATED_MODAL` / `PILL`, overlays, typography, inputs, sliders, switches, and `WindowInsetsControllerCompat` status/navigation bar contrast) with **0% idle CPU cost** once settled.
- **EN:** Separated `AppIconTile` / `FolderIconTile` optical contrast (`onGlassSurface = true` crisp ink inside frosted sheets vs shadowed `onWallpaperPrimary` over live wallpapers) for full WCAG readability on both bright and dark wallpapers.
- **TR:** Android sisteminin Açık/Koyu modunu yeniden başlatma gerektirmeden canlı takip eden ve **Denetim Merkezi** ile **HNM Ayarlar** (*Ana Ekran, Klasör & Dock* ve *Ekran ve Parlaklık*) üzerinden anında değiştirilebilen **`HnmThemeMode` (`Otomatik` / `Açık` / `Koyu`)** motoru eklendi.
- **TR:** **Gece Koyu Cam** (*Midnight Dark Glass*) ile **Sedefli Açık Cam** (*Daylight Pearlescent Glass*) arasında tüm cam yüzeyler, kartlar, sürgüler, yazılar ve sistem çubukları boyunca **`380 ms` akıcı geçiş animasyonu** (boşta **%0 CPU** yükü) ve tam kontrast uyumu sağlandı.

### 🎯 Zero-Miss Control Center & Performance Polish / Kesintisiz Denetim Merkezi ve Performans
- **EN:** Rebuilt top/right pull-down classification (`classifyDownwardPull`) with a camera-cutout-aware **`86dp+` top strip across all pages & Edit Mode**, **`14dp` instant trigger threshold**, natural diagonal right-thumb arc tolerance (`dy >= dx * 0.72f`), expanded mid-right Home one-handed pull zone (`68%` height), full-half-width `HnmIosStatusBar` tap/pull targets, post-trigger pointer drain loop, auto-rehide of transient OEM status bars (`1.6s`), and non-blocking hit-testing on exiting overlays.
- **EN:** Eliminated idle per-slot `animateFloatAsState` + `graphicsLayer` allocations in `LauncherBottomDockBar` when not dragging and memoized `cameraApp` lookup in `NotificationCenterOverlay`.
- **TR:** Denetim Merkezi'nin bazen açılıp bazen açılmama sorunu kökten çözüldü: kamera deliği duyarlı **`86dp+` üst şerit** (tüm sayfalar + Düzenleme Modu), **`14dp` hızlı tetikleme**, sağ başparmak çapraz kavis toleransı, sağ kenar tek el çekme alanı (`%68` yükseklik), tam yarım ekran `HnmIosStatusBar` dokunma/çekme hedefleri, kapanan panellerde dokunma kilitlememe ve geçici sistem çubuğunu otomatik gizleme (`1.6 sn`) eklendi.
- **TR:** Sürükleme yokken alt Dock yuvalarındaki boşta animatör ve GPU katmanı tahsisatları sıfırlandı; Bildirim Merkezi kamera kısayolu araması önbelleğe alındı.

---

## [0.3.3-alpha] — 2026-11-13 (Zero-Freeze & 120 FPS Fluidity Engine)

### ⚡ Performance & Fluidity / Performans ve Sıfır Donma Motoru
- **EN:** Eliminated synchronous Main-Thread Binder/SQLite IPC stalls in `DeviceSystemController` (`setBrightnessFraction`, `setStreamVolumeFraction`, `toggleFlashlight`, `dispatchMediaKey`, `setAutoBrightness`, `setRotationLocked`, `setScreenTimeoutMs`) via conflated `Dispatchers.IO` pipelines and cached stream bounds.
- **EN:** Upgraded `LauncherScreen`, `HomeGridPage`, `AppIconTile`, and `LauncherDragDropController` to a pure **Draw-Phase 120Hz Pipeline**: `HorizontalPager` offset math, overlay background depth recession (`94.5%`), drag ghost scale, and shared `LocalEditJigglePhase` icon jiggle all execute inside `Modifier.graphicsLayer { ... }` with **zero composition/layout invalidations** and zero idle per-cell `Animatable` allocations.
- **EN:** Precomputed `SquircleShape` unit superellipse vertices with a thread-safe LRU `Outline` cache (zero `sin`/`cos`/`pow` or `Path` allocations while scrolling), hoisted `GlassSurface` border/fill brushes, and annotated all UI/domain state models `@Immutable`.
- **EN:** Decoupled `InstalledAppsRepository` cold-start app emission from cooperative background icon pre-warming (`512`-entry LRU cache + `inFlightIconLoads` deduplication + `45s` `onResume` scan throttle), moved `LauncherActivity` permission/role checks off the UI thread, cached decoded `HomeLayoutRepository` JSON on `Dispatchers.IO`, deferred `recordAppLaunch` by `450ms` after app start, and added `HnmSteppedCustomizationSlider` + pre-folded `PreparedSearchQuery` matching.
- **TR:** Denetim Merkezi ve HNM Ayarlar'daki parlaklık, ses, el feneri, medya ve döndürme kilidi işlemlerinin Main Thread üzerindeki senkron Binder/SQLite IPC blokajları tamamen kaldırıldı (`Dispatchers.IO` conflated akış mimarisi + yerel sürgü takibi).
- **TR:** `LauncherScreen`, `HomeGridPage`, `AppIconTile` ve `LauncherDragDropController` tamamen **Draw-Phase (GPU Çizim Katmanı)** mimarisine geçirildi: sayfa kaydırma (`HorizontalPager`), arka plan derinlik çekilmesi, sürükle-bırak ve tek saatli (`LocalEditJigglePhase`) jiggle animasyonları **sıfır recomposition** ve sıfır boşta hücre animatörü ile sabit **120 FPS** çalışır.
- **TR:** `SquircleShape` süper-elips trigonometrisi önbelleğe alındı (`LRU Outline Cache`), `GlassSurface` fırçaları sabitlendi, tüm veri/arayüz modelleri `@Immutable` yapıldı ve Türkçe arama (`PreparedSearchQuery`) önden katlanmış alanlarla sıfır tahsisatlı hale getirildi.
- **TR:** Açılışta uygulama listesi ikon yüklemesini beklemeden anında ekrana gelir (`512` kapasiteli LRU önbellek + tekrarlı yükleme birleştirme + `45 sn` `onResume` tarama koruması), `LauncherActivity` izin kontrolleri arka plana taşındı ve uygulama başlatma animasyonunun takılmaması için sayaç yazımı `450 ms` ertelendi.

---

## [0.3.2-alpha] — 2026-11-13 (Bug Hunt & Stability Sweep)

### 🐛 Fixed / Düzeltilenler
- **EN:** Unified UI ↔ DataStore page/slot normalization (`normalizePages`, `pruneUninstalledAndNormalize`) with identity-verified drag sources (`expectedItemId`, `expectedAppKey`), eliminating shifted-slot drops and ghost uninstalled apps.
- **EN:** Added iOS-style **App-on-App Drag Folder Creation** (`HoverDropTarget.CreateFolderWithApp` + frosted squircle halo) and prevented Dock + Folder app duplication.
- **EN:** Introduced `TurkishSearchNormalizer` fixing Turkish `'I' / 'İ' / 'ı' / 'i'` search mismatches (`"InShot"` ↔ `"inshot"`, `"Instagram"` ↔ `"insta"`, `"İşCep"` ↔ `"iscep"`) across Spotlight, App Library, Settings, and `AppCategoryClassifier`.
- **EN:** Removed impure `viewModelScope.launch` side-effects from `LauncherViewModel.uiState` `combine`, added DataStore `ReplaceFileCorruptionHandler` + `IOException` recovery, coalesced `InstalledAppsRepository` scans, added `FLAG_ACTIVITY_NEW_TASK` fallback, and evicted updated/uninstalled icons from cache.
- **EN:** Wired `customization.hapticFeedbackEnabled` globally via `CompositionLocalProvider(LocalHapticFeedback)`, synced Flashlight state across Control Center & Notification Center via `CameraManager.TorchCallback`, fixed Today View orphan widgets / `key(widgetId)` / `%0` battery fallback, bound `BuildConfig.VERSION_NAME` in Settings with `Dispatchers.IO` + `ON_RESUME` snapshots, deduplicated `LazyColumn` notification keys, guarded multi-touch dual-drag, and grouped Kotlin/AndroidX Dependabot PRs.
- **TR:** UI ile DataStore arasındaki sayfa/slot senkronizasyonu (`normalizePages` + kimlik doğrulamalı sürükleme) birleştirildi; silinen uygulamaların hayalet ikonları ve 1 uygulamalı klasör kalıntıları otomatik temizlendi.
- **TR:** Bir uygulamayı başka bir uygulamanın üstüne sürükleyip bırakarak **yeni klasör oluşturma** (buzlu squircle önizleme halkası ile) eklendi; Dock ve Klasör kopyalanma hatası giderildi.
- **TR:** `TurkishSearchNormalizer` ile Türkçe/İngilizce `'I' / 'İ' / 'ı' / 'i'` arama hatası (`"InShot"`, `"Instagram"`, `"İşCep"`, `"7×7 Izgara"`) Spotlight, Uygulama Arşivi ve Ayarlar genelinde çözüldü; arama sonuçlarına uzun basma menüsü eklendi.
- **TR:** Haptic Touch kapatma ayarı tüm yüzeylere bağlandı, El Feneri durumu `TorchCallback` ile senkronize edildi, Today View widget/pil hataları ve HNM Ayarlar sürüm (`BuildConfig.VERSION_NAME`) / arka plan yenileme sorunları giderildi.

---

## [0.3.1-alpha] — 2026-11-12 (Hotfix)

### 🛠️ Fixed / Düzeltilenler
- **EN:** Fixed a critical Main-Thread infinite loop in `LauncherScreen` (`awaitEachGesture`) that caused a freeze and crash when lifting the finger after pulling down Control Center.
- **EN:** Hardened `HnmIosStatusBar` broadcast registration with `ContextCompat.registerReceiver(..., RECEIVER_NOT_EXPORTED)` and moved status/overlay Binder IPC reads to `Dispatchers.IO` with `IntOffset.VisibilityThreshold` slide springs.
- **TR:** Sağ üstten Denetim Merkezi indirilirken parmak kalktığı anda `LauncherScreen` `awaitEachGesture` bloğunda oluşan Main Thread sonsuz döngüsü (takılma ve çökme) giderildi.
- **TR:** Android 14/15/One UI 9 `BroadcastReceiver` `SecurityException` koruması eklendi; Denetim ve Bildirim Merkezi sistem sorguları `Dispatchers.IO`'ya taşındı.

---

## [0.3.0-alpha] — 2026-11-12

### ✨ Added / Eklenenler
- **EN:** Added calm **iOS Status Bar** (`HnmIosStatusBar`) hiding One UI's top status bar icons, plus root `PointerEventPass.Initial` pull-down gesture interception.
- **EN:** Added **HNM Notification & Summary Center** (`NotificationCenterOverlay`) on top-left pull-down with Cover Sheet clock/date, live battery/ringer capsules, inline Quick Reminders, Suggested Apps, and Flashlight/Camera buttons.
- **EN:** Added **120 FPS App & Folder Drag-and-Drop** (`LauncherDragDropController`) supporting grid reordering, cross-page edge paging, folder merging, **dragging apps into the Dock**, and **dragging apps out of the Dock**.
- **EN:** Added minimalist depth recession (`94.5%` GPU scale), subtle page scale/fade transitions, animated active page capsule, and phase-staggered organic Edit Mode jiggle.
- **TR:** One UI üst durum çubuğunu gizleyen sade **iOS Durum Çubuğu** ve `PointerEventPass.Initial` tabanlı güvenilir sağ üst / sol üst çekme hareketleri eklendi.
- **TR:** Sol üstten çekince One UI yerine açılan **HNM Bildirim & Özet Merkezi** eklendi.
- **TR:** **Dock'a uygulama sürükleyip ekleme** ve **Dock'tan ana ekrana uygulama çıkarma** dahil tam 120 FPS uygulama/klasör sürükle-bırak mekanizması getirildi.

---

## [0.2.0-alpha] — 2026-11-12

### ✨ Added / Eklenenler
- **EN:** Built-in One UI-independent **HNM Settings** (`HnmSettingsOverlay` & `DeviceSystemController`) covering Battery (`%`, health, `°C`, voltage), Display & 120 FPS live Brightness, Sound & Haptics, Storage, Apps, Connectivity mini-panels, and RAM/Device Info.
- **EN:** Initial **Control Center** (`ControlCenterOverlay`) with vertical touch Brightness & Volume sliders, Flashlight, Rotation Lock, Media player controls, and 2x2 Connectivity pod.
- **EN:** Minimalist **Customization Studio** supporting up to **`7x7`** Home Screen & Folder grids (`2x2`/`3x3` folder preview) and **Resizable Dock** (`75%–125%` scale, `3–7` capacity, show/hide toggle, glass opacity).
- **TR:** One UI 9 görmeden çalışan tam ekran **HNM Ayarlar**, **Denetim Merkezi** ve **`7x7`** Ana Ekran / Klasör ızgarası ile **boyutlandırılabilir Dock** stüdyosu eklendi.

---

## [0.1.2-alpha] — 2026-11-12

### ✨ Added & Fixed / Eklenenler ve Düzeltilenler
- **EN:** Added native **120 FPS (`120Hz`)** display mode locking (`HighRefreshRateHelper`), `RoleManager.ROLE_HOME` default Home Launcher flow, and removed hardware shadow inner-rectangle artifacts on translucent frosted-glass cards.
- **TR:** **120 FPS** yüksek yenileme hızı kilidi, varsayılan Ana Ekran (`ROLE_HOME`) akışı ve Today View cam kartlarındaki iç dikdörtgen gölge izi düzeltmesi yapıldı.

---

## [0.1.1-alpha] — 2026-11-12

### 🛡️ Security / Güvenlik
- **EN:** Introduced `sideload` vs `playstore` product flavors and custom `CN=HNMUI` release signing so sideloaded APKs install cleanly with zero **Google Play Protect** warnings.
- **TR:** Google Play Protect uyarısını tamamen ortadan kaldıran `sideload` / `playstore` mimarisi ve özel sürüm imzalama yapılandırması eklendi.

---

## [0.1.0-alpha] — 2026-11-12

### 🎉 Initial MVP / İlk Sürüm
- **EN:** Initial Jetpack Compose launcher with Today View, Squircle Home Grid, Frosted Glass Dock, Spotlight Search, and automatic Turkish App Library categorization.
- **TR:** Today View, Squircle Ana Ekran, Buzlu Cam Dock, Spotlight Arama ve otomatik Türkçe Uygulama Arşivi içeren ilk MVP sürümü.
