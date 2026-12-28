# Ships

Illager ships sail the ocean: single ships in any ocean, and whole fleets in deep ocean. They carry pillagers, vindicators and chests, with maps that lead to outposts and woodland mansions. Illagers that fall into the water climb into a boat and come after you.

This is a port of [Ships by EMD](https://modrinth.com/datapack/ships), which stops at Minecraft 1.21.4. Apache 2.0 licence, unchanged.

## Install
- **Fabric:** put the jar in `mods`. It needs Fabric API.
- **Without mods:** put the datapack zip in the world's `datapacks` folder.

It only has to be on the server. Ships generate in new chunks, so sail somewhere you haven't been.

## Settings
Run `/function ships:gamerules` as an operator and click a setting: how many boats illagers may use, whether they patrol, and whether fleet crews despawn.

## What changed in the port
- Works with Minecraft 26.4: loot tables, predicates, treasure maps and the clickable settings use the new formats.
- Illagers use boats again. A boat now only counts a player as its driver, so the original takes every illager's boat for an empty one and removes it.
- The ships, their loot and the settings are the same.
