package com.example.captions

import com.example.data.model.CaptionChunk
import com.example.data.model.CaptionWord
import com.example.data.model.ChunkDisplayMode
import java.util.UUID

object CaptionSynchronizer {

    /**
     * Splits raw text into words and calculates aligned timestamps matching total audio duration.
     * Takes into account word length, syllable count, and punctuation pauses.
     */
    fun alignWordsWithAudio(
        text: String,
        totalDurationMs: Long,
        rangeStarts: List<RangeMark> = emptyList()
    ): List<CaptionWord> {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return emptyList()

        // Extract word tokens with their character ranges in the original text
        val tokens = mutableListOf<TokenSpan>()
        val regex = Regex("\\S+")
        for (match in regex.findAll(trimmed)) {
            tokens.add(TokenSpan(match.value, match.range.first, match.range.last))
        }

        if (tokens.isEmpty()) return emptyList()

        // If we have detailed range starts from TextToSpeech UtteranceProgressListener
        if (rangeStarts.size >= tokens.size / 2 && rangeStarts.isNotEmpty()) {
            val result = mutableListOf<CaptionWord>()
            for (i in tokens.indices) {
                val token = tokens[i]
                val mark = rangeStarts.find { it.startChar <= token.startChar && it.endChar >= token.endChar }
                    ?: rangeStarts.minByOrNull { kotlin.math.abs(it.startChar - token.startChar) }

                val startMs = mark?.startMs ?: ((i.toDouble() / tokens.size) * totalDurationMs).toLong()
                val nextStartMs = if (i < tokens.size - 1) {
                    val nextToken = tokens[i + 1]
                    val nextMark = rangeStarts.find { it.startChar <= nextToken.startChar && it.endChar >= nextToken.endChar }
                        ?: rangeStarts.minByOrNull { kotlin.math.abs(it.startChar - nextToken.startChar) }
                    nextMark?.startMs ?: (((i + 1).toDouble() / tokens.size) * totalDurationMs).toLong()
                } else {
                    totalDurationMs
                }

                val endMs = (nextStartMs - 30L).coerceAtLeast(startMs + 60L).coerceAtMost(totalDurationMs)
                result.add(
                    CaptionWord(
                        id = UUID.randomUUID().toString(),
                        text = cleanPunctuationForDisplay(token.text),
                        startMs = startMs,
                        endMs = endMs
                    )
                )
            }
            return result
        }

        // High-precision phonetic & syllable duration weighting
        var totalWeight = 0.0
        val weights = tokens.map { token ->
            val clean = token.text.filter { it.isLetterOrDigit() }
            val charCount = clean.length.coerceAtLeast(1)
            // Weight based on length + syllable estimate
            var weight = charCount.toDouble() * 1.0 + (countSyllables(clean) * 0.8)
            // Extra pause weighting for punctuation
            if (token.text.endsWith(".") || token.text.endsWith("!") || token.text.endsWith("?")) {
                weight += 2.5
            } else if (token.text.endsWith(",") || token.text.endsWith(";") || token.text.endsWith(":")) {
                weight += 1.5
            }
            totalWeight += weight
            weight
        }

        val result = mutableListOf<CaptionWord>()
        var currentMs = 0L

        for (i in tokens.indices) {
            val token = tokens[i]
            val weight = weights[i]
            val duration = ((weight / totalWeight) * totalDurationMs).toLong().coerceAtLeast(90L)

            // Leave brief inter-word gap (20-40ms) unless it's the last word
            val isLast = (i == tokens.lastIndex)
            val pause = if (token.text.any { it in ".!?" }) 120L else if (token.text.any { it in ",;:" }) 60L else 20L
            val wordEndMs = if (isLast) {
                totalDurationMs
            } else {
                (currentMs + duration - pause).coerceAtLeast(currentMs + 60L)
            }

            result.add(
                CaptionWord(
                    id = UUID.randomUUID().toString(),
                    text = cleanPunctuationForDisplay(token.text),
                    startMs = currentMs,
                    endMs = wordEndMs.coerceAtMost(totalDurationMs)
                )
            )

            currentMs += duration
        }

        // Ensure last word ends exactly at total duration
        if (result.isNotEmpty()) {
            val last = result.last()
            result[result.lastIndex] = last.copy(endMs = totalDurationMs.coerceAtLeast(last.startMs + 80L))
        }

        return result
    }

    /**
     * Groups individual caption words into viral short-form chunks for video captions
     */
    fun groupIntoChunks(words: List<CaptionWord>, mode: ChunkDisplayMode): List<CaptionChunk> {
        if (words.isEmpty()) return emptyList()

        val chunks = mutableListOf<CaptionChunk>()
        var currentChunkWords = mutableListOf<CaptionWord>()

        val maxWords = mode.maxWords

        for (i in words.indices) {
            val word = words[i]
            currentChunkWords.add(word)

            val isSentenceEnd = word.text.endsWith(".") || word.text.endsWith("!") || word.text.endsWith("?")
            val isPunctuationPause = word.text.endsWith(",") || word.text.endsWith(";")

            val shouldBreak = when (mode) {
                ChunkDisplayMode.ONE_WORD -> true
                ChunkDisplayMode.WORDS_2_TO_3 -> currentChunkWords.size >= maxWords || (currentChunkWords.size >= 2 && isPunctuationPause) || isSentenceEnd
                ChunkDisplayMode.FULL_SENTENCE -> currentChunkWords.size >= maxWords || isSentenceEnd
            }

            if (shouldBreak || i == words.lastIndex) {
                chunks.add(CaptionChunk(words = currentChunkWords.toList()))
                currentChunkWords = mutableListOf()
            }
        }

        return chunks
    }

    private fun cleanPunctuationForDisplay(word: String): String {
        return word.trim()
    }

    private fun countSyllables(word: String): Int {
        val lower = word.lowercase()
        var count = 0
        var prevIsVowel = false
        val vowels = "aeiouy"

        for (c in lower) {
            val isVowel = vowels.contains(c)
            if (isVowel && !prevIsVowel) {
                count++
            }
            prevIsVowel = isVowel
        }

        if (lower.endsWith("e") && count > 1) {
            count--
        }
        return count.coerceAtLeast(1)
    }

    data class TokenSpan(val text: String, val startChar: Int, val endChar: Int)
    data class RangeMark(val startChar: Int, val endChar: Int, val startMs: Long)
}
