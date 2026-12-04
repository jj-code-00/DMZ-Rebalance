# Current balance changes

Snapshot of the live config state in `DMZ Horizons/minecraft/config/` as of
2026-12-03. Values below are the files copied into `config/` in this repository.

The earlier `dmz-balance-changes-20261203.zip` described a ×7 HP pass
(`custom_BP` weight `0.035714`). The live files have since moved to **×3.5 HP with
flattened `*_scaling_max` curves** and `custom_BP` weight `0.07142857`; this document
reflects the live state, not the zip.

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

`DEF_scaling` itself is unchanged.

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

## Validation

```bash
find config -name '*.json' -print0 | xargs -0 -n1 jq empty
```

Full game restart required for these changes; `/reload` is not enough.
