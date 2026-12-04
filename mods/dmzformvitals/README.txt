DMZ Form Vitals
===============

Server-side Forge 1.20.1 mixin addon. It does not modify DragonMineZ,
Overhaul, or any existing jar.

Why it exists
-------------
DragonMineZ 2.2.1 applies a form's vitMultiplier to max health through the
"DMZ Health Bonus" attribute modifier in
com.dragonminez.server.events.players.StatsEvents#applyHealthBonus.

- Transforming up: StatsData#restoreMultiplierGains adds the max-health gain
  to current health, so the bar moves toward full and never dips.
- Descending: nothing scales current health. On the next player tick the
  modifier shrinks and vanilla only clamps current health down to the new max,
  so the health percentage jumps up - often to 100 %.

This addon wraps applyHealthBonus with a mixin. When the max health falls it
sets current health to the same percentage of the new max. Transforming is not
touched. This covers manual descend, stack-form descend, right-click revert to
base, upkeep auto-drop and scripted/quest form removal, all through one hook.

Current health is clamped to [1, newMax] and the hook does nothing for dead
players. There is a <= 1 tick delay, because the attribute is refreshed on the
player tick; that is the same tick that used to apply the free clamp.

Build
-----
1. Put the production jar in ./libs:
   - dragonminez-2.2.1.jar
2. Use JDK 17:
   export JAVA_HOME=/path/to/jdk-17
   export PATH="$JAVA_HOME/bin:$PATH"
3. Run:
   ./gradlew build --no-daemon
4. The jar is in build/libs/dmzformvitals-1.0.0.jar.

Runtime
-------
Copy the jar into the instance's mods/ folder and restart the game
(a new mod cannot be loaded by /reload). Remove the jar to roll back; no other
files are touched.
