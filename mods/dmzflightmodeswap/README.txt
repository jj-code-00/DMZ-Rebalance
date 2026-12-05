DMZ Flight Mode Swap
====================

Client-only Forge 1.20.1 addon. It does not modify DragonMineZ, Overhaul, or
any existing jar.

Policy
------
- Flight always starts in Combat mode.
- Double-tap Sprint (currently Left Shift) and keep holding it to enter Search.
- Release Sprint (or open a menu, or leave flight) to return to Combat.
- Search cannot be entered any other way. Alt+F and the radial Flight Mode node
  are cancelled client-side, and Combat is re-asserted every tick while Search is
  not held.
- If you fall during a ki clash, flight activates automatically once (if you
  have fly + kicontrol). It stays on until you toggle it off; manually turning
  it off during the same clash is respected.

Implementation
--------------
- SprintModeSwapEvents: tick state machine, 275 ms double-tap window, 100 ms
  minimum hold before Search engages, 500 ms request retry guard.
- AntiFallFlight: tick handler that activates flight once per ki clash when
  falling (fallDistance >= 0.5). Lock-on and strike clashes are not triggers.
- NetworkHandlerModePacketMixin: cancels FlightModeC2S packets not sent by this
  mod, which neutralises the Alt+F combo and the radial Flight Mode node.
- FlySkillEventModeMessageMixin: drops DragonMineZ's "mode switched (Alt + F)"
  action-bar line. The mod sends its own "Combat" / "Search (hold Sprint)" line.

Client-side invariant: on a dedicated server a modified client could still send
FlightModeC2S directly. Single-player and normal clients are covered.

Pairing
-------
The pack's combat.json is tuned for Combat being the default:
combatFlyBaseSpeed 0.1 -> 0.2, combatFlySprintSpeed 0.2 -> 0.35,
combatFlyImpulseCooldownTicks 25 -> 15.

Build
-----
1. Put the production jar in ./libs:
   - dragonminez-2.2.1.jar
2. Use JDK 17:
   export JAVA_HOME=/path/to/jdk-17
   export PATH="$JAVA_HOME/bin:$PATH"
3. Run:
   ./gradlew build --no-daemon
4. The jar is in build/libs/dmzflightmodeswap-1.2.1.jar.

Runtime
-------
Copy the jar into the instance's mods/ folder and restart the game.
Remove the jar to roll back; no other files are touched.
