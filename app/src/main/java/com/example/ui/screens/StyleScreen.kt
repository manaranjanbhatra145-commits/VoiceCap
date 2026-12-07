package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ColorLens
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.VerticalAlignBottom
import androidx.compose.material.icons.filled.VerticalAlignCenter
import androidx.compose.material.icons.filled.VerticalAlignTop
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AnimationEffectType
import com.example.data.model.BackgroundBoxStyle
import com.example.data.model.CaptionStyle
import com.example.ui.MainViewModel
import com.example.ui.components.LiquidGlassCard
import com.example.ui.theme.ViralYellow
import com.example.ui.theme.VoiceCapTheme

@Composable
fun StyleScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val colors = VoiceCapTheme.colors
    val style by viewModel.captionStyle.collectAsState()

    val activeColors = listOf(
        "#FFE600" to "CapCut Yellow",
        "#00F5D4" to "Neon Cyan",
        "#EC4899" to "Hot Pink",
        "#22C55E" to "Beast Green",
        "#FF3D00" to "Flame Red",
        "#A855F7" to "Electric Violet",
        "#FFFFFF" to "Pure White"
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Transparent)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "VIRAL CAPTION PRESETS",
                color = colors.textSecondary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(CaptionStyle.PRESETS) { preset ->
                    val isSelected = (preset.presetName == style.presetName)
                    LiquidGlassCard(
                        selected = isSelected,
                        cornerRadius = 16.dp,
                        modifier = Modifier
                            .width(160.dp)
                            .clickable { viewModel.setStyle(preset) }
                            .testTag("preset_${preset.presetName}")
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                val dotColor = try { Color(android.graphics.Color.parseColor(preset.activeWordColorHex)) } catch (e: Exception) { ViralYellow }
                                Box(
                                    modifier = Modifier
                                        .size(16.dp)
                                        .clip(CircleShape)
                                        .background(dotColor)
                                )
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = null,
                                        tint = colors.accentViolet,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = preset.presetName,
                                color = colors.textPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                            Text(
                                text = "${preset.chunkMode.label.take(12)}...",
                                color = colors.textSecondary,
                                fontSize = 10.sp
                            )
                        }
                    }
                }
            }
        }

        // Active Word Highlight Color
        item {
            LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.ColorLens, contentDescription = null, tint = colors.accentHighlight, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Active Word Highlight Color",
                            color = colors.textPrimary,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        activeColors.forEach { (hex, name) ->
                            val color = Color(android.graphics.Color.parseColor(hex))
                            val isSelected = (style.activeWordColorHex.equals(hex, ignoreCase = true))

                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(color)
                                    .border(
                                        width = if (isSelected) 3.dp else 1.dp,
                                        color = if (isSelected) colors.textPrimary else colors.glassBorderTop,
                                        shape = CircleShape
                                    )
                                    .clickable {
                                        viewModel.updateStyle { it.copy(activeWordColorHex = hex) }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = name,
                                        tint = if (hex == "#FFFFFF" || hex == "#FFE600") Color.Black else Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Typography & Size Sliders
        item {
            LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.FormatSize, contentDescription = null, tint = colors.accentCyan, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = "Font Size", color = colors.textPrimary, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        }
                        Text(text = "${style.fontSizeSp}sp", color = colors.accentCyan, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                    Slider(
                        value = style.fontSizeSp.toFloat(),
                        onValueChange = { viewModel.updateStyle { s -> s.copy(fontSizeSp = it.toInt()) } },
                        valueRange = 20f..44f,
                        colors = SliderDefaults.colors(thumbColor = colors.accentCyan, activeTrackColor = colors.accentCyan),
                        modifier = Modifier.testTag("font_size_slider")
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "Outline Stroke Width", color = colors.textPrimary, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        Text(text = "${style.strokeWidthDp.toInt()}dp", color = colors.textSecondary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                    Slider(
                        value = style.strokeWidthDp,
                        onValueChange = { viewModel.updateStyle { s -> s.copy(strokeWidthDp = it) } },
                        valueRange = 0f..12f,
                        colors = SliderDefaults.colors(thumbColor = colors.accentViolet, activeTrackColor = colors.accentViolet)
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "ALL CAPS (Viral Format)", color = colors.textPrimary, fontSize = 13.sp)
                        Switch(
                            checked = style.isAllCaps,
                            onCheckedChange = { viewModel.updateStyle { s -> s.copy(isAllCaps = it) } },
                            colors = SwitchDefaults.colors(checkedThumbColor = colors.accentCyan, checkedTrackColor = colors.accentViolet)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "Ultra Bold Font", color = colors.textPrimary, fontSize = 13.sp)
                        Switch(
                            checked = style.isBold,
                            onCheckedChange = { viewModel.updateStyle { s -> s.copy(isBold = it) } },
                            colors = SwitchDefaults.colors(checkedThumbColor = colors.accentCyan, checkedTrackColor = colors.accentViolet)
                        )
                    }
                }
            }
        }

        // Caption Vertical Position
        item {
            LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(text = "CAPTION VERTICAL POSITION", color = colors.textSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = (style.positionYRatio < 0.35f),
                            onClick = { viewModel.updateStyle { it.copy(positionYRatio = 0.25f) } },
                            label = { Text("Top") },
                            leadingIcon = { Icon(Icons.Default.VerticalAlignTop, contentDescription = null, modifier = Modifier.size(16.dp)) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = colors.accentViolet, selectedLabelColor = Color.White),
                            modifier = Modifier.weight(1f)
                        )
                        FilterChip(
                            selected = (style.positionYRatio in 0.35f..0.60f),
                            onClick = { viewModel.updateStyle { it.copy(positionYRatio = 0.50f) } },
                            label = { Text("Center") },
                            leadingIcon = { Icon(Icons.Default.VerticalAlignCenter, contentDescription = null, modifier = Modifier.size(16.dp)) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = colors.accentViolet, selectedLabelColor = Color.White),
                            modifier = Modifier.weight(1f)
                        )
                        FilterChip(
                            selected = (style.positionYRatio > 0.60f),
                            onClick = { viewModel.updateStyle { it.copy(positionYRatio = 0.72f) } },
                            label = { Text("Lower 3rd") },
                            leadingIcon = { Icon(Icons.Default.VerticalAlignBottom, contentDescription = null, modifier = Modifier.size(16.dp)) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = colors.accentViolet, selectedLabelColor = Color.White),
                            modifier = Modifier.weight(1.2f)
                        )
                    }

                    Slider(
                        value = style.positionYRatio,
                        onValueChange = { viewModel.updateStyle { s -> s.copy(positionYRatio = it) } },
                        valueRange = 0.15f..0.85f,
                        colors = SliderDefaults.colors(thumbColor = colors.accentHighlight, activeTrackColor = colors.accentHighlight)
                    )
                }
            }
        }

        // Animation Effect & Background Box
        item {
            LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(text = "ANIMATION EFFECT ON ACTIVE WORD", color = colors.textSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(AnimationEffectType.values()) { effect ->
                            val isSelected = (style.animationEffect == effect)
                            FilterChip(
                                selected = isSelected,
                                onClick = { viewModel.updateStyle { it.copy(animationEffect = effect) } },
                                label = { Text(effect.name.replace("_", " ")) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = colors.accentViolet,
                                    selectedLabelColor = Color.White,
                                    containerColor = colors.glassChipSurface,
                                    labelColor = colors.textPrimary
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(text = "BACKGROUND BOX CONTAINER", color = colors.textSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(BackgroundBoxStyle.values()) { bgStyle ->
                            val isSelected = (style.backgroundStyle == bgStyle)
                            FilterChip(
                                selected = isSelected,
                                onClick = { viewModel.updateStyle { it.copy(backgroundStyle = bgStyle) } },
                                label = { Text(bgStyle.name.replace("_", " ")) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = colors.accentViolet,
                                    selectedLabelColor = Color.White,
                                    containerColor = colors.glassChipSurface,
                                    labelColor = colors.textPrimary
                                )
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(20.dp)) }
    }
}
