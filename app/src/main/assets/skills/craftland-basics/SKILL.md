---
name: craftland-basics
description: Free Fire MAX Craftland fundamentals - editor entry, modes, templates, spawn rules, test play, publish, map codes, limits and common errors. Read first before any Craftland task.
---

# Craftland basics

Craftland is the Free Fire MAX map editor. Creating needs Free Fire MAX; playing a published map also works on regular Free Fire.

## Flow (verified in official tutorials, see docs/sources.md)
1. Lobby > Craftland > **STUDIO** (top right) > pick an empty slot > **CREATE A MAP** (bottom right).
2. Pick a **mode** (left) and a **base map** (right). Official templates include Clash Squad, Hide and Seek, Gun King/Gun Master, Parkour/Obstacle Course, Wipe Out, Big Head and more.
3. Drag objects from the sidebar into the scene: weapons, walls, spawn points, structures.
4. Settings > Gameplay/Game Rules: number of teams, members per team, minimum players.
5. **Test Play** before publishing.
6. Exit editor > **PUBLISH**. You get a unique **map code**; share the code or use Share. **CREATE** makes a room with the map.

## Hard rules
- Spawn points must exceed the number of teams, otherwise the game will not start.
- Errors and fixes:
  - "Insufficient spawn points" -> place more spawn points.
  - "Insufficient players at spawn points for all teams. Still missing X" -> add spawn points, or change Settings > Game Rules > Team Settings so teams x members matches the spawn capacity.
  - "Spawn point for team X is missing" -> give every team at least one spawn point.
- Required objects differ per mode. Parkour needs start, checkpoint-style and finish objects from Objects > Basic Structures > Essential.
- Default 5 map slots; extra slots cost diamonds (reported 100 each).
- Published maps are reviewed. Non-compliant content (names, descriptions, cover) can trigger a temporary ban; edit and republish for re-review. Cover images need manual review.

## Agent checklist
- Never claim a mechanic works until it has been Test Played.
- Always ask the human before pressing PUBLISH.
- Record anything new you learn in `skills/craftland-feature-discovery/verified-log.md`.
