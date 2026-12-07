package com.example.data.model

import java.util.UUID

enum class BackgroundBoxStyle {
    NONE,
    ROUNDED_PILL,
    FULL_BAR,
    TRANSLUCENT_DARK
}

enum class AnimationEffectType {
    POP_SCALE,
    BOUNCE,
    FADE,
    NONE
}

enum class ChunkDisplayMode(val label: String, val maxWords: Int) {
    ONE_WORD("1 Word (Hormozi Punch)", 1),
    WORDS_2_TO_3("2-3 Words (Viral Reel)", 3),
    FULL_SENTENCE("Full Sentence", 8)
}

data class CaptionWord(
    val id: String = UUID.randomUUID().toString(),
    var text: String,
    var startMs: Long,
    var endMs: Long
) {
    val durationMs: Long get() = (endMs - startMs).coerceAtLeast(50L)
}

data class CaptionChunk(
    val id: String = UUID.randomUUID().toString(),
    val words: List<CaptionWord>
) {
    val startMs: Long get() = words.firstOrNull()?.startMs ?: 0L
    val endMs: Long get() = words.lastOrNull()?.endMs ?: 0L
    val text: String get() = words.joinToString(" ") { it.text }
}

data class CaptionStyle(
    val presetName: String = "CapCut Viral Yellow",
    val activeWordColorHex: String = "#FFE600",
    val inactiveWordColorHex: String = "#FFFFFF",
    val strokeColorHex: String = "#000000",
    val strokeWidthDp: Float = 6f,
    val shadowColorHex: String = "#CC000000",
    val backgroundColorHex: String = "#4D000000",
    val backgroundStyle: BackgroundBoxStyle = BackgroundBoxStyle.ROUNDED_PILL,
    val fontSizeSp: Int = 30,
    val isBold: Boolean = true,
    val isAllCaps: Boolean = true,
    val positionYRatio: Float = 0.72f,
    val animationEffect: AnimationEffectType = AnimationEffectType.POP_SCALE,
    val chunkMode: ChunkDisplayMode = ChunkDisplayMode.WORDS_2_TO_3
) {
    companion object {
        val PRESETS = listOf(
            CaptionStyle(
                presetName = "CapCut Viral Yellow",
                activeWordColorHex = "#FFE600",
                inactiveWordColorHex = "#FFFFFF",
                strokeColorHex = "#000000",
                strokeWidthDp = 7f,
                shadowColorHex = "#E6000000",
                backgroundColorHex = "#66000000",
                backgroundStyle = BackgroundBoxStyle.ROUNDED_PILL,
                fontSizeSp = 32,
                isBold = true,
                isAllCaps = true,
                animationEffect = AnimationEffectType.POP_SCALE,
                chunkMode = ChunkDisplayMode.WORDS_2_TO_3
            ),
            CaptionStyle(
                presetName = "Hormozi Punch",
                activeWordColorHex = "#FFEB3B",
                inactiveWordColorHex = "#F8FAFC",
                strokeColorHex = "#000000",
                strokeWidthDp = 9f,
                shadowColorHex = "#FF000000",
                backgroundColorHex = "#00000000",
                backgroundStyle = BackgroundBoxStyle.NONE,
                fontSizeSp = 36,
                isBold = true,
                isAllCaps = true,
                animationEffect = AnimationEffectType.BOUNCE,
                chunkMode = ChunkDisplayMode.ONE_WORD
            ),
            CaptionStyle(
                presetName = "Cyber Neon Cyan",
                activeWordColorHex = "#00F5D4",
                inactiveWordColorHex = "#E2E8F0",
                strokeColorHex = "#0F172A",
                strokeWidthDp = 6f,
                shadowColorHex = "#8000F5D4",
                backgroundColorHex = "#80090D16",
                backgroundStyle = BackgroundBoxStyle.ROUNDED_PILL,
                fontSizeSp = 30,
                isBold = true,
                isAllCaps = true,
                animationEffect = AnimationEffectType.POP_SCALE,
                chunkMode = ChunkDisplayMode.WORDS_2_TO_3
            ),
            CaptionStyle(
                presetName = "TikTok Flame Red",
                activeWordColorHex = "#FF3D00",
                inactiveWordColorHex = "#FFFFFF",
                strokeColorHex = "#000000",
                strokeWidthDp = 6f,
                shadowColorHex = "#99FF3D00",
                backgroundColorHex = "#80000000",
                backgroundStyle = BackgroundBoxStyle.ROUNDED_PILL,
                fontSizeSp = 30,
                isBold = true,
                isAllCaps = true,
                animationEffect = AnimationEffectType.POP_SCALE,
                chunkMode = ChunkDisplayMode.WORDS_2_TO_3
            ),
            CaptionStyle(
                presetName = "Beast Lime Glow",
                activeWordColorHex = "#22C55E",
                inactiveWordColorHex = "#FFFFFF",
                strokeColorHex = "#000000",
                strokeWidthDp = 8f,
                shadowColorHex = "#8022C55E",
                backgroundColorHex = "#59000000",
                backgroundStyle = BackgroundBoxStyle.ROUNDED_PILL,
                fontSizeSp = 32,
                isBold = true,
                isAllCaps = true,
                animationEffect = AnimationEffectType.BOUNCE,
                chunkMode = ChunkDisplayMode.WORDS_2_TO_3
            ),
            CaptionStyle(
                presetName = "Clean Minimal Box",
                activeWordColorHex = "#38BDF8",
                inactiveWordColorHex = "#FFFFFF",
                strokeColorHex = "#00000000",
                strokeWidthDp = 0f,
                shadowColorHex = "#00000000",
                backgroundColorHex = "#990F172A",
                backgroundStyle = BackgroundBoxStyle.TRANSLUCENT_DARK,
                fontSizeSp = 26,
                isBold = false,
                isAllCaps = false,
                animationEffect = AnimationEffectType.FADE,
                chunkMode = ChunkDisplayMode.FULL_SENTENCE
            )
        )
    }
}
