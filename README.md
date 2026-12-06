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
  dragonminez/techniques.json           Ki attack damage / cast-time table
  dmzrevamp/custom_BP.json              Battle-power weights
  majinabsorption/settings.json         Absorption tuning
mods/
  dmzki/                        DMZ Ki Cooldown source (Forge 1.20.1, common)
  dmzkisensefix/                DMZ Ki Sense Fix source (Forge 1.20.1, client-only)
  dmzgroundflight/              DMZ Ground Flight source (Forge 1.20.1, client-only)
  dmzflightmodeswap/            DMZ Flight Mode Swap source (Forge 1.20.1, client-only)
  dmzdhgenfix/                  DMZ Distant Horizons Generation Fix source (Forge 1.20.1, client-only)
  dmzsensegate/                 DMZ Sense Gate source (Forge 1.20.1, common)
  dmzbetteritmenu/              DMZ Better IT Menu source (Forge 1.20.1, client-only)
  dmzhtcfilter/                 DMZ HTC Filter source (Forge 1.20.1, common, no mixins)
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

`mods/dmzflightmodeswap/` is a client-only Forge 1.20.1 addon. Flight always starts
in **Combat**; double-tap Sprint and keep holding it to enter **Search**; release
Sprint (or open a menu) to return to Combat. Search cannot be entered any other
way: the addon cancels foreign `FlightModeC2S` packets, so Alt+F and the radial
Flight Mode node no longer switch modes, and Combat is re-asserted while Search is
not held. DragonMineZ's Alt+F mode message is suppressed in favour of a short
`Combat` / `Search (hold Sprint)` action-bar line.

Build (JDK 17, Forge 47.4.28):

```bash
cd mods/dmzflightmodeswap
./gradlew build --no-daemon
```

The jar is written to `build/libs/dmzflightmodeswap-1.1.0.jar`. Copy it to
`minecraft/mods/` and restart. Remove it to roll back.

## Sense Gate (dmzsensegate)

`mods/dmzsensegate/` is a common Forge 1.20.1 mixin addon, server-side logic. DMZ Zero
only uses DragonMineZ's `kisense` skill to double its sense range, so it sends its
"You feel an immense power to the east" chat lines, screen-edge arrows and heartbeat
sound to players who do not have Ki Sense. The addon cancels
`com.dmzzero.sense.PowerSense.notify` and `com.dmzzero.sense.KamiWatch.tick` for
receivers whose `kisense` level is 0.

No config keys: the gate is a flat "kisense level > 0". Scouter spike alerts and the
client `[client] marker` toggle are untouched.

Build (JDK 17, Forge 47.4.28):

```bash
cd mods/dmzsensegate
./gradlew build --no-daemon
```

The mixin annotation processor needs `dragonminez-2.2.1.jar` and `dmzzero-0.18.2.jar`
in `./libs`; both are local build inputs and are not committed. The jar is written to
`build/libs/dmzsensegate-1.0.0.jar`. Copy it to `minecraft/mods/` and restart. Remove
it to roll back.

Both mixin targets are declared with `require = 0` and the config uses
`"required": false`, so a DMZ Zero update that moves those methods loses the gate
with a log line instead of crashing. Re-verify the descriptors against the new
`dmzzero` jar after any Zero update.

## Ki Cooldown (dmzki)

`mods/dmzki/` is a common Forge 1.20.1 mixin addon. It replaces every ki attack's
cooldown with a near-zero value, hides the redundant cooldown upgrade, and gives
custom (non-predefined) ki techniques an extra damage multiplier that does not
increase their ki cost.

Config: `config/dmzki-common.toml` (generated by the mod on first launch)

```toml
[ki]
cooldownTicks = 2
disableCooldownUpgrades = true
excludeCooldownLevelFromUpgradeCount = true
customDamageMultiplier = 1.5
```

`cooldownTicks` is the base before the charge multiplier; 0 means the
server-enforced minimum of 1 tick. The custom multiplier applies only to
techniques that are not in DragonMineZ's predefined registry. The mod is common,
not client-only: install it on the server side too if you run a dedicated server.

Build (JDK 17, Forge 47.4.28):

```bash
cd mods/dmzki
./gradlew build --no-daemon
```

The mixin annotation processor needs `dragonminez-2.2.1.jar` in `./libs`; that
jar is a local build input and is not committed. The jar is written to
`build/libs/dmzki-1.1.0.jar`. Copy it to `minecraft/mods/` and restart. Remove it
to roll back.

## Mutant Rules (dmzmutantrules)

`mods/dmzmutantrules/` is a common Forge 1.20.1 mixin addon. It changes three
DragonMineZ mutant behaviours without touching form data. Install it on both
client and server if you run a dedicated server, so the form UI matches the
server-side gate:

- Mutants are rolled only when the character is created; the periodic lottery is
  cancelled.
- Every new character rolls the configured `mutant.chance` independently; the
  global `mutant.maxHolders` cap is ignored for that creation roll.
- Mutants cannot borrow legendary forms above their real `legendaryforms` skill
  level. A full/active rage meter no longer counts as a free skill level; rage,
  its power bonus, and the rest of the mutant kit are unchanged.

Config: `config/dmzmutantrules-common.toml` (generated by the mod on first launch)

```toml
[mutant]
rollOnlyOnCreation = true
independentCreationRoll = true
allowLegendaryBorrow = false
```

Build (JDK 17, Forge 47.4.28):

```bash
cd mods/dmzmutantrules
./gradlew build --no-daemon
```

The mixin annotation processor needs `dragonminez-2.2.1.jar` in `./libs`; that
jar is a local build input and is not committed. The jar is written to
`build/libs/dmzmutantrules-1.0.0.jar`. Copy it to `minecraft/mods/` and restart.
Remove it to roll back.

## Distant Horizons Generation Fix (dmzdhgenfix)

`mods/dmzdhgenfix/` is a client-only Forge 1.20.1 addon (no mixins). DMZ Sparking's
`DistantHorizonsView` disables Distant Horizons' rendering and distant generation in
`dmzsparking:space` and `dmzsparking:ship_interiors`, then calls `clearValue()` on exit.
That restores the config without firing the change event DH needs, so the distant
generator stays stopped for the rest of the session on every planet. The addon waits
until the player has left those dimensions and then performs the same
DISABLED → configured plan transition the DH config screen performs by hand.

It reads the player's real plan from `config/DistantHorizons.toml`; if that is
`DISABLED` the addon does nothing. It never acts while inside space or a ship interior
and does not touch DH rendering. All DH calls are reflective, so the addon has no
compile-time dependency on Distant Horizons and disables itself if the API changes.

Build (JDK 17, Forge 47.4.28):

```bash
cd mods/dmzdhgenfix
./gradlew build --no-daemon
```

The jar is written to `build/libs/dmzdhgenfix-1.0.0.jar`. Copy it to
`minecraft/mods/` and restart. Remove it to roll back.

## Better IT Menu (dmzbetteritmenu)

`mods/dmzbetteritmenu/` is a client-only Forge 1.20.1 addon (no mixins). DMZ Sparking
cancels `ScreenEvent.Opening` for DragonMineZ' `InstantTransmissionScreen` and swaps in
`com.yami.dmzsparking.client.menu.frame.TransmissionPage` before the original screen
initialises. DMZ BetterIT adds its **Waypoints** and **Friends** buttons in
`ScreenEvent.Init.Post` on that DragonMineZ screen, so in this pack both buttons vanish:
you can still familiarise yourself with another player's Ki, but there is no screen left
to travel from.

The addon re-adds two small page-style buttons in the free strip between the side plates
and the page row of Sparking's transmission page:

- **Waypoints** opens BetterIT's `WaypointScreen`.
- **Friends** opens BetterIT's `FriendScreen`; select a familiarised player and press
  Travel. That path (`FriendTravelC2S`) only requires familiarity, Instant Transmission
  level 5 (10 cross-dimension), the teleport cooldown and ki — no party, no BP band, no
  distance.

It does not relax DragonMineZ' own list rule: on the Players tab, non-party players are
still only listed when they are in the same dimension, within
`instantTransmissionPlayerRangePerLevel` × IT level, and inside 0.9×–1.25× of your battle
power. This addon only restores BetterIT's separate familiarity route.

No config keys. Both BetterIT screens are opened by class name, so the addon skips its
buttons when `dmzbetterit` is not installed. Compile needs `dragonminez-2.2.1.jar`,
`dmzsparking-1.5.1.jar` and `dmzbetterit-1.0.2.jar` in `./libs` (local build inputs, not
committed).

Build (JDK 17, Forge 47.4.28):

```bash
cd mods/dmzbetteritmenu
./gradlew build --no-daemon
```

The jar is written to `build/libs/dmzbetteritmenu-1.0.0.jar`. Copy it to
`minecraft/mods/` and restart. Remove it to roll back.

## HTC Training Filter (dmzhtcfilter)

`mods/dmzhtcfilter/` is a common (server-side) Forge 1.20.1 addon with no mixins. It
keeps Sparking's open-world foes out of Zero's HTC training-copy menu without removing
the spawns themselves.

- Sparking's `Foes.add` tags every open-world mob with `dmzsparking_openworld_foe`.
- Zero's `Training.loggable` refuses to log a mob carrying `dmzzero_rival_shadow`.
- The addon sets that key on a dead open-world foe at `LivingDeathEvent` HIGHEST,
  before Zero's logger runs at LOWEST.
- On login, it prunes matching entity ids from `PlayerPersisted.dmzzero.trainingLog`
  using the current `[zones]` foes/bosses lists in `dmzsparking/openworld.toml`.
- Story bosses come from `Training.sagaBosses`, so they stay available.

This covers random packs, villains, outposts, bounties, and rematches (all `Foes.add`
groups). It does not change Sparking's spawn or wage system.

Build (JDK 17, Forge 47.4.28):

```bash
cd mods/dmzhtcfilter
./gradlew build --no-daemon
```

The jar is written to `build/libs/dmzhtcfilter-1.0.0.jar`. Copy it to
`minecraft/mods/` and restart. Remove it to roll back.

## Ki attack tuning

`config/dragonminez/techniques.json` sets the `KiAttacks` type damage and cast
times. Damage multipliers now match DragonMineZ's internal type cost scale
(1.0–2.6) and cast times are roughly 30 % shorter, so large/slow types are no
longer a worse deal per point of ki. `kiCostMultiplier` remains 1.0: the ki pool
and regen are the limiter, not cooldowns. Custom techniques get an additional
1.5× damage multiplier through `dmzki` without a cost increase.

## Current changes

See [`CHANGES.md`](CHANGES.md) for the exact files, keys, old values, and new
values. Sections 8–9 cover the ki cooldown addon and the ki damage/cast table.
