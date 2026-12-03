# Script editing reference (verified from official pages, 2026-12-03)

Two script kinds: **Block Script** (visual primitives, available on mobile via More > Block Script and on PC) and **Code Script** (text, PC manual 1-9). Notes page: PC manual 1-10.

## Concepts
- Logic starts from **events** (time point), acts on **entities**, uses **variables**, **conditions** (flow control), **behaviors** (act on entities/data), **modules**, **data** ops.
- Script variables (whole script), local variables (one code block), custom events with a name, target object type and parameters.
- Scripts affect the entity they sit on. Player script = private events (only that player); Global script = public events (all players). Put shared logic like "on kill give reward" in the Global script.
- An event only fires if its script is attached to an entity that has one of the event's supporting components. Docs: ffcraftland.garena.com/en/docs/event and /docs/module-1.
- UI: widgets are read/written from a custom UI entity; one UI file can create multiple entities, so specify which entity and which player. Store UI entities in a global variable/dictionary (PC manual 1-19).

## Code Script syntax (createofficial.garena.com tutorials 8-10)
- File sections: script members, variable definitions, function definitions, event definitions. Top-level statements outside these are errors.
- Keywords seen: `event OnAwake(){...}`, `func Jump(){...}`, `start Jump()` (async call), `readonly`.
- Editor helps: autocomplete for variables/events/API names, parameter hints, code snippets.

## Official worked examples (re-editable templates)
Big Head (4-85), Myconsole (4-86), Game Mechanics (4-87: custom triggers, health change, zombie spawn, move objects, teleport, custom text, skin change, HUD interaction).

## Still unknown
Exact API names, limits, and PC-to-mobile publish path. Read docs/ pages before coding.
