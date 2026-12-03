# Map spec format

```json
{
  "name": "string",
  "mode": "Clash Squad | Parkour | Wipe Out | ...",
  "base_map": "string",
  "teams": {"count": 2, "members_per_team": 4},
  "spawns": [{"team": 1, "x": 0, "y": 0, "z": 0}],
  "objects": [{"type": "crate", "x": 0, "y": 0, "z": 0, "rot": 0}],
  "object_budget": 800,
  "systems": [{"name": "coins", "spec": "see craftland-scripting"}]
}
```

Coordinates are relative grid units (calibrate once in the editor). `mirror` flips x around `axis_x` (default 0) and swaps team 1 and 2.
