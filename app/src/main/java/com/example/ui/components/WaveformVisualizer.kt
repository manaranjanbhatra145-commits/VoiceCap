package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ui.theme.VoiceCapTheme

@Composable
fun WaveformVisualizer(
    waveform: List<Float>,
    currentPositionMs: Long,
    durationMs: Long,
    onSeek: (Long) -> Unit,
    modifier: Modifier = Modifier,
    activeColor: Color = VoiceCapTheme.colors.accentCyan,
    inactiveColor: Color = VoiceCapTheme.colors.textMuted.copy(alpha = 0.45f)
) {
    val colors = VoiceCapTheme.colors
    val progress = if (durationMs > 0) (currentPositionMs.toFloat() / durationMs).coerceIn(0f, 1f) else 0f
    val bars = if (waveform.isNotEmpty()) waveform else remember {
        List(40) { idx -> (kotlin.math.sin(idx * 0.5) * 0.35 + 0.5).toFloat() }
    }

    val shape = RoundedCornerShape(14.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(58.dp)
            .clip(shape)
            .background(colors.glassSurface)
            .border(
                BorderStroke(
                    1.dp,
                    Brush.verticalGradient(listOf(colors.glassBorderTop, colors.glassBorderBottom))
                ),
                shape
            )
            .pointerInput(durationMs) {
                detectTapGestures { offset ->
                    if (size.width > 0 && durationMs > 0) {
                        val ratio = (offset.x / size.width).coerceIn(0f, 1f)
                        onSeek((ratio * durationMs).toLong())
                    }
                }
            }
            .pointerInput(durationMs) {
                detectDragGestures { change, _ ->
                    change.consume()
                    if (size.width > 0 && durationMs > 0) {
                        val ratio = (change.position.x / size.width).coerceIn(0f, 1f)
                        onSeek((ratio * durationMs).toLong())
                    }
                }
            }
            .testTag("waveform_visualizer"),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .fillMaxHeight(0.75f),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val totalBars = bars.size
            bars.forEachIndexed { index, amplitude ->
                val barProgress = (index.toFloat() / totalBars)
                val isPlayed = barProgress <= progress
                val barHeightFraction = amplitude.coerceIn(0.18f, 1.0f)

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(barHeightFraction)
                        .clip(RoundedCornerShape(3.dp))
                        .background(
                            if (isPlayed) {
                                Brush.verticalGradient(
                                    colors = listOf(activeColor, colors.accentViolet)
                                )
                            } else {
                                Brush.verticalGradient(
                                    colors = listOf(inactiveColor, inactiveColor.copy(alpha = 0.4f))
                                )
                            }
                        )
                )
                if (index < totalBars - 1) {
                    Box(modifier = Modifier.width(2.dp))
                }
            }
        }
    }
}
