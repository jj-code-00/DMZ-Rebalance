DMZ Distant Horizons Generation Fix
===================================

Client-only Forge 1.20.1 addon. It does not modify DMZ Sparking, Distant
Horizons, or any existing jar. It has no compile-time dependency on either mod;
all Distant Horizons calls are reflective.

Why it exists
-------------
DMZ Sparking 1.5.1 ships
com.yami.dmzsparking.client.DistantHorizonsView, a client tick handler that
switches Distant Horizons down while the player is in dmzsparking:space or
dmzsparking:ship_interiors:

  graphics.renderingEnabled                 -> written to DH "rendererMode"
  worldGenerator.enableDistantWorldGeneration -> written to DH "generatorPlan"

On leaving those dimensions it calls clearValue() on both. That restores the
config value but does not produce the change event Distant Horizons needs to
rebuild its world generation queue, so distant generation stays stopped for the
rest of the session on every planet. Restarting the world or toggling "Distant
Generation" in the DH config screen fixes it until the next space/ship trip.

Evidence (logs/2026-12-03-7.log.gz):

  12:29:12.801  namek => dmzsparking:space
  Config [rendererMode]  was set by [jdk.internal.reflect.DirectMethodHandleAccessor] ...
  Config [generatorPlan] was set by [jdk.internal.reflect.DirectMethodHandleAccessor] ...

What it does
------------
On a client tick (Priority.LOWEST, so after Sparking's handler), when the
dimension changes from dmzsparking:space or dmzsparking:ship_interiors back to
a normal dimension:

1. Read the player's real plan from config/DistantHorizons.toml
   (generatorPlan). If it is DISABLED, do nothing at all.
2. Wait a few ticks so Sparking's clearValue() has settled.
3. Set the DH generator plan to DISABLED, then back to the configured plan on
   the next tick. This is the same off -> on transition the DH config screen
   performs by hand, which is known to restart generation.

It never re-enables Distant Horizons while the player is inside space or a ship
interior; Sparking's behaviour there is left intact. Rendering config is not
touched.

Build
-----
Use JDK 17:

  export JAVA_HOME=/path/to/jdk-17
  export PATH="$JAVA_HOME/bin:$PATH"
  ./gradlew build --no-daemon

The jar is in build/libs/dmzdhgenfix-1.0.0.jar.

Runtime
-------
Copy the jar into the instance's mods/ folder and restart the game.
Remove the jar to roll back; no other files are touched.
