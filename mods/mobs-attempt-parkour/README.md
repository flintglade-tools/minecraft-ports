# Mobs Attempt Parkour

Zombies, skeletons, creepers and other mobs jump over gaps to get to you. They also jump over water, lava, fire and campfires.

Slow mobs can't jump far. A zombie clears one block, a baby zombie two.

Zombies, zombie villagers, zombified piglins, silverfish, endermites, endermen, skeletons, wither skeletons, spiders, cave spiders, pillagers, vindicators, illusioners, witches, iron golems and creepers can do it. They don't plan ahead, so a long row of jumps is still safe from most of them.

## Settings
Add or remove mobs in `config/mobs_attempt_parkour/config.json`, then restart. A lower `priority` puts jumping before the other things that mob does.

## Install
Needs Fabric and Fabric API. It only has to be on the server.

## Changed from the original
- It no longer needs Fabric Language Kotlin or Maelstrom Library. An old settings file still works.
- Mobs also jump properly below height 0.
- Looking for a jump takes less of the server's time.

## Credit
[Mobs Attempt Parkour by Barribob](https://github.com/miyo6032/mobs-attempt-parkour), brought to Minecraft 26.4. Public domain (CC0), like the original.
