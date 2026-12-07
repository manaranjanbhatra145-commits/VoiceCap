package com.example.tts

import android.content.Context
import android.media.MediaMetadataRetriever
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import android.util.Log
import com.example.captions.CaptionSynchronizer
import com.example.data.model.CaptionWord
import com.example.data.model.VoiceDeliveryTone
import com.example.data.model.VoicePersona
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.io.File
import java.io.FileInputStream
import java.util.Locale
import java.util.UUID

data class AudioSynthesisResult(
    val audioFile: File,
    val durationMs: Long,
    val words: List<CaptionWord>,
    val waveform: List<Float>,
    val engineUsed: String,
    val note: String? = null
)

class TTSManager(private val context: Context) {

    private var tts: TextToSpeech? = null
    private var isInitialized = false
    private val initDeferred = CompletableDeferred<Boolean>()

    init {
        tts = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val result = tts?.setLanguage(Locale.US)
                if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                    tts?.language = Locale.getDefault()
                }
                isInitialized = true
                initDeferred.complete(true)
            } else {
                isInitialized = false
                initDeferred.complete(false)
            }
        }
    }

    suspend fun awaitInitialization(): Boolean {
        if (isInitialized) return true
        return initDeferred.await()
    }

    suspend fun synthesizeSpeech(
        text: String,
        persona: VoicePersona,
        baseRate: Float,
        basePitch: Float,
        tone: VoiceDeliveryTone
    ): Result<AudioSynthesisResult> = withContext(Dispatchers.IO) {
        val ready = awaitInitialization()
        if (!ready) {
            return@withContext Result.failure(IllegalStateException("TextToSpeech engine failed to initialize"))
        }

        val effectiveRate = (baseRate * tone.rateModifier).coerceIn(0.5f, 2.0f)
        val effectivePitch = (basePitch * tone.pitchModifier).coerceIn(0.5f, 1.6f)

        // Try Gemini AI TTS if selected
        if (persona.isGeminiVoice) {
            val geminiFile = File(context.cacheDir, "gemini_${UUID.randomUUID()}.wav")
            val geminiResult = GeminiTtsService.generateSpeech(
                text = text,
                voiceName = persona.geminiVoiceName,
                outputFile = geminiFile
            )

            if (geminiResult.isSuccess) {
                val file = geminiResult.getOrThrow()
                val durationMs = extractAudioDuration(file)
                val words = CaptionSynchronizer.alignWordsWithAudio(text, durationMs)
                val waveform = generateWaveform(file, durationMs)
                return@withContext Result.success(
                    AudioSynthesisResult(
                        audioFile = file,
                        durationMs = durationMs,
                        words = words,
                        waveform = waveform,
                        engineUsed = "Gemini Neural AI (${persona.name})"
                    )
                )
            } else {
                Log.w("TTSManager", "Gemini TTS failed, falling back to native TTS: ${geminiResult.exceptionOrNull()?.message}")
                // Graceful fallback to Android native engine
                return@withContext synthesizeWithNativeTts(
                    text = text,
                    persona = persona,
                    effectiveRate = effectiveRate,
                    effectivePitch = effectivePitch,
                    fallbackNote = "Generated via Android Voice Engine (${geminiResult.exceptionOrNull()?.localizedMessage ?: "Gemini offline"})"
                )
            }
        }

        // Native Android TTS synthesis
        return@withContext synthesizeWithNativeTts(
            text = text,
            persona = persona,
            effectiveRate = effectiveRate,
            effectivePitch = effectivePitch,
            fallbackNote = null
        )
    }

    private suspend fun synthesizeWithNativeTts(
        text: String,
        persona: VoicePersona,
        effectiveRate: Float,
        effectivePitch: Float,
        fallbackNote: String?
    ): Result<AudioSynthesisResult> {
        val engine = tts ?: return Result.failure(IllegalStateException("TTS engine is null"))

        val outputFile = File(context.cacheDir, "speech_${UUID.randomUUID()}.wav")
        val utteranceId = UUID.randomUUID().toString()

        val rangeMarks = mutableListOf<CaptionSynchronizer.RangeMark>()
        val synthesisDone = CompletableDeferred<Boolean>()

        // Configure voice characteristics
        engine.setPitch(effectivePitch)
        engine.setSpeechRate(effectiveRate)

        // Select voice and language matching persona (supporting Indian Hindi/English boy accents)
        try {
            if (persona.preferredLocale == "hi-IN") {
                val hiLocale = Locale.forLanguageTag("hi-IN")
                val langResult = engine.setLanguage(hiLocale)
                if (langResult == TextToSpeech.LANG_MISSING_DATA || langResult == TextToSpeech.LANG_NOT_SUPPORTED) {
                    val inEnLocale = Locale.forLanguageTag("en-IN")
                    if (engine.setLanguage(inEnLocale) == TextToSpeech.LANG_NOT_SUPPORTED) {
                        engine.setLanguage(Locale.US)
                    }
                }
            } else if (persona.preferredLocale == "en-IN") {
                val inEnLocale = Locale.forLanguageTag("en-IN")
                val langResult = engine.setLanguage(inEnLocale)
                if (langResult == TextToSpeech.LANG_MISSING_DATA || langResult == TextToSpeech.LANG_NOT_SUPPORTED) {
                    engine.setLanguage(Locale.US)
                }
            } else {
                engine.setLanguage(Locale.US)
            }

            val voices = engine.voices
            if (!voices.isNullOrEmpty()) {
                val isBoy = persona.isBoyVoice || persona.gender.equals("Male", ignoreCase = true)
                val targetLang = when (persona.preferredLocale) {
                    "hi-IN" -> "hi"
                    "en-IN" -> "en"
                    else -> "en"
                }

                // 1. Try finding regional male/boy voice
                val matchingVoice = voices.find { voice ->
                    val matchesLang = voice.locale.language.equals(targetLang, ignoreCase = true)
                    val isMale = voice.name.contains("male", ignoreCase = true) ||
                                 voice.name.contains("guy", ignoreCase = true) ||
                                 voice.name.contains("boy", ignoreCase = true) ||
                                 voice.name.contains("sfg", ignoreCase = true)
                    matchesLang && isMale && !voice.isNetworkConnectionRequired
                } ?: voices.find { voice ->
                    // 2. Fallback to English male voice
                    voice.locale.language == "en" &&
                    (voice.name.contains("male", ignoreCase = true) || voice.name.contains("sfg", ignoreCase = true))
                } ?: voices.find { it.locale.language == "en" }

                if (matchingVoice != null) {
                    engine.voice = matchingVoice
                }
            }
        } catch (e: Exception) {
            Log.e("TTSManager", "Voice setting error: ${e.message}")
        }

        engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {}

            override fun onRangeStart(utteranceId: String?, start: Int, end: Int, frame: Int) {
                // Approximate frame to ms at ~22050Hz sample rate or estimated linear
                val approxMs = (frame.toLong() * 1000L / 22050L).coerceAtLeast(0L)
                rangeMarks.add(CaptionSynchronizer.RangeMark(start, end, approxMs))
            }

            override fun onDone(utteranceId: String?) {
                synthesisDone.complete(true)
            }

            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
                synthesisDone.complete(false)
            }

            override fun onError(utteranceId: String?, errorCode: Int) {
                synthesisDone.complete(false)
            }
        })

        val params = Bundle().apply {
            putString(TextToSpeech.Engine.KEY_PARAM_UTTERANCE_ID, utteranceId)
        }

        val ret = engine.synthesizeToFile(text, params, outputFile, utteranceId)
        if (ret != TextToSpeech.SUCCESS) {
            return Result.failure(IllegalStateException("Failed to schedule TTS synthesis ($ret)"))
        }

        val completed = withTimeoutOrNull(20_000L) { synthesisDone.await() } ?: false
        if (!completed || !outputFile.exists() || outputFile.length() == 0L) {
            return Result.failure(IllegalStateException("Synthesis timed out or output file empty"))
        }

        val durationMs = extractAudioDuration(outputFile)
        val alignedWords = CaptionSynchronizer.alignWordsWithAudio(text, durationMs, rangeMarks)
        val waveform = generateWaveform(outputFile, durationMs)

        return Result.success(
            AudioSynthesisResult(
                audioFile = outputFile,
                durationMs = durationMs,
                words = alignedWords,
                waveform = waveform,
                engineUsed = "Native Vocal Engine (${persona.name})",
                note = fallbackNote
            )
        )
    }

    private fun extractAudioDuration(file: File): Long {
        val retriever = MediaMetadataRetriever()
        return try {
            retriever.setDataSource(file.absolutePath)
            val durationStr = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
            val dur = durationStr?.toLongOrNull()
            if (dur != null && dur > 100L) {
                dur
            } else {
                estimateWavDurationFromFile(file)
            }
        } catch (e: Exception) {
            estimateWavDurationFromFile(file)
        } finally {
            retriever.release()
        }
    }

    private fun estimateWavDurationFromFile(file: File): Long {
        val size = file.length()
        // Standard 16-bit 22050Hz mono is ~44100 bytes/sec; 24000Hz is 48000 bytes/sec
        val dataBytes = (size - 44).coerceAtLeast(1000)
        return (dataBytes * 1000L / 44100L).coerceIn(800L, 120_000L)
    }

    private fun generateWaveform(file: File, durationMs: Long): List<Float> {
        val points = 48
        return try {
            val bytes = ByteArray(file.length().toInt().coerceAtMost(200_000))
            FileInputStream(file).use { it.read(bytes) }
            val chunkSize = (bytes.size / points).coerceAtLeast(1)
            val result = mutableListOf<Float>()

            for (i in 0 until points) {
                val start = i * chunkSize
                val end = ((i + 1) * chunkSize).coerceAtMost(bytes.size)
                var sum = 0.0
                var count = 0
                for (j in start until end step 2) {
                    if (j + 1 < bytes.size) {
                        val sample = (bytes[j + 1].toInt() shl 8) or (bytes[j].toInt() and 0xFF)
                        sum += kotlin.math.abs(sample.toShort().toInt())
                        count++
                    }
                }
                val avg = if (count > 0) (sum / count) / 32768.0 else 0.2
                // Add natural variation & bounds
                val normalized = (avg.toFloat() * 1.8f).coerceIn(0.15f, 0.95f)
                result.add(normalized)
            }
            result
        } catch (e: Exception) {
            // Synthetic aesthetic waveform fallback
            List(points) { idx ->
                val sine = kotlin.math.sin(idx * 0.4) * 0.35 + 0.55
                sine.toFloat().coerceIn(0.2f, 0.9f)
            }
        }
    }

    fun release() {
        try {
            tts?.stop()
            tts?.shutdown()
        } catch (e: Exception) {
            Log.e("TTSManager", "Error shutting down TTS: ${e.message}")
        }
    }
}
