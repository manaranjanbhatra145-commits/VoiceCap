package com.example.ui.screens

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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CaptionWord
import com.example.data.model.ChunkDisplayMode
import com.example.ui.MainViewModel
import com.example.ui.components.LiquidGlassCard
import com.example.ui.components.LiquidGlassSurface
import com.example.ui.theme.ViralYellow
import com.example.ui.theme.VoiceCapTheme
import java.util.Locale

@Composable
fun CaptionsEditorScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val colors = VoiceCapTheme.colors
    val words by viewModel.words.collectAsState()
    val captionStyle by viewModel.captionStyle.collectAsState()
    val currentPositionMs by viewModel.player.currentPositionMs.collectAsState()

    var editingWord by remember { mutableStateOf<CaptionWord?>(null) }
    var editTextValue by remember { mutableStateOf("") }

    var isAddingWord by remember { mutableStateOf(false) }
    var addWordText by remember { mutableStateOf("") }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Transparent)
            .padding(horizontal = 16.dp)
            .imePadding(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "SUBTITLE DISPLAY MODE (CAPCUT STYLE)",
                color = colors.textSecondary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ChunkDisplayMode.values().forEach { mode ->
                    val isSelected = (captionStyle.chunkMode == mode)
                    FilterChip(
                        selected = isSelected,
                        onClick = { viewModel.setChunkMode(mode) },
                        label = { Text(mode.label, fontSize = 11.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = colors.accentViolet,
                            selectedLabelColor = Color.White,
                            containerColor = colors.glassChipSurface,
                            labelColor = colors.textPrimary
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            borderColor = colors.glassBorderTop,
                            selectedBorderColor = colors.accentViolet,
                            enabled = true,
                            selected = isSelected
                        ),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "WORD-BY-WORD TIMESTAMPS (${words.size} WORDS)",
                    color = colors.textSecondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )

                OutlinedButton(
                    onClick = { isAddingWord = true },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.accentCyan),
                    modifier = Modifier.testTag("add_word_button")
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Add Word", fontSize = 12.sp)
                }
            }
        }

        if (words.isEmpty()) {
            item {
                LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(text = "🎙️", fontSize = 32.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "No captions generated yet",
                            color = colors.textPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                        Text(
                            text = "Go to the Voice Studio tab and tap Generate to create speech with word-level sync.",
                            color = colors.textSecondary,
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }

        itemsIndexed(words) { index, word ->
            val isCurrent = currentPositionMs in word.startMs..word.endMs

            LiquidGlassCard(
                selected = isCurrent,
                cornerRadius = 14.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("word_item_${word.id}")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (isCurrent) ViralYellow else colors.glassChipSurface,
                        modifier = Modifier.size(28.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "${index + 1}",
                                color = if (isCurrent) Color.Black else colors.textSecondary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = word.text,
                            color = if (isCurrent) colors.accentHighlight else colors.textPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "${formatMs(word.startMs)} → ${formatMs(word.endMs)}",
                                color = colors.textMuted,
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "${word.durationMs}ms",
                                color = colors.accentCyan,
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        LiquidGlassSurface(
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .clickable { viewModel.adjustWordTiming(word.id, -50L) }
                                .padding(horizontal = 6.dp, vertical = 5.dp)
                        ) {
                            Text("-50ms", color = colors.textSecondary, fontSize = 10.sp)
                        }

                        Spacer(modifier = Modifier.width(4.dp))

                        LiquidGlassSurface(
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .clickable { viewModel.adjustWordTiming(word.id, 50L) }
                                .padding(horizontal = 6.dp, vertical = 5.dp)
                        ) {
                            Text("+50ms", color = colors.textSecondary, fontSize = 10.sp)
                        }

                        IconButton(
                            onClick = {
                                editingWord = word
                                editTextValue = word.text
                            },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Edit, contentDescription = "Edit Word", tint = colors.accentCyan, modifier = Modifier.size(16.dp))
                        }

                        IconButton(
                            onClick = { viewModel.deleteWord(word.id) },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete Word", tint = colors.textMuted, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(20.dp)) }
    }

    editingWord?.let { word ->
        AlertDialog(
            onDismissRequest = { editingWord = null },
            title = { Text("Edit Word & Timing", color = colors.textPrimary) },
            text = {
                Column {
                    OutlinedTextField(
                        value = editTextValue,
                        onValueChange = { editTextValue = it },
                        label = { Text("Word Text") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Current timing: ${formatMs(word.startMs)} - ${formatMs(word.endMs)}",
                        color = colors.textSecondary,
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.updateWordText(word.id, editTextValue.trim())
                        editingWord = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.accentViolet)
                ) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { editingWord = null }) {
                    Text("Cancel", color = colors.textSecondary)
                }
            },
            containerColor = colors.glassSurfaceElevated
        )
    }

    if (isAddingWord) {
        AlertDialog(
            onDismissRequest = { isAddingWord = false },
            title = { Text("Add New Word", color = colors.textPrimary) },
            text = {
                OutlinedTextField(
                    value = addWordText,
                    onValueChange = { addWordText = it },
                    label = { Text("Enter Word") },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.addWord(null, addWordText)
                        addWordText = ""
                        isAddingWord = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.accentViolet)
                ) { Text("Add") }
            },
            dismissButton = {
                TextButton(onClick = { isAddingWord = false }) {
                    Text("Cancel", color = colors.textSecondary)
                }
            },
            containerColor = colors.glassSurfaceElevated
        )
    }
}

private fun formatMs(ms: Long): String {
    val totalSeconds = ms / 1000
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    val centis = (ms % 1000) / 10
    return String.format(Locale.US, "%02d:%02d.%02d", minutes, seconds, centis)
}
