# ClearDespawn

Dropped items blink during their last seconds, so you can see what is about to vanish and grab it in time. It runs on the client only and works on any server.

## Install
Put the jar in `mods`. It needs Fabric and [Cloth Config](https://modrinth.com/mod/cloth-config). [Mod Menu](https://modrinth.com/mod/modmenu) is optional.

## Settings
Open them from Mod Menu, or edit `config/cleardespawn.toml`.

| Setting | Default | Meaning |
|---|---|---|
| `flashStartTime` | 20 | Seconds before despawning when the blinking starts |
| `despawnTime` | 6000 | Item lifetime in ticks. Change it if your server or pack uses another lifetime |
| `urgentFlash` | true | Blink faster as the time runs out |

## Good to know
The game doesn't tell clients an item's real age. The countdown starts when your client first sees the item, so an item that was already lying around when you arrived can vanish before it blinks.

## Credit
[ClearDespawn by StrikerRocker](https://github.com/StrikerRockers-Mods/ClearDespawn), brought to Minecraft 26.4. Same licence as the original: MIT.
