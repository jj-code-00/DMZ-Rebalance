# Current balance changes

Snapshot of the live config state in `DMZ Horizons/minecraft/config/` as of
2026-12-04. Values below are the files copied into `config/` in this repository.

The earlier `dmz-balance-changes-20261203.zip` described a ×7 HP pass
(`custom_BP` weight `0.035714`). The live files have since moved to **×3.5 HP with
flattened `*_scaling_max` curves** and `custom_BP` weight `0.07142857`; this document
reflects the live state, not the zip.

Sections 8-9 add the `dmzki` cooldown/custom-damage addon and the ki attack
damage/cast-time table. Section 10 adds a client-only lock-on filter addon (no
config values changed).

---

## 1. Player health — ×3.5, flat scaling curves

Files: `config/dragonminez/races/<race>/stats.json` (all 7 races)

Changed keys:

- `classes.race.baseHp5` — ×3.5
- `classes.race.hp5VitScaling` — ×3.5
- `classes.race.statScaling.VIT_scaling` — ×3.5
- `classes.race.statScaling.VIT_scaling_max` — flattened to equal `VIT_scaling`
  (previously 4× `VIT_scaling`)
- `classes.race.statScaling.DEF_scaling_max` — flattened to equal `DEF_scaling`
  (previously 2× `DEF_scaling`)

`DEF_scaling` was unchanged by the health pass; §12 later multiplies it (and
`DEF_scaling_max`) by 0.65.

| Race | baseHp5 | hp5VitScaling | VIT_scaling | VIT_scaling_max | DEF_scaling_max |
|---|---|---|---|---|---|
| Saiyan | 1.25 → **4.375** | 0.04 → **0.14** | 0.95 → **3.325** | 3.8 → **3.325** | 1.2 → **0.6** |
| Namekian | 1.6 → **5.6** | 0.055 → **0.1925** | 1.5 → **5.25** | 6.0 → **5.25** | 1.8 → **0.9** |
| Majin | 1.9 → **6.65** | 0.065 → **0.2275** | 1.3 → **4.55** | 5.2 → **4.55** | 1.8 → **0.9** |
| Human | 1.35 → **4.725** | 0.045 → **0.1575** | 1.15 → **4.025** | 4.6 → **4.025** | 1.0 → **0.5** |
| Glind | 1.3 → **4.55** | 0.045 → **0.1575** | 1.15 → **4.025** | 4.6 → **4.025** | 1.1 → **0.55** |
| Frost Demon | 1.1 → **3.85** | 0.035 → **0.1225** | 0.85 → **2.975** | 3.4 → **2.975** | 1.1 → **0.55** |
| Bio Android | 1.3 → **4.55** | 0.045 → **0.1575** | 1.25 → **4.375** | 5.0 → **4.375** | 1.4 → **0.7** |

Net effect: roughly ×3.5 max HP. Because both VIT and DEF curves now cap at their
base scaling, the old late-game growth from high VIT/DEF is gone — the multiplier
stays flat instead of climbing to 4× (VIT) / 2× (DEF).

> Caveat: the flattened `*_scaling_max` values may have been intended as part of the
> ×3.5 pass, but they are a distinct change from the ×7 snapshot. Review before
> treating them as final.

---

## 2. Battle Power neutrality

File: `config/dmzrevamp/custom_BP.json`

- `playerStats.maxHealth.weight`: **0.25 → 0.07142857** (= 0.25 ÷ 3.5)

Keeps the BP contribution of max HP neutral after the ×3.5 health pass.

---

## 3. Majin absorption nerf

File: `config/majinabsorption/settings.json`

- `statCopyRatio`: **1.0 → 0.4**
- `unabsorbableEntities`: added
  - `dmzsparking:saga_jiren`
  - `dmzsparking:saga_hit`
  - `dragonminez:mini_buu`
  - `dragonminez:mini_janemba_stampede`

Absorbed stats now transfer at 40% instead of 100%; the four listed saga/mini entities
can no longer be absorbed.

---

## 4. DMZ Ki Sense Fix

Source: `mods/dmzkisensefix/` (client-only Forge 1.20.1 mixin addon, v1.0.0)

Intercepts Overhaul's client-side Ki Sense calculator
(`AccurateMobBattlePowerCalculator.calculateCurvedBattlePowerExact`) and returns the
server-synced `BATTLE_POWER` data field instead of recomputing from client attributes.
This stops quest-spawned saga enemies from showing a HUD BP that disagrees with the
scouter.

Built jar: `build/libs/dmzkisensefix-1.0.0.jar` (copy to `minecraft/mods/`).
The instance currently has `dmzkisensefix-1.0.0.jar` installed.

---

## 5. DMZ Ground Flight

Source: `mods/dmzgroundflight/` (client-only Forge 1.20.1 mixin addon, v1.0.0)
File: `src/main/java/com/example/dmzgroundflight/mixin/FlySkillEventGroundMixin.java`

Mixins into `com.dragonminez.client.events.FlySkillEvent` and redirects every
`LocalPlayer.onGround()` (`m_20096_`) call inside the flight handler to `false`.

Behavior change (DragonMineZ 2.2.1 defaults → this addon):

- Ground Fly press: **250 ms wait + forced jump, activate while falling** → **instant
  activation, no jump** (`lambda$onKeyPress$2`, `performStandardToggle`).
- Search flight on ground: **cancelled on the next tick** → **stays active, hovers and
  moves at ground level** (`handleFlightMovement`).
- Landing while flying: **auto-cancels flight** → **no longer cancels**; press Fly again
  to stop. This is deliberate: the ground hover has to remain active to be usable.
- Combat flight, ki drain, activation cost, and all form/movement stats are untouched.

Version-pinned: the mixin targets DMZ's compiler-generated `lambda$onKeyPress$2` and
uses the SRG name `m_20096_` (no mixin refmap in this project). `mods.toml` requires
`dragonminez [2.2.1,2.3.0)` so a DMZ update fails visibly instead of silently skipping.

Built jar: `build/libs/dmzgroundflight-1.0.0.jar`.
The instance currently has `dmzgroundflight-1.0.0.jar` installed.

---

## 6. Flight mode control — combat.json

File: `config/dragonminez/combat.json`

- `combatFlyAutoSwitchOnDamage`: **true → false**
- `combatFlyLockSeconds`: **8 → 1**
- `combatFlyBaseSpeed`: **0.1 → 0.2**
- `combatFlySprintSpeed`: **0.2 → 0.35**
- `combatFlyImpulseCooldownTicks`: **25 → 15**

Damaging or being damaged while flying no longer forces Combat mode, and the
`CombatFlyLock` that blocks switching back to Search lasts 1 s instead of 8 s.
This is field 1 of `CombatEvent.maybeForceCombatFly()` and the
`hasCooldown("CombatFlyLock")` gate in `FlightModeC2S`.

Combat is now the default flight mode (see §7), so its base speed and impulse
cooldown are raised toward DMZ's own defaults: default flight no longer crawls
and dash impulses come back in 0.75 s instead of 1.25 s. Search is still the
fast mode; `combatFlyBaseSpeed` is also Search flight's minimum input speed, so
Search pulls away slightly faster too. With auto-switch off the
`combatFlyLockSeconds = 1` value is currently inert (the only writer is gated
by `combatFlyAutoSwitchOnDamage`); it is kept for a possible rollback.

---

## 7. DMZ Flight Mode Swap

Source: `mods/dmzflightmodeswap/` (client-only Forge 1.20.1 addon, v1.1.0)

Flight policy:

- Flight always starts in **Combat** mode.
- Double-tap Sprint (currently Left Shift) and keep holding → **Search**.
- Release Sprint, open a menu, or leave flight → back to **Combat**.
- Search cannot be entered any other way. Alt+F and the radial Flight Mode node
  send `FlightModeC2S`; `NetworkHandlerModePacketMixin` cancels every mode packet
  that the addon did not send, and Combat is re-asserted each tick while Search is
  not held.
- `FlySkillEventModeMessageMixin` drops DragonMineZ's "mode switched (Alt + F)"
  action-bar line; the addon prints `Combat` / `Search (hold Sprint)` instead.

The double-tap window is 275 ms and the second press must be held for 100 ms
before Search engages, so a quick double-tap does nothing. The invariant is
client-side; single-player and normal clients are covered, but a modified client
on a dedicated server could still send the packet directly.

No config keys. Depends on `dragonminez [2.2.1,2.3.0)`.

Built jar: `build/libs/dmzflightmodeswap-1.1.0.jar`.
The instance currently has `dmzflightmodeswap-1.1.0.jar` installed.

---

## 8. Ki cooldowns — dmzki addon

Source: `mods/dmzki/` (common Forge 1.20.1 addon, v1.1.0)

Changed at runtime (no player NBT edits):

- `KiAttackData.getActualCooldown()` — returns `cooldownTicks` from
  `config/dmzki-common.toml` instead of the stored/hard-coded cooldown.
  Default **2 ticks** (0.1 s); 0 is clamped by DragonMineZ to 1 tick.
  The charge multiplier still scales it (2-4 ticks at full charge).
- `KiAttackData.canUpgradeStat("cooldown")` — returns `false` when
  `disableCooldownUpgrades = true`, hiding the upgrade button in
  `SkillsMenuScreen` and rejecting `UpgradeTechniqueC2S`.
- `KiAttackData.getTotalUpgradeCount()` — excludes existing `cooldownLevel`
  when `excludeCooldownLevelFromUpgradeCount = true`, so old cooldown levels
  do not inflate the XP cost of damage/size/speed upgrades.
- `KiAttackData.getConfiguredDamageMultiplier()` — multiplies the configured
  type damage by `customDamageMultiplier` (default 1.5) for non-predefined
  techniques only. `getCalculatedCost()` does not call this method, so custom
  damage per point of ki rises. Predefined techniques are unchanged.

Reason: predefined ki cooldowns are 8-45 s and custom techniques derive
12-235 s; the user wants ki drain (cost) to be the only real limiter. Existing
cooldown levels become inert; they are not removed.

Built jar: `build/libs/dmzki-1.1.0.jar`. Installed as
`minecraft/mods/dmzki-1.1.0.jar`.

Config defaults:

| Key | Default |
|---|---|
| `ki.cooldownTicks` | 2 |
| `ki.disableCooldownUpgrades` | true |
| `ki.excludeCooldownLevelFromUpgradeCount` | true |
| `ki.customDamageMultiplier` | 1.5 |

Full restart required (not `/reload`).

---

## 9. Ki attack damage and cast time — techniques.json

File: `config/dragonminez/techniques.json`

`KiAttacks.<type>.damageMultiplier` and `.castTimeTicks`:

| Type | damageMultiplier | castTimeTicks |
|---|---:|---:|
| small_ball | 1.0 | 0 |
| laser | 1.0 | 0 |
| disk | 1.2 | 30 → **24** |
| barrage | 1.4 | 40 → **32** |
| medium_ball | 1.4 | 30 → **24** |
| beam | 1.4 | 50 → **35** |
| wave | 1.6 | 50 → **35** |
| shield | 1.2 | 40 → **32** |
| area | 1.8 | 40 → **32** |
| giant_ball | 2.2 | 60 → **45** |
| explosion | 2.6 | 60 → **45** |

Reason: DragonMineZ applies its code type multiplier (1.0-2.6) to ki **cost**
but not to damage, while the config type damage multiplier was 1.0 for every
type. That made giant balls and explosions cost 2.2-2.6x more for the same
base damage. Setting the config damage multiplier to the same scale restores
per-ki parity across types. The config damage multiplier is not part of the
cost formula, so this is a damage buff at unchanged drain.

Cast times are reduced by roughly 30% so the charge is less of a bottleneck
and the ki pool is the main limiter. `kiCostMultiplier` is left at 1.0.

Custom techniques additionally receive `ki.customDamageMultiplier` (1.5), so
e.g. a custom wave is 1.0 x 1.6 x 1.5 = 2.4 effective per-technique damage and
a custom giant is 2.0 x 2.2 x 1.5 = 6.6, close to the predefined signatures
without changing their cost.

---

## 10. DMZ Lock-On Party Filter

Source: `mods/dmzlockonparty/` (client-only Forge 1.20.1 mixin addon, v1.0.0)
File: `src/main/java/com/example/dmzlockonparty/mixin/SparkingLockOnPartyMixin.java`

DMZ Sparking owns lock-on: `LockOnAcquireMixin` cancels DragonMineZ's
`LockOnEvent.toggleLock`, and `SparkingLockOn.rank(LocalPlayer)` builds the target
ring used by both the lock key and the Alt+Z cycle. `rank()` only filters by
`KiSenseScan.canTarget` and `canHitEntity`, so a party member in the cone can
outscore the hostile you are fighting and steal the lock.

The mixin injects at `SparkingLockOn.rank` RETURN and drops players in the local
player's synced party (`PlayerQuestData.getPartyMemberIds()`) while party PvP is
off (`isPartyPvpEnabled()`). With party PvP enabled teammates stay targetable, so
same-party duels keep working. Ki sense, scouter, friendly-fire rules and server
logic are untouched.

Known trade-off: lock-on also feeds tap Instant Transmission, so a teammate is no
longer a tap-IT destination; the hold-500 ms IT target menu still lists them.

Version-pinned: `mods.toml` requires `dragonminez [2.2.1,2.3.0)` and
`dmzsparking [1.5.1,1.6.0)`, and the injection uses `require = 1`, so a Sparking
update fails visibly instead of silently skipping. No config keys are read or
written.

Built jar: `build/libs/dmzlockonparty-1.0.0.jar`.
The instance currently has `dmzlockonparty-1.0.0.jar` installed.

---

## 11. HP removed from Battle Power

File: `config/dmzrevamp/custom_BP.json`

Changed keys:

- `playerStats.maxHealth.enabled` — `true` → **`false`** (weight left at `0.07142857`)
- `mobStats.maxHealth.enabled` — `true` → **`false`** (weight left at `0.25`)

Reason: HP should not inflate Battle Power on either side. A rule with
`"enabled": false` contributes exactly 0 to `totalStats` (verified in
`CustomBattlePowerConfig.weightedValue`), so the weight values are kept as
inactive records of the previous tuning rather than deleted.

Both sides are affected, so relative BP between a player and a mob stays broadly
comparable, but absolute BP numbers drop. The drop is proportionally larger on
mobs, where health was a big share of weighted `totalStats`. Mob BP also feeds
ki-sense display, Speed Dodge, strike clashes and Noea NPC stat scaling, so those
should be retested.

---

## 12. Base combat ratio — STR/PWR up, DEF down

Files:

- `config/dragonminez/races/<race>/stats.json` (all 7 races)
- `config/dragonminez/classes/<class>.json` (all 12 classes; added to this repo
  in this pass)

Changed keys in every file:

- `statScaling.STR_scaling` — × **1.25**
- `statScaling.PWR_scaling` — × **1.25**
- `statScaling.DEF_scaling` — × **0.65**
- `statScaling.DEF_scaling_max` — set equal to the new `DEF_scaling` (keeps the
  flattened/linear curve)

Race layer:

| Race | STR_scaling | PWR_scaling | DEF_scaling = DEF_scaling_max |
|---|---:|---:|---:|
| Saiyan | 0.65 → **0.8125** | 0.6 → **0.75** | 0.6 → **0.39** |
| Namekian | 0.7 → **0.875** | 0.5 → **0.625** | 0.9 → **0.585** |
| Human | 0.5 → **0.625** | 0.75 → **0.9375** | 0.5 → **0.325** |
| Majin | 0.65 → **0.8125** | 0.6 → **0.75** | 0.9 → **0.585** |
| Glind | 0.35 → **0.4375** | 0.95 → **1.1875** | 0.55 → **0.3575** |
| Bio Android | 0.65 → **0.8125** | 0.75 → **0.9375** | 0.7 → **0.455** |
| Frost Demon | 0.2 → **0.25** | 0.95 → **1.1875** | 0.55 → **0.3575** |

Class layer:

| Class | STR_scaling | PWR_scaling | DEF_scaling = DEF_scaling_max |
|---|---:|---:|---:|
| Berserker | 0.85 → **1.0625** | 0.3 → **0.375** | 0.7 → **0.455** |
| Cleric | 0.3 → **0.375** | 0.9 → **1.125** | 0.6 → **0.39** |
| Duelist | 0.65 → **0.8125** | 0.75 → **0.9375** | 0.6 → **0.39** |
| Ki Assassin | 0.15 → **0.1875** | 0.95 → **1.1875** | 0.4 → **0.26** |
| Martial Artist | 0.85 → **1.0625** | 0.95 → **1.1875** | 0.7 → **0.455** |
| Paladin | 0.85 → **1.0625** | 0.75 → **0.9375** | 0.85 → **0.5525** |
| Potentialist | 0.55 → **0.6875** | 0.65 → **0.8125** | 0.6 → **0.39** |
| Speedster | 0.65 → **0.8125** | 0.65 → **0.8125** | 0.5 → **0.325** |
| Spiritualist | 0.3 → **0.375** | 0.95 → **1.1875** | 0.55 → **0.3575** |
| Tank | 0.65 → **0.8125** | 0.6 → **0.75** | 0.9 → **0.585** |
| Unversed | 0.85 → **1.0625** | 0.875 → **1.09375** | 0.2 → **0.13** |
| Warrior | 0.85 → **1.0625** | 0.45 → **0.5625** | 0.5 → **0.325** |

Reason: at matched BP the absolute flat-defense layer absorbed roughly 70% of every
hit on both sides (`flat = min(defense, incoming × 0.8)`), and the log curve plus
adaptive layer removed another ~30% of the remainder. Base-vs-base fights therefore
ran ~18–21 hits each way. Raising STR/PWR and lowering DEF changes the
damage-to-defense ratio while keeping flat negation intact: an over-defended target
can still reduce a hit to zero, it just needs more RES to do so. Big form hits still
bypass the flat layer, so transformations keep their one-shot feel.

Predicted at the Raditz test (Saiyan Warrior, ~167 per stat):

| Direction | Before | After |
|---|---:|---:|
| you → Raditz | ~65/hit, ~18 hits | ~110/hit, ~10 hits |
| Raditz → you | ~57/hit, ~21 hits | ~106/hit, ~12 hits |
| SSJ1 → Raditz | ~990/hit | ~1,306/hit (still one-shots 1,140 HP) |

Side effects: the player takes ~1.8× more damage from non-player sources;
player BP rises by roughly 15% before §11's HP-weight removal is considered;
forms are slightly more offense-heavy because their DEF multiplier now applies to
the lower base. `SKP_scaling`, `VIT_scaling`, `ENE_scaling` and `STM_scaling` are
unchanged.

---

## Validation

```bash
find config -name '*.json' -print0 | xargs -0 -n1 jq empty
```

Full game restart required for these changes; `/reload` is not enough.
