# Keep Some Inventory

When you die you keep your weapons, tools and armor. Everything else drops where you died, along with all your experience. Good for worlds where losing blocks and food is fine but losing your enchanted gear is not.

This is a port of [Keep Some Inventory by PuckiSilver](https://github.com/PuckiSilver/KeepSomeInventory), which stops at Minecraft 1.21.1. MIT licence, unchanged.

## Install
- **Fabric:** put the jar in `mods`. It needs Fabric API.
- **Without mods:** put the datapack zip in the world's `datapacks` folder.

It only has to be on the server. The pack turns the `keep_inventory` gamerule on, because it does the dropping itself. If you remove it, turn that gamerule off again.

## What changed in the port
- Works with Minecraft 26.4, where the gamerule has a new name.
- Worn armor and the offhand moved out of the normal inventory data in newer versions. The port handles them separately, so an offhand item that should drop does drop.
- Spears, harnesses and nautilus armor count as gear and stay with you.
- Items with Curse of Vanishing still vanish.

Want to change what drops? Edit the item tag `pskeep2:drop` in a datapack of your own.
