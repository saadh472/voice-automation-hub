# Frontend

React 18 + TypeScript (strict) + Vite 5. Dev server on port 3000; `/api` is proxied to the
backend on 8080 (`vite.config.ts`).

## Files

| File | Responsibility |
|---|---|
| `src/App.tsx` | Top-level state (devices, scenes, history, result, error, busy, backend status), tab layout, `runCommand` and `toggleDevice` |
| `src/api.ts` | Typed API client, `errorMessage()` for user-facing errors, `toggleCommand()` |
| `src/types/index.ts` | Types matching the backend JSON |
| `src/hooks/useSpeechRecognition.ts` | Web Speech API wrapper with microphone level meter |
| `src/hooks/useTheme.ts` | Light/dark theme persisted to `localStorage` |
| `src/components/VoicePanel.tsx` | Voice button, waveform, live transcript |
| `src/components/TextPanel.tsx` | Text input form with example commands |
| `src/components/DevicesPanel.tsx` | Device cards and scene buttons |
| `src/components/HistoryPanel.tsx`, `HistoryItem.tsx` | Command history |
| `src/components/ResultCard.tsx` | Per-device results, confidence, parse tree, "did you mean" alternatives |
| `src/components/DeviceCard.tsx` | One device: toggle plus brightness / temperature / speed |
| `src/App.css` | Theme variables and all styles (the v2 additions are at the end) |

## Data flow

* **Voice / text / scene buttons / alternatives**: `runCommand(text)` → `POST /api/commands`
  → the result card shows the response, and the returned device states update the cards
  immediately.
* **Device toggles**: `POST /api/execute` with a structured command (`ON`/`OFF`, or
  `LOCK`/`UNLOCK` for the door). No language parsing is involved.
* **Polling**: `GET /api/devices` every 5 s keeps the cards in sync and doubles as the health
  check for the Connected/Disconnected badge. History reloads after every command and when the
  History tab opens.

## Speech recognition

`useSpeechRecognition(onFinalTranscript)` returns
`{supported, listening, transcript, interim, audioLevel, error, start, stop}`.

* Recognition callbacks are created once per listening session, so everything they read is
  kept in **refs**, not state. The old version read state inside these callbacks and saw
  stale values: its silence timeout, waveform animation and "process on end" never worked.
* Stops after the first final result (one command at a time). Partial text left when
  recognition ends is still delivered, unless an error occurred.
* 6-second silence timeout.
* The microphone stream behind the level meter is **always released** when listening stops
  or the panel unmounts, so the browser's mic indicator turns off.

## Scripts

```powershell
npm run dev        # dev server with API proxy
npm run typecheck  # tsc, no emit
npm run build      # typecheck, then production build to dist/
```
