package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.ColorLens
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Subtitles
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.outlined.ColorLens
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.Subtitles
import androidx.compose.material.icons.outlined.Videocam
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.MainViewModel
import com.example.ui.components.AudioControlsBar
import com.example.ui.components.LiquidGlassBackdrop
import com.example.ui.components.LiquidGlassCard
import com.example.ui.components.LiquidGlassSurface
import com.example.ui.components.ReelPreviewCanvas
import com.example.ui.components.WaveformVisualizer
import com.example.ui.theme.BeastGreen
import com.example.ui.theme.VoiceCapTheme

@OptIn(ExperimentalMaterial3Api::class, ExperimentalAnimationApi::class)
@Composable
fun HomeScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val colors = VoiceCapTheme.colors
    val currentTab by viewModel.currentTab.collectAsState()
    val isDarkTheme by viewModel.isDarkTheme.collectAsState()
    val isOnline by viewModel.isOnline.collectAsState()
    val isPlaying by viewModel.player.isPlaying.collectAsState()
    val durationMs by viewModel.durationMs.collectAsState()

    // Android hardware/gesture Back returns from secondary tabs to Voice Studio first
    BackHandler(enabled = currentTab != 0) {
        viewModel.setTab(0)
    }

    val tabs = listOf(
        TabItem("Voice Studio", Icons.Filled.Mic, Icons.Outlined.Mic, "tab_voice"),
        TabItem("Auto Captions", Icons.Filled.Subtitles, Icons.Outlined.Subtitles, "tab_captions"),
        TabItem("Style & Preset", Icons.Filled.ColorLens, Icons.Outlined.ColorLens, "tab_style"),
        TabItem("Reel Export", Icons.Filled.Videocam, Icons.Outlined.Videocam, "tab_export")
    )

    LiquidGlassBackdrop(modifier = modifier.fillMaxSize()) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isMediumOrExpanded = maxWidth >= 600.dp
            val isDesktopSplit = maxWidth >= 860.dp

            Scaffold(
                modifier = Modifier.fillMaxSize(),
                containerColor = Color.Transparent,
                topBar = {
                    TopAppBar(
                        title = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Image(
                                    painter = painterResource(id = R.drawable.ic_app_logo),
                                    contentDescription = "VoiceCap Logo",
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = "Voice",
                                            color = colors.textPrimary,
                                            fontSize = 18.sp,
                                            fontWeight = FontWeight.Black
                                        )
                                        Text(
                                            text = "Cap",
                                            color = colors.accentCyan,
                                            fontSize = 18.sp,
                                            fontWeight = FontWeight.Black
                                        )
                                    }
                                    Text(
                                        text = "Liquid Glass Studio",
                                        color = colors.textMuted,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                        },
                        actions = {
                            // Connectivity indicator pill
                            LiquidGlassSurface(
                                shape = RoundedCornerShape(20.dp),
                                modifier = Modifier
                                    .padding(end = 6.dp)
                                    .testTag("connectivity_pill")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                                ) {
                                    Icon(
                                        imageVector = if (isOnline) Icons.Default.CloudDone else Icons.Default.CloudOff,
                                        contentDescription = if (isOnline) "Online" else "Offline Mode",
                                        tint = if (isOnline) BeastGreen else Color(0xFFF59E0B),
                                        modifier = Modifier.size(14.dp)
                                    )
                                    if (isMediumOrExpanded || !isOnline) {
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = if (isOnline) "Online" else "Offline",
                                            color = colors.textPrimary,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            }

                            // Dark / Light Liquid Glass theme toggle
                            IconButton(
                                onClick = { viewModel.toggleTheme() },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("theme_toggle_button")
                            ) {
                                Icon(
                                    imageVector = if (isDarkTheme) Icons.Default.LightMode else Icons.Default.DarkMode,
                                    contentDescription = if (isDarkTheme) "Switch to Light Theme" else "Switch to Dark Theme",
                                    tint = colors.accentHighlight,
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            if (durationMs > 0L) {
                                Surface(
                                    shape = RoundedCornerShape(20.dp),
                                    color = if (isPlaying) colors.accentViolet else colors.glassChipSurface,
                                    border = BorderStroke(
                                        1.dp,
                                        Brush.horizontalGradient(listOf(colors.glassBorderTop, colors.glassBorderBottom))
                                    ),
                                    modifier = Modifier
                                        .clickable { viewModel.player.togglePlayPause() }
                                        .padding(end = 10.dp)
                                        .testTag("top_preview_chip")
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (isPlaying) Icons.Default.GraphicEq else Icons.Default.PlayArrow,
                                            contentDescription = "Play/Pause",
                                            tint = if (isPlaying) Color.White else colors.accentCyan,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = if (isPlaying) "Playing" else "Preview",
                                            color = if (isPlaying) Color.White else colors.textPrimary,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = colors.glassNavSurface
                        ),
                        windowInsets = WindowInsets.statusBars
                    )
                },
                bottomBar = {
                    if (!isMediumOrExpanded) {
                        Surface(
                            color = colors.glassNavSurface,
                            border = BorderStroke(1.dp, colors.glassBorderTop),
                            modifier = Modifier
                                .fillMaxWidth()
                                .windowInsetsPadding(WindowInsets.navigationBars)
                                .testTag("bottom_nav_bar")
                        ) {
                            NavigationBar(
                                containerColor = Color.Transparent,
                                tonalElevation = 0.dp
                            ) {
                                tabs.forEachIndexed { index, tab ->
                                    val isSelected = (currentTab == index)
                                    NavigationBarItem(
                                        selected = isSelected,
                                        onClick = { viewModel.setTab(index) },
                                        icon = {
                                            Icon(
                                                imageVector = if (isSelected) tab.selectedIcon else tab.unselectedIcon,
                                                contentDescription = tab.title,
                                                modifier = Modifier.size(22.dp)
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = tab.title,
                                                fontSize = 10.sp,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                            )
                                        },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = colors.accentViolet,
                                            selectedTextColor = colors.accentViolet,
                                            unselectedIconColor = colors.textMuted,
                                            unselectedTextColor = colors.textMuted,
                                            indicatorColor = colors.glassSelectedSurface
                                        ),
                                        modifier = Modifier.testTag(tab.tag)
                                    )
                                }
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (isMediumOrExpanded) {
                        Surface(
                            color = colors.glassNavSurface,
                            border = BorderStroke(1.dp, colors.glassBorderTop),
                            modifier = Modifier
                                .fillMaxHeight()
                                .testTag("side_nav_rail")
                        ) {
                            NavigationRail(
                                containerColor = Color.Transparent
                            ) {
                                Spacer(modifier = Modifier.height(12.dp))
                                tabs.forEachIndexed { index, tab ->
                                    val isSelected = (currentTab == index)
                                    NavigationRailItem(
                                        selected = isSelected,
                                        onClick = { viewModel.setTab(index) },
                                        icon = {
                                            Icon(
                                                imageVector = if (isSelected) tab.selectedIcon else tab.unselectedIcon,
                                                contentDescription = tab.title,
                                                modifier = Modifier.size(22.dp)
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = tab.title.split(" ").first(),
                                                fontSize = 11.sp,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                            )
                                        },
                                        colors = NavigationRailItemDefaults.colors(
                                            selectedIconColor = colors.accentViolet,
                                            selectedTextColor = colors.accentViolet,
                                            unselectedIconColor = colors.textMuted,
                                            unselectedTextColor = colors.textMuted,
                                            indicatorColor = colors.glassSelectedSurface
                                        ),
                                        modifier = Modifier.testTag(tab.tag)
                                    )
                                }
                            }
                        }
                    }

                    if (isDesktopSplit && currentTab != 3) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .weight(1.15f)
                                    .fillMaxHeight()
                            ) {
                                TabContentSwitch(currentTab = currentTab, viewModel = viewModel)
                            }

                            DesktopLiveStagePane(
                                viewModel = viewModel,
                                modifier = Modifier
                                    .weight(0.85f)
                                    .fillMaxHeight()
                                    .padding(vertical = 12.dp)
                            )
                        }
                    } else {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.TopCenter
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .widthIn(max = 760.dp)
                            ) {
                                TabContentSwitch(currentTab = currentTab, viewModel = viewModel)
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalAnimationApi::class)
@Composable
private fun TabContentSwitch(
    currentTab: Int,
    viewModel: MainViewModel
) {
    AnimatedContent(
        targetState = currentTab,
        transitionSpec = { fadeIn() togetherWith fadeOut() },
        label = "tab_content_transition"
    ) { targetTab ->
        when (targetTab) {
            0 -> VoiceStudioScreen(viewModel = viewModel)
            1 -> CaptionsEditorScreen(viewModel = viewModel)
            2 -> StyleScreen(viewModel = viewModel)
            3 -> PreviewExportScreen(viewModel = viewModel)
        }
    }
}

@Composable
private fun DesktopLiveStagePane(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val colors = VoiceCapTheme.colors
    val chunks by viewModel.chunks.collectAsState()
    val style by viewModel.captionStyle.collectAsState()
    val durationMs by viewModel.durationMs.collectAsState()
    val waveform by viewModel.waveform.collectAsState()
    val isPlaying by viewModel.player.isPlaying.collectAsState()
    val currentPositionMs by viewModel.player.currentPositionMs.collectAsState()

    LiquidGlassCard(
        modifier = modifier,
        elevated = true,
        cornerRadius = 24.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "LIVE 9:16 REEL STAGE",
                    color = colors.textSecondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(if (isPlaying) BeastGreen else colors.accentCyan)
                )
            }

            Box(
                modifier = Modifier.widthIn(max = 270.dp),
                contentAlignment = Alignment.Center
            ) {
                ReelPreviewCanvas(
                    chunks = chunks,
                    currentPositionMs = currentPositionMs,
                    durationMs = durationMs,
                    style = style,
                    isPlaying = isPlaying,
                    onTogglePlayPause = { viewModel.player.togglePlayPause() }
                )
            }

            WaveformVisualizer(
                waveform = waveform,
                currentPositionMs = currentPositionMs,
                durationMs = durationMs,
                onSeek = { viewModel.player.seekTo(it) }
            )

            AudioControlsBar(
                isPlaying = isPlaying,
                currentPositionMs = currentPositionMs,
                durationMs = durationMs,
                onTogglePlayPause = { viewModel.player.togglePlayPause() },
                onSeek = { viewModel.player.seekTo(it) },
                onReplay = { viewModel.player.seekTo(0L) }
            )
        }
    }
}

private data class TabItem(
    val title: String,
    val selectedIcon: androidx.compose.ui.graphics.vector.ImageVector,
    val unselectedIcon: androidx.compose.ui.graphics.vector.ImageVector,
    val tag: String
)
