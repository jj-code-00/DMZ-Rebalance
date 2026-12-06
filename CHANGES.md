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

Source: `mods/dmzlockonparty/` (client-only Forge 1.20.1 mixin addon, v1.0.1)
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

### v1.0.1 — crash fix (party boss fight)

File: `src/main/java/com/example/dmzlockonparty/mixin/SparkingLockOnPartyMixin.java`

- `@Inject(method = "rank", at = @At("RETURN"), require = 1)` →
  **`@Inject(..., require = 1, cancellable = true)`**

Reason: the handler calls `cir.setReturnValue(filtered)`, but the injection was
registered non-cancellable. Mixin's `CallbackInfoReturnable.setReturnValue` calls
`cancel()`, which throws
`CancellationException: The call rank is not cancellable` (mixin 0.8.5,
`CallbackInfo.java:101`). The branch is only taken when the filter actually drops a
party member — party PvP off, teammate inside the lock-on cone, ki sense active — so
solo lock-on never hit it. First partied boss fight crashed the client on the lock-on
key.

No logic change: the filtered list and the party/PvP checks are unchanged. The
annotation now merely permits the callback to replace `rank()`'s return value.

Built jar: `build/libs/dmzlockonparty-1.0.1.jar` (JDK 17).
The instance currently has `dmzlockonparty-1.0.1.jar` installed; the 1.0.0 jar was
moved to `/tmp/opencode/balance-backups/20261204-222055/`. Full restart required.

Retest: in a party with party PvP **off**, lock onto a boss with the teammate inside
the cone and Alt+Z cycle — the teammate should be skipped and the client must not
crash. Then enable party PvP and confirm teammates become lockable again.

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

## 13. Forms — exact scalar, mastery, drains

Files: `config/dragonminez/races/*/forms/*.json` and
`config/dragonminez/forms/{friezabiodata,frostgodforms,piccolobiodata}.json`
(main forms only; 36 files).

Rule applied to every main form entry:

```
F = max(strMultiplier, skpMultiplier, pwrMultiplier, defMultiplier)
vitMultiplier = F
defMultiplier = F
```

Excluded: stack forms (`godkienhancement`, `kaioken`, `mimicry`, `overclock`,
`ultimate`, `ultraego`, `ultrainstinct`), `godritual`, and the generated
`majinabsorption` file.

Mastery: `maxStatsMultiplier` by tier — <6×: **1.10**, 6–9.99×: **1.15**,
10–19.99×: **1.20**, ≥20×: **1.25**.

Drains: `energyDrain` replaced by a monotonic tier ladder:

| F | energyDrain |
|---:|---:|
| ≤ 3.2 | 0.04 |
| 3.2–4.5 | 0.06 |
| 4.5–6.0 | 0.10 |
| 6.0–8.5 | 0.20 |
| 8.5–11.5 | 0.30 |
| 11.5–15.6 | 0.45 |
| 15.6–18.5 | 0.55 |
| 18.5–21.5 | 0.65 |
| 21.5–24.5 | 0.75 |
| 24.5–27 | 0.90 |
| 27–32 | 1.10 |

Examples: SSJ1 VIT/DEF `1.0/5.7 → 5.7/5.7`, drain `0.041 → 0.10`, maxS `1.1`;
Blue `1.0/20.44 → 21.03/21.03`, drain `0.646 → 0.65`, maxS `1.0 → 1.25`;
Frost Metal Core `1.0/18.9, drain −0.1 → 23.1/23.1, drain 0.75`.

Why: a form at F now has F× HP and F× DEF, matching a base character with F×
stats (“the BP you hit with a form gives the survivability of base at that
power”). The 80% flat-absorb cap means DEF above `0.8 × incoming / base_flatDef`
is mostly wasted; at the 35k cap the threshold is ~**42.3×**
(`0.8 × 1,323,067 / (0.715 × 35,000)`), above the top form’s 32.94×, so no shift
is needed yet. If the cap is raised, shift the excess:
`DEF = G*`, `VIT = F × (1 + 0.05 ln(F/G*))`.

Sparking migration: changing `energyDrain` and `maxStatsMultiplier` changes two of
the six profile fields, so every touched form is classified `EDITED` and will not
be re-written on restart.

Side effect: the form DEF multiplier still feeds `formMitigation.json`, which adds
a post-mitigation divisor on top of the base-equivalent survivability. At Blue
F=21.03 the divisor is ~2.0 at full mastery/ki; if forms feel too tanky in testing,
the follow-up is to disable or reduce `formDivisorMulti` (0.05).

---

## 14. Level cap 35k + prestige loop

File: `config/dmzrevamp/LevelingRevamp.json`

- `levelsAndAttributes.maxLevel`: 1,000,000 → **35,000**
- `Prestige.statPercentageConvertOnPrestige`: 0.7 → **0.25**
- `Prestige.storyDifficultyIncreasePerPrestige`: 0.25 → **0.5**
- `Prestige.storyRewardBonusPerPrestige`: 0.5 → **0.25**

`levelUpPerPoints` stays 6, `maxAttribute` stays −1. Total assignable stats
become **209,994** (~35k per stat balanced). The level-at-total-stats mapping is
unchanged (`level ≈ total/6`), so quest level gates do not move; only the
ceiling drops.

Why: the authored content spans ~95k HP (Gomah story) through ~3.2M (Omega
Shenron) to ~4.9M (Jiren FP / Broly LSSJ) and ~10M (Gogeta SSJ4 sparring). With
the form scalar, a 35k/stat cap makes Blue the entry form for Jiren:

| Form | HP | Melee | Hits to kill Jiren FP | Hits to die |
|---|---:|---:|---:|---:|
| Base | 257k | 66k | 777 | 0.3 |
| SSJ1 | 1.47M | 374k | 136 | 2.2 |
| God | 4.91M | 1.25M | 17 | 12 |
| Blue | 5.41M | 1.38M | 14 | 14 |
| Blue (full mastery) | 6.76M | 1.73M | 9 | 21 |

(Jiren FP: 4,715,262 HP / 1,323,067 melee / 660,468 defense; no
`formMitigation` divisor.)

Prestige: keeping 25% of stats plus +100% TP and +100% mastery per prestige makes
the next run faster, while story difficulty (+50%/prestige) now outpaces story
rewards (+25%/prestige) so repeat runs do not get easier. Forms and quests still
reset (`keepFormsOnPrestige=false`, `resetQuestsOnPrestige=true`).

---

## 15. Form drain redesign + class ki-regen compression

Supersedes §13's drain ladder and `maxCostMultiplier`.

### 15.1 Protect form edits

`config/dmzsparking/common.toml`:
- `[overhaul] applyFormProfile`: true → **false**

The live forms were rewritten at 10:44 (VIT back to 1.0, drain 0.041). Turning
migration off keeps the hand-edited forms sticky. §13's scalar/mastery was then
re-applied to the live files.

### 15.2 Class ki regen compressed

Files: `config/dragonminez/classes/<class>.json` → `ep5EneScaling`

| Class | Old | New |
|---|---:|---:|
| Berserker | −0.075 | −0.0395 |
| Warrior | −0.035 | −0.0262 |
| Tank | −0.015 | −0.0134 |
| Paladin | −0.035 | −0.0160 |
| Speedster | −0.030 | −0.0160 |
| Duelist | −0.025 | +0.0105 |
| Potentialist | 0.0 | −0.0118 |
| Unversed | −0.015 | −0.0003 |
| Ki Assassin | 0.040 | +0.0190 |
| Spiritualist | 0.085 | +0.0233 |
| Cleric | 0.125 | +0.0233 |
| Martial Artist | 0.125 | +0.0006 |

At 35k ENE the class break-even drain now spans ~0.60–1.24 instead of
~0.20–3.07.

### 15.3 Drains raised, mastery discount deepened

Forms: `energyDrain` replaced by:

| F | energyDrain |
|---:|---:|
| ≤ 3.2 | 0.9 |
| 3.2–4.5 | 1.0 |
| 4.5–6.0 | 1.2 |
| 6.0–8.5 | 1.5 |
| 8.5–11.5 | 1.7 |
| 11.5–15.6 | 1.9 |
| 15.6–18.5 | 2.1 |
| 18.5–21.5 | 2.4 |
| 21.5–24.5 | 2.6 |
| 24.5–27 | 2.8 |
| 27–32 | 3.0 |

- `maxCostMultiplier`: 0.75/0.622 → **0.40** on all main forms
- `config/dragonminez/combat.json → baselineFormDrain`: 80 → **20**

Why: the flat `80 × drain` term made low-level forms drop in seconds once drains
were raised. At 20 the upkeep is mostly `maxKi × drain × 0.0075`, so the drain is
roughly a constant percentage of the pool at every level, and mastery (0.40) is
the sustain lever.

At 35k:

| | Saiyan Warrior 0M / mastered | Martial Artist 0M / mastered |
|---|---|---|
| SSJ1 | −219 / +202 ki/s | −61 / +378 |
| SSJ3 | −628 / +38 | −489 / +207 |
| Blue | −920 / −79 | −794 / +85 |
| Top | −1271 / −219 | −1160 / −61 |

So early forms visibly drain before mastery; full mastery makes SSJ1–SSJ3
comfortable, and Blue/top still require ki investment on martial classes.

### 15.4 Re-applied form scalar

The 36 main form files were re-written with §13's `F = max(str, skp, pwr, def)`;
`vitMultiplier = defMultiplier = F`, `maxStatsMultiplier` 1.10–1.25, plus the new
drain/maxCost values above. Stack forms and `godritual`/`majinabsorption` are
untouched.

---

## 16. Early-form pacing — marginal Classic/Saiyan/Frieza forms

Files:
- `config/dragonminez/races/bioandroid/forms/bioevolution.json`
- `config/dragonminez/races/frostdemon/forms/evolutionforms.json`
- `config/dragonminez/races/glind/forms/superforms.json`
- `config/dragonminez/races/human/forms/superforms.json`
- `config/dragonminez/races/majin/forms/pureforms.json`

Several races had a first/second form during Classic/Saiyan/Frieza that already
matched a Saiyan tier arriving much later. Those forms were reduced to a marginal
step; all four offensive multipliers were set to the target, and the derived
VIT/DEF/drain/mastery follow the §13/§15 rules.

| Saga | Race / form | Old | New |
|---|---|---:|---:|
| Classic 46 | Bio Android `semiperfect` | 5.7 | **2.0** |
| Classic 46 | Frost Demon `second` | 3.2 | **2.0** |
| Classic 46 | Glind `buffed` | 4.3 | **2.0** |
| Classic 46 | Human `buffed` | 4.8 | **2.0** |
| Classic 46 | Majin `evil` | 5.4/6.0 | **2.0** |
| Saiyan 12 | Frost Demon `third` | 4.3 | **2.5** |
| Saiyan 12 | Glind `outofcontrol` | 5.7 | **2.5** |
| Saiyan 12 | Human `fullpower` | 6.5 | **2.5** |
| Frieza 5 | Bio Android `perfect` | 7.7 | **3.5** |
| Frieza 5 | Majin `super` | 7.3/8.1 | **3.5** |
| Frieza 10 | Frost Demon `final` | 5.1/6.3 | **4.0** |
| Frieza 10 | Glind `super` | 7.7 | **4.0** |
| Frieza 10 | Human `overdrive` | 11.6 | **4.5** |

The resulting curve is 2.0× (Classic) → 2.5× (Saiyan) → 3.5–4.5× (early
Frieza) → 5.7× SSJ1 (Frieza 13) → 7.7× (Android) → 13.7× (Buu 1) → 18.4×
(Buu 35). Late-game forms were already aligned and are untouched. Form prices were
left unchanged; only power was retuned.

---

## 17. Majin Shape-Up — Classic-tier retune

File: `config/dragonminez/races/majin/forms/shapeup.json`

Shape-Up is a free Majin breakthrough at `classic_saga:46` (`shapeUpEarned`, not
sold). It was still at 5.9× — equal to SSJ1 (Frieza 13) and 3× the retuned
`evil` 2.0 at the same gate.

Changed:

- `strMultiplier` / `skpMultiplier` / `pwrMultiplier`: 5.08/5.9/5.25 → **2.0**
- `defMultiplier`: 5.9 → **1.6**
- `vitMultiplier`: 5.9 → **1.6**
- `energyDrain`: 1.2 → **0.9**
- `maxStatsMultiplier`: **1.10**
- `maxCostMultiplier`: **0.40**

Kept: `speedMultiplier 1.3`, `attackSpeed 1.2`, `staminaDrainMultiplier 1.15`,
`stackDrainMultiplier 2.0`. That preserves the “quickest Majin form, light on
defence” identity: same damage as the retuned `evil`, faster, and squishier.

---

## 18. Auto-grant retunes — Overclock and Legendaryforms

### Overclock (Human Android)

File: `config/dragonminez/forms/overclock.json`

Earned automatically at `androidforms >= 1` and `superandroid` mastery 25, which
Human reaches at Frieza 13. It was a 3.43/3.66/2.47 stack with **0 drain** — roughly
an SSJ3-level jump before SSJ2.

- `strMultiplier` / `skpMultiplier`: 3.43 → **2.0**
- `pwrMultiplier`: 3.66 → **2.2**
- `defMultiplier`: 2.4745 → **1.5**
- `vitMultiplier`: **1.0** (stack form; no HP)
- `energyDrain`: 0.0 → **0.9**
- `maxStatsMultiplier`: **1.10**
- `maxCostMultiplier`: **0.40**

`stackOnMastery` stays 25. It remains an Android overdrive, but a marginal stack
instead of a free tier jump.

### Legendaryforms (Saiyan)

File: `config/dragonminez/races/saiyan/forms/legendaryforms.json`

Granted automatically by movies quests 30 / 34 / 40. Level 2 was above SSJ3 at a
358k-HP boss; level 3 was above SSJ4 at Buu-tier content.

| Form | Reward gate | Old | New | Drain / maxS |
|---|---|---:|---:|---|
| `ikari` | movies 30 | 7.7 | **6.5** | 1.5 / 1.15 |
| `ssjhybrid` | movies 34 | 15.1 | **8.5** | 1.5 / 1.15 |
| `ssjfullpower` | movies 40 | 21.0 | **14.0** | 1.9 / 1.20 |

VIT/DEF follow `VIT = DEF = F`; `maxCostMultiplier` is 0.40. The later
`ssjlegendary3` 23.59 and `ssjlegendary4` 27.3 (X-Factor/GT trials) are untouched.

---

## 19. BP-gated threshold — Underdog TP

File: `config/dmzzero/server.toml` → `[growth.underdog]`

- `minRatio`: 1.25 → **2.7**

Why: BP uses exponent 2.425, so `1.25×` BP is only a **1.096×** stat gap. The
underdog bonus therefore fired against enemies barely stronger than the player.
`2.7×` BP corresponds to **1.5×** stats, which is a real underdog fight. The
existing curve above the threshold is unchanged (`perRatio 0.5`, `maxBonus 2.0`):
+85% TP at 1.5× stats, capped at +200% at 2× stats.

Deliberately left unchanged:

- `combat.json` speed-dodge BP ratios (`2.0 / 1.0 / 10.0`). Those are already
  BP-ratio-based and produce sensible stat gaps: 2.0× BP ≈ 1.33× stats to start
  dodging, 10× BP ≈ 2.58× stats for full progress. Scaling by the exponent would
  make dodge nearly impossible.
- `fighters.toml → livingWorld.mentors.strongerPercent` (200). Mentor checks use
  the living-world fighter power scale (`SparringStats.health` uses exponent
  0.3377), not player BP.
- `fighters.toml → livingWorld.life.kiSenseShare` (50). It compares NPC power to
  player BP on a separate scale; not a pure BP-ratio threshold.

---

## 20. Stack-form HP normalization + formMitigation softening

Files:

- `config/dragonminez/forms/friezabiodata.json`
- `config/dragonminez/forms/piccolobiodata.json`
- `config/dragonminez/forms/frostgodforms.json`
- `config/dmzrevamp/formMitigation.json`

These three groups are routed as **stack skills** (`skills.json → stackSkills`), but
§13 gave them main-form treatment. Their VIT multiplier stacked a second full HP form
on top of the main form (Bio `perfectblue` × `friezabiodata.black` = 121× HP; Frost
`fifth` × `frostgodforms.black` = 84× HP). Set `vitMultiplier = 1.0`; their
STR/SKP/PWR/DEF identity and drains are unchanged.

| Group | Form | vitMultiplier |
|---|---|---:|
| friezabiodata | goldenbioandroid | 3.78 → **1.0** |
| friezabiodata | blackbioandroid | 5.15 → **1.0** |
| piccolobiodata | orangebioandroid | 4.09 → **1.0** |
| piccolobiodata | orangegiantbioandroid | 4.77 → **1.0** |
| frostgodforms | golden | 4.42 → **1.0** |
| frostgodforms | black | 5.55 → **1.0** |

`formMitigation.formReduction.formDivisorMulti`: **0.05 → 0.015**.

Forms now scale HP and DEF directly (`vitMultiplier = defMultiplier = F`), so the old
divisor double-counted. At Blue full mastery/ki the divisor drops from ~2.26× to
~1.38×; the `FormReductionCap` 0.7 cap is unchanged.

Why: remove the free second HP layer from the Bio/Frost stacks and stop form DEF from
being counted both as raw DEF and as a post-mitigation divisor.

Retest: Bio Android `perfectblue` + `friezabiodata.black`, Frost `fifth` +
`frostgodforms.black`, and a Saiyan Blue fight. Stack drains and world bosses are
deliberately unchanged in this pass.

---

## 21. Stack-form drains and Kaioken health

Files:

- `config/dragonminez/forms/kaioken.json`
- `config/dragonminez/forms/ultrainstinct.json`
- `config/dragonminez/forms/ultraego.json`
- `config/dragonminez/forms/godkienhancement.json`
- `config/dragonminez/forms/mimicry.json`
- `config/dragonminez/forms/ultimate.json`

Stack forms were not free in ki — `stackDrainMultiplier` already multiplies the main
form's upkeep — but the cheap ones paid almost nothing for their power. Kaioken x20
added ~18 ki/s at full mastery for a 3.9× multiplier; UI mastered added ~153 ki/s for
5.55× plus dodge. This pass makes their cost proportional.

`energyDrain` and `maxCostMultiplier`:

| Form | energyDrain | maxCostMultiplier |
|---|---:|---:|
| Kaioken x2 / x3 / x4 / x10 / x20 | 0 → **0.20 / 0.30 / 0.40 / 0.70 / 1.00** | 0.75 → **0.40** |
| UI sign / mastered | 0.145 / 0.165 → **0.50 / 0.80** | 0.615 / 0.679 → **0.40** |
| UE sign / mastered | 0.145 / 0.165 → **0.50 / 0.80** | 0.627 / 0.698 → **0.40** |
| God Ki (all five) | 0 → **0.05** | 1.0 → **0.40** |
| Mimicry | 0 → **0.70** | 0.75 → **0.40** |
| Ultimate | 0 → **0.15** | 0.5 → **0.40** (inert: `maxMastery 0`) |

Kaioken `healthDrain`:

| Form | healthDrain |
|---|---:|
| x2 / x3 / x4 / x10 / x20 | 0.033 / 0.072 / 0.128 / 0.165 / 0.248 → **0.10 / 0.20 / 0.35 / 0.60 / 1.00** |

At 35k Saiyan Warrior (`maxKi 75,250`, regen ~482 ki/s), the expected deficit at full
mastery is: Kaioken x20 ~339/s (3.7 min), UI mastered ~371/s (3.4 min), Mimicry
~315/s (4.0 min), Ultimate ~188/s (6.7 min), God Ki ~117/s (10.7 min), versus Blue
alone ~79/s (16 min). At 0 mastery the same combos drain in ~45–75 s.

Biodata/frostgod stack groups already paid 1.0/1.2 drain and are unchanged;
`overclock` is already 0.9/0.40 and is unchanged. `maxStatsMultiplier` is left at 1.0
on stack forms, so mastery is still a cost discount only.

Retest: Blue + Kaioken x20, Blue + UI mastered, Majin + Mimicry, Ultimate, God Ki on
a mortal form. Uptime is class-dependent: Spiritualist/Cleric regenerate roughly twice
the ki of Berserker at the same ENE.

---

## 22. World bosses — saga-appropriate ×8 HP / ×1.5 damage

Files:

- `config/dmzrevamp/worldbosses/{turles,metal_cooler_core,janemba,tamagami_1,tamagami_2,tamagami_3,gomah}.json`
- `config/dragonminez/general-server.json`

The live world bosses were 1:1 copies of their regular saga quest bosses. `WorldBossEntity`
defines a world boss as `bossHealth(sagaNormal) = sagaNormal × HARD.hp (2.0) × 4.0` and
`bossDamage(sagaNormal) = sagaNormal × HARD.damage (1.5)`; the Overhaul config defaults
overrode that with the raw quest stats. Re-applied the code formula to each boss's current
regular version (live quests in `saves/Balance Testing/dragonminez/quests/`).

Rule: **HP ×8, MeleeDamage ×1.5, KiDamage ×1.5**; Defense and MovementSpeed unchanged.

| Boss / phase | HP old → new | Melee old → new | Ki old → new |
|---|---|---|---|
| Turles | 7,560 → **60,480** | 2,760 → **4,140** | 3,790 → **5,685** |
| Metal Cooler Core | 258,000 → **2,064,000** | 22,900 → **34,350** | 80,300 → **120,450** |
| Janemba base | 1,350,000 → **10,800,000** | 135,000 → **202,500** | 337,000 → **505,500** |
| Janemba transformed | 1,320,000 → **10,560,000** | 424,000 → **636,000** | 658,000 → **987,000** |
| Tamagami 3 base | 321,000 → **2,568,000** | 120,000 → **180,000** | 110,000 → **165,000** |
| Tamagami 3 powered | 355,000 → **2,840,000** | 151,000 → **226,500** | 138,000 → **207,000** |
| Tamagami 2 base | 424,000 → **3,392,000** | 149,000 → **223,500** | 124,000 → **186,000** |
| Tamagami 2 powered | 440,000 → **3,520,000** | 176,000 → **264,000** | 146,000 → **219,000** |
| Tamagami 1 base | 518,000 → **4,144,000** | 200,000 → **300,000** | 133,000 → **199,500** |
| Tamagami 1 powered | 545,000 → **4,360,000** | 220,000 → **330,000** | 146,000 → **219,000** |
| Gomah | 1,470,000 → **11,760,000** | 292,000 → **438,000** | 495,000 → **742,500** |

Party scaling (Option A — stop the double application):

- `general-server.json → worldBoss.healthPerExtraMember`: 0.5 → **0.0**
- `general-server.json → worldBoss.damagePerExtraMember`: 0.25 → **0.0**
- All seven world boss files: `DamageIncreasePerPlayer` 0.2 → **0.4**;
  `DefenseIncreasePerPlayer` 0.2 → **0.0**. `HpIncreasePerPlayer` stays 1.0.

At 4 players the effective scaling is now HP ×4 / damage ×2.2, instead of the accidental
×10 HP / ×2.8 damage from DMZ native and Overhaul stacking.

Minions: `MinionsStatShare` janemba 0.1 → **0.03**, metal_cooler_core 0.1 → **0.02**.
The share is applied to the boss's current HP, so 0.1 would have given Janemba's
`MiniJanemba` ~1.08M HP solo. Other bosses have no minions and are unchanged.

Retest one boss per tier against its regular quest version: Turles (Movies 10), Metal
Cooler (Movies 19), Tamagami 3/2/1 (Daima 7/10/13), Gomah (Daima 17), Janemba base and
transformed (Movies 36/37), solo and 2–4 players. Existing awakened bosses keep their old
stats until reset/restart/kill.

---

## 23. Defense / speed curve reference aligned to the 35k cap

File: `config/dmzrevamp-common.toml` → `[combat]`

- `statRefForDefenseAndCooldowCurves`: **500000.0 → 35000.0**

The key is the stat value where the logarithmic defense/speed curve reaches 50% of its
configured cap. It was still set for the old 1,000,000 level cap; with the cap at 35,000
a maxed balanced stat only reached ~40% of the cap.

At 35,000 the curve now reaches 50% of its cap. The same reference feeds player defense,
mob defense, speed cooldown, cast time, ki attack speed and strike rush speed, so this is
a two-sided change:

| Stat | Old reduction | New reduction |
|---|---:|---:|
| Player DEF 10k | 30.9% | 38.7% |
| Player DEF 35k | 35.1% | 44.0% |
| Blue form DEF (~658k) | 44.9% | 56.4% |
| Speed cooldown / attack speed at 35k | 29.9% | 37.5% |
| Gomah DEF 310k | 42.4% | 53.2% |

`vitCurveKnee` / `defCurveKnee` are left at 100,000: the VIT/DEF `*_scaling_max` curves are
flattened to their base scaling, so the knees are inert.

Retest: one equal-power fight (player damage taken and time-to-kill), a Blue-form fight,
and one world boss. Watch for both sides becoming tankier at once.

## 24. Difficulty presets — damage-weighted; quest party scaling eased

Files:

- `config/dragonminez/general-server.json` (`gameplay`)
- `config/dmzrevamp/extraDifficulties.json`

Difficulty presets:

| Preset | HP mult | Damage mult | Damage / HP |
|---|---:|---:|---:|
| Easy | 0.75 (unchanged) | 0.50 (unchanged) | 0.67 |
| Normal | 1.00 | 1.00 | 1.00 |
| Hard | 2.00 -> **1.50** | 1.50 -> **2.50** | 1.67 |
| Nightmare | 2.50 -> **2.00** | 1.75 -> **4.00** | 2.00 |
| You Must Die | 10.00 -> **4.00** | 6.50 -> **8.00** | 2.00 |

Reason: the presets were HP-heavy in practice (damage/HP ~= 0.65-0.75 on every
tier), so a higher difficulty added clear time rather than threat. After the
x3.5 player-HP pass, `hard` at x1.5 damage was also less lethal relative to the
player's pool than before the pass. Damage now rises faster than HP: against
the pack's ~10-hits-to-die normal reference, Hard is ~4 hits, Nightmare ~2.5,
You Must Die ~1.25, while TTK is 1.5x / 2.0x / 4.0x normal instead of 10x.

TP and quest-reward multipliers now follow the difficulty ladder:

| Preset | TP | Quest reward |
|---|---:|---:|
| Easy | 1.25 (unchanged) | 1.00 (unchanged) |
| Normal | 1.00 | 1.00 |
| Hard | 1.25 -> **1.50** | 1.25 -> **1.50** |
| Nightmare | 1.20 -> **1.75** | 1.35 -> **1.75** |
| You Must Die | 1.30 -> **2.00** | 1.50 -> **2.00** |

Nightmare previously had a *lower* TP multiplier than Hard (1.20 vs 1.25),
which made the harder tier strictly worse to run. TP per kill already scales
with enemy max HP, and TTK scales with the same HP multiplier, so TP/second is
approximately the preset's TP multiplier at constant DPS. The ladder is
therefore 1.0 / 1.5 / 1.75 / 2.0 from Normal to You Must Die. Easy keeps its
1.25 TP / 1.0 quest reward as a casual-play bonus.

Quest / saga party scaling (`general-server.json -> gameplay`):

- `enemyHealthPerPartyPlayer`: **1.5 -> 1.75**
- `enemyDamagePerPartyPlayer`: **0 -> 1.0**

`Quest.enemyPartyMultiplier` is `1 + (n-1) x (value-1)`, so 1.75 gives
**x1.75 HP at 2p and x3.25 at 4p**. The getter
`GeneralServerConfig.getEnemyDamagePerPartyPlayer()` clamps to `>=1.0`, so the
old `0` was effectively `1.0`; setting `1.0` explicitly keeps damage unscaled.
Because party DPS scales ~xn, TTK becomes x0.875 at 2p and x0.812 at 4p, and
each player takes ~12.5% / 18.8% less total damage than solo. Grouping is now
slightly easier per player (the intent), but not as free as the old x1.5 HP
(x25% / x37.5% easier).

Scope: these two keys only affect quest/saga entities (`Quest.enemyPartyMultiplier`),
not open-world mobs or world bosses. World-boss party scaling and the quest
objective-count multiplier are section 25.

Retest: one equal-power quest mob and one saga boss on Normal vs Hard, solo and
2/4 players; record hits-to-die and time-to-kill. Then one Nightmare and one
You Must Die run if those tiers are in use.

## 25. Party scaling follow-up — world bosses and quest kill counts

Supersedes the world-boss party values in section 22 and the objective-count
part of section 24.

Files:

- `config/dmzrevamp/worldbosses/{turles,metal_cooler_core,janemba,tamagami_1,tamagami_2,tamagami_3,gomah}.json`
- `config/dragonminez/general-server.json` (`gameplay`)

Changed:

| File | Key | Old | New |
|---|---|---:|---:|
| all 7 boss files | `HpIncreasePerPlayer` | 1.0 | **0.75** |
| all 7 boss files | `DamageIncreasePerPlayer` | 0.4 | **0.0** |
| general-server | `defaultQuestPartyMultiplier` | 1.45 | **1.25** |

World bosses now follow the same per-player curve as quest/saga enemies in
section 24:

| Party | Boss HP | Boss damage | TTK | Per-player damage |
|---|---:|---:|---:|---:|
| 1 | x1.00 | x1.00 | 1.00x | baseline |
| 2 | x1.75 | x1.00 | 0.875x | 12.5% less |
| 4 | x3.25 | x1.00 | 0.812x | 18.8% less |

`DefenseIncreasePerPlayer` stays 0.0 and `worldBoss.healthPerExtraMember` /
`damagePerExtraMember` stay 0.0. The absolute boss stats from section 22 are
unchanged; only the per-player multiplier moves.

`defaultQuestPartyMultiplier` scales objective counts, not enemy stats: item
objectives use `multiplier^(n-1)`, kill objectives use
`multiplier^((n-1) x 0.75)`. At 4 players a kill objective drops from
`1.45^2.25 = 2.31x` to `1.25^2.25 = 1.65x`; at 2 players from `1.32x` to
`1.18x`. Grouping still asks for more kills, just not nearly as many.

Note: section 22's absolute boss stats were derived from the old `HARD` values
(2.0 / 1.5); those JSON overrides are unchanged, but future boss derivations
should use the new `HARD` (1.5 / 2.5) from section 24.

Retest: one world boss solo vs 2/4 players, and one kill-count quest with
2/4 players. Confirm the boss is shorter per player without becoming a
punching bag, and that the quest kill count is not inflated.

---

## 26. Prestige — New Game+ (config-only)

File: `config/dmzrevamp/LevelingRevamp.json` → `Prestige`

| Key | Old | New |
|---|---:|---:|
| `statPercentageConvertOnPrestige` | 0.25 | **0.50** |
| `keepFormsOnPrestige` | false | **true** |
| `storyDifficultyIncreasePerPrestige` | 0.50 | **0.10** |
| `TPBonusPerPrestige` | 1.00 | **0.50** |
| `masteryBonusPerPrestige` | 1.00 | **0.50** |
| `scaleBonusPerPrestige` | 0.10 | **0.00** |
| `storyRewardBonusPerPrestige` | 0.25 | 0.25 (unchanged) |
| `bonusesLostOnPrestige` | true | true (unchanged) |
| `resetQuestsOnPrestige` | true | true (unchanged) |

Why:

- **Retention.** The stat economy is superlinear (`requiredXp = 70 + 2·stat +
  stat^1.44`, stat purchase ~`total^0.7`). Starting from 25% of the cap saves only
  ~8.5% of the TP needed to refill; 50% saves ~29.5%. The old 25% was almost
  cosmetic, while the form wipe was the real reset.
- **Forms kept.** `clearForms` was zeroing every form/stack skill level and all
  mastery, i.e. the main power scalar. With `keepFormsOnPrestige = true` the loop
  becomes a stat/quest reset instead of a full form rebuild. `keepSkillsOnPrestige`
  was already true for non-form skills.
- **Difficulty.** `storyDifficultyIncreasePerPrestige = 0.5` plus the fixed 35k cap
  creates a wall: the player's maximum power never rises. At 5 prestiges the old
  value made the story ×3.5; 0.10 makes it ×1.5, a fair replay instead of a brick.
- **Economy.** TP and mastery gains are +50%/prestige instead of +100%. This still
  makes each cycle ~1.5–3.5× faster than the first run without making the economy
  trivial. Story rewards keep +25%/prestige and are also multiplied by the TP
  bonus (`TPSRewardPrestigeMixin`), so actual TPS rewards scale faster than the
  story-difficulty multiplier.
- **Dead knob.** `scaleBonusPerPrestige` was only read by `FusionRevampLogic` and
  the character-screen tooltip; it never affected normal stats. Set to 0 so the
  tooltip shows ×1.0 instead of advertising a bonus that only applied to fusion.

Expected loop at 50% retention and forms kept (TP refill excludes the form re-buy
because forms are retained):

| Count | Stats kept | Story difficulty | Approx. TP refill vs first run |
|---:|---:|---:|---:|
| 0 | — | ×1.00 | 1.00 |
| 1 | 50% | ×1.10 | ~0.47 |
| 2 | 50% | ×1.20 | ~0.35 |
| 3 | 50% | ×1.30 | ~0.28 |
| 5 | 50% | ×1.50 | ~0.20 |

Notes:

- `bonusesLostOnPrestige = true` is unchanged because `PrestigeService` resets
  Zenkai, absorption and assimilation unconditionally; setting it false would not
  preserve them without a code change.
- Players who already prestiged under the old rules have already lost their form
  levels and mastery; they will need one rebuild, but future prestiges keep them.
- `LevelingRevamp.json` is self-rewriting on load; expect the file to come back
  re-serialized. Re-read the keys after a restart before concluding an edit failed.

Retest: use `/dmzrevamp prestige set <player> 0/1/3/5`, then prestige normally
once. Confirm stats retained = 50%, forms and mastery kept, quests reset, the
prestige saga is replayable at the new difficulty, and TP/mastery gains match
×1.5 at count 1. Full game restart required; `/reload` is not enough.

---

## 27. Per-stat ceiling — maxAttribute 42k

File: `config/dmzrevamp/LevelingRevamp.json`

- `levelsAndAttributes.maxAttribute`: **-1 → 42000**

`maxLevel` stays 35,000 and `levelUpPerPoints` stays 6, so the total assignable
budget is unchanged (~210,000 plus race/class base). `-1` meant “no per-stat
cap”: the only limit was the total, so a 4-stat build could put 52,500 in each
useful stat, which is ~50% above the 35k table that §14/§22/§23/§24 were tuned
on.

42,000 is the natural five-stat ceiling: `5 × 42,000 = 210,000` fills the budget.
It allows one dump stat (PWR for melee, STR for ki; ENE/VIT/RES/SKP cannot be
dumped without losing form sustain, HP, defense or movement) while preventing
4/3/2-stat concentration. A five-stat build is ~+20% versus the 35k table, which
is inside the retest tolerance. Use `35000` instead if zero drift is required.

Cap enforcement (verified in source): Overhaul’s `getMaxAllowedIncreaseForStat`
mixin uses `PrestigeSystem.effectiveMaximumAttribute`, so the cap applies to TP
purchases, capsules, `/dmzstats add|set` increases, Dynamic Growth
(`DynamicGrowthService.processLevelUps` checks `canIncrease`), and quest/prestige
pending points when spent. `/dmzstats set` can still lower a stat directly.

Migration: the cap is prospective, not retroactive. Existing characters keep
stats above it. To bring a test character under the cap, use
`/dmzstats set <stat> 42000` for each over-cap stat (the decrease is applied
directly; the overflow is deleted), then `/dmzpoints add` if you want to refund
the lost points, or start a fresh character / `/dmzstats reset @s 25 true`.
A server-wide automatic clamp would need a small login addon.

Retest: open the character screen, buy/grow a stat to 42k and confirm it stops;
confirm Dynamic Growth discards XP at the cap; run one equal-power quest fight
and one world boss solo with a five-stat build (dump PWR or STR) and compare
hits-to-kill / hits-to-die with §14/§22. If TTK is >20% faster than the table,
drop to 35k.

Note: `LevelingRevamp.json` is self-rewriting on load; re-read `maxAttribute`
after a restart. Full game restart required.

---

## 28. Strike attacks — base table + custom types

Files:

- `config/dragonminez/techniques.json` (`StrikeAttacks`)
- `config/dmzrevamp/customStrikeAttacks.json`

Problem: the config `damageMultiplier` was `1.0` on every strike, so it only
passed through the hardcoded per-strike base in `PredefinedTechniques` (1.25-2.8,
durations 15-201 ticks). That base is not monotonic in cooldown:
`kaioken_attack` (1.75/180) and `wolf_fang` (1.25/140) out-DPS the long
strikes, while `meteor_burst` (2.6/600) is ~43% below the median. The config
layer never corrected it, and damage levels are additive (+0.075/level) and
were effectively uncapped at 100 XP per level, so fast strikes drift further
ahead over time.

Rule applied to the predefined strikes at damage level 0:

```
index_target(cd) = 0.0075 * (1 + 0.10 * clamp((cd - 200) / 400, 0, 1))
target_damage    = index_target(cd) * cd
cfg              = target_damage / hardcoded_base
```

`meteor_burst` cooldown: **600 -> 420** ticks. At 600 the target damage (and
therefore ki cost) would be ~56k, about 75% of a 35k player's ki pool; at 420
it is ~38k (~51%). All 25 strikes also get `xpCostMultiplier`: **1.0 -> 3.0**
(cost becomes `300 + 200 * totalLevels`; level 20 costs 4,300 XP instead of
100).

Resulting table (L0 = damage level 0; `cfg` is the config multiplier on top
of the hardcoded base):

| Strike | CD | Hardcoded base | cfg | L0 damage | L0 index |
|---|---:|---:|---:|---:|---:|
| `wolf_fang` | 140 | 1.25 | 0.84 | 1.05 | 0.00750 |
| `deadly_dance` | 160 | 1.25 | 0.96 | 1.20 | 0.00750 |
| `meteor` | 160 | 1.25 | 0.96 | 1.20 | 0.00750 |
| `kaioken_attack` | 180 | 1.75 | 0.77 | 1.35 | 0.00749 |
| `oozaru_slam` | 180 | 1.50 | 0.90 | 1.35 | 0.00750 |
| `deadly_dance_vegetto` | 200 | 1.50 | 1.00 | 1.50 | 0.00750 |
| `grab` | 210 | 1.60 | 1.00 | 1.60 | 0.00762 |
| `blue_hurricane` | 260 | 1.75 | 1.13 | 1.98 | 0.00761 |
| `gum_punch` | 260 | 1.50 | 1.32 | 1.98 | 0.00762 |
| `oozaru_fist` | 280 | 2.25 | 0.95 | 2.14 | 0.00763 |
| `combo_meteor` | 290 | 2.20 | 1.00 | 2.20 | 0.00759 |
| `super_god_fist` | 300 | 2.00 | 1.15 | 2.30 | 0.00767 |
| `death_chaser` | 320 | 2.40 | 1.03 | 2.47 | 0.00773 |
| `dragon_fist` | 320 | 2.50 | 1.00 | 2.50 | 0.00781 |
| `mystic_ball` | 320 | 2.40 | 1.03 | 2.47 | 0.00773 |
| `shining_sword_attack` | 320 | 2.40 | 1.03 | 2.47 | 0.00773 |
| `perfect_rush` | 330 | 2.50 | 1.00 | 2.50 | 0.00758 |
| `spirit_breaking_cannon` | 330 | 2.20 | 1.16 | 2.55 | 0.00773 |
| `dimensional_punch` | 340 | 2.40 | 1.10 | 2.64 | 0.00776 |
| `beam_sword_slash` | 350 | 2.60 | 1.05 | 2.73 | 0.00780 |
| `spirit_breaker` | 370 | 2.80 | 1.03 | 2.88 | 0.00779 |
| `android_combo` | 380 | 2.40 | 1.24 | 2.98 | 0.00783 |
| `dimensional_sword_attack` | 380 | 2.60 | 1.15 | 2.99 | 0.00787 |
| `darkness_eye_beam` | 410 | 2.60 | 1.24 | 3.22 | 0.00786 |
| `meteor_burst` | 420 | 2.60 | 1.28 | 3.33 | 0.00792 |

Custom strike types (`dmzrevamp/customStrikeAttacks.json`):

| Type | New damage | New CD | Old damage / CD |
|---|---:|---:|---|
| `fast_punch` | 0.9 | 160 | 1.0 / 240 |
| `basic` | 1.0 | 200 | 1.0 / 240 |
| `air` | 1.1 | 220 | 1.0 / 240 |
| `charge` | 1.3 | 260 | 1.0 / 240 |
| `strong_punch` | 1.5 | 300 | 1.0 / 240 |
| `rush` | 1.7 | 360 | 1.0 / 240 |
| `meteor_combination` | 2.0 | 420 | 1.0 / 240 |
| `android_absorption` | 1.0 | 1200 | 1.0 / 1200 |

All eight also get `xpCostMultiplier`: **1.0 -> 3.0**.

Notes:

- The result is deliberately a ~5% band at level 0 (`0.00749-0.00792` damage
  per tick), with a small premium for long cooldowns, not a flat table.
- Damage levels are still unbounded and additive. At level 20 the fast strikes
  drift back ahead (`wolf_fang` 0.0165 vs `meteor_burst` 0.0125) because the
  +0.075 per-level add is flat. A cap or a proportional add is the follow-up
  (section 2 of the strike plan, not implemented here).
- The client tooltip uses `getActualDamageMultiplier()` (adds up to +50% at
  level 20) while the server damage path uses `getDamageMultiplier()` (no +50%),
  so displayed damage is high by up to 50%.
- Ki cost estimates above are at 35k STR. At the 42k per-stat ceiling they are
  ~20% higher.

Retest: at the same level/form/target, use `wolf_fang` (140), `super_god_fist`
(300), `spirit_breaker` (370) and `meteor_burst` (420); record damage per cast,
lock duration, cooldown, ki cost and 60-second DPS. Also test `kaioken_attack`
and `gum_punch` as the biggest nerf/buff. If `meteor_burst` is still too
expensive, lower only its `kiCostMultiplier` to 0.85.

---

## 29. Namekian assimilation + regen

Files:

- `config/dmzrevamp/racials/namekianrevamp.json`
- `config/majinabsorption/race_balance.json` (`namekian` block)

Problem: assimilation reached its permanent cap in ~7 uses. At `statBoostRatio
0.15`, `effectDecayPerUse 0.02`, `maxBonusCurrentStatRatio 1.0` and
`cooldownSeconds 0`, that is ~9 seconds of spamming (25-tick charge) for +100 %
to all seven stats, including VIT and ENE, plus a 35 % max-HP heal per use. It was
the strongest racial in the pack and inflated HP/ki on top of the ×3.5 health
tuning. AP's Namekian regen and rebirth were both off, so the race had no
sustain identity outside the assimilation spike.

Changed (`namekianrevamp.json`):

| Key | Old | New |
|---|---:|---:|
| `cooldownSeconds` | 0 | **90** |
| `statBoostRatio` | 0.15 | **0.10** |
| `healthRegenRatio` | 0.35 | **0.20** |
| `maxBonusCurrentStatRatio` | 1.0 | **0.4** |
| `effectDecayPerUse` | 0.02 | **0.03** |
| `boostedStats` | STR, SKP, STM, DEF, VIT, PWR, ENE | **STR, SKP, STM, DEF, PWR** |

Changed (`race_balance.json` → `namekian`):

| Key | Old | New |
|---|---:|---:|
| `regenEnabled` | false | **true** |
| `namekRegenPerSecond` | 0.015 | **0.003** |
| `namekRegenMaxPerSecond` | 0.05 | **0.008** |

Result: +40 % cap to combat stats in ~6 uses / ~9 minutes (90 s each). No VIT/ENE
inflation, so the ×3.5 HP baseline is preserved. Heal 20 % per use. Out-of-combat
regen is 0.48 %/s after 6 s calm, ramping to 0.8 %/s by ~17 s. `rebirthEnabled`
stays false.

Notes:

- `namekianrevamp.json` is self-rewriting on load; re-read it after a restart.
- Bonus stats are in player NBT; reset racial progress before retesting, or the
  old +100 % stacks will mask the change.
- `maxAssimilationUses 0` now auto-limits to ~33 uses at 3 % decay; the +40 % cap
  is reached well before that.

Retest: reset racial progress, then record uses/time to cap, HP/ki before and
after, regen at 6 s and 15 s out of combat, and boss survivability. If the race
feels too weak, raise regen to 0.004/0.010; if too strong, lower to 0.002/0.006.

---

## 30. Human potential + full-ki passive

Files:

- `config/majinabsorption/race_balance.json` (`human` block)
- `config/dmzrevamp/racials/humanrevamp.json`

Problem: Human stacked two offense passives. AP Potential was a x2.1 burst for
50 s on a 60 s cooldown (~+92 % average to STR/SKP/PWR), and Overhaul's full-ki
boost added +20 % to STR/SKP/PWR/DEF at >90 % ki, which is near-permanent with
Human ki regen. Combined ~x2.3 (+130 %), well above the +50-60 % racial budget
used for the Namekian pass, and Human's early forms had already been retuned to
2.0/2.5/4.5.

Changed (`race_balance.json` -> `human`):

| Key | Old | New |
|---|---:|---:|
| `potentialMaxMultiplier` | 2.1 | **1.8** |
| `potentialMaxSeconds` | 50 | **40** |
| `potentialCooldownSeconds` | 60 | **75** |

Changed (`humanrevamp.json`):

| Key | Old | New |
|---|---:|---:|
| `fullKiPowerBoost` | 0.2 | **0.10** |

Result: Potential is +80 % at full charge for 40 s / 75 s (~+43 % average), and
the full-ki passive is +10 % (Androids +5 % via
`androidUpgradedFullKiPowerBoostMultiplier 0.5`). Combined ~x1.57 (+57 %).
Ki regen +25 %, Android 2x regen and the Android barrier are unchanged.

Notes:

- `humanrevamp.json` is self-rewriting on load; re-read it after a restart.
- Potential is still a build-up burst (25-100 via damage dealt/taken), so real
  uptime is below the 40/75 ceiling.
- If Human feels weak against Saiyan at the same saga, the conservative step is
  1.9 / 45 / 70 + 0.15; if still too strong, 1.7 / 35 / 75 + 0.10.

Retest: reset racial progress, then record burst damage with and without
Potential, uptime, the full-ki passive at high and low ki, and Android Upgraded.

---

## 31. Saiyan racial passives — Zenkai cap/decay, Fury, Potential amplifier

Files:

- `config/dmzrevamp/racials/saiyanrevamp.json`
- `config/majinabsorption/race_balance.json` (`saiyan` block)
- `config/dmzzero/server.toml` (`[growth.potential]`)

Problem: at the 35k cap Saiyan stacked three permanent systems: Overhaul Zenkai
(+100 % base to all six stats, reachable), AP Fury (+85 % STR/SKP/PWR below
90 % HP, near-permanent), and a +0.15 release bonus. Zero Potential multiplied
Zenkai gains by up to x5 at Potential 5. The conditional peak was ~x4.25 base
before forms, above every other race's permanent passive.

Changed (`saiyanrevamp.json`):

| Key | Old | New |
|---|---:|---:|
| `maxBonusBaseStatRatio` | 1.0 | **0.5** |
| `statBonusPerStack` | 0.005 | **0.003** |
| `deathPreventionMaxStacks` | 48 | **32** |
| `zenkaiDecayPerUse` | 0.02 | **0.03** |
| `maxZenkaiReleaseBonus` | 0.15 | **0.10** |

Changed (`race_balance.json` -> `saiyan`):

| Key | Old | New |
|---|---:|---:|
| `furyMaxBonus` | 0.85 | **0.50** |
| `furyThreshold` | 0.9 | **0.80** |

Changed (`server.toml` -> `[growth.potential]`):

| Key | Old | New |
|---|---:|---:|
| `zenkaiPerLevel` | 1.0 | **0.5** |

Result: permanent Zenkai cap +100 % -> +50 %; a 24-stack near-death grants
7.2 % (was 12 %), lethal-survive 9.6 % (was 24 %); 33 uses to cap (was 50);
release +15 % -> +10 %; Fury +50 % below 80 % HP (was +85 % below 90 %);
P5 Zenkai x5 -> x3. Conditional peak ~x4.25 -> ~x2.25 base (Zenkai ×1.5 ×
Fury ×1.5; release is separate), roughly on par with Namekian's +40 % cap —
Saiyan is broader because it includes VIT/ENE, but far slower to reach.

Notes:

- `saiyanrevamp.json` is self-rewriting on load; re-read after restart.
- Zenkai bonuses are permanent NBT; existing characters above the 0.5 cap keep
  the excess. Retest on a fresh Saiyan or reset racial progress.
- `general-server.json -> racialSkills.saiyan` is the native Zenkai config and
  is not used while the racial is `saiyanrevamp`; left untouched.
- Namekian assimilation remains the next racial outlier if further parity is
  needed.

Retest: reset racial progress, then record (1) time/uses to reach the Zenkai
cap, (2) melee/ki/HP/DEF at 0, 5, 10 and capped Zenkai, (3) Fury damage above
and below 80 % HP, (4) a boss fight at the 35k cap.

---

## 32. Frost Demon racials — Cruelty cap, Dangerously Fast

Files:

- `config/majinabsorption/race_balance.json` (`arcosian` block)
- `config/dmzrevamp/racials/frostrevamp.json`

Problem: Frost stacked two multiplicative offense passives. AP Cruelty is
`+5 %/stack × 16 = 1.8×` STR/SKP/PWR, and Overhaul Dangerously Fast is
`+0.5 % per 1 % missing HP = 1.5×` SKP/PWR at 0 % HP. Both are `*` bonus stats,
and `BonusStats.calculateBonus` multiplies every `*` entry
(`multiplierProduct *= bonus.value`), so the ceiling was `1.8 × 1.5 = 2.7`
(**) +170 % SKP/PWR**, +80 % STR) at max stacks and near death. After the
§29–31 passes that was the highest conditional ceiling in the pack. The high
drain on Frost's top forms (1.9–2.6) only partly offsets it, so this is a
moderate pass rather than the aggressive one.

Changed (`race_balance.json` -> `arcosian`):

| Key | Old | New |
|---|---:|---:|
| `crueltyPerStack` | 0.05 | **0.04** |
| `crueltyMaxStacks` | 16 | **15** |

Changed (`frostrevamp.json`):

| Key | Old | New |
|---|---:|---:|
| `speedAndPowerBoostPerMissingHpPercent` | 0.005 | **0.003** |

Result: Cruelty cap +80 % -> **+60 %**; Dangerously Fast cap +50 % -> **+30 %**;
combined `2.7× -> 2.08×` (**+170 % -> +108 %** SKP/PWR; STR stays Cruelty-only at
+60 %). Attack stamina reduction (50 %), tail proc (15 % / 0.4× / 20 ticks) and
`arcosian.enabled = false` are unchanged.

Notes:

- `arcosianbase.json` was not touched; the `arcosianbase` mod is not installed
  (`ClassNotFoundException` in the log), so its `baseFormMultipliers` are dead
  config.
- Cruelty bonuses are stored in player NBT and recompute on the next kill/decay.
  An existing 16-stack character may show the old value until a stack changes;
  Dangerously Fast recalculates every 10 ticks.
- `frostrevamp.json` is self-rewriting on load; its `_comments` text still says
  0.005 because the comment string is hardcoded in `FrostDemonRacialConfig`.
- Frost forms were not touched; §13/§16 already retuned them and the top forms
  pay 1.9–2.6 drain.

Retest: reset racial progress or use a fresh Frost Demon, then record (1) stacks
and time to cap in an add-heavy fight, (2) damage at capped Cruelty and at low
HP, (3) whether `fifth`/`metalcore` remain sustainable with mastery, and (4) a
single-target boss with no adds, where Cruelty stays low and only Dangerously
Fast applies. If Frost feels weak, the conservative step is `0.045 / 16 + 0.003`
(+72 % / +30 %); if still strong, `0.035 / 14 + 0.0025` (+49 % / +25 %).

---

## 33. Majin absorption — slower, form-gated

`majinabsorption/settings.json` is the live Majin absorption system; AP's
`RacialSkillLogicMixin` cancels DMZ's handler, so `dmzrevamp/racials/majinrevamp.json`
is inert and was not touched.

Changed:

| File | Key | Old | New |
|---|---|---:|---:|
| `majinabsorption/settings.json` | `statCopyRatio` | 0.4 | **0.30** |
|  | `mobStatFactor` | 8.0 | **5.0** |
|  | `levelPowerShare` | 0.80 | **0.50** |
|  | `formPowerShare` | 0.20 | **0.50** |
|  | `mobFullPowerLevel` | 200.0 | **400.0** |
|  | `playerFullPowerLevel` | 300.0 | **600.0** |
|  | `cooldownSeconds` | 180 | **240** |
|  | `reabsorbSameTargetSeconds` | 600 | **900** |
| `dragonminez/general-server.json` | `racialSkills.majin.absorptionHealthRegen` | 0.30 | **0.20** |

Reason: the 80% level share made `progress` hit ~1 at a very low level, so the
intended early ramp and the Majin forms barely mattered. Each 1,000-HP unlisted mob
also paid `1000 × 8 = 8,000` snapshot points at up to ×0.24, and the 30% heal on a
180 s cooldown made absorption a sustain engine as well as a stat engine.

Effect (unlisted 1,000-HP mob, `formMultiplier = 0.6`):

| State | Progress | Ratio | Flat STR/SKP/PWR |
|---|---:|---:|---:|
| Before, level 200, 1 form | 0.65 | 0.156 | 1,248 |
| Before, level 300+, 4 forms | 1.00 | 0.240 | 1,920 |
| After, level 200, 1 form | 0.50 | 0.090 | 450 |
| After, level 200, 4 forms | 0.875 | 0.158 | 788 |
| After, level 600, 4 forms | 1.00 | 0.180 | 900 |

So early Majin is ~64% weaker per absorption, capped Majin is ~53% weaker, and the
Kid→Ultra ladder now carries half of the progress instead of 20%. Heal 30% → 20%.

Saga absorption was left enabled (`autoSagaEntities: ["dragonminez:saga_*"]`), per
plan A; `canOverpower` still gates targets and the longer cooldown slows farming.
If saga snapshots still dominate, the next step is to add the major saga bosses to
`unabsorbableEntities` rather than cutting `statCopyRatio` further.

Notes:

- AP absorption has no cumulative cap; the per-entry `min(snapshot, maxTotalStats)`
  cap is the only ceiling. The remaining levers, in order, are `statCopyRatio`
  (0.30 → 0.25), `mobStatFactor` (5 → 4), then saga targeting.
- Absorption entries live in player NBT. The passive-reset wish clears AP racial
  progress but not the absorption list; a clean retest needs a fresh Majin or a
  manual list clear.
- `majinabsorption/*.json` is replaced on an AP version bump; keep this copy in the
  repo before updating AP.

Synced: `DMZ-Rebalance/config/majinabsorption/settings.json`,
`DMZ-Rebalance/config/dragonminez/general-server.json`, and this file.

Retest: fresh Majin (or cleared absorption list), record (1) flat stat gain from one
ordinary mob and one saga character, (2) progress with Kid only vs Ultra, (3) time
to refill after an absorption, and (4) whether the 20% heal still carries a fight.

---

## 34. Glind racial — Ascension and Judgment

File: `config/majinabsorption/race_balance.json` (`glind` block)

Problem: Glind stacked a permanent +80 % Ascension (`×1.8` to STR/SKP/PWR at
alignment 0 or 100) with Judgment, which added `×1.8` vs targets at ≤50 % BP and
`×1.3` at 0.9–1.1. Against trash that was `×3.24` (+224 %); against similar BP it
was `×2.34` (+134 %), above the +50–60 % permanent / ~+110 % conditional budget
used for the §29–33 racial passes. Unlock is ally-only (+50 % for 60 s / 300 s)
and was left alone as the support identity.

Changed (`race_balance.json` → `glind`):

| Key | Old | New |
|---|---:|---:|
| `ascensionMaxBonus` | 0.8 | **0.45** |
| `judgmentMaxMultiplier` | 1.8 | **1.4** |
| `judgmentSimilarMultiplier` | 1.3 | **1.15** |

Result: permanent Ascension `×1.8 → ×1.45` (+80 % → **+45 %**). Judgment:
`×1.8 → ×1.4` vs ≤50 % BP, `×1.3 → ×1.15` at 0.9–1.1, unchanged 1.0 vs stronger.
Combined: `×3.24 → ×2.03` vs weak (+103 %), `×2.34 → ×1.67` vs similar (+67 %),
`×1.8 → ×1.45` vs stronger. Unlock, thresholds and alignment gains unchanged.

Notes:

- `race_balance.json` persists across restarts; AP only replaces it on a version bump.
- Ascension is recomputed and re-applied every second from alignment, so the new
  cap takes effect after a restart without a character reset. Judgment is per-hit.
  An active Unlock buff or cooldown is stored in player NBT and may carry over.
- Glind forms were already retuned in §13/§16; this pass is racial only.

Synced: `DMZ-Rebalance/config/majinabsorption/race_balance.json` and this file.

Retest: max-alignment Glind, record (1) damage vs a stronger boss (Judgment 1.0,
Ascension only), (2) vs a similar-BP mob, (3) vs a ≤50 %-BP mob, and (4) Unlock on
an ally. If Glind feels weak, the conservative step is `0.55 / 1.6 / 1.25`; if
still strong, `0.45 / 1.4 / 1.15`.

---

## 35. Bio Android racial — clones, composite, adaptation

Files:

- `config/majinabsorption/race_balance.json` (`bioandroid` block)
- `config/dmzrevamp/racials/bioandroidrevamp.json`

Problem: Bio Android's kit was a 15 % composite of the other racials, with its
signature Cell Jr clones disabled, adaptation capped at +10 %, perfection taking
~120 h, and HP regen at 0.5x. The four borrowed racials were also tightened in
§29–33, so Bio's 15 % share shrank again.

Changed (`race_balance.json` → `bioandroid`):

| Key | Old | New |
|---|---:|---:|
| `cellJrEnabled` | false | **true** |
| `bioMaxClones` | 3 | **2** |
| `bioCloneHealthShare` | 0.3 | **0.15** |
| `bioCloneDamageShare` | 0.1 | **0.05** |
| `bioCloneCooldownSeconds` | 120 | **90** |
| `bioAdaptPerStep` | 0.01 | **0.03** |
| `bioGrowthIntervalMinutes` | 120 | **60** |
| `bioPerfectionGain` | 0.01 | **0.015** |

Changed (`bioandroidrevamp.json`):

| Key | Old | New |
|---|---:|---:|
| `effectMultiplier` | 0.15 | **0.30** |
| `healthRegenMultiplier` | 0.5 | **0.70** |

Result:

- Two Cell Jr clones at 15 % max HP / 5 % melee damage, 90 s cooldown, capped at
  `bioMaxClones` 2. Utility/distraction, not extra DPS carries.
- Borrowed Human/Saiyan/Frost/Namek effects 15 % → 30 %.
- Adaptation cap +10 % → +30 % at low HP.
- Perfection +60 % cap unchanged, but ~40 h instead of ~120 h.
- HP regen 0.5x → 0.70x the standard Overhaul rate. (`0.75` is hard-reset to
  `0.5` by Overhaul's config migration, so 0.70 is the safe value.)

Notes:

- Clones spawn real `dragonminez:saga_cell_jr` entities; retest with two clones
  in a busy fight.
- `bioClonesAttackPlayers` remains `true`; set it to `false` if PvP harassment is
  unwanted.
- Bio's borrowed effects are coupled to §29–33; if those racials change again,
  revisit `effectMultiplier`.
- `race_balance.json` persists; `bioandroidrevamp.json` self-rewrites on load.
  Both need a full restart.

Synced: `DMZ-Rebalance/config/majinabsorption/race_balance.json`,
`DMZ-Rebalance/config/dmzrevamp/racials/bioandroidrevamp.json`, and this file.

Retest: reset racial progress if needed, then record (1) clone count/uptime and
clone damage in a normal fight, (2) time-to-kill with and without clones, (3)
adaptation bonus at ~50 % and ~10 % HP, (4) perfection growth per hour if
testable, (5) boss survivability with the 0.70x regen. If clones are too strong,
drop max to 1 or health/damage share to 0.10/0.03; if Bio still feels weak, raise
`effectMultiplier` to 0.35.

---

## 36. God ritual — cost and bonus

Files:

- `config/dragonminez/general-server.json` → `superSaiyanGodRitual`
- `config/dragonminez/races/saiyan/forms/godritual.json`

Problem: the ritual copies the player's best unlocked form and adds `powerBonus`
30 % of the excess, but its cost was the static `energyDrain 0.16`. At the 42k
per-stat ceiling (full mastery, best form ~34.1×) that is ~44.1× for ~112 ki/s,
against Blue's 26.3× for ~1,400 ki/s — stronger than the top form for ~8 % of its
drain, so the ritual replaced the form it copies. The form's own
`maxStatsMultiplier 1.5` and `maxCostMultiplier 0.75` were dead: the ritual has
`maxMastery 0`, and `getGodRitualMultiplier` uses the *referenced* form's mastery.

Changed (`general-server.json` → `superSaiyanGodRitual`):

| Key | Old | New |
|---|---:|---:|
| `powerBonus` | 0.3 | **0.15** |
| `mutantPowerBonus` | 0.45 | **0.25** |

Changed (`godritual.json` → `forms.supersaiyangodritual`):

| Key | Old | New |
|---|---:|---:|
| `energyDrain` | 0.16 | **1.2** |
| `maxCostMultiplier` | 0.75 | **1.0** |
| `maxStatsMultiplier` | 1.5 | **1.0** |
| `incompatibleWith` | `[""]` | **`[]`** |

The last three are dead-key/cleanup changes; only `energyDrain` and `powerBonus`
change behavior. Duration 5 min, cooldown 30 min, 5 donors and the recipient
form gate are unchanged.

At 42k/stat and full mastery (Saiyan Warrior, L4-best 34.1×):

| | Old | New |
|---|---:|---:|
| Ritual multiplier | 44.1× | **39.1×** |
| Over best form | +29 % | **+14.5 %** |
| Ki upkeep | ~112/s | **~837/s** |
| Net vs ~579/s regen | +467/s (free) | **−258/s (~5.8 min)** |

So the ritual still exceeds the copied form, but by ~15 % instead of ~30 %, and
the 5-minute duration is paid for. At ~10k stats it lasts ~4–5 min; at ~1k it
ends early, which is the intended “ki is the limiter” behaviour.

Side effects:

- Mutants get the same proportional change via `mutantPowerBonus`.
- The ritual is still a main form (`formStackable = false`); a stack form
  (Kaioken/UI) can still be active and multiply it. Coordinate with the pending
  stack-form pass.
- `general-server.json` and `dragonminez/` forms are not self-rewriting; edits
  persist across restarts.

Synced: `DMZ-Rebalance/config/dragonminez/general-server.json`,
`DMZ-Rebalance/config/dragonminez/races/saiyan/forms/godritual.json` (new file),
and this file.

Retest: with 5 donors, trigger the ritual at 42k/stat and a full ki pool. Record
(1) actual duration before it drops, (2) ki/s drain on the HUD, (3) damage and
damage taken vs Blue on the same target, (4) one low-level run (~10k stats) to
confirm it is not unusable early. If it feels too weak, raise `powerBonus` to
0.2; if it ends too early, lower `energyDrain` to 1.0.

---

## 37. Racial outlier follow-up

> Superseded by §42 for Majin: saga characters are absorbable again and the
> flat cap now lives in the `dmzabsorbcap` addon.

Follow-up audit after §29–35. Four outliers were tightened and one under-tuned
race was nudged up.

- **Majin absorption — saga characters blocked.** `unabsorbableEntities` now
  includes `dragonminez:saga_*` and `dmzsparking:saga_*`. Before this, a
  1,000,000-HP saga boss produced a `min(snapshot, maxTotalStats)` snapshot of
  ~210,000 at the 35k cap, and at `statCopyRatio 0.3` that granted
  ~38k–63k flat STR/SKP/PWR **per absorption**, stackable, far outside the
  +50–60 % racial budget. Mobs and players remain absorbable.
- **Namekian — cap 0.5 → 0.4.** Assimilation still reaches its cap in ~6 uses /
  ~9 minutes, but the ceiling is now +40 % to STR/SKP/STM/DEF/PWR instead of
  +50 %. This keeps the fast-ramp identity while bringing the practical power
  below the slower, broader Saiyan Zenkai.
- **Glind — applied the low end of the §34 fallback.** `ascensionMaxBonus`
  0.5→**0.45**, `judgmentMaxMultiplier` 1.5→**1.4**,
  `judgmentSimilarMultiplier` 1.2→**1.15**. Combined: +67 % vs similar,
  +103 % vs ≤50 % BP, +45 % vs stronger (was +80 %/+125 %/+50 %).
- **Bio Android — adaptation 0.02 → 0.03 per step.** Low-HP adaptation cap
  +20 % → +30 %, addressing Bio’s position as the weakest racial. Clone damage
  share remains 0.05; if Bio still feels weak after this, the next single step is
  0.05→0.08, not another adaptation bump.

Also corrected the stale §31 comparison: Namekian is +40 % (not +100 %), and
Saiyan’s conditional peak is ~2.25× base (Zenkai ×1.5 × Fury ×1.5), not 2.48×.

Synced: `DMZ-Rebalance/config/majinabsorption/settings.json`,
`DMZ-Rebalance/config/majinabsorption/race_balance.json`,
`DMZ-Rebalance/config/dmzrevamp/racials/namekianrevamp.json`, and this file.

Retest: fresh Majin or cleared absorption list (confirm saga characters are
rejected and ordinary mobs still work); reset racial progress for Namekian and
Saiyan; max-alignment Glind vs similar/weak/strong; Bio at ~50 % and ~10 % HP
with and without clones.

---

## 38. Generations — remove age/generation combat stat multipliers

File: `config/dmzgenerations/general.json`

Changed keys:

- `bonusPerGeneration`: 0.2 → **0.0**
- `statMultChild`: 0.75 → **1.0**
- `statMultTeen`: 0.85 → **1.0**
- `statMultAdult`: 1.2 → **1.0**
- `adultCritBonus`: 0.15 → **0.0**

`dmzgenerations` applies `stageMultiplier` and `generationMultiplier` as `*`
bonuses to all seven stats (`STR, SKP, DEF, STM, VIT, PWR, ENE`). Adult was
×1.2 and generation 5 was ×1.8, so adult gen 5 was **×2.16** to HP, damage,
ki and defense — multiplicative with forms and racials, and absent from the
35k/42k tables. Normalizing makes those tables exact.

Verified in `dmzgenerations-v1.1.0.jar`:

- `generationMultiplier(gen) = 1 + (clamp(gen,1,5) − 1) × 0.2` → gen 5 = 1.8×
- `stageMultiplier`: child 0.75, teen 0.85, young adult 1.0, adult 1.2, elder 1.0
- `adultCritBonus` is additive to `CritChanceEvent` only in the ADULT stage
- `AgeBonuses.applyAll` is not gated by `growthEffectsEnabled`

`setMultiplier(1.0)` calls `removeBonus` for all seven stats, so existing
`dmzgenerations_generation` / `dmzgenerations_stage` entries clear on the next
`applyAll` (login, `/dmzgen reload`, age command or rebirth). Existing gen-5
characters lose the old bonus on relog.

Rebirth is now a progress/age reset with no combat-stat reward. If it needs a
reward later, use a non-combat one (TP/mastery/story), not a stat multiplier.
`htcAgingMultiplier` still changes perks/aches/visuals, but no longer combat
stats.

Non-stat age identity is unchanged: `trainGain*`, stage speed/regen perks,
elder mentor/aches, visuals, gray hair and model scale.

Retest: fresh child/teen/adult stats; Saiyan Warrior adult at 35k
(65,625 melee / 257,250 HP); Raditz at ~167/stat (~10 hits to kill / ~12 to
die); one world boss at 35k Blue; HTC adult → elder; one existing gen-5
character relog.

Synced: `DMZ-Rebalance/config/dmzgenerations/general.json` and this file.

---

## 39. VIT practice rate — match the damage stats

File: `config/dragonminez/general-server.json` → `dynamicGrowth`

- `vitPracticeMultiplier`: **0.5 → 1.0**

VIT is trained by damage taken, food and gravity; RES/ENE are trained by
stamina/ki spent. With VIT at 0.5 and RES/ENE at 1.5, the linked RES↔VIT pair
grew ~1.125 RES / 0.625 VIT per mixed training action, so HP lagged the
damage stats and the ×3.5 health tuning assumed a VIT level players would not
naturally reach. Matching STR/SKP/PWR at 1.0 removes that lag while RES/ENE
stay the defence/ki emphasis.

Alternative if HP still lags at cap: `1.5` (symmetric with RES), but that lets
VIT outgrow the damage stats.

Retest: fresh character, train a mix of STR/RES/VIT and confirm VIT tracks
STR/PWR; at 35k check HP is ~257k (Saiyan Warrior) and re-run one equal-power
fight.

Synced: `DMZ-Rebalance/config/dragonminez/general-server.json` and this file.

---

## 40. Strike damage removed from Battle Power

File: `config/dmzrevamp/custom_BP.json` → `playerStats.strikeDamage`

- `enabled`: **true → false** (weight left at `1.0`)

Overhaul redirects strike-attack damage to Melee Damage
(`StrikeAttackDamageUsesMeleeMixin`), so `getStrikeDamage()` no longer adds
real DPS but was still weighted 1.0. At 35k Saiyan Warrior it is ~72k of a
~209k weighted total; removing it drops player BP to ~36% of its previous
value because the 2.425 exponent amplifies the ~35% weighted-stat cut. A
disabled rule contributes exactly 0 (`CustomBattlePowerConfig.weightedValue`),
matching the §11 HP treatment.

Expected: player BP falls sharply. Underdog TP will trigger more readily, and
ki-sense/dodge/clash BP ratios shift — retest those.

Retest: character screen BP before/after; Underdog TP against an equal-power
mob; ki-sense display and one Speed Dodge readout.

Synced: `DMZ-Rebalance/config/dmzrevamp/custom_BP.json` and this file.

---

## 41. Strike vs ki — strike damage down, ki hit damage up (no cost change)

Files:

- `config/dmzrevamp-common.toml` → `GlobalStrikeDamageMultiplier`: **1.75 → 1.15**
- `config/dragonminez/techniques.json` → `KiAttacks.<type>.damageMultiplier` × **1.4**

`KiAttacks.<type>.kiCostMultiplier` is **unchanged at 1.0** on every type, and no
strike ki cost was touched. This pass is damage-only.

| Ki type | Old dmg | New dmg |
|---|---:|---:|
| small_ball / laser | 1.0 | **1.4** |
| disk / shield | 1.2 | **1.68** |
| barrage / medium_ball / beam | 1.4 | **1.96** |
| wave | 1.6 | **2.24** |
| area | 1.8 | **2.52** |
| giant_ball | 2.2 | **3.08** |
| explosion | 2.6 | **3.64** |

Problem: at 35k Saiyan Warrior (melee 65,625, ki 45,938, max ki 75,250,
regen 482/s), strike specials were ~17–18k DPS and free, while a full-charge
kamehameha was 147k for ~37k ki — two casts per pool, ~76 s per cast, ~1.9k
sustained. Strike was ~2× per hit and ~9× sustained.

After:

- `perfect_rush` (330t): 287k → **189k**; ~17.4k → **11.4k DPS**.
- `meteor_burst` (420t): 382k → **251k**; ~18.2k → **12.0k DPS**.
- kamehameha full charge: 147k → **206k**; cost unchanged at ~37k, so still
  **two casts per pool** and ~**2.7k sustained**.
- Per hit, ki is now ~1.09× `perfect_rush`; strike remains the sustained melee
  option, ki is the harder-hitting, two-cast ranged/burst option.

Tap caveat: waves/beams still fire on release, so a tap is ~10% damage. Hold to
the cast bar for the numbers above. Small ball/laser are instant full-charge.

Retest: same level/form/target, one `perfect_rush` and one `meteor_burst`, then
full-charge kamehameha and giant ball; record damage per cast, casts per full ki
pool and 60 s DPS. If ki still feels weak, the next damage-only step is ×1.6
(no cost change); sustained parity would require a cost/regen change, which this
pass deliberately does not do.

Synced: `DMZ-Rebalance/config/dmzrevamp-common.toml`,
`DMZ-Rebalance/config/dragonminez/techniques.json`, and this file.

---

## 42. Absorption — everything absorbable, flat bonus capped

Supersedes §33 and §37 for Majin absorption.

Problem: the §33 nerf made ordinary mob absorption weak, while the §37 broad
saga block made the entire story roster unabsorbable. The real outlier is the
flat term:

    flat = min(snapshot, maxTotalStats) × ratio

At the 35k cap a saga snapshot hits `maxTotalStats` (~210k), so even a modest
ratio produced tens of thousands of flat STR/SKP/PWR. Blocking names was the
wrong lever; capping the final flat is the right one.

New addon: `mods/dmzabsorbcap/` (v1.0.0, common Forge 1.20.1 mixin addon)

- Mixes into `com.example.alternatepassives.core.LoadoutManager.scaled(DDI)I`
  at RETURN and clamps the returned flat bonus.
- Config `config/dmzabsorbcap-common.toml`:
  - `enabled` = true
  - `maxFlatBonus` = **10000**
- The percentage multiplier is bounded separately by `statCopyRatio`; the addon
  does not touch mob/player/saga classification.
- Built jar: `mods/dmzabsorbcap/build/libs/dmzabsorbcap-1.0.0.jar`; installed as
  `minecraft/mods/dmzabsorbcap-1.0.0.jar`.

Changed (`majinabsorption/settings.json`):

| Key | Old | New |
|---|---:|---:|
| `unabsorbableEntities` | had `dragonminez:saga_*`, `dmzsparking:saga_*`, Jiren, Hit, mini-Buu, mini-Janemba | **removed those six**; kept only the functional NPCs (shadow dummy, masters, quest NPCs, trader, ki_*, announcer) |
| `statCopyRatio` | 0.30 | **0.10** |
| `mobStatFactor` | 5.0 | **200.0** |
| `cooldownSeconds` | 240 | **120** |
| `reabsorbSameTargetSeconds` | 900 | **600** |

Changed (`dragonminez/general-server.json`):

| Key | Old | New |
|---|---:|---:|
| `racialSkills.majin.absorptionHealthRegen` | 0.20 | **0.25** |

Effect at 35k stats, per active slot:

| Target | Ratio / multiplier | Flat | Total |
|---|---:|---:|---:|
| 100-HP mob (factor 200) | 0.11 / ×1.11 | ~2.2k | **+18 %** |
| 500-HP mob | 0.11 / ×1.11 | cap 10k | **+43 %** |
| saga / best visual | ≤0.19 / ×1.19 | cap 10k | **~+53 %** |
| dual slots, both maxed | — | 20k | **~+93 %** |

Everything is absorbable again. No single slot exceeds the +50–60 % racial
budget; dual-slot Majin can reach ~+90 %, which is the race’s endgame ceiling.
If that is still too high, lower `maxFlatBonus` to 6000 (dual ~+65 %) or
`statCopyRatio` to 0.08, both config-only.

Notes:

- The jar is a mixin addon; a full restart is required. If the mixin fails to
  find `scaled`, the game will crash at load (`defaultRequire: 1`) rather than
  silently disable — that is intentional, because AP is version-pinned 9.1.2.
- `dmzabsorbcap` has no gameplay effect until AP applies an absorption; it only clamps
  the flat return value.
- `majinabsorption/*.json` still persists and is replaced on an AP version bump;
  keep the repo copy.
- If a specific saga boss still feels off, `saga_entities.json` `powerOverride`
  remains available without blocking it again.

Synced: `DMZ-Rebalance/config/majinabsorption/settings.json`,
`DMZ-Rebalance/config/dragonminez/general-server.json`,
`DMZ-Rebalance/mods/dmzabsorbcap/`, and this file.

Retest: fresh Majin or cleared absorption list. Confirm (1) an ordinary mob is
absorbable and gives a useful but bounded bonus, (2) a saga boss is absorbable
and caps around +53 %, (3) dual slots do not exceed ~+93 %, (4) the 25 % heal
still works, (5) no crash from the addon.

---

## 43. Ki Mastery — cost discount 0.5 → 0.85

File: `config/dmzzero/server.toml` → `[growth.kiMastery]`

- `costMultiplier`: **0.5 → 0.85**
- `damageBonus`: **0.15** (unchanged)

Problem: at full mastery Zero's Ki Mastery halved ki attack cost, while the
form's PWR multiplier (Blue 26.29×) multiplied ki damage and
`getCalculatedCost()` used the **unformed** `getKiDamageNoForms()`. The same
Spirit Bomb went from 1.0× cost in base form to 0.5× in a mastered form for
~26× the damage — about a **52×** damage-per-ki swing (60× with the +15 %
Ki Mastery damage bonus). The mastered form was both stronger and cheaper.

0.85 keeps a small mastery discount (15 %) without the form being cheaper than
base. It does **not** make the form's damage scale ki cost; that would need a
minimum-cost floor or damped form-cost scaling (not in this pass).

At Blue full mastery:

| | Cost factor | Damage factor (incl. +15 %) | Efficiency vs base |
|---|---:|---:|---:|
| Base form | 1.00× | 1.00× | 1.0× |
| Mastered form, old 0.5 | 0.50× | 30.23× | **60.5×** |
| Mastered form, new 0.85 | 0.85× | 30.23× | **35.6×** |

Base-form cost is unchanged. The form still gets its `×F` damage and the +15 %
mastery damage bonus.

Retest: same level/form/target, cast Spirit Bomb / Spirit Bomb Super and
kamehameha in base and fully mastered Blue; record ki cost, damage, casts per
full pool and 60 s DPS.

Synced: `DMZ-Rebalance/config/dmzzero/server.toml` and this file.

---

## 44. Melee stamina cost — 0.05 → 0.03

File: `config/dragonminez/combat.json`

- `staminaConsumptionRatio`: **0.05 → 0.03**

Problem: at 35k STR the per-hit cost was ~3,282 (4.7 % of a 70k stamina pool),
about 12.5 s of continuous attacks with base regen; a 3.5× form
(`supersaiyangrade3`, `pureforms.kid`, `bioevolution.ultraperfect`) dropped that
to ~4 s. The base ratio was the single largest lever.

This is the smallest change: only the base ratio moves. Form
`staminaDrainMultiplier` outliers (3.5 / 2.6 / 2.5) are untouched.

Expected at 35k STR / 35k RES / 35k VIT:

| | Per hit | % of 70k pool | Continuous attacks |
|---|---:|---:|---:|
| Old 0.05, base form | 3,282 | 4.7 % | ~12.5 s |
| New 0.03, base form | 1,969 | 2.8 % | ~23 s |
| Old 0.05, 3.5× form | 11,487 | 16.4 % | ~4 s |
| New 0.03, 3.5× form | 6,892 | 9.8 % | ~7 s |

Blocking, dodging, parry penalty and form drains are unchanged.

Retest: base form and one 3.5× form against the same target; count hits until
stamina is empty, then time to refill. If a specific form still feels heavy,
cap that form's `staminaDrainMultiplier` separately.

Synced: `DMZ-Rebalance/config/dragonminez/combat.json` and this file.

---

## 45. Anti-fall flight while locked on / in clash — dmzflightmodeswap 1.1.0 → 1.2.0

Source: `mods/dmzflightmodeswap/`

New client tick handler `AntiFallFlight`:

- Triggers when the player is **locked on** (`LockOnEvent.getLockedTarget() != null`)
  or in a **ki clash** (`ClientBeamClashState.isActive()`) or **strike clash**
  (`ClientStrikeClashState.isActive()`).
- And is airborne / falling (`fallDistance >= 0.5`, not on ground, not in
  water/lava, not climbing, not elytra-flying).
- And has `fly` and `kicontrol` at level > 0, and flight is not already active.
- Sends `FlightModeC2S()` (the default `-1` target) to activate combat flight,
  rate-limited to one attempt per 500 ms.
- Does **not** auto-disable; flight stays on until the player toggles it off.
- No `fly`/`kicontrol` = nothing happens (the server packet would reject it
  anyway).

Supporting changes:

- `SprintModeSwapEvents.requestActivation()` added; it sends through the
  existing `sendingModePacket` gate so `NetworkHandlerModePacketMixin` allows
  the packet.
- `mods.toml` now depends on `dmzrevamp [2.2.4,2.3.0)` for the strike-clash
  state.
- `build.gradle` compiles against `libs/dmzrevamp-2.2.4.jar` (compileOnly).
- Built jar: `build/libs/dmzflightmodeswap-1.2.0.jar`; installed as
  `minecraft/mods/dmzflightmodeswap-1.2.0.jar`. Old 1.1.0 moved out of the
  mods folder.

Scope: client-side only. Lock-on is a client state, so a server-side addon
cannot see it without a new sync packet. A modified client can ignore this.

Retest: (1) lock on and mine the block under you; (2) lock on and walk off a
ledge; (3) ki clash over a pit; (4) strike clash; (5) jump while locked on
(should not activate); (6) no fly skill (nothing); (7) already flying / in
Search (no duplicate packet).

Synced: `DMZ-Rebalance/mods/dmzflightmodeswap/` and this file.

---

## 46. Descending forms keeps health % — dmzformvitals 1.0.0

Source: `mods/dmzformvitals/`

Problem: transforming up adds a form's VIT multiplier to max health and
`StatsData.restoreMultiplierGains` also adds the max-HP gain to current health.
Descending had no counterpart, so `StatsEvents.applyHealthBonus` only clamped
current health down to the smaller max on the next tick — the health percentage
jumped up, often to 100 % (a free heal on every descend).

Fix: server-side mixin on `StatsEvents#applyHealthBonus`
(`FormVitalsMixin`). Captures current/max health at HEAD; at RETURN, if max
health fell, sets current health to `oldHealth / oldMax * newMax`, clamped to
`[1, newMax]`. Max-health increases (transforming), dead players, non-finite
values and changes smaller than 0.01 are left alone.

- Covered paths: manual descend, stack-form descend, right-click revert to base,
  upkeep auto-drop, scripted/quest form removal.
- Not changed: transform top-up, ki/stamina pool behaviour, any config value.
- One-tick delay (the max-health attribute is refreshed on the player tick).
- Like any max-HP decrease in the DMZ modifier path, a VIT respec also keeps
  the percentage instead of just clamping.

Built with JDK 17 against `libs/dragonminez-2.2.1.jar`; jar is
`build/libs/dmzformvitals-1.0.0.jar`, installed as
`minecraft/mods/dmzformvitals-1.0.0.jar`. Full restart required (new mod;
`/reload` cannot load it).

Retest: descend at ~100 %, ~75 % and ~25 % HP through a base-form chain; descend
a stack form; let upkeep auto-drop a form; then transform at low HP and confirm
the existing top-up still behaves as before.

Synced: `DMZ-Rebalance/mods/dmzformvitals/` and this file.

---

## 47. Anti-fall flight — ki clash only, one activation per clash

Supersedes §45. `dmzflightmodeswap` **1.2.0 → 1.2.1**.

Problem with 1.2.0:

- It triggered on lock-on and strike clash, so merely walking off a ledge while
  locked on activated flight.
- It retried every 500 ms, so turning flight off while locked on immediately
  re-enabled it.

New behaviour:

- Trigger **only** `ClientBeamClashState.isActive()` (ki clash). Lock-on and
  strike clash are no longer triggers.
- **One activation per clash.** Once flight is activated — or was already active
  when the clash started — the handler latches for the rest of the clash.
  Manually turning flight off is respected.
- The latch resets when the ki clash ends, so the next clash can activate again.
- Any fall during the clash counts (`fallDistance >= 0.5`, not on ground, not in
  water/lava, not climbing, not elytra). No separate block-break check.
- Still requires `fly` + `kicontrol`; no flight = nothing.
- Leaves flight on after activation; no auto-disable.

Code changes:

- `AntiFallFlight`: removed `LockOnEvent` and `ClientStrikeClashState`, added the
  one-per-clash latch.
- `mods.toml` / `build.gradle`: removed the `dmzrevamp` dependency and
  `compileOnly` (the ki-clash state is DMZ base).
- Built jar: `build/libs/dmzflightmodeswap-1.2.1.jar`; installed as
  `minecraft/mods/dmzflightmodeswap-1.2.1.jar`. Old 1.2.0 moved out.

Retest: (1) lock on, walk off a ledge — no activation; (2) ki clash and fall /
block below — activates once; (3) turn flight off mid-clash — stays off; (4) a
later ki clash can activate again; (5) strike clash + fall — no activation;
(6) no fly skill — nothing.

Synced: `DMZ-Rebalance/mods/dmzflightmodeswap/` and this file.

---

## 48. DMZ Zero 0.18.0 → 0.18.2 — migration audit + spread-shot parity

Files:

- `config/dmzzero/server.toml` (migrated by the mod, then one value tuned)
- `config/dmzzero/client.toml` (migrated by the mod; client-only)
- `config/dmzki-common.toml` (unchanged)

Update result: the 0.18.2 launch migrated both Zero configs from config
version 0 to 1. Parsed key/value diff against the previous live copy:
**0 keys removed, 0 values changed, 112 keys added** at their new defaults.
All three pack tuning values survived:

| Key | Live after update |
|---|---:|
| `growth.underdog.minRatio` | 2.7 |
| `growth.kiMastery.costMultiplier` | 0.85 |
| `growth.potential.zenkaiPerLevel` | 0.5 |

Changed:

- `ki.blast.spreadDamage`: **0.4 → 0.33**

Reason: 0.18.2 adds a three-shot spread basic blast. At 0.4 each it is
3 × 0.4 = **1.2× one basic blast** for the same 2 % max-ki cost and 32-tick
cooldown, i.e. a free +20 % single-target upgrade whenever all three shots
connect. At 0.33 the fan totals ~0.99×, so it stays an AOE/coverage option
without raising basic-blast DPS. `spread`, `spreadAngle` (12°) and the other
new `[ki.blast]` options stay enabled.

Kept at default: `ki.overcharge.spend = true`, `spendDamage = 0.25`. Zero now
lets a technique fired while overcharged spend the extra for up to +25 %
damage. This changes overcharge from a pure pool extension to a capped burst;
accepted for this pass and left for a retest rather than disabled up front.

Other new keys are defaults/QoL and were not tuned: `[ki.blast]` laser/spread/
charged toggles and numbers, per-class `growth.potential.*` odds, `[world.sleep]`
refill, `[world.moon] wish` / `onlyByWish`, `[versus.duels] healsAfter`,
`[travel.*]` vehicle/lift keys and `[world.sound]`.

Addon audit (no rebuilds, no source changes):

- `dmzki` targets `KiAttackData.getActualCooldown` / `canUpgradeStat` /
  `getConfiguredDamageMultiplier` / `getTotalUpgradeCount`; Zero's new
  `KiAttackCostMixin` only hooks `getCalculatedCost`. No overlap.
- `dmzformvitals` targets server `StatsEvents`; Zero's new client mixin uses
  `ClientStatsEvents`. Separate classes.
- `dmzkisensefix` (Overhaul `AccurateMobBattlePowerCalculator`),
  `dmzflightmodeswap` / `dmzgroundflight` (`FlySkillEvent`, `NetworkHandler`),
  `dmzlockonparty` (Sparking `SparkingLockOn`) and `dmzabsorbcap` (AP
  `LoadoutManager`) are not touched by Zero 0.18.2.
- Clean 0.18.2 launch: no mixin apply failures from any of the seven addons.
- Zero's mixin count is now 59 server + 39 client (was 52 + 29).

Reference note: `decompiled/dmzzero-0.18.0/` still describes 0.18.0. Any Zero
formula quoted from it is "for 0.18.0" until that tree is refreshed.

Retest: same level/form/boss — damage per cast and 60 s DPS for BLAST, SPREAD
and CHARGED; one technique at full overcharge vs normal; sleep refill; one
party boss fight with `dmzlockonparty 1.0.1`.

Synced: `DMZ-Rebalance/config/dmzzero/server.toml` and this file.

---

## 49. Mutants: creation-only roll, independent chance, no legendary borrowing — dmzmutantrules 1.0.0

Source: `mods/dmzmutantrules/`

Problem: DragonMineZ rolls a mutant once at character creation, but also runs
`MutantManager.runLottery` every `mutant.rollIntervalMinutes` (live 30 min,
`playersPerRoll` 2, `chance` 0.2), so mutants could appear later. The creation
roll also respected the global `maxHolders` cap (live 4), so after four holders
no new character could roll. On top of that, `hasMutantLegendaryAccess` treated
a full/active rage meter as a free legendary skill level, letting a mutant use
legendary forms above their actual `legendaryforms` level (Sparking caps the
borrow at levels 1–3).

Changed:

- `dmzmutantrules` mixin `NoMutantLotteryMixin` cancels
  `MutantManager.runLottery`, so only the creation roll can grant mutant.
- `IndependentCreationRollMixin` reimplements the creation roll without the
  `maxHolders` check: every new character rolls `mutant.chance` independently.
  Already-mutant or already-holder players are still skipped.
- `NoLegendaryBorrowMixin` returns false from
  `TransformationsHelper.hasMutantLegendaryAccess`, so mutants need the real
  `legendaryforms` skill level. Rage, its power bonus, TP/mastery bonuses,
  `keepMutantOnDeath` and the rest of the mutant kit are unchanged.
- Config: `config/dmzmutantrules-common.toml`
  - `mutant.rollOnlyOnCreation = true`
  - `mutant.independentCreationRoll = true`
  - `mutant.allowLegendaryBorrow = false`

No changes to `dragonminez/general-server.json`; `keepMutantOnDeath` is already
true.

Built with JDK 17 against `libs/dragonminez-2.2.1.jar`; jar is
`build/libs/dmzmutantrules-1.0.0.jar`, installed as
`minecraft/mods/dmzmutantrules-1.0.0.jar`. Full restart required (new mod;
`/reload` cannot load it).

Retest: create several new characters and confirm each rolls independently at
the configured chance; wait past 30 minutes and confirm no new mutant appears;
confirm an existing mutant (or one granted via the effects command) cannot use a
legendary form above their real `legendaryforms` level with a full rage meter,
but can use forms they have actually unlocked. Confirm mutant still survives
death.

Synced: `DMZ-Rebalance/mods/dmzmutantrules/` and this file.

---

## 50. Strike ki cost halved

Files:

- `config/dragonminez/techniques.json` → `StrikeAttacks.<id>.kiCostMultiplier` (25 strikes)
- `config/dmzrevamp/customStrikeAttacks.json` → `StrikeAttacks.<id>.kiCostMultiplier` (8 custom types)

| File | Key | Old | New |
|---|---|---:|---:|
| techniques.json | `StrikeAttacks.<all 25>.kiCostMultiplier` | 1.0 | **0.5** |
| customStrikeAttacks.json | `StrikeAttacks.<all 8>.kiCostMultiplier` | 1.0 | **0.5** |

Nothing else changed: no `damageMultiplier`, no cooldowns, no `xpCostMultiplier`,
no global multiplier, no `KiAttacks` / `EvasionAttacks` entries.

Problem: a mid-game player reported that one `wolf_fang` nearly empties the ki bar,
in and out of forms. The cost formula is derived from **STR-based melee**, while the
pool is derived from **ENE**:

```
cost = max(5, meleeNoMultipliers × strike.damageMultiplier × cfg.damageMultiplier × 0.175 × kiCostMultiplier)
pool = 20 + ENE × ENE_scaling
```

`getMeleeDamageNoMultipliers()` excludes form multipliers, so a STR-heavy build with
lagging ENE pays a large cost out of a small pool. Halving the multiplier is the
single lever that covers all 33 strikes at once.

Expected at the 35k reference (melee ≈ 65.6k, pool ≈ 75.3k):

| Strike | Old cost / pool % | New cost / pool % |
|---|---:|---:|
| basic | 11.5k / 15 % | **5.7k / 8 %** |
| wolf_fang | 12.0k / 16 % | **6.0k / 8 %** |
| perfect_rush | 28.7k / 38 % | **14.4k / 19 %** |
| meteor_burst | 38.2k / 51 % | **19.1k / 25 %** |

In a mid-game STR-heavy build (melee ≫ pool) this takes a one-cast bar to roughly
two casts.

Notes:

- §41 cut `GlobalStrikeDamageMultiplier` 1.75 → 1.15 without touching cost, so this
  also restores (and then improves on) the pre-§41 damage-per-ki.
- Cost stays independent of form multipliers, so a transformed player now pays half
  the old cost for form-scaled damage. Watch for strikes becoming the sustained-DPS
  outlier again — that is the §41 tension this pass pushes back on.
- The 5-ki floor still applies to very cheap strikes at low levels.
- `customStrikeAttacks.json` self-rewrites on load (expect a reformat); values stick.
  `techniques.json` keeps its formatting.

Retest: at the same level/form/target, cast `wolf_fang`, `perfect_rush` and
`meteor_burst` and record cost per cast and casts per full ki pool, base form and in
a form. If strikes now trivialise sustained damage, raise back to 0.65 rather than
1.0. If the bar is still too small in a STR-heavy build, the next lever is the ENE
side (class `ENE_scaling` / Zero ki regen), not another cost cut.

Synced: `DMZ-Rebalance/config/dragonminez/techniques.json`,
`DMZ-Rebalance/config/dmzrevamp/customStrikeAttacks.json`, and this file.

---

## 51. Bio Android — disable Cell Jr clones

File: `config/majinabsorption/race_balance.json` → `bioandroid`

| Key | Old | New |
|---|---:|---:|
| `cellJrEnabled` | true | **false** |

Problem: the Bio Android racial action spawned up to 2 `dragonminez:saga_cell_jr`
clones (15 % of the player's HP, 5 % of melee damage, 90 s cooldown). They are
Alternate Passives content and the player wants them gone.

This reverts only the clone half of §35. `bioMaxClones`, `bioCloneHealthShare`,
`bioCloneDamageShare`, `bioCloneCooldownSeconds`, `bioClonesAttackPlayers` and every
clone stat cap stay as-is, so re-enabling is a one-word flip. Adaptation
(`bioAdaptPerStep`) and perfection (`bioPerfectionGain` / `bioPerfectionMax`) are
untouched and keep running.

Verified behavior when the key is false (`BioandroidRacial.activate`): the racial
action falls through to the standard DMZ racial message instead of spawning, and
`RacialRouter` calls `despawnClones`, so clones already out are removed on the next
racial tick — no manual cleanup.

Notes:

- Alternate Passives reads this file only at mod init (`AddonConfig.load`), so this
  needs a **full restart**, not `/reload`.
- AP does not rewrite its JSON on normal load, so the edit sticks. An AP version
  change re-extracts defaults and moves the old file to `.bak`, so re-apply then.

Synced: `DMZ-Rebalance/config/majinabsorption/race_balance.json` and this file.

---

## 52. Open world — remove random encounters

**Reverted by §63.** The random spawns are back; the HTC training log is filtered
instead.

File: `config/dmzsparking/openworld.toml` → `[zones]` and `[weeklyGoal]`

| Key | Old | New |
|---|---|---|
| `zones.encounterSeconds` | 45 | **0** |
| `weeklyGoal.goals` | `["encounters=200", "villains=30", "outposts=12", "bounties=40"]` | **`["outposts=12", "bounties=40"]`** |

Problem: the Sparking open-world zones sent level-matched packs at the player
(`Foes.spot` places them 18–28 blocks away). Clearing them paid an open-world wage
per grunt plus normal kill TP, and `dailyBudgetPoints = 0.0` / `storyCap = false`
left no daily or level gate. The player wants the random spawns gone rather than
rebalanced.

`encounterSeconds = 0` is the config's own "no encounters" switch. In
`WildEncounters.tick` a value `<= 0` returns before any roll, so no packs appear and
the villain chain never starts (villains are spawned only from cleared encounter
groups). The `earth_rocky` zone line is deliberately kept so re-enabling encounters
is a one-key flip.

Kept working: zone names/titles, outposts, bounties, daily orders, training grounds,
the wage system, and the `[villains]` block. The only weekly-goal kinds that could
still earn deeds are `outposts` and `bounties`, so the rotation is trimmed to those
two; leaving `encounters` / `villains` in the list would create weeks that cannot be
completed.

Notes:

- This is a Forge TOML file, so a **full restart** is required; `/reload` will not
  re-read it.
- Natural biome spawns (zombies, skeletons, spiders) are separate and still appear
  in rocky biomes. Only the Sparking level-matched packs are removed.
- `[world.timeChamber.training]` is untouched by request; HTC training copies keep
  their current TP behavior.

Synced: `DMZ-Rebalance/config/dmzsparking/openworld.toml` and this file.

Retest: in a rocky biome and any other zone, no matched pack and no villain should
appear; zone titles should still show; outposts, bounties, and daily orders should
still work; the weekly goal should only roll `outposts` / `bounties`.

---

## 53. Kaioken health gate — stack entry no longer demands full HP

File: `config/dragonminez/forms/kaioken.json`

Changed `forms.<form>.healthDrain`:

| Form | Old | New | Stack entry gate (old → new) |
|---|---:|---:|---|
| `x2` | 0.10 | **0.05** | 10 % max HP → **5 %** |
| `x3` | 0.20 | **0.10** | 20 % max HP → **10 %** |
| `x4` | 0.35 | **0.15** | 35 % max HP → **15 %** |
| `x10` | 0.60 | **0.25** | 60 % max HP → **25 %** |
| `x20` | 1.00 | **0.40** | 100 % max HP → **40 %** |

Problem: Kaioken is a stack form, and `StackFormModeHandler.attemptTransform`
(DragonMineZ 2.2.1) gates the transform with

```java
int healthCost = (int)(data.getMaxHealth() * nextForm.getHealthDrain());
```

with no `0.1` factor — unlike `FormModeHandler`, which uses
`maxHP × 0.1 × healthDrain` for main forms. With §21's `x20 healthDrain = 1.00`
the gate was therefore 100 % of max HP. Because transforming into a base form only
adds the max-HP **delta** to current HP (`StatsData.restoreMultiplierGains`), any
damage already taken remained as a deficit, so x20 was blocked with
"You need at least <maxHP> HP to transform" essentially any time the player was not
at exactly full health. Mastery did not help: the gate reads the raw file value and
`maxCostMultiplier` only discounts per-second upkeep.

Fix: lower the ladder's `healthDrain` so the stack gate scales 5–40 % max HP.
Energy is deliberately untouched — x20 still requires full ki to stack
(`energyDrain 1.00`), which is recoverable by charging Ki. Damage/BP multipliers,
mastery, drains other than health, and visuals are unchanged.

Sustain impact is small because the flat health term is
`healthDrain × masteryCostFactor × release × baselineFormDrain (20)`:

- x20 at full mastery: ~8 HP/s → **~3.2 HP/s**; x10 ~4.8 → ~2.0 HP/s.
- The percentage term (`maxHP × 0.005 × masteryWeightedCostFactor`, ~0.2 %/s at
  0.40) is not driven by the drain value and is unchanged.
- Ki remains the real upkeep (§21), so this is close to a pure gate fix.

Notes:

- `dragonminez/` files at `configVersion 2.2.1` are not self-rewritten; the edit
  sticks. `/dmzreload` re-reads stack forms (`ConfigManager.reload()` calls
  `createOrLoadStackForms`), so a full restart is not required.
- The same 10× stack-gate formula still applies to `energyDrain`; do not raise
  stack energy drains near 1.0 without expecting a full-pool entry requirement.

Synced: `DMZ-Rebalance/config/dragonminez/forms/kaioken.json` and this file.

Retest: take chip damage (sit around 60 % HP), stack Kaioken x20 on a base form —
it should transform, with a slow HP tick-down and no immediate revert. Repeat x10
around 30 % HP. Confirm damage output and ki sustain feel the same as before.

---

## 54. Knockout — full health wakes the player (dmzko 1.0.0)

Source: `mods/dmzko/` (common/server Forge 1.20.1 addon, v1.0.0, no mixins)
Built jar: `build/libs/dmzko-1.0.0.jar` → installed as
`minecraft/mods/dmzko-1.0.0.jar`.

Problem: DragonMineZ's knocked-down state is a timer, not a health check. The
uncurable `dragonminez:knockout` effect is driven by `Status.isKnockedDown()` and
the `KnockdownDuration` cooldown, and is only cleared by
`TickHandler.clearExpiredKnockdown()` when that cooldown reaches 0 or by an explicit
`CombatEvent.releaseKnockdown()`. A Senzu bean heals to max through `StatsEvents`,
but never touches the knockout, so the player lies at 100 % HP until the timer ends
(10 s Zenkai drop, 30 s spar/friendly/Baba/Bio knockdown).

Behaviour change (DragonMineZ 2.2.1 defaults → this addon):

- A knocked-down player is woken the moment health reaches full.
- Wake path is DMZ's own `CombatEvent.releaseKnockdown(player, data)`: clears
  `isKnockedDown`, `KnockdownDuration`, `KnockdownInvulnerability`,
  `ZenkaiKnockout` and the KO effect. `KnockdownInvulnerability` is removed too, so
  the player is targetable again as soon as they stand.
- Trigger paths: `LivingHealEvent` at `LOWEST` priority for `heal()` calls (senzu,
  food, teammate heals) and a 10-tick safety scan for heals applied via
  `setHealth()`.
- World-boss knockouts are skipped: `WorldBossManager.isKnockedOut(player)` keeps the
  raid lives/revive flow, and `WorldBossSession.enforceKnockouts` would otherwise
  re-apply the knockout every tick. A normal knockdown (Zenkai/spar/Baba) inside a
  boss fight still wakes at full health, because only the boss-entry knockout is
  tracked as a participant knockout.
- Capture knockdowns are skipped: Majin absorption / Namek assimilation knock the
  target down without setting `KnockdownInvulnerability`, so requiring that marker
  keeps an active capture from being escaped with a senzu.
- Sparking story "party down" needs no special case: it blocks self-item use and
  cancels non-system heals, and re-lays the player each tick.
- Friendly/spar knockdowns, Zenkai drops, Baba temp-return knockouts, Bio
  self-destruct recovery and non-lethal tournament knockouts can now be cut short
  by any full heal. Tournament matches are already resolved when the knockout is
  applied, so this does not change results.

Config: generated `config/dmzko-common.toml` on first launch (common config, no
existing file to migrate):

| Key | Default | Meaning |
|---|---|---|
| `knockout.enabled` | `true` | Master switch for full-health wake |
| `knockout.includeWorldBosses` | `false` | Also clear world-boss knockouts (bypasses raid revives; not recommended) |
| `knockout.includeCaptures` | `false` | Also free capture knockdowns (lets a senzu escape absorption/assimilation) |

Version pin: `mods.toml` requires `dragonminez [2.2.1,2.3.0)`. The addon calls only
public DMZ API (`StatsProvider`, `StatsCapability`, `Status`, `Cooldowns`,
`CombatEvent.releaseKnockdown`, `WorldBossManager.isKnockedOut`), so no mixin and no
refmap are involved. `libs/` is local-only and gitignored, like `dmzki`.

Build (JDK 17; Prism's `java-runtime-gamma` works):

```bash
cd mods/dmzko
JAVA_HOME=<jdk17> ./gradlew build
```

Full game restart required (new mod); `/reload` is not enough.

Retest:

1. Take a sparring/friendly knockdown at 1 HP, eat a Senzu bean — stand up
   immediately, KO icon gone, and confirm you can be hit again at once.
2. If Saiyan: take a lethal hit (Zenkai drop), eat a Senzu — stand up instead of
   waiting the 10 s timer.
3. Enter a world boss, get knocked out, eat a Senzu — stay knocked out until a
   teammate revives you or the fight ends.
4. Optional: knock a target down for Majin absorption / Namek assimilation and
   confirm a Senzu does not free them mid-capture.

---

## 55. Custom race — Ventrue (2026-12-06)

New sibling race `ventrue`, its race-exclusive class `prince`, and the
`dmzventrue` addon that supplies the passive and the racial action.

### Race files

- `config/dragonminez/races/ventrue/stats.json` — new. `classes.race`:
  - base `STR 1 / SKP 2 / RES 3 / VIT 2 / PWR 2 / ENE 3` (total 13)
  - scaling: `STR 0.50`, `SKP 0.75`, `STM 0.80`, `DEF 0.50` (max 0.50),
    `VIT 4.20` (max 4.20), `PWR 0.95`, `ENE 2.00`
  - `baseHp5 4.9` / `hp5VitScaling 0.15`
  - `baseEp5 5.9` / `ep5EneScaling 0.125`
  - `baseSp5 9.5` / `sp5StmScaling 0.07`
  - `tpCostMultiplier 1.0` / `tpGainMultiplier 1.0`
  - Pre-created in the Overhaul separated shape so the first load does not
    replace it with the generic 5/5/5/5/5/5 race default.

- `config/dragonminez/races/ventrue/character.json` — new.
  - `racialSkill = "ventrue"`, `customModel "human"`, `useVanillaSkin true`,
    `defaultBodyType 1` (DragonMineZ human body; body type 0 remains the
    player-skin option), `isLayered true`, human model scaling and body colours.
  - Vampire accents only where they render: `defaultEye1Color #C2182A`,
    `defaultEye2Color #5C0A10`, `defaultAuraColor #7A0A12`.
  - `formSkillsCosts.bloodforms.prices = [24000, 48000, 72000, 110000, 180000]`.

- `config/dragonminez/races/ventrue/forms/bloodforms.json` — new.
  - `groupName = "bloodforms"`, `formType = "bloodforms"`.

| Form | Skill level | STR | SKP | DEF | VIT | PWR | ENE | Energy drain | Health drain | Gate |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---|
| Neonate | 1 | 1.8 | 2.4 | 2.8 | 2.6 | 2.2 | 1.0 | 0.8 | 0.0 | classic_saga:46 |
| Ancilla | 2 | 2.6 | 3.6 | 4.2 | 3.8 | 3.0 | 1.0 | 1.0 | 0.0 | saiyan_saga:12 |
| Elder | 3 | 4.5 | 6.5 | 8.0 | 7.0 | 5.5 | 1.0 | 1.3 | 0.4 | frieza_saga:10 |
| Methuselah | 4 | 9.0 | 13.0 | 16.0 | 14.0 | 11.0 | 1.0 | 1.8 | 0.9 | buu_saga:35 |
| Antediluvian | 5 | 13.0 | 18.0 | 22.0 | 20.0 | 15.0 | 1.0 | 2.8 | 1.2 | top_saga:36 |

  - All forms: `maxCostMultiplier 0.5`, `maxStatsMultiplier 1.08/1.09/1.10/1.10/1.10`,
    `formStackable false`, `transformationAnimation "transf.generic"`.

- `config/dragonminez/classes/prince.json` — new, race-exclusive
  (`exclusiveRaces ["ventrue"]`).
  - Base `1/1/2/1/1/2`, small additive scaling, `tpGainMultiplier 0.1`.
  - Passive: Resource, watches HP, at ≥90% HP grants +10% all outgoing damage
    (`PassiveType 3`, `Type 1`, `Effect 3`, `Value 0.10`, `ResourceType 2`).

- `config/dragonminez/skills.json` — added `"bloodforms"` to `formSkills`
  and a `skills.bloodforms` entry with `costs: []` and
  `allowedRaces: ["ventrue"]`. The first is required for the form-skill
  purchase/level path; the second keeps the group out of other races' FORMS
  menu.

### Addon `dmzventrue` 1.0.0

Source mirrored at `mods/dmzventrue/`. No mixins.

- `VentrueRacialAbility` (DMZ `RacialRegistry`, id `ventrue`):
  - Fortitude: incoming post-mitigation damage × 0.95.
- `VentrueDominate` (Overhaul `CustomRacialSkillRegistry`, id `ventrue`):
  - 20-tick charge, 8-block forward target, line of sight required.
  - Stun 25 ticks, Weakness I 100 ticks, Glowing 100 ticks.
  - Heals the Ventrue for 6% of max HP.
  - 60 s cooldown, persisted across relog via `PersistentRacialCooldown`.
  - No ki cost in v1.
- Dependencies: `dragonminez [2.2.1,2.3.0)` and `dmzrevamp [2.2.4,2.3.0)`,
  both `mandatory=true`, `ordering=AFTER`.

### Integration notes

- Overhaul will rewrite `ventrue/stats.json` into the separated `classes.race`
  shape on load; the file is already in that shape, so the authored values are
  retained.
- Alternate Passives does not handle `ventrue`: it is not one of its six handled
  skill ids and not in its foreign list, so AP contributes nothing to this race.
- Sparking has no origin prologue or home planet for a custom race. The story
  starts at Classic 1 and `Planets.homeOf` falls back to Earth; saga gates still
  work.
- Zero diet does not apply (Namekian/Majin only); normal food.
- Form skill totals 434k TP for all five levels.

### Build / install

```bash
cd mods/dmzventrue
JAVA_HOME=<jdk17> ./gradlew build --no-daemon
```

Copy `build/libs/dmzventrue-1.0.0.jar` into `minecraft/mods/` and fully restart
the game. `/dmzreload` reloads the race config but cannot load a new mod.

### Retest

1. Create a Ventrue; confirm the race appears in the carousel, the Prince class
   is selectable and exclusive, and the stat screen shows the expected base.
2. Buy `bloodforms` level 1; confirm Neonate unlocks, then level 5; confirm
   Antediluvian is gated by `top_saga:36`.
3. Use Dominate on a normal mob: 1 s charge, stun, Weakness, 6% heal, 60 s
   cooldown that survives relog.
4. Check a world boss: stun may be ignored; Weakness should still apply.
5. Compare time-to-kill and damage taken against a Human and a Namekian at the
   same level/form stage.

---

## 56. Ventrue appearance fix — DMZ human body, no tail (2026-12-06)

Two first-launch bugs:

1. **Saiyan tail on a race with `hasSaiyanTail: false`.**
   Cause: base `BoneVisibilityHandler` treats any race that is not
   human/namekian/majin and has no `customModel` as tailed. `customModel ""`
   made `logicKey = "ventrue"`, so the unknown-race branch showed the tail.
   Fix: `character.json → customModel: "" → "human"`. `logicKey` becomes
   `"human"`, `isTaillessModel("human")` is true, and the tail is hidden.
   `hasSaiyanTail` stays `false`.

2. **Player skin instead of the DMZ human body.**
   Cause: `defaultBodyType: 0` is the vanilla player-skin path.
   Fix: `defaultBodyType: 0 → 1`, the DragonMineZ human body texture.
   Body types 0 (player skin), 1 and 2 (DMZ human bodies) remain selectable.
   `useVanillaSkin` stays `true`, so 0 is still an option; it is no longer the
   default.

Existing characters:

- The tail disappears from the render logic as soon as the race config is
  reloaded; no NBT change is needed.
- Body type 0 is migrated to 1 once per player by `VentrueAppearanceFix`
  (tag `dmzventrue_bodytype_migrated`) and synced. The migration does not run
  again, so a later deliberate body-type choice is left alone.

Addon rebuilt: `dmzventrue-1.0.0.jar` now includes `VentrueAppearanceFix`.

Retest:

1. New Ventrue: no tail, DMZ human body and face, red eye defaults.
2. Existing Ventrue: relog; no tail, body becomes type 1 once.
3. Change body type to 0/2 in customization; confirm 0 shows the player skin
   only after re-selecting it, and it is not reset again.

---

## 57. Custom race — Fleshborn (2026-12-06)

New sibling race `fleshborn`, three race-exclusive classes, and the
`dmzfleshborn` addon that supplies the assimilation loop, per-form mastery,
biomass passives, Fleshbeats, and the Alpha gate.

### Race files

- `config/dragonminez/races/fleshborn/stats.json` — new. `classes.race`:
  - base `STR 4 / SKP 1 / RES 3 / VIT 2 / PWR 1 / ENE 1` (total 12)
  - scaling: `STR 0.9375`, `SKP 0.35`, `STM 1.05`, `DEF 0.52` (max 0.52),
    `VIT 5.25` (max 5.25), `PWR 0.50`, `ENE 0.80`
  - `baseHp5 6.8` / `hp5VitScaling 0.235`
  - `baseEp5 3.8` / `ep5EneScaling 0.075`
  - `baseSp5 9.75` / `sp5StmScaling 0.0875`
  - `tpCostMultiplier 1.0` / `tpGainMultiplier 1.0`
  - Pre-created in the Overhaul separated shape so the first load does not
    replace it with the generic 5/5/5/5/5/5 race default.
- `config/dragonminez/races/fleshborn/character.json` — new.
  - `racialSkill = "biomass"`, `customModel "bioandroid_semi"`,
    `useVanillaSkin false`, `hasGender false`, `isLayered true`,
    `defaultBodyType 0`.
  - Body colours `#3B4A2E / #6B1F1F / #1E1E1E`, eye `#D6FF3B`,
    aura `#7CFF4D`.
  - `formSkillsCosts.biomassforms.prices = [18000, 40000, 80000, 150000]`.
- `config/dragonminez/races/fleshborn/forms/biomassforms.json` — new.
  - `groupName = "biomassforms"`, `formType = "biomassforms"`.

| Form | Skill level | STR/SKP/DEF/VIT/PWR | ENE | Energy drain | Max-stat mastery | Model |
|---|---:|---:|---:|---:|---:|---|
| Fleshmass | 1 | 2.0 | 1.0 | 0.8 | 1.10 | `bioandroid_perfect` |
| Devastator | 2 | 4.0 | 1.0 | 1.1 | 1.10 | `bioandroid_ultra` |
| Hive | 3 | 9.5 | 1.0 | 1.7 | 1.20 | `bioandroid_xeno` |
| Alpha | 4 | 18.0 | 1.0 | 2.1 | 1.25 | `bioandroid_xenofp` |

  - All forms: `formStackable true`, `stackDrainMultiplier 2.0`,
    `maxCostMultiplier 0.4`, `instantTransformOnMastery 40`,
    `allowFreeTransformOnMastery 50`, no saga gate.
  - Alpha is additionally gated by 50 lifetime assimilations (addon mixin).

- `config/dragonminez/classes/fleshrunner.json` — new, race-exclusive
  (`exclusiveRaces ["fleshborn"]`). Melee/speed spread; Combo passive on melee
  hits grants up to +15% Speed.
- `config/dragonminez/classes/fleshbrute.json` — new, race-exclusive. Tank
  spread; Resource passive at low HP grants up to +30% Defense (“Behemoth”).
- `config/dragonminez/classes/fleshbrood.json` — new, race-exclusive. Caster
  spread; Simple passive grants +20% HP regeneration.
- `config/dragonminez/skills.json` — added `"biomassforms"` to `formSkills`
  and `skills.biomassforms` with `costs: []` and
  `allowedRaces: ["fleshborn"]`.

### Addon `dmzfleshborn` 0.1.2

0.1.2 rules: absorption is now a finisher. Both player and mob targets must be
at or below **15% HP**, and the target's battle power must be at most **2.0×**
the Fleshborn's BP. Player targets also keep the existing **0.5×** anti-farm
floor. Living-world NPCs are protected by passive/merchant/resident-tag checks
plus an explicit entity-ID list.

0.1.1 fix: the Fleshbeat summon is the DMZ secondary racial action (Descend,
**Alt + Action** by default), not crouch. Crouch + Action is the primary
assimilation. The addon now registers a DMZ `RacialAbility` (`BiomassRacialAbility`,
id `biomass`) whose `onSecondaryActivate` calls `Fleshbeats.summon`; previously
`RacialSecondaryActionC2S` found no ability and did nothing.

Source mirrored at `mods/dmzfleshborn/`. Two mixins:
`TransformationsHelperAlphaGateMixin` (`getNextAvailableForm` and
`getUnlockedForms`) and the client-only `BoneVisibilityTailMixin`
(`BoneVisibilityHandler.isTaillessModel`).

- `BiomassRacialSkill` (Overhaul `CustomRacialSkillRegistry`, id `biomass`):
  - Normal racial action: assimilate a living target within 3 blocks.
  - Descend + racial action (**Alt + Action** by default): summon a Fleshbeat.
- Assimilation:
  - Rejects masters, punch machines, world bosses, party members, protected
    living-world NPCs, targets above **15% HP**, and targets above **2.0×** the
    Fleshborn's BP. Player targets below **0.5×** the Fleshborn's BP are also
    rejected (anti-farm floor).
  - Copies `STR/SKP/PWR/DEF/STM` via Overhaul's capped permanent-bonus helper.
  - Base copy `4%` of the Fleshborn's own base stat per use, `2%` decay per
    prior use, `60` uses, `maxBonusBaseStatRatio 1.0` (+100% base per stat).
  - Heals `15%` max HP (`10%` against players).
  - Grants `+2` mastery to the **active** form on every consume.
- PvP:
  - Player target must be at or below `15%` HP, at least `50%` of the
    Fleshborn's battle power, and at most `2.0×` the Fleshborn's battle power.
  - `1.5%` stat copy, `10%` heal, `+2` biomass, 30-minute per-target cooldown.
  - Target is killed by the Fleshborn; same-party targets are rejected.
- Biomass:
  - Max `9`; each point gives `+1%` STR, `+0.5%` incoming-damage reduction, and
    `+0.05%/s` max-HP regeneration.
  - Hunger after `300 s` without a consume removes one biomass and applies
    Weakness I for `30 s`; at 0 biomass there is no penalty.
  - Post-meal resilience: `10%` incoming-damage reduction for `60 s`.
- Fleshbeats:
  - Cost `3` biomass, max `2`, cooldown `60 s`, lifetime `120 s`; respects the
    DMZ Cell Jr global live cap of 30.
  - Uses `bio_cell_jr` with owner scaling:
    `0.20 + 0.02 × remaining biomass` (≈ `0.32` when summoning at 9 biomass).
  - `10%` owner stat penalty per active beat.
  - Despawn on logout, death, dimension change, lifetime expiry, or
    `/fleshborn beats clear`.
- Alpha gate:
  - `getNextAvailableForm` returns `null` for `alpha` until 50 lifetime
    assimilations; the client uses the synced `BiomassStateS2C` flag.
  - Server is authoritative; the client cannot bypass the gate.
- Commands (permission level 2):
  - `/fleshborn reload`, `/fleshborn info [player]`,
    `/fleshborn biomass <player> <value>`, `/fleshborn uses <player> <value>`,
    `/fleshborn beats clear [player]`.
- Config: `config/dmzfleshborn/biomass.json`. Generated if missing; never
  overwritten. New in 0.1.2: `targetHpThreshold 0.15`,
  `maxTargetBpRatio 2.0`, `player.targetHpThreshold 0.15`, and
  `protectedTargets` (`protectPassiveMobs`, `protectMerchants`,
  `protectResidentTag`, `entityIds`). `/fleshborn reload` re-reads it;
  `/dmzreload` does not.
- Dependencies: `dragonminez [2.2.1,2.3.0)` and `dmzrevamp [2.2.4,2.3.0)`,
  both `mandatory=true`, `ordering=AFTER`. GeckoLib is compile-only.

### Integration notes

- Overhaul rewrites `fleshborn/stats.json` into the separated `classes.race`
  shape on load; the file is already in that shape, so the authored values are
  retained.
- Alternate Passives does not handle `biomass`: it is not one of its six
  handled skill IDs and not in its foreign list, so AP contributes nothing.
- Sparking has no origin prologue or home planet for a custom race. The story
  starts at Classic 1 and `Planets.homeOf` falls back to Earth; saga gates still
  work.
- Zero diet does not apply (Namekian/Majin only); normal food.
- `customModel "bioandroid_semi"` uses the bio-android body/face;
  `useVanillaSkin false` means body type 0 is the bio-android body, not the
  player skin.
- DMZ's `BoneVisibilityHandler.isTaillessModel` only knows human/namekian/majin,
  so a custom race on a bio-android model otherwise shows a Saiyan tail. The
  addon's client mixin marks `bioandroid*`/`janemba*` models tailless.
- Form prices total 288k TP for all four levels; Alpha also requires 50
  assimilations.
- Character slots: assimilation uses and biomass live in player persistent data,
  the same pattern Overhaul uses for the Majin absorption counter. Verify that
  switching characters does not share them; if it does, move the two counters
  into per-character NBT.

### Build / install

```bash
cd mods/dmzfleshborn
JAVA_HOME=<jdk17> ./gradlew build --offline --no-daemon
```

Copy `build/libs/dmzfleshborn-0.1.2.jar` into `minecraft/mods/` and fully
restart the game. `/dmzreload` reloads the race config but cannot load a new
mod.

### Retest

1. Create a Fleshborn; confirm the race appears in the carousel, the bio-android
   body renders without a tail, and the three classes are exclusive.
2. Use the racial action on a mob above 15% HP: rejected. Bring it below 15%
   HP, then consume: stat copy, heal, biomass +1, form mastery +2, cooldown.
3. Buy `biomassforms` levels; confirm Fleshmass/Devastator/Hive unlock and Alpha
   stays hidden until 50 assimilations.
4. Test PvP: same-party rejected, low-BP alt rejected, target above 15% HP
   rejected, target above 2.0× BP rejected, valid target consumed and per-target
   cooldown set.
5. Test living-world NPCs: a Sparking resident/fighter/companion, a DMZ quest
   NPC, trader, villager, and a passive animal are all rejected with the
   protected message. A hostile saga enemy below 15% HP and within 2.0× BP is
   still consumed.
6. Descend + racial action (Alt+G): Fleshbeat spawns, scales with remaining
   biomass, applies the owner penalty, and despawns on logout/expiry.
7. Set `hungerSeconds` to 15 in `dmzfleshborn/biomass.json`, run
   `/fleshborn reload`, and confirm biomass decay + Weakness.
8. Compare time-to-kill and damage taken against a Bio Android and a Namekian
   at the same level/form stage.

---

## 58. Distant Horizons generation stays off after space — dmzdhgenfix 1.0.0 (2026-12-06)

**Symptom:** in singleplayer, distant generation stops after visiting
`dmzsparking:space` and stays off on every planet until the world is re-entered.
Blacklisting the dimension via `DistantHorizons.toml → ignoredDimensionCsv`
does not help.

**Cause:** DMZ Sparking 1.5.1's
`com.yami.dmzsparking.client.DistantHorizonsView` switches Distant Horizons
down while the player is in `dmzsparking:space` or `dmzsparking:ship_interiors`:

- `graphics.renderingEnabled` → DH config `rendererMode`
- `worldGenerator.enableDistantWorldGeneration` → DH config `generatorPlan`

On leaving it calls `clearValue()` on both. That restores the value without
firing the change event DH's `LodRequestModule` needs, so the world generation
queue is never rebuilt and the distant generator stays stopped. DH's
`ignoredDimensionCsv` handler only cancels the render event and adjusts fog, so
a blacklist cannot prevent this.

Evidence (`logs/2026-12-03-7.log.gz`):

```
12:29:12.801  namek => dmzsparking:space
Config [rendererMode]  was set by [jdk.internal.reflect.DirectMethodHandleAccessor] ...
Config [generatorPlan] was set by [jdk.internal.reflect.DirectMethodHandleAccessor] ...
```

**Fix:** new client-only addon `dmzdhgenfix-1.0.0.jar`
(source in `mods/dmzdhgenfix/`). After leaving `space` or `ship_interiors` it
waits a few ticks, then sets DH's generator plan to `DISABLED` and back to the
value in `config/DistantHorizons.toml` on the next tick — the same off → on
transition the DH config screen performs by hand. It is inert when that value
is `DISABLED`, never acts while inside those dimensions, and does not touch
rendering.

No config values changed. A game restart is required to load the jar.

Retest: visit space, return to a planet, and confirm LOD generation resumes
without opening the DH config screen; repeat via a ship interior; then set
`generatorPlan = "DISABLED"` in `DistantHorizons.toml` and confirm the addon
does nothing.

---

## 59. Power sense requires Ki Sense — dmzsensegate 1.0.0 (2026-12-06)

**Symptom:** DMZ Zero's "You feel an immense power to the east" / "You feel X's
power rise to the east" chat lines, the screen-edge arrows and the heartbeat
sound fire for players who never bought DragonMineZ's Ki Sense. Saga fighter and
world boss arrivals use the same channel, so untrained characters get boss
notifications too.

**Cause:** DMZ Zero reads `kisense` only to scale range — it never gates:

```java
// com.dmzzero.sense.PowerSense (also Arrivals.feel)
public static int range(int base, int kiSenseLevel) {
   return kiSenseLevel > 0 ? base * 2 : base;   // no skill → still full base range
}
```

So an untrained player still gets everything at
`[ki.powerSense] range = 160`; the skill only doubles it to 320. The only other
filter is `ratio = 1.5` (battle power), not skill. Every notification — ascent
and arrival — funnels through `PowerSense.notify`, which sends both the chat
component and the `PowerSenseS2C` packet the client uses for the arrow and
heartbeat. The Kami's Lookout crouch-watch is a separate scan
(`KamiWatchS2C`) and never touches `notify`.

DragonMineZ's own Ki Sense HUD (`KiSenseOverlay`, lock-on) already requires the
skill, and Zero's own `KiTrails` requires `KiSenseState.isActive()`, so this was
an inconsistency in Zero rather than intended design.

**Fix:** new common addon `dmzsensegate-1.0.0.jar` (source in
`mods/dmzsensegate/`). Two mixins, no config keys:

| Target (verified against dmzzero-0.18.2.jar) | Injected at | Behavior |
|---|---|---|
| `PowerSense.notify(ServerPlayer,Vec3,IFLjava/lang/String;Z)V` | HEAD, cancel | Suppress chat line + `PowerSenseS2C` arrow + heartbeat when the receiver's `kisense` level is 0. Covers ascents and arrivals; the 4-arg overload delegates here. |
| `KamiWatch.tick(ServerPlayer,J)V` | HEAD, cancel | Stop the Lookout watch from starting (and the "You open your senses to the whole world" line) without `kisense`. A watch already running is allowed to finish, so the client HUD cannot be left stale. |

`dmzsensegate.mixins.json` uses `"required": false` and
`"defaultRequire": 0` with `require = 0` on both injections, so a future DMZ Zero
update that moves these methods degrades to unhooked behavior with a log line
instead of crashing the pack. Both descriptors were confirmed from
`dmzzero-0.18.2.jar` class strings, not just the 0.18.0 decompile tree.

No TOML values changed: `[ki.powerSense] enabled/range/ratio/arrivals`,
`[ki.kamiWatch]` and `[ki.scouters] spikeAlerts` all keep their values. The 2×
range bonus now becomes a real perk instead of a minor tweak.

Scope notes:

- Scouter spike alerts (`Scouters.readsSpikes`) are a separate path and stay
  untouched.
- The client-only `[client] marker` toggle still works on top of this.
- Edge case: an admin stripping `kisense` from a player mid-crouch leaves that
  player's Lookout HUD up until they stand, because the watch is left alone to
  close out normally.
- `Arrivals.feel` stamps its 30 s cooldown after `notify`, so a suppressed
  arrival still consumes the cooldown. Only visible when Ki Sense is bought
  mid-fight.

A game restart is required to load the jar (server-side mixin, not `/reload`).

Retest:

1. Character without `kisense`: transform heavily and let a saga fighter / world
   boss spawn nearby — expect no chat line, no arrow, no heartbeat.
2. Buy `kisense`, repeat — messages return at double range (160 → 320).
3. Crouch still on Kami's Lookout without `kisense` — no "You open your senses"
   line and no watch HUD.
4. A party member with `kisense` standing next to you still gets the messages
   (the gate is per-receiver, not per-source).

---

## 60. Fleshborn and Ventrue space survival — dmzsparking space-free (2026-12-06)

Fleshborn and Ventrue can now float in space without a suit, like Frost Demons
and Majins.

- `config/dmzsparking/space-free.toml` → `[breath] races`:
  `["frostdemon", "majin"]` →
  `["frostdemon", "majin", "fleshborn", "ventrue"]`.
- This is Sparking's free-space survival switch: zero-gravity floating, rising
  out of a planet's sky without a pod/ship, and no stranded set-down.
- The space suit and `/dmzsparking space breath grant` still work for everyone.
- Full restart required; Forge configs are not reloaded by `/reload`.

---

## 61. Better IT: Waypoints/Friends buttons restored on Sparking's transmission page — dmzbetteritmenu (2026-12-06)

Source: `mods/dmzbetteritmenu/` (client-only Forge 1.20.1 addon, no mixins, v1.0.0)

Feedback: with Better Instant Transmission installed you cannot teleport to another
player unless you are partied, even after familiarising yourself with their Ki.

Diagnosis (no config change; three separate mechanisms):

- DMZ BetterIT has **no** party check. `FriendTravelC2S` in `dmzbetterit-1.0.2.jar`
  requires only familiarity (`FriendData.isFamiliarWith`), a loaded target, IT level
  5 (10 cross-dimension), the `TeleportCooldown` and ki (`flyDashKiCost * 5 +
  extraKiCostForDistance`).
- The party gate is DragonMineZ: in `RequestITTargetsC2S`, party members are listed
  unconditionally while everyone else must pass `isValidExternalTarget` — same
  dimension, distance ≤ `instantTransmissionPlayerRangePerLevel` (200) × IT level,
  and battle power inside 0.9×–1.25× of yours (`BP_LOWER_RATIO`/`BP_UPPER_RATIO`,
  hardcoded). `InstantTransmissionTravelToPlayerC2S` repeats the check on travel, so
  the Players tab looks party-only at normal BP spreads.
- BetterIT's own entry point was dead. `ScreenEventHandler` adds **Waypoints** and
  **Friends** via `ScreenEvent.Init.Post` for
  `com.dragonminez.client.gui.InstantTransmissionScreen`, but DMZ Sparking's
  `TransmissionPage.Hook` cancels the `ScreenEvent.Opening` of that screen and swaps
  in `com.yami.dmzsparking.client.menu.frame.TransmissionPage`, so the DragonMineZ
  screen never initialises and the buttons never appear. Familiarisation still
  worked server-side (chat messages), but there was no screen left to travel from.

Changed: new addon only, no config keys and no live config files touched.

- Adds two 11 px page-style buttons (`PlateKit.button`, `SlantButton.Look.PAGE`,
  scale 0.7) to Sparking's transmission page, in the free strip at
  `FrameRules.plates(uiWidth, uiHeight).left().bottom()` — below the page tabs,
  above the page/area bars. Centred: **Waypoints**, **Friends**.
- Buttons open `com.dmzwaypoints.client.gui.WaypointScreen` /
  `com.dmzwaypoints.client.gui.FriendScreen` by class name, so the addon loads and
  does nothing if `dmzbetterit` is missing.
- Re-added on every `ScreenEvent.Init.Post` for that screen, so tab switches
  (`rebuildWidgetsWithoutTransition`) keep them.
- UI dimensions are read reflectively from DragonMineZ' protected
  `ScaledScreen.getUiWidth()/getUiHeight()`.

Deliberately **not** changed: the 0.9×–1.25× external-target BP band and the
200/level range stay as DragonMineZ wrote them; familiarised players are reached
through BetterIT's own travel packet, not through the base list.

Full restart required (new jar). Remove the jar to roll back.

Retest:

1. Open Instant Transmission — expect **Waypoints** and **Friends** buttons between
   the plates and the bottom bars, on every tab of the page.
2. **Friends** → an online player shows as "Not yet familiarized"; hold the
   familiarise key and right-click them for 5 s (no damage, no more than 3 blocks of
   drift) → the entry becomes familiar.
3. Select the familiar entry → **Travel** → you arrive next to them regardless of
   party, battle power or distance (same dimension; cross-dimension needs IT 10).
4. Switch tabs and re-open the page — the buttons must still be there and clickable.
5. **Waypoints** opens the waypoint list; adding one still works.

---

## 62. Yardrat IT trial — rest 20 min → 1 min

Files:

- `config/dmzsparking/training.toml` → `[yardratTrial] restMinutes`

| File | Key | Old | New |
|---|---|---:|---:|
| training.toml | `yardratTrial.restMinutes` | 20 | **1** |

Nothing else changed in the file.

Problem: 20 minutes of forced rest after every passed Pybara trial made the Instant
Transmission ladder a wall-clock gate rather than a practice gate — 49 level-ups
(IT caps at `min(50, instant_transmission cost entries)`) is ~16 h of waiting.

Source (`dmzsparking-1.5.1`, `farworld/YardratTrial.java`):

- rest is written **only on a pass** (`sprung_bestanden` epoch seconds + `restMinutes * 60`);
- a **failed** trial has no lockout, it only costs the attempt;
- rest is recomputed as `passedAt + minutes*60 - now`, so lowering the value also
  shortens any wait already in progress — nobody has to sit out the old 20 minutes.

Because the value is read through `TrainingConfig.yardratRestMinutes()` on every
offer/start, only the number needs to be right; the UI strings that quote the rest
("after_value") follow automatically.

Side effect to watch: IT level is +200 blocks of travel range per level and
cross-dimension travel at level 10, so this converts the ladder into one sitting.
This is a pacing lever, not a power one. Back to 20 (or 5) is a one-value revert;
`0` disables the rest entirely.

Notes:

- `TrainingConfig` is a Forge **COMMON** config (`DMZSparking.java:115`), so a full
  game restart is required. `/reload` does nothing.
- First time `dmzsparking/training.toml` enters this repo, so the whole live file is
  mirrored. It already carried non-default Whis/Beerus timings
  (`signalWindowFirstTicks 40 → 30`, `signalWindowLastTicks 30 → 18`,
  `windupFirstTicks 40 → 16`, `windupLastTicks 30 → 12`) that were live but unmirrored;
  those are unchanged by this pass and are documented in the guide §4.2.

Retest: pass a trial on Yardrat, then talk to Pybara again immediately (expect
`rest` at ~1 minute), wait 60 s and start the next trial. Report whether 1 minute
still feels like it paces anything at all, or whether `0` is the honest setting.

Synced: `DMZ-Rebalance/config/dmzsparking/training.toml` and this file.

---

## 63. Open world — restore encounters; filter them out of HTC training (2026-12-06)

Reverts §52 at the player's request: the random Sparking open-world packs are back.
The HTC training-copy farm is addressed at the training log instead.

File: `config/dmzsparking/openworld.toml`

| Key | Old (§52) | New |
|---|---|---|
| `zones.encounterSeconds` | 0 | **45** |
| `weeklyGoal.goals` | `["outposts=12", "bounties=40"]` | **`["encounters=200", "villains=30", "outposts=12", "bounties=40"]`** |

The file now matches the Sparking defaults again, so
`DMZ-Rebalance/config/dmzsparking/openworld.toml` was removed from the repo.

New addon: `mods/dmzhtcfilter` 1.0.0, built to
`minecraft/mods/dmzhtcfilter-1.0.0.jar`.

How it works (no mixin, no Zero/Sparking compile dependency):

- Sparking's `Foes.add` tags every open-world mob with the persistent key
  `dmzsparking_openworld_foe`.
- Zero's `Training.loggable` already refuses to log a mob carrying
  `dmzzero_rival_shadow`.
- The addon listens to `LivingDeathEvent` at `HIGHEST` and sets
  `dmzzero_rival_shadow` on any dead mob that carries the Sparking key. Zero's
  `Training.onKill` runs at `LOWEST`, so the kill never enters the training log.
- On `PlayerLoggedInEvent` the addon reads `zones.list` from
  `dmzsparking/openworld.toml` with NightConfig, collects the `foes` + `bosses`
  entity ids from every zone line, and removes matching ids from the player's
  `PlayerPersisted.dmzzero.trainingLog`. Existing saves are cleaned on next login.
- Story bosses are not touched: they come from Zero's `sagaBosses` list
  (completed quests), not the training log.

Scope: the marker is shared by every `Foes.add` group, so this covers random
packs, villains, outposts, bounties, and rematches — the broad option chosen by
the player. The Sparking spawn system itself is untouched; those mobs still give
their normal kill TP and open-world wage.

Notes:

- This is a custom addon, so a **full restart** is required. `/reload` will not
  load it or reread the TOML.
- The filter depends on two persistent-data keys: `dmzsparking_openworld_foe`
  (Sparking 1.5.1) and `dmzzero_rival_shadow` (Zero 0.18.2). If either mod
  renames them, the filter must be updated.
- Built with JDK 17 (`java-runtime-gamma`) and ForgeGradle; the jar is
  `dmzhtcfilter-1.0.0.jar`.

Retest: in a rocky biome confirm packs/villains are back; kill one and open the
HTC training menu — it should not appear in the `beaten` section. Confirm a
completed story boss still appears in the saga section, old open-world log
entries are gone after login, and the `encounters` / `villains` weekly goals
progress again.

Synced: `DMZ-Rebalance/mods/dmzhtcfilter/` and this file.

---

## 64. Fleshborn assimilation gate — dmzfleshborn 0.1.5 (2026-12-06)

0.1.5 removes the `fleshborn_assimilation` racial strike entirely and replaces
the old percentage-only HP gate with a shared finisher check for mobs and
players.

### Removed

- `FleshbornStrike`, `StrikeAttackHandlerEndMixin`, strike template
  registration, auto-grant/removal, pending-target tracking, 1 HP clamp, and
  diagnostic strike logging.
- `StrikeAttacks.fleshborn_assimilation` from
  `config/dmzrevamp/customStrikeAttacks.json` and
  `config/dragonminez/techniques.json`.
- `technique.dmzfleshborn.fleshborn_assimilation` lang keys.

### New assimilation gate

For both mobs and players:

```text
eligible = currentHP <= maxHP x 0.10
           OR
           currentHP <= getMeleeDamage() x 2.0
```

- `getMeleeDamage()` is the same value a normal punch uses (STR scaling, form,
  Power Release, weapon attribute).
- Weak targets can be consumed at full HP if two punches would already kill
  them; stronger targets must be broken down to under 10% or two-punch range.
- The BP ceiling is still **2.0x** the Fleshborn's BP.
- Players keep the **0.5x** BP floor and the **30-minute** per-target cooldown.
- Protected living-world NPCs, masters, punch machines, world bosses, party
  members, the 12 s cooldown, and the 60-use/decay/cap rules are unchanged.

### Config

`config/dmzfleshborn/biomass.json`:

- `targetHpThreshold: 0.15 → 0.10`
- `punchKillCount: 2.0` (new)
- `player.targetHpThreshold` removed (shared top-level value is used)
- `player.minBattlePowerRatio 0.5` and `player.perTargetCooldownSeconds 1800`
  retained

The rejection message now reads “The target must be below 10% HP or within two
punches.”

### Retest

1. Full-HP weak mob where two punches would kill: instant assimilation.
2. Full-HP stronger mob: rejected until it is at or below 10% or within two
   punches.
3. The old `fleshborn_assimilation` technique is gone from the technique menu.
4. Player PvP: still requires the 0.5–2.0x BP window, the same 10%/two-punch HP
   gate, and the 30-minute per-target cooldown.
5. Protected NPCs, masters, punch machines, world bosses, and party members are
   still rejected.

---

## 65. Quitting after a fight no longer kills you — combat logout off (2026-12-06)

File: `config/dragonminez/combat.json`

| Key | Old | New |
|---|---|---|
| `killPlayersOnCombatLogout` | `true` | `false` |

Reason: leaving the game after fighting killed the player. DragonMineZ sets an
internal `CombatTimer` cooldown — 200 ticks (10 s) on a player who lands a hit on
another player, 120 ticks (6 s) on a player hit by another player — and then kills
the player on logout while that cooldown is running
(`common/events/ForgeCommonEvents.java:290`, checked again on login at `:264`,
timers set in `server/events/players/combat/CombatEvent.java:358/:434`). The kill
is a `player.kill()`, so there is no warning and no death message that points at it.

There is no config key for the cooldown length, so the flag is the only lever. It
was the only logout-kill found anywhere in the pack: a scan of every jar in
`mods/` for classes that both handle `PlayerLoggedOutEvent` and call the player
kill method matched only `dragonminez-2.2.1.jar` (`ForgeCommonEvents`, `TickHandler`).

Side effects: none on damage, HP, forms, mitigation, drains or PvP rewards. The
anti-combat-log punishment is gone, but disconnects are still handled where it
matters — DMZ Zero's duels record a `LOGGED_OUT` loss, Sparking's arena eliminates
the disconnected side, and Sparking's story `PartyDown` already removed this timer
so downed players were spared.

### Retest

1. Fight anything, then quit within ~10 s of the last hit.
2. Rejoin: alive, at the same place, no death screen, no Otherworld trip.
3. Fight again, hit another player (duel/spar), quit immediately: still alive on
   rejoin, and the duel/arena still books the disconnect as a loss.

Restart (or rejoin the world) for the config to reload.

---

## 66. Character slots raised to 8; per-character persistent data fixed — dmzslotspersistfix 1.0.0 (2026-12-06)

### 66.1 Character slot limit

File: `config/dmzcharacterslots/config.json`

| Key | Old | New |
|---|---|---|
| `defaultMaxSlots` | `2` | `8` |
| `groupMaxSlots.vip` | `3` | `10` |
| `groupMaxSlots.vip+` | `5` | `12` |

Reason: the pack only had two character slots. LuckPerms is not installed, so
`defaultMaxSlots` is the effective limit; the group values were raised so they
stay useful if LuckPerms is ever added. Apply with `/dmzchar reload` (permission
level 2); no restart needed. Existing characters are untouched.

### 66.2 Persistent data leak on character switch

New addon: `mods/dmzslotspersistfix` 1.0.0 (source mirrored under
`DMZ-Rebalance/mods/dmzslotspersistfix`, jar copied to `minecraft/mods/`).

Problem: DMZ Character Slots snapshots the whole player with
`ServerPlayer#saveWithoutId` and restores it with `ServerPlayer#load`. Forge's
`load` only replaces a player's persistent data when the saved tag contains
`ForgeData`. A brand-new character's blank snapshot has no `ForgeData`, so the
previous character's persistent data survived the restore and was then saved
into the new character.

Observed: every character on one account carried the same
`ForgeData.dmzsparking_gravity` (`value: 10.0`, `gameTime: 192684`) and the same
meditation counters, even characters created days apart. This affects gravity
mastery, meditation, absorption, Zero forms and custom addon counters
(`dmzfleshborn_*`), not just gravity.

Fix: a mixin on
`com.inmopx.dmzcharacterslots.snapshot.PlayerSnapshotService#restore` clears the
live player's persistent data at `HEAD`. `load` then installs the target
snapshot's `ForgeData` when it has one, and a blank character starts clean.
`require = 1` makes a future Character Slots update fail loudly instead of
silently reintroducing the leak.

Migration: the fix only prevents new leaks. Characters that already inherited a
value keep it in their snapshot. Reset a polluted character in game while it is
active, for example:

```
/dmzsparking gravity mastery @s 1
```

In the current `world` save, Plagu (Majin, oldest character) keeps its
legitimate 10 g; Gooby (Fleshborn) inherited it and should be reset.

Full game restart required for the new mod. `/dmzchar reload` only reloads the
slot limit.

### Retest

1. `/dmzchar list`; create characters up to 8.
2. Create a brand-new character: `/dmzsparking gravity status @s` starts at
   1 g, not the previous character's level.
3. Train one gravity stage on character A, switch to B and back: A keeps its
   value, B does not inherit it.
4. Repeat for meditation/absorption if desired — the fix is generic persistent
   data, not a gravity special case.

---

## Validation

```bash
find config -name '*.json' -print0 | xargs -0 -n1 jq empty
```

Full game restart required for these changes; `/reload` is not enough.
