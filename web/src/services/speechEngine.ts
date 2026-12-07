import { CaptionWord, VoiceDeliveryTone, VoicePersona } from "../data/voiceData";
import {
  alignWordsWithDuration,
  estimateSpeechDurationMs,
  generateWaveformBars
} from "../utils/captions";

const API_BASE = (import.meta.env.VITE_API_BASE_URL || "").replace(/\/$/, "");

export interface SynthesisOutput {
  mode: "gemini-audio" | "web-speech";
  audioUrl?: string;
  durationMs: number;
  words: CaptionWord[];
  waveform: number[];
  engineUsed: string;
  note: string;
}

export async function checkBackendHealth(): Promise<{
  reachable: boolean;
  geminiConfigured: boolean;
}> {
  try {
    const controller = new AbortController();
    const timer = window.setTimeout(() => controller.abort(), 3500);
    const resp = await fetch(`${API_BASE}/api/health`, {
      signal: controller.signal
    });
    window.clearTimeout(timer);
    if (!resp.ok) return { reachable: false, geminiConfigured: false };
    const data = await resp.json();
    return {
      reachable: Boolean(data?.ok),
      geminiConfigured: Boolean(data?.geminiConfigured)
    };
  } catch {
    return { reachable: false, geminiConfigured: false };
  }
}

function base64ToWavUrl(base64: string, mimeType = "audio/wav"): string {
  const binary = atob(base64);
  const bytes = new Uint8Array(binary.length);
  for (let i = 0; i < binary.length; i += 1) {
    bytes[i] = binary.charCodeAt(i);
  }
  const blob = new Blob([bytes], { type: mimeType });
  return URL.createObjectURL(blob);
}

async function getAudioDurationMs(url: string): Promise<number> {
  return new Promise((resolve) => {
    const audio = new Audio(url);
    audio.addEventListener("loadedmetadata", () => {
      const ms = Number.isFinite(audio.duration) ? Math.round(audio.duration * 1000) : 3500;
      resolve(Math.max(1000, ms));
    });
    audio.addEventListener("error", () => resolve(3500));
  });
}

export function pickBrowserVoice(persona: VoicePersona): SpeechSynthesisVoice | null {
  if (typeof window === "undefined" || !("speechSynthesis" in window)) return null;
  const voices = window.speechSynthesis.getVoices();
  if (!voices || voices.length === 0) return null;

  const targetLang = persona.preferredLocale.split("-")[0].toLowerCase();
  const isMale = persona.gender === "Male" || Boolean(persona.isBoyVoice);

  const exactLocale = voices.find((v) => {
    const langMatch = v.lang.toLowerCase() === persona.preferredLocale.toLowerCase();
    const genderHint = isMale
      ? /male|guy|boy|rishi|prabhat|madhur|david|mark|alex|daniel/i.test(v.name)
      : /female|woman|swara|neerja|samantha|zira|karen/i.test(v.name);
    return langMatch && genderHint;
  });
  if (exactLocale) return exactLocale;

  const langMatch = voices.find((v) => v.lang.toLowerCase().startsWith(targetLang));
  if (langMatch) return langMatch;

  return (
    voices.find((v) => v.lang.toLowerCase().startsWith("en")) ||
    voices[0] ||
    null
  );
}

export async function synthesizeVoiceAndCaptions(params: {
  text: string;
  persona: VoicePersona;
  tone: VoiceDeliveryTone;
  rate: number;
  pitch: number;
  isOnline: boolean;
}): Promise<SynthesisOutput> {
  const { text, persona, tone, rate, isOnline } = params;
  const effectiveRate = Math.min(2, Math.max(0.5, rate * tone.rateModifier));
  const wordCount = text.trim().split(/\s+/).filter(Boolean).length;

  // Route Gemini Neural AI voices securely through Express proxy when online
  if (persona.isGeminiVoice && isOnline) {
    try {
      const resp = await fetch(`${API_BASE}/api/tts`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
          text,
          voiceName: persona.geminiVoiceName || "Puck"
        })
      });

      if (resp.ok) {
        const data = await resp.json();
        if (data?.audioBase64) {
          const audioUrl = base64ToWavUrl(data.audioBase64, data.mimeType || "audio/wav");
          const durationMs = await getAudioDurationMs(audioUrl);
          const words = alignWordsWithDuration(text, durationMs);
          return {
            mode: "gemini-audio",
            audioUrl,
            durationMs,
            words,
            waveform: generateWaveformBars(wordCount),
            engineUsed: `Gemini Neural AI (${persona.name})`,
            note: `Generated ${(durationMs / 1000).toFixed(1)}s via secure Express Gemini proxy`
          };
        }
      }
    } catch {
      // Fall through gracefully to Web Speech API
    }
  }

  // Universal cross-browser Web Speech API synthesis + live word alignment
  const durationMs = estimateSpeechDurationMs(text, effectiveRate);
  const words = alignWordsWithDuration(text, durationMs);
  const matchedVoice = pickBrowserVoice(persona);

  const note = !isOnline && persona.isGeminiVoice
    ? "Offline mode: playing via on-device Web Speech API with synchronized captions"
    : matchedVoice
      ? `Ready with Web Speech (${matchedVoice.name}) & synchronized captions`
      : "Ready with Web Speech API & synchronized animated captions";

  return {
    mode: "web-speech",
    durationMs,
    words,
    waveform: generateWaveformBars(wordCount),
    engineUsed: matchedVoice ? `Web Speech (${matchedVoice.lang})` : "Web Speech API",
    note
  };
}
