package com.hnmlabs.hnmui.ui.theme

import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.VisibilityThreshold
import androidx.compose.animation.core.spring
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.unit.IntOffset

/**
 * 4GB RAM ve 60Hz panellerde (Redmi Note 10 M2101K7AG vb.) aktif olan hafifletilmiş
 * çizim ve sıfır kuyruk takılmalı (zero-tail) hareket modunu taşıyan CompositionLocal.
 */
val LocalMinimal60HzMode = compositionLocalOf { false }

/**
 * iOS'un doğal tepkiselliğini sağlayan yay fiziği (Spring Physics) sabitleri.
 *
 * 60Hz panellerde (16.67ms kare bütçesi) düşük sönümlü uzun yay kuyrukları son karelerde
 * alt-piksel takılmasına ("donma" hissine) yol açtığından, [preferSnappy60Hz] etkin olduğunda
 * kritik sönümlü (dampingRatio = 1.0f, salınımsız) ve yüksek rijitlikli yaylar kullanılarak
 * tüm geçişler ~150ms içinde pürüzsüzce kilitlenir.
 */
object HnmMotion {

    @Volatile
    var preferSnappy60Hz: Boolean = false

    /** Alt sayfa, Denetim Merkezi, Optimizer ve Bildirim Merkezi için sarsıntısız yay */
    fun <T> sheetSpring(snappy60Hz: Boolean = preferSnappy60Hz) = if (snappy60Hz) {
        spring<T>(
            dampingRatio = 1.0f,
            stiffness = 620f
        )
    } else {
        spring<T>(
            dampingRatio = 0.88f,
            stiffness = 380f
        )
    }

    /** Piksel kaydırma (slideIn/slideOut) animasyonlarında alt-piksel takılmasını önleyen 1px eşikli yay */
    fun sheetOffsetSpring(snappy60Hz: Boolean = preferSnappy60Hz): FiniteAnimationSpec<IntOffset> =
        if (snappy60Hz) {
            spring(
                dampingRatio = 1.0f,
                stiffness = 640f,
                visibilityThreshold = IntOffset.VisibilityThreshold
            )
        } else {
            spring(
                dampingRatio = 0.88f,
                stiffness = 380f,
                visibilityThreshold = IntOffset.VisibilityThreshold
            )
        }

    /** Açık panel arkasındaki ana ekranın hafifçe geriye çekilme (depth recession) yayı */
    fun <T> recedeSpring(snappy60Hz: Boolean = preferSnappy60Hz) = if (snappy60Hz) {
        spring<T>(
            dampingRatio = 1.0f,
            stiffness = 580f
        )
    } else {
        spring<T>(
            dampingRatio = 0.90f,
            stiffness = 340f
        )
    }

    /** Klasör açılış/kapanış ölçekleme yayı */
    fun <T> folderSpring(snappy60Hz: Boolean = preferSnappy60Hz) = if (snappy60Hz) {
        spring<T>(
            dampingRatio = 1.0f,
            stiffness = 650f
        )
    } else {
        spring<T>(
            dampingRatio = 0.86f,
            stiffness = 410f
        )
    }

    /** İkon dokunma ve bırakma mikro tepki yayı */
    fun <T> iconPressSpring(snappy60Hz: Boolean = preferSnappy60Hz) = if (snappy60Hz) {
        spring<T>(
            dampingRatio = 0.92f,
            stiffness = 680f
        )
    } else {
        spring<T>(
            dampingRatio = 0.74f,
            stiffness = 460f
        )
    }

    /** Sürüklenen ikonun parmak altında nazikçe yükselme yayı */
    fun <T> dragLiftSpring(snappy60Hz: Boolean = preferSnappy60Hz) = if (snappy60Hz) {
        spring<T>(
            dampingRatio = 0.96f,
            stiffness = 640f
        )
    } else {
        spring<T>(
            dampingRatio = 0.82f,
            stiffness = 460f
        )
    }

    /** Izgara ve Dock hedef yuvası vurgu geçiş yayı */
    fun <T> slotHighlightSpring(snappy60Hz: Boolean = preferSnappy60Hz) = if (snappy60Hz) {
        spring<T>(
            dampingRatio = 1.0f,
            stiffness = 580f
        )
    } else {
        spring<T>(
            dampingRatio = 0.88f,
            stiffness = Spring.StiffnessMedium
        )
    }

    /** Bildirim rozeti belirme yayı */
    fun <T> badgePopSpring(snappy60Hz: Boolean = preferSnappy60Hz) = if (snappy60Hz) {
        spring<T>(
            dampingRatio = 0.88f,
            stiffness = 640f
        )
    } else {
        spring<T>(
            dampingRatio = 0.64f,
            stiffness = 500f
        )
    }
}
