package com.hnmlabs.hnmui.core.system

import android.app.ActivityManager
import android.content.Context
import android.os.Build
import com.hnmlabs.hnmui.model.HnmPerformanceProfile
import java.util.Locale
import kotlin.math.roundToInt

/**
 * 60Hz panelli ve 4GB RAM'li cihazlar (özellikle Xiaomi Redmi Note 10 M2101K7AG / mojito / sunny)
 * başta olmak üzere donanım kapasitesini analiz ederek HNMUI'nin bellek, doku önbelleği ve
 * GPU çizim bütçesini otomatik kalibre eden danışman.
 */
object DevicePerformanceAdvisor {

    private const val BYTES_PER_GB = 1024f * 1024f * 1024f
    private const val FOUR_GB_USERSPACE_CEILING_GB = 4.65f

    private val REDMI_NOTE_10_60HZ_MODELS = setOf(
        "m2101k7ag",
        "m2101k7ai",
        "m2101k7bg",
        "m2101k7bi"
    )

    private val REDMI_NOTE_10_60HZ_CODENAMES = setOf(
        "mojito",
        "sunny"
    )

    fun isRedmiNote10Hardware(
        model: String = Build.MODEL.orEmpty(),
        device: String = Build.DEVICE.orEmpty()
    ): Boolean {
        val normModel = model.trim().lowercase(Locale.ROOT)
        val normDevice = device.trim().lowercase(Locale.ROOT)
        if (normModel in REDMI_NOTE_10_60HZ_MODELS) return true
        if (normDevice in REDMI_NOTE_10_60HZ_CODENAMES) return true
        return normModel.contains("m2101k7") ||
            (normModel.contains("redmi note 10") && !normModel.contains("pro"))
    }

    fun isFourGbOrLowRamTier(
        totalRamGb: Float,
        isSystemLowRam: Boolean = false
    ): Boolean {
        if (isSystemLowRam) return true
        return totalRamGb > 0.1f && totalRamGb <= FOUR_GB_USERSPACE_CEILING_GB
    }

    fun shouldUseMinimal60HzEngine(
        profile: HnmPerformanceProfile,
        totalRamGb: Float,
        refreshRateHz: Int,
        isSystemLowRam: Boolean = false,
        model: String = Build.MODEL.orEmpty(),
        device: String = Build.DEVICE.orEmpty()
    ): Boolean = when (profile) {
        HnmPerformanceProfile.MINIMAL_60HZ -> true
        HnmPerformanceProfile.RICH_GLASS -> false
        HnmPerformanceProfile.AUTO -> {
            isRedmiNote10Hardware(model = model, device = device) ||
                isFourGbOrLowRamTier(totalRamGb = totalRamGb, isSystemLowRam = isSystemLowRam) ||
                refreshRateHz <= 62
        }
    }

    fun recommendedIconBitmapPx(
        isLowRamTier: Boolean,
        densityDpi: Int
    ): Int {
        val safeDpi = densityDpi.coerceIn(160, 640)
        return if (isLowRamTier) {
            // 440 dpi (Redmi Note 10 FHD+) -> 123px: 168px'e kıyasla %46.4 daha az RAM tüketimi
            (safeDpi * 0.28f).roundToInt().coerceIn(104, 128)
        } else {
            168
        }
    }

    fun recommendedIconCacheMaxKb(
        totalRamGb: Float,
        isLowRamTier: Boolean
    ): Int {
        return when {
            isLowRamTier -> 8 * 1024 // 8 MB üst sınır (~135 sıkıştırılmış ikon)
            totalRamGb in 0.1f..6.5f -> 16 * 1024 // 16 MB
            else -> 28 * 1024 // 28 MB
        }
    }

    data class HardwareMemoryProfile(
        val totalRamGb: Float,
        val isSystemLowRam: Boolean,
        val isFourGbOrLowTier: Boolean,
        val isRedmiNote10: Boolean,
        val iconBitmapPx: Int,
        val iconCacheMaxKb: Int
    )

    fun inspectHardwareMemory(context: Context): HardwareMemoryProfile {
        val am = runCatching { context.getSystemService(ActivityManager::class.java) }.getOrNull()
        val memInfo = ActivityManager.MemoryInfo()
        runCatching { am?.getMemoryInfo(memInfo) }
        val totalGb = if (memInfo.totalMem > 0L) memInfo.totalMem / BYTES_PER_GB else 4.0f
        val sysLowRam = runCatching { am?.isLowRamDevice == true }.getOrDefault(false)
        val redmi10 = isRedmiNote10Hardware()
        val lowTier = isFourGbOrLowRamTier(totalGb, sysLowRam) || redmi10
        val dpi = context.resources.displayMetrics.densityDpi

        return HardwareMemoryProfile(
            totalRamGb = totalGb,
            isSystemLowRam = sysLowRam,
            isFourGbOrLowTier = lowTier,
            isRedmiNote10 = redmi10,
            iconBitmapPx = recommendedIconBitmapPx(lowTier, dpi),
            iconCacheMaxKb = recommendedIconCacheMaxKb(totalGb, lowTier)
        )
    }
}
