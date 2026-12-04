package com.hnmlabs.hnmui.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.hnmlabs.hnmui.ui.theme.HnmTheme
import com.hnmlabs.hnmui.ui.theme.LocalMinimal60HzMode
import kotlin.math.roundToInt

val LocalGlassOpacityFactor = compositionLocalOf { 1f }

enum class GlassTone {
    DOCK,
    CARD,
    ELEVATED_MODAL,
    PILL
}

/**
 * HNMUI Buzlu Cam (Frosted Glass) ve 4GB/60Hz Minimal Mat Cam yüzeyi.
 *
 * - Standart / Zengin modda çift katmanlı dikey gradyan dolgu ve 3 duraklı prizmatik kenarlık çizer.
 * - Minimal 60Hz modunda (Adreno 612 / 4GB RAM optimizasyonu) piksel başına LinearGradient shader
 *   yükünü ortadan kaldırarak tek geçişli düz mat cam dolgusu ve jilet netliğinde ince kenarlık sunar.
 */
@Composable
@Suppress("UNUSED_PARAMETER")
fun GlassSurface(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(28.dp),
    tone: GlassTone = GlassTone.CARD,
    shadowElevation: Dp = 0.dp,
    content: @Composable BoxScope.() -> Unit
) {
    val colors = HnmTheme.colors
    val minimal60Hz = LocalMinimal60HzMode.current
    val quantizedOpacity = ((LocalGlassOpacityFactor.current.coerceIn(0.65f, 1.40f) * 100f)
        .roundToInt()) / 100f

    val (rawTop, rawBottom) = when (tone) {
        GlassTone.DOCK -> colors.glassDockFillTop to colors.glassDockFillBottom
        GlassTone.CARD -> colors.glassCardFillTop to colors.glassCardFillBottom
        GlassTone.ELEVATED_MODAL -> colors.glassModalFillTop to colors.glassModalFillBottom
        GlassTone.PILL -> colors.glassPillFillTop to colors.glassPillFillBottom
    }

    if (minimal60Hz) {
        val matteFill = remember(rawTop, rawBottom, quantizedOpacity, colors.isDark, tone) {
            val blended = lerp(rawTop, rawBottom, 0.45f)
            val minAlpha = when {
                !colors.isDark -> 0.72f
                tone == GlassTone.ELEVATED_MODAL -> 0.90f
                tone == GlassTone.DOCK -> 0.44f
                else -> 0.56f
            }
            blended.copy(alpha = (blended.alpha * quantizedOpacity * 1.08f).coerceIn(minAlpha, 0.98f))
        }
        val crispBorder = remember(colors.subtleBorder, colors.specularHighlight, colors.isDark) {
            lerp(colors.subtleBorder, colors.specularHighlight, if (colors.isDark) 0.25f else 0.40f)
        }

        Box(
            modifier = modifier
                .clip(shape)
                .background(color = matteFill, shape = shape)
                .border(width = 0.8.dp, color = crispBorder, shape = shape),
            content = content
        )
        return
    }

    val fillBrush = remember(rawTop, rawBottom, quantizedOpacity, colors.isDark) {
        val minAlpha = if (colors.isDark) 0.12f else 0.56f
        fun scaleAlpha(color: Color): Color =
            color.copy(alpha = (color.alpha * quantizedOpacity).coerceIn(minAlpha, 0.98f))

        Brush.verticalGradient(
            colors = listOf(scaleAlpha(rawTop), scaleAlpha(rawBottom))
        )
    }

    val borderBrush = remember(
        colors.specularHighlight,
        colors.subtleBorder,
        colors.glassRimBottom
    ) {
        Brush.verticalGradient(
            colors = listOf(
                colors.specularHighlight,
                colors.subtleBorder,
                colors.glassRimBottom
            )
        )
    }

    Box(
        modifier = modifier
            .clip(shape)
            .background(brush = fillBrush, shape = shape)
            .border(width = 1.dp, brush = borderBrush, shape = shape),
        content = content
    )
}
