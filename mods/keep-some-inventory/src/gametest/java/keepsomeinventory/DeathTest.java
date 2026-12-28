package keepsomeinventory;

import java.util.Map;
import java.util.TreeMap;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.gui.screens.DeathScreen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;

/** Kills a real survival player and checks what stays with them and what drops, so nothing is ever lost. */
public class DeathTest implements FabricClientGameTest {
    @Override
    public void runTest(ClientGameTestContext context) {
        try (TestSingleplayerContext game = context.worldBuilder().create()) {
            game.getConnection().waitForChunksRender();
            String[] setup = {
                "gamemode survival @p", "tp @p 0 -60 0", "clear @p",
                "give @p minecraft:diamond_sword", "give @p minecraft:diamond_spear", "give @p minecraft:dirt 40",
                "give @p minecraft:diamond 7", "give @p minecraft:bow[minecraft:enchantments={\"minecraft:vanishing_curse\":1}]",
                "item replace entity @p armor.head with minecraft:iron_helmet",
                "item replace entity @p weapon.offhand with minecraft:cobblestone 12",
                "xp set @p 20 levels",
            };
            for (String c : setup) game.getServer().runCommand(c);
            context.waitTicks(10);
            game.getServer().runCommand("damage @p 1000 minecraft:generic");
            context.waitForScreen(DeathScreen.class);
            context.waitTicks(10);
            context.takeScreenshot("keepsomeinventory-dropped");

            Map<String, Integer> ground = new TreeMap<>(), kept = new TreeMap<>();
            int xp = game.getServer().computeOnServer(server -> {
                int sum = 0;
                for (var e : server.overworld().getAllEntities()) {
                    if (e instanceof ItemEntity i) add(ground, i.getItem());
                    if (e instanceof ExperienceOrb o) sum += o.getValue();
                }
                return sum;
            });
            game.getServer().runCommand("kill @e[type=item]"); // the player respawns right here and would pick the drops up again
            context.waitTicks(30);
            context.clickScreenButton("deathScreen.respawn");
            context.waitFor(mc -> mc.player != null && mc.player.isAlive());
            context.waitTicks(10);
            game.getServer().runOnServer(server -> {
                ServerPlayer p = server.getPlayerList().getPlayers().getFirst();
                for (int i = 0; i < p.getInventory().getContainerSize(); i++) add(kept, p.getInventory().getItem(i));
            });
            context.takeScreenshot("keepsomeinventory-respawned");

            System.out.println("KEPT " + kept + " GROUND " + ground + " XP " + xp);
            check(kept.equals(Map.of("diamond_sword", 1, "diamond_spear", 1, "iron_helmet", 1)), "kept: " + kept);
            check(ground.equals(Map.of("dirt", 40, "diamond", 7, "cobblestone", 12)), "dropped: " + ground);
            check(xp == 550, "all experience must drop (level 20 is 550 points), got " + xp);
        }
    }

    private static void add(Map<String, Integer> into, ItemStack stack) {
        if (!stack.isEmpty()) into.merge(BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath(), stack.getCount(), Integer::sum);
    }

    private static void check(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
    }
}
