package com.example.data.model

/**
 * Stages in the 9:16 vertical video export and burning pipeline.
 */
enum class ExportStage(val displayName: String, val stepIndex: Int) {
    IDLE("Ready", 0),
    PREPARING("Preparing Codecs & Canvas", 1),
    RENDERING_FRAMES("Rendering 9:16 Video Frames", 2),
    MUXING_AUDIO("Encoding & Muxing AAC Audio", 3),
    FINALIZING("Finalizing MP4 Container", 4),
    COMPLETED("Export Complete", 5)
}

/**
 * Real-time progress model for the video rendering and export process.
 */
data class VideoExportProgress(
    val progress: Float = 0f,
    val currentFrame: Int = 0,
    val totalFrames: Int = 0,
    val fps: Int = 30,
    val stage: ExportStage = ExportStage.IDLE,
    val statusMessage: String = "Ready to export",
    val estimatedRemainingSeconds: Int = 0
) {
    val percentage: Int get() = (progress.coerceIn(0f, 1f) * 100).toInt()
    val isRendering: Boolean get() = stage != ExportStage.IDLE && stage != ExportStage.COMPLETED
}
