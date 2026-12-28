# Minecraft ports

Open-source Minecraft mods and datapacks for the current version of the game. Each one keeps its original licence and links to the original project.

| Port | Original | Minecraft | What it does |
|---|---|---|---|
| [AnyTag](mods/anytag) | [Blatko1](https://github.com/Blatko1/anytag) | 26.4 to 26.4.1, Fabric, NeoForge or datapack | Floating names on any block |
| [Better Lush Caves](mods/better-lush-caves) | [EMD](https://modrinth.com/datapack/better-lush-caves) | 26.4 to 26.4.1, Fabric, NeoForge or datapack | More plants, ponds and bee nests in lush caves |
| [Book of Experience](mods/book-of-experience) | [PuckiSilver](https://github.com/PuckiSilver) | 26.4 to 26.4.1, Fabric, NeoForge or datapack | A book that keeps your experience |
| [ClearDespawn](mods/clear-despawn) | [StrikerRocker](https://github.com/StrikerRockers-Mods/ClearDespawn) | 26.4 to 26.4.1, Fabric | Dropped items blink before they despawn |
| [Keep Some Inventory](mods/keep-some-inventory) | [PuckiSilver](https://github.com/PuckiSilver/KeepSomeInventory) | 26.4 to 26.4.1, Fabric, NeoForge or datapack | You keep weapons, tools and armor when you die, the rest drops |
| [Let Sleeping Dogs Lie](mods/let-sleeping-dogs-lie) | [iChun](https://github.com/iChun/LetSleepingDogsLie) | 26.4 to 26.4.1, Fabric or NeoForge | Sitting dogs lie down after a while |
| [Mob Captains](mods/mob-captains) | [PuckiSilver](https://github.com/PuckiSilver/MobCaptains) | 26.4 to 26.4.1, Fabric, NeoForge or datapack | Rare, stronger mobs that drop special gear |
| [Ships](mods/ships) | [EMD](https://github.com/EMD0123/Ships) | 26.4 to 26.4.1, Fabric, NeoForge or datapack | Illager ships and fleets on the ocean, illagers in boats |
| [Trims Expanded](mods/trims-expanded) | [Omniv](https://modrinth.com/datapack/trims-expanded) | 26.4 to 26.4.1, Fabric | 16 more armor trim materials, 9 more patterns, trims on elytra |
| [Unwrecked Ships](mods/unwrecked-ships) | [Wpgradford and WightofShadows](https://modrinth.com/datapack/unwrecked-ships) | 26.4 to 26.4.1, Fabric, NeoForge or datapack | Whole ships to find on the ocean |
| [Withering Heights](mods/withering-heights) | [sleeptalker](https://modrinth.com/datapack/withering-heights) | 26.4 to 26.4.1, Fabric, NeoForge or datapack | A wither fight with new attacks and a second phase |

## Updating your own datapack
`python3 tools/upgrade_datapack.py path/to/datapack` rewrites loot tables, predicates, item modifiers, advancements and chat text to the format of 26.4 (data pack format 129). Files that are already up to date stay as they are.

`python3 tools/upgrade_worldgen.py path/to/datapack` does the same for world generation: features, placed features and structure processors.

Bug reports and port requests: [issues](https://github.com/flintglade-tools/minecraft-ports/issues).
