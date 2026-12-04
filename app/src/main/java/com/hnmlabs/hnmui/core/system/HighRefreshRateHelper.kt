package com.hnmlabs.hnmui.core.system

import android.app.Activity
import android.os.Build
import android.view.Display
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Cihaz ekranının desteklediği en kararlı yenileme hızını (60Hz sabit AMOLED panellerde sıfır
 * gereksiz pencere traversali ile 16.67ms kilitli kare temposu; 90Hz/120Hz/144Hz panellerde
 * maksimum yenileme hızı) talep eder ve Android 15 güç kısıtlamalarını dengeler.
 */
object HighRefreshRateHelper {

    fun frameBudgetMillis(refreshRateHz: Int): Float {
        return 1000f / refreshRateHz.coerceAtLeast(60).toFloat()
    }

    fun enableMaxRefreshRate(
        activity: Activity,
        minimal60HzOptimization: Boolean = false
    ): Int {
        val window = activity.window ?: return 60

        // Android 15+ (API 35): Adaptif güç kısıtlamasını kapat, dokunma ivmesini aç
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.VANILLA_ICE_CREAM) {
            runCatching {
                window.isFrameRatePowerSavingsBalanced = false
                window.frameRateBoostOnTouchEnabled = true
            }
        }

        val display: Display? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            runCatching { activity.display }.getOrNull()
        } else {
            @Suppress("DEPRECATION")
            activity.windowManager.defaultDisplay
        }

        val supportedModes = display?.supportedModes.orEmpty()
        if (supportedModes.isEmpty()) return 60

        val currentMode = display?.mode
        val sameResModes = if (currentMode != null) {
            supportedModes.filter {
                it.physicalWidth == currentMode.physicalWidth &&
                    it.physicalHeight == currentMode.physicalHeight
            }
        } else {
            emptyList()
        }

        val candidateModes = sameResModes.ifEmpty { supportedModes.toList() }
        val bestMode = candidateModes.maxWithOrNull(
            compareBy<Display.Mode> { it.refreshRate }
                .thenBy { it.physicalWidth * it.physicalHeight }
        ) ?: return 60

        val resolvedHz = bestMode.refreshRate.roundToInt().coerceAtLeast(60)
        val attrs = window.attributes
        var mutated = false

        // Tek modlu 60Hz panellerde (örn. Redmi Note 10 M2101K7AG) gereksiz window.attributes
        // ataması yaparak onResume esnasında pahalı ViewRootImpl relayout tetiklemeyi önle!
        if (candidateModes.size > 1) {
            val modeNeedsUpdate = attrs.preferredDisplayModeId != bestMode.modeId
            val rateNeedsUpdate = attrs.preferredRefreshRate > 0f &&
                abs(attrs.preferredRefreshRate - bestMode.refreshRate) > 0.5f
            if (modeNeedsUpdate || rateNeedsUpdate) {
                attrs.preferredDisplayModeId = bestMode.modeId
                attrs.preferredRefreshRate = bestMode.refreshRate
                mutated = true
            }
        } else if (attrs.preferredDisplayModeId != 0 && attrs.preferredDisplayModeId != bestMode.modeId) {
            attrs.preferredDisplayModeId = bestMode.modeId
            mutated = true
        }

        // Android 12+ (MIUI / HyperOS dahil): 4GB/60Hz minimal modda arka plan pencere bulanıklığını sıfırla
        if (minimal60HzOptimization && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            runCatching {
                if (attrs.blurBehindRadius != 0) {
                    attrs.blurBehindRadius = 0
                    mutated = true
                }
            }
        }

        if (mutated) {
            window.attributes = attrs
        }

        return resolvedHz
    }
}
