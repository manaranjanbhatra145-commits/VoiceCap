package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.VoiceCategory
import com.example.data.model.VoiceDeliveryTone
import com.example.data.model.VoicePersona
import com.example.ui.MainViewModel
import com.example.ui.components.LiquidGlassCard
import com.example.ui.components.LiquidGlassSurface
import com.example.ui.theme.ViralYellow
import com.example.ui.theme.VoiceCapTheme
import java.util.Locale

@Composable
fun VoiceStudioScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val colors = VoiceCapTheme.colors
    val inputText by viewModel.inputText.collectAsState()
    val selectedPersona by viewModel.selectedPersona.collectAsState()
    val selectedTone by viewModel.selectedTone.collectAsState()
    val speechRate by viewModel.speechRate.collectAsState()
    val speechPitch by viewModel.speechPitch.collectAsState()
    val isGenerating by viewModel.isGenerating.collectAsState()
    val statusMessage by viewModel.statusMessage.collectAsState()

    val clipboardManager = LocalClipboardManager.current
    var selectedCategory by remember { mutableStateOf(VoiceCategory.BOY_CREATORS) }

    val viralTemplates = listOf(
        Pair("🔥 Ghar Ka Ladka", "Aur main ghar ka vo ladka hun jiske bahar jaate hi ghar walon ki 50 se 100 calls aane lagengi... lekin agar main ghar mein hi rahun toh koi paani tak bhi nahi poochhega! Faahhhh!"),
        Pair("📞 Sarcastic Calls", "Ghar se bahar jaate hi aise call karenge jaise meri vajah se koi bahut hi important kaam ruka pada hai... Agar aapke saath bhi aisa hota hai toh follow karke comment karo!"),
        Pair("🎒 College Exams", "Assignments submit karne ka last date kal hai, aur maine abhi tak subject ka syllabus bhi nahi dekha hai!"),
        Pair("🎮 3 AM Gamer", "Bro ek round aur bolke main raat ke teen baje tak rank push kar raha tha... and guess what? Rank drop ho gaya aur subah 8 AM lecture hai!"),
        Pair("🚀 Tech Hacks", "Save this reel right now! These 3 AI websites will literally do your college homework and assignments in 10 seconds."),
        Pair("⚡ Viral Reel Hook", "Stop scrolling! If you want to create viral short-form videos with animated CapCut captions, here is the secret formula.")
    )

    val filteredPersonas = remember(selectedCategory) {
        when (selectedCategory) {
            VoiceCategory.BOY_CREATORS -> VoicePersona.ALL.filter { it.isBoyVoice }
            VoiceCategory.ALL -> VoicePersona.ALL
            VoiceCategory.VIRAL_REEL -> VoicePersona.ALL.filter { it.category == VoiceCategory.VIRAL_REEL }
            VoiceCategory.GEMINI_AI -> VoicePersona.ALL.filter { it.isGeminiVoice }
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Transparent)
            .padding(horizontal = 16.dp)
            .imePadding(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "VIRAL REEL HOOK TEMPLATES",
                color = colors.textSecondary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(viralTemplates) { (title, script) ->
                    LiquidGlassSurface(
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .clickable { viewModel.setInputText(script) }
                            .testTag("template_chip")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = title,
                                color = colors.accentHighlight,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // Text Input Card
        item {
            LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Script / Spoken Text",
                            color = colors.textPrimary,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp
                        )
                        Row {
                            IconButton(
                                onClick = {
                                    clipboardManager.getText()?.text?.let { viewModel.setInputText(it) }
                                },
                                modifier = Modifier.size(40.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ContentPaste,
                                    contentDescription = "Paste",
                                    tint = colors.accentCyan,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            IconButton(
                                onClick = { viewModel.setInputText("") },
                                modifier = Modifier.size(40.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Clear,
                                    contentDescription = "Clear",
                                    tint = colors.textMuted,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = inputText,
                        onValueChange = { viewModel.setInputText(it) },
                        placeholder = { Text("Type or paste your video script here...", color = colors.textMuted) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(130.dp)
                            .testTag("script_input_field"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = colors.accentViolet,
                            unfocusedBorderColor = colors.glassBorderTop,
                            focusedTextColor = colors.textPrimary,
                            unfocusedTextColor = colors.textPrimary,
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent
                        ),
                        shape = RoundedCornerShape(12.dp)
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${inputText.split("\\s+".toRegex()).filter { it.isNotBlank() }.size} words",
                            color = colors.textSecondary,
                            fontSize = 11.sp
                        )
                        Text(
                            text = "${inputText.length} characters",
                            color = colors.textSecondary,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }

        // Voice Persona Selector with Category Tabs
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "AI VOICE PERSONAS (${filteredPersonas.size})",
                    color = colors.textSecondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )

                if (selectedCategory == VoiceCategory.BOY_CREATORS) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = colors.badgeBg,
                        border = BorderStroke(1.dp, colors.accentViolet.copy(alpha = 0.55f))
                    ) {
                        Text(
                            text = "🔥 14 Boy Voices Available",
                            color = colors.accentHighlight,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(VoiceCategory.values()) { category ->
                    val isCatSelected = selectedCategory == category
                    FilterChip(
                        selected = isCatSelected,
                        onClick = { selectedCategory = category },
                        label = {
                            Text(
                                text = category.label,
                                fontSize = 12.sp,
                                fontWeight = if (isCatSelected) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = colors.accentViolet,
                            selectedLabelColor = Color.White,
                            containerColor = colors.glassChipSurface,
                            labelColor = colors.textSecondary
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            borderColor = colors.glassBorderTop,
                            selectedBorderColor = colors.accentViolet,
                            enabled = true,
                            selected = isCatSelected
                        ),
                        shape = RoundedCornerShape(10.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(filteredPersonas) { persona ->
                    val isSelected = (persona.id == selectedPersona.id)
                    LiquidGlassCard(
                        selected = isSelected,
                        cornerRadius = 18.dp,
                        modifier = Modifier
                            .width(215.dp)
                            .clickable { viewModel.setPersona(persona) }
                            .testTag("voice_card_${persona.id}")
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(Color(persona.avatarColor)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = if (persona.isBoyVoice) "👦" else persona.name.take(1),
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp
                                    )
                                }

                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (persona.isGeminiVoice) colors.accentViolet.copy(alpha = 0.2f) else colors.glassChipSurface,
                                    border = BorderStroke(
                                        0.75.dp,
                                        if (persona.isGeminiVoice) colors.accentCyan.copy(alpha = 0.5f) else colors.accentHighlight.copy(alpha = 0.5f)
                                    )
                                ) {
                                    Text(
                                        text = persona.badge,
                                        color = if (persona.isGeminiVoice) colors.accentCyan else colors.accentHighlight,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Text(
                                text = persona.name,
                                color = colors.textPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(vertical = 3.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = colors.accentCyan.copy(alpha = 0.14f),
                                    border = BorderStroke(0.5.dp, colors.accentCyan.copy(alpha = 0.4f))
                                ) {
                                    Text(
                                        text = persona.vibeTag,
                                        color = colors.accentCyan,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                    )
                                }

                                if (persona.preferredLocale == "hi-IN") {
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "🇮🇳 Hindi/Hinglish",
                                        color = colors.textMuted,
                                        fontSize = 10.sp
                                    )
                                }
                            }

                            Text(
                                text = persona.roleDesc,
                                color = colors.textSecondary,
                                fontSize = 11.sp,
                                maxLines = 2,
                                lineHeight = 14.sp
                            )

                            if (persona.sampleQuote.isNotBlank()) {
                                Spacer(modifier = Modifier.height(10.dp))
                                LiquidGlassSurface(
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            viewModel.setPersona(persona)
                                            viewModel.setInputText(persona.sampleQuote)
                                        }
                                        .testTag("try_sample_${persona.id}")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        Text(
                                            text = "⚡ Try Sample Script",
                                            color = colors.accentHighlight,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Delivery Tone Selector
        item {
            Text(
                text = "EMOTIONAL DELIVERY & TONE",
                color = colors.textSecondary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(VoiceDeliveryTone.ALL) { tone ->
                    val isSelected = (tone.id == selectedTone.id)
                    FilterChip(
                        selected = isSelected,
                        onClick = { viewModel.setTone(tone) },
                        label = { Text("${tone.iconEmoji} ${tone.label}") },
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
                        shape = RoundedCornerShape(12.dp)
                    )
                }
            }
        }

        // Voice Controls (Speed & Pitch)
        item {
            LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.Speed, contentDescription = null, tint = colors.accentCyan, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = "Speed / Speech Rate", color = colors.textPrimary, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        }
                        Text(
                            text = String.format(Locale.US, "%.2fx", speechRate),
                            color = colors.accentCyan,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                    Slider(
                        value = speechRate,
                        onValueChange = { viewModel.setSpeed(it) },
                        valueRange = 0.5f..2.0f,
                        colors = SliderDefaults.colors(thumbColor = colors.accentCyan, activeTrackColor = colors.accentCyan),
                        modifier = Modifier.testTag("speed_slider")
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.Tune, contentDescription = null, tint = colors.accentHighlight, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = "Pitch / Vocal Depth", color = colors.textPrimary, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        }
                        Text(
                            text = String.format(Locale.US, "%.2fx", speechPitch),
                            color = colors.accentHighlight,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                    Slider(
                        value = speechPitch,
                        onValueChange = { viewModel.setPitch(it) },
                        valueRange = 0.5f..1.5f,
                        colors = SliderDefaults.colors(thumbColor = colors.accentHighlight, activeTrackColor = colors.accentHighlight),
                        modifier = Modifier.testTag("pitch_slider")
                    )
                }
            }
        }

        // Generate Action Button
        item {
            Button(
                onClick = { viewModel.generateVoiceAndCaptions() },
                enabled = !isGenerating && inputText.isNotBlank(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("generate_voice_button"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.accentViolet,
                    contentColor = Color.White,
                    disabledContainerColor = colors.divider
                )
            ) {
                if (isGenerating) {
                    CircularProgressIndicator(
                        color = Color.White,
                        modifier = Modifier.size(24.dp),
                        strokeWidth = 2.dp
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("Generating Expressive AI Speech...", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                } else {
                    Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = null, tint = ViralYellow)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("Generate Voice & Auto Captions", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }
            }
        }

        if (!statusMessage.isNullOrEmpty()) {
            item {
                LiquidGlassSurface(
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "✨", fontSize = 16.sp)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = statusMessage ?: "",
                            color = colors.textSecondary,
                            fontSize = 12.sp,
                            lineHeight = 16.sp
                        )
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(20.dp)) }
    }
}
