DMZ Ki Cooldown
===============

Common Forge 1.20.1 addon for DragonMineZ 2.2.1.

- Every ki attack's cooldown is replaced at runtime with `cooldownTicks`
  (default 2 ticks = 0.1 s).
- The redundant cooldown upgrade is hidden in the technique UI and rejected
  server-side.
- Existing cooldown levels no longer count toward the XP cost of other upgrades.
- Custom (non-predefined) ki techniques get an extra damage multiplier that
  does not increase their ki cost.

Config: `config/dmzki-common.toml`

  [ki]
  cooldownTicks = 2
  disableCooldownUpgrades = true
  excludeCooldownLevelFromUpgradeCount = true
  customDamageMultiplier = 1.5

The charge multiplier still applies: a 2-tick base becomes 2-4 ticks at full
charge. 0 means the server-enforced minimum of 1 tick.

Build:
  JAVA_HOME=<jdk17> ./gradlew build

The mixin annotation processor needs `dragonminez-2.2.1.jar` in `./libs`.
That jar is a local build input and is not committed.
