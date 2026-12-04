DMZ Ki Sense Fix
================

Client-only Forge 1.20.1 mixin addon. It does not modify DragonMineZ, Overhaul,
or any existing jar.

Why it exists
-------------
Overhaul's client Ki Sense renderer and scan call
AccurateMobBattlePowerCalculator.calculateCurvedBattlePowerExact(entity),
which rebuilds a mob's BP from the client entity's attributes. For
quest-spawned saga enemies those client-side attributes can lag behind the
server, so the HUD shows a value that disagrees with the scouter.

The server already publishes the authoritative value in the entity's
BATTLE_POWER data field (the value ScouterHUD reads). This addon intercepts
that calculator on the client and returns the synced field instead.

Build
-----
1. Put these two production jars in ./libs:
   - dragonminez-2.2.1.jar
   - dmzrevamp-2.2.4.jar
2. Use JDK 17:
   export JAVA_HOME=/path/to/jdk-17
   export PATH="$JAVA_HOME/bin:$PATH"
3. Run:
   ./gradlew build --no-daemon
4. The jar is in build/libs/dmzkisensefix-1.0.0.jar.

Runtime
-------
Copy the jar into the instance's mods/ folder and restart the game.
Remove the jar to roll back; no other files are touched.
