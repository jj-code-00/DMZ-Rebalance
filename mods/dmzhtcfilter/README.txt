DMZ HTC Filter
==============

Server-side Forge 1.20.1 addon. It does not modify Zero, Sparking or any
existing jar.

Why it exists
-------------
Sparking's open-world zones spawn level-matched packs near the player. Kills
are logged by Zero's HTC training system (Training.onKill -> Training.loggable)
and become refightable training copies. The user wants the random spawns to
stay in the world, but not in the HTC training menu.

How it works
------------
- Sparking tags every mob from Foes.add with the persistent key
  "dmzsparking_openworld_foe".
- Zero's Training.loggable refuses to log a mob carrying
  "dmzzero_rival_shadow".
- This addon sets "dmzzero_rival_shadow" on a dead open-world foe at
  LivingDeathEvent HIGHEST. Zero logs at LOWEST, so the kill never enters the
  training log.
- On PlayerLoggedInEvent, it reads the [zones] list from
  dmzsparking/openworld.toml and removes matching entity ids from the player's
  PlayerPersisted.dmzzero.trainingLog. Old saves clean up automatically.
- Story bosses come from Zero's sagaBosses list (completed quests), not the
  training log, so they remain available.

Scope
-----
The marker is shared by every Foes.add group, so the filter covers random
packs, villains, outposts, bounties and rematches. It does not touch the
Sparking spawn system itself.

Deploy
------
Build with ./gradlew build, then drop build/libs/dmzhtcfilter-1.0.0.jar into
the instance's mods/ folder and restart. /reload is not enough.
