import React, { useEffect, useMemo, useRef, useState } from "react";
import {
  Check,
  ClipboardPaste,
  Cloud,
  CloudOff,
  Download,
  FileText,
  Mic,
  Moon,
  Palette,
  Play,
  Plus,
  Sparkles,
  Subtitles,
  Sun,
  Trash2,
  Video,
  X
} from "lucide-react";
import {
  AnimationEffectType,
  BackgroundBoxStyle,
  CAPTION_PRESETS,
  CaptionStyle,
  CaptionWord,
  ChunkDisplayMode,
  DELIVERY_TONES,
  VIRAL_TEMPLATES,
  VOICE_CATEGORIES,
  VOICE_PERSONAS,
  VoiceCategory,
  VoiceDeliveryTone,
  VoicePersona
} from "./data/voiceData";
import {
  formatTimeMs,
  generateSrtFromChunks,
  groupIntoChunks,
  makeId
} from "./utils/captions";
import {
  checkBackendHealth,
  pickBrowserVoice,
  synthesizeVoiceAndCaptions
} from "./services/speechEngine";
import {
  initCapacitorChrome,
  subscribeAndroidBackButton,
  subscribeConnectivity
} from "./services/capacitorBridge";
import { ReelPreviewStage } from "./components/ReelPreviewStage";

interface SavedProject {
  id: string;
  title: string;
  text: string;
  voiceId: string;
  voiceName: string;
  toneId: string;
  rate: number;
  pitch: number;
  durationMs: number;
  words: CaptionWord[];
  style: CaptionStyle;
  createdAt: number;
}

interface BeforeInstallPromptEvent extends Event {
  prompt: () => Promise<void>;
  userChoice: Promise<{ outcome: "accepted" | "dismissed" }>;
}

const STORAGE_PROJECTS_KEY = "voicecap_web_projects_v1";
const STORAGE_THEME_KEY = "voicecap_theme_mode";

export const App: React.FC = () => {
  const [isDark, setIsDark] = useState<boolean>(() => {
    const saved = localStorage.getItem(STORAGE_THEME_KEY);
    return saved !== "light";
  });
  const [activeTab, setActiveTab] = useState<number>(0);
  const [isOnline, setIsOnline] = useState<boolean>(() =>
    typeof navigator !== "undefined" ? navigator.onLine : true
  );
  const [backendReady, setBackendReady] = useState<boolean>(false);

  // Voice & Script State
  const [inputText, setInputText] = useState<string>(VIRAL_TEMPLATES[0].script);
  const [selectedCategory, setSelectedCategory] = useState<VoiceCategory>("BOY_CREATORS");
  const [selectedPersona, setSelectedPersona] = useState<VoicePersona>(VOICE_PERSONAS[0]);
  const [selectedTone, setSelectedTone] = useState<VoiceDeliveryTone>(DELIVERY_TONES[0]);
  const [speechRate, setSpeechRate] = useState<number>(VOICE_PERSONAS[0].defaultRate);
  const [speechPitch, setSpeechPitch] = useState<number>(VOICE_PERSONAS[0].defaultPitch);

  // Captions & Style State
  const [captionStyle, setCaptionStyle] = useState<CaptionStyle>(CAPTION_PRESETS[0]);
  const [words, setWords] = useState<CaptionWord[]>([]);
  const [durationMs, setDurationMs] = useState<number>(0);
  const [waveform, setWaveform] = useState<number[]>([]);
  const [audioUrl, setAudioUrl] = useState<string | undefined>(undefined);
  const [synthesisMode, setSynthesisMode] = useState<"gemini-audio" | "web-speech">("web-speech");
  const [isGenerating, setIsGenerating] = useState<boolean>(false);
  const [statusMessage, setStatusMessage] = useState<string>(
    "Ready to generate expressive voiceover & animated captions"
  );

  // Playback State
  const [isPlaying, setIsPlaying] = useState<boolean>(false);
  const [currentPositionMs, setCurrentPositionMs] = useState<number>(0);

  // Modals / Word Editor
  const [editingWord, setEditingWord] = useState<CaptionWord | null>(null);
  const [editWordText, setEditWordText] = useState<string>("");
  const [showAddWord, setShowAddWord] = useState<boolean>(false);
  const [newWordText, setNewWordText] = useState<string>("");

  // PWA Install Prompt
  const [installPrompt, setInstallPrompt] = useState<BeforeInstallPromptEvent | null>(null);
  const [showIosTip, setShowIosTip] = useState<boolean>(false);

  // Saved Projects
  const [savedProjects, setSavedProjects] = useState<SavedProject[]>(() => {
    try {
      const raw = localStorage.getItem(STORAGE_PROJECTS_KEY);
      return raw ? (JSON.parse(raw) as SavedProject[]) : [];
    } catch {
      return [];
    }
  });

  const audioRef = useRef<HTMLAudioElement | null>(null);
  const rafRef = useRef<number | null>(null);
  const playStartPerfRef = useRef<number>(0);
  const playStartOffsetRef = useRef<number>(0);

  const chunks = useMemo(
    () => groupIntoChunks(words, captionStyle.chunkMode),
    [words, captionStyle.chunkMode]
  );

  const filteredPersonas = useMemo(() => {
    switch (selectedCategory) {
      case "BOY_CREATORS":
        return VOICE_PERSONAS.filter((p) => p.isBoyVoice);
      case "VIRAL_REEL":
        return VOICE_PERSONAS.filter((p) => p.category === "VIRAL_REEL");
      case "GEMINI_AI":
        return VOICE_PERSONAS.filter((p) => p.isGeminiVoice);
      default:
        return VOICE_PERSONAS;
    }
  }, [selectedCategory]);

  // Apply Dark/Light Liquid Glass Theme & Capacitor Chrome
  useEffect(() => {
    document.documentElement.setAttribute("data-theme", isDark ? "dark" : "light");
    const themeMeta = document.querySelector('meta[name="theme-color"]');
    if (themeMeta) {
      themeMeta.setAttribute("content", isDark ? "#070A10" : "#EAF0FF");
    }
    localStorage.setItem(STORAGE_THEME_KEY, isDark ? "dark" : "light");
    initCapacitorChrome(isDark);
  }, [isDark]);

  // Connectivity & Backend Health
  useEffect(() => {
    const unsubConn = subscribeConnectivity((online) => setIsOnline(online));
    checkBackendHealth().then((health) => {
      setBackendReady(health.reachable && health.geminiConfigured);
    });

    const handleBeforeInstall = (e: Event) => {
      e.preventDefault();
      setInstallPrompt(e as BeforeInstallPromptEvent);
    };
    window.addEventListener("beforeinstallprompt", handleBeforeInstall);

    // Safari iOS detection for manual Add to Home Screen hint
    const ua = window.navigator.userAgent;
    const isIosSafari = /iPad|iPhone|iPod/.test(ua) && !/CriOS|FxiOS/.test(ua);
    const isStandalone = window.matchMedia("(display-mode: standalone)").matches;
    if (isIosSafari && !isStandalone) {
      setShowIosTip(true);
    }

    return () => {
      unsubConn();
      window.removeEventListener("beforeinstallprompt", handleBeforeInstall);
    };
  }, []);

  // Android Hardware Back Button Handling (Capacitor + Browser History)
  useEffect(() => {
    const unsubBack = subscribeAndroidBackButton(() => {
      if (editingWord) {
        setEditingWord(null);
        return true;
      }
      if (showAddWord) {
        setShowAddWord(false);
        return true;
      }
      if (activeTab !== 0) {
        setActiveTab(0);
        return true;
      }
      return false;
    });
    return unsubBack;
  }, [activeTab, editingWord, showAddWord]);

  // Initial synthesis on load
  useEffect(() => {
    handleGenerate(false);
    return () => {
      stopPlayback();
    };
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  const stopPlayback = () => {
    if (rafRef.current !== null) {
      cancelAnimationFrame(rafRef.current);
      rafRef.current = null;
    }
    if (audioRef.current) {
      audioRef.current.pause();
    }
    if (typeof window !== "undefined" && "speechSynthesis" in window) {
      window.speechSynthesis.cancel();
    }
    setIsPlaying(false);
  };

  const startPlayback = (fromMs = currentPositionMs) => {
    if (durationMs <= 0) return;
    stopPlayback();

    const startOffset = fromMs >= durationMs - 80 ? 0 : fromMs;
    setCurrentPositionMs(startOffset);

    if (synthesisMode === "gemini-audio" && audioUrl) {
      const audio = new Audio(audioUrl);
      audioRef.current = audio;
      audio.currentTime = startOffset / 1000;
      audio.onended = () => {
        setIsPlaying(false);
        setCurrentPositionMs(durationMs);
        if (rafRef.current !== null) cancelAnimationFrame(rafRef.current);
      };
      audio.play().catch(() => {});

      const tickAudio = () => {
        if (!audioRef.current || audioRef.current.paused) return;
        setCurrentPositionMs(Math.round(audioRef.current.currentTime * 1000));
        rafRef.current = requestAnimationFrame(tickAudio);
      };
      setIsPlaying(true);
      rafRef.current = requestAnimationFrame(tickAudio);
      return;
    }

    // Web Speech API + synchronized live word boundary/timer loop
    if (typeof window !== "undefined" && "speechSynthesis" in window) {
      const utterance = new SpeechSynthesisUtterance(inputText);
      const voice = pickBrowserVoice(selectedPersona);
      if (voice) {
        utterance.voice = voice;
        utterance.lang = voice.lang;
      } else {
        utterance.lang = selectedPersona.preferredLocale;
      }
      utterance.rate = Math.min(2, Math.max(0.5, speechRate * selectedTone.rateModifier));
      utterance.pitch = Math.min(1.6, Math.max(0.5, speechPitch * selectedTone.pitchModifier));

      utterance.onend = () => {
        setIsPlaying(false);
        setCurrentPositionMs(durationMs);
        if (rafRef.current !== null) cancelAnimationFrame(rafRef.current);
      };

      window.speechSynthesis.speak(utterance);
    }

    playStartPerfRef.current = performance.now();
    playStartOffsetRef.current = startOffset;
    setIsPlaying(true);

    const tickSpeech = (now: number) => {
      const elapsed = now - playStartPerfRef.current;
      const nextPos = Math.min(durationMs, playStartOffsetRef.current + elapsed);
      setCurrentPositionMs(Math.round(nextPos));
      if (nextPos < durationMs) {
        rafRef.current = requestAnimationFrame(tickSpeech);
      } else {
        setIsPlaying(false);
      }
    };
    rafRef.current = requestAnimationFrame(tickSpeech);
  };

  const togglePlayPause = () => {
    if (isPlaying) {
      stopPlayback();
    } else {
      startPlayback(currentPositionMs);
    }
  };

  const handleSeek = (ms: number) => {
    const clamped = Math.max(0, Math.min(durationMs, ms));
    setCurrentPositionMs(clamped);
    if (isPlaying) {
      startPlayback(clamped);
    }
  };

  const handleGenerate = async (autoPlay = true) => {
    const trimmed = inputText.trim();
    if (!trimmed) {
      setStatusMessage("Please enter some text to generate voice & captions.");
      return;
    }

    stopPlayback();
    setIsGenerating(true);
    setStatusMessage("Synthesizing voice & aligning caption timestamps...");

    const result = await synthesizeVoiceAndCaptions({
      text: trimmed,
      persona: selectedPersona,
      tone: selectedTone,
      rate: speechRate,
      pitch: speechPitch,
      isOnline
    });

    setSynthesisMode(result.mode);
    setAudioUrl(result.audioUrl);
    setDurationMs(result.durationMs);
    setWords(result.words);
    setWaveform(result.waveform);
    setCurrentPositionMs(0);
    setStatusMessage(result.note);
    setIsGenerating(false);

    // Save to local project history
    const newProject: SavedProject = {
      id: makeId(),
      title: `${trimmed.slice(0, 32)}...`,
      text: trimmed,
      voiceId: selectedPersona.id,
      voiceName: selectedPersona.name,
      toneId: selectedTone.id,
      rate: speechRate,
      pitch: speechPitch,
      durationMs: result.durationMs,
      words: result.words,
      style: captionStyle,
      createdAt: Date.now()
    };
    const updated = [newProject, ...savedProjects].slice(0, 12);
    setSavedProjects(updated);
    try {
      localStorage.setItem(STORAGE_PROJECTS_KEY, JSON.stringify(updated));
    } catch {
      // Ignore storage quota errors
    }

    if (autoPlay) {
      window.setTimeout(() => startPlayback(0), 80);
    }
  };

  const handleSelectPersona = (persona: VoicePersona) => {
    setSelectedPersona(persona);
    setSpeechRate(persona.defaultRate);
    setSpeechPitch(persona.defaultPitch);
  };

  const handleExportSrt = () => {
    if (chunks.length === 0) return;
    const srt = generateSrtFromChunks(chunks);
    const blob = new Blob([srt], { type: "text/plain;charset=utf-8" });
    const url = URL.createObjectURL(blob);
    const a = document.createElement("a");
    a.href = url;
    a.download = "VoiceCap_Captions.srt";
    a.click();
    URL.revokeObjectURL(url);
    setStatusMessage("Downloaded VoiceCap_Captions.srt");
  };

  const handleDownloadWav = () => {
    if (!audioUrl) return;
    const a = document.createElement("a");
    a.href = audioUrl;
    a.download = `VoiceCap_${selectedPersona.id}.wav`;
    a.click();
    setStatusMessage("Downloaded Gemini Neural WAV audio");
  };

  const handleInstallPwa = async () => {
    if (!installPrompt) return;
    await installPrompt.prompt();
    await installPrompt.userChoice;
    setInstallPrompt(null);
  };

  const tabs = [
    { label: "Voice", fullLabel: "Voice Studio", icon: Mic },
    { label: "Captions", fullLabel: "Auto Captions", icon: Subtitles },
    { label: "Style", fullLabel: "Style & Preset", icon: Palette },
    { label: "Preview", fullLabel: "Preview & Export", icon: Video }
  ];

  const wordCount = inputText.trim().split(/\s+/).filter(Boolean).length;

  return (
    <div className="liquid-shell">
      {/* Ambient Liquid Glass Refraction Orbs */}
      <div className="ambient-orbs" aria-hidden="true">
        <div className="orb orb-1" />
        <div className="orb orb-2" />
        <div className="orb orb-3" />
      </div>

      {/* Top Glass Header */}
      <header className="glass-header">
        <div className="brand-row">
          <img src="/icons/icon-192.png" alt="VoiceCap Logo" className="brand-logo" />
          <div>
            <div className="brand-title">
              Voice<span style={{ color: "var(--accent-cyan)" }}>Cap</span>
            </div>
            <div className="brand-subtitle">
              Liquid Glass AI Voice &amp; Caption Studio
            </div>
          </div>
        </div>

        <div className="header-actions">
          <div className="pill-btn" title={isOnline ? "Connected" : "Offline mode active"}>
            {isOnline ? (
              <Cloud size={14} color="var(--accent-green)" />
            ) : (
              <CloudOff size={14} color="#F59E0B" />
            )}
            <span>{isOnline ? (backendReady ? "AI Online" : "Online") : "Offline"}</span>
          </div>

          {installPrompt && (
            <button type="button" className="pill-btn active" onClick={handleInstallPwa}>
              <Download size={14} />
              <span>Install App</span>
            </button>
          )}

          <button
            type="button"
            className="icon-btn"
            onClick={() => setIsDark((d) => !d)}
            aria-label={isDark ? "Switch to Light Theme" : "Switch to Dark Theme"}
            title={isDark ? "Switch to Light Liquid Glass" : "Switch to Dark Liquid Glass"}
          >
            {isDark ? <Sun size={18} color="#FFE600" /> : <Moon size={18} color="#7C3AED" />}
          </button>

          {durationMs > 0 && (
            <button
              type="button"
              className={`pill-btn ${isPlaying ? "active" : ""}`}
              onClick={togglePlayPause}
            >
              <Play size={14} />
              <span>{isPlaying ? "Playing" : "Preview"}</span>
            </button>
          )}
        </div>
      </header>

      <div className="studio-frame">
        {/* Tablet / Desktop Left Glass Navigation Rail */}
        <aside className="glass-sidebar" aria-label="Studio Navigation">
          {tabs.map((t, idx) => {
            const Icon = t.icon;
            return (
              <button
                key={t.label}
                type="button"
                className={`nav-btn ${activeTab === idx ? "active" : ""}`}
                onClick={() => setActiveTab(idx)}
              >
                <Icon size={20} />
                <span>{t.label}</span>
              </button>
            );
          })}
        </aside>

        {/* Main Studio Workspace */}
        <main className="studio-main">
          {showIosTip && (
            <div
              className="glass-card"
              style={{
                padding: "10px 14px",
                marginBottom: 14,
                display: "flex",
                justifyContent: "space-between",
                alignItems: "center",
                gap: 10
              }}
            >
              <span style={{ fontSize: 12, color: "var(--text-secondary)" }}>
                Install on iPhone/iPad Safari: tap <strong>Share</strong> → <strong>Add to Home Screen</strong>.
              </span>
              <button
                type="button"
                className="icon-btn"
                onClick={() => setShowIosTip(false)}
                aria-label="Dismiss tip"
              >
                <X size={16} />
              </button>
            </div>
          )}

          <div className={`split-workspace ${activeTab !== 3 ? "has-stage" : ""}`}>
            <div>
              {/* TAB 0: VOICE STUDIO */}
              {activeTab === 0 && (
                <div style={{ display: "flex", flexDirection: "column", gap: 16 }}>
                  <div>
                    <p className="section-label">Viral Reel Hook Templates</p>
                    <div className="h-scroll">
                      {VIRAL_TEMPLATES.map((tpl) => (
                        <button
                          key={tpl.title}
                          type="button"
                          className="pill-btn"
                          style={{ whiteSpace: "nowrap", color: "var(--accent-highlight)" }}
                          onClick={() => setInputText(tpl.script)}
                        >
                          {tpl.title}
                        </button>
                      ))}
                    </div>
                  </div>

                  {/* Script Input Glass Card */}
                  <section className="glass-card" style={{ padding: 16 }}>
                    <div
                      style={{
                        display: "flex",
                        justifyContent: "space-between",
                        alignItems: "center",
                        marginBottom: 8
                      }}
                    >
                      <strong style={{ fontSize: 14 }}>Script / Spoken Text</strong>
                      <div style={{ display: "flex", gap: 6 }}>
                        <button
                          type="button"
                          className="icon-btn"
                          aria-label="Paste text"
                          onClick={async () => {
                            try {
                              const clip = await navigator.clipboard.readText();
                              if (clip) setInputText(clip);
                            } catch {
                              setStatusMessage("Use Ctrl/Cmd+V to paste into the script box.");
                            }
                          }}
                        >
                          <ClipboardPaste size={16} color="var(--accent-cyan)" />
                        </button>
                        <button
                          type="button"
                          className="icon-btn"
                          aria-label="Clear text"
                          onClick={() => setInputText("")}
                        >
                          <X size={16} />
                        </button>
                      </div>
                    </div>

                    <textarea
                      className="script-textarea"
                      value={inputText}
                      onChange={(e) => setInputText(e.target.value)}
                      placeholder="Type or paste your video script here..."
                    />

                    <div
                      style={{
                        display: "flex",
                        justifyContent: "space-between",
                        fontSize: 11,
                        color: "var(--text-secondary)",
                        marginTop: 6
                      }}
                    >
                      <span>{wordCount} words</span>
                      <span>{inputText.length} characters</span>
                    </div>
                  </section>

                  {/* Personas Section */}
                  <div>
                    <div
                      style={{
                        display: "flex",
                        justifyContent: "space-between",
                        alignItems: "center",
                        marginBottom: 8
                      }}
                    >
                      <p className="section-label" style={{ margin: 0 }}>
                        AI Voice Personas ({filteredPersonas.length})
                      </p>
                      {selectedCategory === "BOY_CREATORS" && (
                        <span
                          className="pill-btn"
                          style={{
                            minHeight: 28,
                            padding: "2px 10px",
                            fontSize: 11,
                            background: "var(--badge-bg)",
                            color: "var(--accent-highlight)"
                          }}
                        >
                          🔥 14 Boy Voices Available
                        </span>
                      )}
                    </div>

                    <div className="h-scroll" style={{ marginBottom: 10 }}>
                      {VOICE_CATEGORIES.map((cat) => (
                        <button
                          key={cat.id}
                          type="button"
                          className={`pill-btn ${selectedCategory === cat.id ? "active" : ""}`}
                          style={{ whiteSpace: "nowrap" }}
                          onClick={() => setSelectedCategory(cat.id)}
                        >
                          {cat.label}
                        </button>
                      ))}
                    </div>

                    <div className="h-scroll">
                      {filteredPersonas.map((persona) => {
                        const isSelected = persona.id === selectedPersona.id;
                        return (
                          <div
                            key={persona.id}
                            className={`glass-card persona-card ${isSelected ? "selected" : ""}`}
                            onClick={() => handleSelectPersona(persona)}
                            role="button"
                            tabIndex={0}
                            onKeyDown={(e) => {
                              if (e.key === "Enter" || e.key === " ") {
                                e.preventDefault();
                                handleSelectPersona(persona);
                              }
                            }}
                          >
                            <div
                              style={{
                                display: "flex",
                                justifyContent: "space-between",
                                alignItems: "center"
                              }}
                            >
                              <div
                                style={{
                                  width: 38,
                                  height: 38,
                                  borderRadius: "50%",
                                  background: persona.avatarColor,
                                  display: "flex",
                                  alignItems: "center",
                                  justifyContent: "center",
                                  color: "#fff",
                                  fontWeight: 800
                                }}
                              >
                                {persona.isBoyVoice ? "👦" : persona.name.slice(0, 1)}
                              </div>
                              <span
                                className="pill-btn"
                                style={{
                                  minHeight: 24,
                                  padding: "2px 8px",
                                  fontSize: 10,
                                  color: persona.isGeminiVoice
                                    ? "var(--accent-cyan)"
                                    : "var(--accent-highlight)"
                                }}
                              >
                                {persona.badge}
                              </span>
                            </div>

                            <strong style={{ fontSize: 14 }}>{persona.name}</strong>

                            <div style={{ display: "flex", alignItems: "center", gap: 6 }}>
                              <span
                                style={{
                                  fontSize: 10,
                                  fontWeight: 700,
                                  padding: "2px 6px",
                                  borderRadius: 6,
                                  color: "var(--accent-cyan)",
                                  background: "rgba(6, 182, 212, 0.14)"
                                }}
                              >
                                {persona.vibeTag}
                              </span>
                              {persona.preferredLocale === "hi-IN" && (
                                <span style={{ fontSize: 10, color: "var(--text-muted)" }}>
                                  🇮🇳 Hindi/Hinglish
                                </span>
                              )}
                            </div>

                            <p
                              style={{
                                margin: 0,
                                fontSize: 11,
                                color: "var(--text-secondary)",
                                lineHeight: 1.35,
                                flex: 1
                              }}
                            >
                              {persona.roleDesc}
                            </p>

                            {persona.sampleQuote && (
                              <button
                                type="button"
                                className="secondary-cta"
                                style={{ minHeight: 34, fontSize: 11, color: "var(--accent-highlight)" }}
                                onClick={(e) => {
                                  e.stopPropagation();
                                  handleSelectPersona(persona);
                                  setInputText(persona.sampleQuote || "");
                                }}
                              >
                                ⚡ Try Sample Script
                              </button>
                            )}
                          </div>
                        );
                      })}
                    </div>
                  </div>

                  {/* Delivery Tone */}
                  <div>
                    <p className="section-label">Emotional Delivery &amp; Tone</p>
                    <div className="h-scroll">
                      {DELIVERY_TONES.map((tone) => (
                        <button
                          key={tone.id}
                          type="button"
                          className={`pill-btn ${selectedTone.id === tone.id ? "active" : ""}`}
                          style={{ whiteSpace: "nowrap" }}
                          onClick={() => setSelectedTone(tone)}
                        >
                          {tone.iconEmoji} {tone.label}
                        </button>
                      ))}
                    </div>
                  </div>

                  {/* Speed & Pitch */}
                  <section className="glass-card" style={{ padding: 16 }}>
                    <div style={{ display: "flex", justifyContent: "space-between", fontSize: 13 }}>
                      <strong>Speed / Speech Rate</strong>
                      <strong style={{ color: "var(--accent-cyan)" }}>{speechRate.toFixed(2)}x</strong>
                    </div>
                    <input
                      type="range"
                      min={0.5}
                      max={2.0}
                      step={0.02}
                      value={speechRate}
                      onChange={(e) => setSpeechRate(Number(e.target.value))}
                      className="range-slider"
                    />

                    <div
                      style={{
                        display: "flex",
                        justifyContent: "space-between",
                        fontSize: 13,
                        marginTop: 12
                      }}
                    >
                      <strong>Pitch / Vocal Depth</strong>
                      <strong style={{ color: "var(--accent-highlight)" }}>
                        {speechPitch.toFixed(2)}x
                      </strong>
                    </div>
                    <input
                      type="range"
                      min={0.5}
                      max={1.5}
                      step={0.02}
                      value={speechPitch}
                      onChange={(e) => setSpeechPitch(Number(e.target.value))}
                      className="range-slider"
                    />
                  </section>

                  <button
                    type="button"
                    className="primary-cta"
                    disabled={isGenerating || !inputText.trim()}
                    onClick={() => handleGenerate(true)}
                  >
                    <Sparkles size={18} color="#FFE600" />
                    <span>
                      {isGenerating
                        ? "Synthesizing Voice & Captions..."
                        : "Generate Voice & Auto Captions"}
                    </span>
                  </button>

                  {statusMessage && (
                    <div
                      className="glass-card"
                      style={{
                        padding: "10px 14px",
                        fontSize: 12,
                        color: "var(--text-secondary)"
                      }}
                    >
                      ✨ {statusMessage}
                    </div>
                  )}
                </div>
              )}

              {/* TAB 1: AUTO CAPTIONS EDITOR */}
              {activeTab === 1 && (
                <div style={{ display: "flex", flexDirection: "column", gap: 14 }}>
                  <div>
                    <p className="section-label">Subtitle Display Mode (CapCut Style)</p>
                    <div style={{ display: "flex", flexWrap: "wrap", gap: 8 }}>
                      {(
                        [
                          ["ONE_WORD", "1 Word (Hormozi)"],
                          ["WORDS_2_TO_3", "2-3 Words (Reel)"],
                          ["FULL_SENTENCE", "Full Sentence"]
                        ] as [ChunkDisplayMode, string][]
                      ).map(([mode, label]) => (
                        <button
                          key={mode}
                          type="button"
                          className={`pill-btn ${captionStyle.chunkMode === mode ? "active" : ""}`}
                          onClick={() => setCaptionStyle((s) => ({ ...s, chunkMode: mode }))}
                        >
                          {label}
                        </button>
                      ))}
                    </div>
                  </div>

                  <div
                    style={{
                      display: "flex",
                      justifyContent: "space-between",
                      alignItems: "center"
                    }}
                  >
                    <p className="section-label" style={{ margin: 0 }}>
                      Word-by-Word Timestamps ({words.length} words)
                    </p>
                    <button
                      type="button"
                      className="secondary-cta"
                      onClick={() => setShowAddWord(true)}
                    >
                      <Plus size={16} color="var(--accent-cyan)" />
                      Add Word
                    </button>
                  </div>

                  {words.map((word, idx) => {
                    const isCurrent =
                      currentPositionMs >= word.startMs && currentPositionMs <= word.endMs;
                    return (
                      <div
                        key={word.id}
                        className={`glass-card ${isCurrent ? "selected" : ""}`}
                        style={{
                          padding: "10px 14px",
                          display: "flex",
                          alignItems: "center",
                          gap: 10
                        }}
                      >
                        <div
                          style={{
                            width: 28,
                            height: 28,
                            borderRadius: 8,
                            background: isCurrent ? "#FFE600" : "var(--glass-chip)",
                            color: isCurrent ? "#000" : "var(--text-secondary)",
                            display: "flex",
                            alignItems: "center",
                            justifyContent: "center",
                            fontSize: 11,
                            fontWeight: 800
                          }}
                        >
                          {idx + 1}
                        </div>

                        <div style={{ flex: 1 }}>
                          <div
                            style={{
                              fontWeight: 800,
                              color: isCurrent ? "var(--accent-highlight)" : "var(--text-primary)"
                            }}
                          >
                            {word.text}
                          </div>
                          <div style={{ fontFamily: "monospace", fontSize: 11, color: "var(--text-muted)" }}>
                            {formatTimeMs(word.startMs)} → {formatTimeMs(word.endMs)} ({word.endMs - word.startMs}ms)
                          </div>
                        </div>

                        <button
                          type="button"
                          className="pill-btn"
                          style={{ padding: "4px 8px", fontSize: 11 }}
                          onClick={() =>
                            setWords((prev) =>
                              prev.map((w) =>
                                w.id === word.id
                                  ? {
                                      ...w,
                                      startMs: Math.max(0, w.startMs - 50),
                                      endMs: Math.max(40, w.endMs - 50)
                                    }
                                  : w
                              )
                            )
                          }
                        >
                          -50ms
                        </button>
                        <button
                          type="button"
                          className="pill-btn"
                          style={{ padding: "4px 8px", fontSize: 11 }}
                          onClick={() =>
                            setWords((prev) =>
                              prev.map((w) =>
                                w.id === word.id
                                  ? { ...w, startMs: w.startMs + 50, endMs: w.endMs + 50 }
                                  : w
                              )
                            )
                          }
                        >
                          +50ms
                        </button>
                        <button
                          type="button"
                          className="icon-btn"
                          aria-label="Edit word"
                          onClick={() => {
                            setEditingWord(word);
                            setEditWordText(word.text);
                          }}
                        >
                          <FileText size={15} color="var(--accent-cyan)" />
                        </button>
                        <button
                          type="button"
                          className="icon-btn"
                          aria-label="Delete word"
                          onClick={() => setWords((prev) => prev.filter((w) => w.id !== word.id))}
                        >
                          <Trash2 size={15} />
                        </button>
                      </div>
                    );
                  })}
                </div>
              )}

              {/* TAB 2: STYLE & PRESET */}
              {activeTab === 2 && (
                <div style={{ display: "flex", flexDirection: "column", gap: 16 }}>
                  <div>
                    <p className="section-label">Viral Caption Presets</p>
                    <div className="h-scroll">
                      {CAPTION_PRESETS.map((preset) => {
                        const isSelected = preset.presetName === captionStyle.presetName;
                        return (
                          <div
                            key={preset.presetName}
                            className={`glass-card ${isSelected ? "selected" : ""}`}
                            style={{ flex: "0 0 165px", padding: 12, cursor: "pointer" }}
                            onClick={() => setCaptionStyle(preset)}
                          >
                            <div style={{ display: "flex", justifyContent: "space-between", alignItems: "center" }}>
                              <span
                                style={{
                                  width: 14,
                                  height: 14,
                                  borderRadius: "50%",
                                  background: preset.activeWordColorHex
                                }}
                              />
                              {isSelected && <Check size={14} color="var(--accent-violet)" />}
                            </div>
                            <div style={{ fontWeight: 800, fontSize: 13, marginTop: 8 }}>
                              {preset.presetName}
                            </div>
                          </div>
                        );
                      })}
                    </div>
                  </div>

                  <section className="glass-card" style={{ padding: 16 }}>
                    <p className="section-label">Active Word Highlight Color</p>
                    <div style={{ display: "flex", gap: 10, flexWrap: "wrap" }}>
                      {["#FFE600", "#00F5D4", "#EC4899", "#22C55E", "#FF3D00", "#A855F7", "#FFFFFF"].map(
                        (hex) => {
                          const isSelected = captionStyle.activeWordColorHex.toUpperCase() === hex;
                          return (
                            <button
                              key={hex}
                              type="button"
                              aria-label={`Select color ${hex}`}
                              onClick={() =>
                                setCaptionStyle((s) => ({ ...s, activeWordColorHex: hex }))
                              }
                              style={{
                                width: 42,
                                height: 42,
                                minHeight: 42,
                                borderRadius: "50%",
                                background: hex,
                                border: isSelected
                                  ? "3px solid var(--text-primary)"
                                  : "1px solid var(--glass-border-top)",
                                display: "flex",
                                alignItems: "center",
                                justifyContent: "center"
                              }}
                            >
                              {isSelected && (
                                <Check
                                  size={16}
                                  color={hex === "#FFFFFF" || hex === "#FFE600" ? "#000" : "#fff"}
                                />
                              )}
                            </button>
                          );
                        }
                      )}
                    </div>
                  </section>

                  <section className="glass-card" style={{ padding: 16 }}>
                    <div style={{ display: "flex", justifyContent: "space-between", fontSize: 13 }}>
                      <strong>Font Size</strong>
                      <strong style={{ color: "var(--accent-cyan)" }}>{captionStyle.fontSizeSp}sp</strong>
                    </div>
                    <input
                      type="range"
                      min={20}
                      max={44}
                      value={captionStyle.fontSizeSp}
                      onChange={(e) =>
                        setCaptionStyle((s) => ({ ...s, fontSizeSp: Number(e.target.value) }))
                      }
                      className="range-slider"
                    />

                    <div
                      style={{
                        display: "flex",
                        justifyContent: "space-between",
                        fontSize: 13,
                        marginTop: 12
                      }}
                    >
                      <strong>Outline Stroke Width</strong>
                      <strong>{captionStyle.strokeWidthDp}dp</strong>
                    </div>
                    <input
                      type="range"
                      min={0}
                      max={12}
                      value={captionStyle.strokeWidthDp}
                      onChange={(e) =>
                        setCaptionStyle((s) => ({ ...s, strokeWidthDp: Number(e.target.value) }))
                      }
                      className="range-slider"
                    />

                    <div style={{ display: "flex", gap: 10, marginTop: 14, flexWrap: "wrap" }}>
                      <button
                        type="button"
                        className={`pill-btn ${captionStyle.isAllCaps ? "active" : ""}`}
                        onClick={() =>
                          setCaptionStyle((s) => ({ ...s, isAllCaps: !s.isAllCaps }))
                        }
                      >
                        ALL CAPS
                      </button>
                      <button
                        type="button"
                        className={`pill-btn ${captionStyle.isBold ? "active" : ""}`}
                        onClick={() => setCaptionStyle((s) => ({ ...s, isBold: !s.isBold }))}
                      >
                        Ultra Bold
                      </button>
                    </div>
                  </section>

                  <section className="glass-card" style={{ padding: 16 }}>
                    <p className="section-label">Animation &amp; Box Container</p>
                    <div style={{ display: "flex", flexWrap: "wrap", gap: 8, marginBottom: 12 }}>
                      {(["POP_SCALE", "BOUNCE", "FADE", "NONE"] as AnimationEffectType[]).map((eff) => (
                        <button
                          key={eff}
                          type="button"
                          className={`pill-btn ${captionStyle.animationEffect === eff ? "active" : ""}`}
                          onClick={() => setCaptionStyle((s) => ({ ...s, animationEffect: eff }))}
                        >
                          {eff.replace("_", " ")}
                        </button>
                      ))}
                    </div>
                    <div style={{ display: "flex", flexWrap: "wrap", gap: 8 }}>
                      {(
                        ["ROUNDED_PILL", "TRANSLUCENT_DARK", "FULL_BAR", "NONE"] as BackgroundBoxStyle[]
                      ).map((bg) => (
                        <button
                          key={bg}
                          type="button"
                          className={`pill-btn ${captionStyle.backgroundStyle === bg ? "active" : ""}`}
                          onClick={() => setCaptionStyle((s) => ({ ...s, backgroundStyle: bg }))}
                        >
                          {bg.replace("_", " ")}
                        </button>
                      ))}
                    </div>
                  </section>
                </div>
              )}

              {/* TAB 3: PREVIEW & EXPORT */}
              {activeTab === 3 && (
                <div
                  style={{
                    maxWidth: 680,
                    margin: "0 auto",
                    display: "flex",
                    flexDirection: "column",
                    gap: 16
                  }}
                >
                  <ReelPreviewStage
                    chunks={chunks}
                    currentPositionMs={currentPositionMs}
                    durationMs={durationMs}
                    style={captionStyle}
                    waveform={waveform}
                    isPlaying={isPlaying}
                    onTogglePlayPause={togglePlayPause}
                    onSeek={handleSeek}
                    onReplay={() => startPlayback(0)}
                  />

                  <div style={{ display: "grid", gridTemplateColumns: "1fr 1fr", gap: 10 }}>
                    <button
                      type="button"
                      className="secondary-cta"
                      onClick={handleExportSrt}
                      disabled={chunks.length === 0}
                    >
                      <Subtitles size={16} color="var(--accent-highlight)" />
                      Export SRT Subtitles
                    </button>

                    <button
                      type="button"
                      className="secondary-cta"
                      onClick={handleDownloadWav}
                      disabled={!audioUrl}
                    >
                      <Download size={16} color="var(--accent-cyan)" />
                      {audioUrl ? "Download Gemini WAV" : "Web Speech Live"}
                    </button>
                  </div>

                  {savedProjects.length > 0 && (
                    <section>
                      <p className="section-label">Saved Reel Projects ({savedProjects.length})</p>
                      <div style={{ display: "flex", flexDirection: "column", gap: 10 }}>
                        {savedProjects.map((proj) => (
                          <div
                            key={proj.id}
                            className="glass-card"
                            style={{
                              padding: 12,
                              display: "flex",
                              alignItems: "center",
                              gap: 12,
                              cursor: "pointer"
                            }}
                            onClick={() => {
                              setInputText(proj.text);
                              setWords(proj.words);
                              setDurationMs(proj.durationMs);
                              setCaptionStyle(proj.style);
                              setSpeechRate(proj.rate);
                              setSpeechPitch(proj.pitch);
                              setStatusMessage(`Loaded project '${proj.title}'`);
                            }}
                          >
                            <Play size={18} color="var(--accent-cyan)" />
                            <div style={{ flex: 1 }}>
                              <div style={{ fontWeight: 700, fontSize: 13 }}>{proj.title}</div>
                              <div style={{ fontSize: 11, color: "var(--text-secondary)" }}>
                                {proj.voiceName} • {(proj.durationMs / 1000).toFixed(1)}s
                              </div>
                            </div>
                            <button
                              type="button"
                              className="icon-btn"
                              aria-label="Delete project"
                              onClick={(e) => {
                                e.stopPropagation();
                                const next = savedProjects.filter((p) => p.id !== proj.id);
                                setSavedProjects(next);
                                localStorage.setItem(STORAGE_PROJECTS_KEY, JSON.stringify(next));
                              }}
                            >
                              <Trash2 size={15} />
                            </button>
                          </div>
                        ))}
                      </div>
                    </section>
                  )}
                </div>
              )}
            </div>

            {/* Pinned Desktop Live Stage on Tabs 0-2 */}
            {activeTab !== 3 && (
              <aside className="stage-sticky-pane">
                <div className="glass-card elevated" style={{ padding: 16 }}>
                  <p className="section-label">Live 9:16 Reel Stage</p>
                  <ReelPreviewStage
                    chunks={chunks}
                    currentPositionMs={currentPositionMs}
                    durationMs={durationMs}
                    style={captionStyle}
                    waveform={waveform}
                    isPlaying={isPlaying}
                    onTogglePlayPause={togglePlayPause}
                    onSeek={handleSeek}
                    onReplay={() => startPlayback(0)}
                  />
                </div>
              </aside>
            )}
          </div>
        </main>
      </div>

      {/* Mobile Bottom Floating Liquid Glass Nav */}
      <nav className="glass-bottom-nav" aria-label="Mobile Navigation">
        {tabs.map((t, idx) => {
          const Icon = t.icon;
          return (
            <button
              key={t.label}
              type="button"
              className={`nav-btn ${activeTab === idx ? "active" : ""}`}
              onClick={() => setActiveTab(idx)}
            >
              <Icon size={20} />
              <span>{t.label}</span>
            </button>
          );
        })}
      </nav>

      {/* Edit Word Modal */}
      {editingWord && (
        <div
          style={{
            position: "fixed",
            inset: 0,
            zIndex: 60,
            background: "rgba(0,0,0,0.55)",
            display: "flex",
            alignItems: "center",
            justifyContent: "center",
            padding: 16
          }}
        >
          <div className="glass-card elevated" style={{ width: "100%", maxWidth: 400, padding: 20 }}>
            <h3 style={{ margin: "0 0 12px" }}>Edit Word</h3>
            <input
              type="text"
              value={editWordText}
              onChange={(e) => setEditWordText(e.target.value)}
              className="script-textarea"
              style={{ minHeight: 44 }}
            />
            <div style={{ display: "flex", justifyContent: "flex-end", gap: 10, marginTop: 14 }}>
              <button type="button" className="secondary-cta" onClick={() => setEditingWord(null)}>
                Cancel
              </button>
              <button
                type="button"
                className="pill-btn active"
                onClick={() => {
                  setWords((prev) =>
                    prev.map((w) =>
                      w.id === editingWord.id ? { ...w, text: editWordText.trim() || w.text } : w
                    )
                  );
                  setEditingWord(null);
                }}
              >
                Save
              </button>
            </div>
          </div>
        </div>
      )}

      {/* Add Word Modal */}
      {showAddWord && (
        <div
          style={{
            position: "fixed",
            inset: 0,
            zIndex: 60,
            background: "rgba(0,0,0,0.55)",
            display: "flex",
            alignItems: "center",
            justifyContent: "center",
            padding: 16
          }}
        >
          <div className="glass-card elevated" style={{ width: "100%", maxWidth: 400, padding: 20 }}>
            <h3 style={{ margin: "0 0 12px" }}>Add Word</h3>
            <input
              type="text"
              value={newWordText}
              onChange={(e) => setNewWordText(e.target.value)}
              placeholder="Enter word..."
              className="script-textarea"
              style={{ minHeight: 44 }}
            />
            <div style={{ display: "flex", justifyContent: "flex-end", gap: 10, marginTop: 14 }}>
              <button type="button" className="secondary-cta" onClick={() => setShowAddWord(false)}>
                Cancel
              </button>
              <button
                type="button"
                className="pill-btn active"
                onClick={() => {
                  const clean = newWordText.trim();
                  if (clean) {
                    const lastEnd = words.length > 0 ? words[words.length - 1].endMs : 0;
                    setWords((prev) => [
                      ...prev,
                      { id: makeId(), text: clean, startMs: lastEnd + 20, endMs: lastEnd + 420 }
                    ]);
                  }
                  setNewWordText("");
                  setShowAddWord(false);
                }}
              >
                Add
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};
