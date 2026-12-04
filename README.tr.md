<div align="center">

# HNMUI (Türkçe Dokümantasyon)

**iOS Sadeliği, Android Özgürlüğüyle Buluştu — Buzlu Cam Dokulu 120 FPS Ana Ekran**

[![Son Sürüm](https://img.shields.io/badge/s%C3%BCr%C3%BCm-v0.3.6-0A84FF?style=for-the-badge)](https://github.com/ChiefVenzox/HNMUI/raw/main/releases/HNMUI-latest.apk)
[![CI & Güvenlik](https://img.shields.io/github/actions/workflow/status/ChiefVenzox/HNMUI/android-ci.yml?branch=main&style=for-the-badge&label=CI%20%26%20G%C3%BCvenlik)](https://github.com/ChiefVenzox/HNMUI/actions)
[![Gizlilik](https://img.shields.io/badge/Gizlilik-S%C4%B1f%C4%B1r%20%C4%B0nternet-10B981?style=for-the-badge)](SECURITY.md#türkçe)
[![Lisans: MIT](https://img.shields.io/badge/Lisans-MIT-F59E0B?style=for-the-badge)](LICENSE)

[**🇬🇧 English (`README.md`)**](README.md) · [**📚 Wiki**](docs/wiki/Home.md) · [**🔒 Güvenlik (`SECURITY.md`)**](SECURITY.md#türkçe) · [**📋 Sürüm Geçmişi**](CHANGELOG.md) · [**🤝 Katkı Rehberi**](CONTRIBUTING.md#türkçe) · [**⬇️ Doğrudan APK İndir (`v0.3.6`)**](https://github.com/ChiefVenzox/HNMUI/raw/main/releases/HNMUI-latest.apk)

</div>

---

> [!TIP]
> ### 📦 Doğrudan APK İndir (`v0.3.6`)
> - **🚀 En Güncel Sürüm (Redmi Note 10 60Hz + 4GB RAM Minimal Motor & HNM Optimizer):** [**HNMUI-latest.apk İndir**](https://github.com/ChiefVenzox/HNMUI/raw/main/releases/HNMUI-latest.apk) *(3.1 MB, Play Protect Uyumlu)*
> - **🌐 Sürüm Sabit GitHub Raw Bağlantısı (`v0.3.6`):** `https://github.com/ChiefVenzox/HNMUI/raw/main/releases/HNMUI-v0.3.6.apk` ([**Tıkla & İndir**](https://github.com/ChiefVenzox/HNMUI/raw/main/releases/HNMUI-v0.3.6.apk))
> - **🔗 Her Zaman Güncel GitHub Raw Bağlantısı:** `https://github.com/ChiefVenzox/HNMUI/raw/main/releases/HNMUI-latest.apk`
> - **📁 Depo İçi Konum:** [`releases/HNMUI-latest.apk`](releases/HNMUI-latest.apk) · [`releases/HNMUI-v0.3.6.apk`](releases/HNMUI-v0.3.6.apk)

---

## Genel Bakış

**HNMUI**, **HNMLabs** tarafından geliştirilen; iOS işletim sisteminin dinginliğini, sistem uyumlu **Açık ve Koyu Buzlu Cam (*Adaptive Frosted Glass*)** dokusunu ve yay fiziğine (*spring physics*) dayalı 60Hz–120Hz animasyonlarını Android'in açık sistem gücüyle birleştiren saf, hızlı ve pil dostu bir **Android Ana Ekran (Home Launcher)** uygulamasıdır.

## ✨ Öne Çıkan Özellikler

- **4GB RAM Minimalist Motor & 60Hz Sıfır Donma Mimarisi (`Redmi Note 10 M2101K7AG` Uyumlu):** `DevicePerformanceAdvisor` ile ≤4.6GB RAM, 60Hz AMOLED paneller ve Redmi Note 10 ailesini otomatik tanır; tek geçişli **Minimal Mat Cam**, **Super AMOLED Saf Siyah (`#000000`)**, sıfır offscreen GPU katmanı (`beyondViewportPageCount = 0`), `8 MB` bayt-sınırlı yoğunluk uyumlu ikon önbelleği (`%46` daha düşük RAM) ve sistem `onTrimMemory` desteğiyle takılmasız akıcılık sunar.
- **Uygulama İçi "HNM Optimizer" & Stereo Hoparlör / Donanım Stüdyosu (`%100 Çevrimdışı`):** Tek dokunuşla arka plan doku/RAM sıkıştırması, **Sol/Sağ Stereo Hoparlör**, **İç Ahize**, **125 Hz Bas / 1 kHz Vokal / 6 kHz Tiz** ses testleri, **165 Hz Akustik Hoparlör Toz/Nem Temizleyici**, donanımsal `LoudnessEnhancer` ses güçlendirici ve canlı `Choreographer` **60Hz FPS / Çoklu Dokunuş / Titreşim** testlerini içerir.
- **Tablet & Yatay Ekran Uyarlaması:** Cihaz çevrildiğinde otomatik yatay moda geçiş, 6x4 ferah ızgara, iPadOS tarzı yüzen ortalanmış cam Dock barı, 2 sütunlu Bugün Panosu dashboard'u ve Uygulama Arşivi'nde 3-4 sütunlu kategori dizilimi.
- **Sistem Uyumlu Açık & Koyu Cam Motoru (`Otomatik` / `Açık` / `Koyu`):** Android sisteminin Koyu/Açık modunu yeniden başlatma gerektirmeden canlı takip eder; **Sedefli Açık Cam** ile **Gece Koyu Cam** arasında akıcı geçiş sunar ve Denetim Merkezi / HNM Ayarlar içinden tek dokunuşla değiştirilebilir.
- **Gerçek 60Hz–120Hz Akıcılık & Minimalist Animasyon Fiziği:** `HighRefreshRateHelper` ile ekran yenileme hızını kalibre eder; 60Hz panellerde kritik sönümlü (`dampingRatio = 1.0f`) kuyruksuz yay fiziği ve 90Hz/120Hz/144Hz panellerde tam yenileme kilidi sunar.
- **Merkez Kamera Deliği Korumalı iOS Durum Çubuğu + Denetim & Bildirim Merkezi:** Ana ekranda sistem üst çubuğunu gizleyerek punch-hole uyumlu iOS durum çubuğunu sunar; sağ üstten çekince **Denetim Merkezi**, sol üstten çekince **HNM Bildirim & Özet Merkezi** iner.
- **Sürükle-Bırak (Izgara + Klasör + Dock'a Sürükle / Dock'tan Çıkar):** Uygulamaları sayfalar arasında sürükleyebilir, klasöre bırakabilir, **Dock'a sürükleyip ekleyebilir** ve **Dock'tan sürükleyip ana ekrana çıkarabilirsiniz**.
- **Dahili "HNM Ayarlar" & `7×7` Özelleştirme Stüdyosu:** Pil sağlığı/sıcaklığı, parlaklık, görünüm modu, ses, depolama, RAM ve `4×4`–`7×7` ızgara/klasör ile Dock boyutu (`%75–%125`) ayarlarını sunar.

## 📦 İndirme ve Kurulum

Play Protect uyumlu, optimize edilmiş en güncel APK dosyasını doğrudan indirebilirsiniz:
- **[En Güncel APK (GitHub Raw): `HNMUI-latest.apk`](https://github.com/ChiefVenzox/HNMUI/raw/main/releases/HNMUI-latest.apk)**
- **[Sürüm Sabit APK (`v0.3.6`): `HNMUI-v0.3.6.apk`](https://github.com/ChiefVenzox/HNMUI/raw/main/releases/HNMUI-v0.3.6.apk)**
- **[Doğrudan Depodan İndir: `releases/HNMUI-latest.apk`](releases/HNMUI-latest.apk)**
- Kurulumdan sonra ana ekranın üstündeki **"Ayarla"** çubuğuna dokunarak varsayılan ana ekran uygulaması olarak **HNMUI**'yi seçebilirsiniz.

## 🏗️ Proje Yapısı ve Dağıtım Profilleri

| Dağıtım Profili (`Flavor`) | Amaç | İzinler |
| :--- | :--- | :--- |
| **`sideload`** *(varsayılan)* | Google Play Protect gelişmiş koruma uyumlu doğrudan APK kurulumu | `VIBRATE`, `EXPAND_STATUS_BAR`, `ACCESS_NETWORK_STATE`, `WRITE_SETTINGS` + `<queries>` |
| **`playstore`** | Canlı okunmamış bildirim sayacı destekli Google Play mağaza sürümü | Ek olarak `HnmNotificationListenerService` |

## 🛠️ Derleme ve Test

```bash
# Play Protect uyumlu Sideload Release APK derleme
./gradlew assembleSideloadRelease

# Play Store Debug APK derleme
./gradlew assemblePlaystoreDebug

# Birim testlerini çalıştırma
./gradlew testSideloadDebugUnitTest
```
