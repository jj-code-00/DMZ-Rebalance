DMZ Fleshborn
=============

Server-side Forge 1.20.1 addon for the `fleshborn` custom race. It does not
modify DragonMineZ, Overhaul, or any existing jar.

What it adds
------------
- Overhaul racial action `biomass`:
  - Normal use: assimilate a living target within 3 blocks.
  - Descend + use (Alt + Action by default): summon a Fleshbeat from stored biomass.
- Permanent assimilation growth, capped and decayed per use.
- Assimilation is a finisher: targets must be at or below 10% HP **or** within
  two punches (2x the Fleshborn's melee damage), and within 2.0x battle power.
  This applies to both mobs and players.
- Players additionally need at least 0.5x the Fleshborn's battle power and are
  limited by a 30-minute per-target cooldown.
- Living-world NPCs (residents, fighters, companions, quest NPCs, traders,
  villagers, passive animals) are protected from assimilation.
- Per-active-form mastery from assimilation.
- Biomass passives (melee, damage reduction, regeneration) and hunger.
- Post-meal resilience.
- Alpha form gate: 50 lifetime assimilations.
- Admin commands under `/fleshborn`.

The race, classes, forms and `skills.json` entry live in the instance's
`config/` tree and are mirrored to `DMZ-Rebalance/config/`.

Build
-----
1. Put the production jars in ./libs:
   - dragonminez-2.2.1.jar
   - dmzrevamp-2.2.4.jar
   - geckolib-forge-1.20.1-4.8.6.jar (compile-only)
2. Use JDK 17:
   export JAVA_HOME=/path/to/jdk-17
   export PATH="$JAVA_HOME/bin:$PATH"
3. Run:
   ./gradlew build --offline --no-daemon
4. The jar is in build/libs/dmzfleshborn-0.1.5.jar.

Runtime
-------
Copy the jar into the instance's mods/ folder and fully restart the game
(a new mod cannot be loaded by /reload). Remove the jar to roll back; no other
files are touched.

Config
------
`config/dmzfleshborn/biomass.json` is generated if missing and never
overwritten. Reload it with `/fleshborn reload`; `/dmzreload` does not touch it.
