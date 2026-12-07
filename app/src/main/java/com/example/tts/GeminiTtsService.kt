package com.example.tts

import android.util.Base64
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.TimeUnit

object GeminiTtsService {

    private val client = OkHttpClient.Builder()
        .connectTimeout(45, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(45, TimeUnit.SECONDS)
        .build()

    private const val MODEL_NAME = "gemini-2.5-flash-preview-tts"
    private const val BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models"

    fun hasBackendProxy(): Boolean {
        val url = BuildConfig.BACKEND_PROXY_URL
        return !url.isNullOrBlank() && url != "UNCONFIGURED"
    }

    fun isConfigured(): Boolean {
        if (hasBackendProxy()) return true
        val key = BuildConfig.GEMINI_API_KEY
        return !key.isNullOrBlank() && key != "MY_GEMINI_API_KEY"
    }

    suspend fun generateSpeech(
        text: String,
        voiceName: String,
        outputFile: File
    ): Result<File> = withContext(Dispatchers.IO) {
        if (hasBackendProxy()) {
            val proxyResult = generateViaBackendProxy(text, voiceName, outputFile)
            if (proxyResult.isSuccess) return@withContext proxyResult
        }

        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isNullOrBlank() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext Result.failure(
                IllegalStateException("Gemini API backend is not configured. Using on-device Voice Engine.")
            )
        }

        try {
            val url = "$BASE_URL/$MODEL_NAME:generateContent?key=$apiKey"

            val requestJson = JSONObject().apply {
                val contentsArray = JSONArray().apply {
                    val contentObj = JSONObject().apply {
                        val partsArray = JSONArray().apply {
                            put(JSONObject().put("text", text))
                        }
                        put("parts", partsArray)
                    }
                    put(contentObj)
                }
                put("contents", contentsArray)

                val generationConfig = JSONObject().apply {
                    put("responseModalities", JSONArray().put("AUDIO"))
                    val voiceConfig = JSONObject().apply {
                        put("prebuiltVoiceConfig", JSONObject().put("voiceName", voiceName))
                    }
                    val speechConfig = JSONObject().apply {
                        put("voiceConfig", voiceConfig)
                    }
                    put("speechConfig", speechConfig)
                }
                put("generationConfig", generationConfig)
            }

            val requestBody = requestJson.toString().toRequestBody("application/json".toMediaType())
            val httpRequest = Request.Builder()
                .url(url)
                .post(requestBody)
                .build()

            val response = client.newCall(httpRequest).execute()
            if (!response.isSuccessful) {
                val errorBody = response.body?.string() ?: "Unknown error"
                return@withContext Result.failure(Exception("Gemini API error ${response.code}: $errorBody"))
            }

            val responseString = response.body?.string()
                ?: return@withContext Result.failure(Exception("Empty response from Gemini TTS"))

            val responseObj = JSONObject(responseString)
            val candidates = responseObj.optJSONArray("candidates")
            if (candidates == null || candidates.length() == 0) {
                return@withContext Result.failure(Exception("No candidate in response"))
            }

            val content = candidates.getJSONObject(0).optJSONObject("content")
            val parts = content?.optJSONArray("parts")
            if (parts == null || parts.length() == 0) {
                return@withContext Result.failure(Exception("No audio parts in response"))
            }

            var audioBase64: String? = null
            var mimeType = "audio/wav"

            for (i in 0 until parts.length()) {
                val part = parts.getJSONObject(i)
                val inlineData = part.optJSONObject("inlineData")
                if (inlineData != null) {
                    audioBase64 = inlineData.optString("data")
                    mimeType = inlineData.optString("mimeType", "audio/wav")
                    break
                }
            }

            if (audioBase64.isNullOrEmpty()) {
                return@withContext Result.failure(Exception("No inline audio data found in Gemini response"))
            }

            val audioBytes = Base64.decode(audioBase64, Base64.DEFAULT)
            val finalBytes = if (mimeType.contains("pcm") || (!mimeType.contains("wav") && !mimeType.contains("mp3") && !isWav(audioBytes))) {
                addWavHeader(audioBytes, 24000, 1, 16)
            } else {
                audioBytes
            }

            FileOutputStream(outputFile).use { it.write(finalBytes) }
            Result.success(outputFile)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun generateViaBackendProxy(
        text: String,
        voiceName: String,
        outputFile: File
    ): Result<File> {
        return try {
            val proxyBase = BuildConfig.BACKEND_PROXY_URL.trimEnd('/')
            val payload = JSONObject().apply {
                put("text", text)
                put("voiceName", voiceName)
            }
            val body = payload.toString().toRequestBody("application/json".toMediaType())
            val req = Request.Builder()
                .url("$proxyBase/api/tts")
                .post(body)
                .build()

            val resp = client.newCall(req).execute()
            if (!resp.isSuccessful) {
                return Result.failure(Exception("Backend proxy HTTP ${resp.code}"))
            }
            val respBody = resp.body?.string() ?: return Result.failure(Exception("Empty proxy response"))
            val json = JSONObject(respBody)
            val audioBase64 = json.optString("audioBase64", "")
            if (audioBase64.isEmpty()) {
                return Result.failure(Exception(json.optString("error", "No audio returned by proxy")))
            }
            val audioBytes = Base64.decode(audioBase64, Base64.DEFAULT)
            FileOutputStream(outputFile).use { it.write(audioBytes) }
            Result.success(outputFile)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun isWav(bytes: ByteArray): Boolean {
        if (bytes.size < 4) return false
        return bytes[0] == 'R'.code.toByte() &&
                bytes[1] == 'I'.code.toByte() &&
                bytes[2] == 'F'.code.toByte() &&
                bytes[3] == 'F'.code.toByte()
    }

    private fun addWavHeader(pcmData: ByteArray, sampleRate: Int, channels: Int, bitDepth: Int): ByteArray {
        val totalDataLen = pcmData.size + 36
        val byteRate = sampleRate * channels * bitDepth / 8
        val out = ByteArrayOutputStream()

        out.write("RIFF".toByteArray())
        out.write(intToByteArrayLE(totalDataLen))
        out.write("WAVE".toByteArray())
        out.write("fmt ".toByteArray())
        out.write(intToByteArrayLE(16))
        out.write(shortToByteArrayLE(1.toShort()))
        out.write(shortToByteArrayLE(channels.toShort()))
        out.write(intToByteArrayLE(sampleRate))
        out.write(intToByteArrayLE(byteRate))
        out.write(shortToByteArrayLE(((channels * bitDepth) / 8).toShort()))
        out.write(shortToByteArrayLE(bitDepth.toShort()))
        out.write("data".toByteArray())
        out.write(intToByteArrayLE(pcmData.size))
        out.write(pcmData)

        return out.toByteArray()
    }

    private fun intToByteArrayLE(value: Int): ByteArray {
        return byteArrayOf(
            (value and 0xFF).toByte(),
            ((value shr 8) and 0xFF).toByte(),
            ((value shr 16) and 0xFF).toByte(),
            ((value shr 24) and 0xFF).toByte()
        )
    }

    private fun shortToByteArrayLE(value: Short): ByteArray {
        return byteArrayOf(
            (value.toInt() and 0xFF).toByte(),
            ((value.toInt() shr 8) and 0xFF).toByte()
        )
    }
}
