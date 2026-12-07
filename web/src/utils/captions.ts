import { CaptionChunk, CaptionWord, ChunkDisplayMode } from "../data/voiceData";

export function makeId(): string {
  if (typeof crypto !== "undefined" && typeof crypto.randomUUID === "function") {
    return crypto.randomUUID();
  }
  return `${Date.now()}-${Math.random().toString(16).slice(2)}`;
}

export function alignWordsWithDuration(text: string, durationMs: number): CaptionWord[] {
  const tokens = text
    .trim()
    .split(/\s+/)
    .filter((w) => w.length > 0);
  if (tokens.length === 0) return [];

  const weights = tokens.map((word) => {
    const cleanLen = word.replace(/[^a-zA-Z0-9\u0900-\u097F]/g, "").length;
    const base = Math.max(2, cleanLen);
    const pauseBoost = /[.,!?]$/.test(word) ? 2.5 : 0;
    return base + pauseBoost;
  });

  const totalWeight = weights.reduce((acc, w) => acc + w, 0) || 1;
  let cursor = 0;

  return tokens.map((word, idx) => {
    const slice = Math.max(120, Math.round((weights[idx] / totalWeight) * durationMs));
    const startMs = cursor;
    const endMs = idx === tokens.length - 1 ? Math.max(startMs + 120, durationMs) : startMs + slice;
    cursor = endMs;
    return {
      id: makeId(),
      text: word,
      startMs,
      endMs
    };
  });
}

export function estimateSpeechDurationMs(text: string, effectiveRate: number): number {
  const wordCount = text.trim().split(/\s+/).filter(Boolean).length;
  if (wordCount === 0) return 0;
  // Base ~155 words/minute at 1.0x rate
  const wpm = 155 * Math.max(0.5, effectiveRate);
  const rawMs = Math.round((wordCount / wpm) * 60_000);
  return Math.max(1500, rawMs);
}

export function groupIntoChunks(
  words: CaptionWord[],
  mode: ChunkDisplayMode
): CaptionChunk[] {
  if (words.length === 0) return [];
  const maxWords = mode === "ONE_WORD" ? 1 : mode === "WORDS_2_TO_3" ? 3 : 8;
  const chunks: CaptionChunk[] = [];

  for (let i = 0; i < words.length; i += maxWords) {
    const slice = words.slice(i, i + maxWords);
    chunks.push({
      id: slice.map((w) => w.id).join("_"),
      words: slice,
      startMs: slice[0].startMs,
      endMs: slice[slice.length - 1].endMs,
      text: slice.map((w) => w.text).join(" ")
    });
  }
  return chunks;
}

export function generateWaveformBars(wordCount: number, count = 42): number[] {
  const seed = Math.max(1, wordCount);
  return Array.from({ length: count }, (_, idx) => {
    const wave = Math.abs(Math.sin((idx + 1) * 0.48 + seed * 0.23) * 0.55 + Math.cos(idx * 0.9) * 0.25);
    return Number(Math.min(1, Math.max(0.22, wave + 0.2)).toFixed(2));
  });
}

export function formatTimeMs(ms: number): string {
  const safe = Math.max(0, Math.floor(ms));
  const totalSec = Math.floor(safe / 1000);
  const min = Math.floor(totalSec / 60);
  const sec = totalSec % 60;
  const centis = Math.floor((safe % 1000) / 10);
  return `${String(min).padStart(2, "0")}:${String(sec).padStart(2, "0")}.${String(centis).padStart(2, "0")}`;
}

function formatSrtTime(ms: number): string {
  const safe = Math.max(0, Math.floor(ms));
  const hours = Math.floor(safe / 3_600_000);
  const minutes = Math.floor((safe % 3_600_000) / 60_000);
  const seconds = Math.floor((safe % 60_000) / 1000);
  const millis = safe % 1000;
  return `${String(hours).padStart(2, "0")}:${String(minutes).padStart(2, "0")}:${String(seconds).padStart(2, "0")},${String(millis).padStart(3, "0")}`;
}

export function generateSrtFromChunks(chunks: CaptionChunk[]): string {
  return chunks
    .map((chunk, idx) => {
      return `${idx + 1}\n${formatSrtTime(chunk.startMs)} --> ${formatSrtTime(chunk.endMs)}\n${chunk.text}\n`;
    })
    .join("\n");
}
