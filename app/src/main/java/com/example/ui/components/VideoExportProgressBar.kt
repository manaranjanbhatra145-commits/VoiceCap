package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Audiotrack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ExportStage
import com.example.data.model.VideoExportProgress
import com.example.ui.theme.BeastGreen
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SlateSurface
import com.example.ui.theme.SlateSurfaceVariant
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.ViralYellow
import com.example.ui.theme.VoiceCapTheme

/**
 * A sleek, high-fidelity progress bar component with animated gradient fill,
 * moving shimmer reflection, and leading edge glow.
 */
@Composable
fun VideoExportProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    height: Dp = 14.dp,
    trackColor: Color = SlateSurfaceVariant,
    gradientColors: List<Color> = listOf(ElectricViolet, NeonCyan, ViralYellow),
    isAnimated: Boolean = true
) {
    val clampedProgress = progress.coerceIn(0f, 1f)

    // Smooth progress interpolation
    val animatedProgress by animateFloatAsState(
        targetValue = clampedProgress,
        animationSpec = tween(durationMillis = 200, easing = LinearEasing),
        label = "ExportProgressAnimation"
    )

    // Moving shimmer highlight transition
    val infiniteTransition = rememberInfiniteTransition(label = "ShimmerTransition")
    val shimmerOffset by infiniteTransition.animateFloat(
        initialValue = -1.0f,
        targetValue = 2.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ShimmerOffset"
    )

    // Pulse alpha for leading glow
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.6f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 700, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "PulseAlpha"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(height / 2))
            .background(trackColor)
            .border(1.dp, SlateBorder.copy(alpha = 0.6f), RoundedCornerShape(height / 2))
            .testTag("video_export_progress_bar")
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val totalWidth = size.width
            val totalHeight = size.height
            val fillWidth = totalWidth * animatedProgress
            val cornerRadius = CornerRadius(totalHeight / 2f, totalHeight / 2f)

            if (fillWidth > 0f) {
                // Main dynamic gradient fill
                val fillBrush = Brush.horizontalGradient(
                    colors = gradientColors,
                    startX = 0f,
                    endX = totalWidth
                )

                drawRoundRect(
                    brush = fillBrush,
                    topLeft = Offset.Zero,
                    size = Size(fillWidth, totalHeight),
                    cornerRadius = cornerRadius
                )

                // Shimmer wave across the filled portion
                if (isAnimated && animatedProgress < 1.0f) {
                    val shimmerStartX = fillWidth * shimmerOffset
                    val shimmerBrush = Brush.linearGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.White.copy(alpha = 0.35f),
                            Color.Transparent
                        ),
                        start = Offset(shimmerStartX, 0f),
                        end = Offset(shimmerStartX + totalWidth * 0.3f, totalHeight)
                    )

                    drawRoundRect(
                        brush = shimmerBrush,
                        topLeft = Offset.Zero,
                        size = Size(fillWidth, totalHeight),
                        cornerRadius = cornerRadius
                    )
                }

                // Glowing circular tip on the right edge of active progress
                if (animatedProgress in 0.02f..0.98f) {
                    drawCircle(
                        color = Color.White.copy(alpha = pulseAlpha),
                        radius = (totalHeight / 2.2f),
                        center = Offset(fillWidth - (totalHeight / 2f), totalHeight / 2f)
                    )
                    drawCircle(
                        color = NeonCyan.copy(alpha = 0.5f),
                        radius = (totalHeight / 1.5f),
                        center = Offset(fillWidth - (totalHeight / 2f), totalHeight / 2f)
                    )
                }
            }
        }
    }
}

/**
 * Complete video rendering progress visualizer card showing stages,
 * animated stepper, real-time metrics (frames, fps, time remaining),
 * and dynamic status messages.
 */
@Composable
fun VideoExportProgressCard(
    exportProgress: VideoExportProgress,
    modifier: Modifier = Modifier,
    onCancel: (() -> Unit)? = null
) {
    val colors = VoiceCapTheme.colors
    val progress = exportProgress.progress.coerceIn(0f, 1f)
    val percentage = (progress * 100).toInt()

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("video_export_progress_card"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = colors.glassSurfaceElevated),
        border = BorderStroke(
            1.5.dp,
            Brush.horizontalGradient(
                listOf(
                    ElectricViolet.copy(alpha = 0.7f),
                    NeonCyan.copy(alpha = 0.7f),
                    ViralYellow.copy(alpha = 0.5f)
                )
            )
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            // Header: Status chip + Percentage
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StageIndicatorBadge(stage = exportProgress.stage)

                    Text(
                        text = exportProgress.stage.displayName.uppercase(),
                        color = when (exportProgress.stage) {
                            ExportStage.COMPLETED -> BeastGreen
                            ExportStage.RENDERING_FRAMES -> colors.accentHighlight
                            ExportStage.MUXING_AUDIO, ExportStage.FINALIZING -> colors.accentCyan
                            else -> colors.textSecondary
                        },
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp
                    )
                }

                // Big percentage readout
                Text(
                    text = "$percentage%",
                    color = if (percentage >= 100) BeastGreen else colors.accentHighlight,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Black,
                    modifier = Modifier.testTag("export_percentage_text")
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Pipeline Stepper (Prepare -> Frames -> Audio -> Finalize)
            ExportPipelineStepper(currentStage = exportProgress.stage)

            Spacer(modifier = Modifier.height(16.dp))

            // High-fidelity progress bar
            VideoExportProgressBar(
                progress = progress,
                height = 14.dp,
                isAnimated = exportProgress.isRendering
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Real-time metadata metrics row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Left: Current status message
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f, fill = false)
                ) {
                    Icon(
                        imageVector = if (exportProgress.stage == ExportStage.COMPLETED) {
                            Icons.Default.CheckCircle
                        } else {
                            Icons.Default.HourglassTop
                        },
                        contentDescription = null,
                        tint = if (exportProgress.stage == ExportStage.COMPLETED) BeastGreen else NeonCyan,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = exportProgress.statusMessage,
                        color = TextSecondary,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Right: Frame count or ETA
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (exportProgress.totalFrames > 0 && exportProgress.stage == ExportStage.RENDERING_FRAMES) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = SlateSurfaceVariant,
                            border = BorderStroke(1.dp, SlateBorder)
                        ) {
                            Text(
                                text = "${exportProgress.currentFrame}/${exportProgress.totalFrames} frames",
                                color = TextPrimary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                            )
                        }
                    }

                    if (exportProgress.estimatedRemainingSeconds > 0) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = ElectricViolet.copy(alpha = 0.2f),
                            border = BorderStroke(1.dp, ElectricViolet.copy(alpha = 0.5f))
                        ) {
                            Text(
                                text = "~${exportProgress.estimatedRemainingSeconds}s left",
                                color = ElectricViolet,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Pulsing stage badge dot with subtle ring.
 */
@Composable
private fun StageIndicatorBadge(stage: ExportStage) {
    val infiniteTransition = rememberInfiniteTransition(label = "BadgePulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.9f,
        targetValue = 1.25f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "BadgePulseScale"
    )

    val color = when (stage) {
        ExportStage.COMPLETED -> BeastGreen
        ExportStage.RENDERING_FRAMES -> ViralYellow
        ExportStage.MUXING_AUDIO, ExportStage.FINALIZING -> NeonCyan
        ExportStage.PREPARING -> ElectricViolet
        ExportStage.IDLE -> TextMuted
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.size(16.dp)
    ) {
        if (stage != ExportStage.COMPLETED && stage != ExportStage.IDLE) {
            Box(
                modifier = Modifier
                    .size(16.dp * pulseScale)
                    .clip(CircleShape)
                    .background(color.copy(alpha = 0.25f))
            )
        }
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
    }
}

/**
 * Horizontal pipeline visualizer showing 4 core stages of export.
 */
@Composable
private fun ExportPipelineStepper(currentStage: ExportStage) {
    val steps = listOf(
        PipelineStep("Prepare", Icons.Default.Settings, ExportStage.PREPARING),
        PipelineStep("Frames", Icons.Default.Videocam, ExportStage.RENDERING_FRAMES),
        PipelineStep("Audio", Icons.Default.Audiotrack, ExportStage.MUXING_AUDIO),
        PipelineStep("Finalize", Icons.Default.Movie, ExportStage.FINALIZING)
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        steps.forEachIndexed { index, step ->
            val isCurrent = currentStage == step.stage
            val isPassed = currentStage.stepIndex > step.stage.stepIndex || currentStage == ExportStage.COMPLETED
            val isUpcoming = !isCurrent && !isPassed

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f, fill = index < steps.lastIndex)
            ) {
                // Step Icon Node
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(
                                when {
                                    isPassed -> BeastGreen
                                    isCurrent -> NeonCyan.copy(alpha = 0.25f)
                                    else -> SlateSurfaceVariant
                                }
                            )
                            .border(
                                width = if (isCurrent) 1.5.dp else 1.dp,
                                color = when {
                                    isPassed -> BeastGreen
                                    isCurrent -> NeonCyan
                                    else -> SlateBorder
                                },
                                shape = CircleShape
                            )
                    ) {
                        if (isPassed) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                tint = SlateSurface,
                                modifier = Modifier.size(16.dp)
                            )
                        } else {
                            Icon(
                                imageVector = step.icon,
                                contentDescription = null,
                                tint = if (isCurrent) NeonCyan else TextMuted,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = step.label,
                        color = when {
                            isPassed -> BeastGreen
                            isCurrent -> TextPrimary
                            else -> TextMuted
                        },
                        fontSize = 10.sp,
                        fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal
                    )
                }

                // Connecting line between nodes
                if (index < steps.lastIndex) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(2.dp)
                            .padding(horizontal = 4.dp)
                            .background(
                                if (isPassed) BeastGreen else SlateBorder
                            )
                    )
                }
            }
        }
    }
}

private data class PipelineStep(
    val label: String,
    val icon: ImageVector,
    val stage: ExportStage
)
