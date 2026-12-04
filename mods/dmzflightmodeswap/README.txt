DMZ Flight Mode Swap
====================

Client-only Forge 1.20.1 addon. It does not modify DragonMineZ, Overhaul, or
any existing jar. No mixins, no refmap.

Why it exists
-------------
DragonMineZ switches flight mode with Second Function + Fly (Alt+F by default)
or the radial menu. This addon adds a faster in-combat trigger: double-tap the
Sprint key while flying to swap between Search and Combat flight.

- Works only while the Fly skill is active. Double-tapping Sprint on the ground
  does nothing and never starts flight.
- Sends DragonMineZ's own FlightModeC2S packet, so the server still validates
  the switch and the normal mode-change action-bar message appears.
- Follows the Sprint keybind (currently Left Shift in the instance).
- The existing Alt+F binding still works.

Important: while CombatFlyLock is active (8 s after taking damage in the stock
config), switching back to Search is rejected by the server. Pair this addon
with a shorter combatFlyLockSeconds (or no auto-switch) in combat.json.

Build
-----
1. Put the production jar in ./libs:
   - dragonminez-2.2.1.jar
2. Use JDK 17:
   export JAVA_HOME=/path/to/jdk-17
   export PATH="$JAVA_HOME/bin:$PATH"
3. Run:
   ./gradlew build --no-daemon
4. The jar is in build/libs/dmzflightmodeswap-1.0.0.jar.

Runtime
-------
Copy the jar into the instance's mods/ folder and restart the game.
Remove the jar to roll back; no other files are touched.
