package ships;

import java.util.Map;
import java.util.TreeMap;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.entity.ChestBlockEntity;

/** Drops illagers into water and expects them in boats, then generates a ship and checks its crew and its chests. */
public class ShipTest implements FabricClientGameTest {
    @Override
    public void runTest(ClientGameTestContext context) {
        try (TestSingleplayerContext game = context.worldBuilder().create()) {
            game.getConnection().waitForChunksRender();
            var server = game.getServer();
            for (String c : new String[] {"difficulty normal", "gamemode spectator @p", "time set noon", "fill -20 -62 -20 20 -61 20 minecraft:water",
                    "tp @p 0 -57 -9 0 15"}) server.runCommand(c);
            for (int x = -6; x <= 6; x += 6) server.runCommand("summon pillager " + x + " -60 0 {PersistenceRequired:1b}");
            context.waitTicks(100);
            context.takeScreenshot("ships-boats");
            int riding = server.computeOnServer(s -> {
                int n = 0;
                for (var e : s.overworld().getAllEntities())
                    if (id(e).equals("pillager") && e.getVehicle() != null && e.getVehicle().entityTags().contains("ships.boat")) n++;
                return n;
            });
            check(riding == 3, "3 pillagers in water must sit in boats, got " + riding);

            for (String c : new String[] {"kill @e[type=!player]", "tp @p 58 -44 -14 45 12", "place structure ships:ship 20 -60 20"}) server.runCommand(c);
            context.waitTicks(80);
            game.getConnection().waitForChunksRender();
            context.takeScreenshot("ships-ship");
            Map<String, Integer> found = new TreeMap<>();
            server.runOnServer(s -> {
                for (var e : s.overworld().getAllEntities()) found.merge(id(e), 1, Integer::sum);
                for (int cx = -8; cx <= 10; cx++) for (int cz = -8; cz <= 10; cz++)
                    for (var b : s.overworld().getChunk(cx, cz).getBlockEntities().values())
                        if (b instanceof ChestBlockEntity chest) {
                            chest.unpackLootTable(null);
                            found.merge("chest", 1, Integer::sum);
                            for (int i = 0; i < chest.getContainerSize(); i++) if (!chest.getItem(i).isEmpty()) found.merge("loot", 1, Integer::sum);
                        }
            });
            System.out.println("RIDING " + riding + " SHIP " + found);
            check(found.getOrDefault("chest", 0) >= 5, "a ship has at least 5 chests: " + found);
            check(found.getOrDefault("loot", 0) >= 10, "the chests must hold loot: " + found);
            check(found.getOrDefault("pillager", 0) >= 1, "a ship needs a crew: " + found);
        }
    }

    private static String id(net.minecraft.world.entity.Entity e) { return BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).getPath(); }

    private static void check(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
    }
}
