DMZ Ground Flight
=================

Client-only Forge 1.20.1 mixin addon. It does not modify DragonMineZ,
Overhaul, or any existing jar.

Why it exists
-------------
DragonMineZ's Fly skill refuses to start while you are standing on the ground.
Pressing Fly on the ground sets a pending activation, waits 250 ms, forces a
jump, and only sends the activation packet once you are airborne and falling.
The movement handler also cancels flight the moment onGround() is true, so an
instant activation would be switched off on the next tick anyway.

This addon redirects every onGround() check inside FlySkillEvent so the flight
handler treats the player as airborne:

- Fly activates immediately on the ground (no 250 ms wait, no jump).
- Search flight hovers at ground level and can move along it.
- Landing no longer cancels flight; press Fly again to stop. That is deliberate,
  because the ground-started hover must stay on to be usable.

Combat flight is untouched.

Build
-----
1. Put the production jar in ./libs:
   - dragonminez-2.2.1.jar
2. Use JDK 17:
   export JAVA_HOME=/path/to/jdk-17
   export PATH="$JAVA_HOME/bin:$PATH"
3. Run:
   ./gradlew build --no-daemon
4. The jar is in build/libs/dmzgroundflight-1.0.0.jar.

Runtime
-------
Copy the jar into the instance's mods/ folder and restart the game.
Remove the jar to roll back; no other files are touched.
