# Minecraft ports

Open-source Minecraft mods that stopped at an older version, brought to the current one. Each port keeps the original licence and credits, and links to the original project.

| Port | Original | Minecraft | What it does |
|---|---|---|---|
| [ClearDespawn](mods/clear-despawn) | [StrikerRocker](https://github.com/StrikerRockers-Mods/ClearDespawn) | 26.4 to 26.4.1, Fabric | Dropped items blink before they despawn |
| [Keep Some Inventory](mods/keep-some-inventory) | [PuckiSilver](https://github.com/PuckiSilver/KeepSomeInventory) | 26.4 to 26.4.1, Fabric or datapack | You keep weapons, tools and armor when you die, the rest drops |
| [Mob Captains](mods/mob-captains) | [PuckiSilver](https://github.com/PuckiSilver/MobCaptains) | 26.4 to 26.4.1, Fabric or datapack | Rare, stronger mobs that drop special gear |
| [Ships](mods/ships) | [EMD](https://github.com/EMD0123/Ships) | 26.4 to 26.4.1, Fabric or datapack | Illager ships and fleets on the ocean, illagers in boats |

Every build is started in a real client by the tests in `src/gametest`, which check that the feature works in a world.

## Updating your own datapack
`python3 tools/upgrade_datapack.py path/to/datapack` rewrites loot tables, predicates, item modifiers, advancements and chat text to the format of 26.4 (data pack format 129). It leaves files alone that are already up to date, which is tested on all 3,395 files of that kind in the game itself.

Bug reports and port requests: [issues](https://github.com/flintglade-tools/minecraft-ports/issues).
