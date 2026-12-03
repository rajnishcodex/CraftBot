---
name: craftland-feature-discovery
description: Method for finding and recording lesser-known Craftland editor features (advanced objects, triggers, UI blocks, template options) without guessing. Maintains verified-log.md.
---

# Feature discovery

"Hidden features" are only useful if real. This skill never invents them; it finds and logs them.

## Where to look
1. Official wiki: ffcraftland.garena.com tutorial/cl/4 (Publishing Blocks and HUD UIs 4-100, Editor Basic Interface 4-57, mode templates 4-71..4-78, Level Objects 4-61, Basic Objects 4-95).
2. PC manual: tutorial/fe/1 (Scripts 1-7, Player 1-13, Workflow 1-14, Combat 1-20, Asset Store 1-70, Shop Config 1-54, UI 1-55).
3. Patch notes: ffcraftland.garena.com/en/patch-notes/ (new objects often appear here first).
4. Re-editable official templates (Big Head, Game Mechanics, Myconsole): open and read how they are wired.
5. Top community maps: open them in edit-copy mode if the game allows, or study by play.
6. Craftland Global Discord (recommended by the official page) for creator tips.

## Log format (append to verified-log.md)
```
- [date] feature: <name>
  where: <menu path / page url>
  status: verified-in-editor | documented-only | rumor
  how to use: <steps>
  limits: <caps, bugs>
```
Only `verified-in-editor` entries may be used in finished maps without a test.
