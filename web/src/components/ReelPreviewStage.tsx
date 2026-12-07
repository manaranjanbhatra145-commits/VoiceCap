import React from "react";
import { FastForward, Pause, Play, Rewind, RotateCcw, Waves } from "lucide-react";
import { CaptionChunk, CaptionStyle } from "../data/voiceData";
import { formatTimeMs } from "../utils/captions";

interface ReelPreviewStageProps {
  chunks: CaptionChunk[];
  currentPositionMs: number;
  durationMs: number;
  style: CaptionStyle;
  waveform: number[];
  isPlaying: boolean;
  onTogglePlayPause: () => void;
  onSeek: (ms: number) => void;
  onReplay: () => void;
}

export const ReelPreviewStage: React.FC<ReelPreviewStageProps> = ({
  chunks,
  currentPositionMs,
  durationMs,
  style,
  waveform,
  isPlaying,
  onTogglePlayPause,
  onSeek,
  onReplay
}) => {
  const activeChunk =
    chunks.find((c) => currentPositionMs >= c.startMs && currentPositionMs <= c.endMs) ||
    [...chunks].reverse().find((c) => c.startMs <= currentPositionMs) ||
    chunks[0];

  const progress = durationMs > 0 ? Math.min(1, Math.max(0, currentPositionMs / durationMs)) : 0;
  const bars = waveform.length > 0 ? waveform : Array.from({ length: 40 }, (_, i) => 0.35 + Math.abs(Math.sin(i * 0.5)) * 0.5);

  const boxRadius =
    style.backgroundStyle === "ROUNDED_PILL"
      ? "24px"
      : style.backgroundStyle === "TRANSLUCENT_DARK"
        ? "14px"
        : "0px";

  const yPercent = Math.min(82, Math.max(18, style.positionYRatio * 100));

  return (
    <div style={{ display: "flex", flexDirection: "column", gap: "12px" }}>
      <div
        className="reel-stage"
        onClick={onTogglePlayPause}
        role="button"
        tabIndex={0}
        aria-label={isPlaying ? "Pause reel preview" : "Play reel preview"}
        onKeyDown={(e) => {
          if (e.key === "Enter" || e.key === " ") {
            e.preventDefault();
            onTogglePlayPause();
          }
        }}
      >
        {/* Top Status Badges */}
        <div
          style={{
            position: "absolute",
            top: 14,
            left: 14,
            right: 14,
            display: "flex",
            justifyContent: "space-between",
            alignItems: "center",
            zIndex: 4
          }}
        >
          <div
            style={{
              display: "flex",
              alignItems: "center",
              gap: 6,
              padding: "5px 10px",
              borderRadius: 999,
              background: "rgba(0,0,0,0.48)",
              backdropFilter: "blur(8px)",
              color: "#fff",
              fontSize: 10,
              fontWeight: 700,
              fontFamily: "monospace"
            }}
          >
            <span
              style={{
                width: 8,
                height: 8,
                borderRadius: "50%",
                background: isPlaying ? "#22C55E" : "#EF4444"
              }}
            />
            9:16 REEL
          </div>

          <div
            style={{
              display: "flex",
              alignItems: "center",
              gap: 5,
              padding: "5px 10px",
              borderRadius: 999,
              background: "rgba(0,0,0,0.48)",
              backdropFilter: "blur(8px)",
              color: "#fff",
              fontSize: 10,
              fontWeight: 600
            }}
          >
            <Waves size={12} color="#06B6D4" />
            {(currentPositionMs / 1000).toFixed(1)}s / {(durationMs / 1000).toFixed(1)}s
          </div>
        </div>

        {/* Animated Synchronized Captions */}
        {activeChunk && activeChunk.words.length > 0 && (
          <div
            style={{
              position: "absolute",
              left: 16,
              right: 16,
              top: `${yPercent}%`,
              transform: "translateY(-50%)",
              display: "flex",
              justifyContent: "center",
              zIndex: 4,
              pointerEvents: "none"
            }}
          >
            <div
              style={{
                background: style.backgroundStyle === "NONE" ? "transparent" : style.backgroundColorHex,
                borderRadius: boxRadius,
                padding: style.backgroundStyle === "NONE" ? "0" : "10px 16px",
                display: "flex",
                flexWrap: "wrap",
                justifyContent: "center",
                gap: "4px 8px",
                textAlign: "center"
              }}
            >
              {activeChunk.words.map((word) => {
                const isWordActive =
                  currentPositionMs >= word.startMs && currentPositionMs <= word.endMs;
                const displayText = style.isAllCaps ? word.text.toUpperCase() : word.text;
                const strokePx = Math.max(0, style.strokeWidthDp * 0.25);

                return (
                  <span
                    key={word.id}
                    className={isWordActive ? `word-active-${style.animationEffect}` : ""}
                    style={{
                      display: "inline-block",
                      fontSize: `${Math.round(style.fontSizeSp * 0.72)}px`,
                      fontWeight: style.isBold ? 900 : 500,
                      lineHeight: 1.18,
                      color: isWordActive ? style.activeWordColorHex : style.inactiveWordColorHex,
                      WebkitTextStroke:
                        strokePx > 0 ? `${strokePx}px ${style.strokeColorHex}` : undefined,
                      textShadow:
                        style.shadowColorHex !== "transparent"
                          ? `0 3px 10px ${isWordActive ? style.activeWordColorHex : "rgba(0,0,0,0.85)"}`
                          : undefined
                    }}
                  >
                    {displayText}
                  </span>
                );
              })}
            </div>
          </div>
        )}

        {/* Center Play Indicator */}
        {!isPlaying && (
          <div
            style={{
              position: "absolute",
              inset: 0,
              display: "flex",
              alignItems: "center",
              justifyContent: "center",
              zIndex: 3
            }}
          >
            <div
              style={{
                width: 62,
                height: 62,
                borderRadius: "50%",
                background: "rgba(0,0,0,0.56)",
                backdropFilter: "blur(8px)",
                border: "1px solid rgba(255,255,255,0.28)",
                display: "flex",
                alignItems: "center",
                justifyContent: "center"
              }}
            >
              <Play size={30} color="#fff" fill="#fff" />
            </div>
          </div>
        )}
      </div>

      {/* Interactive Waveform Scrubber */}
      <div
        className="glass-card waveform-box"
        onClick={(e) => {
          if (durationMs <= 0) return;
          const rect = e.currentTarget.getBoundingClientRect();
          const ratio = Math.min(1, Math.max(0, (e.clientX - rect.left) / rect.width));
          onSeek(Math.round(ratio * durationMs));
        }}
        role="slider"
        aria-label="Audio waveform scrubber"
        aria-valuemin={0}
        aria-valuemax={durationMs}
        aria-valuenow={currentPositionMs}
      >
        {bars.map((amp, idx) => {
          const isPlayed = idx / bars.length <= progress;
          return (
            <div
              key={idx}
              style={{
                flex: 1,
                height: `${Math.round(amp * 100)}%`,
                borderRadius: 3,
                background: isPlayed
                  ? "linear-gradient(180deg, var(--accent-cyan), var(--accent-violet))"
                  : "rgba(148, 163, 184, 0.35)"
              }}
            />
          );
        })}
      </div>

      {/* Transport Controls */}
      <div className="glass-card" style={{ padding: "12px 16px" }}>
        <input
          type="range"
          min={0}
          max={Math.max(1, durationMs)}
          value={Math.min(currentPositionMs, Math.max(1, durationMs))}
          onChange={(e) => onSeek(Number(e.target.value))}
          className="range-slider"
          aria-label="Seek audio position"
        />
        <div
          style={{
            display: "flex",
            justifyContent: "space-between",
            fontFamily: "monospace",
            fontSize: 12,
            marginTop: 4,
            color: "var(--text-muted)"
          }}
        >
          <span style={{ color: "var(--accent-cyan)", fontWeight: 700 }}>
            {formatTimeMs(currentPositionMs)}
          </span>
          <span>{formatTimeMs(durationMs)}</span>
        </div>

        <div
          style={{
            display: "flex",
            justifyContent: "center",
            alignItems: "center",
            gap: 12,
            marginTop: 8
          }}
        >
          <button type="button" className="icon-btn" onClick={onReplay} aria-label="Replay">
            <RotateCcw size={18} />
          </button>
          <button
            type="button"
            className="icon-btn"
            onClick={() => onSeek(Math.max(0, currentPositionMs - 1000))}
            aria-label="Rewind 1 second"
          >
            <Rewind size={18} />
          </button>
          <button
            type="button"
            onClick={onTogglePlayPause}
            aria-label={isPlaying ? "Pause" : "Play"}
            style={{
              width: 54,
              height: 54,
              borderRadius: "50%",
              border: "1px solid rgba(255,255,255,0.28)",
              background: "linear-gradient(135deg, var(--accent-violet), var(--accent-cyan))",
              color: "#fff",
              display: "flex",
              alignItems: "center",
              justifyContent: "center"
            }}
          >
            {isPlaying ? <Pause size={24} /> : <Play size={24} fill="#fff" />}
          </button>
          <button
            type="button"
            className="icon-btn"
            onClick={() => onSeek(Math.min(durationMs, currentPositionMs + 1000))}
            aria-label="Forward 1 second"
          >
            <FastForward size={18} />
          </button>
        </div>
      </div>
    </div>
  );
};
