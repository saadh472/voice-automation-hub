import { useCallback, useEffect, useRef, useState } from 'react';

// Minimal typings for the Web Speech API, which TypeScript's DOM library does not include.
interface SpeechAlternative {
  transcript: string;
}
interface SpeechResult {
  isFinal: boolean;
  0: SpeechAlternative;
}
interface SpeechResultEvent {
  resultIndex: number;
  results: ArrayLike<SpeechResult>;
}
interface SpeechRecognitionLike {
  continuous: boolean;
  interimResults: boolean;
  lang: string;
  maxAlternatives: number;
  onstart: (() => void) | null;
  onresult: ((event: SpeechResultEvent) => void) | null;
  onerror: ((event: { error: string }) => void) | null;
  onend: (() => void) | null;
  start(): void;
  stop(): void;
  abort(): void;
}
type SpeechRecognitionCtor = new () => SpeechRecognitionLike;

function recognitionCtor(): SpeechRecognitionCtor | undefined {
  const w = window as unknown as {
    SpeechRecognition?: SpeechRecognitionCtor;
    webkitSpeechRecognition?: SpeechRecognitionCtor;
  };
  return w.SpeechRecognition ?? w.webkitSpeechRecognition;
}

const SILENCE_TIMEOUT_MS = 6000;

const ERROR_MESSAGES: Record<string, string> = {
  'no-speech': 'No speech detected. Try speaking louder or closer to your microphone.',
  'audio-capture': 'No microphone detected. Please connect a microphone and try again.',
  'not-allowed': 'Microphone access denied. Please allow microphone permissions in your browser settings.',
  'service-not-allowed': 'Speech recognition is not available in this browser.',
  network: 'Speech recognition needs an internet connection. Please check your connection.',
};

/**
 * Wraps the browser's speech recognition for one command at a time.
 *
 * Everything the recognition callbacks read lives in refs, not state. The callbacks are created
 * once per session and would otherwise see stale values (the old version's silence timeout,
 * waveform and "process on end" never worked because of this). The microphone stream used for
 * the level meter is always released when listening stops.
 */
export function useSpeechRecognition(onFinalTranscript: (text: string) => void) {
  const [listening, setListening] = useState(false);
  const [transcript, setTranscript] = useState('');
  const [interim, setInterim] = useState('');
  const [audioLevel, setAudioLevel] = useState(0);
  const [error, setError] = useState<string | null>(null);

  const recognitionRef = useRef<SpeechRecognitionLike | null>(null);
  const finalRef = useRef('');
  const interimRef = useRef('');
  const deliveredRef = useRef(false);
  const silenceTimerRef = useRef<ReturnType<typeof setTimeout> | null>(null);
  const streamRef = useRef<MediaStream | null>(null);
  const audioContextRef = useRef<AudioContext | null>(null);
  const frameRef = useRef<number | null>(null);
  const onFinalRef = useRef(onFinalTranscript);

  useEffect(() => {
    onFinalRef.current = onFinalTranscript;
  }, [onFinalTranscript]);

  const clearSilenceTimer = useCallback(() => {
    if (silenceTimerRef.current) clearTimeout(silenceTimerRef.current);
    silenceTimerRef.current = null;
  }, []);

  const stopAudio = useCallback(() => {
    if (frameRef.current !== null) cancelAnimationFrame(frameRef.current);
    frameRef.current = null;
    streamRef.current?.getTracks().forEach((track) => track.stop());
    streamRef.current = null;
    audioContextRef.current?.close().catch(() => undefined);
    audioContextRef.current = null;
    setAudioLevel(0);
  }, []);

  /** Level meter for the waveform. Optional: recognition works without it. */
  const startAudio = useCallback(async () => {
    try {
      const stream = await navigator.mediaDevices.getUserMedia({ audio: true });
      if (!recognitionRef.current) {
        // Listening already ended while we waited for permission.
        stream.getTracks().forEach((track) => track.stop());
        return;
      }
      const Ctx =
        window.AudioContext ??
        (window as unknown as { webkitAudioContext: typeof AudioContext }).webkitAudioContext;
      const context = new Ctx();
      const analyser = context.createAnalyser();
      analyser.fftSize = 256;
      analyser.smoothingTimeConstant = 0.8;
      context.createMediaStreamSource(stream).connect(analyser);
      streamRef.current = stream;
      audioContextRef.current = context;

      const data = new Uint8Array(analyser.frequencyBinCount);
      const tick = () => {
        analyser.getByteFrequencyData(data);
        const average = data.reduce((sum, value) => sum + value, 0) / data.length;
        setAudioLevel(Math.min(average / 128, 1));
        frameRef.current = requestAnimationFrame(tick);
      };
      tick();
    } catch {
      // No level meter (e.g. permission denied). Recognition reports its own errors.
    }
  }, []);

  const deliver = useCallback(() => {
    if (deliveredRef.current) return;
    const text = `${finalRef.current} ${interimRef.current}`.trim();
    if (!text) return;
    deliveredRef.current = true;
    onFinalRef.current(text);
  }, []);

  const stop = useCallback(() => {
    recognitionRef.current?.stop();
  }, []);

  const start = useCallback(() => {
    const Ctor = recognitionCtor();
    if (!Ctor) {
      setError('Voice recognition is not supported in this browser. Try Chrome or Edge, or use the Text tab.');
      return;
    }
    if (recognitionRef.current) return;

    finalRef.current = '';
    interimRef.current = '';
    deliveredRef.current = false;
    setTranscript('');
    setInterim('');
    setError(null);

    const recognition = new Ctor();
    recognition.continuous = false;
    recognition.interimResults = true;
    recognition.lang = 'en-US';
    recognition.maxAlternatives = 1;

    const armSilenceTimer = () => {
      clearSilenceTimer();
      silenceTimerRef.current = setTimeout(() => {
        if (!finalRef.current && !interimRef.current) setError(ERROR_MESSAGES['no-speech']);
        recognition.stop();
      }, SILENCE_TIMEOUT_MS);
    };

    recognition.onstart = armSilenceTimer;

    recognition.onresult = (event) => {
      armSilenceTimer();
      let interimText = '';
      for (let i = event.resultIndex; i < event.results.length; i++) {
        const result = event.results[i];
        const text = result[0].transcript.trim();
        if (result.isFinal) {
          finalRef.current = `${finalRef.current} ${text}`.trim();
        } else {
          interimText = `${interimText} ${text}`.trim();
        }
      }
      interimRef.current = interimText;
      setInterim(interimText);
      setTranscript(finalRef.current);
      if (finalRef.current) recognition.stop(); // one command at a time
    };

    recognition.onerror = (event) => {
      if (event.error === 'aborted') return;
      deliveredRef.current = true; // never run a half-heard command after an error
      setError(ERROR_MESSAGES[event.error] ?? `Voice recognition error: ${event.error}`);
    };

    recognition.onend = () => {
      clearSilenceTimer();
      stopAudio();
      recognitionRef.current = null;
      setListening(false);
      setTranscript(`${finalRef.current} ${interimRef.current}`.trim());
      setInterim('');
      deliver();
    };

    recognitionRef.current = recognition;
    try {
      recognition.start();
      setListening(true);
      void startAudio();
    } catch {
      recognitionRef.current = null;
      setError('Could not start voice recognition. Please try again.');
    }
  }, [clearSilenceTimer, deliver, startAudio, stopAudio]);

  // On unmount (e.g. switching tabs): stop listening, release the mic, deliver nothing.
  useEffect(
    () => () => {
      deliveredRef.current = true;
      recognitionRef.current?.abort();
      clearSilenceTimer();
      stopAudio();
    },
    [clearSilenceTimer, stopAudio],
  );

  return {
    supported: typeof window !== 'undefined' && recognitionCtor() !== undefined,
    listening,
    transcript,
    interim,
    audioLevel,
    error,
    start,
    stop,
  };
}
