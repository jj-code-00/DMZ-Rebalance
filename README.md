# DMZ-Rebalance

Source of truth for the DMZ Horizons balance work: the config overrides currently
applied to the instance, plus the source of custom addons that the balance depends on.

The live instance is the playtest environment; this repository is the reviewable,
versioned copy. Every balance change made in the instance is mirrored here.

## Layout

```
config/                         Overrides to copy into minecraft/config/
  dragonminez/races/<race>/stats.json   Race HP / VIT / DEF scaling
  dragonminez/combat.json               Combat flight mode control
  dmzrevamp/custom_BP.json              Battle-power weights
  majinabsorption/settings.json         Absorption tuning
mods/
  dmzkisensefix/                DMZ Ki Sense Fix source (Forge 1.20.1, client-only)
  dmzgroundflight/              DMZ Ground Flight source (Forge 1.20.1, client-only)
  dmzflightmodeswap/            DMZ Flight Mode Swap source (Forge 1.20.1, client-only)
```

`config/` mirrors the instance's `minecraft/config/` tree, so it can be applied by
copying the folder contents over the instance config folder.

## Applying the configs

1. Close the game (several addons rewrite configs on startup).
2. Back up `minecraft/config/` if you have local changes not in this repo.
3. Copy the contents of `config/` into `minecraft/config/`, preserving paths.
4. Validate JSON/TOML (see `CHANGES.md` for the commands).
5. Start the game with a full restart, not `/reload`.

## Ki Sense Fix

`mods/dmzkisensefix/` is a client-only Forge 1.20.1 mixin addon. It makes the Ki Sense
HUD read the server-synced `BATTLE_POWER` data field instead of recomputing battle
power from client-side attributes, which can lag for quest-spawned saga enemies.

Build (JDK 17, Forge 47.4.28):

```bash
cd mods/dmzkisensefix
./gradlew build --no-daemon
```

The jar is written to `build/libs/dmzkisensefix-1.0.0.jar`. Copy it to
`minecraft/mods/` and restart. Remove it to roll back.

## Ground Flight

`mods/dmzgroundflight/` is a client-only Forge 1.20.1 mixin addon. It removes the
250 ms ground takeoff delay (and the forced jump) and stops the flight handler from
cancelling Search flight as soon as you touch the ground, so you can activate and hover
at ground level. Landing no longer auto-cancels flight; press Fly again to stop.

Build (JDK 17, Forge 47.4.28):

```bash
cd mods/dmzgroundflight
./gradlew build --no-daemon
```

The jar is written to `build/libs/dmzgroundflight-1.0.0.jar`. Copy it to
`minecraft/mods/` and restart. Remove it to roll back.

## Flight Mode Swap

`mods/dmzflightmodeswap/` is a client-only Forge 1.20.1 addon (no mixins). While the
Fly skill is active, double-tapping Sprint swaps Search and Combat flight mode by
sending DragonMineZ's own `FlightModeC2S(target)` packet. It does nothing on the
ground and never starts flight. Alt+F and the radial menu still work.

Build (JDK 17, Forge 47.4.28):

```bash
cd mods/dmzflightmodeswap
./gradlew build --no-daemon
```

The jar is written to `build/libs/dmzflightmodeswap-1.0.0.jar`. Copy it to
`minecraft/mods/` and restart. Remove it to roll back.

## Current changes

See [`CHANGES.md`](CHANGES.md) for the exact files, keys, old values, and new values.
