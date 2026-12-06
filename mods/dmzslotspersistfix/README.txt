DMZ Slot Persistent Data Fix
============================

Server-side compatibility fix for DMZ Character Slots (dmzcharacterslots).

Problem
-------
Character Slots snapshots the whole player with saveWithoutId() and restores
it with load(). Forge only replaces a player's persistent data when the saved
tag contains "ForgeData". A brand-new character's blank snapshot has no
ForgeData, so the previous character's persistent data survives the load.

Observed symptoms: a new character starts with the previous character's
gravity mastery, meditation counters, absorption state, Zero forms or custom
addon counters. Those values are then saved into the new character's snapshot.

Fix
---
Mixin into
com.inmopx.dmzcharacterslots.snapshot.PlayerSnapshotService#restore and clear
the live player's persistent data at HEAD. load() then installs the snapshot's
ForgeData when present, and a blank character starts clean.

This is a targeted fix for a third-party mod bug. If DMZ Character Slots
changes the restore method, the mixin uses require = 1 and will fail loudly at
startup instead of silently reintroducing the leak.

Install
-------
1. Place the matching DMZCharactersPlus jar in libs/ (gitignored, compile
   validation only): libs/DMZCharactersPlus-1.0.0.jar
2. Build with JDK 17: ./gradlew build --offline
3. Copy build/libs/dmzslotspersistfix-1.0.0.jar into minecraft/mods/
4. Fully restart the game (new mod, not /reload).

Already-polluted characters keep their copied values; reset them in game (for
example /dmzsparking gravity mastery @s 1).
