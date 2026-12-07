package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.AnimationEffectType
import com.example.data.model.BackgroundBoxStyle
import com.example.data.model.CaptionChunk
import com.example.data.model.CaptionStyle
import com.example.data.model.CaptionWord
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.ViralYellow

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ReelPreviewCanvas(
    chunks: List<CaptionChunk>,
    currentPositionMs: Long,
    durationMs: Long,
    style: CaptionStyle,
    isPlaying: Boolean,
    onTogglePlayPause: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Find currently active chunk
    val activeChunk = chunks.find { currentPositionMs in it.startMs..it.endMs }
        ?: chunks.filter { it.startMs <= currentPositionMs }.lastOrNull()
        ?: chunks.firstOrNull()

    val activeColor = try { Color(android.graphics.Color.parseColor(style.activeWordColorHex)) } catch (e: Exception) { ViralYellow }
    val inactiveColor = try { Color(android.graphics.Color.parseColor(style.inactiveWordColorHex)) } catch (e: Exception) { Color.White }
    val strokeColor = try { Color(android.graphics.Color.parseColor(style.strokeColorHex)) } catch (e: Exception) { Color.Black }
    val bgColor = try { Color(android.graphics.Color.parseColor(style.backgroundColorHex)) } catch (e: Exception) { Color(0x66000000) }

    Box(
        modifier = modifier
            .aspectRatio(9f / 16f)
            .clip(RoundedCornerShape(24.dp))
            .border(2.dp, Brush.verticalGradient(listOf(ElectricViolet.copy(alpha = 0.6f), NeonCyan.copy(alpha = 0.4f))), RoundedCornerShape(24.dp))
            .background(Color(0xFF0A0D14))
            .clickable { onTogglePlayPause() }
            .testTag("reel_preview_canvas")
    ) {
        // Background Artwork
        Image(
            painter = painterResource(id = R.drawable.bg_cinematic_mesh),
            contentDescription = "Cinematic video background",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        // Gradient overlay for visual depth
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0x88000000),
                            Color.Transparent,
                            Color(0xAA000000)
                        )
                    )
                )
        )

        // Top Status Header (Reel style)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color(0x66000000))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(if (isPlaying) Color(0xFF22C55E) else Color(0xFFEF4444))
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "9:16 REEL",
                    color = Color.White,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color(0x66000000))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.GraphicEq,
                    contentDescription = null,
                    tint = NeonCyan,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "${(currentPositionMs / 1000f).formatOneDec()}s / ${(durationMs / 1000f).formatOneDec()}s",
                    color = Color.White,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        // Synchronized Animated Captions Layer
        if (activeChunk != null && activeChunk.words.isNotEmpty()) {
            val yOffsetRatio = style.positionYRatio.coerceIn(0.2f, 0.85f)

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp),
                contentAlignment = Alignment.TopCenter
            ) {
                // Position vertically according to style.positionYRatio
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .offset(y = (yOffsetRatio * 420).dp),
                    contentAlignment = Alignment.Center
                ) {
                    val boxShape = when (style.backgroundStyle) {
                        BackgroundBoxStyle.ROUNDED_PILL -> RoundedCornerShape(28.dp)
                        BackgroundBoxStyle.FULL_BAR -> RoundedCornerShape(0.dp)
                        BackgroundBoxStyle.TRANSLUCENT_DARK -> RoundedCornerShape(16.dp)
                        BackgroundBoxStyle.NONE -> RoundedCornerShape(0.dp)
                    }

                    Box(
                        modifier = Modifier
                            .then(
                                if (style.backgroundStyle != BackgroundBoxStyle.NONE) {
                                    Modifier
                                        .clip(boxShape)
                                        .background(bgColor)
                                        .padding(horizontal = 16.dp, vertical = 10.dp)
                                } else {
                                    Modifier
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        FlowRow(
                            horizontalArrangement = Arrangement.Center,
                            verticalArrangement = Arrangement.Center,
                            maxItemsInEachRow = 4
                        ) {
                            activeChunk.words.forEach { word ->
                                val isCurrentWord = currentPositionMs in word.startMs..word.endMs

                                val scaleTarget = if (isCurrentWord) {
                                    when (style.animationEffect) {
                                        AnimationEffectType.BOUNCE -> 1.22f
                                        AnimationEffectType.POP_SCALE -> 1.15f
                                        AnimationEffectType.FADE -> 1.05f
                                        AnimationEffectType.NONE -> 1.0f
                                    }
                                } else {
                                    1.0f
                                }

                                val animatedScale by animateFloatAsState(
                                    targetValue = scaleTarget,
                                    animationSpec = spring(
                                        dampingRatio = Spring.DampingRatioMediumBouncy,
                                        stiffness = Spring.StiffnessLow
                                    ),
                                    label = "word_scale_${word.id}"
                                )

                                val displayText = if (style.isAllCaps) word.text.uppercase() else word.text

                                Box(
                                    modifier = Modifier
                                        .padding(horizontal = 4.dp, vertical = 2.dp)
                                        .scale(animatedScale)
                                ) {
                                    // Stroke outline text (if enabled)
                                    if (style.strokeWidthDp > 0f) {
                                        Text(
                                            text = displayText,
                                            fontSize = style.fontSizeSp.sp,
                                            fontWeight = if (style.isBold) FontWeight.Black else FontWeight.Normal,
                                            textAlign = TextAlign.Center,
                                            style = TextStyle(
                                                color = strokeColor,
                                                drawStyle = Stroke(width = style.strokeWidthDp * 2.5f)
                                            )
                                        )
                                    }

                                    // Main filled text (dynamically highlighted active word!)
                                    Text(
                                        text = displayText,
                                        fontSize = style.fontSizeSp.sp,
                                        fontWeight = if (style.isBold) FontWeight.Black else FontWeight.Normal,
                                        color = if (isCurrentWord) activeColor else inactiveColor,
                                        textAlign = TextAlign.Center,
                                        style = TextStyle(
                                            shadow = if (style.shadowColorHex != "#00000000") {
                                                Shadow(
                                                    color = if (isCurrentWord) activeColor.copy(alpha = 0.5f) else Color.Black,
                                                    offset = Offset(2f, 4f),
                                                    blurRadius = 8f
                                                )
                                            } else {
                                                null
                                            }
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Center Play/Pause indicator icon when paused
        if (!isPlaying) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(Color(0x88000000))
                    .align(Alignment.Center),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.PlayArrow,
                    contentDescription = "Play",
                    tint = Color.White,
                    modifier = Modifier.size(36.dp)
                )
            }
        }
    }
}

private fun Float.formatOneDec(): String {
    return String.format(java.util.Locale.US, "%.1f", this)
}
