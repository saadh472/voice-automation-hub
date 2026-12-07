# Backend

Spring Boot 3.2 on Java 17. Package root: `com.automation.voice`.

## Request pipeline

`POST /api/commands {"command": "set the bedroom and kitchen lights to 40"}`

1. **`CommandController.run`** passes the text to `CommandService.run`.
2. **Parse** (`interpreter.parser.CommandParser`)
   1. `Lexicon.normalize`: lower-case, `°` → `degrees`, `%` → `percent`, strip punctuation.
   2. Scene check: `SceneRepository.findByUtterance` matches trigger phrases as whole words.
   3. Information questions ("is…", "what…") stop here with help text, so they never execute.
   4. Split into clauses on `,` `;` `and` `then` `also`.
   5. For each clause, `Lexicon` finds the **action** (rule order settles conflicts: unlock >
      lock > off > on > dim > brighten > increase > decrease > set), the **number**, the
      **device types**, the **rooms** and any **implied type** ("warmer" means thermostat).
   6. Fill gaps: the action carries forward ("…light *and the fan*"), the value carries back
      to earlier SET clauses ("set the bedroom *and kitchen lights to 40*").
   7. Resolve devices: explicit type/room → implied type → previous clause → shared history.
      "the light" with no room uses the most recently used light, and the other lights are
      offered as `alternatives`.
   8. Build leaves (`DeviceCommandExpression`), group them in `CompositeCommandExpression`s
      and return the root in a `ParseResult`.
3. **Interpret**: `tree.interpret(new InterpretationContext(devices))`. Each leaf finds its
   device and runs `CommandValidationVisitor`. Invalid input throws
   `InterpretationException` with an explanation. Valid leaves add a `DeviceCommand`.
4. **Execute**: for each `DeviceCommand`, while holding the device's monitor:
   validate again (the `/api/execute` path skips parsing), then run
   `CommandExecutionVisitor`, then take a `DeviceStateVisitor` snapshot.
5. **Record**: `CommandHistoryRepository.save(raw text, confidence, results)`.

## Patterns

### Interpreter
| GoF role | Class |
|---|---|
| AbstractExpression | `interpreter.CommandExpression` |
| TerminalExpression | `interpreter.DeviceCommandExpression` |
| NonterminalExpression | `composite.CompositeCommandExpression` |
| Context | `interpreter.InterpretationContext` |
| Client (builds the tree) | `interpreter.parser.CommandParser` |

`describe()` prints the tree, e.g. `sequence[SET(bedroom light, 40), SET(kitchen light, 40)]`.
The UI shows it as "Parse tree".

### Composite
`CompositeCommandExpression` is the Composite, `DeviceCommandExpression` the Leaf and
`CommandExpression` the Component. Uses:
* multi-clause sentences → `sequence[...]`
* "all lights" / "everything" → `all lights[...]` / `everything[...]`
* scenes → `SceneExpression` (a composite built from a `Scene` in `SceneRepository`)

A composite's confidence is the minimum of its children's.

### Visitor
`model.Device` (Element) declares `accept(DeviceVisitor<R>)`. `Light`, `Thermostat`, `Fan` and
`DoorLock` (ConcreteElements) call `visitor.visit(this)`. Concrete visitors:

| Visitor | Returns | Purpose |
|---|---|---|
| `CommandValidationVisitor` | `Optional<String>` | supported action? value in range? |
| `CommandExecutionVisitor` | `ExecutionResult` | change state. INCREASE means brighten / +2°F / next fan speed depending on the device |
| `DeviceStateVisitor` | `Map<String,Object>` | JSON state: `isOn`, `status`, plus `brightness` / `temperature` / `speed` / `locked` |

### Shared Repository
| Repository | Holds | Read by | Written by |
|---|---|---|---|
| `DeviceRepository` | the six devices and their live state | parser, interpreter, service, controllers | execution visitor (via service) |
| `SceneRepository` | scenes and trigger phrases | parser, `/api/scenes` | - |
| `CommandHistoryRepository` | last 200 utterances and results | parser (context), `/api/history` | service |

### Singleton
All repositories, the parser, the service and the controllers are Spring singleton beans,
created once and constructor-injected. Thread safety: device state is changed only while
holding the device's monitor; the history repository synchronizes every method; the device
and scene maps never change after construction.

## Devices and ranges

| Device | Actions | Value |
|---|---|---|
| living room / bedroom / kitchen light | ON OFF DIM BRIGHTEN SET (INCREASE/DECREASE become BRIGHTEN/DIM) | brightness 0-100, step 20 |
| thermostat | ON OFF INCREASE DECREASE SET | 60-85°F, step 2 |
| fan | ON OFF INCREASE DECREASE SET | speed 0 (off) - 3 |
| door lock | LOCK UNLOCK | - |

When a value is given it is an absolute target: "turn the heat down to 68" sets 68°F.

## Confidence

| How the device was found | Score |
|---|---|
| named explicitly ("kitchen light", "fan") | 0.95 |
| group ("all lights", "everything") | 0.90 |
| room only ("the kitchen") / implied ("warmer") | 0.85 |
| from context ("it") | 0.75 |
| "the light" → most recent light | 0.70 |
| "the light" → default light | 0.60 |
| scene step | 1.00 |

Multiplied by 0.95 when the action was inherited from a previous clause, and by 0.9 when it
was inferred from a bare number ("fan speed 3").

## Tests (`backend/src/test`)
* `InterpreterTest`: 28-row phrase table plus multi-clause, context, scene, error and small-talk cases
* `ExecutionTest`: device behaviour, scene effects, direct execution validation, history order
* `ApiTest`: MockMvc against the real Spring context: status codes and JSON shapes
