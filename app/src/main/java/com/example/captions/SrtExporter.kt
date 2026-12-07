package com.example.captions

import com.example.data.model.CaptionChunk
import com.example.data.model.CaptionWord
import java.util.Locale

object SrtExporter {

    fun generateSrtFromChunks(chunks: List<CaptionChunk>): String {
        val sb = StringBuilder()
        for (i in chunks.indices) {
            val chunk = chunks[i]
            sb.append(i + 1).append("\n")
            sb.append(formatSrtTimestamp(chunk.startMs))
                .append(" --> ")
                .append(formatSrtTimestamp(chunk.endMs))
                .append("\n")
            sb.append(chunk.text).append("\n\n")
        }
        return sb.toString()
    }

    fun generateSrtFromWords(words: List<CaptionWord>): String {
        val sb = StringBuilder()
        for (i in words.indices) {
            val word = words[i]
            sb.append(i + 1).append("\n")
            sb.append(formatSrtTimestamp(word.startMs))
                .append(" --> ")
                .append(formatSrtTimestamp(word.endMs))
                .append("\n")
            sb.append(word.text).append("\n\n")
        }
        return sb.toString()
    }

    fun generateVttFromChunks(chunks: List<CaptionChunk>): String {
        val sb = StringBuilder()
        sb.append("WEBVTT\n\n")
        for (i in chunks.indices) {
            val chunk = chunks[i]
            sb.append(formatVttTimestamp(chunk.startMs))
                .append(" --> ")
                .append(formatVttTimestamp(chunk.endMs))
                .append("\n")
            sb.append(chunk.text).append("\n\n")
        }
        return sb.toString()
    }

    private fun formatSrtTimestamp(ms: Long): String {
        val hours = ms / 3600000
        val minutes = (ms % 3600000) / 60000
        val seconds = (ms % 60000) / 1000
        val millis = ms % 1000
        return String.format(Locale.US, "%02d:%02d:%02d,%03d", hours, minutes, seconds, millis)
    }

    private fun formatVttTimestamp(ms: Long): String {
        val hours = ms / 3600000
        val minutes = (ms % 3600000) / 60000
        val seconds = (ms % 60000) / 1000
        val millis = ms % 1000
        return String.format(Locale.US, "%02d:%02d:%02d.%03d", hours, minutes, seconds, millis)
    }
}
