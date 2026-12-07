package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Audiotrack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Subtitles
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.export.FileShareHelper
import com.example.ui.MainViewModel
import com.example.ui.components.AudioControlsBar
import com.example.ui.components.LiquidGlassCard
import com.example.ui.components.ReelPreviewCanvas
import com.example.ui.components.VideoExportProgressCard
import com.example.ui.components.WaveformVisualizer
import com.example.ui.theme.ViralYellow
import com.example.ui.theme.VoiceCapTheme
import java.util.Locale

@Composable
fun PreviewExportScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val colors = VoiceCapTheme.colors

    val chunks by viewModel.chunks.collectAsState()
    val style by viewModel.captionStyle.collectAsState()
    val durationMs by viewModel.durationMs.collectAsState()
    val waveform by viewModel.waveform.collectAsState()
    val audioFile by viewModel.audioFile.collectAsState()
    val savedProjects by viewModel.savedProjects.collectAsState()

    val isPlaying by viewModel.player.isPlaying.collectAsState()
    val currentPositionMs by viewModel.player.currentPositionMs.collectAsState()

    val isExportingVideo by viewModel.isExportingVideo.collectAsState()
    val exportProgress by viewModel.exportProgress.collectAsState()
    val exportProgressState by viewModel.exportProgressState.collectAsState()
    val lastExportedVideo by viewModel.lastExportedVideo.collectAsState()

    var showSuccessDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Transparent)
            .padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(4.dp))
            Box(
                modifier = Modifier
                    .widthIn(max = 310.dp)
                    .fillMaxWidth(0.85f)
                    .clip(RoundedCornerShape(24.dp)),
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
        }

        item {
            WaveformVisualizer(
                waveform = waveform,
                currentPositionMs = currentPositionMs,
                durationMs = durationMs,
                onSeek = { viewModel.player.seekTo(it) }
            )
        }

        item {
            AudioControlsBar(
                isPlaying = isPlaying,
                currentPositionMs = currentPositionMs,
                durationMs = durationMs,
                onTogglePlayPause = { viewModel.player.togglePlayPause() },
                onSeek = { viewModel.player.seekTo(it) },
                onReplay = { viewModel.player.seekTo(0L) }
            )
        }

        item {
            Text(
                text = "EXPORT & DOWNLOAD STUDIO",
                color = colors.textSecondary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(6.dp))

            Button(
                onClick = {
                    viewModel.exportVideo(context) { file ->
                        if (file != null) {
                            showSuccessDialog = true
                        }
                    }
                },
                enabled = !isExportingVideo && audioFile != null,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.accentViolet,
                    contentColor = Color.White,
                    disabledContainerColor = colors.divider
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("export_video_button")
            ) {
                if (isExportingVideo) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Rendering MP4 Video (${(exportProgress * 100).toInt()}%)...",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                } else {
                    Icon(imageVector = Icons.Default.Videocam, contentDescription = null, tint = ViralYellow)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Export 9:16 Video (Burned-in Captions)",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            }

            AnimatedVisibility(
                visible = isExportingVideo || exportProgressState.isRendering,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Column {
                    Spacer(modifier = Modifier.height(12.dp))
                    VideoExportProgressCard(
                        exportProgress = exportProgressState,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = { viewModel.exportAudio(context) },
                    enabled = audioFile != null,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.accentCyan),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("download_audio_button")
                ) {
                    Icon(imageVector = Icons.Default.Audiotrack, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Save Audio", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }

                OutlinedButton(
                    onClick = { viewModel.exportSrt(context) },
                    enabled = chunks.isNotEmpty(),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.accentHighlight),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("export_srt_button")
                ) {
                    Icon(imageVector = Icons.Default.Subtitles, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Export SRT", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        if (savedProjects.isNotEmpty()) {
            item {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "SAVED REEL PROJECTS (${savedProjects.size})",
                        color = colors.textSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                }
            }

            items(savedProjects) { project ->
                LiquidGlassCard(
                    cornerRadius = 14.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { viewModel.loadProject(project) }
                        .testTag("project_item_${project.id}")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = colors.glassChipSurface,
                            modifier = Modifier.size(40.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.PlayArrow,
                                    contentDescription = null,
                                    tint = colors.accentCyan,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = project.title,
                                color = colors.textPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                maxLines = 1
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = project.voiceName,
                                    color = colors.accentViolet,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "• ${(project.durationMs / 1000f).formatOneDec()}s",
                                    color = colors.textMuted,
                                    fontSize = 11.sp
                                )
                            }
                        }

                        IconButton(
                            onClick = { viewModel.deleteProject(project) },
                            modifier = Modifier.size(40.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete", tint = colors.textMuted, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(24.dp)) }
    }

    if (showSuccessDialog && lastExportedVideo != null) {
        val video = lastExportedVideo!!
        AlertDialog(
            onDismissRequest = { showSuccessDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = Color(0xFF22C55E),
                    modifier = Modifier.size(40.dp)
                )
            },
            title = {
                Text(
                    text = "Video Exported Successfully!",
                    color = colors.textPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp
                )
            },
            text = {
                Column {
                    Text(
                        text = "Your vertical reel with permanently burned-in synchronized captions has been generated and saved to Movies/VoiceCap.",
                        color = colors.textSecondary,
                        fontSize = 13.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "File size: ${(video.length() / (1024 * 1024f)).formatOneDec()} MB",
                        color = colors.textMuted,
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        FileShareHelper.shareFile(context, video, "video/mp4", "My VoiceCap Reel")
                        showSuccessDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.accentViolet)
                ) {
                    Icon(imageVector = Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Share Reel")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSuccessDialog = false }) {
                    Text("Done", color = colors.textSecondary)
                }
            },
            containerColor = colors.glassSurfaceElevated
        )
    }
}

private fun Float.formatOneDec(): String {
    return String.format(Locale.US, "%.1f", this)
}
