package com.hnmlabs.hnmui.ui.overlays

import android.app.Activity
import android.media.AudioManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.Choreographer
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Hearing
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.PhoneInTalk
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Speaker
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hnmlabs.hnmui.core.system.AudioDiagnosticsEngine
import com.hnmlabs.hnmui.core.system.AudioHardwareReport
import com.hnmlabs.hnmui.core.system.DeviceSystemController
import com.hnmlabs.hnmui.core.system.OptimizerTelemetrySnapshot
import com.hnmlabs.hnmui.core.system.SpeakerTestMode
import com.hnmlabs.hnmui.core.system.SystemOptimizerEngine
import com.hnmlabs.hnmui.model.AudioEnhancerPreset
import com.hnmlabs.hnmui.model.HnmPerformanceProfile
import com.hnmlabs.hnmui.model.LauncherCustomizationSettings
import com.hnmlabs.hnmui.ui.components.GlassSurface
import com.hnmlabs.hnmui.ui.components.GlassTone
import com.hnmlabs.hnmui.ui.components.SquircleShape
import com.hnmlabs.hnmui.ui.components.hnmSafeTopPadding
import com.hnmlabs.hnmui.ui.theme.HnmMotion
import com.hnmlabs.hnmui.ui.theme.HnmPalette
import com.hnmlabs.hnmui.ui.theme.HnmTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale
import kotlin.math.roundToInt
import kotlin.math.sin

enum class OptimizerSectionTab(
    val titleTr: String,
    val icon: ImageVector
) {
    MEMORY_60HZ("Bellek & 60Hz", Icons.Rounded.Memory),
    AUDIO_SPEAKER("Ses & Hoparlör", Icons.Rounded.Speaker),
    CONTROLS_TEST("Denetim Testi", Icons.Rounded.Speed)
}

/**
 * Redmi Note 10 (Xiaomi M2101K7AG) ve tüm 4GB RAM / 60Hz cihazlar için özel tasarlanmış
 * uygulama içi HNM Optimizer, Stereo Hoparlör / Akustik Test ve Donanım Denetim Stüdyosu.
 *
 * Kapalıyken (visible == false) hiçbir alt bileşen veya dinleyici bellekte tutulmaz (0 RAM maliyeti).
 */
@Composable
fun HnmOptimizerOverlay(
    visible: Boolean,
    initialTab: OptimizerSectionTab = OptimizerSectionTab.MEMORY_60HZ,
    customization: LauncherCustomizationSettings,
    targetRefreshRateHz: Int,
    onUpdateCustomization: ((LauncherCustomizationSettings) -> LauncherCustomizationSettings) -> Unit,
    onDismiss: () -> Unit
) {
    BackHandler(enabled = visible) {
        AudioDiagnosticsEngine.stopTest()
        onDismiss()
    }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(animationSpec = HnmMotion.sheetSpring()) +
            slideInVertically(
                initialOffsetY = { it / 12 },
                animationSpec = HnmMotion.sheetOffsetSpring()
            ),
        exit = fadeOut(animationSpec = HnmMotion.sheetSpring()) +
            slideOutVertically(
                targetOffsetY = { it / 12 },
                animationSpec = HnmMotion.sheetOffsetSpring()
            )
    ) {
        val colors = HnmTheme.colors
        val haptics = LocalHapticFeedback.current
        var activeTab by remember(initialTab) { mutableStateOf(initialTab) }

        DisposableEffect(Unit) {
            onDispose {
                AudioDiagnosticsEngine.stopTest()
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.settingsBackdropTop)
                .hnmSafeTopPadding()
                .navigationBarsPadding(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 720.dp)
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Üst Başlık ve Hızlı Kapatma Çubuğu
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(SquircleShape.Icon)
                                .background(
                                    Brush.linearGradient(
                                        listOf(HnmPalette.SuccessGreen, HnmPalette.AccentCyan)
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Bolt,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "HNM Optimizer",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${targetRefreshRateHz} Hz Akıcılık • 4GB RAM & Ses Stüdyosu",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.accentCyan
                            )
                        }
                    }

                    GlassSurface(
                        shape = RoundedCornerShape(16.dp),
                        tone = GlassTone.PILL,
                        modifier = Modifier.clickable {
                            AudioDiagnosticsEngine.stopTest()
                            onDismiss()
                        }
                    ) {
                        Text(
                            text = "Ana Ekran",
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        )
                    }
                }

                // 3 Sekmeli Minimalist Geçiş Kapsülü
                GlassSurface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    tone = GlassTone.CARD
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(5.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        OptimizerSectionTab.entries.forEach { tab ->
                            val selected = activeTab == tab
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(13.dp))
                                    .background(
                                        if (selected) colors.accentBlue else Color.Transparent
                                    )
                                    .clickable {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        if (tab != OptimizerSectionTab.AUDIO_SPEAKER) {
                                            AudioDiagnosticsEngine.stopTest()
                                        }
                                        activeTab = tab
                                    }
                                    .padding(vertical = 9.dp, horizontal = 6.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = tab.icon,
                                    contentDescription = tab.titleTr,
                                    tint = if (selected) Color.White else colors.textSecondary,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = tab.titleTr,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (selected) Color.White else colors.textSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                // Aktif Sekme İçeriği
                Box(modifier = Modifier.weight(1f)) {
                    when (activeTab) {
                        OptimizerSectionTab.MEMORY_60HZ -> MemoryAnd60HzTab(
                            customization = customization,
                            targetRefreshRateHz = targetRefreshRateHz,
                            onUpdateCustomization = onUpdateCustomization
                        )

                        OptimizerSectionTab.AUDIO_SPEAKER -> AudioAndSpeakerOptimizerTab(
                            customization = customization,
                            onUpdateCustomization = onUpdateCustomization
                        )

                        OptimizerSectionTab.CONTROLS_TEST -> ControlsDiagnosticsTab(
                            targetRefreshRateHz = targetRefreshRateHz
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MemoryAnd60HzTab(
    customization: LauncherCustomizationSettings,
    targetRefreshRateHz: Int,
    onUpdateCustomization: ((LauncherCustomizationSettings) -> LauncherCustomizationSettings) -> Unit
) {
    val context = LocalContext.current
    val activity = context as? Activity
    val colors = HnmTheme.colors
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    var telemetry by remember {
        mutableStateOf<OptimizerTelemetrySnapshot?>(null)
    }
    var statusBanner by remember { mutableStateOf<String?>(null) }
    var isOptimizing by remember { mutableStateOf(false) }

    suspend fun reloadTelemetry() {
        val snap = withContext(Dispatchers.IO) {
            SystemOptimizerEngine.readTelemetry(
                context = context,
                refreshRateHz = targetRefreshRateHz,
                activeProfile = customization.performanceProfile
            )
        }
        telemetry = snap
    }

    LaunchedEffect(customization.performanceProfile, targetRefreshRateHz) {
        reloadTelemetry()
    }

    val snap = telemetry

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item(key = "hero_ram_card") {
            GlassSurface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                tone = GlassTone.ELEVATED_MODAL
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = snap?.deviceTitle ?: "Cihaz Analiz Ediliyor...",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (snap?.isMinimal60HzActive == true) {
                                    "4GB Minimal & 60Hz Akıcı Motor Aktif (${String.format(Locale.US, "%.1f", snap.frameBudgetMs)} ms bütçe)"
                                } else {
                                    "Zengin Cam Motoru Aktif"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = if (snap?.isMinimal60HzActive == true) {
                                    colors.successGreen
                                } else {
                                    colors.accentCyan
                                }
                            )
                        }

                        // Sistem Akıcılık Skoru Rozeti
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .background(colors.successGreen.copy(alpha = 0.16f))
                                .border(1.dp, colors.successGreen.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "${snap?.healthScore ?: 96}",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.successGreen
                                )
                                Text(
                                    text = "Puan",
                                    fontSize = 10.sp,
                                    color = colors.textMuted
                                )
                            }
                        }
                    }

                    if (snap != null) {
                        // Fiziksel RAM Çubuğu
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Fiziksel Sistem RAM",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.textSecondary
                                )
                                Text(
                                    text = "${snap.usedRamMb} MB / ${snap.totalRamMb} MB (${snap.freeRamMb} MB Boş)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.textPrimary
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(10.dp)
                                    .clip(RoundedCornerShape(5.dp))
                                    .background(colors.sliderTrackInactive)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth((snap.ramUsedPercent / 100f).coerceIn(0.05f, 1f))
                                        .fillMaxHeight()
                                        .clip(RoundedCornerShape(5.dp))
                                        .background(
                                            if (snap.ramUsedPercent >= 85) {
                                                colors.badgeRed
                                            } else {
                                                colors.accentCyan
                                            }
                                        )
                                )
                            }
                        }

                        // HNMUI Hafif Bellek Özeti (3 Kutu)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            MiniMetricPill(
                                label = "HNMUI Heap",
                                value = String.format(Locale.US, "%.1f MB", snap.launcherJvmUsedMb),
                                modifier = Modifier.weight(1f)
                            )
                            MiniMetricPill(
                                label = "İkon Önbellek",
                                value = "${snap.cachedIconCount} (${String.format(Locale.US, "%.1f", snap.cachedIconKb / 1024f)} MB)",
                                modifier = Modifier.weight(1f)
                            )
                            MiniMetricPill(
                                label = "Sıcaklık",
                                value = "${snap.batteryTempCelsius}°C",
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    // Tek Dokunuşla Bellek & 60Hz İyileştirme Butonu
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(colors.accentBlue)
                            .clickable(enabled = !isOptimizing) {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                isOptimizing = true
                                scope.launch {
                                    // 4GB RAM cihazda Zengin Cam seçiliyse otomatik Minimal 60Hz'e geçir
                                    if (snap?.isFourGbOrLowRam == true &&
                                        customization.performanceProfile == HnmPerformanceProfile.RICH_GLASS
                                    ) {
                                        onUpdateCustomization {
                                            it.copy(performanceProfile = HnmPerformanceProfile.MINIMAL_60HZ)
                                        }
                                    }
                                    val result = withContext(Dispatchers.IO) {
                                        SystemOptimizerEngine.runSmartOptimization(
                                            context = context,
                                            activity = activity,
                                            refreshRateHz = targetRefreshRateHz,
                                            activeProfile = customization.performanceProfile
                                        )
                                    }
                                    reloadTelemetry()
                                    statusBanner = result.summaryTr
                                    isOptimizing = false
                                }
                            }
                            .padding(vertical = 13.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Bolt,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = if (isOptimizing) {
                                    "Bellek ve 60Hz Kare Hızı Kalibre Ediliyor..."
                                } else {
                                    "Şimdi Optimize Et (RAM Sıkıştır & 60Hz Sabitle)"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }

                    if (statusBanner != null) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(colors.successGreen.copy(alpha = 0.14f))
                                .padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = colors.successGreen,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = statusBanner.orEmpty(),
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.textPrimary
                            )
                        }
                    }
                }
            }
        }

        // 4GB RAM & 60Hz Performans Motoru Seçimi
        item(key = "perf_profile_selector") {
            OptimizerCardSection(title = "60HZ KARE HIZI VE 4GB BELLEK MOTORU") {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HnmPerformanceProfile.entries.forEachIndexed { idx, profile ->
                        val selected = customization.performanceProfile == profile
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    if (selected) {
                                        colors.accentBlue.copy(alpha = if (colors.isDark) 0.22f else 0.12f)
                                    } else {
                                        colors.surfaceSubtleFill
                                    }
                                )
                                .border(
                                    width = if (selected) 1.2.dp else 0.6.dp,
                                    color = if (selected) colors.accentBlue else colors.subtleBorder,
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .clickable {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onUpdateCustomization { it.copy(performanceProfile = profile) }
                                }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (selected) colors.accentCyan else colors.textMuted.copy(alpha = 0.4f)
                                    )
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = profile.titleTr,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (selected) colors.accentCyan else colors.textPrimary
                                )
                                Text(
                                    text = profile.descriptionTr,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.textMuted
                                )
                            }
                        }
                        if (idx < HnmPerformanceProfile.entries.lastIndex) {
                            Spacer(modifier = Modifier.height(2.dp))
                        }
                    }
                }
            }
        }

        // Redmi Note 10 Super AMOLED & Minimalist Görünüm Hızlı İyileştirmeleri
        item(key = "amoled_minimal_toggles") {
            OptimizerCardSection(title = "SUPER AMOLED & MİNİMALİST ARAYÜZ ÖN AYARLARI") {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OptimizerSwitchRow(
                        icon = Icons.Rounded.DarkMode,
                        title = "Super AMOLED Saf Siyah Modu (#000000)",
                        subtitle = "AMOLED ekranlarda gerçek siyah görünüm ve daha düşük güç tüketimi sağlar",
                        checked = customization.amoledPitchBlackMode,
                        onCheckedChange = { enabled ->
                            onUpdateCustomization {
                                it.copy(
                                    amoledPitchBlackMode = enabled,
                                    themeMode = if (enabled) {
                                        com.hnmlabs.hnmui.model.HnmThemeMode.DARK
                                    } else {
                                        it.themeMode
                                    }
                                )
                            }
                        }
                    )

                    HorizontalDivider(thickness = 0.5.dp, color = colors.divider)

                    OptimizerSwitchRow(
                        icon = Icons.Rounded.Tune,
                        title = "Üst Akıllı Kapsülü (Dynamic Island) Göster",
                        subtitle = "4GB RAM'de maksimum sade üst çubuk ve kamera deliği ferahlığı için kapatabilirsiniz",
                        checked = customization.dynamicIslandEnabled,
                        onCheckedChange = { enabled ->
                            onUpdateCustomization { it.copy(dynamicIslandEnabled = enabled) }
                        }
                    )

                    if (snap?.isRedmiNote10 == true) {
                        HorizontalDivider(thickness = 0.5.dp, color = colors.divider)

                        // Cihaza özel ön ayar yalnızca doğrulanan Redmi Note 10 modellerinde görünür.
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(colors.surfaceSubtleFill)
                                .border(0.8.dp, colors.subtleBorder, RoundedCornerShape(14.dp))
                                .clickable {
                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onUpdateCustomization {
                                        it.copy(
                                            performanceProfile = HnmPerformanceProfile.MINIMAL_60HZ,
                                            amoledPitchBlackMode = true,
                                            themeMode = com.hnmlabs.hnmui.model.HnmThemeMode.DARK,
                                            dynamicIslandEnabled = false,
                                            folderPreviewColumns = 2
                                        )
                                    }
                                    statusBanner = "Redmi Note 10 (4GB / 60Hz AMOLED) Ultra-Minimal profil uygulandı!"
                                }
                                .padding(horizontal = 14.dp, vertical = 11.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "✨ Redmi Note 10 (4GB / 60Hz) Önerilen Minimal Ayarları Uygula",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.accentCyan,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        if (snap != null && snap.recommendations.isNotEmpty()) {
            item(key = "advisor_tips") {
                OptimizerCardSection(title = "DONANIM TANI ÖNERİLERİ") {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        snap.recommendations.forEach { tip ->
                            Text(
                                text = "• $tip",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AudioAndSpeakerOptimizerTab(
    customization: LauncherCustomizationSettings,
    onUpdateCustomization: ((LauncherCustomizationSettings) -> LauncherCustomizationSettings) -> Unit
) {
    val context = LocalContext.current
    val colors = HnmTheme.colors
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    val testState by AudioDiagnosticsEngine.testState.collectAsStateWithLifecycle()
    var report by remember {
        mutableStateOf<AudioHardwareReport?>(null)
    }
    var mediaFraction by remember { mutableFloatStateOf(0.65f) }
    var callFraction by remember { mutableFloatStateOf(0.80f) }
    var ringFraction by remember { mutableFloatStateOf(0.65f) }
    var alarmFraction by remember { mutableFloatStateOf(0.75f) }
    var audioBanner by remember { mutableStateOf<String?>(null) }

    suspend fun refreshAudioState() {
        val (hwReport, snap) = withContext(Dispatchers.IO) {
            AudioDiagnosticsEngine.readAudioHardwareReport(
                context = context,
                preset = customization.audioEnhancerPreset
            ) to DeviceSystemController.readAudioSnapshot(context)
        }
        report = hwReport
        mediaFraction = snap.mediaFraction
        callFraction = snap.callFraction
        ringFraction = snap.ringFraction
        alarmFraction = snap.alarmFraction
    }

    LaunchedEffect(customization.audioEnhancerPreset) {
        AudioDiagnosticsEngine.applyAudioPreset(customization.audioEnhancerPreset)
        refreshAudioState()
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Canlı Hoparlör Sinyal Monitörü & Çıkış Bilgisi
        item(key = "audio_live_monitor") {
            GlassSurface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                tone = GlassTone.ELEVATED_MODAL
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = report?.outputRouteLabel ?: "Dahili Hoparlör",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = testState.statusText,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (testState.activeMode != null) {
                                    colors.accentCyan
                                } else {
                                    colors.textMuted
                                }
                            )
                        }

                        if (testState.activeMode != null) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(colors.badgeRed)
                                    .clickable {
                                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                        AudioDiagnosticsEngine.stopTest()
                                    }
                                    .padding(horizontal = 12.dp, vertical = 7.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Stop,
                                        contentDescription = "Durdur",
                                        tint = Color.White,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = "Durdur",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }

                    // Sol (Üst) ve Sağ (Alt) Kanal Canlı Seviye Çubukları
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ChannelMeterBar(
                            label = "SOL (Üst Hoparlör)",
                            level = testState.leftChannelLevel,
                            accent = colors.accentCyan,
                            modifier = Modifier.weight(1f)
                        )
                        ChannelMeterBar(
                            label = "SAĞ (Alt Hoparlör)",
                            level = testState.rightChannelLevel,
                            accent = colors.successGreen,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Stereo Hoparlör ve İç Ahize Kanal Yalıtım Testleri
        item(key = "speaker_channel_tests") {
            OptimizerCardSection(title = "STEREO HOPARLÖR VE AHİZE KANAL TESTİ") {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        SpeakerTestTile(
                            mode = SpeakerTestMode.LEFT_SPEAKER,
                            icon = Icons.Rounded.Speaker,
                            activeMode = testState.activeMode,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                AudioDiagnosticsEngine.startTest(context, SpeakerTestMode.LEFT_SPEAKER)
                            }
                        )
                        SpeakerTestTile(
                            mode = SpeakerTestMode.RIGHT_SPEAKER,
                            icon = Icons.Rounded.Speaker,
                            activeMode = testState.activeMode,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                AudioDiagnosticsEngine.startTest(context, SpeakerTestMode.RIGHT_SPEAKER)
                            }
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        SpeakerTestTile(
                            mode = SpeakerTestMode.STEREO_STAGE,
                            icon = Icons.Rounded.GraphicEq,
                            activeMode = testState.activeMode,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                AudioDiagnosticsEngine.startTest(context, SpeakerTestMode.STEREO_STAGE)
                            }
                        )
                        SpeakerTestTile(
                            mode = SpeakerTestMode.EARPIECE_CALL,
                            icon = Icons.Rounded.PhoneInTalk,
                            activeMode = testState.activeMode,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                AudioDiagnosticsEngine.startTest(context, SpeakerTestMode.EARPIECE_CALL)
                            }
                        )
                    }

                    HorizontalDivider(thickness = 0.5.dp, color = colors.divider)

                    Text(
                        text = "Frekans Berraklık & Cızırtı Kontrolü",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.textSecondary
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val freqModes = listOf(
                            SpeakerTestMode.BASS_125HZ to "125 Hz Bas",
                            SpeakerTestMode.VOCAL_1KHZ to "1 kHz Vokal",
                            SpeakerTestMode.TREBLE_6KHZ to "6 kHz Tiz"
                        )
                        freqModes.forEach { (mode, shortLabel) ->
                            val isPlaying = testState.activeMode == mode
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isPlaying) colors.accentBlue else colors.surfaceSubtleFill)
                                    .clickable {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        AudioDiagnosticsEngine.startTest(context, mode)
                                    }
                                    .padding(vertical = 10.dp, horizontal = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (isPlaying) "■ Durdur" else "▶ $shortLabel",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isPlaying) Color.White else colors.textPrimary,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }

        // 165 Hz Akustik Hoparlör Toz & Nem Temizleyici
        item(key = "speaker_wave_cleaner") {
            val isCleaning = testState.activeMode == SpeakerTestMode.SPEAKER_CLEANER
            OptimizerCardSection(title = "AKUSTİK HOPARLÖR IZGARA TEMİZLEYİCİ (165 HZ)") {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Hoparlör sesinde boğukluk varsa telefonu ekran aşağı bakacak şekilde düz zemine yerleştirip 12 saniyelik darbeli akustik titreşimi başlatın.",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.textMuted
                    )

                    if (isCleaning) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(colors.sliderTrackInactive)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(testState.progressFraction.coerceIn(0.03f, 1f))
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(colors.accentCyan)
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (isCleaning) colors.badgeRed else colors.surfaceSubtleFill)
                            .border(0.8.dp, colors.subtleBorder, RoundedCornerShape(14.dp))
                            .clickable {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                AudioDiagnosticsEngine.startTest(context, SpeakerTestMode.SPEAKER_CLEANER)
                            }
                            .padding(vertical = 11.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = if (isCleaning) Icons.Rounded.Stop else Icons.Rounded.CleaningServices,
                                contentDescription = null,
                                tint = if (isCleaning) Color.White else colors.accentCyan,
                                modifier = Modifier.size(17.dp)
                            )
                            Text(
                                text = if (isCleaning) {
                                    "Temizleniyor (%${(testState.progressFraction * 100).roundToInt()}) — Durdur"
                                } else {
                                    "165 Hz Hoparlör Temizleme Dalgasını Başlat"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isCleaning) Color.White else colors.textPrimary
                            )
                        }
                    }
                }
            }
        }

        // Ses & Akustik Optimizer (LoudnessEnhancer + Kanal Dengeleyici)
        item(key = "audio_enhancer_optimizer") {
            OptimizerCardSection(title = "SES GÜÇLENDİRİCİ VE AKUSTİK İYİLEŞTİRİCİ") {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Akustik Kazanç Profili (LoudnessEnhancer)",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        AudioEnhancerPreset.entries.forEach { preset ->
                            val selected = customization.audioEnhancerPreset == preset
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (selected) colors.accentBlue else colors.surfaceSubtleFill)
                                    .clickable {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onUpdateCustomization { it.copy(audioEnhancerPreset = preset) }
                                        AudioDiagnosticsEngine.applyAudioPreset(preset)
                                    }
                                    .padding(vertical = 9.dp, horizontal = 4.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = preset.shortTitleTr,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (selected) Color.White else colors.textSecondary,
                                    maxLines = 1
                                )
                            }
                        }
                    }

                    Text(
                        text = customization.audioEnhancerPreset.descriptionTr,
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.textMuted
                    )

                    // Tek Dokunuşla Ses Kanallarını İyileştir
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(15.dp))
                            .background(colors.successGreen)
                            .clickable {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                val targetPreset = if (customization.audioEnhancerPreset == AudioEnhancerPreset.NATURAL) {
                                    AudioEnhancerPreset.STEREO_BOOST
                                } else {
                                    customization.audioEnhancerPreset
                                }
                                onUpdateCustomization { it.copy(audioEnhancerPreset = targetPreset) }
                                scope.launch {
                                    val res = withContext(Dispatchers.IO) {
                                        AudioDiagnosticsEngine.optimizeAudioControls(
                                            context = context,
                                            targetPreset = targetPreset
                                        )
                                    }
                                    refreshAudioState()
                                    audioBanner = res.summaryTr
                                }
                            }
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Equalizer,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Ses ve Hoparlör Denetimlerini Otomatik İyileştir",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }

                    if (audioBanner != null) {
                        Text(
                            text = "✓ ${audioBanner.orEmpty()}",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.successGreen
                        )
                    }

                    HorizontalDivider(thickness = 0.5.dp, color = colors.divider)

                    CompactAudioSlider("Medya & Hoparlör", mediaFraction) { next ->
                        mediaFraction = next
                        DeviceSystemController.setStreamVolumeFraction(context, AudioManager.STREAM_MUSIC, next)
                    }
                    CompactAudioSlider("Görüşme (İç Ahize)", callFraction) { next ->
                        callFraction = next
                        DeviceSystemController.setStreamVolumeFraction(context, AudioManager.STREAM_VOICE_CALL, next)
                    }
                    CompactAudioSlider("Zil ve Bildirimler", ringFraction) { next ->
                        ringFraction = next
                        DeviceSystemController.setStreamVolumeFraction(context, AudioManager.STREAM_RING, next)
                    }
                    CompactAudioSlider("Alarmlar", alarmFraction) { next ->
                        alarmFraction = next
                        DeviceSystemController.setStreamVolumeFraction(context, AudioManager.STREAM_ALARM, next)
                    }
                }
            }
        }
    }
}

@Composable
private fun ControlsDiagnosticsTab(
    targetRefreshRateHz: Int
) {
    val context = LocalContext.current
    val colors = HnmTheme.colors
    val haptics = LocalHapticFeedback.current
    val density = LocalDensity.current
    val isTorchOn by DeviceSystemController.isTorchEnabled.collectAsStateWithLifecycle()

    // Canlı Choreographer 60Hz FPS ve kare süresi (ms) ölçer — yalnızca bu sekme açıkken çalışır!
    var liveFps by remember { mutableIntStateOf(targetRefreshRateHz.coerceAtLeast(60)) }
    var avgFrameMs by remember { mutableFloatStateOf(16.6f) }
    var smoothRatioPct by remember { mutableIntStateOf(100) }
    var motionPhase by remember { mutableFloatStateOf(0f) }

    DisposableEffect(targetRefreshRateHz) {
        DeviceSystemController.ensureTorchObserver(context)
        val choreographer = Choreographer.getInstance()
        var active = true
        var lastFrameNs = 0L
        var windowStartNs = 0L
        var frameCount = 0
        var jankCount = 0
        val jankThresholdNs = ((1000.0 / targetRefreshRateHz.coerceAtLeast(60)) * 1.65 * 1_000_000.0).toLong()

        val callback = object : Choreographer.FrameCallback {
            override fun doFrame(frameTimeNanos: Long) {
                if (!active) return
                if (lastFrameNs != 0L) {
                    val deltaNs = frameTimeNanos - lastFrameNs
                    if (deltaNs > jankThresholdNs) {
                        jankCount++
                    }
                    frameCount++
                    val windowElapsedNs = frameTimeNanos - windowStartNs
                    if (windowElapsedNs >= 500_000_000L && frameCount > 0) {
                        val computedFps = ((frameCount * 1_000_000_000L) / windowElapsedNs).toInt()
                            .coerceIn(1, 240)
                        val computedMs = (windowElapsedNs / 1_000_000f) / frameCount
                        val smooth = (((frameCount - jankCount).coerceAtLeast(0) * 100f) / frameCount)
                            .roundToInt().coerceIn(0, 100)
                        liveFps = computedFps
                        avgFrameMs = computedMs
                        smoothRatioPct = smooth
                        windowStartNs = frameTimeNanos
                        frameCount = 0
                        jankCount = 0
                    }
                } else {
                    windowStartNs = frameTimeNanos
                }
                lastFrameNs = frameTimeNanos
                motionPhase = ((frameTimeNanos / 1_000_000L) % 2400L) / 2400f
                choreographer.postFrameCallback(this)
            }
        }
        choreographer.postFrameCallback(callback)
        onDispose {
            active = false
            choreographer.removeFrameCallback(callback)
        }
    }

    var touchPoint by remember { mutableStateOf<Offset?>(null) }
    var activePointerCount by remember { mutableIntStateOf(0) }
    var touchTapCounter by remember { mutableIntStateOf(0) }
    var padWidthPx by remember { mutableFloatStateOf(1f) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1) Canlı 60Hz Akıcılık ve Kare Süresi Test Kartı
        item(key = "live_fps_card") {
            OptimizerCardSection(title = "CANLI EKRAN AKICILIĞI VE KARE HIZI (60HZ TESTİ)") {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MiniMetricPill(
                            label = "Canlı FPS",
                            value = "$liveFps FPS",
                            modifier = Modifier.weight(1f)
                        )
                        MiniMetricPill(
                            label = "Kare Süresi",
                            value = String.format(Locale.US, "%.1f ms", avgFrameMs),
                            modifier = Modifier.weight(1f)
                        )
                        MiniMetricPill(
                            label = "Kararlılık",
                            value = "%$smoothRatioPct Akıcı",
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // 60Hz Akıcılık Referans Barı (Sıfır recomposition GPU translationX)
                    var trackWidthPx by remember { mutableFloatStateOf(300f) }
                    val puckSizePx = with(density) { 26.dp.toPx() }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(34.dp)
                            .clip(RoundedCornerShape(17.dp))
                            .background(colors.surfaceSubtleFill)
                            .onSizeChanged { trackWidthPx = it.width.toFloat().coerceAtLeast(40f) }
                            .padding(horizontal = 4.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Box(
                            modifier = Modifier
                                .size(26.dp)
                                .graphicsLayer {
                                    val travel = (trackWidthPx - puckSizePx - 8f).coerceAtLeast(1f)
                                    val wave = 0.5f * (1f + sin(motionPhase * 2f * Math.PI.toFloat()))
                                    translationX = wave * travel
                                }
                                .clip(CircleShape)
                                .background(colors.accentCyan)
                        )
                    }

                    Text(
                        text = "Hareketli referans küresi VSYNC saatine kilitlidir; takılmasız süzülme 60Hz kare bütçesinin korunduğunu doğrular.",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.textMuted
                    )
                }
            }
        }

        // 2) Dokunmatik Sayısallaştırıcı & Çoklu Dokunuş (Multi-Touch) Test Alanı
        item(key = "touch_digitizer_test") {
            OptimizerCardSection(title = "DOKUNMATİK TEPKİ VE ÇOKLU PARMAK TESTİ") {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (activePointerCount > 0 && touchPoint != null) {
                                "Algılanan Parmak: $activePointerCount • (${touchPoint!!.x.roundToInt()}, ${touchPoint!!.y.roundToInt()})"
                            } else {
                                "Aşağıdaki alana dokunun veya sürükleyin"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = if (activePointerCount > 0) colors.successGreen else colors.textMuted
                        )
                        Text(
                            text = "Toplam Temas: $touchTapCounter",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.accentCyan
                        )
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(132.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(colors.surfaceSubtleFill)
                            .border(
                                width = 1.dp,
                                color = if (activePointerCount > 0) colors.accentCyan else colors.subtleBorder,
                                shape = RoundedCornerShape(18.dp)
                            )
                            .onSizeChanged { padWidthPx = it.width.toFloat().coerceAtLeast(1f) }
                            .pointerInput(Unit) {
                                awaitEachGesture {
                                    while (true) {
                                        val event = awaitPointerEvent()
                                        val pressed = event.changes.filter { it.pressed }
                                        if (pressed.isEmpty()) {
                                            activePointerCount = 0
                                            touchPoint = null
                                            break
                                        }
                                        if (activePointerCount == 0) {
                                            touchTapCounter++
                                        }
                                        activePointerCount = pressed.size
                                        touchPoint = pressed.first().position
                                        event.changes.forEach { it.consume() }
                                    }
                                }
                            }
                    ) {
                        if (touchPoint == null) {
                            Row(
                                modifier = Modifier.align(Alignment.Center),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.TouchApp,
                                    contentDescription = null,
                                    tint = colors.textMuted,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "Dokunmatik Test Yüzeyi (Çoklu Dokunuş Destekli)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.textMuted
                                )
                            }
                        } else {
                            val pt = touchPoint!!
                            val indicatorHalfPx = with(density) { 18.dp.toPx() }
                            Box(
                                modifier = Modifier
                                    .offset {
                                        IntOffset(
                                            (pt.x - indicatorHalfPx).roundToInt(),
                                            (pt.y - indicatorHalfPx).roundToInt()
                                        )
                                    }
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(colors.accentCyan.copy(alpha = 0.32f))
                                    .border(2.dp, colors.accentCyan, CircleShape)
                            )
                        }
                    }
                }
            }
        }

        // 3) Titreşim Motoru (Haptic) ve El Feneri Donanım Denetimleri
        item(key = "haptic_torch_test") {
            OptimizerCardSection(title = "TİTREŞİM MOTORU VE FENER DENETİM TESTİ") {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        HardwareActionButton(
                            icon = Icons.Rounded.Vibration,
                            label = "Hafif Tık",
                            active = false,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                triggerDiagnosticVibration(context, mode = 0)
                            }
                        )
                        HardwareActionButton(
                            icon = Icons.Rounded.Vibration,
                            label = "Çift Darbe",
                            active = false,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                triggerDiagnosticVibration(context, mode = 1)
                            }
                        )
                        HardwareActionButton(
                            icon = Icons.Rounded.Vibration,
                            label = "Güçlü Motor",
                            active = false,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                triggerDiagnosticVibration(context, mode = 2)
                            }
                        )
                    }

                    HardwareActionButton(
                        icon = Icons.Rounded.FlashlightOn,
                        label = if (isTorchOn) "Arka LED Fener Açık (Kapatmak İçin Dokun)" else "Arka LED Fener Donanımını Test Et",
                        active = isTorchOn,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            DeviceSystemController.toggleFlashlight(context, !isTorchOn)
                        }
                    )
                }
            }
        }
    }
}

private fun triggerDiagnosticVibration(context: android.content.Context, mode: Int) {
    runCatching {
        val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            context.getSystemService(VibratorManager::class.java)?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Vibrator::class.java)
        }
        val effect = when (mode) {
            0 -> VibrationEffect.createOneShot(22L, 120)
            1 -> VibrationEffect.createWaveform(longArrayOf(0L, 30L, 65L, 42L), -1)
            else -> VibrationEffect.createOneShot(160L, 255)
        }
        vibrator?.vibrate(effect)
    }
}

@Composable
private fun OptimizerCardSection(
    title: String,
    content: @Composable () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall,
            color = HnmPalette.TextMuted,
            modifier = Modifier.padding(start = 6.dp)
        )
        GlassSurface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            tone = GlassTone.CARD
        ) {
            content()
        }
    }
}

@Composable
private fun MiniMetricPill(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    val colors = HnmTheme.colors
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(colors.surfaceSubtleFill)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = label,
            fontSize = 10.sp,
            color = colors.textMuted,
            maxLines = 1
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = colors.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun ChannelMeterBar(
    label: String,
    level: Float,
    accent: Color,
    modifier: Modifier = Modifier
) {
    val colors = HnmTheme.colors
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = label,
            fontSize = 10.sp,
            color = colors.textSecondary,
            fontWeight = FontWeight.SemiBold
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(colors.sliderTrackInactive)
        ) {
            if (level > 0.01f) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(level.coerceIn(0.04f, 1f))
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(4.dp))
                        .background(accent)
                )
            }
        }
    }
}

@Composable
private fun SpeakerTestTile(
    mode: SpeakerTestMode,
    icon: ImageVector,
    activeMode: SpeakerTestMode?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = HnmTheme.colors
    val isRunning = activeMode == mode
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(
                if (isRunning) colors.accentBlue else colors.surfaceSubtleFill
            )
            .border(
                width = if (isRunning) 1.2.dp else 0.6.dp,
                color = if (isRunning) colors.accentCyan else colors.subtleBorder,
                shape = RoundedCornerShape(16.dp)
            )
            .clickable(onClick = onClick)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (isRunning) Icons.Rounded.Stop else icon,
                contentDescription = mode.titleTr,
                tint = if (isRunning) Color.White else colors.accentCyan,
                modifier = Modifier.size(18.dp)
            )
            Icon(
                imageVector = if (isRunning) Icons.Rounded.Hearing else Icons.Rounded.PlayArrow,
                contentDescription = null,
                tint = if (isRunning) Color.White else colors.textMuted,
                modifier = Modifier.size(15.dp)
            )
        }
        Text(
            text = mode.titleTr,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = if (isRunning) Color.White else colors.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = if (isRunning) "Çalıyor — Durdurmak için dokun" else mode.subtitleTr,
            fontSize = 10.sp,
            color = if (isRunning) Color(0xE6FFFFFF) else colors.textMuted,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun CompactAudioSlider(
    label: String,
    fraction: Float,
    onChange: (Float) -> Unit
) {
    val colors = HnmTheme.colors
    val clamped = fraction.coerceIn(0f, 1f)
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                    contentDescription = null,
                    tint = colors.accentCyan,
                    modifier = Modifier.size(14.dp)
                )
                Text(label, style = MaterialTheme.typography.bodySmall, color = colors.textPrimary)
            }
            Text(
                text = "%${(clamped * 100).roundToInt()}",
                style = MaterialTheme.typography.labelSmall,
                color = colors.textMuted
            )
        }
        Slider(
            value = clamped,
            onValueChange = onChange,
            valueRange = 0f..1f,
            colors = SliderDefaults.colors(
                thumbColor = if (colors.isDark) Color.White else colors.accentBlue,
                activeTrackColor = colors.accentBlue,
                inactiveTrackColor = colors.sliderTrackInactive
            )
        )
    }
}

@Composable
private fun OptimizerSwitchRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val colors = HnmTheme.colors
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = colors.accentCyan,
            modifier = Modifier.size(20.dp)
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.bodyMedium, color = colors.textPrimary)
            Text(text = subtitle, style = MaterialTheme.typography.labelSmall, color = colors.textMuted)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = colors.successGreen,
                checkedBorderColor = Color.Transparent,
                uncheckedThumbColor = Color.White,
                uncheckedTrackColor = colors.sliderTrackInactive,
                uncheckedBorderColor = Color.Transparent
            )
        )
    }
}

@Composable
private fun HardwareActionButton(
    icon: ImageVector,
    label: String,
    active: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = HnmTheme.colors
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(if (active) colors.accentBlue else colors.surfaceSubtleFill)
            .border(0.8.dp, if (active) colors.accentCyan else colors.subtleBorder, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 11.dp, horizontal = 10.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (active) Color.White else colors.accentCyan,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (active) Color.White else colors.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
