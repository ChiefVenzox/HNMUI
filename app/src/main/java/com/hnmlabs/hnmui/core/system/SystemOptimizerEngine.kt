package com.hnmlabs.hnmui.core.system

import android.app.Activity
import android.app.ActivityManager
import android.content.Context
import android.os.Build
import android.os.Debug
import androidx.compose.runtime.Immutable
import com.hnmlabs.hnmui.HnmLauncherApp
import com.hnmlabs.hnmui.model.HnmPerformanceProfile
import com.hnmlabs.hnmui.ui.components.SquircleShape
import java.io.File
import kotlin.math.roundToInt

@Immutable
data class OptimizerTelemetrySnapshot(
    val deviceTitle: String,
    val isRedmiNote10: Boolean,
    val isFourGbOrLowRam: Boolean,
    val totalRamMb: Int,
    val usedRamMb: Int,
    val freeRamMb: Int,
    val ramUsedPercent: Int,
    val lowMemoryThresholdMb: Int,
    val isSystemUnderMemoryPressure: Boolean,
    val launcherJvmUsedMb: Float,
    val launcherNativeMb: Float,
    val cachedIconCount: Int,
    val cachedIconKb: Int,
    val refreshRateHz: Int,
    val frameBudgetMs: Float,
    val isMinimal60HzActive: Boolean,
    val batteryPercent: Int,
    val batteryTempCelsius: Float,
    val healthScore: Int,
    val recommendations: List<String>
)

@Immutable
data class SystemOptimizationResult(
    val evictedIconsCount: Int,
    val freedLauncherKb: Int,
    val clearedTempFilesKb: Int,
    val healthScoreAfter: Int,
    val summaryTr: String
)

/**
 * Cihazın (özellikle 4GB RAM ve 60Hz ekranlı Xiaomi Redmi Note 10 M2101K7AG) anlık bellek,
 * ikon doku önbelleği, termal durum ve kare bütçesini ölçen; tek dokunuşla gerçek bellek
 * sıkıştırması, önbellek temizliği ve 60Hz pencere kalibrasyonu gerçekleştiren motor.
 */
object SystemOptimizerEngine {

    private const val BYTES_PER_MB = 1024L * 1024L

    fun readTelemetry(
        context: Context,
        refreshRateHz: Int,
        activeProfile: HnmPerformanceProfile
    ): OptimizerTelemetrySnapshot {
        val appCtx = context.applicationContext
        val hnmApp = appCtx as? HnmLauncherApp

        val am = runCatching { appCtx.getSystemService(ActivityManager::class.java) }.getOrNull()
        val memInfo = ActivityManager.MemoryInfo()
        runCatching { am?.getMemoryInfo(memInfo) }

        val totalMb = ((memInfo.totalMem.coerceAtLeast(1L)) / BYTES_PER_MB).toInt().coerceAtLeast(1024)
        val freeMb = ((memInfo.availMem.coerceAtLeast(0L)) / BYTES_PER_MB).toInt()
        val usedMb = (totalMb - freeMb).coerceAtLeast(0)
        val ramPct = ((usedMb * 100f) / totalMb.toFloat()).roundToInt().coerceIn(0, 100)
        val thresholdMb = (memInfo.threshold / BYTES_PER_MB).toInt().coerceAtLeast(128)
        val sysLowRam = runCatching { am?.isLowRamDevice == true }.getOrDefault(false)

        val totalGb = totalMb / 1024f
        val redmi10 = DevicePerformanceAdvisor.isRedmiNote10Hardware()
        val is4Gb = DevicePerformanceAdvisor.isFourGbOrLowRamTier(totalGb, sysLowRam) || redmi10

        val isMinimalActive = DevicePerformanceAdvisor.shouldUseMinimal60HzEngine(
            profile = activeProfile,
            totalRamGb = totalGb,
            refreshRateHz = refreshRateHz,
            isSystemLowRam = sysLowRam
        )

        val runtime = Runtime.getRuntime()
        val jvmUsedMb = ((runtime.totalMemory() - runtime.freeMemory()).coerceAtLeast(0L)) / (1024f * 1024f)
        val nativeMb = runCatching {
            Debug.getNativeHeapAllocatedSize().coerceAtLeast(0L) / (1024f * 1024f)
        }.getOrDefault(0f)

        val (iconCount, iconKb) = if (hnmApp != null) {
            runCatching { hnmApp.installedAppsRepository.getIconCacheStats() }.getOrDefault(0 to 0)
        } else {
            0 to 0
        }

        val battery = DeviceSystemController.readBatterySnapshot(appCtx)
        val hz = refreshRateHz.coerceAtLeast(60)
        val budgetMs = HighRefreshRateHelper.frameBudgetMillis(hz)

        val manufacturer = Build.MANUFACTURER.replaceFirstChar { it.uppercase() }
        val deviceTitle = if (redmi10) {
            "Redmi Note 10 (${Build.MODEL}) • 60Hz AMOLED"
        } else {
            "$manufacturer ${Build.MODEL} • ${hz}Hz"
        }

        val score = computeHealthScore(
            ramUsedPercent = ramPct,
            isSystemLowMemory = memInfo.lowMemory,
            isFourGbTier = is4Gb,
            isMinimal60HzActive = isMinimalActive,
            cachedIconKb = iconKb,
            tempCelsius = battery.temperatureCelsius
        )

        val tips = ArrayList<String>(4)
        if (is4Gb && !isMinimalActive) {
            tips += "4 GB RAM donanım algılandı: Takılmaları sıfırlamak için '4GB Minimal & 60Hz Akıcı' profili önerilir."
        }
        if (iconKb > 3_200) {
            tips += "İkon doku önbelleğinde ${(iconKb / 1024f * 10f).roundToInt() / 10f} MB arka plan dokusu tek dokunuşla sıkıştırılabilir."
        }
        if (ramPct >= 82 || memInfo.lowMemory) {
            tips += "Sistem RAM doluluğu %$ramPct düzeyinde; arka plan bellek tahliyesi arayüzü rahatlatacaktır."
        }
        if (battery.temperatureCelsius >= 39.5f) {
            tips += "Cihaz sıcaklığı ${battery.temperatureCelsius}°C; AMOLED Saf Siyah mod pil ve ısınmayı düşürür."
        }
        if (tips.isEmpty()) {
            tips += "${hz} Hz (${String.format(java.util.Locale.US, "%.1f", budgetMs)} ms kare bütçesi) ve bellek ayak izi optimum seviyede."
        }

        return OptimizerTelemetrySnapshot(
            deviceTitle = deviceTitle,
            isRedmiNote10 = redmi10,
            isFourGbOrLowRam = is4Gb,
            totalRamMb = totalMb,
            usedRamMb = usedMb,
            freeRamMb = freeMb,
            ramUsedPercent = ramPct,
            lowMemoryThresholdMb = thresholdMb,
            isSystemUnderMemoryPressure = memInfo.lowMemory || freeMb <= thresholdMb + 120,
            launcherJvmUsedMb = jvmUsedMb,
            launcherNativeMb = nativeMb,
            cachedIconCount = iconCount,
            cachedIconKb = iconKb,
            refreshRateHz = hz,
            frameBudgetMs = budgetMs,
            isMinimal60HzActive = isMinimalActive,
            batteryPercent = battery.levelPercent,
            batteryTempCelsius = battery.temperatureCelsius,
            healthScore = score,
            recommendations = tips
        )
    }

    internal fun computeHealthScore(
        ramUsedPercent: Int,
        isSystemLowMemory: Boolean,
        isFourGbTier: Boolean,
        isMinimal60HzActive: Boolean,
        cachedIconKb: Int,
        tempCelsius: Float
    ): Int {
        var score = 100
        if (ramUsedPercent > 75) {
            score -= ((ramUsedPercent - 75) * 0.7f).roundToInt()
        }
        if (isSystemLowMemory) {
            score -= 12
        }
        if (isFourGbTier && !isMinimal60HzActive) {
            score -= 10
        }
        if (cachedIconKb > 4_096) {
            score -= ((cachedIconKb - 4_096) / 1_024).coerceIn(1, 10)
        }
        if (tempCelsius > 39.0f) {
            score -= ((tempCelsius - 39.0f) * 2.0f).roundToInt().coerceIn(1, 12)
        }
        return score.coerceIn(42, 100)
    }

    fun runSmartOptimization(
        context: Context,
        activity: Activity?,
        refreshRateHz: Int,
        activeProfile: HnmPerformanceProfile
    ): SystemOptimizationResult {
        val appCtx = context.applicationContext
        val hnmApp = appCtx as? HnmLauncherApp

        val runtime = Runtime.getRuntime()
        val jvmBeforeKb = ((runtime.totalMemory() - runtime.freeMemory()).coerceAtLeast(0L) / 1024L).toInt()

        // 1) Ana ekran + Dock dışındaki tüm arka plan ikon dokularını tahliye et
        val (evictedIcons, freedIconKb) = if (hnmApp != null) {
            runCatching { hnmApp.installedAppsRepository.trimToActiveKeys() }.getOrDefault(0 to 0)
        } else {
            0 to 0
        }

        // 2) Squircle yol (Path/Outline) önbelleğini tazele
        SquircleShape.clearAllCaches()

        // 3) Geçici uygulama önbellek dizinini (cacheDir) güvenli temizle
        val clearedDiskKb = runCatching {
            cleanDirectoryFilesKb(appCtx.cacheDir)
        }.getOrDefault(0)

        // 4) 60Hz / ekran yenileme hızı pencere kalibrasyonu
        if (activity != null) {
            runCatching {
                HighRefreshRateHelper.enableMaxRefreshRate(
                    activity = activity,
                    minimal60HzOptimization = true
                )
            }
        }

        // 5) Serbest bırakılan Bitmap ve Path referanslarının toplanmasını hızlandır
        runCatching { runtime.gc() }

        val jvmAfterKb = ((runtime.totalMemory() - runtime.freeMemory()).coerceAtLeast(0L) / 1024L).toInt()
        val jvmDeltaKb = (jvmBeforeKb - jvmAfterKb).coerceAtLeast(0)
        val totalFreedKb = (freedIconKb + jvmDeltaKb).coerceAtLeast(freedIconKb)

        val afterSnap = readTelemetry(
            context = appCtx,
            refreshRateHz = refreshRateHz,
            activeProfile = activeProfile
        )

        val freedLabel = if (totalFreedKb >= 1024) {
            String.format(java.util.Locale.US, "%.1f MB", totalFreedKb / 1024f)
        } else if (totalFreedKb > 0) {
            "$totalFreedKb KB"
        } else {
            "Optimum"
        }

        val summary = buildString {
            append("Bellek & 60Hz optimize edildi")
            if (evictedIcons > 0) {
                append(" • $evictedIcons arka plan ikonu sıkıştırıldı ($freedLabel)")
            } else if (totalFreedKb > 0) {
                append(" • $freedLabel RAM serbest bırakıldı")
            } else {
                append(" • Arayüz belleği zaten en hafif düzeyde")
            }
        }

        return SystemOptimizationResult(
            evictedIconsCount = evictedIcons,
            freedLauncherKb = totalFreedKb,
            clearedTempFilesKb = clearedDiskKb,
            healthScoreAfter = afterSnap.healthScore,
            summaryTr = summary
        )
    }

    private fun cleanDirectoryFilesKb(dir: File?): Int {
        if (dir == null || !dir.exists() || !dir.isDirectory) return 0
        var freedBytes = 0L
        dir.listFiles()?.forEach { child ->
            // DataStore veya kritik dizinlere asla dokunma (zaten filesDir altındadır, yine de koru)
            if (child.name.contains("datastore", ignoreCase = true)) return@forEach
            if (child.isFile) {
                val len = child.length()
                if (runCatching { child.delete() }.getOrDefault(false)) {
                    freedBytes += len
                }
            }
        }
        return (freedBytes / 1024L).toInt().coerceAtLeast(0)
    }
}
