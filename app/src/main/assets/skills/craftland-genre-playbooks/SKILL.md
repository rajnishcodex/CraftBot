---
name: craftland-genre-playbooks
description: Design playbooks for popular Craftland map genres - Steal a Pet/Anime/Egg/Brainrot, Kick a Lucky Block, Car Auction, Farm/Garden tycoon, Pad Maro, 1v1, creator mode. Use when the user names one of these map types.
---

# Genre playbooks

These genres are Roblox-style game loops rebuilt inside Craftland. The loops below are **design patterns**, not confirmed Craftland features. Check each needed mechanic against the editor (Shop Config, UI, Workflow, triggers) and mark gaps in verified-log.md. Evidence that such maps exist in Craftland: public maps like "Steal a Brainrot" demos, "Lucky Block Rush" (rebirths, speed cap, events) are listed on community map-code sites.

## Steal a Pet / Anime / Egg / Brainrot
- **Loop:** collect item from conveyor/spawner -> place on your base -> it earns coins -> buy better -> others try to steal -> defend.
- **Parts:** per-player base plot, conveyor/spawn pads, price tags, income pads, steal trigger + lock timer, shop, rarity tiers.
- **Balance:** rarity weights (common 60 / rare 25 / epic 10 / legendary 4 / secret 1), price ~ 8-12x income per tier.
- **Risk:** steal flow needs per-player ownership; if the editor cannot track owners, use fixed plots per team slot.

## Kick a Lucky Block
- Hit/kick block -> roll drop table -> reward item -> sell for coins -> upgrade kick power. Add speed/rebirth caps and a timed event block.

## Pad Maro (name as given by user)
- Mechanic not confirmed. Ask the user to describe it in one sentence, then pick the closest loop (hit-a-pad for power, bounce pads, or pad-battle).

## Market evidence
See docs/market-research.md: Steal A Pet (~826k likes), Free Garden (~374k), Kick A Lucky Block (~54k), Steal An Egg (~9.5k). Add proven extras: rebirth cap, events/portals, fusion, day-night, backpack upgrades, tutorial, multi-language UI.

## Car Auction
- No exact "Car Auction" map found in research; nearest are Steal A Car and car showrooms. Ask the user for a code before copying its structure.
- Rounds: show car -> countdown -> bidders press +bid buttons -> highest bid wins -> car goes to winner's garage. Needs Workflow round timer and per-player coins.

## Farmland / Dig Your Garden / Your Garden
- Plot per player; plant (cost) -> grow timer -> harvest -> sell -> unlock plots/tools. Offline-style income is only possible if the editor keeps data; otherwise use session income.

## 1v1
- Small symmetric arena, mirrored spawns, one weapon set, best-of-N rounds via Workflow, quick respawn reset, no loot variance.

## Creator mode
- Sandbox: player gets a small build palette and a reset button. Cap objects per player; add a clean-up trigger.

## For every genre
Retention hooks: daily reward pad, events, leaderboard board, cosmetic unlocks. Fairness: no pay-to-win beyond what Free Fire rules allow.
