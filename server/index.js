import "dotenv/config";
import express from "express";
import cors from "cors";
import fs from "node:fs";
import path from "node:path";
import { fileURLToPath } from "node:url";

const __filename = fileURLToPath(import.meta.url);
const __dirname = path.dirname(__filename);

const app = express();
const PORT = Number(process.env.PORT || 3001);
const MODEL_NAME = "gemini-2.5-flash-preview-tts";
const GEMINI_BASE = "https://generativelanguage.googleapis.com/v1beta/models";
const ALLOWED_VOICES = new Set(["Puck", "Charon", "Fenrir", "Kore", "Aoede"]);

// Security & CORS configuration
const allowedOriginsRaw = (process.env.ALLOWED_ORIGINS || "*").trim();
app.use(
  cors({
    origin: (origin, callback) => {
      if (!origin || allowedOriginsRaw === "*") {
        return callback(null, true);
      }
      const list = allowedOriginsRaw.split(",").map((s) => s.trim());
      if (
        list.includes(origin) ||
        origin.startsWith("capacitor://") ||
        origin.startsWith("http://localhost") ||
        origin.startsWith("https://localhost")
      ) {
        return callback(null, true);
      }
      return callback(new Error("Origin not allowed by CORS"));
    }
  })
);

app.use((_req, res, next) => {
  res.setHeader("X-Content-Type-Options", "nosniff");
  res.setHeader("X-Frame-Options", "SAMEORIGIN");
  res.setHeader("Referrer-Policy", "strict-origin-when-cross-origin");
  next();
});

app.use(express.json({ limit: "64kb" }));

// Lightweight in-memory rate limiter per IP
const rateMap = new Map();
function rateLimit(req, res, next) {
  const ip = req.ip || "unknown";
  const now = Date.now();
  const windowMs = 60_000;
  const maxReqs = 30;
  const entry = rateMap.get(ip) || { count: 0, resetAt: now + windowMs };
  if (now > entry.resetAt) {
    entry.count = 0;
    entry.resetAt = now + windowMs;
  }
  entry.count += 1;
  rateMap.set(ip, entry);
  if (entry.count > maxReqs) {
    return res.status(429).json({
      error: "Rate limit exceeded. Please wait a minute and try again."
    });
  }
  next();
}

function getGeminiApiKey() {
  const key = (process.env.GEMINI_API_KEY || "").trim();
  if (!key || key === "MY_GEMINI_API_KEY") return null;
  return key;
}

function isWavBuffer(buf) {
  return (
    buf.length >= 4 &&
    buf[0] === 0x52 &&
    buf[1] === 0x49 &&
    buf[2] === 0x46 &&
    buf[3] === 0x46
  );
}

function wrapPcmAsWav(pcmBuffer, sampleRate = 24000, channels = 1, bitDepth = 16) {
  const byteRate = (sampleRate * channels * bitDepth) / 8;
  const blockAlign = (channels * bitDepth) / 8;
  const header = Buffer.alloc(44);
  header.write("RIFF", 0);
  header.writeUInt32LE(pcmBuffer.length + 36, 4);
  header.write("WAVE", 8);
  header.write("fmt ", 12);
  header.writeUInt32LE(16, 16);
  header.writeUInt16LE(1, 20);
  header.writeUInt16LE(channels, 22);
  header.writeUInt32LE(sampleRate, 24);
  header.writeUInt32LE(byteRate, 28);
  header.writeUInt16LE(blockAlign, 32);
  header.writeUInt16LE(bitDepth, 34);
  header.write("data", 36);
  header.writeUInt32LE(pcmBuffer.length, 40);
  return Buffer.concat([header, pcmBuffer]);
}

app.get("/api/health", (_req, res) => {
  res.json({
    ok: true,
    service: "voicecap-api",
    geminiConfigured: Boolean(getGeminiApiKey()),
    timestamp: new Date().toISOString()
  });
});

app.post("/api/tts", rateLimit, async (req, res) => {
  try {
    const apiKey = getGeminiApiKey();
    if (!apiKey) {
      return res.status(503).json({
        error: "GEMINI_API_KEY is not configured on the server.",
        fallbackRecommended: true
      });
    }

    const rawText = typeof req.body?.text === "string" ? req.body.text.trim() : "";
    const requestedVoice = typeof req.body?.voiceName === "string" ? req.body.voiceName.trim() : "Puck";
    const voiceName = ALLOWED_VOICES.has(requestedVoice) ? requestedVoice : "Puck";

    if (!rawText) {
      return res.status(400).json({ error: "Text is required." });
    }
    if (rawText.length > 2500) {
      return res.status(400).json({ error: "Text exceeds maximum 2500 characters." });
    }

    const endpoint = `${GEMINI_BASE}/${MODEL_NAME}:generateContent?key=${encodeURIComponent(apiKey)}`;
    const upstream = await fetch(endpoint, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({
        contents: [{ parts: [{ text: rawText }] }],
        generationConfig: {
          responseModalities: ["AUDIO"],
          speechConfig: {
            voiceConfig: {
              prebuiltVoiceConfig: { voiceName }
            }
          }
        }
      })
    });

    if (!upstream.ok) {
      const errText = await upstream.text();
      return res.status(upstream.status).json({
        error: `Gemini TTS upstream error (${upstream.status})`,
        details: errText.slice(0, 300),
        fallbackRecommended: true
      });
    }

    const data = await upstream.json();
    const parts = data?.candidates?.[0]?.content?.parts || [];
    const audioPart = parts.find((p) => p?.inlineData?.data);
    if (!audioPart) {
      return res.status(502).json({
        error: "No audio returned by Gemini TTS.",
        fallbackRecommended: true
      });
    }

    const rawBytes = Buffer.from(audioPart.inlineData.data, "base64");
    const mimeType = audioPart.inlineData.mimeType || "audio/wav";
    const finalWav =
      mimeType.includes("pcm") || (!mimeType.includes("wav") && !isWavBuffer(rawBytes))
        ? wrapPcmAsWav(rawBytes, 24000, 1, 16)
        : rawBytes;

    return res.json({
      audioBase64: finalWav.toString("base64"),
      mimeType: "audio/wav",
      voiceName
    });
  } catch (err) {
    return res.status(500).json({
      error: err instanceof Error ? err.message : "Unexpected server error",
      fallbackRecommended: true
    });
  }
});

// Serve production Web PWA build when present (ideal for custom domain single-origin deployment)
const webDistDir = path.resolve(__dirname, "../web/dist");
if (fs.existsSync(webDistDir)) {
  app.use(express.static(webDistDir, { maxAge: "1d" }));
  app.get("*", (req, res, next) => {
    if (req.path.startsWith("/api/")) return next();
    res.sendFile(path.join(webDistDir, "index.html"));
  });
}

app.listen(PORT, () => {
  console.log(`VoiceCap API server listening on http://localhost:${PORT}`);
});
