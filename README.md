# 🎤 Voice Automation Hub

[![Quality](https://github.com/saadh472/voice-automation-hub/actions/workflows/quality.yml/badge.svg)](https://github.com/saadh472/voice-automation-hub/actions/workflows/quality.yml) ![Java 17](https://img.shields.io/badge/Java-17-orange) ![Spring Boot 3.2](https://img.shields.io/badge/Spring%20Boot-3.2-6DB33F) ![React 18](https://img.shields.io/badge/React-18-61DAFB) ![License: MIT](https://img.shields.io/badge/License-MIT-blue)

**Case Study 5: Voice-Controlled Automation Hub**

Control a simulated smart home in plain English, by voice or text:
*"turn off the lights and lock the door"*, *"set the bedroom and kitchen lights to 40"*,
*"make it warmer"*, *"turn it off"*, *"good night"*.

## 🚀 Quick Start

**Requirements:** Java 17+ ([Adoptium](https://adoptium.net/)) and Node.js 18+ LTS ([nodejs.org](https://nodejs.org/)).
Maven is **not** needed; the Maven wrapper downloads it on first run.

Double-click **`LAUNCH.bat`**. It checks Java and Node, starts the backend (port 8080) and the
frontend (port 3000), waits until both answer, then opens http://localhost:3000.
The first run takes a few minutes while dependencies download.

Manual start:

```powershell
cd backend; .\mvnw.cmd spring-boot:run      # terminal 1
cd frontend; npm install; npm run dev       # terminal 2
```

Voice input uses the browser's Web Speech API (Chrome or Edge). The Text tab works everywhere.

## 🏗️ Architecture: Interpreter with Shared Repository

```
 sentence ──► Parser ──► expression tree ──► Interpreter ──► DeviceCommands ──► Executor ──► device state
               │                               │                                  │
               ▼                               ▼                                  ▼
        ┌──────────────────────────── Shared Repository ─────────────────────────────┐
        │  DeviceRepository (devices + live state) · SceneRepository · CommandHistory │
        └─────────────────────────────────────────────────────────────────────────────┘
```

The three stages never share state directly. They read and write the shared repository.
The command history doubles as **conversation context**: when you say *"turn it off"*, the
parser asks the history which devices were used last.

## 🎨 Design Patterns (and where to find them)

| Pattern | Where | What it does here |
|---|---|---|
| **Interpreter** | [`interpreter/`](backend/src/main/java/com/automation/voice/interpreter) | `CommandExpression` (AbstractExpression), `DeviceCommandExpression` (TerminalExpression), `InterpretationContext` (Context). `CommandParser` builds the tree; `interpret()` validates it and yields `DeviceCommand`s. |
| **Composite** | [`composite/`](backend/src/main/java/com/automation/voice/composite) | `CompositeCommandExpression` holds child expressions, so *"kitchen light and fan"*, *"all lights"* and multi-step sentences are trees. `SceneExpression` is a predefined composite (*"good night"*). |
| **Visitor** | [`visitor/`](backend/src/main/java/com/automation/voice/visitor) | `Device.accept(visitor)` double-dispatches to `visit(Light)`, `visit(Thermostat)`, `visit(Fan)`, `visit(DoorLock)`. Three visitors: validation, execution and state reporting. Adding an operation needs no change to the devices. |
| **Shared Repository** | [`repository/`](backend/src/main/java/com/automation/voice/repository) | `DeviceRepository`, `SceneRepository` and `CommandHistoryRepository` are the central store that parser, interpreter, executor and API all use. |
| **Singleton** | Spring IoC container | Every `@Repository`, `@Service` and `@Controller` is a container-managed singleton: one shared, thread-safe instance, injected through constructors. |

See the parse tree live: every result card in the UI shows it, e.g.
`sequence[all lights[OFF(living room light), OFF(bedroom light), OFF(kitchen light)], LOCK(door lock)]`.

## 🗣️ What you can say

| Kind | Examples |
|---|---|
| Single device | "turn on the living room light", "dim the bedroom light to 30%", "set the thermostat to 72", "turn up the fan", "unlock the door" |
| Rooms only | "turn on the kitchen" (rooms contain lights) |
| Groups | "turn off the lights", "switch off everything" (never unlocks the door) |
| Several clauses | "turn on the kitchen light and the fan", "set the bedroom and kitchen lights to 40", "turn on the living room light then set the thermostat to 70" |
| Implied device | "make it warmer" (thermostat), "brighter" (light), "lock up" (door) |
| Context | "turn it off" (devices used last), "dim the light" (light used most recently) |
| Scenes | "good night", "good morning", "movie mode", "I'm leaving" |

Commands a device can't do are explained, not silently ignored:
*"dim the fan"* returns *"The fan can't dim. It can: turn on/off, speed up/down, or set speed 0-3."*
Questions such as *"is the kitchen light on?"* get help text and are never executed.

## 📁 Project Structure

```
├── LAUNCH.bat / START_BACKEND.bat
├── backend/                         Spring Boot 3, Java 17
│   └── src/main/java/com/automation/voice/
│       ├── App.java                 entry point
│       ├── controller/              REST API + error handling
│       ├── service/                 CommandService: interpret, then execute
│       ├── interpreter/             Interpreter pattern (+ parser/)
│       ├── composite/               Composite pattern
│       ├── visitor/                 Visitor pattern
│       ├── model/                   Device hierarchy, Action, records
│       ├── repository/              Shared Repository
│       ├── dto/  config/
│   └── src/test/java/...            72 JUnit tests (parser, execution, API)
├── frontend/                        React 18 + TypeScript + Vite
│   └── src/
│       ├── App.tsx                  state + layout
│       ├── api.ts                   typed API client
│       ├── types/                   API types
│       ├── hooks/                   useSpeechRecognition, useTheme
│       └── components/              panels, cards
├── diagrams/                        PlantUML: class, sequence, component, architecture, use case
└── documentation/                   backend, frontend and configuration notes
```

## 🔌 REST API

| Method | Path | Body / result |
|---|---|---|
| POST | `/api/commands` | `{"command": "..."}`: interpret **and** execute. Returns `interpretation` + `execution`. |
| POST | `/api/interpret` | `{"command": "..."}`: understand only, change nothing |
| POST | `/api/execute` | `{"commands": [{"device": "fan", "action": "ON", "parameter": 2}], "rawCommand": "..."}` |
| GET | `/api/devices` | all devices with type, room and state |
| GET | `/api/devices/{name}` | one device (404 if unknown) |
| GET | `/api/scenes` | available scenes |
| GET | `/api/history` | executed commands, newest first |
| GET | `/api/health` | status, version, device and history counts |

Errors are always `{"success": false, "error": "<user-facing message>", "timestamp": "..."}`
with status 400 (bad input), 404 or 500 (internal details are logged, never returned).

## 🧪 Tests

```powershell
cd backend; .\mvnw.cmd test       # 72 tests: parser table, context, scenes, visitors, REST API
cd frontend; npm run typecheck    # strict TypeScript
```

## 🔧 Troubleshooting

- **"JAVA_HOME is not defined correctly"**: your `JAVA_HOME` points to a JDK that is no longer
  installed. `LAUNCH.bat` works around it automatically. To fix it permanently, point
  `JAVA_HOME` at your Java 17+ folder or remove the variable.
- **Port already in use**: something else is on 8080 or 3000. Close it, or change
  `server.port` in `application.properties` and the proxy target in `vite.config.ts`.
- **Voice button does nothing**: use Chrome or Edge, allow microphone access, and note that
  Chrome's speech recognition needs an internet connection.

---
Built for the Software Design and Architecture course. Released under the [MIT License](LICENSE).
