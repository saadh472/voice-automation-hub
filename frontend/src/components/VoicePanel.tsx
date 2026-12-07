import { useMemo } from 'react';
import { useSpeechRecognition } from '../hooks/useSpeechRecognition';
import type { CommandResponse } from '../types';
import { ErrorBox } from './ErrorBox';
import { ResultCard } from './ResultCard';

interface Props {
  online: boolean;
  busy: boolean;
  result: CommandResponse | null;
  error: string | null;
  onCommand: (text: string) => void;
}

const BAR_COUNT = 20;

export function VoicePanel({ online, busy, result, error, onCommand }: Props) {
  const speech = useSpeechRecognition(onCommand);
  const { listening, audioLevel } = speech;

  // Bars respond to the live microphone level, with a slight per-bar variation so it looks alive.
  const bars = useMemo(
    () =>
      Array.from({ length: BAR_COUNT }, (_, i) => {
        const variation = 0.6 + 0.4 * Math.abs(Math.sin(i * 1.7));
        return 15 + audioLevel * 85 * variation;
      }),
    [audioLevel],
  );

  const buttonTitle = !online
    ? 'Waiting for server connection...'
    : listening
      ? 'Click to stop listening'
      : 'Click to start a voice command';

  return (
    <div className="voice-panel">
      <div className="panel-header">
        <h2>Voice Command</h2>
        <p>Speak naturally to control your devices</p>
      </div>

      <div className="voice-control-area">
        <div className="voice-button-wrapper">
          <button
            type="button"
            className={`voice-button ${listening ? 'listening' : ''} ${busy ? 'processing' : ''}`}
            onClick={listening ? speech.stop : speech.start}
            disabled={!online || (busy && !listening)}
            title={buttonTitle}
          >
            {busy ? (
              <>
                <span className="button-icon">⏳</span>
                <span>Processing Command...</span>
              </>
            ) : listening ? (
              <>
                <span className="button-icon pulse">🎤</span>
                <span>Listening... Speak Now</span>
              </>
            ) : (
              <>
                <span className="button-icon">🎙️</span>
                <span>Start Voice Command</span>
              </>
            )}
          </button>

          {listening && (
            <div className="audio-waveform" aria-hidden="true">
              {bars.map((height, i) => (
                <div
                  key={i}
                  className="waveform-bar"
                  style={{ height: `${height}%`, animationDelay: `${i * 0.05}s` }}
                />
              ))}
            </div>
          )}
        </div>

        {!listening && !busy && (
          <p className="help-text">
            {speech.supported
              ? 'Click the button and say something like "turn off the lights and lock the door"'
              : 'Voice input needs Chrome or Edge. You can still use the Text tab.'}
          </p>
        )}

        {speech.error && (
          <div className="recognition-error">
            <span className="error-icon-small">⚠️</span>
            <span>{speech.error}</span>
          </div>
        )}
      </div>

      {(listening || speech.transcript || speech.interim) && (
        <div className="transcription-box">
          <div className="transcription-header">
            <span className="transcription-label">Live Transcription</span>
            {listening && <span className="live-indicator"></span>}
            {busy && <span className="processing-badge">Processing...</span>}
          </div>
          <div className="transcription-content">
            {speech.transcript && (
              <div className="transcript-line">
                <span className="final-text">{speech.transcript}</span>
              </div>
            )}
            {speech.interim && (
              <div className="transcript-line">
                <span className="interim-text">{speech.interim}</span>
                <span className="typing-cursor">|</span>
              </div>
            )}
            {!speech.transcript && !speech.interim && (
              <span className="placeholder">Speak your command clearly...</span>
            )}
          </div>
        </div>
      )}

      <ErrorBox message={error} />
      <ResultCard result={result} onAlternative={onCommand} disabled={busy || !online} />
    </div>
  );
}
