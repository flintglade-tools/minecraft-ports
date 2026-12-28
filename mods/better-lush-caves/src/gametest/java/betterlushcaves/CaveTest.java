package betterlushcaves;

import java.util.Map;
import java.util.TreeMap;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.entity.BeehiveBlockEntity;
import photo.Photo;

/** Visits lush caves in an ordinary world and counts what grows there. */
public class CaveTest implements FabricClientGameTest {
    static final String[] GROWN = {"lily_pad", "bee_nest", "bees", "seagrass", "tall_seagrass", "grass_block", "rooted_dirt", "poppy", "small_dripleaf", "big_dripleaf", "coal_below_zero", "moss_block", "azalea", "sand", "clay"};

    @Override
    public void runTest(ClientGameTestContext context) {
        try (Photo photo = new Photo(context, "lush")) {
            photo.run("effect give @p night_vision infinite 0 true");
            Map<String, Integer> all = new TreeMap<>();
            BlockPos wettest = null;
            int most = -1;
            for (int[] at : new int[][] {{0, 0}, {2500, 0}, {0, 2500}, {-2500, -2500}, {4000, 4000}}) {
                BlockPos cave = photo.biome("minecraft:lush_caves", new BlockPos(at[0], -10, at[1]));
                photo.run("tp @p " + cave.getX() + " " + cave.getY() + " " + cave.getZ());
                photo.settle();
                Map<String, Integer> found = count(photo, cave);
                System.out.println("LUSH " + cave + " " + found);
                found.forEach((k, v) -> all.merge(k, v, Integer::sum));
                if (found.getOrDefault("lily_pad", 0) + found.getOrDefault("water", 0) / 20 > most) { most = found.getOrDefault("lily_pad", 0) + found.getOrDefault("water", 0) / 20; wettest = cave; }
            }
            for (String grown : GROWN) if (all.getOrDefault(grown, 0) == 0) throw new AssertionError("no " + grown + " in lush caves: " + all);
            photo.run("tp @p " + wettest.getX() + " " + wettest.getY() + " " + wettest.getZ());
            photo.settle();
            photo.vista(wettest, 48, p -> p.is(Biomes.LUSH_CAVES), Photo.wanted() ? 8 : 1, "lush");
        }
    }

    static Map<String, Integer> count(Photo photo, BlockPos cave) {
        Map<String, Integer> found = new TreeMap<>();
        photo.game.getServer().runOnServer(s -> {
            var level = s.overworld();
            for (BlockPos p : BlockPos.betweenClosed(cave.offset(-64, 0, -64).atY(-60), cave.offset(64, 0, 64).atY(62))) {
                var state = level.getBlockState(p);
                if (state.isAir() || !level.getBiome(p).is(Biomes.LUSH_CAVES)) continue;
                String id = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
                if (id.equals("stone") || id.equals("deepslate")) continue;
                if (p.getY() < 0 && id.endsWith("coal_ore")) id = "coal_below_zero";
                if (level.getBlockEntity(p) instanceof BeehiveBlockEntity hive && !hive.isEmpty()) found.merge("bees", 1, Integer::sum);
                found.merge(id, 1, Integer::sum);
            }
        });
        return found;
    }
}
