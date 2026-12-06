DMZ Ventrue
============

Forge 1.20.1 addon for DragonMineZ 2.2.1 + DMZ: Overhaul 2.2.4. It registers
the racial package for the custom `ventrue` race. No mixins.

What it registers
-----------------
1. `VentrueRacialAbility` (DMZ `RacialRegistry`, id `ventrue`)
   Passive Fortitude: incoming post-mitigation damage is multiplied by 0.95.

2. `VentrueDominate` (Overhaul `CustomRacialSkillRegistry`, id `ventrue`)
   Active Dominate, one second charge, 8 block forward target:
   - Stun 25 ticks (1.25 s)
   - Weakness I for 100 ticks (5 s)
   - Glowing for 100 ticks
   - Heal the Ventrue for 6% of max HP
   - 60 second cooldown, persisted across relog
   - No ki cost in v1

The race config must point at the same id:
`config/dragonminez/races/ventrue/character.json -> "racialSkill": "ventrue"`.

Appearance
----------
`character.json` uses `customModel: "human"` and `defaultBodyType: 1`, so the
race uses the DragonMineZ human body and face instead of the vanilla player
skin and does not inherit the base game's unknown-race tail fallback.
`VentrueAppearanceFix` migrates an existing body type 0 to 1 once per player
(persistent tag `dmzventrue_bodytype_migrated`) and syncs it.

Build
-----
1. Put the production jars in ./libs:
   - dragonminez-2.2.1.jar
   - dmzrevamp-2.2.4.jar
2. Use JDK 17:
   export JAVA_HOME=/path/to/jdk-17
   export PATH="$JAVA_HOME/bin:$PATH"
3. Run:
   ./gradlew build --no-daemon
4. The jar is in build/libs/dmzventrue-1.0.0.jar.

Runtime
-------
Copy the jar into the instance's mods/ folder and restart the game; a new mod
cannot be loaded by /reload. Remove the jar to roll back. The race config lives
under config/dragonminez/races/ventrue/ and is not touched by the addon.

Dependencies are mandatory and ordered AFTER:
- dragonminez [2.2.1,2.3.0)
- dmzrevamp   [2.2.4,2.3.0)
