package betterlushcaves;

import java.util.Map;
import java.util.TreeMap;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.biome.Biomes;
import photo.Photo;

/** Finds a lush cave in an ordinary world and counts what grows there. */
public class CaveTest implements FabricClientGameTest {
    @Override
    public void runTest(ClientGameTestContext context) {
        try (Photo photo = new Photo(context, "lush")) {
            BlockPos cave = photo.biome("minecraft:lush_caves");
            photo.run("tp @p " + cave.getX() + " " + cave.getY() + " " + cave.getZ(), "effect give @p night_vision infinite 0 true");
            photo.settle();
            context.waitTicks(200);
            Map<String, Integer> found = new TreeMap<>();
            photo.game.getServer().runOnServer(s -> {
                var level = s.overworld();
                for (BlockPos p : BlockPos.betweenClosed(cave.offset(-64, 0, -64).atY(-60), cave.offset(64, 0, 64).atY(60))) {
                    if (!level.getBiome(p).is(Biomes.LUSH_CAVES)) continue;
                    var state = level.getBlockState(p);
                    if (state.isAir()) continue;
                    String id = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
                    if (p.getY() < 0 && id.endsWith("coal_ore")) id = "coal_below_zero";
                    found.merge(id, 1, Integer::sum);
                }
            });
            System.out.println("LUSH " + cave + " " + found);
            for (String grown : new String[] {"lily_pad", "bee_nest", "seagrass", "tall_seagrass", "grass_block", "rooted_dirt", "poppy", "small_dripleaf", "big_dripleaf", "coal_below_zero", "moss_block", "azalea", "sand", "clay"})
                if (found.getOrDefault(grown, 0) == 0) throw new AssertionError("no " + grown + " in lush caves: " + found);
            photo.vista(cave, 48, p -> p.is(Biomes.LUSH_CAVES), Photo.wanted() ? 4 : 1, "lush");
        }
    }
}
