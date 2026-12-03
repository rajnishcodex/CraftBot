---
name: craftland-scripting
description: Script and game-logic design for Craftland - Craftland Studio PC sections (Scripts, Global, Player, Workflow, UI, Shop Config, Respawn), plus a plain-language logic spec format to write before building. Read before writing any game logic.
---

# Scripting and logic

## What is verified
Official Craftland Studio **PC** manual lists these sections: Getting to Know the Editor Window, Important Concepts, **Scripts**, **Global** (game settings/parameters), **Player** (settings, player data, controllers with physical effects), **Workflow** (game rounds and stages), **Scene Editor**, **Combat**, **Asset Store**, and templates for **Game Rules, Map Rotate, Player Respawn, Shop Config, UI, Publish**. The home page advertises a visual logic editor, terrain tools and script editing.

Mobile wiki also lists "Publishing Blocks and HUD UIs", Camera/Editor settings, and mode templates (First Person, Hide and Seek, Defense Master, Point Mode, Annihilation, Parkour, Gun Master, Clash Squad).

See script-reference.md for verified details (Block Script, Code Script, events, entities).

## What is NOT verified
The scripting language, API names, event names and how a PC-made map reaches the phone are **not** in the pages we could read. Do not invent API calls. Open the PC manual pages (tutorial/fe/1-7 Scripts, 1-13 Player, 1-14 Workflow, 1-54 Shop Config, 1-55 UI) in a browser and copy real names into `verified-log.md` before writing code.

## Write logic as a spec first
Describe every system in this shape, then translate it to whichever editor tool is real:

```
system: <name>
state:   <variables with type + default>            e.g. coins:int=0, rebirths:int=0
events:  <trigger> -> <conditions> -> <actions>     e.g. TouchPad(buy_1) -> coins>=100 -> coins-=100; spawn pet
loops:   <timers>                                   e.g. every 1s: coins += income
ui:      <HUD elements bound to state>
persist: <what must survive respawn/round>
limits:  <caps and anti-exploit rules>
```

## Reusable system patterns
- **Currency loop:** income tick -> HUD coin counter -> shop trigger -> upgrade -> higher income.
- **Weighted drop table:** list items with weights; roll once; guarantee pity after N misses.
- **Rebirth:** reset coins and base, keep a permanent multiplier; cap the maximum.
- **Timer/round:** Workflow rounds with stages (lobby -> play -> results -> rotate).
- **Respawn rules:** where, delay, what is kept.
- **Anti-exploit:** clamp values, validate purchase before deducting, ignore triggers during cooldown.

## Process
1. Write the system spec. 2. Dry-run it on paper with numbers (use `tools/map_tool.py droptable`). 3. Build the smallest slice in the editor. 4. Test Play. 5. Log results.
