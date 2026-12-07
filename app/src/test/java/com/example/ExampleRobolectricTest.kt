package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.captions.CaptionSynchronizer
import com.example.captions.SrtExporter
import com.example.data.model.ChunkDisplayMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("VoiceCap", appName)
    }

    @Test
    fun `test caption synchronizer aligns words with audio duration`() {
        val text = "Stop scrolling! Here is the secret to building viral video captions."
        val durationMs = 4000L
        val words = CaptionSynchronizer.alignWordsWithAudio(text, durationMs)

        assertTrue(words.isNotEmpty())
        assertEquals(words.first().text, "Stop")
        assertTrue(words.first().startMs >= 0L)
        assertTrue(words.last().endMs <= durationMs)

        val chunks = CaptionSynchronizer.groupIntoChunks(words, ChunkDisplayMode.WORDS_2_TO_3)
        assertTrue(chunks.isNotEmpty())
        chunks.forEach { chunk ->
            assertTrue(chunk.words.isNotEmpty())
            assertTrue(chunk.words.size <= 3)
        }
    }

    @Test
    fun `test srt subtitle generation`() {
        val text = "Create amazing videos with auto subtitles."
        val words = CaptionSynchronizer.alignWordsWithAudio(text, 3000L)
        val chunks = CaptionSynchronizer.groupIntoChunks(words, ChunkDisplayMode.WORDS_2_TO_3)
        val srt = SrtExporter.generateSrtFromChunks(chunks)

        assertNotNull(srt)
        assertTrue(srt.contains("-->"))
        assertTrue(srt.contains("Create") || srt.contains("amazing"))
    }

    @Test
    fun `test video export progress states and percentage calculations`() {
        val initialProgress = com.example.data.model.VideoExportProgress(
            progress = 0.45f,
            currentFrame = 45,
            totalFrames = 100,
            fps = 30,
            stage = com.example.data.model.ExportStage.RENDERING_FRAMES,
            statusMessage = "Drawing frame 45/100...",
            estimatedRemainingSeconds = 2
        )

        assertEquals(45, initialProgress.percentage)
        assertTrue(initialProgress.isRendering)
        assertEquals(com.example.data.model.ExportStage.RENDERING_FRAMES, initialProgress.stage)

        val completedProgress = initialProgress.copy(
            progress = 1.0f,
            currentFrame = 100,
            stage = com.example.data.model.ExportStage.COMPLETED
        )
        assertEquals(100, completedProgress.percentage)
        org.junit.Assert.assertFalse(completedProgress.isRendering)
    }

    @Test
    fun `test 10 or more boy voice personas exist and are configured for reels`() {
        val boyVoices = com.example.data.model.VoicePersona.BOY_VOICES

        // Assert at least 10 boy voices exist (we implemented 14)
        assertTrue("Expected 10 or more boy voices, found: ${boyVoices.size}", boyVoices.size >= 10)

        // Verify Kabir reference voice persona exists
        val kabir = boyVoices.find { it.id == "boy_kabir_desireel" }
        assertNotNull(kabir)
        assertEquals("Kabir (Desi Boy)", kabir?.name)
        assertTrue(kabir?.isBoyVoice == true)
        assertEquals("hi-IN", kabir?.preferredLocale)
        assertTrue(kabir?.sampleQuote?.contains("ghar ka vo ladka") == true)

        // Verify uniqueness of IDs
        val uniqueIds = boyVoices.map { it.id }.toSet()
        assertEquals(boyVoices.size, uniqueIds.size)

        // Verify all boy voices have badges and descriptions
        boyVoices.forEach { boy ->
            assertTrue(boy.name.isNotBlank())
            assertTrue(boy.roleDesc.isNotBlank())
            assertTrue(boy.badge.isNotBlank())
            assertTrue(boy.defaultRate > 0.8f)
            assertTrue(boy.defaultPitch > 0.7f)
        }
    }

    @Test
    fun `test dark and light liquid glass theme tokens are distinct and translucent`() {
        val dark = com.example.ui.theme.DarkGlassColors
        val light = com.example.ui.theme.LightGlassColors

        assertTrue(dark.isDark)
        org.junit.Assert.assertFalse(light.isDark)
        assertTrue(dark.glassSurface.alpha < 1.0f)
        assertTrue(light.glassSurface.alpha < 1.0f)
        org.junit.Assert.assertNotEquals(dark.canvasBg, light.canvasBg)
    }
}
