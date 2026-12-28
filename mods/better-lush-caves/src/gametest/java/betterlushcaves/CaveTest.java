package betterlushcaves;

import java.util.Map;
import java.util.TreeMap;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BeehiveBlockEntity;
import net.minecraft.world.level.levelgen.placement.FeaturePlacer;
import photo.Photo;

/** Visits lush caves in an ordinary world and counts what grows there. */
public class CaveTest implements FabricClientGameTest {
    static final String[] GROWN = {"seagrass", "tall_seagrass", "grass_block", "rooted_dirt", "poppy", "small_dripleaf", "big_dripleaf", "coal_below_zero", "moss_block", "azalea", "sand", "clay"};

    @Override
    public void runTest(ClientGameTestContext context) {
        rare(context);
        try (Photo photo = new Photo(context, "lush")) {
            photo.run("effect give @p night_vision infinite 0 true");
            Map<String, Integer> all = new TreeMap<>();
            BlockPos wettest = null;
            int most = -1;
            for (int[] at : new int[][] {{0, 0}, {2500, 0}}) {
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

    /** Bee nests and lily pads are rare enough to miss in one cave, so these grow in a room made for them: half pool, half moss.
     * It is high up because a flat world counts its bottom as y=0. */
    static void rare(ClientGameTestContext context) {
        try (var game = context.worldBuilder().create()) {
            game.getConnection().waitForChunksRender();
            context.waitTicks(60);
            for (String c : new String[] {"gamerule max_block_modifications 9999999", "fillbiome -24 -64 -24 24 40 24 lush_caves", "fill -24 7 -24 24 7 24 stone", "fill -24 8 -24 24 10 24 moss_block", "fill -24 8 -24 24 10 0 water"}) game.getServer().runCommand(c);
            Map<String, Integer> found = game.getServer().computeOnServer(s -> {
                var level = s.overworld();
                if (!level.getBlockState(new BlockPos(20, 10, -20)).is(Blocks.WATER) || !level.getBiome(new BlockPos(20, 11, 20)).is(Biomes.LUSH_CAVES)) throw new AssertionError("the room is not there");
                var placer = new FeaturePlacer(level, level.getChunkSource().getGenerator());
                for (String name : new String[] {"waterlily_cave", "bee_nest"}) {
                    var feature = level.registryAccess().lookupOrThrow(Registries.PLACED_FEATURE).getOrThrow(ResourceKey.create(Registries.PLACED_FEATURE, Identifier.withDefaultNamespace(name))).value();
                    for (int i = 0; i < 60; i++) placer.placeWithBiomeCheck(feature, level.getRandom(), new BlockPos(-8, 0, -8 + i % 2 * 16));
                }
                Map<String, Integer> n = new TreeMap<>();
                for (BlockPos p : BlockPos.betweenClosed(-32, 8, -32, 32, 20, 32)) {
                    if (level.getBlockState(p).is(Blocks.LILY_PAD)) n.merge("lily_pad", 1, Integer::sum);
                    if (level.getBlockState(p).is(Blocks.BEE_NEST)) n.merge("bee_nest", 1, Integer::sum);
                    if (level.getBlockEntity(p) instanceof BeehiveBlockEntity hive && !hive.isEmpty()) n.merge("bees", 1, Integer::sum);
                }
                return n;
            });
            System.out.println("LUSH room, 60 chunks' worth: " + found);
            for (String grown : new String[] {"lily_pad", "bee_nest", "bees"}) if (!found.containsKey(grown)) throw new AssertionError("no " + grown + ": " + found);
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
