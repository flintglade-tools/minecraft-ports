package keepsomeinventory;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.minecraft.client.gui.screens.DeathScreen;
import net.minecraft.core.BlockPos;
import photo.Photo;

/** Back at the place of death: gear still in the hotbar, the rest on the ground. */
public class DeathPhotos implements FabricClientGameTest {
    @Override
    public void runTest(ClientGameTestContext context) {
        if (!Photo.wanted()) return;
        try (Photo photo = new Photo(context, "keep")) {
            BlockPos b = photo.biome("minecraft:cherry_grove"), g = photo.ground(b.getX(), b.getZ()), back = photo.surface(b.getX(), b.getZ() - 5);
            photo.run("gamemode survival @p", "clear @p", "tp @p " + (g.getX() + 0.5) + " " + g.getY() + " " + (g.getZ() + 0.5),
                "give @p diamond_sword[enchantments={sharpness:5}]", "give @p diamond_pickaxe[enchantments={fortune:3}]", "give @p diamond_axe", "give @p bow",
                "give @p iron_ingot 23", "give @p oak_log 40", "give @p cooked_beef 12", "give @p redstone 31", "give @p emerald 9",
                "item replace entity @p armor.head with diamond_helmet", "item replace entity @p armor.chest with diamond_chestplate",
                "item replace entity @p armor.legs with diamond_leggings", "item replace entity @p armor.feet with diamond_boots", "xp set @p 27 levels",
                "spawnpoint @p " + back.getX() + " " + back.getY() + " " + back.getZ());
            context.waitTicks(20);
            photo.run("damage @p 1000 minecraft:generic");
            context.waitForScreen(DeathScreen.class);
            context.waitTicks(30);
            context.clickScreenButton("deathScreen.respawn");
            context.waitFor(mc -> mc.player != null && mc.player.isAlive());
            photo.from(back.getX() + 0.5, back.getY(), back.getZ() + 1.5, g.getX() + 0.5, g.getY() - 0.8, g.getZ() + 0.5);
            photo.hud();
            photo.settle();
            context.waitTicks(200); // messages fade
            photo.take("photo-back");
            context.getInput().pressKey(o -> o.keyInventory);
            context.waitTicks(10);
            photo.take("photo-inventory");
            context.runOnClient(mc -> mc.gui.setScreen(null));
            photo.hud();
        }
    }
}
