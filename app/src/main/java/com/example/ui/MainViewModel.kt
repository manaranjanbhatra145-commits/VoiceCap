package com.example.ui

import android.app.Application
import android.content.Context
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.captions.CaptionSynchronizer
import com.example.captions.SrtExporter
import com.example.data.db.AppDatabase
import com.example.data.db.ProjectEntity
import com.example.data.model.CaptionChunk
import com.example.data.model.CaptionStyle
import com.example.data.model.CaptionWord
import com.example.data.model.ChunkDisplayMode
import com.example.data.model.ExportStage
import com.example.data.model.VideoExportProgress
import com.example.data.model.VoiceDeliveryTone
import com.example.data.model.VoicePersona
import com.example.export.FileShareHelper
import com.example.export.VideoExporter
import com.example.tts.AudioPlayerManager
import com.example.tts.TTSManager
import com.example.util.NetworkMonitor
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.UUID

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getInstance(application)
    private val projectDao = db.projectDao()
    private val prefs = application.getSharedPreferences("voicecap_prefs", Context.MODE_PRIVATE)
    private val networkMonitor = NetworkMonitor(application)

    val ttsManager = TTSManager(application)
    val player = AudioPlayerManager(viewModelScope)

    // Cross-Platform Theme & Connectivity State
    val isDarkTheme = MutableStateFlow(prefs.getBoolean("dark_theme", true))
    val isOnline: StateFlow<Boolean> = networkMonitor.isOnline

    // UI Input State
    val inputText = MutableStateFlow("Aur main ghar ka vo ladka hun jiske bahar jaate hi ghar walon ki 50 se 100 calls aane lagengi... lekin agar main ghar mein hi rahun toh koi paani tak bhi nahi poochhega! Faahhhh!")
    val selectedPersona = MutableStateFlow(VoicePersona.ALL.first())
    val selectedTone = MutableStateFlow(VoiceDeliveryTone.ALL.first())
    val speechRate = MutableStateFlow(VoicePersona.ALL.first().defaultRate)
    val speechPitch = MutableStateFlow(VoicePersona.ALL.first().defaultPitch)

    // Style & Captions State
    val captionStyle = MutableStateFlow(CaptionStyle.PRESETS.first())
    val words = MutableStateFlow<List<CaptionWord>>(emptyList())
    val chunks = MutableStateFlow<List<CaptionChunk>>(emptyList())

    // Synthesis & Audio State
    val isGenerating = MutableStateFlow(false)
    val statusMessage = MutableStateFlow<String?>("Ready to generate expressive AI voiceover & captions")
    val audioFile = MutableStateFlow<File?>(null)
    val durationMs = MutableStateFlow(0L)
    val waveform = MutableStateFlow<List<Float>>(emptyList())
    val engineUsed = MutableStateFlow<String?>(null)

    // Export State
    val isExportingVideo = MutableStateFlow(false)
    val exportProgress = MutableStateFlow(0f)
    val exportProgressState = MutableStateFlow(VideoExportProgress())
    val lastExportedVideo = MutableStateFlow<File?>(null)

    // Current Navigation Tab (0 = Voice, 1 = Captions, 2 = Style, 3 = Preview & Export)
    val currentTab = MutableStateFlow(0)

    val savedProjects: StateFlow<List<ProjectEntity>> = projectDao.getAllProjects()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    init {
        // Automatically perform initial synthesis so the user is immediately greeted with an active, functional reel!
        viewModelScope.launch {
            ttsManager.awaitInitialization()
            generateVoiceAndCaptions()
        }
    }

    fun toggleTheme() {
        val next = !isDarkTheme.value
        isDarkTheme.value = next
        prefs.edit().putBoolean("dark_theme", next).apply()
    }

    fun setInputText(text: String) {
        inputText.value = text
    }

    fun setPersona(persona: VoicePersona) {
        selectedPersona.value = persona
        speechRate.value = persona.defaultRate
        speechPitch.value = persona.defaultPitch
    }

    fun setTone(tone: VoiceDeliveryTone) {
        selectedTone.value = tone
    }

    fun setSpeed(rate: Float) {
        speechRate.value = rate
    }

    fun setPitch(pitch: Float) {
        speechPitch.value = pitch
    }

    fun setStyle(style: CaptionStyle) {
        captionStyle.value = style
        // Re-chunk if chunk mode changed
        updateChunks()
    }

    fun updateStyle(transform: (CaptionStyle) -> CaptionStyle) {
        captionStyle.value = transform(captionStyle.value)
        updateChunks()
    }

    fun setTab(index: Int) {
        currentTab.value = index
    }

    fun generateVoiceAndCaptions() {
        val text = inputText.value.trim()
        if (text.isEmpty()) {
            statusMessage.value = "Please enter some text to generate voice."
            return
        }

        viewModelScope.launch {
            isGenerating.value = true
            statusMessage.value = "Synthesizing voice & aligning caption timestamps..."
            player.pause()

            val result = ttsManager.synthesizeSpeech(
                text = text,
                persona = selectedPersona.value,
                baseRate = speechRate.value,
                basePitch = speechPitch.value,
                tone = selectedTone.value
            )

            isGenerating.value = false

            result.onSuccess { synthesis ->
                audioFile.value = synthesis.audioFile
                durationMs.value = synthesis.durationMs
                words.value = synthesis.words
                waveform.value = synthesis.waveform
                engineUsed.value = synthesis.engineUsed
                updateChunks()

                player.loadAudio(synthesis.audioFile)
                statusMessage.value = synthesis.note ?: "Generated speech (${synthesis.durationMs / 1000f}s) via ${synthesis.engineUsed}"

                // Save to local project history automatically
                saveCurrentProject()
            }.onFailure { err ->
                Log.e("MainViewModel", "Synthesis error: ${err.message}", err)
                statusMessage.value = "Voice generation error: ${err.localizedMessage ?: "Unknown error"}"
            }
        }
    }

    private fun updateChunks() {
        val currentWords = words.value
        chunks.value = CaptionSynchronizer.groupIntoChunks(currentWords, captionStyle.value.chunkMode)
    }

    fun updateWordText(wordId: String, newText: String) {
        val current = words.value.toMutableList()
        val idx = current.indexOfFirst { it.id == wordId }
        if (idx != -1) {
            current[idx] = current[idx].copy(text = newText)
            words.value = current
            updateChunks()
        }
    }

    fun adjustWordTiming(wordId: String, deltaMs: Long) {
        val current = words.value.toMutableList()
        val idx = current.indexOfFirst { it.id == wordId }
        if (idx != -1) {
            val w = current[idx]
            val newStart = (w.startMs + deltaMs).coerceAtLeast(0L)
            val newEnd = (w.endMs + deltaMs).coerceAtLeast(newStart + 40L)
            current[idx] = w.copy(startMs = newStart, endMs = newEnd)
            words.value = current
            updateChunks()
        }
    }

    fun deleteWord(wordId: String) {
        val current = words.value.filter { it.id != wordId }
        words.value = current
        updateChunks()
    }

    fun addWord(afterWordId: String?, newText: String) {
        if (newText.isBlank()) return
        val current = words.value.toMutableList()
        val idx = if (afterWordId != null) current.indexOfFirst { it.id == afterWordId } else current.lastIndex

        val prevEnd = if (idx >= 0 && idx < current.size) current[idx].endMs else 0L
        val newWord = CaptionWord(
            id = UUID.randomUUID().toString(),
            text = newText.trim(),
            startMs = prevEnd + 20L,
            endMs = prevEnd + 400L
        )

        if (idx >= 0 && idx < current.size) {
            current.add(idx + 1, newWord)
        } else {
            current.add(newWord)
        }
        words.value = current
        updateChunks()
    }

    fun setChunkMode(mode: ChunkDisplayMode) {
        captionStyle.value = captionStyle.value.copy(chunkMode = mode)
        updateChunks()
    }

    fun exportVideo(context: Context, onComplete: (File?) -> Unit) {
        val audio = audioFile.value
        if (audio == null || !audio.exists()) {
            statusMessage.value = "Please generate voice before exporting video."
            onComplete(null)
            return
        }

        viewModelScope.launch {
            isExportingVideo.value = true
            exportProgress.value = 0f
            exportProgressState.value = VideoExportProgress(
                progress = 0f,
                stage = ExportStage.PREPARING,
                statusMessage = "Preparing video encoder & audio..."
            )
            statusMessage.value = "Burning captions into 9:16 vertical video..."

            val outFile = File(context.cacheDir, "voicecap_export_${System.currentTimeMillis()}.mp4")
            val result = VideoExporter.exportReelVideo(
                context = context,
                audioFile = audio,
                durationMs = durationMs.value,
                words = words.value,
                style = captionStyle.value,
                outputFile = outFile,
                onProgress = { progressData ->
                    exportProgress.value = progressData.progress
                    exportProgressState.value = progressData
                }
            )

            isExportingVideo.value = false

            result.onSuccess { file ->
                lastExportedVideo.value = file
                exportProgress.value = 1.0f
                exportProgressState.value = exportProgressState.value.copy(
                    progress = 1.0f,
                    stage = ExportStage.COMPLETED,
                    statusMessage = "Reel video exported successfully!"
                )
                statusMessage.value = "Reel video exported successfully!"
                FileShareHelper.saveVideoToStorage(context, file, "Reel_${System.currentTimeMillis()}")
                onComplete(file)
            }.onFailure { err ->
                Log.e("MainViewModel", "Export video error: ${err.message}", err)
                exportProgressState.value = VideoExportProgress(
                    progress = 0f,
                    stage = ExportStage.IDLE,
                    statusMessage = "Video export failed: ${err.localizedMessage ?: "Unknown error"}"
                )
                statusMessage.value = "Video export failed: ${err.localizedMessage}"
                onComplete(null)
            }
        }
    }

    fun exportAudio(context: Context) {
        val audio = audioFile.value ?: return
        val uri = FileShareHelper.saveAudioToStorage(context, audio, "VoiceCap_${System.currentTimeMillis()}")
        if (uri != null) {
            statusMessage.value = "Audio saved to Music/VoiceCap!"
        } else {
            FileShareHelper.shareFile(context, audio, "audio/wav", "VoiceCap Audio Voiceover")
            statusMessage.value = "Shared audio file"
        }
    }

    fun exportSrt(context: Context) {
        val currentChunks = chunks.value
        val srtText = SrtExporter.generateSrtFromChunks(currentChunks)
        FileShareHelper.shareText(context, srtText, "VoiceCap_Captions.srt")
        statusMessage.value = "Exported SRT subtitles"
    }

    fun saveCurrentProject() {
        val audio = audioFile.value ?: return
        viewModelScope.launch {
            try {
                val wordsArray = JSONArray()
                words.value.forEach { w ->
                    val obj = JSONObject()
                    obj.put("id", w.id)
                    obj.put("text", w.text)
                    obj.put("startMs", w.startMs)
                    obj.put("endMs", w.endMs)
                    wordsArray.put(obj)
                }

                val styleObj = JSONObject().apply {
                    val s = captionStyle.value
                    put("presetName", s.presetName)
                    put("activeWordColorHex", s.activeWordColorHex)
                    put("inactiveWordColorHex", s.inactiveWordColorHex)
                    put("strokeColorHex", s.strokeColorHex)
                    put("strokeWidthDp", s.strokeWidthDp.toDouble())
                    put("shadowColorHex", s.shadowColorHex)
                    put("backgroundColorHex", s.backgroundColorHex)
                    put("backgroundStyle", s.backgroundStyle.name)
                    put("fontSizeSp", s.fontSizeSp)
                    put("isBold", s.isBold)
                    put("isAllCaps", s.isAllCaps)
                    put("positionYRatio", s.positionYRatio.toDouble())
                    put("animationEffect", s.animationEffect.name)
                    put("chunkMode", s.chunkMode.name)
                }

                val title = inputText.value.take(30).trim() + "..."
                val entity = ProjectEntity(
                    title = title,
                    text = inputText.value,
                    voiceId = selectedPersona.value.id,
                    voiceName = selectedPersona.value.name,
                    speed = speechRate.value,
                    pitch = speechPitch.value,
                    toneId = selectedTone.value.id,
                    durationMs = durationMs.value,
                    audioFilePath = audio.absolutePath,
                    wordsJson = wordsArray.toString(),
                    styleJson = styleObj.toString()
                )

                projectDao.insertProject(entity)
            } catch (e: Exception) {
                Log.e("MainViewModel", "Failed to save project: ${e.message}")
            }
        }
    }

    fun loadProject(project: ProjectEntity) {
        viewModelScope.launch {
            inputText.value = project.text
            selectedPersona.value = VoicePersona.ALL.find { it.id == project.voiceId } ?: VoicePersona.ALL.first()
            selectedTone.value = VoiceDeliveryTone.ALL.find { it.id == project.toneId } ?: VoiceDeliveryTone.ALL.first()
            speechRate.value = project.speed
            speechPitch.value = project.pitch

            val audio = File(project.audioFilePath)
            if (audio.exists()) {
                audioFile.value = audio
                durationMs.value = project.durationMs
                player.loadAudio(audio)
            }

            // Parse words
            try {
                val wordsArray = JSONArray(project.wordsJson)
                val loadedWords = mutableListOf<CaptionWord>()
                for (i in 0 until wordsArray.length()) {
                    val obj = wordsArray.getJSONObject(i)
                    loadedWords.add(
                        CaptionWord(
                            id = obj.optString("id", UUID.randomUUID().toString()),
                            text = obj.optString("text"),
                            startMs = obj.optLong("startMs"),
                            endMs = obj.optLong("endMs")
                        )
                    )
                }
                words.value = loadedWords
            } catch (e: Exception) {
                Log.e("MainViewModel", "Error parsing words JSON: ${e.message}")
            }

            updateChunks()
            statusMessage.value = "Loaded project '${project.title}'"
            currentTab.value = 3 // Jump to preview
        }
    }

    fun deleteProject(project: ProjectEntity) {
        viewModelScope.launch {
            projectDao.deleteProject(project)
        }
    }

    override fun onCleared() {
        super.onCleared()
        player.release()
        ttsManager.release()
        networkMonitor.release()
    }
}
