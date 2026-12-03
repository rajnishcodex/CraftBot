---
name: craftland-block-placement
description: How to plan and place Craftland objects (blocks, barriers, triggers, spawn points) with a coordinate spec, mirrored layouts and a placement order that avoids editor limits.
---

# Block placement

Object families seen in the editor: **blocks** (cars, crates, shrubs, structures), **barriers**, **triggers**, **spawn points**, weapons/loot. Camera: Free Camera and Third Person. The editor has an object limit indicator, delete/undo/clear-all and grid lines.

## Method
1. Write the layout as a JSON spec first (`templates/map-spec.schema.md`, example `templates/lucky-block-rush.spec.json`).
2. Run `python3 tools/map_tool.py validate <spec>` to check spawn count vs teams, duplicate positions, and object budget.
3. For symmetric PvP maps, author one half and run `python3 tools/map_tool.py mirror <spec> <out>`.
4. Place in this order (hardest to move last):
   1. Boundary barriers and ground edits
   2. Spawn points
   3. Large structures (center, then corners)
   4. Cover and props
   5. Loot and weapons
   6. Triggers and decorations
5. Test Play after each stage; remove objects until the object-limit indicator has headroom.

## Placement rules of thumb
- Keep spawns 20+ m apart from enemy spawns and out of sight lines.
- Put sniper positions above, with a cover route up and a risky counter route.
- Leave 3+ distinct routes between spawns (avoid a single choke point).
- Use grid lines for alignment; rotate props in 90-degree steps for clean seams.
- Hide trigger visuals (Show/Hide Triggers) when waves or spawn zones should not be spoiled.

## Units
The editor's exact unit scale is not documented in the sources we read. Treat spec coordinates as **relative grid units** and calibrate once in the editor with a known object (record it in verified-log.md).
