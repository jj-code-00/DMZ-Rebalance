DMZ Lock-On Party Filter
========================

Client-only Forge 1.20.1 mixin addon. It does not modify DragonMineZ,
Overhaul, Sparking, or any existing jar.

Why it exists
-------------
DMZ Sparking owns lock-on: LockOnAcquireMixin cancels dragonminez's
LockOnEvent.toggleLock, and SparkingLockOn.rank() builds the target ring that
both the lock key and the Alt+Z cycle use. rank() only filters by ki-sense
visibility and canHitEntity, so a party member standing in the cone can outscore
the mob or boss you are fighting and steal the lock.

This addon filters the ranked list at RETURN: players in your synced party are
dropped while party PvP is off. With party PvP enabled they stay targetable, so
same-party duels still work. Nothing else is touched (ki sense, scouter,
friendly-fire rules, server logic).

Note: lock-on also feeds tap Instant Transmission, so a teammate is no longer a
tap-IT destination. The hold-500 ms IT target menu still lists party members.

Build
-----
1. Put these two production jars in ./libs:
   - dragonminez-2.2.1.jar
   - dmzsparking-1.5.1.jar
2. Use JDK 17:
   export JAVA_HOME=/path/to/jdk-17
   export PATH="$JAVA_HOME/bin:$PATH"
3. Run:
   ./gradlew build --no-daemon
4. The jar is in build/libs/dmzlockonparty-1.0.1.jar.

Runtime
-------
Copy the jar into the instance's mods/ folder and restart the game.
Remove the jar to roll back; no other files are touched.
