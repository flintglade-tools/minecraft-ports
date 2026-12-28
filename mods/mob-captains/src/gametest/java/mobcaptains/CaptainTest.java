package mobcaptains;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;

/** Lets ordinary mobs spawn, waits for one to turn into a captain, defeats it and checks the loot. */
public class CaptainTest implements FabricClientGameTest {
    @Override
    public void runTest(ClientGameTestContext context) {
        try (TestSingleplayerContext game = context.worldBuilder().create()) {
            game.getConnection().waitForChunksRender();
            var server = game.getServer();
            for (String c : new String[] {"difficulty normal", "tp @p 0 -60 0 0 10", "function ps-mob:_/config/swift_spawn"}) server.runCommand(c);
            context.waitTicks(60);

            for (int round = 0; round < 6; round++) {
                server.runCommand("summon husk " + (round * 2 - 5) + " -60 6 {NoAI:1b}");
                context.waitTicks(45);
            }
            context.takeScreenshot("mobcaptains-spawned");

            int captains = server.computeOnServer(s -> {
                int n = 0;
                for (var e : s.overworld().getAllEntities()) {
                    if (e instanceof LivingEntity l && e.entityTags().contains("ps-mob.captain")) {
                        n++;
                        check(l.getMaxHealth() > 25f, "a captain must be tougher than a husk, max health " + l.getMaxHealth());
                        check(l.getHealth() == l.getMaxHealth(), "a captain must start at full health");
                    }
                }
                return n;
            });
            check(captains >= 3, "expected most of 6 husks to become captains, got " + captains);

            server.runCommand("execute as @e[tag=ps-mob.captain] run damage @s 10000 minecraft:player_attack by @p");
            context.waitTicks(30);
            List<String> loot = new ArrayList<>();
            server.runOnServer(s -> {
                for (var e : s.overworld().getAllEntities()) {
                    if (e instanceof ItemEntity i && i.getItem().has(DataComponents.LORE)
                            && i.getItem().get(DataComponents.LORE).lines().stream().anyMatch(t -> t.getString().equals("MobCaptains"))) {
                        loot.add(i.getItem().getHoverName().getString());
                    }
                }
            });
            context.takeScreenshot("mobcaptains-loot");
            System.out.println("CAPTAINS " + captains + " LOOT " + loot);
            check(loot.size() == captains, "every captain must drop one special item: " + captains + " captains, loot " + loot);
        }
    }

    private static void check(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
    }
}
