---
name: craftland-phone-agent
description: Rules for an on-phone AI agent (AgentOS with Android accessibility MCP) that operates the Free Fire MAX Craftland editor by screen taps. Covers safety, step loop, recovery and approval points.
---

# Phone agent playbook

Craftland has no public import API found, so a phone agent must use the editor UI.

## Before starting
- User must have signed in to their agent themselves and enabled the accessibility service themselves. Never ask for or store passwords.
- Use a test account first: automation may violate Free Fire rules or be blocked.
- Load the map spec (templates/*.spec.json) and run `tools/map_tool.py validate`.

## Step loop
1. Screenshot -> identify screen (lobby, studio, editor, settings, publish).
2. Perform ONE action (tap, drag, type).
3. Screenshot -> confirm the expected change; if not, retry once, then stop and report.
4. After each stage in the spec, Test Play, then return.

## Approval points (always ask the human)
- Spending diamonds (extra slots, cards)
- PUBLISH or withdrawing a map
- Entering a cover image or text that will be reviewed

## Failure handling
- Drag misses: zoom camera, use grid lines, nudge in smaller steps.
- Object limit reached: delete decor first.
- Stuck screen or unknown dialog: back out, never confirm unknown purchase dialogs.
