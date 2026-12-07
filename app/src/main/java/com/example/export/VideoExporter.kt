package com.example.export

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.media.MediaCodec
import android.media.MediaCodecInfo
import android.media.MediaExtractor
import android.media.MediaFormat
import android.media.MediaMuxer
import android.util.Log
import com.example.R
import com.example.captions.CaptionSynchronizer
import com.example.data.model.AnimationEffectType
import com.example.data.model.BackgroundBoxStyle
import com.example.data.model.CaptionChunk
import com.example.data.model.CaptionStyle
import com.example.data.model.CaptionWord
import com.example.data.model.ExportStage
import com.example.data.model.VideoExportProgress
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream
import java.nio.ByteBuffer

object VideoExporter {

    private const val TAG = "VideoExporter"
    private const val WIDTH = 720
    private const val HEIGHT = 1280
    private const val FPS = 30
    private const val BIT_RATE = 4_000_000 // 4 Mbps
    private const val I_FRAME_INTERVAL = 1

    suspend fun exportReelVideo(
        context: Context,
        audioFile: File,
        durationMs: Long,
        words: List<CaptionWord>,
        style: CaptionStyle,
        outputFile: File,
        onProgress: (VideoExportProgress) -> Unit
    ): Result<File> = withContext(Dispatchers.IO) {
        val chunks = CaptionSynchronizer.groupIntoChunks(words, style.chunkMode)
        val totalFrames = ((durationMs / 1000f) * FPS).toInt().coerceAtLeast(30)

        var videoEncoder: MediaCodec? = null
        var audioEncoder: MediaCodec? = null
        var muxer: MediaMuxer? = null
        var surface: android.view.Surface? = null

        try {
            onProgress(
                VideoExportProgress(
                    progress = 0.05f,
                    currentFrame = 0,
                    totalFrames = totalFrames,
                    fps = FPS,
                    stage = ExportStage.PREPARING,
                    statusMessage = "Setting up 720x1280 video canvas and H.264 codec...",
                    estimatedRemainingSeconds = ((totalFrames / FPS.toFloat()) * 1.5f).toInt()
                )
            )

            // Load background bitmap if available
            val bgBitmap = try {
                val opts = BitmapFactory.Options().apply { inSampleSize = 2 }
                BitmapFactory.decodeResource(context.resources, R.drawable.bg_cinematic_mesh, opts)
            } catch (e: Exception) {
                null
            }

            // 1. Setup Video Encoder
            val videoFormat = MediaFormat.createVideoFormat(MediaFormat.MIMETYPE_VIDEO_AVC, WIDTH, HEIGHT).apply {
                setInteger(MediaFormat.KEY_COLOR_FORMAT, MediaCodecInfo.CodecCapabilities.COLOR_FormatSurface)
                setInteger(MediaFormat.KEY_BIT_RATE, BIT_RATE)
                setInteger(MediaFormat.KEY_FRAME_RATE, FPS)
                setInteger(MediaFormat.KEY_I_FRAME_INTERVAL, I_FRAME_INTERVAL)
            }

            videoEncoder = MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_VIDEO_AVC)
            videoEncoder.configure(videoFormat, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
            surface = videoEncoder.createInputSurface()
            videoEncoder.start()

            // Setup Muxer
            muxer = MediaMuxer(outputFile.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
            var videoTrackIndex = -1
            var isMuxerStarted = false

            val bufferInfo = MediaCodec.BufferInfo()
            val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                textAlign = Paint.Align.CENTER
                typeface = if (style.isBold) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
            }
            val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                textAlign = Paint.Align.CENTER
                this.style = Paint.Style.STROKE
                strokeJoin = Paint.Join.ROUND
                strokeCap = Paint.Cap.ROUND
                typeface = if (style.isBold) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
            }
            val bgBoxPaint = Paint(Paint.ANTI_ALIAS_FLAG)

            // Setup audio encoding if audio file exists
            var audioTrackIndex = -1
            val audioPcmData = readPcmAudioData(audioFile)
            val hasAudio = audioPcmData != null && audioPcmData.isNotEmpty()

            if (hasAudio) {
                try {
                    val audioFormat = MediaFormat.createAudioFormat(MediaFormat.MIMETYPE_AUDIO_AAC, 24000, 1).apply {
                        setInteger(MediaFormat.KEY_BIT_RATE, 64000)
                        setInteger(MediaFormat.KEY_AAC_PROFILE, MediaCodecInfo.CodecProfileLevel.AACObjectLC)
                        setInteger(MediaFormat.KEY_MAX_INPUT_SIZE, 16384)
                    }
                    audioEncoder = MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_AUDIO_AAC)
                    audioEncoder.configure(audioFormat, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
                    audioEncoder.start()
                } catch (e: Exception) {
                    Log.w(TAG, "Audio encoder init failed, proceeding with video only: ${e.message}")
                    audioEncoder = null
                }
            }

            // Render frames
            val renderStartTimeMs = System.currentTimeMillis()
            val frameDurationUs = (1_000_000L / FPS)
            for (frameIdx in 0 until totalFrames) {
                val presentationTimeUs = frameIdx * frameDurationUs
                val currentTimeMs = presentationTimeUs / 1000L

                // Lock canvas and draw frame
                val canvas = surface.lockHardwareCanvas()
                drawVideoFrame(
                    canvas = canvas,
                    width = WIDTH,
                    height = HEIGHT,
                    currentTimeMs = currentTimeMs,
                    chunks = chunks,
                    style = style,
                    bgBitmap = bgBitmap,
                    textPaint = textPaint,
                    strokePaint = strokePaint,
                    bgBoxPaint = bgBoxPaint
                )
                surface.unlockCanvasAndPost(canvas)

                // Drain video encoder
                while (true) {
                    val status = videoEncoder.dequeueOutputBuffer(bufferInfo, 10_000L)
                    if (status == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED) {
                        if (!isMuxerStarted) {
                            videoTrackIndex = muxer.addTrack(videoEncoder.outputFormat)
                            // If audio encoder is available, get its format too
                            if (audioEncoder != null) {
                                val audioStatus = feedAndDrainAudioFormat(audioEncoder, audioPcmData ?: byteArrayOf())
                                if (audioStatus != null) {
                                    audioTrackIndex = muxer.addTrack(audioStatus)
                                }
                            }
                            muxer.start()
                            isMuxerStarted = true
                        }
                    } else if (status >= 0) {
                        val encodedData = videoEncoder.getOutputBuffer(status)
                        if (encodedData != null && isMuxerStarted) {
                            if ((bufferInfo.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG) == 0) {
                                bufferInfo.presentationTimeUs = presentationTimeUs
                                muxer.writeSampleData(videoTrackIndex, encodedData, bufferInfo)
                            }
                        }
                        videoEncoder.releaseOutputBuffer(status, false)
                        break
                    } else {
                        break
                    }
                }

                val currentFrameNum = frameIdx + 1
                val frameFraction = currentFrameNum.toFloat() / totalFrames
                val currentProgress = 0.05f + (frameFraction * 0.80f)
                val elapsedMs = (System.currentTimeMillis() - renderStartTimeMs).coerceAtLeast(1L)
                val msPerFrame = elapsedMs.toFloat() / currentFrameNum
                val remainingFrames = totalFrames - currentFrameNum
                val estSeconds = ((remainingFrames * msPerFrame + 500L) / 1000f).toInt().coerceAtLeast(0)

                onProgress(
                    VideoExportProgress(
                        progress = currentProgress,
                        currentFrame = currentFrameNum,
                        totalFrames = totalFrames,
                        fps = FPS,
                        stage = ExportStage.RENDERING_FRAMES,
                        statusMessage = "Drawing frame $currentFrameNum/$totalFrames with synchronized captions...",
                        estimatedRemainingSeconds = estSeconds
                    )
                )
            }

            // Signal end of stream
            videoEncoder.signalEndOfInputStream()

            // Final drain of video encoder
            var eos = false
            while (!eos) {
                val status = videoEncoder.dequeueOutputBuffer(bufferInfo, 20_000L)
                if (status >= 0) {
                    val encodedData = videoEncoder.getOutputBuffer(status)
                    if (encodedData != null && isMuxerStarted) {
                        if ((bufferInfo.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG) == 0) {
                            muxer.writeSampleData(videoTrackIndex, encodedData, bufferInfo)
                        }
                    }
                    videoEncoder.releaseOutputBuffer(status, false)
                    if ((bufferInfo.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) {
                        eos = true
                    }
                } else {
                    eos = true
                }
            }

            // Encode and mux remaining audio track if enabled
            if (audioEncoder != null && audioTrackIndex >= 0 && isMuxerStarted && audioPcmData != null) {
                onProgress(
                    VideoExportProgress(
                        progress = 0.88f,
                        currentFrame = totalFrames,
                        totalFrames = totalFrames,
                        fps = FPS,
                        stage = ExportStage.MUXING_AUDIO,
                        statusMessage = "Encoding & interleaving AAC audio track...",
                        estimatedRemainingSeconds = 1
                    )
                )
                encodeAndMuxPcm(audioEncoder, muxer, audioTrackIndex, audioPcmData)
            }

            onProgress(
                VideoExportProgress(
                    progress = 0.96f,
                    currentFrame = totalFrames,
                    totalFrames = totalFrames,
                    fps = FPS,
                    stage = ExportStage.FINALIZING,
                    statusMessage = "Writing MP4 container and finalizing file...",
                    estimatedRemainingSeconds = 0
                )
            )

            onProgress(
                VideoExportProgress(
                    progress = 1.0f,
                    currentFrame = totalFrames,
                    totalFrames = totalFrames,
                    fps = FPS,
                    stage = ExportStage.COMPLETED,
                    statusMessage = "Video export finished successfully!",
                    estimatedRemainingSeconds = 0
                )
            )
            Result.success(outputFile)
        } catch (e: Exception) {
            Log.e(TAG, "Video export failed: ${e.message}", e)
            Result.failure(e)
        } finally {
            try { surface?.release() } catch (e: Exception) {}
            try { videoEncoder?.stop(); videoEncoder?.release() } catch (e: Exception) {}
            try { audioEncoder?.stop(); audioEncoder?.release() } catch (e: Exception) {}
            try { muxer?.stop(); muxer?.release() } catch (e: Exception) {}
        }
    }

    private fun feedAndDrainAudioFormat(audioEncoder: MediaCodec, pcmData: ByteArray): MediaFormat? {
        val bufferInfo = MediaCodec.BufferInfo()
        val inIdx = audioEncoder.dequeueInputBuffer(5000L)
        if (inIdx >= 0) {
            val inBuf = audioEncoder.getInputBuffer(inIdx)
            if (inBuf != null) {
                val chunkSize = inBuf.capacity().coerceAtMost(pcmData.size)
                inBuf.clear()
                inBuf.put(pcmData, 0, chunkSize)
                audioEncoder.queueInputBuffer(inIdx, 0, chunkSize, 0L, 0)
            }
        }
        val outIdx = audioEncoder.dequeueOutputBuffer(bufferInfo, 10_000L)
        if (outIdx == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED) {
            return audioEncoder.outputFormat
        } else if (outIdx >= 0) {
            audioEncoder.releaseOutputBuffer(outIdx, false)
        }
        return null
    }

    private fun encodeAndMuxPcm(
        audioEncoder: MediaCodec,
        muxer: MediaMuxer,
        audioTrackIndex: Int,
        pcmData: ByteArray
    ) {
        val bufferInfo = MediaCodec.BufferInfo()
        var offset = 0
        var presentationTimeUs = 0L
        val sampleRate = 24000
        val bytesPerSec = sampleRate * 2 // 16-bit mono

        while (offset < pcmData.size) {
            val inIdx = audioEncoder.dequeueInputBuffer(10_000L)
            if (inIdx >= 0) {
                val inBuf = audioEncoder.getInputBuffer(inIdx) ?: break
                inBuf.clear()
                val remaining = pcmData.size - offset
                val chunk = remaining.coerceAtMost(inBuf.capacity())
                inBuf.put(pcmData, offset, chunk)
                offset += chunk
                val isLast = offset >= pcmData.size
                val flags = if (isLast) MediaCodec.BUFFER_FLAG_END_OF_STREAM else 0
                val pts = presentationTimeUs
                presentationTimeUs += (chunk.toLong() * 1_000_000L / bytesPerSec)
                audioEncoder.queueInputBuffer(inIdx, 0, chunk, pts, flags)
            }

            while (true) {
                val outIdx = audioEncoder.dequeueOutputBuffer(bufferInfo, 5000L)
                if (outIdx >= 0) {
                    val outBuf = audioEncoder.getOutputBuffer(outIdx)
                    if (outBuf != null && (bufferInfo.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG) == 0) {
                        muxer.writeSampleData(audioTrackIndex, outBuf, bufferInfo)
                    }
                    audioEncoder.releaseOutputBuffer(outIdx, false)
                    if ((bufferInfo.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) return
                } else {
                    break
                }
            }
        }
    }

    private fun readPcmAudioData(audioFile: File): ByteArray? {
        if (!audioFile.exists() || audioFile.length() <= 44) return null
        return try {
            val totalBytes = audioFile.length().toInt()
            val bytes = ByteArray(totalBytes)
            FileInputStream(audioFile).use { it.read(bytes) }
            // Skip 44-byte WAV header if present
            if (bytes.size > 44 && bytes[0] == 'R'.code.toByte() && bytes[1] == 'I'.code.toByte()) {
                bytes.copyOfRange(44, bytes.size)
            } else {
                bytes
            }
        } catch (e: Exception) {
            null
        }
    }

    private fun drawVideoFrame(
        canvas: Canvas,
        width: Int,
        height: Int,
        currentTimeMs: Long,
        chunks: List<CaptionChunk>,
        style: CaptionStyle,
        bgBitmap: Bitmap?,
        textPaint: Paint,
        strokePaint: Paint,
        bgBoxPaint: Paint
    ) {
        // 1. Draw Background
        if (bgBitmap != null && !bgBitmap.isRecycled) {
            val src = Rect(0, 0, bgBitmap.width, bgBitmap.height)
            val dst = Rect(0, 0, width, height)
            canvas.drawBitmap(bgBitmap, src, dst, null)
        } else {
            val shader = LinearGradient(
                0f, 0f, width.toFloat(), height.toFloat(),
                intArrayOf(Color.parseColor("#0B0E14"), Color.parseColor("#1B122C"), Color.parseColor("#0B0F19")),
                null, Shader.TileMode.CLAMP
            )
            val bgPaint = Paint().apply { this.shader = shader }
            canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)
        }

        // Draw ambient vignette
        val vignetteShader = LinearGradient(
            0f, 0f, 0f, height.toFloat(),
            intArrayOf(Color.parseColor("#33000000"), Color.TRANSPARENT, Color.parseColor("#80000000")),
            null, Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), Paint().apply { shader = vignetteShader })

        // 2. Find Active Chunk
        val activeChunk = chunks.find { currentTimeMs in it.startMs..it.endMs }
            ?: chunks.filter { it.startMs <= currentTimeMs }.lastOrNull()
            ?: chunks.firstOrNull()

        if (activeChunk != null && activeChunk.words.isNotEmpty()) {
            val activeWord = activeChunk.words.find { currentTimeMs in it.startMs..it.endMs }
                ?: activeChunk.words.firstOrNull()

            val textScale = width / 400f
            val baseFontSize = style.fontSizeSp * textScale
            val strokeWidth = style.strokeWidthDp * textScale

            textPaint.textSize = baseFontSize
            strokePaint.textSize = baseFontSize
            strokePaint.strokeWidth = strokeWidth

            val strokeColor = try { Color.parseColor(style.strokeColorHex) } catch (e: Exception) { Color.BLACK }
            val inactiveColor = try { Color.parseColor(style.inactiveWordColorHex) } catch (e: Exception) { Color.WHITE }
            val activeColor = try { Color.parseColor(style.activeWordColorHex) } catch (e: Exception) { Color.parseColor("#FFE600") }
            val shadowColor = try { Color.parseColor(style.shadowColorHex) } catch (e: Exception) { Color.parseColor("#80000000") }

            strokePaint.color = strokeColor

            val centerY = height * style.positionYRatio

            // Calculate total width of the words in the chunk
            val wordSpaces = 14f * textScale
            val wordWidths = activeChunk.words.map { word ->
                val display = if (style.isAllCaps) word.text.uppercase() else word.text
                textPaint.measureText(display)
            }
            val totalWordsWidth = wordWidths.sum() + (wordSpaces * (activeChunk.words.size - 1))

            // Draw Background Box if configured
            if (style.backgroundStyle != BackgroundBoxStyle.NONE) {
                val padX = 24f * textScale
                val padY = 16f * textScale
                val boxLeft = (width - totalWordsWidth) / 2f - padX
                val boxTop = centerY - baseFontSize - padY
                val boxRight = boxLeft + totalWordsWidth + (padX * 2f)
                val boxBottom = centerY + (baseFontSize * 0.4f) + padY

                val bgColor = try { Color.parseColor(style.backgroundColorHex) } catch (e: Exception) { Color.parseColor("#66000000") }
                bgBoxPaint.color = bgColor

                val rectF = RectF(boxLeft, boxTop, boxRight, boxBottom)
                val cornerRadius = when (style.backgroundStyle) {
                    BackgroundBoxStyle.ROUNDED_PILL -> 28f * textScale
                    BackgroundBoxStyle.FULL_BAR -> 0f
                    else -> 16f * textScale
                }
                canvas.drawRoundRect(rectF, cornerRadius, cornerRadius, bgBoxPaint)
            }

            // Draw each word individually to allow per-word styling & highlight!
            var currentX = (width - totalWordsWidth) / 2f

            for (i in activeChunk.words.indices) {
                val word = activeChunk.words[i]
                val isCurrent = (word.id == activeWord?.id)
                val display = if (style.isAllCaps) word.text.uppercase() else word.text
                val wordW = wordWidths[i]
                val wordCenterX = currentX + (wordW / 2f)

                // Animation & scaling for active word
                canvas.save()
                if (isCurrent && style.animationEffect != AnimationEffectType.NONE) {
                    val scale = if (style.animationEffect == AnimationEffectType.BOUNCE) 1.18f else 1.12f
                    canvas.scale(scale, scale, wordCenterX, centerY - (baseFontSize * 0.3f))
                }

                // Shadow
                if (style.shadowColorHex != "#00000000") {
                    textPaint.setShadowLayer(10f * textScale, 2f, 4f, shadowColor)
                } else {
                    textPaint.clearShadowLayer()
                }

                // Stroke outline
                if (style.strokeWidthDp > 0f) {
                    canvas.drawText(display, wordCenterX, centerY, strokePaint)
                }

                // Text fill (highlight active word)
                textPaint.color = if (isCurrent) activeColor else inactiveColor
                canvas.drawText(display, wordCenterX, centerY, textPaint)

                canvas.restore()

                currentX += wordW + wordSpaces
            }
        }
    }
}
