# ClearDespawn

Dropped items blink during their last seconds, so you can see what is about to vanish and grab it in time. It runs on the client only and works on any server.

This is a port of [ClearDespawn by StrikerRocker](https://github.com/StrikerRockers-Mods/ClearDespawn), which stops at Minecraft 1.21.1. MIT licence, unchanged.

## Settings
Open them from Mod Menu, or edit `config/cleardespawn.toml`.

| Setting | Default | Meaning |
|---|---|---|
| `flashStartTime` | 20 | Seconds before despawning when the blinking starts |
| `despawnTime` | 6000 | Item lifetime in ticks. Change it if your server or pack uses another lifetime |
| `urgentFlash` | true | Blink faster as the time runs out |

## Good to know
The game doesn't tell clients an item's real age. The countdown starts when your client first sees the item, so an item that was already lying around when you arrived can vanish before it blinks.

## What changed in the port
- Works with the render-state system in Minecraft 26.x. The original replaced the whole item renderer. This one adds to it, so it should get along better with other mods that change dropped items.
- Fabric API is no longer needed. Cloth Config still is.

Needs [Cloth Config](https://modrinth.com/mod/cloth-config). [Mod Menu](https://modrinth.com/mod/modmenu) is optional.
