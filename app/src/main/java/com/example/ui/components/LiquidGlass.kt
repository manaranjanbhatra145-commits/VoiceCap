package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.VoiceCapTheme

/**
 * Ambient liquid refraction backdrop with soft Violet, Cyan, and Amber orbs.
 * Uses lightweight Canvas radial gradients for smooth 60fps rendering even on low-end devices.
 */
@Composable
fun LiquidGlassBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val colors = VoiceCapTheme.colors
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(colors.canvasBg, colors.canvasBgSecondary, colors.canvasBg)
                )
            )
            .drawBehind {
                val w = size.width
                val h = size.height
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(colors.orbViolet, Color.Transparent),
                        center = Offset(w * 0.16f, h * 0.14f),
                        radius = w * 0.72f
                    ),
                    radius = w * 0.72f,
                    center = Offset(w * 0.16f, h * 0.14f)
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(colors.orbCyan, Color.Transparent),
                        center = Offset(w * 0.88f, h * 0.42f),
                        radius = w * 0.68f
                    ),
                    radius = w * 0.68f,
                    center = Offset(w * 0.88f, h * 0.42f)
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(colors.orbYellow, Color.Transparent),
                        center = Offset(w * 0.35f, h * 0.86f),
                        radius = w * 0.60f
                    ),
                    radius = w * 0.60f,
                    center = Offset(w * 0.35f, h * 0.86f)
                )
            },
        content = content
    )
}

/**
 * Translucent Liquid Glass card with specular top-edge border sheen and layered glass depth.
 */
@Composable
fun LiquidGlassCard(
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    elevated: Boolean = false,
    cornerRadius: Dp = 18.dp,
    borderWidth: Dp = if (selected) 1.75.dp else 1.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = VoiceCapTheme.colors
    val shape = RoundedCornerShape(cornerRadius)

    val containerColor = when {
        selected -> colors.glassSelectedSurface
        elevated -> colors.glassSurfaceElevated
        else -> colors.glassSurface
    }

    val borderBrush = if (selected) {
        Brush.linearGradient(
            colors = listOf(colors.accentViolet, colors.accentCyan)
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(colors.glassBorderTop, colors.glassBorderBottom)
        )
    }

    Card(
        shape = shape,
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = BorderStroke(borderWidth, borderBrush),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = modifier
    ) {
        Column(content = content)
    }
}

/**
 * Compact translucent Liquid Glass surface pill/container.
 */
@Composable
fun LiquidGlassSurface(
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    shape: Shape = RoundedCornerShape(14.dp),
    content: @Composable () -> Unit
) {
    val colors = VoiceCapTheme.colors
    val borderBrush = if (selected) {
        Brush.horizontalGradient(listOf(colors.accentViolet, colors.accentCyan))
    } else {
        Brush.verticalGradient(listOf(colors.glassBorderTop, colors.glassBorderBottom))
    }

    Surface(
        shape = shape,
        color = if (selected) colors.glassSelectedSurface else colors.glassChipSurface,
        border = BorderStroke(if (selected) 1.5.dp else 1.dp, borderBrush),
        modifier = modifier,
        content = content
    )
}
