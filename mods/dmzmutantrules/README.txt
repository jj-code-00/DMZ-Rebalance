DMZ Mutant Rules
================

Server/common addon for DMZ Horizons.

Changes two DragonMineZ mutant behaviours:

1. Mutants are rolled only when the character is created. The periodic
   lottery (`MutantManager.runLottery`) is cancelled.

2. The creation roll is independent per character. The global
   `mutant.maxHolders` cap no longer stops later characters from rolling.

3. Mutants can no longer borrow legendary forms above their real
   `legendaryforms` skill level. A full/active rage meter no longer counts as
   a free skill level. Rage, its power bonus, TP/mastery bonuses and the rest
   of the mutant kit are unchanged.

Config: `config/dmzmutantrules-common.toml`

    [mutant]
    rollOnlyOnCreation = true
    independentCreationRoll = true
    allowLegendaryBorrow = false

Build with JDK 17 against `libs/dragonminez-2.2.1.jar`:

    ./gradlew build

Install `build/libs/dmzmutantrules-1.0.0.jar` into `minecraft/mods/`.
Full game restart required.
